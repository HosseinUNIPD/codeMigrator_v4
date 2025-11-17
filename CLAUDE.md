# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## ⚠️ CRITICAL DEVELOPMENT RULES

### Do NOT Create Documentation Files

**NEVER proactively create markdown documentation files (.md) when implementing features, unless explicitly requested by the user.**

This includes:
- ❌ GUIDE.md, DOCS.md, NOTES.md files
- ❌ Explanation or tutorial markdown files
- ❌ Architecture or design documentation files

**Only create .md files when the user explicitly says**: "create a README" or "write documentation"

### Code Quality and Testing

**ALWAYS test code after implementation:**

**Syntax verification (language-specific):**
- Python: `python -m py_compile file.py`
- JavaScript/Node.js: `node --check file.js` or `npm run lint`
- TypeScript: `tsc --noEmit file.ts`
- Java: `javac file.java` (or `mvn compile`)
- C/C++: `gcc -fsyntax-only file.c` or `clang -fsyntax-only`
- Shell scripts: `bash -n script.sh` or `shellcheck script.sh`

**Functional verification:**
- ✅ Test functions/classes actually work as intended
- ✅ Verify imports/dependencies resolve correctly
- ✅ Check CLI commands still function
- ✅ Run existing test suites if present

**Security practices:**
- ✅ Validate all user inputs
- ✅ Use parameterized queries for databases (never string concatenation)
- ✅ Sanitize file paths to prevent directory traversal
- ✅ Never log sensitive information (API keys, passwords)
- ✅ Use secure defaults (no hardcoded credentials)

**Code structure:**
- ✅ Keep functions under 50 lines when possible
- ✅ Keep classes focused on single responsibility
- ✅ Break down large functions into smaller, testable units
- ✅ Use descriptive names (not `foo`, `bar`, `temp`)

### Production-Ready Implementation

**DO NOT write placeholders or stubs:**
- ❌ No mock implementations
- ❌ No stub functions with `pass` or `TODO`
- ❌ No simulated/fake data generators
- ❌ No placeholder values (use real defaults or raise errors)
- ❌ No fallback logic unless explicitly requested

**Every implementation must be:**
- ✅ Fully functional and production-ready
- ✅ Complete with error handling
- ✅ Ready to run without modifications

### File Management

**When modifying files:**
- ✅ Edit the file directly (use Edit tool)
- ❌ NEVER create files with suffixes: `file_new.py`, `file_v2.py`, `file_backup.py`
- ❌ NEVER create files with prefixes: `new_file.py`, `updated_file.py`
- ❌ NEVER rename existing files unless explicitly asked

**When creating test scripts:**
- ❌ Do NOT create arbitrary test scripts unless explicitly requested
- ❌ Do NOT create `test.py`, `demo.py`, `example.py` proactively
- ✅ Only create tests when user asks: "write tests" or "create test script"

**Focus on direct implementation in existing files.**

---

## Project Overview

CodeMigrator is an **autonomous code migration system** powered by Claude AI. Core principle: **zero hardcoded migration logic** - all migration intelligence comes from Sonnet 4.5 agents interpreting markdown guidelines.

**Key characteristics:**
- Language-agnostic (works with any text-based programming language)
- Two-agent architecture: Plan Generator + Plan Executor
- Two-phase plan generation: Split rules → Generate per-rule plans
- Three-phase plan execution: Detection → Transformation → Summary
- Bulk operation optimization for 10+ files
- Optional syntax checking for Java projects

## Running Commands

Use the `codemigrator.sh` wrapper script (automatically sets PYTHONPATH):

```bash
# Initial setup (first time only)
./setup.sh  # Creates .venv, installs deps with pip
./codemigrator.sh setup  # Creates .env and config.json

# Generate migration plans
./codemigrator.sh generate-plan \
  -i guidelines/SSMS324_guideline.md \
  -s input_repos/kernelWithDependentLibraries \
  -o guidelines

# Execute migration plans
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo input_repos/kernelWithDependentLibraries \
  --check-syntax  # Optional: Enable Java syntax checking

# Show configuration
./codemigrator.sh config-show
```

**IMPORTANT:** This project uses **pip** for dependency management (NOT uv). Use `.venv/bin/pip` or activate with `source .venv/bin/activate`.

## Architecture: Plan Execution System

### Core Files

**`src/codemigrator/plan_generator.py`** - PLAN GENERATION ENGINE
- Two-phase approach: Split rules → Generate per-rule plans
- Uses Claude Agent SDK to generate lean migration plans (200-400 lines)
- Discovers AFTER examples from source repo and supporting materials
- Performs web searches for API documentation
- Generates one plan per rule with AFTER transformation examples

