# Rule 19: Persistence Unit Simplification

## Detection Patterns
```bash
# Find custom EntityManagerProducer implementations
grep -r "class.*EntityManagerProducer\|extends.*EntityManagerProducer" --include="*.java"

# Find @Produces EntityManager methods
grep -r "@Produces.*EntityManager\|produceEntityManager" --include="*.java"

# Find persistence.xml files
find . -name "persistence.xml"

# Find PersistenceUnitInfo implementations
grep -r "implements PersistenceUnitInfo\|obtainPersistenceUnitInfo" --include="*.java"

# Find javax.persistence imports (pre-migration)
grep -r "javax\.persistence\|javax\.inject\|javax\.annotation\|javax\.enterprise\|javax\.sql\.DataSource" --include="*.java"
```

## Transformations

### 1. Jakarta Namespace Migration
**Pattern**: `javax.*` → `jakarta.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../EntityManagerProducer.java:18-33`
**AFTER**:
```java
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;
import jakarta.validation.constraints.NotNull;
```

### 2. PersistenceUnitInfo New Methods Implementation
**Pattern**: Add `getScopeAnnotationName()` and `getQualifierAnnotationNames()` methods
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../EntityManagerProducer.java:355-362`
**AFTER**:
```java
private PersistenceUnitInfo obtainPersistenceUnitInfo() {
    return new PersistenceUnitInfo() {
        @Override
        public String getPersistenceUnitName() {
            return "ssms_" + KernelModuleControl.ID + "_" + SettingsProducer.getNodeType();
        }

        @Override
        public String getScopeAnnotationName() {
            return "";
        }

        @Override
        public List<String> getQualifierAnnotationNames() {
            return List.of();
        }
        // ... other methods
    };
}
```

### 3. Standard EntityManager Producer with CDI
**Pattern**: Use `@Produces @RequestScoped` for EntityManager injection
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../EntityManagerProducer.java:520-545`
**AFTER**:
```java
@Produces
@RequestScoped
protected EntityManager produceEntityManager() {
    logger.trace(() -> String.format("Producing managed EntityManager from: %s", emf.toString()));

    UUID tenantId = tenantCtx.getKsTenantId();
    EntityManager em = emf.createEntityManager();
    Session session = em.unwrap(Session.class);
    String filterName = "tenantFilter";
    Filter filter = session.getEnabledFilter(filterName);

    if (tenantId != null && filter == null) {
        filter = session.enableFilter(filterName);
        filter.setParameter("ks_tid", tenantId);
        filter.validate();
    }
    return em;
}

protected void disposeEntityManager(@Disposes EntityManager em) {
    logger.trace("Disposing EntityManager: " + em.toString());
    if (em != null && em.isOpen()) {
        em.close();
    }
}
```

### 4. JPA Configuration Property Updates
**Pattern**: `javax.persistence.*` → `jakarta.persistence.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../EntityManagerProducer.java:322`
**AFTER**:
```java
private Map<String, String> generateSettings(DatabaseConfig databaseConfig) {
    Map<String, String> settings = new HashMap<>(50);

    if (logger.isDebugEnabled()) {
        settings.put("hibernate.show_sql", TRUE);
    }
    settings.put("jakarta.persistence.lock.timeout", "1000");
    settings.put("hibernate.jdbc.batch_size", "50");
    settings.put("hibernate.id.new_generator_mappings", FALSE);

    return settings;
}
```

### 5. Simplified Persistence Unit Configuration
**Pattern**: Use standard persistence.xml with RESOURCE_LOCAL transaction type
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../persistence.xml:1-41`
**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="http://java.sun.com/xml/ns/persistence"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://java.sun.com/xml/ns/persistence
        http://java.sun.com/xml/ns/persistence/persistence_2_0.xsd"
    version="2.0">
    <persistence-unit name="ssms_kernel" transaction-type="RESOURCE_LOCAL">
        <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>
        <class>com.kobil.ssms.kernel.entity.KernelActivationdata</class>
        <class>com.kobil.ssms.kernel.entity.KernelUser</class>
        <class>com.kobil.ssms.kernel.entity.KernelVersion</class>
        <!-- List all entity classes -->
        <properties>
            <property name="hibernate.show_sql" value="true" />
        </properties>
    </persistence-unit>
</persistence>
```

### 6. Test EntityManager Producer Simplification
**Pattern**: Use CDI-based injection in tests with @Produces
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../EntityManagerHSQLProducer.java:33-47`
**AFTER**:
```java
@ApplicationScoped
public class EntityManagerHSQLProducer extends EntityManagerProducerTest {

    @Produces
    @RequestScoped
    public EntityManager produceEntityManager() throws Exception {
        return super.produceEntityManager();
    }

    public void disposeEntityManager(@Disposes EntityManager em) {
        super.disposeEntityManager(em);
    }

    @Produces
    @ApplicationScoped
    public com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer produceEMP(){
        return super.produceEMP();
    }
}
```

### 7. Database Property Configuration
**Pattern**: Use jakarta.persistence.jdbc.* properties
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/.../EntityManagerCreator.java:31-36`
**AFTER**:
```java
public static final String DATABASE_OPERATION_USER = "jakarta.persistence.jdbc.user";
public static final String DATABASE_OPERATION_PASS = "jakarta.persistence.jdbc.password";
public static final String DATABASE_OPERATION_DBURL = "jakarta.persistence.jdbc.url";
public static final String DATABASE_OPERATION_DRIVER = "jakarta.persistence.jdbc.driver";

Map<String, String> settings = new HashMap<String, String>();
settings.put(DATABASE_OPERATION_USER, databaseConfig.getUsername());
settings.put(DATABASE_OPERATION_PASS, databaseConfig.getPassword());
settings.put(DATABASE_OPERATION_DBURL, databaseConfig.getUrl());
```

## Documentation
- Jakarta Persistence API 3.0+: https://jakarta.ee/specifications/persistence/3.0/
- Jakarta EE 9 Migration Guide: https://jakarta.ee/specifications/platform/9/
- Hibernate 6.x Migration Guide: https://hibernate.org/orm/releases/6.0/
- CDI 3.0+ Specification: https://jakarta.ee/specifications/cdi/3.0/

## Actions
1. Update all `javax.*` imports to `jakarta.*` in EntityManagerProducer classes
2. Add `getScopeAnnotationName()` and `getQualifierAnnotationNames()` methods to PersistenceUnitInfo implementations
3. Replace `javax.persistence.lock.timeout` with `jakarta.persistence.lock.timeout` in settings
4. Update `javax.persistence.jdbc.*` constants to `jakarta.persistence.jdbc.*`
5. Verify persistence.xml entity class references are complete
6. Test EntityManager injection with @Inject in business logic classes
7. Remove database-specific filter logic for non-PostgreSQL databases (lines 489-492 vs 533-536 in AFTER example)
8. Document secure credential handling approach (DatabaseConfig.getDecryptedMgtPassword/SvcPassword pattern)
