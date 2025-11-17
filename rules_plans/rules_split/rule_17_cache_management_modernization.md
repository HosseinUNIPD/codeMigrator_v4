# Rule 17: Cache Management Modernization

17.1. Remove all explicit cluster cache eviction code from entities (remove `@PostPersist`, `@PostUpdate`, `@PostRemove` callback methods)
17.2. Configure distributed or replicated 2nd-level cache (Hazelcast recommended)
17.3. Verify automatic cache synchronization across cluster nodes

---

## Metadata

**Rule Number**: 17
**Rule Name**: Cache Management Modernization
**Source Guideline**: `SSMS324_guideline.md`
**Generated**: 2025-11-10 10:23:53

This is a single-rule extract for detailed migration plan generation.
