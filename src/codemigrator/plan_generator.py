"""Plan Generator - Two-Phase Approach: Split Rules → Generate Per-Rule Plans

Phase 1: Split guideline into individual rule files (one rule with all subrules)
Phase 2: Process each rule file separately to generate detailed migration plan with web search

This approach solves the token limit and scope issues by breaking the massive task into manageable pieces.
"""

import os
import re
import sys
from datetime import datetime
from pathlib import Path
from typing import List, Optional, Tuple

from claude_agent_sdk import ClaudeAgentOptions, AssistantMessage, ResultMessage, TextBlock, query

from .config import get_config


def debug_print(msg: str):
    """Print debug message with immediate flush to show real-time progress."""
    print(msg, flush=True)
    sys.stdout.flush()
    sys.stderr.flush()


def split_guideline_into_rules(guideline_path: Path, output_dir: Path) -> List[Path]:
    """Split guideline into individual rule files.

    Args:
        guideline_path: Path to the complete guideline file
        output_dir: Directory to save individual rule files

    Returns:
        List of paths to individual rule files
    """
    print(f"\n📋 Phase 1: Splitting guideline into individual rules...")
    print(f"   📖 Source: {guideline_path.name}")
    print(f"   📂 Output: {output_dir}\n")

    # Create output directory
    output_dir.mkdir(parents=True, exist_ok=True)

    # Read guideline content
    content = guideline_path.read_text()

    # Split by ## Rule markers
    sections = re.split(r'(^## Rule \d+:.*?$)', content, flags=re.MULTILINE)

    # Extract header (content before first rule)
    header = sections[0] if len(sections) > 0 else ""

    # Pair up rule titles with their content
    rule_files = []
    for i in range(1, len(sections), 2):
        if i + 1 < len(sections):
            rule_title = sections[i].strip()  # "## Rule N: Title"
            rule_content = sections[i + 1]
        else:
            rule_title = sections[i].strip()
            rule_content = ""

        # Stop if we hit documentation references section
        if "Official Documentation References" in rule_content:
            parts = rule_content.split("## Official Documentation References", 1)
            rule_content = parts[0]
            break

        # Extract rule number and name
        rule_num_match = re.match(r'## Rule (\d+):\s*(.*)', rule_title)
        if not rule_num_match:
            print(f"   ⚠️  Warning: Could not extract rule number from: {rule_title}")
            continue

        rule_num = int(rule_num_match.group(1))
        rule_name = rule_num_match.group(2)

        # Create sanitized filename
        title_part = rule_name.lower()
        title_part = re.sub(r'[^a-z0-9]+', '_', title_part)
        title_part = title_part.strip('_')

        filename = f"rule_{rule_num:02d}_{title_part}.md"
        output_path = output_dir / filename

        # Create file content with metadata for Phase 2
        file_content = f"""# Rule {rule_num}: {rule_name}

{rule_content.strip()}

---

## Metadata

**Rule Number**: {rule_num}
**Rule Name**: {rule_name}
**Source Guideline**: `{guideline_path.name}`
**Generated**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}

This is a single-rule extract for detailed migration plan generation.
"""

        # Write the file
        output_path.write_text(file_content)
        rule_files.append(output_path)

        lines = len(rule_content.strip().splitlines())
        print(f"   ✅ Rule {rule_num:2d}: {filename} ({lines} lines)")

    print(f"\n   📊 Total: {len(rule_files)} rule files created\n")
    return rule_files


# Load the plan generator prompt from external file
PLAN_GENERATOR_PROMPT_PATH = Path(__file__).parent.parent.parent / "prompts" / "plan_generator_prompt.md"

# Lazy load prompt (loaded once when first needed)
_plan_generator_prompt_cache = None

def get_plan_generator_prompt() -> str:
    """Load and cache the plan generator prompt."""
    global _plan_generator_prompt_cache
    if _plan_generator_prompt_cache is None:
        if not PLAN_GENERATOR_PROMPT_PATH.exists():
            raise FileNotFoundError(f"Plan generator prompt not found: {PLAN_GENERATOR_PROMPT_PATH}")
        _plan_generator_prompt_cache = PLAN_GENERATOR_PROMPT_PATH.read_text()
    return _plan_generator_prompt_cache


