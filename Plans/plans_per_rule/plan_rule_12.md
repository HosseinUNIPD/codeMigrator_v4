# Rule 12: Transaction Management

## Detection Patterns
```bash
# Find custom transaction annotations and interceptors
grep -r "javax\.interceptor\|@Transactional\|EntityTransaction\|transaction\.begin\|transaction\.commit\|transaction\.rollback" --include="*.java"

# Find transaction configuration files
grep -r "transaction-type\|jta-data-source\|non-jta-data-source" --include="*.xml"

# Find custom interceptor bindings
grep -r "@InterceptorBinding\|@Interceptor\|@AroundInvoke" --include="*.java"
```

## Transformations

### 1. Update Custom Transactional Annotation to Spring
**Pattern**: Custom `@Transactional` with `@InterceptorBinding` → Spring `@Transactional`
**Source**: `https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html`
**AFTER**:
```java
// Remove custom annotation file completely and replace with Spring import
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Isolation;

@Transactional
public class PropertyLogic {

    @Transactional
    public void removeProperty(final Y uk1, final Z key) throws PropertyLogicException {
        // Business logic - Spring manages transaction boundaries
    }

    @Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
    public void updateProperty(final Y uk1, final Z key) throws PropertyLogicException {
        // Nested transaction with new propagation
    }
}
```

### 2. Migrate EntityTransactionInterceptor to Spring Transaction Management
**Pattern**: Manual `EntityTransaction` with `@AroundInvoke` → Spring declarative transactions
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jpa/transaction/EntityTransactionInterceptor.java:1-137`
**AFTER**:
```java
// Remove EntityTransactionInterceptor completely
// Replace manual transaction management with Spring configuration
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class TransactionConfig {
    // Spring automatically provides transaction management
    // No need for manual begin/commit/rollback logic
}

// Business logic classes simply use @Transactional
@Transactional
public class KernelGroupLogic {

    @Inject
    EntityManager em;  // Spring manages transaction lifecycle

    public void businessMethod() {
        // Spring handles:
        // - transaction.begin() before method
        // - transaction.commit() after success
        // - transaction.rollback() on exception
    }
}
```

### 3. Replace Custom Transaction Imports
**Pattern**: `com.kobil.ssms.kernel.logic.jpa.transaction.Transactional` → `org.springframework.transaction.annotation.Transactional`
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/property/PropertyLogic.java:39`
**AFTER**:
```java
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class PropertyLogic {
    // All methods inherit @Transactional from class level
    // Maintains: One business transaction = One database transaction
}
```

### 4. Configure Transaction Isolation and Propagation
**Pattern**: Implicit transaction behavior → Explicit Spring transaction configuration
**Source**: `https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html`
**AFTER**:
```java
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;

@Service
public class KernelTenantLogic {

    // Maintains existing isolation guarantees
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void readData() {
        // Read operations with appropriate isolation
    }

    // Preserves transaction boundary definitions
    @Transactional(propagation = Propagation.REQUIRED)
    public void updateData() {
        // Default: joins existing transaction or creates new
    }

    // Preserves rollback behavior for RuntimeException and Error
    @Transactional(rollbackFor = Exception.class)
    public void criticalOperation() throws Exception {
        // Explicit rollback for checked exceptions
    }
}
```

### 5. Remove Manual Transaction Control Code
**Pattern**: Manual `transaction.begin()`, `commit()`, `rollback()` → Spring managed
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jpa/transaction/EntityTransactionInterceptor.java:61-108`
**AFTER**:
```java
// DELETE manual transaction code blocks:
// - EntityTransaction transaction = em.getTransaction()
// - transaction.begin()
// - transaction.commit()
// - transaction.rollback()
// - transaction.isActive() checks

// REPLACE with Spring @Transactional
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
@Transactional
public class UserRoleMgtLogic {

    @PersistenceContext
    private EntityManager em;  // Spring-managed, transaction-aware

    public void performDatabaseOperation() {
        // No manual transaction code needed
        // Spring automatically:
        // 1. Begins transaction before method
        // 2. Flushes EntityManager before commit
        // 3. Commits on successful completion
        // 4. Rolls back on uncaught exceptions
        em.persist(entity);
    }
}
```

## Documentation
- Spring Transaction Management: https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html
- Spring 6 Transaction Strategies: https://docs.spring.io/spring-framework/reference/data-access/transaction/strategies.html
- Jakarta EE JTA Integration: https://www.baeldung.com/jee-jta
- Spring vs JTA Transactional: https://www.baeldung.com/spring-vs-jta-transactional

## Actions
1. Replace all imports of custom `com.kobil.ssms.kernel.logic.jpa.transaction.Transactional` with `org.springframework.transaction.annotation.Transactional` in ~20 files
2. Delete custom `Transactional.java` annotation interface file
3. Delete `EntityTransactionInterceptor.java` and replace with Spring `@EnableTransactionManagement` configuration
4. Remove all manual `EntityTransaction` usage: `begin()`, `commit()`, `rollback()` calls
5. Add `@Transactional` propagation and isolation settings where specific transaction boundaries are required
6. Update `@Inject EntityManager` to `@PersistenceContext EntityManager` for Spring management
7. Verify transaction behavior: One business transaction = One database transaction = One connection maximum (Spring default behavior)
