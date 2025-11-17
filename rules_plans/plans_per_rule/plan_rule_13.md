# Rule 13: Connection Pooling

## Detection Patterns

```bash
# Find C3P0 dependencies
grep -r "hibernate-c3p0\|c3p0\|mchange" --include="pom.xml"

# Find C3P0 configuration code
grep -r "hibernate\.c3p0\|HibernateC3P0\|ConnectionPoolSettings" --include="*.java"

# Find C3P0 property constants
grep -r "ACQUIRE_INCREMENT\|MAX_SIZE\|MIN_SIZE\|CHECKOUT_TIMEOUT\|IDLE_TEST_PERIOD" --include="*.java"

# Find connection pool configuration classes
grep -r "ConnectionPoolConfig\|DbConnectionPoolConfig" --include="*.java"
```

## Transformations

### 1. Remove C3P0 Dependency

**Pattern**: Remove `hibernate-c3p0` from pom.xml, Quarkus uses Agroal by default
**Source**: `kernel/kernel-logic/pom.xml:90`

**AFTER**:
```xml
<!-- C3P0 dependency removed - Quarkus uses Agroal connection pool by default -->
<!-- No explicit dependency needed for Quarkus JDBC datasource -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jdbc-h2</artifactId>
</dependency>
```

### 2. Configuration Properties Migration

**Pattern**: Map C3P0 properties to Quarkus Agroal equivalents
**Source**: `https://quarkus.io/guides/datasource` + `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/application.yml:9-10`

**C3P0 → Quarkus Agroal Mapping**:

| C3P0 Property | Quarkus Property |
|--------------|------------------|
| `hibernate.c3p0.min_size` | `quarkus.datasource.jdbc.min-size` |
| `hibernate.c3p0.max_size` | `quarkus.datasource.jdbc.max-size` |
| `hibernate.c3p0.timeout` | `quarkus.datasource.jdbc.max-lifetime` |
| `hibernate.c3p0.acquireIncrement` | _Not directly mapped, Agroal manages growth_ |
| `hibernate.c3p0.acquireRetryAttempts` | _Handled by acquisition-timeout_ |
| `hibernate.c3p0.acquireRetryDelay` | _Handled by acquisition-timeout_ |
| `hibernate.c3p0.checkoutTimeout` | `quarkus.datasource.jdbc.acquisition-timeout` |
| `hibernate.c3p0.idle_test_period` | `quarkus.datasource.jdbc.background-validation-interval` |
| `hibernate.c3p0.maxIdleTimeExcessConnections` | `quarkus.datasource.jdbc.idle-removal-interval` |
| `hibernate.c3p0.max_statements` | _Not needed, Agroal handles statement caching differently_ |
| `hibernate.c3p0.numHelperThreads` | _Not configurable, Agroal manages threads internally_ |
| `hibernate.c3p0.preferredTestQuery` | `quarkus.datasource.jdbc.validation-query-sql` |

**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: h2
    username: sa
    password: ""
    jdbc:
      url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
      min-size: 2
      max-size: 10
      initial-size: 5
      acquisition-timeout: 30s
      background-validation-interval: 10m
      idle-removal-interval: 5m
      max-lifetime: 1h
      validation-query-sql: "SELECT 1"
```

### 3. Connection Pool Settings Class Refactoring

**Pattern**: Replace C3P0-specific settings classes with Quarkus configuration
**Source**: `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/settings/config/c3p0/HibernateC3P0ConnectionPoolSettings.java:41-53`

**AFTER**:
```java
package com.kobil.ssms.kernel.logic.settings.config.quarkus;

import java.util.HashMap;
import java.util.Map;
import org.jboss.logging.Logger;
import com.kobil.ssms.kernel.logic.interfaces.connectionpooling.ConnectionPoolSettingsInterface;

/**
 * Implementation of ConnectionPoolSettingsInterface for Quarkus Agroal connection pool
 */
public class QuarkusAgroalConnectionPoolSettings implements ConnectionPoolSettingsInterface {

    private static final Logger logger = Logger.getLogger(QuarkusAgroalConnectionPoolSettings.class);

    // Quarkus Agroal configuration keys
    public static final String QUARKUS_DS = "quarkus.datasource.jdbc.";
    public static final String MIN_SIZE = QUARKUS_DS + "min-size";
    public static final String MAX_SIZE = QUARKUS_DS + "max-size";
    public static final String INITIAL_SIZE = QUARKUS_DS + "initial-size";
    public static final String ACQUISITION_TIMEOUT = QUARKUS_DS + "acquisition-timeout";
    public static final String BACKGROUND_VALIDATION_INTERVAL = QUARKUS_DS + "background-validation-interval";
    public static final String IDLE_REMOVAL_INTERVAL = QUARKUS_DS + "idle-removal-interval";
    public static final String MAX_LIFETIME = QUARKUS_DS + "max-lifetime";
    public static final String VALIDATION_QUERY_SQL = QUARKUS_DS + "validation-query-sql";
    public static final String LEAK_DETECTION_INTERVAL = QUARKUS_DS + "leak-detection-interval";

