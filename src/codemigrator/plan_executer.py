"""Plan Executer Agent - Apply migration rules sequentially to source code."""

import asyncio
import os
import re
import shutil
import subprocess
from datetime import datetime
from pathlib import Path
from typing import Optional, Tuple
from urllib.parse import urlparse

from claude_agent_sdk import ClaudeAgentOptions, AssistantMessage, ResultMessage, TextBlock, ToolResultBlock, query

from .config import get_config
from .verifier import MigrationVerifier


# Load the optimized prompt
PLAN_EXECUTER_PROMPT = Path(__file__).parent.parent.parent / "prompts" / "plan_executer_prompt.md"


def extract_patterns_from_plan(plan_path: Path) -> dict:
    """Pre-extract patterns from migration plan before agent execution.

    This reduces token usage by ~40% in Phase 1 by avoiding:
    - Agent reading entire plan file (200-400 lines)
    - Agent manually extracting patterns (2-3 thinking turns)

    Args:
        plan_path: Path to migration plan file

    Returns:
        Dict with grep_commands, transformations, and file_extensions
    """
    content = plan_path.read_text()

    patterns = {
        'grep_commands': [],
        'transformations': [],
        'file_extensions': set()
    }

    # Extract from ## Detection Patterns section
    detection_match = re.search(
        r'## Detection Patterns\s*```(?:bash)?\s*\n(.*?)\n```',
        content,
        re.DOTALL | re.IGNORECASE
    )

    if detection_match:
        grep_block = detection_match.group(1)
        # Extract grep commands
        for line in grep_block.split('\n'):
            line = line.strip()
            if line and ('grep' in line.lower() or 'find' in line.lower()):
                patterns['grep_commands'].append(line)

    # Extract transformations (Pattern: `old` → `new`)
    transformation_matches = re.findall(
        r'\*\*Pattern\*\*:\s*`([^`]+)`\s*→\s*`([^`]+)`',
        content
    )
    patterns['transformations'] = [
        {'old': old.strip(), 'new': new.strip()}
        for old, new in transformation_matches
    ]

    # Extract file extensions from grep commands
    extension_matches = re.findall(r'--include="\*\.(\w+)"', content)
    patterns['file_extensions'] = set(extension_matches)

    # If no extensions found, try to infer from content
    if not patterns['file_extensions']:
        # Look for common file types mentioned
        if '.java' in content.lower():
            patterns['file_extensions'].add('java')
        if '.py' in content.lower():
            patterns['file_extensions'].add('py')
        if '.xml' in content.lower():
            patterns['file_extensions'].add('xml')

    return patterns


def detect_build_command(repo_path: Path) -> Optional[Tuple[str, Path]]:
    """Detect the appropriate build/syntax check command for the repository.

    Args:
        repo_path: Path to repository

    Returns:
        Tuple of (build_command, working_directory) or None if not detected
    """
    # Java projects - check for pom.xml (root or nested)
    pom_files = list(repo_path.rglob("pom.xml"))
    if pom_files:
        # Use the first pom.xml found (usually the parent)
        pom_dir = pom_files[0].parent
        return "mvn compile -q", pom_dir

    # Gradle projects
    gradle_files = list(repo_path.rglob("build.gradle")) + list(repo_path.rglob("build.gradle.kts"))
    if gradle_files:
        gradle_dir = gradle_files[0].parent
        if (gradle_dir / "gradlew").exists():
            return "./gradlew compileJava --quiet", gradle_dir
        else:
            return "gradle compileJava --quiet", gradle_dir

    # Java projects without build tool - simple syntax check like Python!
    java_files = list(repo_path.rglob("*.java"))
    if java_files and not pom_files and not gradle_files:
        # Use javac to compile all Java files (syntax check only)
        return "javac -Xlint:none $(find . -name '*.java' -not -path '*/target/*' -not -path '*/build/*' -not -path '*/.*')", repo_path

    # Python projects
    if (repo_path / "setup.py").exists() or (repo_path / "pyproject.toml").exists():
        return "python -m py_compile $(find . -name '*.py' -not -path '*/.*')", repo_path

    # Node.js projects
    if (repo_path / "package.json").exists():
        try:
            import json
            pkg = json.loads((repo_path / "package.json").read_text())
            if "scripts" in pkg:
                if "build" in pkg["scripts"]:
                    return "npm run build", repo_path
                elif "compile" in pkg["scripts"]:
                    return "npm run compile", repo_path
        except Exception:
            pass

    # Go projects
    go_mod_files = list(repo_path.rglob("go.mod"))
    if go_mod_files:
        return "go build ./...", go_mod_files[0].parent

    # Rust projects
    cargo_files = list(repo_path.rglob("Cargo.toml"))
    if cargo_files:
        return "cargo check --quiet", cargo_files[0].parent

    # C/C++ projects
    makefiles = list(repo_path.rglob("Makefile"))
    if makefiles:
        return "make -q", makefiles[0].parent

    cmake_files = list(repo_path.rglob("CMakeLists.txt"))
    if cmake_files:
        # CMake requires configuration first - skip
        return None

    return None


