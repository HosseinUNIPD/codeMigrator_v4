# Rule 4: Deprecated Code Removal

## Detection Patterns

```bash
# Find deprecated SOAP API methods and classes
grep -r "@deprecated\|@Deprecated" --include="*.java" kernel/kernel-svc/src kernel/kernel-mgt/src kernel/kernel-logic/src

# Find Tomcat integration code
find . -type f -name "*.java" -path "*/tomcat/*" -o -name "*Tomcat*.java"

# Find JGroups cluster communication code
find . -type d -name "*jgroups*"
grep -r "jgroups\|JGroups" --include="*.{java,xml,properties}"

# Find Weld CDI integration code
find . -type d -name "*weld*"
grep -r "import.*weld\|WeldContext\|WeldUtils" --include="*.java"

# Find Address-Book Synchronization (ABS/SCP) code
grep -r "syncservice\|ABS\|Address.?Book\|SCP" --include="*.java" kernel/kernel-logic/src

# Find deprecated SOAP binding provider properties
grep -r "BindingProviderProperties\|com\.sun\.xml\.ws\.client" --include="*.java"
```

## Transformations

### 1. Remove Deprecated SOAP API Enum Constants
**Pattern**: `ErrorCodes.PROPERTY_FLAG_MUST_NOT_CHANGE` → Remove
**Source**: `supporting_materials/SSMS3/attachments/kernel-api-doc/svc_soap_api/deprecated-list.html:91`

**AFTER**:
```java
// In KernelServicesWs.ErrorCodes enum
public enum ErrorCodes {
    // Remove deprecated enum constant
    // @Deprecated PROPERTY_FLAG_MUST_NOT_CHANGE - not used

    // Keep only actively used error codes
    GENERAL_ERROR,
    INVALID_PARAMETER,
    USER_NOT_FOUND
}
```

### 2. Replace JAX-WS Binding Provider Properties
**Pattern**: `com.sun.xml.ws.client.BindingProviderProperties` → String constants
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:10-12`

**AFTER**:
```java
// Replace deprecated import and constants
// Old: import com.sun.xml.ws.client.BindingProviderProperties;
// Old: BindingProviderProperties.CONNECT_TIMEOUT

public class PortalLibConfig {
    // Use string literals instead of deprecated constants
    private static final String CONNECT_TIMEOUT = "com.sun.xml.ws.connect.timeout";
    private static final String REQUEST_TIMEOUT = "com.sun.xml.ws.request.timeout";
    private static final String SSL_SOCKET_FACTORY = "com.sun.xml.ws.transport.https.client.SSLSocketFactory";

    public void configureClient(BindingProvider bindingProvider) {
        Map<String, Object> context = bindingProvider.getRequestContext();
        context.put(CONNECT_TIMEOUT, 30000);
        context.put(REQUEST_TIMEOUT, 60000);
    }
}
```

### 3. Remove Address-Book Synchronization (ABS/SCP) Code
**Pattern**: Classes in `com.kobil.ssms.kernel.logic.syncservice` → Remove entire package
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:37`

**AFTER**:
```java
// Remove all classes in package:
// - com.kobil.ssms.kernel.logic.syncservice.*
// - All SCP (Server Copy Protocol) related classes
// - ABS-sync related implementations

// Update dependent classes to remove references:
public class KernelModuleControl {
    // Remove syncservice initialization
    // private SyncServiceLogic syncServiceLogic;

    public void initializeModule() {
        // Remove: syncServiceLogic.initialize();
        log.info("Kernel module initialized (SCP/ABS removed in SSMS-4)");
    }
}
```

### 4. Remove JGroups Cluster Communication Code
**Pattern**: `com.kobil.ssms.kernel.logic.jgroups.*` → Remove and replace with new cluster implementation
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:89-104`

**AFTER**:
```java
// Remove JGroups dependencies from pom.xml
// <dependency>
//   <groupId>org.jgroups</groupId>
//   <artifactId>jgroups</artifactId>
// </dependency>

// Remove or comment out JGroups-related code with marker
public class DbTextResources {
    // TODO out POC-JGROUPS
    // Old implementation with JGroups:
    // public void triggerTextResourcesUpdate(DbTextResourceKey key) {
    //     jgroupsChannel.send(new UpdateEvent(key));
    // }

    // New implementation pending cluster solution
    public void triggerTextResourcesUpdate(DbTextResourceKey key) {
        // Placeholder for new cluster notification mechanism
        log.debug("Text resource update triggered for key: {}", key);
    }
}

// Remove 2nd layer cache update triggers
@Entity
@Table(name = "kernel_user")
// Remove: @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelUser extends KernelTenantBase {
    // JGroups cache eviction removed
}
```

### 5. Remove Weld CDI Context Utilities
**Pattern**: `WeldUtils`, `WeldContextUtils` → Replace with Quarkus CDI
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:106-112`