**`src/codemigrator/plan_executer.py`** - EXECUTION ENGINE
- Contains `EXECUTION_AGENT_PROMPT` defining the 3-phase workflow
- Executes plans using Claude Agent SDK with streaming
- Implements bulk operation optimization (sed/awk for 10+ files)
- Tracks real-time progress and tool usage statistics
- Copies repo to `migrated_output/[repo_name]/` (original never modified)
- All execution logic is in the prompt, not Python code

**`src/codemigrator/java_syntax_checker.py`** - Basic Syntax Validator
- Checks balanced delimiters (braces, brackets, parentheses)
- Detects missing semicolons
- Works without classpath (no Maven/Gradle needed)
- Triggered by `--check-syntax` flag

**`src/codemigrator/verifier.py`** - Post-Migration Verifier
- Compares original vs migrated repositories
- Validates actual changes match migration claims
- Generates verification reports

**`src/codemigrator/cli.py`** - Click CLI interface
**`src/codemigrator/config.py`** - Three-level config system

### The 3-Phase Execution Workflow

Each migration plan executes in **3 sequential phases**:

```
Phase 1: Detection (MANDATORY - Always runs first)
├─ Read the migration plan completely
├─ Run EXACTLY ONE grep command with ALL patterns combined
├─ Output: List of affected files
└─ Checkpoint: ✅ PHASE 1 COMPLETE

Phase 2: Transformation (Core execution)
├─ Decision: Use bulk operations (sed/awk) OR individual edits?
├─ IF 10+ files AND simple patterns → Bulk sed/awk (PREFERRED)
├─ IF <10 files OR complex patterns → Individual Edit tool
└─ Checkpoint: ✅ PHASE 2 COMPLETE

Phase 3: Summary (Required)
├─ Create SHORT summary file (max 100 lines)
├─ Save to: guidelines/MIGRATION_RULE_XX_SUMMARY.md
├─ Include: Files transformed, changes made, verification
└─ Checkpoint: ✅ PHASE 3 COMPLETE
```

**Critical:** Phases MUST execute sequentially. Agent must not stop between phases.

### Bulk Operation Optimization

**Decision process for Phase 2:**

1. **Check file count:** 10+ files → Consider bulk operations
2. **Check pattern complexity:**
   - SIMPLE (imports, package names, annotations) → Use bulk sed/awk
   - COMPLEX (method signatures, refactoring) → Use Edit tool

**SIMPLE patterns that MUST use bulk operations (10+ files):**
- Import statements: `javax.servlet` → `jakarta.servlet`
- Package renames: `com.old.package` → `com.new.package`
- Annotation updates: `@Inject` → `@jakarta.inject.Inject`
- Class/interface renames
- API method renames

**Example bulk command:**
```bash
sed -i 's/javax\.servlet/jakarta.servlet/g' $(grep -l "javax.servlet" --include="*.java" -r .)
```

**Performance impact:**
- Edit tool: 19 files × 2 turns = 38 turns, ~$0.50, ~2 minutes
- Bulk sed: 1 grep + 1 sed = 2 turns, ~$0.05, ~10 seconds
- **Result: 19x faster, 90% cheaper!**

### Tool Usage Statistics

The system tracks and displays detailed statistics:

```
📊 Tool Usage:
   • Bash: 2x
   • Edit: 0x
   • Read: 1x
   • Bulk edits (sed/awk): 19 files  ✅ Shows bulk operation efficiency!
   • Files affected: 19
```

**Key indicators:**
- ✅ **Good:** "Bulk edits (sed/awk): N files" present, low Edit count
- ❌ **Bad:** High Edit count (10+) for simple patterns, no bulk edits line

### Repository Protection

**ALL operations work on copies:**
- Input: `/path/to/original/repo` - **NEVER modified**
- Working: `./migrated_output/[repo_name]/` - **Fresh copy created every run**
- Agent CWD: Set to working copy
- Guarantee: Original code completely protected

## Java Syntax Checking

**Enable with `--check-syntax` flag:**

```bash
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo /path/to/java/repo \
  --check-syntax
```

**Features:**
- Real-time validation after each Edit operation
- End-of-plan validation of ALL modified files
- Checks balanced braces, brackets, parentheses
- Detects missing semicolons
- Works without classpath (no Maven/Gradle needed)
- Finds files changed by sed/awk (not just Edit tool)

**Output:**
```
Turn 42: Edit → Entity.java
         ⚠️  Syntax error in Entity.java:
            Line 15: Unclosed '{'

🔍 Running syntax check...
   📊 Total modified files: 237
   🔍 Checking syntax: 237 files...
   ✅ All 237 modified files passed basic syntax validation
```

**Note:** Only checks basic structure. Full type checking requires `mvn compile` on complete project.

## Configuration System

Three-level hierarchy:

