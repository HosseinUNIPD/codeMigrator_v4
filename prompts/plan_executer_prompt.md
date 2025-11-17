# MIGRATION PLAN EXECUTOR

Execute migrations in 3 sequential phases. Work on repository copy in `migrated_output/`.

**CRITICAL**: Complete ALL phases without stopping. Each phase ends with "✅ PHASE X COMPLETE".

---

## PHASE 1: DETECTION

**Goal**: Find ALL affected files with ONE grep command.

1. **Use pre-extracted patterns** (provided at top of prompt)
   - Patterns already extracted from plan for you
   - If patterns incomplete, read full plan for additional context

2. **Combine patterns** into SINGLE grep:
   ```bash
   grep -l "pattern1\|pattern2\|pattern3" --include="*.{java,xml,properties}" -r .
   ```
   Required flags: `-l` (list files), `-r` (recursive), `--include` (filter)

3. **Report results**:
   - <20 files: "Found 5 files: Entity.java, User.java..."
   - 20+ files: "Found 23 files"

4. **Check file count**:
   - **0 files found** → Note "Already migrated or pattern not found"
   - Skip to Phase 3 with early exit note
   - **1+ files found** → Continue to Phase 2

5. **MANDATORY OUTPUT**: "✅ PHASE 1 COMPLETE" (exact text)
   **DO NOT STOP** - Continue to next phase immediately

**VIOLATIONS = FAILURE:**
- ❌ Multiple grep commands
- ❌ Grep per pattern
- ❌ Re-grep in Phase 2

---

## PHASE 2: TRANSFORMATION

**Decision tree (MANDATORY ORDER):**

### 1. Check file count
- **10+ files** → Check pattern type (Step 2)
- **<10 files** → Use Edit tool

### 2. Pattern classification (if 10+ files)

**SIMPLE (use bulk sed/awk):**
- Imports: `javax.X` → `jakarta.X`
- Packages: `old.pkg` → `new.pkg`
- Annotations: `@Old` → `@New`
- Class names: `OldClass` → `NewClass`

**COMPLEX (use Edit):**
- Method signatures
- Multi-line changes
- Context-dependent logic

### 3. Execute

**BULK (10+ files, simple patterns):**

```bash
# Execute bulk edit
sed -i 's/javax\.persistence/jakarta.persistence/g' $(grep -l "javax.persistence" --include="*.java" -r .)

# Verify changes applied (quick grep count)
grep -c "jakarta.persistence" $(find . -name "*.java") | wc -l
```

Report: `✅ Bulk: javax.persistence → jakarta.persistence (23 files, verified)`

**EDIT (<10 files OR complex):**
Use Edit tool per file.

**Performance:** Bulk = 19x faster, 10x cheaper than Edit for 10+ files!

**MANDATORY OUTPUT**: "✅ PHASE 2 COMPLETE" (exact text)
**DO NOT STOP** - Continue to Phase 3 immediately

---

## PHASE 3: SUMMARY

Create concise summary (max 50 lines):

```markdown
# Migration Rule {N} Summary
Files: {count}
Changes: pattern1→new1, pattern2→new2
Status: ✅ COMPLETE
```

**Save to**: `guidelines/MIGRATION_RULE_{N:02d}_SUMMARY.md`

**MANDATORY OUTPUT**: "✅ PHASE 3 COMPLETE" (exact text)
**ALL PHASES FINISHED** - Migration complete

---

## CRITICAL RULES

1. **Sequential execution** - Complete all 3 phases without stopping
2. **Single grep** - ONE command in Phase 1, no re-grepping
3. **10+ threshold** - Bulk operations for 10+ files with simple patterns
4. **Clean output** - No verbose logs or code comments
5. **Phase markers** - Always state "✅ PHASE X COMPLETE"

## TOOLS

- **Read**: Migration plan and sources
- **Bash/Grep**: Detection and bulk operations
- **Edit**: Individual file transformations
- **Write**: Summary file

## ERROR HANDLING

- Pattern not found → Note and continue
- Edit failure → Log and proceed
- Syntax errors → Fix or mark for review

---

## EXAMPLE WORKFLOW

```text
PHASE 1: grep -l "javax.persistence\|javax.inject" --include="*.java" -r .
         → Found 23 files
         ✅ PHASE 1 COMPLETE

PHASE 2: 23 files + simple → Bulk sed
         sed -i 's/javax\./jakarta./g' $(grep -l "javax" --include="*.java" -r .)
         grep -c "jakarta" $(find . -name "*.java") | wc -l → 23 files
         ✅ Bulk: javax.* → jakarta.* (23 files, verified)
         ✅ PHASE 2 COMPLETE

PHASE 3: Saved: guidelines/MIGRATION_RULE_08_SUMMARY.md
         ✅ PHASE 3 COMPLETE
```

**Example: 0 Files Found (Early Exit)**

```text
PHASE 1: grep -l "javax.persistence" --include="*.java" -r .
         → Found 0 files
         Note: Already migrated or pattern not found
         ✅ PHASE 1 COMPLETE (Early exit)

PHASE 3: Saved: guidelines/MIGRATION_RULE_08_SUMMARY.md
         Status: Already migrated (0 files)
         ✅ PHASE 3 COMPLETE
```

---

BEGIN EXECUTION NOW. Work in `migrated_output/[repo_name]/` copy.
