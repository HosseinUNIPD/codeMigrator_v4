# Rule 14: Database Initialization

## Detection Patterns

```bash
# Find custom EntityManagerProducer implementations
grep -r "@PostConstruct.*init\|class.*EntityManagerProducer" --include="*.java"

# Find node-specific initialization logic (MGT/SVC split)
grep -r "nodeType.*MGT\|nodeType.*SVC\|SsmsNodeType" --include="*.java"

# Find manual persistence.xml parsing
grep -r "META-INF/persistence\.xml\|PersistenceUnitInfo\|createContainerEntityManagerFactory" --include="*.java"

# Find connection pool configuration (C3P0)
grep -r "c3p0\|HibernateC3P0ConnectionPoolSettings\|ConnectionPoolSettings" --include="*.{java,xml,properties}"

# Find schema version/initialization references
grep -r "schema.*version\|database.*init\|createSchema\|updateSchema" --include="*.{java,sql,xml}"
```

## Transformations

### 1. Replace Custom EntityManagerProducer with Standard Persistence Unit

**Pattern**: Custom `@ApplicationScoped` producer with `@PostConstruct init()` → Standard Quarkus datasource configuration

**Source**: `https://quarkus.io/guides/liquibase`

**AFTER**:
```properties
# application.properties - Centralized database initialization
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=${DB_USERNAME}
quarkus.datasource.password=${DB_PASSWORD}
quarkus.datasource.jdbc.url=${DB_URL}
quarkus.datasource.jdbc.max-size=50

# Enable automatic schema management
quarkus.liquibase.migrate-at-start=true
quarkus.liquibase.change-log=db/changelog-master.xml

# Hibernate configuration
quarkus.hibernate-orm.database.generation=none
quarkus.hibernate-orm.log.sql=false
quarkus.hibernate-orm.second-level-caching-enabled=true
```

### 2. Centralize Database Initialization with Liquibase

**Pattern**: Module-delegated initialization → Single entry point changelog

**Source**: `https://quarkus.io/guides/liquibase`

**AFTER**:
```xml
<!-- src/main/resources/db/changelog-master.xml -->
<?xml version="1.1" encoding="UTF-8" standalone="no"?>
<databaseChangeLog xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
    http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">

    <!-- Include all module-specific changelogs -->
    <include file="db/kernel-schema.xml"/>
    <include file="db/asm-schema.xml"/>
    <include file="db/pam-schema.xml"/>

    <!-- Version tracking changesets -->
    <changeSet id="v4.0.0" author="migration">
        <tagDatabase tag="v4.0.0"/>
    </changeSet>
</databaseChangeLog>
```

### 3. Remove Node-Specific Database Initialization

**Pattern**: MGT/SVC credential splitting → Single unified configuration

**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jpa/EntityManagerProducer.java:189-243`

**AFTER**:
```properties
# application.properties - Unified credentials (no MGT/SVC split)
quarkus.datasource.username=${DB_USERNAME}
quarkus.datasource.password=${DB_PASSWORD}

# Remove node-type-specific schema settings
# Previously: hibernate.default_schema for Oracle with MGT/SVC users
# Now: Single schema accessed by unified database user
```

### 4. Consolidate Schema Version Management

**Pattern**: Programmatic version tracking → Liquibase-managed tracking

**Source**: `https://quarkus.io/guides/liquibase`

**AFTER**:
```java
// Optional: Inject LiquibaseFactory for version queries
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkus.liquibase.LiquibaseFactory;
import liquibase.Liquibase;
import liquibase.changelog.ChangeSetStatus;

@ApplicationScoped
public class SchemaVersionService {

    @Inject
    LiquibaseFactory liquibaseFactory;

    public String getCurrentSchemaVersion() {
        try (Liquibase liquibase = liquibaseFactory.createLiquibase()) {
            List<ChangeSetStatus> status =
                liquibase.getChangeSetStatuses(
                    liquibaseFactory.createContexts(),
                    liquibaseFactory.createLabels());
            return status.isEmpty() ? "none" :
                status.get(status.size() - 1).getChangeSet().getId();
        } catch (Exception e) {
            throw new RuntimeException("Failed to query schema version", e);
        }
    }
}
```

### 5. Startup Event for Custom Initialization Logic

**Pattern**: `@PostConstruct` initialization → `@Observes StartupEvent`

**Source**: `https://quarkus.io/guides/security-getting-started-tutorial`

**AFTER**:
```java
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.quarkus.runtime.StartupEvent;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class DatabaseInitializer {

    @Inject
    EntityManager em;

    @Transactional
    public void onStart(@Observes StartupEvent event) {
        // Centralized initialization logic
        // Liquibase runs BEFORE this event
        // Use for data seeding or post-migration setup
        initializeReferenceData();
        validateSchemaIntegrity();
    }

    private void initializeReferenceData() {
        // Load reference data if needed
    }

    private void validateSchemaIntegrity() {
        // Validate database state after migration
    }
}
```

### 6. Replace C3P0 with Quarkus Connection Pool

**Pattern**: C3P0 settings → Quarkus Agroal configuration

**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jpa/EntityManagerProducer.java:176-187`

**AFTER**:
```properties
# application.properties - Agroal connection pool settings
quarkus.datasource.jdbc.min-size=5
quarkus.datasource.jdbc.max-size=50
quarkus.datasource.jdbc.acquisition-timeout=30s
quarkus.datasource.jdbc.background-validation-interval=2m
quarkus.datasource.jdbc.validation-query-sql=SELECT 1
quarkus.datasource.jdbc.leak-detection-interval=5m

# Connection testing
quarkus.datasource.jdbc.idle-removal-interval=5m
quarkus.datasource.jdbc.max-lifetime=30m
```

## Documentation

- Quarkus Liquibase Guide: https://quarkus.io/guides/liquibase
- Quarkus Datasource Guide: https://quarkus.io/guides/datasource
- Quarkus Hibernate ORM Guide: https://quarkus.io/guides/hibernate-orm
- Liquibase XML Changelog: https://docs.liquibase.com/concepts/changelogs/xml-format.html
- Quarkus Application Lifecycle: https://quarkus.io/guides/lifecycle

## Actions

1. **Add Liquibase dependency** to pom.xml with quarkus-liquibase extension
2. **Create master changelog** at `src/main/resources/db/changelog-master.xml`
3. **Convert existing schema scripts** to Liquibase changesets (one per module)
4. **Replace EntityManagerProducer** with standard `@Inject EntityManager` usage
5. **Remove node-specific initialization** - eliminate MGT/SVC database user split
6. **Migrate to application.properties** - centralize all database configuration
7. **Replace C3P0 settings** with Quarkus Agroal connection pool properties
8. **Create DatabaseInitializer** bean with `@Observes StartupEvent` for custom logic
9. **Update integration tests** to use Quarkus test datasource configuration
10. **Remove custom PersistenceUnitInfo** implementation and manual EntityManagerFactory creation
