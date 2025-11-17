# CodeMigrator

Autonomous code migration system powered by Claude AI Sonnet 4.5. Zero hardcoded migration logic—all intelligence comes from markdown guidelines.

## Core Concept

**Language-agnostic** migration engine where:

- Migration rules → Markdown guidelines
- Two AI agents: Plan Generator + Plan Executor
- Works on copies (original code never modified)
- Bulk operations for speed (10+ files: sed/awk, <10 files: individual edits)

## Quick Start

```bash
# 1. Setup (first time only)
./setup.sh                           # Creates .venv, installs dependencies
./codemigrator.sh setup              # Creates .env and config.json

# 2. Add your API key to .env
echo 'ANTHROPIC_API_KEY=your-key-here' >> .env

# 3. Generate migration plans
./codemigrator.sh generate-plan \
  -i guidelines/SSMS324_guideline.md \
  -s input_repos/your-project \
  -o guidelines

# 4. Execute migration
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo input_repos/your-project \
  --check-syntax  # Optional: Enable Java syntax checking
```

**Output:** `migrated_output/your-project/` contains transformed code.

## How It Works

### 1. Plan Generation (Two-Phase)

**Split → Generate** approach creates one lean plan per rule (200-400 lines).

```bash
./codemigrator.sh generate-plan \
  -i guidelines/your_guideline.md \
  -s input_repos/your-project \
  -o guidelines \
  --rules 1,2,5  # Optional: specific rules only
```

**Process:**

1. Splits guideline into individual rules
2. Discovers AFTER examples from source code and supporting materials
3. Searches API documentation (web search)
4. Generates executable migration plan per rule

**Output:**

- `guidelines/rules_split/` - Individual rule files
- `guidelines/plans_per_rule/` - Executable plans (200-400 lines each)
- `guidelines/*_COMPLETE_PLAN.md` - Combined plan

### 2. Plan Execution (Three-Phase)

Each plan executes in **3 sequential phases**:

```bash
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo input_repos/your-project
```

**Phase 1: Detection** - Single grep with all patterns → List affected files

**Phase 2: Transformation** - Bulk sed/awk (10+ files) OR Edit tool (<10 files)

**Phase 3: Summary** - Generate short summary (max 100 lines)

**Output:**

- `migrated_output/[repo]/` - Transformed code
- `reports/MIGRATION_REPORT_*.md` - Migration report
- `guidelines/MIGRATION_RULE_XX_SUMMARY.md` - Per-rule summaries

## Performance: Bulk Operations

**Automatic optimization for simple patterns:**

| Method | Files | Turns | Cost | Time |
|--------|-------|-------|------|------|
| Edit tool | 19 | 38 | $0.50 | 2 min |
| Bulk sed | 19 | 2 | $0.05 | 10 sec |
| **Improvement** | - | **19x** | **90%** | **12x** |

**Simple patterns** (uses bulk sed/awk):

- Import statements: `javax.servlet` → `jakarta.servlet`
- Package renames: `com.old` → `com.new`
- Annotations: `@Inject` → `@jakarta.inject.Inject`

**Complex patterns** (uses Edit tool):

- Method signature changes
- Multi-line refactoring
- Context-dependent transformations

## Optional: Java Syntax Checking

Enable basic syntax validation (balanced braces, semicolons):

```bash
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo input_repos/java-project \
  --check-syntax
```

**Note:** Only checks basic structure. Full type checking requires `mvn compile`.

## Configuration

View current settings:

```bash
./codemigrator.sh config-show
```

**Configuration hierarchy:**

1. **Defaults** - `src/codemigrator/config.py` (Pydantic models)
2. **Project** - `config.json` (project settings)
3. **Secrets** - `.env` (API keys)

**Key settings:**

- Model: `claude-sonnet-4-5-20250929` (Sonnet 4.5)
- Max turns: 1000 per plan execution
- Temperature: 0.0 (deterministic)
- Exclude patterns: 53 patterns (node_modules, .git, etc.)

## Custom Models (Optional)

Use a fine-tuned model for organization-specific patterns:

```json
// config.json
{
  "model_name": "claude-sonnet-4-5-20250929:your-org:custom-model"
}
```

**When to use:**

- ✅ 50+ similar migrations
- ✅ Organization-specific code patterns
- ❌ Ad-hoc migrations (default model is better)

## Requirements

- Python 3.11+
- Anthropic API key (Sonnet 4.5 access)
- Source repository (any text-based language)
- Migration guidelines (markdown format)

## Architecture

**Key files:**

- `src/codemigrator/plan_generator.py` - Plan generation engine
- `src/codemigrator/plan_executer.py` - Execution engine (3-phase workflow)
- `src/codemigrator/java_syntax_checker.py` - Basic syntax validator
- `src/codemigrator/cli.py` - CLI interface

**Design principles:**

- Language-agnostic (no hardcoded migration logic)
- Agent-driven (all logic in markdown guidelines)
- Repository protection (always work on copies)
- Performance-optimized (bulk operations for 10+ files)

## Example: Jakarta EE Migration

```bash
# Generate plans from guideline
./codemigrator.sh generate-plan \
  -i guidelines/SSMS324_guideline.md \
  -s input_repos/legacy-javaee-app \
  -o guidelines

# Execute migration with syntax checking
./codemigrator.sh execute-plan \
  --rules guidelines/plans_per_rule \
  --repo input_repos/legacy-javaee-app \
  --check-syntax

# Result: migrated_output/legacy-javaee-app/ contains Jakarta EE code
```

## Documentation

- `CLAUDE.md` - Complete architecture & development guide
- `guidelines/SSMS324_guideline.md` - Example Jakarta EE migration rules
- `BULK_OPERATION_GUIDANCE.md` - Bulk operation decision process
- `BULK_EDIT_STATISTICS.md` - Statistics tracking details

## License

MIT
# codeMigrator_v4-