def check_java_files_syntax(repo_path: Path, sample_size: int = 5) -> Tuple[bool, str, str]:
    """Check syntax of random sample of Java files using javac.

    Args:
        repo_path: Path to repository
        sample_size: Number of random files to check (default 5)

    Returns:
        Tuple of (success, output_message, full_error_output)
    """
    import random

    # Find all Java files
    java_files = list(repo_path.rglob("*.java"))
    if not java_files:
        return True, "ℹ️  No Java files to check", ""

    # Sample random files (or all if less than sample_size)
    files_to_check = random.sample(java_files, min(sample_size, len(java_files)))

    print(f"   ☕ Checking {len(files_to_check)} random Java files (out of {len(java_files)} total)")

    errors = []
    failed_files = []

    for java_file in files_to_check:
        try:
            # Run javac on individual file
            result = subprocess.run(
                ["javac", "-Xlint:none", str(java_file)],
                capture_output=True,
                text=True,
                timeout=10
            )

            if result.returncode != 0:
                failed_files.append(java_file.name)
                errors.append(f"\n{java_file.name}:\n{result.stderr}")

        except subprocess.TimeoutExpired:
            failed_files.append(java_file.name)
            errors.append(f"\n{java_file.name}: Timeout")
        except Exception as e:
            failed_files.append(java_file.name)
            errors.append(f"\n{java_file.name}: {str(e)}")

    if failed_files:
        error_msg = f"❌ {len(failed_files)}/{len(files_to_check)} files have syntax errors: {', '.join(failed_files)}"
        full_error = ''.join(errors)
        return False, error_msg, full_error
    else:
        return True, f"✅ All {len(files_to_check)} sample files passed syntax check", ""


def run_syntax_check(repo_path: Path, build_command: str, work_dir: Optional[Path] = None, edited_files: set = None) -> Tuple[bool, str, str]:
    """Run syntax check / build command.

    Args:
        repo_path: Path to repository (for display)
        build_command: Command to execute (or "java-basic" for basic Java checking)
        work_dir: Working directory for command (defaults to repo_path)
        edited_files: Set of file paths that were edited (for java-basic checking)

    Returns:
        Tuple of (success, output_message, full_error_output)
    """
    work_dir = work_dir or repo_path

    # Special handling for basic Java syntax checking
    if build_command == "java-basic":
        from codemigrator.java_syntax_checker import check_modified_java_files
        # Check ALL modified files (no limit), pass edited_files from tracking
        return check_modified_java_files(work_dir, file_limit=None, edited_files=edited_files)

    # Legacy: javac checking (now disabled)
    if build_command == "javac":
        return check_java_files_syntax(work_dir)

    try:
        print(f"   🔍 Command: {build_command}")
        print(f"   📁 Working directory: {work_dir}")

        result = subprocess.run(
            build_command,
            shell=True,
            cwd=work_dir,
            capture_output=True,
            text=True,
            timeout=300  # 5 minute timeout
        )

        if result.returncode == 0:
            return True, "✅ Syntax check passed", ""
        else:
            # Combine stdout and stderr for full error context
            full_output = result.stderr + result.stdout
            error_lines = full_output.strip().split('\n')

            # Show first 15 error lines (more context for debugging)
            error_summary = '\n'.join(error_lines[:15])
            if len(error_lines) > 15:
                error_summary += f"\n... and {len(error_lines) - 15} more errors"

            return False, f"❌ Syntax check failed:\n{error_summary}", full_output

    except subprocess.TimeoutExpired:
        return False, "❌ Syntax check timed out (5 minutes)", ""
    except Exception as e:
        return False, f"❌ Syntax check error: {e}", ""


