"""Plan Generator Agent - Transform initial rules into enhanced guideline with code examples."""

import os
import subprocess
import sys
from datetime import datetime
from pathlib import Path
from typing import Optional

from claude_agent_sdk import ClaudeAgentOptions, AssistantMessage, ResultMessage, TextBlock, query

from .config import get_config


def debug_print(msg: str):
    """Print debug message with immediate flush to show real-time progress."""
    print(msg, flush=True)
    sys.stdout.flush()
    sys.stderr.flush()


# Load the enhanced prompt (v2)
PLAN_GENERATOR_PROMPT = Path(__file__).parent.parent.parent / "prompt_v2_enhanced.md"


async def generate_enhanced_guideline(
    initial_rules_path: Path,
    source_repo_path: Path,
    output_dir: Path,
    auto_split: bool = True
) -> Optional[str]:
    """Generate enhanced guideline from initial rules.

    Args:
        initial_rules_path: Path to initial rule file (e.g., SSMS324_rules.md)
        source_repo_path: Path to source repository for BEFORE examples
        output_dir: Directory to save enhanced guideline
        auto_split: If True, automatically split into individual rule files

    Returns:
        Path to generated enhanced guideline, or None if failed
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
    if not PLAN_GENERATOR_PROMPT.exists():
        print(f"❌ ERROR: Prompt file not found: {PLAN_GENERATOR_PROMPT}")
        return None

    prompt_template = PLAN_GENERATOR_PROMPT.read_text()

    # Generate output filename early so we can include it in the prompt
    input_stem = initial_rules_path.stem.replace("_rules", "").replace("_guideline", "")
    migration_plan_filename = f"{input_stem}_migration_plan.md"

    # Prepare system message with context
    system_message = f"""{prompt_template}

---

# EXECUTION CONTEXT

## Input Files and Directories

**Rule Document**: `{initial_rules_path}`
- This is the concise rule document containing all migration rules
- You MUST read this file first to understand what rules need to be expanded

**Source Codebase**: `{source_repo_path}`
- This directory contains the BEFORE code (the old codebase being migrated)
- Use Grep/Glob to search for code patterns matching each rule
- Extract real code examples with file paths and line numbers

**Output File**: Use Write tool with this EXACT path:
```
{str((output_dir / migration_plan_filename).absolute())}
```

