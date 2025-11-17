# Rule 18: Entity Deduplication

## Detection Patterns

```bash
# Find entity classes that may have module-specific duplicates
grep -r "class.*extends.*Base.*implements\|@Entity" --include="*.java" kernel/

# Find references to module-specific query regions
grep -r "QUERY_REGION.*SVM\|QUERY_REGION.*PAM\|QUERY_REGION.*ASM" --include="*.java"

# Find commented duplicate entity references
grep -r "SVM_KERNEL_USER\|PAM_KERNEL\|ASM_KERNEL" --include="*.java"

# Find entity package locations across modules
find . -type d -name "entity" -path "*/src/*"
```

## Transformations

### 1. Remove Module-Specific Query Region Constants
**Pattern**: Remove module-specific query region constants that duplicated core entity queries
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelUser.java:34`

**AFTER**:
```java
@Entity
@Table(name="kernel_user")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {

	private static final long serialVersionUID = 1L;
	private static Logger logger = LogManager.getLogger(KernelUser.class);

	// Single canonical query region - module-specific duplicates removed
	public static final String QUERY_REGION_GET_KERNEL_USER_BY_LOGINID = "query.KernelUser.GetUserByLoginId";

	private List<KernelUserRoleMgt> userRoles;
	private List<KernelUserGroup> kernelUserGroups;
}
```

### 2. Update References to Canonical Entities
**Pattern**: Replace module-specific entity references with canonical entity
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/user/RenameUserLogic.java:25`

**AFTER**:
```java
@ApplicationScoped
public class RenameUserLogic implements Serializable {

	private static final long serialVersionUID = 6761737642119967581L;

	// REMOVED: Module-specific query region concatenation
	// OLD: KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID + "#" + KernelUser.QUERY_REGION_GET_SVM_KERNEL_USER_BY_LOGINID
	// Use single canonical query region instead
	private static final String REGION_NAME = KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID;

	@Inject
	UserManager userManager;

	public void renameUser(String userLoginId, String newUserLoginId) throws KernelUserException {
		try {
			transactionLogic.enforceTransactionNotActive();
			userManager.renameUser(userLoginId, newUserLoginId);
			// Use canonical region name for cache eviction
		} catch (LogicLayerException e) {
			throw new KernelUserException(ErrorCode.GENERAL_ERROR, e.getMessage());
		}
	}
}
```

### 3. Consolidate Entity Package Structure
**Pattern**: `com.kobil.ssms.kernel.entity` → `com.kobil.ssms.kernel.logic.entity`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/`

**AFTER**:
```java
// Package consolidation: all entities in single location
package com.kobil.ssms.kernel.logic.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name="kernel_user")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {
	// Consolidated entity - no module-specific variants
}
```

### 4. Remove Duplicate Entity Classes
**Pattern**: Delete module-specific entity files that duplicate core entities
**Source**: Migration guideline Rule 18.4

**AFTER**:
```bash
# Remove module-specific entity duplicates (if they exist)
# Examples of patterns to remove:
# - svm/src/com/kobil/ssms/svm/entity/SvmKernelUser.java
# - pam/src/com/kobil/ssms/pam/entity/PamKernelUser.java
# - asm/src/com/kobil/ssms/asm/entity/AsmKernelUser.java

# Keep only canonical entities in:
# kernel-logic/src/com/kobil/ssms/kernel/logic/entity/
```

### 5. Update Entity Import Statements
**Pattern**: Update imports to reference consolidated entity package
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:17-18`

**AFTER**:
```java
// OLD package references removed
// import com.kobil.ssms.kernel.entity.KernelUser;
// import com.kobil.ssms.svm.entity.SvmKernelUser;

// NEW: Single consolidated import
import com.kobil.ssms.kernel.logic.entity.KernelUser;
import com.kobil.ssms.kernel.logic.entity.KernelUserBase;
import com.kobil.ssms.kernel.logic.entity.KernelUserGroup;
import com.kobil.ssms.kernel.logic.entity.KernelUserProperty;
```

## Documentation
- Migration Guideline: `guidelines/SSMS324_guideline.md` (Rule 5, 6, 18)
- SSMS4 Change Log: `supporting_materials/SSMS4/SSMS4_Note.md`
- Entity Consolidation Context: Rule 5 (Functional Module Consolidation)

## Actions
1. Search for and identify all module-specific entity duplicates (SVM_*, PAM_*, ASM_* patterns)
2. Update all imports from old entity packages to `com.kobil.ssms.kernel.logic.entity`
3. Remove module-specific query region constants from entity classes
4. Update code referencing module-specific entities to use canonical entities
5. Delete duplicate entity class files from module-specific packages
6. Remove concatenated query region references (e.g., `KERNEL_USER + "#" + SVM_KERNEL_USER`)
7. Verify no references remain to deleted module-specific entities
8. Update persistence.xml if it lists module-specific entities explicitly