async def fix_syntax_errors(
    repo_path: Path,
    error_output: str,
    plan_num: int,
    config
) -> bool:
    """Attempt to automatically fix syntax errors.

    Args:
        repo_path: Path to repository with errors
        error_output: Full error output from syntax check
        plan_num: Plan number that introduced errors
        config: Configuration object

    Returns:
        True if fixes were successful, False otherwise
    """
    print(f"\n🔧 Attempting to automatically fix syntax errors...")

    fix_prompt = f"""You are a code fixing agent. The migration plan {plan_num} introduced syntax errors.

# ERROR OUTPUT

{error_output}

# YOUR TASK

1. Analyze the error messages to identify the exact files and line numbers with syntax errors
2. Read each affected file
3. Fix ONLY the syntax errors shown above
4. DO NOT make any other changes
5. Use Edit tool to apply fixes

# CRITICAL RULES

- Fix ONLY syntax errors (missing semicolons, brackets, imports, etc.)
- DO NOT refactor or improve code beyond fixing errors
- DO NOT change logic or behavior
- Preserve all migration changes from the plan

**Repository Path**: {repo_path}

Begin fixing the syntax errors now.
"""

    options = ClaudeAgentOptions(
        allowed_tools=["Read", "Edit", "Grep", "Glob", "Bash"],
        disallowed_tools=["TodoWrite", "Task", "Write", "WebSearch", "WebFetch"],
        model="claude-sonnet-4-5-20250929",
        max_turns=100,
        debug_stderr=False,
        include_partial_messages=True
    )

    original_cwd = os.getcwd()
    query_generator = None
    try:
        os.chdir(repo_path)

        turn_count = 0
        query_generator = query(prompt=fix_prompt, options=options)

        # Track completion status (don't break from loop early!)
        fix_successful = False

        async for message in query_generator:
            if isinstance(message, AssistantMessage):
                turn_count += 1
                # Silent mode - no turn-by-turn output for fixes

            elif isinstance(message, ResultMessage):
                print(f"   ✅ Auto-fix attempt complete ({turn_count} turns)")
                # Mark as successful, but DON'T return (let loop finish naturally)
                fix_successful = True

        # Loop finished naturally - return the result
        return fix_successful

    except Exception as e:
        print(f"   ❌ Auto-fix error: {e}")
        return False
    finally:
        # CRITICAL: Don't call aclose() - async generator finished naturally in loop
        # Small delay to ensure any cleanup completes
        await asyncio.sleep(0.5)
        os.chdir(original_cwd)