async def generate_plan_for_single_rule(
    rule_path: Path,
    source_repo_path: Path,
    output_path: Path,
    config,
    supporting_materials_path: Optional[Path] = None
) -> bool:
    """Generate detailed migration plan for a single rule.

    Args:
        rule_path: Path to individual rule file
        source_repo_path: Path to source repository
        output_path: Path where migration plan will be saved
        config: Configuration object
        supporting_materials_path: Optional path to supporting materials directory

    Returns:
        True if successful, False otherwise
    """
    # Extract rule number from filename
    rule_match = re.match(r'rule_(\d+)_.*\.md', rule_path.name)
    rule_num = int(rule_match.group(1)) if rule_match else 0

    print(f"\n📋 Processing Rule {rule_num:2d}: {rule_path.stem}")
    print(f"   📁 Source: {source_repo_path.name}")
    if supporting_materials_path:
        print(f"   📚 Supporting Materials: {supporting_materials_path.name}")
    print(f"   💾 Output: {output_path.name}\n")

    # Prepare supporting materials base path for intelligent discovery
    supporting_materials_base_path = Path.cwd() / "supporting_materials"

    # Load prompt template from external file and format with context
    prompt_template = get_plan_generator_prompt()
    prompt = prompt_template.format(
        rule_path=rule_path,
        source_repo_path=source_repo_path,
        supporting_materials_base_path=supporting_materials_base_path,
        output_path=str(output_path.absolute())
    )

    # Configure tools
    allowed_tools = [
        "Read",       # Read rule file and source files
        "Grep",       # Search source code
        "Glob",       # Find files
        "Bash",       # Shell commands if needed
        "WebSearch",  # Search for official docs
        "WebFetch",   # Fetch documentation pages
        "Write"       # Write the migration plan
    ]

    disallowed_tools = [
        "TodoWrite",  # No planning overhead
        "Task"        # No sub-agents
    ]

    # Configure agent
    options = ClaudeAgentOptions(
        allowed_tools=allowed_tools,
        disallowed_tools=disallowed_tools,
        model="claude-sonnet-4-5-20250929",
        max_turns=500,  # Reasonable for one rule
        debug_stderr=True,
        include_partial_messages=True
    )

    # Change to source repo directory for file access
    original_cwd = os.getcwd()
    try:
        os.chdir(source_repo_path)

        # Execute agent
        turn_count = 0
        tool_uses = {}
        last_ws_count = 0  # Track WebSearch batches

        async for message in query(prompt=prompt, options=options):
            if isinstance(message, AssistantMessage):
                turn_count += 1
                turn_output = f"   Turn {turn_count:4d}:"

                has_output = False
                for block in message.content:
                    block_type = getattr(block, 'type', None) or type(block).__name__

                    if block_type == 'tool_use' or hasattr(block, 'name'):
                        tool_name = getattr(block, 'name', 'Unknown')
                        tool_uses[tool_name] = tool_uses.get(tool_name, 0) + 1

                        # Track WebSearch batches
                        if tool_name == 'WebSearch':
                            current_ws_count = tool_uses.get('WebSearch', 0)
                            if current_ws_count > last_ws_count and current_ws_count % 5 == 0:
                                # Show batch completion every 5 searches
                                batch_num = current_ws_count // 5
                                debug_print(f"   {'':>14} 📊 WebSearch Batch {batch_num} complete ({current_ws_count} total)")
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
                                # Extract domain for brevity
                                from urllib.parse import urlparse
                                domain = urlparse(url).netloc
                                path = urlparse(url).path[:40]
                                tool_args = f" → {domain}{path}"
                            elif tool_name == 'Bash' and 'command' in block_input:
                                cmd = block_input['command'][:70]
                                tool_args = f" → cmd '{cmd}'"

                        debug_print(f"{turn_output} 🔧 {tool_name}{tool_args}")
                        has_output = True
                        turn_output = " " * 17

                if not has_output:
                    debug_print(f"{turn_output} 💭 Thinking...")

            elif isinstance(message, ResultMessage):
                print(f"\n   ✅ Agent session complete")
                print(f"   💰 Cost: ${message.total_cost_usd or 0:.4f}")
                print(f"   🔄 Turns: {turn_count}")
                print(f"\n   📊 Tool Usage:")
                for tool_name, count in sorted(tool_uses.items()):
                    print(f"      • {tool_name}: {count}x")

        # Verify output file was created
        if output_path.exists():
            content = output_path.read_text()
            lines = len(content.splitlines())
            chars = len(content)
            print(f"\n   ✅ Migration plan created: {lines} lines, {chars:,} chars\n")
            return True
        else:
            print(f"\n   ❌ Migration plan NOT created\n")
            return False

    finally:
        os.chdir(original_cwd)


