# Rule 15: Database Permission Model

## Detection Patterns

```bash
# Find separate SVC/MGT grant files
find . -type f -name "*grant*svcuser*.sql" -o -name "*grant*mgtuser*.sql"

# Find database user references in code
grep -r "\${svcuser}\|\${mgtuser}" --include="*.sql" --include="*.properties" --include="*.xml"

# Find node-type-specific permission grants
grep -r "GRANT.*TO.*\${svcuser}\|GRANT.*TO.*\${mgtuser}" --include="*.sql"
```

## Transformations

### 1. Consolidate SVC/MGT User Grant Files
**Pattern**: Separate `grant_*_svcuser_*.sql` and `grant_*_mgtuser_*.sql` → Single `grant_*_dbuser_*.sql`
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/etc/config/kernel/db/grant_kernel_svcuser_common.sql`

**AFTER**:
```sql
-- Consolidated database permissions for unified user
GRANT SELECT ON ${schema}.KERNEL_TENANTS TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_VERSIONS TO ${dbuser};
GRANT SELECT, UPDATE, INSERT ON ${schema}.KERNEL_USER TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_ROLE TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_X509CERTIFICATES TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_CVCERTIFICATES TO ${dbuser};
GRANT SELECT, UPDATE, INSERT, DELETE ON ${schema}.KERNEL_CONFIG TO ${dbuser};
GRANT SELECT, UPDATE, DELETE ON ${schema}.KERNEL_ACTIVATIONDATA TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_NODE TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_GROUP TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_USERGROUP TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_TEXT_RESOURCES TO ${dbuser};
GRANT SELECT, UPDATE, INSERT, DELETE ON ${schema}.KERNEL_GROUP_PROPERTY TO ${dbuser};
GRANT SELECT, UPDATE, INSERT, DELETE ON ${schema}.KERNEL_USER_PROPERTY TO ${dbuser};
GRANT SELECT, INSERT, DELETE ON ${schema}.KERNEL_AUDITING TO ${dbuser};
GRANT SELECT ON ${schema}.KERNEL_X509CERTIFICATES_EXT TO ${dbuser};
```

### 2. Merge Oracle Sequence Permissions
**Pattern**: `grant_kernel_svcuser_oracle.sql` only → Include in consolidated grants
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/etc/config/kernel/db/grant_kernel_svcuser_oracle.sql`

**AFTER**:
```sql
-- Oracle-specific permissions (consolidated)
GRANT SELECT ON ${schema}.INC_KERNEL_CONFIG_ID TO ${dbuser};
GRANT SELECT ON ${schema}.INC_KERNEL_ACTIVATIONDATA_ID TO ${dbuser};
GRANT SELECT ON ${schema}.INC_KERNEL_GROUP_PROPERTY_ID TO ${dbuser};
GRANT SELECT ON ${schema}.INC_KERNEL_USER_PROPERTY_ID TO ${dbuser};
GRANT SELECT ON ${schema}.INC_KERNEL_AUDIT_ID TO ${dbuser};
GRANT EXECUTE ON ${schema}.is_portal_has_access TO ${dbuser};
```

### 3. Merge Function Execution Permissions
**Pattern**: Duplicate function grants for svcuser/mgtuser → Single grant
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/etc/config/kernel/db/grant_kernel_svcuser_mysql.sql`

**AFTER**:
```sql
-- MySQL function permissions (consolidated)
GRANT EXECUTE ON FUNCTION ${schema}.is_portal_has_access TO ${dbuser};
```

### 4. Update Configuration Property References
**Pattern**: `${svcuser}` and `${mgtuser}` properties → `${dbuser}`

**AFTER**:
```properties
# Database connection for unified user
db.username=${dbuser}
db.svc.username=${dbuser}
db.mgt.username=${dbuser}
```

### 5. Consolidate Database-Specific Grant Files
**Pattern**: 6+ separate files per database → 1 file per database type
**Source**: Multiple files in `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/etc/config/kernel/db/`

**AFTER Structure**:
```bash
# File structure after consolidation
db/
  grant_kernel_dbuser_common.sql      # Shared permissions
  grant_kernel_dbuser_mysql.sql       # MySQL-specific
  grant_kernel_dbuser_oracle.sql      # Oracle-specific (includes sequences)
  grant_kernel_dbuser_mssql.sql       # SQL Server-specific
  grant_kernel_dbuser_postgresql.sql  # PostgreSQL-specific
```

### 6. Remove Node-Type-Specific Grant Logic
**Pattern**: Conditional grants based on node type → Unconditional unified grants

**AFTER**:
```sql
-- Remove node-type checks - all nodes use same user
-- Old: IF node_type = 'SVC' THEN GRANT ... TO svcuser
-- Old: IF node_type = 'MGT' THEN GRANT ... TO mgtuser
-- New: Direct grants to unified user

GRANT SELECT, INSERT, UPDATE, DELETE ON ${schema}.ALL_TABLES TO ${dbuser};
```

## Documentation

- **SQL Permissions Migration**: https://learn.microsoft.com/en-us/sql/t-sql/statements/grant-database-permissions-transact-sql
- **Multi-Tenant DB Patterns**: https://www.bytebase.com/blog/multi-tenant-database-architecture-patterns-explained/
- **Schema Permissions**: https://learn.microsoft.com/en-us/sql/t-sql/statements/grant-schema-permissions-transact-sql
- **PostgreSQL Role Management**: https://blog.logto.io/implement-multi-tenancy

## Actions

1. **Audit existing permissions**: Extract all GRANT statements from `grant_*_svcuser_*.sql` and `grant_*_mgtuser_*.sql` files
2. **Merge permission sets**: Combine unique permissions from both user types into single unified grant file per database
3. **Replace variable references**: Update all `${svcuser}` and `${mgtuser}` to `${dbuser}` in SQL files
4. **Update configuration files**: Change database username properties from separate svc/mgt users to single dbuser
5. **Remove obsolete grant files**: Delete old `grant_kernel_svcuser_*.sql` and `grant_kernel_mgtuser_*.sql` files
6. **Test permission coverage**: Verify unified user has all permissions needed for both service and management operations
7. **Update database initialization**: Ensure single user is created during database setup instead of two users

## Migration Notes

- **Backward compatibility**: Old property names (`db.svc.username`, `db.mgt.username`) should map to new unified user during transition
- **Permission union**: Unified user receives superset of all permissions previously split between svc and mgt users
- **No permission loss**: All operations previously allowed under either user type remain available
- **Principle**: Consolidation eliminates node-type differentiation while maintaining full functional access