async def execute_single_plan(
    plan_path: Path,
    migrated_repo_path: Path,
    config,
    enable_syntax_check: bool = False
) -> Tuple[bool, set]:
    """Execute a single migration plan file.

    Args:
        plan_path: Path to migration plan file
        migrated_repo_path: Path to migrated repository
        config: Configuration object
        enable_syntax_check: Enable real-time syntax checking

    Returns:
        Tuple of (success, edited_files_set)
    """
    # Extract plan number from filename
    plan_match = re.match(r'plan_rule_(\d+)\.md', plan_path.name) or re.match(r'rule_(\d+)_.*\.md', plan_path.name)
    plan_num = int(plan_match.group(1)) if plan_match else 0

    print(f"\n📋 Executing Plan {plan_num:2d}: {plan_path.stem}")
    print(f"   📁 Repository: {migrated_repo_path.name}")
    print(f"   📄 Plan: {plan_path.name}\n")

    # Pre-extract patterns from plan (saves ~40% tokens in Phase 1)
    extracted_patterns = extract_patterns_from_plan(plan_path)

    # Read the plan content (for Phase 2/3 reference if needed)
    plan_content = plan_path.read_text()

    # Load external prompt template
    if not PLAN_EXECUTER_PROMPT.exists():
        print(f"❌ ERROR: Executor prompt not found: {PLAN_EXECUTER_PROMPT}")
        return False, set()

    base_prompt = PLAN_EXECUTER_PROMPT.read_text()

    # Create optimized prompt with pre-extracted patterns + base instructions
    system_message = f"""# PRE-EXTRACTED PATTERNS (Use these directly - saves reading plan)

**Detection Patterns (for Phase 1 grep)**:
{chr(10).join('- ' + cmd for cmd in extracted_patterns['grep_commands']) if extracted_patterns['grep_commands'] else '(Extract from plan below)'}

**Transformations (for Phase 2)**:
{chr(10).join(f"- {t['old']} → {t['new']}" for t in extracted_patterns['transformations']) if extracted_patterns['transformations'] else '(Extract from plan below)'}

**File Extensions**: {', '.join(extracted_patterns['file_extensions']) if extracted_patterns['file_extensions'] else 'Infer from plan'}

# FULL MIGRATION PLAN (reference for additional context if needed)

{plan_content}

---

# EXECUTION INSTRUCTIONS

{base_prompt}
"""

    # Configure tools
    allowed_tools = [
        "Read",       # Read source files
        "Grep",       # Search for patterns
        "Glob",       # Find files
        "Edit",       # Apply transformations
        "Bash"        # Shell commands if needed
    ]

    disallowed_tools = [
        "TodoWrite",  # No planning overhead
        "Task",       # No sub-agents
        "Write",      # Don't create new files, only Edit existing ones
        "WebSearch",  # Plan already has all info
        "WebFetch"    # Plan already has all info
    ]

    # Configure agent
    options = ClaudeAgentOptions(
        allowed_tools=allowed_tools,
        disallowed_tools=disallowed_tools,
        model="claude-sonnet-4-5-20250929",
        max_turns=1000,  # High limit for processing all files in this plan
        debug_stderr=True,
        include_partial_messages=True
    )

    # Change to repository directory
    original_cwd = os.getcwd()
    query_generator = None
    try:
        os.chdir(migrated_repo_path)

        # Turn-by-turn progress tracking
        turn_count = 0
        tool_uses = {}
        last_ws_count = 0
        last_tool_id = None  # Track last tool ID to match results
        last_edit_file = None  # Track file path from most recent Edit tool call
        grep_file_count = 0  # Track files found by grep
        edited_files = set()  # Track files modified by Edit tool
        bulk_edit_count = 0  # Track files modified by bulk sed/awk operations
        last_bash_command = None  # Track last Bash command for bulk edit detection

        # Create the query generator
        query_generator = query(prompt=system_message, options=options)

        # Track completion status (don't break from loop early!)
        execution_successful = False

        async for message in query_generator:
            if isinstance(message, AssistantMessage):
                turn_count += 1
                turn_output = f"   Turn {turn_count:4d}:"
                has_tool_use = False

                # Check for tool uses
                for block in message.content:
                    block_type = getattr(block, 'type', None) or type(block).__name__

                    if block_type == 'tool_use' or hasattr(block, 'name'):
                        tool_name = getattr(block, 'name', 'Unknown')
                        tool_uses[tool_name] = tool_uses.get(tool_name, 0) + 1
                        has_tool_use = True

                        # Store tool ID for matching results
                        tool_id = getattr(block, 'id', None)
                        if tool_id:
                            last_tool_id = (tool_id, tool_name)

                        # Track WebSearch batches
                        if tool_name == 'WebSearch':
                            current_ws_count = tool_uses.get('WebSearch', 0)
                            if current_ws_count > last_ws_count and current_ws_count % 5 == 0:
                                batch_num = current_ws_count // 5
                                print(f"   {'':>14} 📊 WebSearch Batch {batch_num} complete ({current_ws_count} total)")
                                last_ws_count = current_ws_count

                        # Get tool arguments with context
                        tool_args = ""
                        block_input = getattr(block, 'input', {})
                        if block_input:
                            if tool_name == 'Read' and 'file_path' in block_input:
                                file_name = Path(block_input['file_path']).name
                                tool_args = f" → {file_name}"
                            elif tool_name == 'Write' and 'file_path' in block_input:
                                file_name = Path(block_input['file_path']).name
                                tool_args = f" → {file_name}"
                            elif tool_name == 'Edit' and 'file_path' in block_input:
                                file_path = block_input['file_path']
                                file_name = Path(file_path).name
                                # Track edited files for syntax checking
                                if file_path.endswith('.java'):
                                    edited_files.add(file_path)
                                    last_edit_file = file_path  # Store for real-time check
                                tool_args = f" → {file_name}"
                            elif tool_name == 'Grep' and 'pattern' in block_input:
                                pattern = block_input['pattern'][:50]
                                tool_args = f" → pattern '{pattern}'"
                            elif tool_name == 'Glob' and 'pattern' in block_input:
                                pattern = block_input['pattern']
                                tool_args = f" → pattern '{pattern}'"
                            elif tool_name == 'WebSearch' and 'query' in block_input:
                                search_query = block_input['query'][:60]
                                tool_args = f" → query '{search_query}'"
                            elif tool_name == 'WebFetch' and 'url' in block_input:
                                url = block_input['url']
                                parsed_url = urlparse(url)
                                domain = parsed_url.netloc
                                url_path = parsed_url.path[:40]
                                tool_args = f" → {domain}{url_path}"
                            elif tool_name == 'Bash' and 'command' in block_input:
                                full_cmd = block_input['command']
                                last_bash_command = full_cmd  # Store for bulk edit detection
                                # Always show preview in main line
                                cmd_preview = full_cmd[:80]
                                if len(full_cmd) > 80:
                                    cmd_preview += "..."
                                tool_args = f" → cmd '{cmd_preview}'"

                        print(f"{turn_output} 🔧 {tool_name}{tool_args}")

                        # ALWAYS show full Bash commands on separate lines for visibility
                        if tool_name == 'Bash' and 'command' in block_input:
                            full_cmd = block_input['command']
                            print(f"   {'':>14} 📋 Full command: {full_cmd}")

                        turn_output = " " * 17

                if not has_tool_use:
                    # Extract thinking text from message content
                    thinking_text = ""
                    for block in message.content:
                        block_type = getattr(block, 'type', None) or type(block).__name__
                        if block_type == 'text' or hasattr(block, 'text'):
                            text_content = getattr(block, 'text', '')
                            if text_content:
                                # Show first 600 chars of thinking (increased from 300 for more context)
                                thinking_preview = text_content[:600].replace('\n', ' ').strip()
                                if len(text_content) > 600:
                                    thinking_preview += "..."
                                thinking_text = thinking_preview
                                break

                    if thinking_text:
                        print(f"{turn_output} 💭 Thinking... {thinking_text}")
                    else:
                        print(f"{turn_output} 💭 Thinking...")

            elif isinstance(message, ToolResultBlock):
                # Check if this is an Edit result for real-time syntax checking
                tool_id = getattr(message, 'tool_use_id', None)
                if tool_id and last_tool_id and tool_id == last_tool_id[0]:
                    tool_name = last_tool_id[1]

                    # Real-time syntax check after Edit on Java files (if enabled)
                    if enable_syntax_check and tool_name == 'Edit' and last_edit_file:
                        # Check the file that was just edited
                        if last_edit_file.endswith('.java'):
                            from codemigrator.java_syntax_checker import JavaSyntaxChecker
                            checker = JavaSyntaxChecker()
                            file_path = Path(migrated_repo_path) / last_edit_file if not Path(last_edit_file).is_absolute() else Path(last_edit_file)

                            if file_path.exists():
                                is_valid, errors = checker.check_file(file_path)
                                if not is_valid:
                                    print(f"   {'':>14} ⚠️  Syntax error in {file_path.name}:")
                                    for err in errors[:3]:  # Show first 3 errors
                                        print(f"   {'':>14}    {err}")
                                    if len(errors) > 3:
                                        print(f"   {'':>14}    ... and {len(errors) - 3} more")
                                else:
                                    # Optional: Show success for confirmation
                                    # print(f"   {'':>14} ✅ Syntax OK")
                                    pass

                    if tool_name == 'Bash':
                        # Check if it's a grep -l command by looking at the content
                        content = getattr(message, 'content', '')
                        if isinstance(content, list) and len(content) > 0:
                            text_content = getattr(content[0], 'text', '') if hasattr(content[0], 'text') else str(content[0])
                        else:
                            text_content = str(content)

                        # Count lines in grep output (each line is a file path)
                        if text_content and 'grep' in str(last_tool_id):
                            lines = [line.strip() for line in text_content.strip().split('\n') if line.strip()]
                            if lines and grep_file_count == 0:  # Only count first grep result
                                grep_file_count = len(lines)
                                print(f"   {'':>14} 📁 Phase 1 Complete - Found {grep_file_count} affected files")

                        # Detect bulk edit operations (sed/awk commands)
                        if last_bash_command and any(cmd in last_bash_command for cmd in ['sed -i', 'awk', 'perl -pi']):
                            # This is a bulk edit operation - count files modified
                            # Use git diff to find how many files were actually modified
                            try:
                                import subprocess
                                result = subprocess.run(
                                    ['git', 'status', '--porcelain'],
                                    capture_output=True,
                                    text=True,
                                    timeout=5,
                                    cwd=migrated_repo_path
                                )
                                if result.returncode == 0:
                                    modified_in_bulk = 0
                                    for line in result.stdout.split('\n'):
                                        if line.strip() and ('M' in line[:2] or 'A' in line[:2]):
                                            modified_in_bulk += 1

                                    if modified_in_bulk > 0:
                                        bulk_edit_count += modified_in_bulk
                                        print(f"   {'':>14} 📝 Bulk edit: {modified_in_bulk} files modified by sed/awk")
                            except Exception:
                                pass  # Silent fail, not critical

            elif isinstance(message, ResultMessage):
                print(f"\n   ✅ Agent session complete")
                print(f"   💰 Cost: ${message.total_cost_usd or 0:.4f}")
                print(f"   🔄 Turns: {turn_count}")

                # Show tool usage summary
                if tool_uses:
                    print(f"\n   📊 Tool Usage:")
                    for tool_name, count in sorted(tool_uses.items()):
                        print(f"      • {tool_name}: {count}x")

                    # Show bulk edit statistics
                    if bulk_edit_count > 0:
                        print(f"      • Bulk edits (sed/awk): {bulk_edit_count} files")

                if grep_file_count > 0:
                    print(f"      • Files affected: {grep_file_count}")

                # VIOLATION DETECTION: Check for inefficient tool usage patterns
                print(f"\n   🔍 Efficiency Check:")

                # Problem 1: Check if Edit was used excessively for simple patterns
                edit_count = tool_uses.get('Edit', 0)
                bash_count = tool_uses.get('Bash', 0)
                if grep_file_count >= 10 and edit_count >= 10 and bulk_edit_count == 0:
                    print(f"      ⚠️  WARNING: Used Edit {edit_count}x on {grep_file_count}+ files with NO bulk operations")
                    print(f"          This is likely INEFFICIENT for simple import/package/annotation changes")
                    print(f"          Expected: Bulk sed/awk operations (2 turns, $0.05, 10s)")
                    print(f"          Actual: Individual edits ({edit_count} turns, ~${edit_count * 0.025:.2f}, ~{edit_count * 6}s)")
                    print(f"          Cost: ~{(edit_count * 0.025) / 0.05:.1f}x more expensive, ~{(edit_count * 6) / 10:.1f}x slower")
                elif grep_file_count >= 10 and bulk_edit_count > 0:
                    print(f"      ✅ Bulk operations used correctly ({bulk_edit_count} files via sed/awk)")

                # Problem 2: Check if multiple greps were used in Phase 1
                grep_tool_count = tool_uses.get('Grep', 0)
                bash_grep_count = sum(1 for _ in range(bash_count)) if bash_count > 0 else 0  # Rough estimate
                total_grep_ops = grep_tool_count
                if total_grep_ops > 1:
                    print(f"      ⚠️  WARNING: Used Grep tool {total_grep_ops}x (should be EXACTLY 1 combined grep in Phase 1)")
                    print(f"          Expected: ONE grep with all patterns combined using | (OR logic)")
                    print(f"          Actual: {total_grep_ops} separate grep operations")
                    print(f"          Impact: Wasted {total_grep_ops - 1} extra turns in Phase 1")
                elif total_grep_ops == 1:
                    print(f"      ✅ Phase 1 grep used correctly (1 combined grep)")

                # Problem 3: Check if disallowed tools were attempted (caught by SDK)
                disallowed_found = []
                for tool_name in ['WebSearch', 'WebFetch', 'TodoWrite', 'Task', 'Write']:
                    if tool_name in tool_uses:
                        disallowed_found.append(tool_name)

                if disallowed_found:
                    print(f"      ⚠️  WARNING: Attempted to use disallowed tools: {', '.join(disallowed_found)}")
                    print(f"          These tools are blocked during plan execution")
                    print(f"          All information should be in the migration plan already")
                else:
                    print(f"      ✅ No disallowed tool usage detected")

                # Mark as successful, but DON'T return (let loop finish naturally)
                execution_successful = True

        # Loop finished naturally - return the result with edited files
        return execution_successful, edited_files

    except Exception as e:
        print(f"\n   ❌ Exception during plan execution: {e}")
        import traceback
        traceback.print_exc()
        return False, set()
    finally:
        # CRITICAL: Don't call aclose() - async generator finished naturally in loop
        # Small delay to ensure any cleanup completes
        await asyncio.sleep(0.5)
        os.chdir(original_cwd)


