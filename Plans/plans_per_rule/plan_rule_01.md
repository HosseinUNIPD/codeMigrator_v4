# Rule 1: Application Server Migration

## Detection Patterns

```bash
# Find Java EE/Jakarta EE usage
grep -rE "javax\.(inject|persistence|servlet|enterprise|validation|annotation)" --include="*.java"

# Find Tomcat/Weld dependencies and custom extensions
grep -rE "tomcat|catalina|weld-servlet|weld-core" --include="*.{xml,java,properties}"

# Find CDI/JPA integration layers
grep -rE "@Inject|@Produces|EntityManagerProducer|WeldContext" --include="*.java"

# Find servlet filters and web components
grep -rE "@WebFilter|@WebServlet|ServletContextListener" --include="*.java"
```

## Transformations

### 1. Package Namespace Migration (javax → jakarta)
**Pattern**: `javax.*` → `jakarta.*` for all Java EE packages
**Source**: `https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0`

**AFTER**:
```java
// Import changes
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;

@WebFilter(filterName = "RestLoginFilter", urlPatterns = "/rest/*")
public class RestLoginFilter extends AbstractRestFilter {
    @Inject
    EntityManager entityManager;

    @Inject
    @Named("kernelSettings")
    KernelSettings kernelSettings;
}
```

### 2. Build Configuration Migration
**Pattern**: Replace Tomcat + Weld dependencies with Quarkus BOM
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/pom.xml:84-94` + `https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0`

**AFTER**:
```xml
<project>
    <properties>
        <quarkus.platform.version>3.0.0.Final</quarkus.platform.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>io.quarkus.platform</groupId>
                <artifactId>quarkus-bom</artifactId>
                <version>${quarkus.platform.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <!-- Replace weld-core-jsf and weld-servlet-core -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-arc</artifactId>
        </dependency>

        <!-- Replace javax.servlet-api -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-undertow</artifactId>
        </dependency>

        <!-- JPA/Hibernate support -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-hibernate-orm</artifactId>
        </dependency>

        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-jdbc-mysql</artifactId>
        </dependency>

        <!-- JSF support if needed -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-myfaces</artifactId>
        </dependency>

        <!-- REST endpoints -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-resteasy-reactive-jackson</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>io.quarkus</groupId>
                <artifactId>quarkus-maven-plugin</artifactId>
                <version>${quarkus.platform.version}</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>build</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

### 3. Remove Custom CDI/Weld Integration
**Pattern**: Remove `EntityManagerProducer`, `WeldContextUtils`, custom context management
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-svc/src/com/kobil/ssms/kernel/logic/rest/RestLoginFilter.java:31-44`

**AFTER**:
```java
// Quarkus manages EntityManager lifecycle automatically
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class RestLoginFilter extends AbstractRestFilter {

    // Direct injection - no producer needed
    @Inject
    EntityManager entityManager;

    @Inject
    KernelConfigLogic configLogic;

    @Inject
    ModuleManager moduleManager;

    // Remove: EntityManagerProducer, WeldRequestContext, WeldSessionContext
    // Quarkus Arc handles CDI contexts automatically
}
```

### 4. JPA/Hibernate Configuration
**Pattern**: Replace persistence.xml with application.properties or use both consistently
**Source**: `https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0`

**AFTER**:
```properties
# application.properties (src/main/resources)

# Datasource configuration
quarkus.datasource.db-kind=mysql
quarkus.datasource.username=${DB_USERNAME}
quarkus.datasource.password=${DB_PASSWORD}
quarkus.datasource.jdbc.url=${DB_URL}
quarkus.datasource.jdbc.max-size=20

# Hibernate ORM configuration
quarkus.hibernate-orm.database.generation=update
quarkus.hibernate-orm.log.sql=false
quarkus.hibernate-orm.quote-identifiers.strategy=all

# Use application.properties instead of persistence.xml
quarkus.hibernate-orm.persistence-xml.ignore=true

# ID generation strategy (pooled-lo is new default)
quarkus.hibernate-orm.id.optimizer.default=pooled-lo

# Logging
quarkus.log.level=INFO
quarkus.log.category."com.kobil".level=DEBUG
```

### 5. CDI Alternative Priority Update
**Pattern**: Replace deprecated `@AlternativePriority` with standard `@Alternative` + `@Priority`
**Source**: `https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0`

**AFTER**:
```java
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Alternative;

@Alternative
@Priority(1)
public class CustomImplementation implements SomeInterface {
    // Implementation
}
```

### 6. Servlet Filter to Quarkus Filter
**Pattern**: Convert `@WebFilter` to Quarkus interceptors or ContainerRequestFilter
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-svc/src/com/kobil/ssms/kernel/logic/rest/RestLoginFilter.java:50`

**AFTER**:
```java
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import jakarta.annotation.Priority;

@Provider
@Priority(1000)
public class RestLoginFilter implements ContainerRequestFilter {

    @Inject
    EntityManager entityManager;

    @Inject
    KernelConfigLogic configLogic;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Filter logic here
        String authHeader = requestContext.getHeaderString("Authorization");
        // Process authentication
    }
}
```

## Migration Tool

```bash
# Use Quarkus update tool for automated migration
mvn io.quarkus:quarkus-maven-plugin:3.0.0.Final:update \
    -Dquarkus.update.target-stream=3.0
```

## Documentation

- Quarkus 3.0 Migration Guide: https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0
- Hibernate ORM 6.2 Migration: https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0:-Hibernate-ORM-5-to-6-migration
- Jakarta EE 10 Changes: https://github.com/quarkusio/quarkus/issues/21574
- Quarkus Hibernate ORM Guide: https://quarkus.io/guides/hibernate-orm

## Actions

1. Run Quarkus update tool to automate javax→jakarta migration
2. Update pom.xml to remove Tomcat/Weld dependencies and add Quarkus BOM
3. Replace custom EntityManagerProducer and Weld context utilities with Quarkus Arc injection
4. Convert persistence.xml to application.properties or use quarkus.hibernate-orm.* properties
5. Update servlet filters to JAX-RS ContainerRequestFilter or Quarkus interceptors
6. Remove @AlternativePriority and replace with @Alternative + @Priority
7. Test application startup and verify CDI/JPA functionality
8. Update build scripts to use quarkus:dev for development mode