    private Map<String, String> mapCPKeys = new HashMap<>();

    @Override
    public void setCPPropertyKeys() {
        mapCPKeys.put(ConnectionPoolSettingsInterface.MIN_SIZE, MIN_SIZE);
        mapCPKeys.put(ConnectionPoolSettingsInterface.MAX_SIZE, MAX_SIZE);
        mapCPKeys.put(ConnectionPoolSettingsInterface.CHECKOUT_TIMEOUT, ACQUISITION_TIMEOUT);
        mapCPKeys.put(ConnectionPoolSettingsInterface.IDLE_TEST_PERIOD, BACKGROUND_VALIDATION_INTERVAL);
        mapCPKeys.put(ConnectionPoolSettingsInterface.MAX_IDLE_TIME_EXCESS_CONNECTIONS, IDLE_REMOVAL_INTERVAL);
        mapCPKeys.put(ConnectionPoolSettingsInterface.TIMEOUT, MAX_LIFETIME);
        mapCPKeys.put(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY, VALIDATION_QUERY_SQL);
    }

    @Override
    public String getConnectionPoolFrameworkName() {
        return QUARKUS_DS;
    }
}
```

### 4. Leak Detection Configuration

**Pattern**: Enable Agroal leak detection to replace C3P0 connection leak monitoring
**Source**: `https://quarkus.io/guides/datasource`

**AFTER**:
```properties
# Connection leak detection (replacement for C3P0 debugging)
quarkus.datasource.jdbc.leak-detection-interval=10m
quarkus.datasource.jdbc.detect-statement-leaks=true
quarkus.datasource.jdbc.extended-leak-report=true
```

### 5. Database-Specific Test Queries

**Pattern**: Configure validation queries for different database types
**Source**: `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/settings/config/c3p0/HibernateC3P0ConnectionPoolSettings.java:125-131`

**AFTER**:
```yaml
# Oracle
quarkus:
  datasource:
    jdbc:
      validation-query-sql: "SELECT 1 FROM DUAL"

# MySQL/PostgreSQL/H2
quarkus:
  datasource:
    jdbc:
      validation-query-sql: "SELECT 1"
```

### 6. Named Datasources (Multi-Database)

**Pattern**: Configure separate pools for MGT and SVC databases
**Source**: `https://quarkus.io/guides/datasource`

**AFTER**:
```yaml
quarkus:
  datasource:
    # Default datasource (SVC)
    db-kind: mysql
    jdbc:
      url: jdbc:mysql://localhost:3306/ssms_svc
      min-size: 4
      max-size: 20

    # Named datasource for MGT
    mgt:
      db-kind: mysql
      jdbc:
        url: jdbc:mysql://localhost:3306/ssms_mgt
        min-size: 2
        max-size: 10
```

### 7. Load Testing Configuration

**Pattern**: Configure pool for high-load scenarios
**Source**: `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/settings/config/c3p0/HibernateC3P0ConnectionPoolSettings.java:154-162`

**AFTER**:
```properties
# Production/Load Testing Configuration
quarkus.datasource.jdbc.min-size=4
quarkus.datasource.jdbc.max-size=20
quarkus.datasource.jdbc.initial-size=4
quarkus.datasource.jdbc.acquisition-timeout=30s
quarkus.datasource.jdbc.background-validation-interval=10m
quarkus.datasource.jdbc.max-lifetime=1h
quarkus.datasource.jdbc.idle-removal-interval=5m
```

## Documentation

- **Quarkus Datasource Guide**: https://quarkus.io/guides/datasource
- **Red Hat Quarkus JDBC Configuration**: https://docs.redhat.com/en/documentation/red_hat_build_of_quarkus/3.8/html-single/configure_data_sources/index
- **Agroal Connection Pool**: https://agroal.github.io/ (underlying pool used by Quarkus)

## Actions

1. Remove `hibernate-c3p0` dependency from `pom.xml` files
2. Create `application.yml` or `application.properties` with Quarkus datasource configuration
3. Map existing C3P0 property values to Quarkus equivalents using the mapping table
4. Replace `HibernateC3P0ConnectionPoolSettings` class with `QuarkusAgroalConnectionPoolSettings`
5. Update `ConnectionPoolConstants` to use Quarkus property names
6. Configure leak detection with `quarkus.datasource.jdbc.leak-detection-interval`
7. Set validation queries for each database type (Oracle: `SELECT 1 FROM DUAL`, others: `SELECT 1`)
8. Test connection pool behavior under load with updated configuration
9. Verify connection acquisition times meet SLA requirements
10. Monitor for connection leaks using Quarkus metrics and health checks