async def execute_migration_plan(
    rules_dir: Path,
    repo_path: Path,
    output_path: Optional[Path] = None,
    enable_syntax_check: bool = False
) -> Optional[str]:
    """Execute migration plan by applying all rules sequentially.

    Args:
        rules_dir: Directory containing rule_NN_name.md files
        repo_path: Path to repository to migrate
        output_path: Optional path for migration report
        enable_syntax_check: Enable real-time syntax checking (default: False)

    Returns:
        Migration report content, or None if failed
    """
    config = get_config()

    # Validate API key
    if not config.validate_api_key():
        print("❌ ERROR: ANTHROPIC_API_KEY not configured!")
        print("   Please set your API key in .env file or environment variable")
        return None

    # Set API key
    if config.anthropic_api_key:
        os.environ["ANTHROPIC_API_KEY"] = config.anthropic_api_key

    # Load prompt
    if not PLAN_EXECUTER_PROMPT.exists():
        print(f"❌ ERROR: Prompt file not found: {PLAN_EXECUTER_PROMPT}")
        return None

    prompt_template = PLAN_EXECUTER_PROMPT.read_text()

    # Get all rule/plan files sorted
    # Support both rule_*.md and plan_rule_*.md patterns
    rule_files = sorted(rules_dir.glob("rule_*.md"))
    if not rule_files:
        rule_files = sorted(rules_dir.glob("plan_rule_*.md"))

    if not rule_files:
        print(f"❌ ERROR: No rule files found in {rules_dir}")
        print(f"   Looking for: rule_*.md or plan_rule_*.md")
        return None

    print(f"\n🚀 Plan Executer - Rule-by-Rule Migration")
    print(f"   📂 Rules Directory: {rules_dir}")
    print(f"   📁 Repository: {repo_path.name}")
    print(f"   📋 Total Rules: {len(rule_files)}")
    print(f"   🤖 Model: Sonnet 4.5\n")

    # Copy repository to migrated_output
    migrated_output_base = Path(config.directories.output_migration)
    migrated_output_base.mkdir(parents=True, exist_ok=True)

    migrated_repo_path = migrated_output_base / repo_path.name
    original_repo_path = repo_path.resolve()

    # Remove existing copy
    if migrated_repo_path.exists():
        print(f"🗑️  Removing existing copy: {migrated_repo_path}")
        shutil.rmtree(migrated_repo_path)

    # Copy repository
    print(f"📋 Copying repository to: {migrated_repo_path}")

    def ignore_broken_symlinks(src, names):
        """Only ignore broken symlinks."""
        broken = []
        for name in names:
            path = Path(src) / name
            if path.is_symlink() and not path.exists():
                broken.append(name)
                print(f"⚠️  Skipping broken symlink: {path}")
        return broken

    shutil.copytree(repo_path, migrated_repo_path, symlinks=True, ignore=ignore_broken_symlinks)
    print(f"✅ Repository copied successfully\n")

    # Enable basic Java syntax checking (if requested via --check-syntax flag)
    java_files = list(migrated_repo_path.rglob("*.java"))
    if java_files and enable_syntax_check:
        build_command = "java-basic"  # Special marker for basic Java checking
        build_work_dir = migrated_repo_path
        print(f"☕ Java project detected ({len(java_files)} .java files)")
        print(f"   ✅ Syntax checking ENABLED (--check-syntax flag)")
        print(f"   Will check ALL modified files per rule for basic syntax errors")
        print(f"   Validation: balanced braces, semicolons, delimiters")
        print(f"   Note: Full type checking requires running 'mvn compile' manually\n")
    else:
        build_command = None
        build_work_dir = None
        if java_files:
            print(f"☕ Java project detected ({len(java_files)} .java files)")
            print(f"   ℹ️  Syntax checking DISABLED (use --check-syntax to enable)\n")
        else:
            print(f"ℹ️  No Java files detected\n")

    # Process each plan file sequentially
    successful_plans = []
    failed_plans = []

    for idx, plan_file in enumerate(rule_files, 1):
        # Extract plan number
        plan_match = re.match(r'plan_rule_(\d+)\.md', plan_file.name) or re.match(r'rule_(\d+)_.*\.md', plan_file.name)
        plan_num = int(plan_match.group(1)) if plan_match else idx

        print(f"{'='*80}")
        print(f"Executing Plan {plan_num} ({idx}/{len(rule_files)})")
        print(f"{'='*80}")

        try:
            success, edited_files = await execute_single_plan(
                plan_path=plan_file,
                migrated_repo_path=migrated_repo_path,
                config=config,
                enable_syntax_check=enable_syntax_check
            )

            # Small delay to ensure clean state before starting next agent
            # (Now that async for loop finishes naturally, no background task conflicts)
            await asyncio.sleep(0.5)

            if not success:
                failed_plans.append(plan_num)
                print(f"\n   ⚠️  Plan {plan_num} execution failed - skipping syntax check\n")
                continue

            # Run syntax check if build command is available
            if build_command:
                print(f"\n🔍 Running syntax check...")
                check_success, check_message, full_error = run_syntax_check(
                    migrated_repo_path, build_command, build_work_dir, edited_files
                )
                print(f"   {check_message}")

                if check_success:
                    successful_plans.append(plan_file)
                    print(f"   ✅ Plan {plan_num} completed successfully\n")
                else:
                    # Check if it's a build tool issue (not actual syntax errors)
                    if "command not found" in full_error or "mvn: command not found" in full_error:
                        print(f"\n   ⚠️  Build tool not found - skipping syntax check")
                        print(f"   ℹ️  Install Maven to enable syntax checking")
                        successful_plans.append(plan_file)
                        print(f"   ✅ Plan {plan_num} completed (syntax check skipped)\n")
                    else:
                        # Syntax errors detected - attempt auto-fix
                        print(f"\n   ❌ Plan {plan_num} introduced syntax errors!")

                        # Attempt to fix automatically
                        fix_success = await fix_syntax_errors(
                            repo_path=migrated_repo_path,
                            error_output=full_error,
                            plan_num=plan_num,
                            config=config
                        )

                        if fix_success:
                            # Re-run syntax check after fixes
                            print(f"\n🔍 Re-running syntax check after auto-fix...")
                            recheck_success, recheck_message, _ = run_syntax_check(
                                migrated_repo_path, build_command, build_work_dir, edited_files
                            )
                            print(f"   {recheck_message}")

                            if recheck_success:
                                successful_plans.append(plan_file)
                                print(f"   ✅ Plan {plan_num} completed successfully (after auto-fix)\n")
                            else:
                                failed_plans.append(plan_num)
                                print(f"\n   ❌ Auto-fix did not resolve all errors")
                                print(f"   ⚠️  STOPPING execution - manual intervention required\n")
                                break
                        else:
                            failed_plans.append(plan_num)
                            print(f"\n   ❌ Auto-fix failed")
                            print(f"   ⚠️  STOPPING execution - manual intervention required\n")
                            break
            else:
                # No syntax check - just mark as successful
                successful_plans.append(plan_file)

            # Small delay between plans to ensure clean state
            await asyncio.sleep(0.5)

        except KeyboardInterrupt:
            print(f"\n\n⚠️  Interrupted by user - stopping execution\n")
            break
        except Exception as e:
            print(f"\n   ❌ Error executing plan {plan_num}: {e}")
            import traceback
            traceback.print_exc()
            failed_plans.append(plan_num)
            # Continue to next plan despite error

            # Small delay on error to ensure clean state
            await asyncio.sleep(0.5)

    # Summary
    print(f"\n{'='*80}")
    print(f"SUMMARY")
    print(f"{'='*80}")
    print(f"   ✅ Successful: {len(successful_plans)}/{len(rule_files)} plans")
    if failed_plans:
        print(f"   ❌ Failed: {failed_plans}")

    # Generate report content
    report_content = f"# Migration Execution Report\n\n"
    report_content += f"**Total Plans**: {len(rule_files)}\n"
    report_content += f"**Successful**: {len(successful_plans)}\n"
    report_content += f"**Failed**: {len(failed_plans)}\n\n"

    if not successful_plans:
        print("\n❌ All migrations failed - no report generated")
        return None

    # Run verification
    print("\n🔍 Running post-migration verification...")
    verifier = MigrationVerifier()

    verification_results = verifier.verify_migration(
        original_path=original_repo_path,
        migrated_path=migrated_repo_path,
        report_content=None  # Only compare actual files
    )

    # Display verification
    verification_report = verifier.generate_report(verification_results)
    print(verification_report)

    # Save reports
    report_dir = Path(config.directories.reports)
    report_dir.mkdir(parents=True, exist_ok=True)
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")

    if not output_path:
        output_path = report_dir / f"PLAN_EXECUTION_REPORT_{repo_path.name}_{timestamp}.md"
    else:
        output_path = Path(output_path)
        output_path.parent.mkdir(parents=True, exist_ok=True)

    output_path.write_text(report_content)

    # Save verification
    verification_path = report_dir / f"PLAN_EXECUTION_VERIFICATION_{repo_path.name}_{timestamp}.md"
    verifier.save_report(verification_results, verification_path)

    # Display summary
    if verification_results['verification']['success']:
        print(f"\n✅ Migration Complete")
        print(f"   • {verification_results['actual']['files_changed']} files modified")
        print(f"   • {verification_results['actual']['total_lines_added']} lines added")
        print(f"   • {verification_results['actual']['total_lines_removed']} lines removed")
    else:
        print(f"\n⚠️  No files were changed")
        print(f"   Check if rules matched any code patterns")

    print(f"\n   📄 Execution Report: {output_path}")
    print(f"   📄 Verification Report: {verification_path}")
    print(f"   📂 Output: {migrated_repo_path}\n")

    return report_content
