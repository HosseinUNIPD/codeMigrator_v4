# Rule 11: Integration Testing Retention

## Detection Patterns
```bash
# Find all test files to preserve
find . -type f \( -name "*Test.java" -o -name "*IT.java" \) -path "*/test/*"

# Find JUnit 4 test annotations
grep -r "org\.junit\.Test\|org\.junit\.Before\|org\.junit\.After\|org\.junit\.Assert" --include="*Test*.java" --include="*IT.java"

# Find javax.* persistence and enterprise imports in test files
grep -r "javax\.persistence\|javax\.enterprise" --include="*Test*.java" --include="*IT.java" --include="*Producer*.java"

# Find test assertion methods
grep -r "assertEquals\|assertNotNull\|assertTrue\|assertFalse" --include="*Test*.java" --include="*IT.java"
```

## Transformations

### 1. JUnit 4 to JUnit 5 Jupiter Imports
**Pattern**: `org.junit.*` → `org.junit.jupiter.api.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/db/ModuleDependenciesIT.java:11`
**AFTER**:
```java
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ModuleDependenciesIT {

    @Test
    void testDependencies_ASM() {
        MyDBCreator asm = new MyDBCreator("ASM");

        Assertions.assertNotNull(modules);
        Assertions.assertEquals(3, modules.size());
        Assertions.assertEquals("ASM", modules.get(0).getModuleName());
    }
}
```

### 2. Test Method Visibility and Annotations
**Pattern**: `@Test public void` → `@Test void` (package-private)
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/db/ModuleDependenciesIT.java:47-48`
**AFTER**:
```java
// JUnit 4 style - remove public modifier
@Test
public void testDependencies_ASM() { }

// JUnit 5 style - package-private
@Test
void testDependencies_ASM() { }
```

### 3. Test Class Visibility
**Pattern**: `public class XxxIT` → `class XxxIT` (package-private)
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/db/ModuleDependenciesIT.java:16`
**AFTER**:
```java
// JUnit 5 - no public modifier needed
class ModuleDependenciesIT {
    @Test
    void testDependencies_ASM() { }
}
```

### 4. Javax to Jakarta Namespace - Enterprise Context
**Pattern**: `javax.enterprise.*` → `jakarta.enterprise.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerHSQLProducer.java:8-11`
**AFTER**:
```java
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class EntityManagerHSQLProducer extends EntityManagerProducerTest {

    @Produces
    @RequestScoped
    public EntityManager produceEntityManager() throws Exception {
        return super.produceEntityManager();
    }
}
```

### 5. Javax to Jakarta Namespace - Persistence API
**Pattern**: `javax.persistence.*` → `jakarta.persistence.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerProducerTest.java:15-23`
**AFTER**:
```java
import jakarta.annotation.PreDestroy;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;
```

### 6. Persistence Configuration Properties
**Pattern**: `javax.persistence.jdbc.*` → `jakarta.persistence.jdbc.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerHSQLProducer.java:61-63`
**AFTER**:
```java
Map<String, String> settings = new HashMap<>();

settings.put("jakarta.persistence.jdbc.user", dbUsername);
settings.put("jakarta.persistence.jdbc.password", dbPass);
settings.put("jakarta.persistence.jdbc.url", dburl);
settings.put("hibernate.dialect", "org.hibernate.dialect.HSQLDialect");
```

### 7. Assertion Migration Strategy
**Pattern**: Static imports remain, use `Assertions.*` for new assertions
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/db/ModuleDependenciesIT.java:3-4,59-63`
**AFTER**:
```java
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.junit.jupiter.api.Assertions;

@Test
void testDependencies_ASM() {
    List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(asm);

    // Can keep old style or migrate to new
    Assertions.assertNotNull(modules);
    Assertions.assertEquals(3, modules.size());
    Assertions.assertEquals("ASM", modules.get(0).getModuleName());
}
```

### 8. Test Database Producers - Multi-DBMS Support
**Pattern**: Preserve all DBMS-specific test producers
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerHSQLProducer.java:24-74`
**AFTER**:
```java
@ApplicationScoped
public class EntityManagerHSQLProducer extends EntityManagerProducerTest {

    @Produces
    @RequestScoped
    public EntityManager produceEntityManager() throws Exception {
        return super.produceEntityManager();
    }

    @Produces
    @ApplicationScoped
    public com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer produceEMP(){
        return super.produceEMP();
    }

    @Override
    protected DatabaseTypes getDbType() {
        return DatabaseTypes.HSQL;
    }
}
```

## Documentation
- JUnit 5 Migration Guide: https://junit.org/junit5/docs/current/user-guide/#migrating-from-junit4
- Jakarta EE 9 Migration: https://jakarta.ee/specifications/platform/9/jakarta-platform-spec-9.0.html
- JUnit Jupiter API: https://junit.org/junit5/docs/current/api/org.junit.jupiter.api/org/junit/jupiter/api/package-summary.html
- Jakarta Persistence 3.0: https://jakarta.ee/specifications/persistence/3.0/
- Jakarta CDI 3.0: https://jakarta.ee/specifications/cdi/3.0/

## Actions
1. Update JUnit imports from `org.junit.*` to `org.junit.jupiter.api.*` in all test files
2. Replace `javax.persistence.*` with `jakarta.persistence.*` in test producer classes
3. Replace `javax.enterprise.*` with `jakarta.enterprise.*` in CDI test components
4. Update persistence configuration keys from `javax.persistence.jdbc.*` to `jakarta.persistence.jdbc.*`
5. Remove `public` modifiers from test classes and test methods (JUnit 5 style)
6. Migrate assertions to `Assertions.*` static methods or keep old style with JUnit 4 compatibility
7. Verify all DBMS-specific test producers (HSQL, MySQL, PostgreSQL, Oracle, MSSQL) are preserved
8. Run all integration tests against all supported DBMS to ensure test logic remains unchanged
9. Validate test execution with `mvn verify` or equivalent test runner