async def generate_enhanced_guideline(
    initial_rules_path: Path,
    source_repo_path: Path,
    output_dir: Path,
    process_rules: Optional[List[int]] = None,
    supporting_materials_path: Optional[Path] = None
) -> Optional[Path]:
    """Generate enhanced migration plans using two-phase approach.

    Phase 1: Split guideline into individual rule files
    Phase 2: Process each rule separately to generate detailed plans

    Args:
        initial_rules_path: Path to initial guideline file
        source_repo_path: Path to source repository
        output_dir: Directory to save outputs
        process_rules: Optional list of specific rule numbers to process (e.g., [1, 2, 8])
                      If None, processes all rules
        supporting_materials_path: Optional path to supporting materials directory

    Returns:
        Path to combined migration plan, or None if failed
    """
    config = get_config()

    # Validate API key
    if not config.validate_api_key():
        print("❌ ERROR: ANTHROPIC_API_KEY not configured!")
        return None

    # Set API key
    if config.anthropic_api_key:
        os.environ["ANTHROPIC_API_KEY"] = config.anthropic_api_key

    # Default supporting materials path
    if supporting_materials_path is None:
        supporting_materials_path = Path.cwd() / "supporting_materials" / "SSMS4"

    print(f"\n🚀 Migration Plan Generator V3 (Two-Phase Approach)")
    print(f"   📖 Input: {initial_rules_path.name}")
    print(f"   📁 Source Repo: {source_repo_path.name}")
    if supporting_materials_path.exists():
        print(f"   📚 Supporting Materials: {supporting_materials_path}")
    print(f"   📂 Output: {output_dir}\n")

    # Resolve paths
    output_dir = output_dir.resolve()
    initial_rules_path = initial_rules_path.resolve()
    source_repo_path = source_repo_path.resolve()

    # Phase 1: Split into individual rules
    rules_dir = output_dir / "rules_split"
    rule_files = split_guideline_into_rules(initial_rules_path, rules_dir)

    if not rule_files:
        print("❌ No rules found in guideline")
        return None

    # Filter rules if requested
    if process_rules:
        rule_files = [
            rf for rf in rule_files
            if any(rf.name.startswith(f"rule_{num:02d}_") for num in process_rules)
        ]
        print(f"   📌 Processing {len(rule_files)} selected rules: {process_rules}\n")

    # Phase 2: Process each rule
    plans_dir = output_dir / "plans_per_rule"
    plans_dir.mkdir(parents=True, exist_ok=True)

    print(f"📋 Phase 2: Generating detailed migration plans...")
    print(f"   📂 Output: {plans_dir}")
    print(f"   🔢 Total rules: {len(rule_files)}\n")

    successful_plans = []
    failed_rules = []

    for idx, rule_file in enumerate(rule_files, 1):
        # Extract rule number
        rule_match = re.match(r'rule_(\d+)_.*\.md', rule_file.name)
        rule_num = int(rule_match.group(1)) if rule_match else idx

        # Generate output path
        plan_filename = f"plan_rule_{rule_num:02d}.md"
        plan_path = plans_dir / plan_filename

        print(f"{'='*80}")
        print(f"Processing Rule {rule_num} ({idx}/{len(rule_files)})")
        print(f"{'='*80}")

        try:
            success = await generate_plan_for_single_rule(
                rule_path=rule_file,
                source_repo_path=source_repo_path,
                output_path=plan_path,
                config=config,
                supporting_materials_path=supporting_materials_path
            )

            if success:
                successful_plans.append(plan_path)
            else:
                failed_rules.append(rule_num)

        except Exception as e:
            print(f"\n   ❌ Error processing rule {rule_num}: {e}\n")
            failed_rules.append(rule_num)

    # Summary
    print(f"\n{'='*80}")
    print(f"SUMMARY")
    print(f"{'='*80}")
    print(f"   ✅ Successful: {len(successful_plans)}/{len(rule_files)} rules")
    if failed_rules:
        print(f"   ❌ Failed: {failed_rules}")

    # Combine all plans into one file
    if successful_plans:
        combined_path = output_dir / f"{initial_rules_path.stem}_COMPLETE_PLAN.md"

        print(f"\n📝 Combining all plans into: {combined_path.name}")

        combined_content = f"""# Complete Migration Plan

Generated from: {initial_rules_path.name}
Source Repository: {source_repo_path.name}
Generated: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}
Total Rules: {len(successful_plans)}

---

"""

        for plan_path in sorted(successful_plans):
            content = plan_path.read_text()
            combined_content += f"\n{content}\n\n{'='*80}\n\n"

        combined_path.write_text(combined_content)

        total_lines = len(combined_content.splitlines())
        total_chars = len(combined_content)
        print(f"   ✅ Combined plan: {total_lines:,} lines, {total_chars:,} chars\n")

        return combined_path

    return None