**AFTER**:
```java
// Remove Weld-specific utilities
// Old: import org.jboss.weld.context.WeldRequestContext;
// Old: WeldContextUtils.activateRequestContext();

import io.quarkus.arc.Arc;
import io.quarkus.arc.ManagedContext;

public class RequestContextHelper {
    public void executeInRequestScope(Runnable task) {
        ManagedContext requestContext = Arc.container().requestContext();
        if (!requestContext.isActive()) {
            requestContext.activate();
            try {
                task.run();
            } finally {
                requestContext.terminate();
            }
        } else {
            task.run();
        }
    }
}
```

### 6. Remove Tomcat Integration Code
**Pattern**: Tomcat servlet integration → Remove for standalone Quarkus
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:44`

**AFTER**:
```java
// Remove REST resources configuration for Tomcat
// package com.kobil.ssms.kernel.logic.presentation.rest
// Remove: RestServicesResourceConfig.java

// Quarkus handles REST setup automatically via @Path annotations
@Path("/api/kernel")
@ApplicationScoped
public class KernelRestService {
    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public Response healthCheck() {
        return Response.ok().entity("{\"status\":\"UP\"}").build();
    }
}
```

### 7. Remove Deprecated SOAP Methods
**Pattern**: Methods marked `@Deprecated` in SOAP interfaces → Remove or provide migration notice
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/.../KernelManagementWs.java:1077`

**AFTER**:
```java
// Remove deprecated SOAP methods
public interface KernelManagementWs {
    // Remove deprecated non-pageable method
    // @Deprecated
    // List<User> getAllUsers();

    // Keep only paginated replacement
    PaginatedResult<User> getUsers(int page, int size, SearchFilter filter);
}
```

### 8. Update Hibernate Custom Dialects
**Pattern**: `SsmsPostgreSqlDialect extends PostgreSQL10Dialect` → Remove custom dialects
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:35-36`

**AFTER**:
```java
// Remove custom dialect classes (Hibernate 6 handles this)
// Remove: com.kobil.ssms.kernel.logic.jpa.SsmsPostgreSqlDialect
// Remove: com.kobil.ssms.kernel.logic.jpa.SsmsSQLServerDialect

// In persistence.xml or application.properties:
quarkus.hibernate-orm.dialect=org.hibernate.dialect.PostgreSQLDialect
# For SQL Server: org.hibernate.dialect.SQLServerDialect
```

### 9. Remove C3P0 Connection Pooling
**Pattern**: C3P0 datasource configuration → Use Quarkus Agroal
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:27`

**AFTER**:
```java
// Remove C3P0 dependency from pom.xml
// <dependency>
//   <groupId>com.mchange</groupId>
//   <artifactId>c3p0</artifactId>
// </dependency>

// Replace with Quarkus datasource configuration in application.properties:
quarkus.datasource.db-kind=postgresql
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/ssms4
quarkus.datasource.username=ssmsuser
quarkus.datasource.password=ssmspass
quarkus.datasource.jdbc.min-size=5
quarkus.datasource.jdbc.max-size=20
```

### 10. Update Log4j 1.x to Log4j 2.x
**Pattern**: `org.apache.log4j.MDC` → `org.apache.logging.log4j.ThreadContext`
**Source**: `supporting_materials/SSMS4/SSMS4_Note.md:39-41`

**AFTER**:
```java
// Replace Log4j 1.x imports
// Old: import org.apache.log4j.MDC;
// Old: import org.apache.log4j.Logger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

public class LoggerUtils {
    private static final Logger log = LogManager.getLogger(LoggerUtils.class);

    public static void addContext(String key, String value) {
        ThreadContext.put(key, value);
    }

    public static void clearContext() {
        ThreadContext.clearAll();
    }
}
```

## Documentation

- Jakarta EE Migration Guide: https://jakarta.ee/specifications/platform/9/jakarta-platform-spec-9.0.html
- Quarkus CDI Reference: https://quarkus.io/guides/cdi-reference
- Hibernate 6 Migration: https://github.com/hibernate/hibernate-orm/blob/6.0/migration-guide.adoc
- Log4j 2 Migration: https://logging.apache.org/log4j/2.x/manual/migration.html

## Actions

1. Remove deprecated SOAP enum constants and methods from `KernelServicesWs.java` and `KernelManagementWs.java`
2. Replace `BindingProviderProperties` imports with string constants in `PortalLibConfig` and `SoapWSUtils`
3. Delete entire `com.kobil.ssms.kernel.logic.syncservice` package (ABS/SCP code)
4. Comment out JGroups code with "TODO out POC-JGROUPS" marker in all affected classes
5. Remove JGroups dependency from `pom.xml` files
6. Remove 2nd layer cache update triggers from entity classes
7. Replace `WeldContextUtils` with Quarkus `Arc.container()` API
8. Delete `RestServicesResourceConfig` and Tomcat-specific REST setup code
9. Remove custom Hibernate dialect classes (`SsmsPostgreSqlDialect`, `SsmsSQLServerDialect`)
10. Remove C3P0 dependency and update datasource configuration to Quarkus Agroal
11. Update Log4j 1.x code to Log4j 2.x (`MDC` → `ThreadContext`)
12. Remove deprecated Log4j methods like `logException(Logger, Level, String, Throwable)`
13. Update all test classes to remove Arquillian and use Quarkus test framework
14. Remove modules not retained in SSMS-4 (check manifest files for discontinued modules)