**CRITICAL PATH REQUIREMENTS:**
- ❌ DO NOT use relative path like "guidelines/SSMS324_migration_plan.md"
- ✅ MUST use the EXACT absolute path shown above
- ❌ DO NOT output text - system will reject it
- ✅ Copy the path EXACTLY as shown (it's absolute, not relative)

## YOUR TASK

Transform the concise rule document into a **comprehensive migration plan** with:

1. ✅ **Read the rule document** ({initial_rules_path.name}) completely
2. ✅ **For EACH rule** (all 32+ rules):
   - Use Grep to find BEFORE code examples in source codebase
   - Use WebSearch to find official documentation for AFTER examples
   - Create complete BEFORE/AFTER code transformation examples
   - Include file paths, line numbers, and URLs
3. ✅ **Generate OUTPUT**: 3,000-6,000+ lines minimum
4. ✅ **Add web search summary** at the end listing all official sources

## CRITICAL REQUIREMENTS

- ❌ DO NOT just copy the rules - you must ADD code examples
- ❌ DO NOT skip any rules - cover ALL rules in the document
- ❌ DO NOT output the plan as text in your responses - NEVER output large text blocks
- ❌ DO NOT try to build the document in memory and output it - this WILL crash
- ❌ DO NOT say "let me build the comprehensive document" - this exceeds token limits
- ✅ ONLY use the Write tool to save the file - NEVER output as text
- ✅ Build the content incrementally and Write it directly to the file
- ✅ EVERY rule must have BEFORE code from source codebase
- ✅ EVERY rule must have AFTER code from official documentation (with URLs)
- ✅ Use WebSearch for: Quarkus, Jakarta EE, Hibernate official docs
- ✅ Minimum 100+ official documentation URLs cited
- ✅ Final output should be 10-20x longer than the input rules
- ✅ Use Write tool with ABSOLUTE path: `{str((output_dir / migration_plan_filename).absolute())}`

**CRITICAL: If you try to output the migration plan as text, you will exceed token limits and crash!**
**The ONLY way to complete this task is to use the Write tool with the absolute path above.**

## WORKFLOW - SEQUENTIAL RULE PROCESSING

**DO NOT use TodoWrite, Task, or plan - Execute rules ONE BY ONE:**

**STEP 1**: Read the rule document: `{initial_rules_path}`

**STEP 2**: Process each rule sequentially (DO NOT stop early!):

**Rule 1: Tomcat → Quarkus**
- Grep for: tomcat config, web.xml
- WebSearch: "Quarkus 3.15 embedded server configuration"
- WebFetch: quarkus.io docs

**Rule 2: Java EE → Jakarta EE namespace**
- Grep for: javax.* imports
- WebSearch: "Jakarta EE 10 namespace migration"
- WebFetch: jakarta.ee specs

**Rule 3-8: JPA/Hibernate** (Process EACH rule)
- Grep for each: @Entity, @Table, persistence.xml, etc.
- WebSearch for each: specific Jakarta Persistence / Hibernate 6.5 features
- WebFetch: jakarta.ee/persistence, hibernate.org docs

**Rule 9-15: JAX-RS REST**
- Grep: @Path, @GET, @POST, etc.
- WebSearch: Jakarta RESTful WS 3.1
- WebFetch: jakarta.ee/restful-ws

**Rule 16-20: SOAP Web Services**
- Grep: @WebService, @SOAPBinding
- WebSearch: Jakarta XML Web Services
- WebFetch: jakarta.ee/xml-ws

**Rule 21-25: JSF/Faces**
- Grep: faces-config.xml, @ManagedBean
- WebSearch: Jakarta Faces 4.0, Quarkus MyFaces
- WebFetch: jakarta.ee/faces, quarkus.io/myfaces

**Rule 26-32: Other migrations** (Connection pool, Cache, TLS, Testing, etc.)
- Process EACH remaining rule
- Grep + WebSearch + WebFetch for EACH

**STEP 3**: Use Write tool to save the plan

**⚠️ CRITICAL**: After gathering all information, you MUST use Write tool:

```python
Write(
  file_path="{str((output_dir / migration_plan_filename).absolute())}",
  content="... complete 3000-6000 line migration plan content ..."
)
```

**DO NOT**:
- ❌ Output the plan as text in your response (will crash with EPIPE error!)
- ❌ Say "let me build the comprehensive document" (causes token limit crash!)
- ❌ Try to show the content to me (I cannot see it, use Write tool!)

**MUST DO**:
- ✅ Build content in memory silently
- ✅ Use Write tool with absolute path above
- ✅ After Write succeeds, output: "✅ Migration plan written successfully"

**CRITICAL REQUIREMENTS:**
- Process ALL 32+ rules (not just a few!)
- Do 3-5+ WebSearch calls per rule (target: 100-150 total searches)
- Do NOT use TodoWrite or Task tools
- Do NOT output the plan as text - ONLY use Write tool
- Your task is INCOMPLETE until Write tool saves the file
- If you output plan as text, you WILL get "Error: write EPIPE" and CRASH

**START NOW**: Read {initial_rules_path.name}, process ALL 32 rules, then Write the file.
"""

    print(f"\n🚀 Migration Plan Generator (Enhanced V2 with Web Search)")
    print(f"   📖 Initial Rules: {initial_rules_path.name}")
    print(f"   📁 Source Repo: {source_repo_path.name}")
    print(f"   📂 Output Dir: {output_dir}")
    print(f"   🤖 Model: Sonnet 4.5")
    print(f"   📚 Prompt: prompt_v2_enhanced.md")
    print(f"   🎯 Expected Output: 3,000-6,000+ lines with code examples\n")

    # Resolve paths to absolute before changing directory
    output_dir = output_dir.resolve()
    initial_rules_path = initial_rules_path.resolve()
    source_repo_path = source_repo_path.resolve()

    # Change to source repository directory for file access
    original_cwd = os.getcwd()
    try:
        os.chdir(source_repo_path)

        # Configure agent tools - CRITICAL: Include WebSearch and WebFetch for documentation
        allowed_tools = [
            "Read",      # Read files from source codebase
            "Grep",      # Search for code patterns
            "Glob",      # Find files by pattern
            "Bash",      # Run shell commands if needed
            "WebSearch", # Search for official documentation (Quarkus, Jakarta, Hibernate)
            "WebFetch",  # Fetch content from documentation URLs
            "Write"      # Write the migration plan file
        ]

        # Explicitly disallow TodoWrite and Task - they cause agent to waste turns
        # - TodoWrite: Agent was spending 6 turns creating todos instead of processing rules
        # - Task: Agent should not launch sub-agents for this task (Turn 55 attempt)
        disallowed_tools = [
            "TodoWrite",  # Agent should not create todos, just execute the task directly
            "Task"        # Agent should not launch sub-agents, just process rules directly
        ]

        # Configure agent options
        options = ClaudeAgentOptions(
            allowed_tools=allowed_tools,
            disallowed_tools=disallowed_tools,
            model="claude-sonnet-4-5-20250929",  # Sonnet 4.5
            max_turns=5000,  # High limit to process all rules comprehensively
            debug_stderr=True,  # Enable real-time debug output
            include_partial_messages=True  # Get streaming updates
        )

        # Show enabled and disabled tools
        debug_print(f"   🔧 Enabled Tools: {', '.join(allowed_tools)}")
        debug_print(f"   🚫 Disabled Tools: {', '.join(disallowed_tools)}")
        debug_print(f"   🐛 Debug mode: ENABLED (real-time output)\n")

        # Execute agent
        print("📋 Generating comprehensive migration plan...")
        print("   ⏳ This will take 5-15 minutes for:")
        print("      • Reading all rules")
        print("      • Searching source code for BEFORE examples")
        print("      • Web searching official docs for AFTER examples")
        print("      • Generating 3,000-6,000+ lines of code transformations\n")

        # Execute agent - NO FALLBACKS, agent MUST use Write tool
        turn_count = 0
        tool_uses = {}
        last_activity = ""

        async for message in query(prompt=system_message, options=options):
            # Count turns and track tool usage
            if isinstance(message, AssistantMessage):
                turn_count += 1
                turn_output = f"   Turn {turn_count:4d}:"

                # Track what the agent is doing
                has_output = False

                # Debug: Print the actual block structure (first time only)
                if turn_count == 1:
                    debug_print(f"   🐛 DEBUG: Message has {len(message.content)} blocks")
                    for idx, block in enumerate(message.content):
                        debug_print(f"   🐛 Block {idx}: type={type(block).__name__}, attrs={dir(block)[:5]}")

                for block in message.content:
                    # Try different ways to detect tool use
                    block_type = getattr(block, 'type', None) or type(block).__name__

                    # Check if it's a tool use block
                    if block_type == 'tool_use' or hasattr(block, 'name'):
                        tool_name = getattr(block, 'name', 'Unknown')
                        tool_uses[tool_name] = tool_uses.get(tool_name, 0) + 1

                        # Get tool arguments for context
                        tool_args = ""
                        block_input = getattr(block, 'input', {})
                        if block_input:
                            if tool_name == 'Read' and 'file_path' in block_input:
                                tool_args = f" → {Path(block_input['file_path']).name}"
                            elif tool_name == 'Write' and 'file_path' in block_input:
                                tool_args = f" → {Path(block_input['file_path']).name}"
                            elif tool_name == 'Grep' and 'pattern' in block_input:
                                tool_args = f" → '{block_input['pattern'][:50]}'"
                            elif tool_name == 'WebSearch' and 'query' in block_input:
                                tool_args = f" → '{block_input['query'][:60]}'"
                            elif tool_name == 'WebFetch' and 'url' in block_input:
                                url = block_input['url']
                                tool_args = f" → {url[:70]}..."
                            elif tool_name == 'Bash' and 'command' in block_input:
                                cmd = block_input['command']
                                tool_args = f" → {cmd[:80]}..."
                            elif tool_name == 'Glob' and 'pattern' in block_input:
                                tool_args = f" → {block_input['pattern']}"

                        debug_print(f"{turn_output} 🔧 {tool_name}{tool_args}")
                        last_activity = tool_name
                        has_output = True
                        turn_output = " " * 17  # Indent for multiple tools in same turn

                    # Check if it's text
                    elif block_type == 'text' or isinstance(block, TextBlock):
                        text_content = getattr(block, 'text', '')
                        if text_content:
                            text_preview = text_content[:100].replace('\n', ' ').strip()
                            if text_preview:
                                debug_print(f"{turn_output} 💭 {text_preview}...")
                                has_output = True

                # If nothing significant, just show turn number
                if not has_output:
                    debug_print(f"{turn_output} ... (no tool use or text)")

            # ResultMessage provides session metadata
            elif isinstance(message, ResultMessage):
                print(f"\n   ✅ Agent session complete")
                print(f"   💰 Cost: ${message.total_cost_usd or 0:.4f}")
                print(f"   ⏱️  Duration: {message.duration_ms}ms")
                print(f"   🔄 Turns used: {turn_count}/{5000}")
                print(f"\n   📊 Tool Usage Summary:")
                for tool_name, count in sorted(tool_uses.items()):
                    print(f"      • {tool_name}: {count}x")
                if last_activity:
                    print(f"   📌 Last activity: {last_activity}")

        # Verify agent wrote the file as instructed
        print(f"\n🔍 Verifying output...")
        output_dir.mkdir(parents=True, exist_ok=True)
        guideline_path = output_dir / migration_plan_filename

        print(f"   📂 Checking for file: {guideline_path.name}")
        print(f"   📁 In directory: {guideline_path.parent}")

        if not guideline_path.exists():
            print(f"   ❌ File NOT found\n")
            print("❌ FAILURE: Agent did not write the migration plan file")
            print(f"   Expected file: {guideline_path}")
            print(f"   Turns used: {turn_count}/{5000}")

            # Debug: Check if file was written elsewhere
            print(f"\n   🔎 Searching for migration plan files...")
            potential_files = list(output_dir.glob("*migration*.md"))
            if potential_files:
                print(f"   Found these files:")
                for f in potential_files:
                    print(f"      • {f.name}")
            else:
                print(f"   No migration plan files found in {output_dir}")

            # Check if Write tool was used at all
            if 'Write' not in tool_uses:
                print(f"\n   ⚠️  ROOT CAUSE: Write tool was NEVER used!")
                print(f"   💡 Agent may not understand the Write tool instruction")
            elif turn_count >= 5000:
                print(f"\n   ⚠️  ROOT CAUSE: Hit max turns limit")
                print(f"   💡 The task is too large for a single agent session")
                print(f"   💡 SOLUTION: Process fewer rules at once")
            else:
                print(f"\n   ⚠️  ROOT CAUSE: Agent used Write tool {tool_uses.get('Write', 0)}x but file not found")
                print(f"   💡 Agent may have written to wrong path or encountered an error")

            return None

        # Success - agent used Write tool correctly
        print(f"   ✅ File found!")
        guideline_content = guideline_path.read_text()
        print(f"   📏 File size: {len(guideline_content):,} characters")

        print(f"\n✅ Migration Plan Generated")
        print(f"   📄 Saved to: {guideline_path}")
        print(f"   📊 Size: {len(guideline_content):,} characters")
        print(f"   📏 Lines: {len(guideline_content.splitlines()):,}\n")

        # Auto-split into rule files if requested
        if auto_split:
            print("📂 Auto-splitting migration plan into individual rule files...")
            print(f"   📁 Target directory: {output_dir / 'plan_split'}\n")
            split_script = Path(__file__).parent.parent.parent / "split_guidelines.py"

            if split_script.exists():
                try:
                    result = subprocess.run(
                        [sys.executable, str(split_script), str(guideline_path)],
                        cwd=Path(__file__).parent.parent.parent,
                        capture_output=True,
                        text=True
                    )

                    if result.returncode == 0:
                        print("✅ Successfully split into individual rule files")
                        print(f"\n{result.stdout}")
                    else:
                        print(f"⚠️  Split script failed: {result.stderr}")
                except Exception as e:
                    print(f"⚠️  Could not run split script: {e}")
            else:
                print(f"⚠️  Split script not found: {split_script}")

        return str(guideline_path)

    finally:
        os.chdir(original_cwd)