1. **Defaults** (`src/codemigrator/config.py` - Pydantic models)
2. **config.json** (project settings)
3. **.env** (API keys - `ANTHROPIC_API_KEY` required)

**Key settings:**
- Model: `claude-sonnet-4-5-20250929` (Sonnet 4.5)
- Max turns: 1000 (plan execution)
- Exclude patterns: 53 patterns covering all major languages

## Development Guidelines

### When Modifying the Plan Executor

**Edit location:** `EXECUTION_AGENT_PROMPT` in `src/codemigrator/plan_executer.py` (starts line ~240)

**Must maintain:**
- 3-phase structure with clear completion markers
- Phase detection markers in sync with prompt
- Bulk operation decision process (10+ file threshold)
- Tool usage statistics tracking
- Continuous workflow instructions

**Test with:**
```bash
# Test bulk operations (should use sed for 10+ files)
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule/plan_rule_01.md \
  --repo input_repos/test_project

# Check statistics show bulk edits
grep "Bulk edits" logs/execution.log
```

### When Adding Features

- Prefer editing `plan_executer.py` over creating new files
- Maintain language-agnostic design
- Update completion markers if adding new phases
- Test phase detection logic
- Verify bulk operation threshold (10+ files)

### Testing Workflow

```bash
# 1. Test with small repo
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo input_repos/small_test

# 2. Verify phases complete sequentially (no stopping after Phase 1)

# 3. Check bulk operations used for 10+ files
grep "Bulk edit:" logs/*.log

# 4. Verify syntax checking (if enabled)
grep "Syntax check" logs/*.log

# 5. Check tool usage statistics
grep "📊 Tool Usage" logs/*.log
```

## Important Constraints

**DO NOT:**
- Hardcode any language-specific migration logic in Python code
- Skip the repository copy step (must work on copy)
- Use the original repo_path for Edit/Write operations
- Allow agent to stop between phases
- Use Edit tool for 10+ files with simple patterns (use sed/awk)

**DO:**
- Put all migration logic in markdown guidelines (agent-readable)
- Always work on the copy in `./migrated_output/[repo_name]/`
- Use bulk operations (sed/awk) for 10+ files with simple patterns
- Track bulk edit statistics for performance validation
- Enable syntax checking for Java projects with `--check-syntax`

## Recent Critical Improvements

### 1. Bulk Operation Optimization
Lowered threshold from 50+ to 10+ files for sed/awk operations. Result: 5-10x faster for migrations with 10-49 files.

### 2. Bulk Edit Statistics
Added tracking of bulk operations in statistics. Shows: `• Bulk edits (sed/awk): N files` to verify efficient execution.

### 3. Java Syntax Checking
Added opt-in syntax checking with `--check-syntax` flag. Works without classpath, checks all modified files.

### 4. AsyncIO Cleanup
Fixed RuntimeError by using natural loop completion instead of early return in async generators.

## Language Support

**Language-agnostic design:**
- No hardcoded language-specific logic
- File extension detection for comment syntax
- Works with any text-based programming language

Supported: Python, JavaScript/TypeScript, Java, Go, Rust, Ruby, C/C++, C#, and any text-based language.

## Documentation Files

- `README.md` - User-facing documentation
- `BULK_OPERATION_GUIDANCE.md` - Bulk operation decision process
- `BULK_EDIT_STATISTICS.md` - Statistics tracking explanation
- `BULK_OPERATION_THRESHOLD.md` - Why 10+ threshold

### Error Handling & Reliability

**Proper exception handling:**
- ✅ Catch specific exceptions (not bare `except:`)
- ✅ Provide actionable error messages with context
- ✅ Use try-finally for cleanup (close files, connections)
- ❌ Never silently swallow errors

**Defensive coding:**
- ✅ Validate function inputs at entry points
- ✅ Check file/path exists before operations
- ✅ Verify dependencies/imports are available
- ✅ Use standard library when possible (fewer dependencies)

### Efficiency & Cost Optimization

**Avoid wasteful patterns:**
- ✅ Read files ONCE (cache if needed multiple times)
- ✅ Use bulk operations for multiple similar changes
- ✅ Minimize redundant tool calls (plan before executing)
- ❌ Never read the same file multiple times in one task
- ❌ Never grep/search repeatedly for same patterns

**Incremental verification:**
- ✅ Test after each logical change (not just at the end)
- ✅ Fix immediately when tests fail (don't continue)
- ✅ Verify imports resolve after adding them

### Communication

**Ask before major changes:**
- ✅ Confirm approach for complex refactoring (>100 lines)
- ✅ Ask about architectural decisions when multiple valid options exist
- ✅ Verify assumptions when requirements are ambiguous
- ❌ Don't guess at user intent for critical decisions

