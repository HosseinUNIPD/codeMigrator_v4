# Rule 6: Maven Sub-Module Consolidation

6.1. Merge `mgt`, `svc`, and `logic` sub-modules into single source directory
6.2. Preserve original structure through package naming conventions:
   - Append `.logic` suffix to former logic module packages
   - Append `.mgt` suffix to former management module packages
   - Append `.svc` suffix to former service module packages
6.3. Create consolidated single-module Maven project containing all relevant source code

---

## Metadata

**Rule Number**: 6
**Rule Name**: Maven Sub-Module Consolidation
**Source Guideline**: `SSMS324_guideline.md`
**Generated**: 2025-11-10 10:23:53

This is a single-rule extract for detailed migration plan generation.
