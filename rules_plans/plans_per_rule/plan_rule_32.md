# Rule 32: Integration Test Quality Assurance

## Detection Patterns
```bash
# Find all test files that need API updates
grep -r "import javax\." --include="*Test.java" --include="*TestUtils.java"

# Find test classes using Java EE annotations
grep -r "@Inject\|@PersistenceContext\|@ApplicationScoped\|@Stateless" --include="*Test*.java"

# Find test configuration files
find . -name "persistence.xml" -o -name "beans.xml" -o -name "*test*.properties"

# Find JUnit test methods
grep -r "public void test\|@Test" --include="*Test.java"
```

## Transformations

### 1. Update Java EE to Jakarta EE Imports
**Pattern**: `javax.*` → `jakarta.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerProducerTest.java:15-24`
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
import javax.sql.DataSource;  // javax.sql remains unchanged
```

### 2. Update CDI Annotations in Test Classes
**Pattern**: CDI annotations `javax.enterprise.context.*` → `jakarta.enterprise.context.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/kernel/logic/logic/auditing/KernelJunitTestAuditingLogic.java:5`
**AFTER**:
```java
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class KernelJunitTestAuditingLogic implements SsmsAudit {
    @Override
    public void doAudit(final EntityManager em, final int subject, final int action,
                       final String moduleId, final String subjectid, final String details,
                       final String operatorName, final Integer operatorRoleId,
                       final String ipAddress) {
        // Test implementation
    }
}
```

### 3. Update Test Utilities with Jakarta Inject
**Pattern**: `@Inject` annotation namespace update in test utilities
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/UnitTestUtils.java:38`
**AFTER**:
```java
import jakarta.inject.Inject;

public class UnitTestUtils {
    // Dependency scanning for test classes
    private static List<Class> getInjectedFields(Class clazz) {
        List<Class> injectedFields = new ArrayList<>();
        for (Field declaredField : clazz.getDeclaredFields()) {
            if (declaredField.getAnnotation(Inject.class) != null) {
                injectedFields.add(declaredField.getType());
            }
        }
        return injectedFields;
    }
}
```

### 4. Update EntityManager Test Configuration
**Pattern**: Update persistence configuration in test classes
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerProducerTest.java:172-178`
**AFTER**:
```java
logger.info(() -> String.format(
    "Database connection is created to '%s' using dialect '%s' for user '%s' and password '%s'.",
    settings.get("jakarta.persistence.jdbc.url"),
    settings.get("hibernate.dialect"),
    settings.get("jakarta.persistence.jdbc.user"),
    settings.get("jakarta.persistence.jdbc.password")));
return new HibernatePersistenceProvider()
    .createContainerEntityManagerFactory(obtainPersistenceUnitInfo(), settings);
```

### 5. Update PersistenceUnitInfo Implementation
**Pattern**: Implement Jakarta persistence interfaces in test setup
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerProducerTest.java:184-281`
**AFTER**:
```java
private PersistenceUnitInfo obtainPersistenceUnitInfo() {
    return new PersistenceUnitInfo() {
        @Override
        public String getPersistenceUnitName() {
            return "ssms_" + KernelModuleControl.ID;
        }

        @Override
        public String getPersistenceProviderClassName() {
            return "org.hibernate.jpa.HibernatePersistenceProvider";
        }

        @Override
        public List<String> getQualifierAnnotationNames() {
            return List.of();
        }

        @Override
        public PersistenceUnitTransactionType getTransactionType() {
            return PersistenceUnitTransactionType.RESOURCE_LOCAL;
        }

        @Override
        public String getPersistenceXMLSchemaVersion() {
            return "2.2";
        }
    };
}
```

### 6. Preserve Test Logic and Validation
**Pattern**: Keep all test assertions and business logic unchanged
**Source**: Official Jakarta EE migration guidelines
**AFTER**:
```java
// Test logic remains identical - only imports change
public void testStreamBasedGeneration() throws IOException, CodingException {
    ASN.register(CVCertificate.private_type, CVCertificate.class);
    FileInputStream fis = new FileInputStream(cvcReferenceFile);
    CVCertificate cvc = new CVCertificate(fis);

    // All assertions remain unchanged
    assertEquals(car, cvc.getCARValue());
    assertEquals(chr, cvc.getCHRValue());
    assertEquals(cpi, cvc.getCPIValue());
}
```

### 7. Update Test Properties Configuration
**Pattern**: `javax.persistence.*` properties → `jakarta.persistence.*`
**Source**: https://thorben-janssen.com/migrating-jpa-2-x-to-3-0/
**AFTER**:
```properties
# persistence.xml or test configuration
jakarta.persistence.jdbc.url=jdbc:postgresql://localhost:5432/testdb
jakarta.persistence.jdbc.user=testuser
jakarta.persistence.jdbc.password=testpass
jakarta.persistence.jdbc.driver=org.postgresql.Driver
jakarta.persistence.schema-generation.database.action=drop-and-create
```

## Documentation
- Jakarta Persistence 3.0 Migration: https://thorben-janssen.com/migrating-jpa-2-x-to-3-0/
- Jakarta EE Testing Best Practices: https://blog.payara.fish/testing-jakarta-ee-applications-best-practices-and-tools
- javax to jakarta Migration Guide: https://dzone.com/articles/best-practices-to-deal-with-javax-to-jakarta-migra
- OpenRewrite Migration Recipe: https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxpersistencetojakartapersistence

## Actions
1. Update all `javax.persistence.*` imports to `jakarta.persistence.*` in test files
2. Update all `javax.enterprise.*` imports to `jakarta.enterprise.*` in test classes
3. Update all `javax.inject.*` imports to `jakarta.inject.*` in test utilities
4. Update persistence configuration properties from `javax.persistence.*` to `jakarta.persistence.*`
5. Verify `javax.sql.*` and `javax.xml.*` remain unchanged (not part of Jakarta migration)
6. Run all integration tests to ensure 100% pass rate
7. Validate test coverage remains identical pre and post migration
8. Document any test failures and link to specific API changes
