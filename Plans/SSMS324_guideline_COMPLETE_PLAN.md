# Complete Migration Plan

Generated from: SSMS324_guideline.md
Source Repository: kernelWithDependentLibraries
Generated: 2025-11-10 11:37:49
Total Rules: 32

---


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


================================================================================


# Rule 2: Java Runtime Upgrade

## Detection Patterns

```bash
# Find Java version declarations in pom.xml files
grep -r "maven.compiler.source\|maven.compiler.target\|java.version" --include="pom.xml"

# Find deprecated finalization usage
grep -r "finalize()\|runFinalization()" --include="*.java"

# Find manual resource management (pre try-with-resources)
grep -r "\.close()\|finally.*close" --include="*.java" -A 3 -B 3

# Find traditional switch statements
grep -r "switch.*case.*break" --include="*.java"

# Find Runtime.exec usage
grep -r "Runtime\.exec\|Runtime\.getRuntime\(\)\.exec" --include="*.java"

# Find reflection accessing internal APIs
grep -r "setAccessible\(true\)\|sun\.\|com\.sun\." --include="*.java"

# Find legacy threading patterns
grep -r "Thread\.sleep\|Thread\.join\|synchronized" --include="*.java"
```

## Transformations

### 1. Update Java Version in Maven
**Pattern**: Java 8/11/17 → Java 21 LTS
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```xml
<properties>
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
    <maven.compiler.release>21</maven.compiler.release>
</properties>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.11.0</version>
            <configuration>
                <release>21</release>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 2. Replace Manual Resource Management with Try-With-Resources
**Pattern**: Manual close() calls → try-with-resources
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/utils/StreamUtils.java:26-74`
**AFTER**:
```java
// Replace manual close utilities with try-with-resources
public void processFile(String path) throws IOException {
    try (InputStream input = new FileInputStream(path);
         OutputStream output = new FileOutputStream(path + ".out");
         Reader reader = new FileReader(path);
         Writer writer = new FileWriter(path + ".txt");
         FileChannel channel = FileChannel.open(Path.of(path))) {

        // Process resources - automatic cleanup
        input.transferTo(output);
    }
    // Resources closed automatically in reverse order
}
```

### 3. Adopt Pattern Matching for Switch
**Pattern**: Traditional switch-case-break → pattern matching switch
**Source**: https://inside.java/2023/11/06/sip087/
**AFTER**:
```java
sealed interface Command permits Get, Put, Delete {}
record Get(String key) implements Command {}
record Put(String key, byte[] value) implements Command {}
record Delete(String key) implements Command {}

String process(Command cmd) {
    return switch (cmd) {
        case Get g -> fetchKey(g.key());
        case Put p -> storeEncrypted(p.key(), p.value());
        case Delete d -> deleteKey(d.key());
    };
}

// With guard conditions
String processWithValidation(Object obj) {
    return switch (obj) {
        case String s when s.length() > 0 -> s.toUpperCase();
        case Integer i when i > 0 -> "Positive: " + i;
        case null -> "Null value";
        default -> "Unknown";
    };
}
```

### 4. Replace Finalization with Cleaner API
**Pattern**: finalize() → Cleaner API or try-with-resources
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
import java.lang.ref.Cleaner;

public class Resource implements AutoCloseable {
    private static final Cleaner CLEANER = Cleaner.create();

    private final Cleaner.Cleanable cleanable;
    private final State state;

    static class State implements Runnable {
        private NativeResource nativeResource;

        State(NativeResource resource) {
            this.nativeResource = resource;
        }

        @Override
        public void run() {
            if (nativeResource != null) {
                nativeResource.release();
                nativeResource = null;
            }
        }
    }

    public Resource() {
        this.state = new State(allocateNativeResource());
        this.cleanable = CLEANER.register(this, state);
    }

    @Override
    public void close() {
        cleanable.clean();
    }
}
```

### 5. Replace Runtime.exec with ProcessBuilder
**Pattern**: Runtime.exec() → ProcessBuilder
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
ProcessBuilder builder = new ProcessBuilder()
    .command("ls", "-la")
    .directory(new File("/tmp"))
    .redirectErrorStream(true);

Process process = builder.start();

try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(process.getInputStream()))) {
    String line;
    while ((line = reader.readLine()) != null) {
        System.out.println(line);
    }
}

int exitCode = process.waitFor();
```

### 6. Adopt Record Classes for Data Transfer Objects
**Pattern**: Traditional POJO → Record classes
**Source**: https://medium.com/javarevisited/java-21-how-records-pattern-matching-sealed-classes-simplify-your-code-ece9551ba687
**AFTER**:
```java
// Replace traditional DTOs
record User(String username, String email, int age) {
    // Compact constructor for validation
    public User {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
    }

    // Custom methods
    public String displayName() {
        return username + " (" + email + ")";
    }
}

// Record pattern matching
void processUser(Object obj) {
    if (obj instanceof User(String name, String email, int age)) {
        System.out.println("User: " + name + ", age: " + age);
    }
}
```

### 7. Adopt Virtual Threads for High Concurrency
**Pattern**: Platform threads → Virtual threads
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
// Replace thread pools with virtual threads
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    IntStream.range(0, 10_000).forEach(i -> {
        executor.submit(() -> {
            Thread.sleep(Duration.ofSeconds(1));
            return i;
        });
    });
}

// Or create virtual threads directly
Thread.startVirtualThread(() -> {
    System.out.println("Running in virtual thread");
});

Thread vThread = Thread.ofVirtual()
    .name("virtual-thread-", 0)
    .start(() -> System.out.println("Task"));
```

### 8. Replace Deprecated Security Manager Usage
**Pattern**: Security Manager → alternative security mechanisms
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
// Remove Security Manager usage
// System.setSecurityManager(new SecurityManager()); // DEPRECATED

// Use alternative approaches:
// 1. Container-level security (Docker, Kubernetes)
// 2. OS-level permissions
// 3. Application-level authorization frameworks (Spring Security, etc.)

// For permission checks, use application-specific authorization
public void performSecureAction(User user, Action action) {
    if (!authorizationService.hasPermission(user, action)) {
        throw new AccessDeniedException("User not authorized");
    }
    action.execute();
}
```

### 9. Fix Reflection Access to Internal APIs
**Pattern**: Reflection on JDK internals → public API alternatives
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
// REMOVE setAccessible on internal JDK classes
// field.setAccessible(true); // Will throw InaccessibleObjectException

// Use VarHandles for field access
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class Example {
    private int value;
    private static final VarHandle VALUE;

    static {
        try {
            VALUE = MethodHandles.lookup()
                .findVarHandle(Example.class, "value", int.class);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public void setValue(int newValue) {
        VALUE.set(this, newValue);
    }

    public int getValue() {
        return (int) VALUE.get(this);
    }
}
```

### 10. Adopt Text Blocks for Multiline Strings
**Pattern**: String concatenation → Text blocks
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
// Replace concatenated strings
String sql = """
    SELECT u.id, u.username, u.email
    FROM users u
    WHERE u.active = true
      AND u.created_date > ?
    ORDER BY u.username
    """;

String json = """
    {
        "name": "%s",
        "email": "%s",
        "age": %d
    }
    """.formatted(name, email, age);

String html = """
    <html>
        <body>
            <h1>Welcome</h1>
            <p>Hello, %s!</p>
        </body>
    </html>
    """.formatted(username);
```

### 11. Use Sequenced Collections APIs
**Pattern**: Legacy collection access → SequencedCollection APIs
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
import java.util.*;

List<String> list = new ArrayList<>(List.of("a", "b", "c"));

// New sequenced collection methods
String first = list.getFirst();     // Instead of get(0)
String last = list.getLast();       // Instead of get(size() - 1)

list.addFirst("z");                 // Add at beginning
list.addLast("d");                  // Add at end

list.removeFirst();                 // Remove first element
list.removeLast();                  // Remove last element

// Reverse view
List<String> reversed = list.reversed();
```

### 12. Replace strictfp Modifier
**Pattern**: strictfp modifier → remove (default in Java 17+)
**Source**: https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html
**AFTER**:
```java
// Remove strictfp - all floating-point operations are strict by default
public class Calculator {
    // strictfp keyword no longer needed
    public double calculate(double x, double y) {
        return x * y + Math.sqrt(x);
    }
}
```

## Documentation
- Oracle Java 21 Migration Guide: https://docs.oracle.com/en/java/javase/21/migrate/
- Oracle JDK 21 Release Notes: https://www.oracle.com/java/technologies/javase/21-relnote-issues.html
- Java 21 Pattern Matching: https://nipafx.dev/java-21-pattern-matching/
- OpenRewrite Java 21 Migration: https://docs.openrewrite.org/recipes/java/migrate/upgradetojava21

## Actions
1. Update pom.xml files: Set maven.compiler.source and target to 21
2. Replace manual resource management: Convert to try-with-resources pattern
3. Refactor switch statements: Adopt pattern matching where beneficial
4. Remove finalize() methods: Use Cleaner API or try-with-resources
5. Replace Runtime.exec: Migrate to ProcessBuilder
6. Adopt Records: Convert DTOs to record classes
7. Consider virtual threads: Replace thread pools for high-concurrency scenarios
8. Remove Security Manager: Implement alternative authorization mechanisms
9. Fix reflection usage: Replace setAccessible on JDK internals with public APIs
10. Adopt text blocks: Replace string concatenation for multiline strings
11. Use new collection methods: Leverage getFirst(), getLast(), reversed()
12. Remove strictfp: Clean up obsolete modifiers


================================================================================


# Rule 3: Dependency Management

## Detection Patterns

```bash
# Find Maven pom.xml files
find . -name "pom.xml" -type f

# Detect unmaintained/old dependencies
grep -r "trinidad-api\|javax\.\|hibernate-entitymanager\|weld-core-impl\|javax.servlet-api\|javax.validation\|javax.el-api" --include="pom.xml"

# Check for old library versions
grep -r "version.*[0-9]\.[0-9]" --include="pom.xml" | grep -E "(trinidad|javax|hibernate|weld)"
```

## Transformations

### 1. Replace Apache MyFaces Trinidad with MyFaces Core 4.x
**Pattern**: `org.apache.myfaces.trinidad:trinidad-api` → `org.apache.myfaces.core:myfaces-api` + `myfaces-impl`
**Source**: Web search - Apache MyFaces official documentation + `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:79-81`

**AFTER**:
```xml
<properties>
    <myfaces-quarkus.version>4.1.1</myfaces-quarkus.version>
</properties>

<dependency>
    <groupId>org.apache.myfaces.core.extensions.quarkus</groupId>
    <artifactId>myfaces-quarkus</artifactId>
    <version>${myfaces-quarkus.version}</version>
</dependency>
```

**Alternative (Non-Quarkus)**:
```xml
<dependency>
    <groupId>org.apache.myfaces.core</groupId>
    <artifactId>myfaces-api</artifactId>
    <version>4.0.2</version>
</dependency>
<dependency>
    <groupId>org.apache.myfaces.core</groupId>
    <artifactId>myfaces-impl</artifactId>
    <version>4.0.2</version>
</dependency>
```

### 2. Migrate javax.* to jakarta.* Dependencies
**Pattern**: `javax.*` groupId/artifactId → `jakarta.*` equivalents
**Source**: https://www.jetbrains.com/guide/java/tutorials/migrating-javax-jakarta/update-dependencies/

**AFTER - Servlet API**:
```xml
<dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
    <version>6.1.0</version>
    <scope>provided</scope>
</dependency>
```

**AFTER - Validation API**:
```xml
<dependency>
    <groupId>jakarta.validation</groupId>
    <artifactId>jakarta.validation-api</artifactId>
    <version>3.0.2</version>
</dependency>
```

**AFTER - EL API**:
```xml
<dependency>
    <groupId>jakarta.el</groupId>
    <artifactId>jakarta.el-api</artifactId>
    <version>5.0.1</version>
</dependency>
```

**AFTER - Faces API**:
```xml
<dependency>
    <groupId>jakarta.faces</groupId>
    <artifactId>jakarta.faces-api</artifactId>
    <version>4.0.1</version>
</dependency>
```

### 3. Update Hibernate to Latest Stable Version
**Pattern**: `hibernate-entitymanager` → `hibernate-orm` with Jakarta support
**Source**: https://www.jetbrains.com/guide/java/tutorials/migrating-javax-jakarta/ + `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:94-99`

**AFTER**:
```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-orm</artifactId>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-validator</artifactId>
</dependency>
```

**Alternative (Non-Quarkus)**:
```xml
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>6.4.0.Final</version>
</dependency>
<dependency>
    <groupId>org.hibernate.validator</groupId>
    <artifactId>hibernate-validator</artifactId>
    <version>9.0.0.Final</version>
</dependency>
```

### 4. Update Weld CDI Implementation
**Pattern**: Old Weld 2.x → Weld 5.x/6.x for Jakarta EE 10/11
**Source**: Web search - Hibernate Validator Migration Guide

**AFTER - Weld 5.x (Jakarta EE 10)**:
```xml
<dependency>
    <groupId>org.jboss.weld</groupId>
    <artifactId>weld-core-impl</artifactId>
    <version>5.1.2.Final</version>
</dependency>
<dependency>
    <groupId>org.jboss.weld.servlet</groupId>
    <artifactId>weld-servlet-core</artifactId>
    <version>5.1.2.Final</version>
</dependency>
```

**Alternative (Quarkus CDI)**:
```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-arc</artifactId>
</dependency>
```

### 5. Update Logging Dependencies
**Pattern**: Consolidate log4j dependencies to latest stable version
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:69-77`

**AFTER**:
```xml
<properties>
    <log4j.version>2.25.2</log4j.version>
</properties>

<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-core</artifactId>
    <version>${log4j.version}</version>
</dependency>
<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-jul</artifactId>
    <version>${log4j.version}</version>
</dependency>
```

### 6. Update Test Dependencies
**Pattern**: JUnit 4 → JUnit 5, Update Mockito
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:134-169`

**AFTER**:
```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-junit5</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.8.0</version>
    <scope>test</scope>
</dependency>
```

### 7. Add Dependency Management with BOM
**Pattern**: Centralize version management with platform BOMs
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:283-307`

**AFTER**:
```xml
<properties>
    <quarkus.platform.version>3.28.3</quarkus.platform.version>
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
```

### 8. Update Commons Libraries
**Pattern**: commons-lang 2.x → commons-lang3
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:178-181`

**AFTER**:
```xml
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <version>3.14.0</version>
</dependency>
```

## Documentation

- Jakarta EE Migration Guide: https://jakarta.ee/specifications/platform/10/
- Apache MyFaces Core: https://myfaces.apache.org/
- Hibernate 6 Migration Guide: https://hibernate.org/orm/documentation/6.0/
- Hibernate Validator Migration: https://hibernate.org/validator/documentation/migration-guide/
- Weld CDI Documentation: https://weld.cdi-spec.org/
- JetBrains javax to jakarta Guide: https://www.jetbrains.com/guide/java/tutorials/migrating-javax-jakarta/
- Quarkus Migration Guide: https://quarkus.io/guides/migration-guide

## Actions

1. **Audit all pom.xml files** - Run detection patterns to identify unmaintained dependencies
2. **Replace Trinidad dependencies** - Remove `trinidad-api` and add `myfaces-core` or `myfaces-quarkus`
3. **Migrate javax to jakarta** - Update all `javax.*` dependencies to `jakarta.*` equivalents
4. **Update Hibernate** - Replace `hibernate-entitymanager` with `hibernate-orm` 6.x
5. **Update Weld CDI** - Upgrade from Weld 2.x to 5.x/6.x for Jakarta compatibility
6. **Consolidate logging** - Update log4j to latest stable 2.x version (2.25.2+)
7. **Modernize testing** - Migrate JUnit 4 to JUnit 5, update Mockito to 5.x
8. **Add BOM management** - Introduce platform BOM for centralized version control
9. **Update Commons libraries** - Replace commons-lang with commons-lang3
10. **Validate versions** - Check Maven Central for latest stable versions of all dependencies
11. **Run dependency:tree** - Verify no conflicting transitive dependencies remain


================================================================================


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


================================================================================


# Rule 5: Functional Module Consolidation

## Detection Patterns

```bash
# Find separate module directories
find . -type d -name "kernel-mgt" -o -name "kernel-svc" -o -name "kernel-logic" -o -name "lib-pam"

# Find SVC/MGT node type references
grep -r "SsmsNodeType\|NodeType\.(MGT\|SVC)\|getNodeType()\|setNodeType(" --include="*.java"

# Find module-specific Maven POMs
find . -name "pom.xml" -path "*/kernel-mgt/*" -o -name "pom.xml" -path "*/kernel-svc/*"

# Find node type conditionals
grep -r "switch.*getNodeType()\|if.*NodeType\.MGT\|if.*NodeType\.SVC" --include="*.java"

# Find separate functional module libraries
ls -d lib-pam lib-kernel-soapclient lib-kobil-utils 2>/dev/null
```

## Transformations

### 1. Maven Module Consolidation
**Pattern**: Merge `kernel-mgt`, `kernel-svc`, `kernel-logic` into unified module
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/pom.xml:15-19`
**AFTER**:
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.kobil.ssms</groupId>
    <artifactId>kernel</artifactId>
    <version>4.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <name>SSMS Kernel Module</name>
    <description>Unified kernel module containing all management and service functionality.</description>

    <!-- No sub-modules - single consolidated module -->
    <properties>
        <ssms.version>4.0.0-SNAPSHOT</ssms.version>
    </properties>
</project>
```

### 2. Remove Node Type Enum
**Pattern**: Delete `SsmsNodeType` enum and all references
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/lib-kobil-utils/src/com/kobil/config/SsmsNodeType.java:3-5`
**AFTER**:
```java
// File deleted - SsmsNodeType enum no longer needed in unified architecture
// All node type checks removed from codebase
```

### 3. Simplify Node Model
**Pattern**: Remove node type fields from domain objects
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/presentation/b2b/SsmsNode.java:21,43-48`
**AFTER**:
```java
package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.net.URL;

public class SsmsNode implements Serializable, Cloneable {

    private static final long serialVersionUID = 5073279573644105405L;

    private String nodeID;
    private SsmsNodeState nodeState;
    private boolean online = false;
    private URL externalUrl;
    private URL internalUrl;

    // nodeType field and getter/setter removed - no longer differentiate node types

    public String getNodeID() {
        return nodeID;
    }

    public void setNodeID(String nodeID) {
        this.nodeID = nodeID;
    }

    // Other getters/setters remain unchanged
}
```

### 4. Eliminate Node Type Conditionals
**Pattern**: Remove switch/if statements based on node type
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-svc/src/com/kobil/ssms/kernel/presentation/b2b/KernelServicesWs.java:701,709`
**AFTER**:
```java
// Remove node type switch statements
// Previous code checked nodeType and threw exceptions for invalid types
// After: Execute unified logic for all nodes

public void processNode(SsmsNode clonedNode) {
    // Unified processing - no node type checks
    // All functionality available on all nodes
    performNodeOperation(clonedNode);
}
```

### 5. Unified Source Directory Structure
**Pattern**: Merge separate module sources into single directory with package suffixes
**Source**: SSMS324_guideline.md:40-45
**AFTER**:
```
kernel/
└── src/
    └── main/
        └── java/
            └── com/
                └── kobil/
                    └── ssms/
                        └── kernel/
                            ├── logic/              # Former kernel-logic code
                            ├── mgt/                # Former kernel-mgt code
                            └── svc/                # Former kernel-svc code
```

## Documentation
- SSMS 3 to 4 Migration Guide: `/Users/hossein/Desktop/codeMigrator_v3/guidelines/SSMS324_guideline.md`
- Rule 5 Details: Lines 31-36
- Rule 6 Details: Lines 38-45 (Maven consolidation)

## Actions

1. **Merge Maven modules**: Consolidate `kernel-mgt`, `kernel-svc`, `kernel-logic` POMs into single `kernel/pom.xml`
2. **Restructure source directories**: Move code from `kernel-{mgt,svc,logic}/src/` into unified `kernel/src/` with package suffixes
3. **Delete SsmsNodeType enum**: Remove `lib-kobil-utils/src/com/kobil/config/SsmsNodeType.java`
4. **Remove node type fields**: Delete `nodeType` field and getters/setters from `SsmsNode`, `KernelNodePK`, and related classes
5. **Eliminate conditionals**: Remove all `switch(getNodeType())` and `if(nodeType == MGT/SVC)` logic
6. **Update test code**: Remove node type setup in tests (e.g., `SsmsNodeType.SVC` assignments)
7. **Merge functional modules**: Integrate PAM, ASM, SVM, SecOVID, SOM modules into unified kernel structure
8. **Update dependencies**: Remove inter-module dependencies between former mgt/svc/logic modules


================================================================================


# Rule 6: Maven Sub-Module Consolidation

## Detection Patterns

```bash
# Find multi-module structure
find . -name "kernel-logic" -o -name "kernel-mgt" -o -name "kernel-svc" | grep -E "kernel-(logic|mgt|svc)$"

# Find parent pom with modules
grep -r "<modules>" --include="pom.xml" | grep -E "kernel-(logic|mgt|svc)"

# Find sub-module pom files
find . -path "*/kernel-logic/pom.xml" -o -path "*/kernel-mgt/pom.xml" -o -path "*/kernel-svc/pom.xml"
```

## Transformations

### 1. Directory Structure Consolidation
**Pattern**: Merge `kernel-logic/`, `kernel-mgt/`, `kernel-svc/` → Single `src/` directory
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/` + Maven multi-module best practices

**AFTER**:
```
kernel/
├── pom.xml                    # Consolidated single-module POM
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/kobil/ssms/
│   │           ├── kernel/
│   │           │   ├── logic/
│   │           │   │   └── logic/     # Former kernel-logic content
│   │           │   ├── mgt/           # Former kernel-mgt content (if exists)
│   │           │   └── svc/           # Former kernel-svc content (if exists)
│   │           └── pkitool/
│   └── test/
│       └── java/
└── testdata/
```

### 2. Package Renaming with Suffixes
**Pattern**: Add `.logic`, `.mgt`, `.svc` suffixes to preserve module identity
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/`

**AFTER** (kernel-logic module files):
```java
// Former: kernel-logic/src/com/kobil/ssms/kernel/logic/MonitorLogic.java
package com.kobil.ssms.kernel.logic.logic;

import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;
import com.kobil.ssms.kernel.logic.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;

@ApplicationScoped
public class MonitorLogic {
    // Class implementation
}
```

**AFTER** (kernel-mgt module files):
```java
// Former: kernel-mgt/src/com/kobil/ssms/kernel/logic/MonitorLogic.java
package com.kobil.ssms.kernel.logic.mgt;

import com.kobil.ssms.kernel.logic.entity.MonitorRecord;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MonitorLogic {
    // Management-specific implementation
}
```

**AFTER** (kernel-svc module files):
```java
// Former: kernel-svc/src/com/kobil/ssms/kernel/servlet/SecurityHeadersFilter.java
package com.kobil.ssms.kernel.servlet.svc;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;

public class SecurityHeadersFilter implements Filter {
    // Service-specific implementation
}
```

### 3. Consolidated POM Configuration
**Pattern**: Merge dependencies from 3 sub-module POMs → Single POM
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml`

**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/maven-v4_0_0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.kobil.ssms.kernel</groupId>
    <artifactId>kernel</artifactId>
    <version>4.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <quarkus.platform.version>3.28.3</quarkus.platform.version>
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
        <!-- Merge all dependencies from kernel-logic, kernel-mgt, kernel-svc -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-arc</artifactId>
        </dependency>
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-hibernate-orm</artifactId>
        </dependency>
        <!-- ... additional dependencies ... -->
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>io.quarkus</groupId>
                <artifactId>quarkus-maven-plugin</artifactId>
                <version>${quarkus.platform.version}</version>
            </plugin>
        </plugins>
    </build>
</project>
```

### 4. Import Statement Updates
**Pattern**: Update cross-module imports to reflect new package structure
**Source**: Derived from package consolidation pattern

**AFTER**:
```java
// Update imports referencing former sub-modules
import com.kobil.ssms.kernel.logic.logic.TenantLogic;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantExecutor;
import com.kobil.ssms.kernel.logic.mgt.MonitorLogic;
import com.kobil.ssms.kernel.servlet.svc.SecurityHeadersFilter;
```

### 5. Parent POM Module Removal
**Pattern**: Remove `<modules>` section from parent POM
**Source**: Maven multi-module consolidation best practices

**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project>
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.kobil.ssms</groupId>
    <artifactId>kernel-parent</artifactId>
    <version>4.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <!-- REMOVED: <modules> section -->
    <!-- <modules>
        <module>kernel-logic</module>
        <module>kernel-mgt</module>
        <module>kernel-svc</module>
    </modules> -->

    <dependencyManagement>
        <!-- Shared dependency versions -->
    </dependencyManagement>
</project>
```

## Documentation
- Maven Multi-Module Guide: https://maven.apache.org/guides/mini/guide-multiple-modules.html
- Maven Consolidation Patterns: https://www.baeldung.com/maven-multi-module
- Package Refactoring Best Practices: Java SE Documentation

## Actions
1. Create consolidated directory: `kernel/src/main/java/com/kobil/ssms/kernel/{logic/logic,mgt,svc}/`
2. Move source files from `kernel-logic/src/` → `kernel/src/main/java/.../logic/logic/`
3. Move source files from `kernel-mgt/src/` → `kernel/src/main/java/.../mgt/`
4. Move source files from `kernel-svc/src/` → `kernel/src/main/java/.../svc/`
5. Update package declarations to add `.logic`, `.mgt`, `.svc` suffixes
6. Merge all dependencies from sub-module POMs into single `kernel/pom.xml`
7. Update all import statements to reflect new package paths
8. Remove sub-module directories and POMs
9. Remove `<modules>` section from parent POM
10. Update inter-module dependencies to use new package paths
11. Consolidate test sources following same pattern
12. Run `mvn clean compile` to verify compilation


================================================================================


# Rule 7: Library Consolidation

## Detection Patterns

```bash
# Find all separate library directories
find . -maxdepth 1 -type d -name "lib-*" ! -name "lib-kernel-soapclient" ! -name "lib-codec-iaik"

# Find Maven dependencies referencing libraries to merge
grep -r "lib-kobil-utils\|lib-pam\|lib-trinidad-additional-tags" --include="pom.xml"

# Find source files using library packages
grep -r "com\.kobil\.utils\|com\.kobil\.ssms\.pam\|de\.flexsecure\.myfaces\.trinidad" --include="*.java"
```

## Transformations

### 1. Maven Module Structure Consolidation
**Pattern**: Separate library projects → Integrated kernel submodules
**Source**: Web search (Maven multi-module best practices)

**AFTER**:
```xml
<!-- kernel/pom.xml - Add new modules -->
<modules>
    <module>kernel-logic</module>
    <module>kernel-mgt</module>
    <module>kernel-svc</module>
    <module>kernel-module</module>
    <module>kernel-utils</module>
    <module>kernel-pam</module>
    <module>kernel-trinidad-tags</module>
</modules>
```

### 2. Move lib-kobil-utils to kernel-utils
**Pattern**: `lib-kobil-utils/` → `kernel/kernel-utils/`
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/lib-kobil-utils`

**AFTER**:
```xml
<!-- kernel/kernel-utils/pom.xml -->
<project>
    <parent>
        <artifactId>kernel</artifactId>
        <groupId>com.kobil.ssms</groupId>
        <version>3.10.0-SNAPSHOT</version>
    </parent>

    <modelVersion>4.0.0</modelVersion>
    <artifactId>kernel-utils</artifactId>
    <name>SSMS Kernel Utils</name>

    <dependencies>
        <dependency>
            <groupId>com.sun.xml.ws</groupId>
            <artifactId>jaxws-rt</artifactId>
        </dependency>
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>javax.servlet-api</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-1.2-api</artifactId>
        </dependency>
    </dependencies>

    <build>
        <sourceDirectory>src</sourceDirectory>
    </build>
</project>
```

### 3. Move lib-pam to kernel-pam
**Pattern**: `lib-pam/` → `kernel/kernel-pam/`
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/lib-pam/src/com/kobil/ssms/pam/PamInterface.java:1`

**AFTER**:
```xml
<!-- kernel/kernel-pam/pom.xml -->
<project>
    <parent>
        <artifactId>kernel</artifactId>
        <groupId>com.kobil.ssms</groupId>
        <version>3.10.0-SNAPSHOT</version>
    </parent>

    <modelVersion>4.0.0</modelVersion>
    <artifactId>kernel-pam</artifactId>
    <name>SSMS Kernel PAM</name>

    <dependencies>
        <!-- Reference consolidated utils -->
        <dependency>
            <groupId>com.kobil.ssms</groupId>
            <artifactId>kernel-utils</artifactId>
            <version>${project.version}</version>
        </dependency>
    </dependencies>

    <build>
        <sourceDirectory>src</sourceDirectory>
    </build>
</project>
```

### 4. Move lib-trinidad-additional-tags to kernel-trinidad-tags
**Pattern**: `lib-trinidad-additional-tags/` → `kernel/kernel-trinidad-tags/`
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags`

**AFTER**:
```xml
<!-- kernel/kernel-trinidad-tags/pom.xml -->
<project>
    <parent>
        <artifactId>kernel</artifactId>
        <groupId>com.kobil.ssms</groupId>
        <version>3.10.0-SNAPSHOT</version>
    </parent>

    <modelVersion>4.0.0</modelVersion>
    <artifactId>kernel-trinidad-tags</artifactId>
    <name>SSMS Kernel Trinidad Additional Tags</name>

    <dependencies>
        <dependency>
            <groupId>org.apache.myfaces.trinidad</groupId>
            <artifactId>trinidad-api</artifactId>
        </dependency>
        <dependency>
            <groupId>org.apache.myfaces.trinidad</groupId>
            <artifactId>trinidad-impl</artifactId>
        </dependency>
    </dependencies>

    <build>
        <sourceDirectory>src</sourceDirectory>
    </build>
</project>
```

### 5. Update Dependency References in Consuming Modules
**Pattern**: External library dependency → Internal module dependency
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/pom.xml:30-82`

**AFTER**:
```xml
<!-- kernel/pom.xml - Update dependencyManagement -->
<dependencyManagement>
    <dependencies>
        <!-- Keep separate libraries -->
        <dependency>
            <groupId>com.kobil.ssms</groupId>
            <artifactId>lib-codec-iaik</artifactId>
            <version>${lib_codec_iaik.version}</version>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>com.kobil.ssms</groupId>
            <artifactId>${lib_soapclient}</artifactId>
            <version>${lib_soapclient.version}</version>
        </dependency>

        <!-- Replace external deps with internal modules -->
        <dependency>
            <groupId>com.kobil.ssms</groupId>
            <artifactId>kernel-utils</artifactId>
            <version>${project.version}</version>
        </dependency>
        <dependency>
            <groupId>com.kobil.ssms</groupId>
            <artifactId>kernel-pam</artifactId>
            <version>${project.version}</version>
        </dependency>
        <dependency>
            <groupId>com.kobil.ssms</groupId>
            <artifactId>kernel-trinidad-tags</artifactId>
            <version>${project.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 6. Update Module pom.xml Files
**Pattern**: `lib-kobil-utils` → `kernel-utils` in dependencies
**Source**: Web search (Maven multi-module patterns)

**AFTER**:
```xml
<!-- kernel/kernel-logic/pom.xml -->
<dependencies>
    <dependency>
        <groupId>com.kobil.ssms</groupId>
        <artifactId>kernel-utils</artifactId>
    </dependency>
    <dependency>
        <groupId>com.kobil.ssms</groupId>
        <artifactId>kernel-pam</artifactId>
    </dependency>
    <!-- lib-codec-iaik remains external -->
    <dependency>
        <groupId>com.kobil.ssms</groupId>
        <artifactId>lib-codec-iaik</artifactId>
        <scope>provided</scope>
    </dependency>
    <!-- lib-kernel-soapclient remains external -->
    <dependency>
        <groupId>com.kobil.ssms</groupId>
        <artifactId>lib-kernel-soapclient</artifactId>
    </dependency>
</dependencies>
```

### 7. Remove Version Properties for Consolidated Libraries
**Pattern**: Remove version properties for merged libs
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/pom.xml:30-33`

**AFTER**:
```xml
<!-- kernel/pom.xml - properties section -->
<properties>
    <ssms.version>3.10.0-SNAPSHOT</ssms.version>

    <!-- Keep separate library versions -->
    <lib_soapclient>lib-kernel-soapclient</lib_soapclient>
    <lib_soapclient.version>MT-1.14.0-SNAPSHOT</lib_soapclient.version>
    <lib_codec_iaik.version>MT-1.18.0-SNAPSHOT</lib_codec_iaik.version>

    <!-- Remove consolidated library versions:
         lib_kobil_utils.version
         lib_pam.version
         lib_trinidad_additional_tags.version
    -->
</properties>
```

## Documentation
- Maven Multi-Module Guide: https://maven.apache.org/guides/mini/guide-multiple-modules.html
- Monorepo with Maven: https://www.transcendsoftware.se/posts/how-to-structure-a-java-monorepo-using-maven-and-github/
- SSMS Migration Guidelines: `/Users/hossein/Desktop/codeMigrator_v3/guidelines/SSMS324_guideline.md` (Rule 7)

## Actions

1. Create new module directories under `kernel/`:
   - `mkdir kernel/kernel-utils kernel/kernel-pam kernel/kernel-trinidad-tags`

2. Move source code to new modules:
   - `mv lib-kobil-utils/src kernel/kernel-utils/`
   - `mv lib-kobil-utils/testsrc kernel/kernel-utils/`
   - `mv lib-pam/src kernel/kernel-pam/`
   - `mv lib-trinidad-additional-tags/src kernel/kernel-trinidad-tags/`
   - `mv lib-trinidad-additional-tags/testsrc kernel/kernel-trinidad-tags/`

3. Create pom.xml for each new module (kernel-utils, kernel-pam, kernel-trinidad-tags)

4. Update `kernel/pom.xml` to include new modules in `<modules>` section

5. Update `kernel/pom.xml` dependencyManagement to replace external library references with internal modules

6. Remove version properties for consolidated libraries from `kernel/pom.xml`

7. Update all consuming module pom.xml files (kernel-logic, kernel-mgt, kernel-svc, kernel-module):
   - Replace `lib-kobil-utils` with `kernel-utils`
   - Replace `lib-pam` with `kernel-pam`
   - Replace `lib-trinidad-additional-tags` with `kernel-trinidad-tags`
   - Remove version specifications (use parent project version)

8. Verify no import statements need changes (package names remain the same)

9. Delete old library directories after successful migration:
   - `rm -rf lib-kobil-utils lib-pam lib-trinidad-additional-tags`

10. Run `mvn clean install` from kernel root to verify build succeeds


================================================================================


# Rule 8: JPA/Hibernate Update

## Detection Patterns
```bash
grep -rE "javax\.persistence|hibernate\.jpa\.HibernatePersistenceProvider|persistence_2_0\.xsd|GenerationType\.AUTO|@Type\(type=" --include="*.{java,xml}"
```

## Transformations

### 1. Package Namespace Migration (javax → jakarta)
**Pattern**: `javax.persistence.*` → `jakarta.persistence.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelActivationdata.java:6-17`
**AFTER**:
```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
```

### 2. Persistence Unit XML Schema Update
**Pattern**: `persistence_2_0.xsd` → `persistence_3_0.xsd`, version `2.0` → `3.0`
**Source**: `https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html`
**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
             https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd"
             version="3.0">
    <persistence-unit name="ssms_kernel" transaction-type="RESOURCE_LOCAL">
        <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>
        <properties>
            <property name="jakarta.persistence.jdbc.driver" value="org.postgresql.Driver"/>
            <property name="hibernate.show_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

### 3. StaticMetamodel Annotations
**Pattern**: Ensure `@StaticMetamodel` uses `jakarta.persistence.metamodel`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelUser_.java:3-5`
**AFTER**:
```java
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-24T14:41:19.198+0200")
@StaticMetamodel(KernelUser.class)
public class KernelUser_ extends KernelUserBase_ {
    public static volatile ListAttribute<KernelUser, KernelUserRoleMgt> userRoles;
    public static volatile ListAttribute<KernelUser, KernelUserGroup> kernelUserGroups;
}
```

### 4. ID Generation Strategy with Sequences
**Pattern**: Update `@GeneratedValue` with explicit `@SequenceGenerator`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelActivationdata.java:47-50`
**AFTER**:
```java
@Id
@Column(name="ks_id")
@GeneratedValue(strategy=GenerationType.AUTO, generator = "kernelActivationDataG1")
@SequenceGenerator(name = "kernelActivationDataG1", sequenceName = "inc_kernel_activationdata_id")
public int getId() {
    return this.id;
}
```

**Note**: Hibernate 6 uses allocation size of 50 by default for sequences. Add `allocationSize=1` if needed:
```java
@SequenceGenerator(name = "kernelActivationDataG1",
                   sequenceName = "inc_kernel_activationdata_id",
                   allocationSize = 1)
```

### 5. Deprecated @Type Annotation Replacement
**Pattern**: `@Type(type="...")` → `@Convert(converter=...)`
**Source**: `https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html`
**AFTER**:
```java
@Convert(converter=YesNoConverter.class)
boolean isActive;
```

**Converter Implementation**:
```java
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class YesNoConverter implements AttributeConverter<Boolean, String> {
    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        return Boolean.TRUE.equals(attribute) ? "Y" : "N";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return "Y".equals(dbData);
    }
}
```

### 6. Hibernate Filter Annotations
**Pattern**: `@Filter` remains in `org.hibernate.annotations` but verify compatibility
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelGroup.java:16,25-26`
**AFTER**:
```java
import org.hibernate.annotations.Filter;

@Entity
@Table(name="kernel_group")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelGroup extends KernelTenantBase implements Serializable {
    // Entity implementation
}
```

### 7. Named Native Queries with Callable Functions
**Pattern**: `@NamedNativeQuery(callable=true)` → `@NamedStoredProcedureQuery`
**Source**: `https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html`
**AFTER**:
```java
@NamedStoredProcedureQuery(
    name = "personAndPhones",
    procedureName = "fn_person_and_phones",
    resultSetMappings = "personWithPhonesResultMapping",
    hints = @QueryHint(name = "org.hibernate.callableFunction", value = "true"),
    parameters = @StoredProcedureParameter(type = Long.class)
)
```

## Documentation
- Hibernate 6.0 Migration Guide: https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html
- Quarkus Hibernate ORM Guide: https://quarkus.io/guides/hibernate-orm
- Quarkus Migration Guide 3.0: https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0:-Hibernate-ORM-5-to-6-migration
- Jakarta Persistence 3.0 Spec: https://jakarta.ee/specifications/persistence/3.0/

## Actions
1. Replace all `javax.persistence.*` imports with `jakarta.persistence.*` in entity classes
2. Update `persistence.xml` schema namespace to Jakarta EE and version to 3.0
3. Update `javax.persistence.*` property names to `jakarta.persistence.*` in configuration files
4. Review and update `@SequenceGenerator` allocation sizes (default changed from 1 to 50 in Hibernate 6)
5. Replace deprecated `@Type` annotations with `@Convert` and implement AttributeConverter classes
6. Verify `@StaticMetamodel` classes use `jakarta.persistence.metamodel` imports
7. Update any `@NamedNativeQuery` with `callable=true` to `@NamedStoredProcedureQuery`
8. Test with Quarkus-bundled Hibernate version (6.2+) for compatibility
9. Consider setting `quarkus.hibernate-orm.database.orm-compatibility.version = 5.6` if migration issues arise


================================================================================


# Rule 9: Database Management System Support

## Detection Patterns
```bash
# Find database-specific configurations
grep -r "hibernate\.dialect|jakarta\.persistence\.jdbc|DatabaseTypes|@GeneratedValue|@SequenceGenerator" \
  --include="*.{java,xml,properties}"

# Find EntityManager producers
grep -r "EntityManager|EntityManagerFactory|@Produces" \
  --include="*.java"

# Find persistence configuration
find . -name "persistence.xml"
```

## Transformations

### 1. Multi-Database EntityManager Producers
**Pattern**: Create separate producer classes for each DBMS (Oracle, MySQL, PostgreSQL, MSSQL, HSQL)
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerOracleProducer.java`

**AFTER**:
```java
@ApplicationScoped
public class EntityManagerOracleProducer extends EntityManagerProducerTest {

    @Produces
    @RequestScoped
    public EntityManager produceEntityManager() throws Exception {
        return super.produceEntityManager();
    }

    protected Map<String, String> getSetting() {
        Map<String, String> settings = new HashMap<>();
        Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.ORACLE);

        String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
                + "/"
                + databaseProperties.getProperty(DATABASE_NAME);

        settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
        settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
        settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
        settings.put("jakarta.persistence.jdbc.driver", DatabaseTypes.ORACLE.getDriver());
        settings.put("hibernate.dialect", DatabaseTypes.ORACLE.getHibernateDialect());

        return settings;
    }

    @Override
    protected DatabaseTypes getDbType() {
        return DatabaseTypes.ORACLE;
    }
}
```

### 2. DatabaseTypes Enum with All DBMS
**Pattern**: Centralized enum containing connection details and dialects for all supported databases
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/DatabaseTypes.java`

**AFTER**:
```java
public enum DatabaseTypes {
    MYSQL("mysql", 3306, "MySQL Server", "jdbc:mysql",
          "com.mysql.jdbc.Driver",
          "org.hibernate.dialect.MySQLInnoDBDialect", false,
          "jdbc:mysql://" + DEFAULT_HOST + ":3306/" + DEFAULT_DB,
          "?useUnicode=true&characterEncoding=utf-8"),

    MSSQL("mssql", 1433, "MS SQL Server", "jdbc:sqlserver",
          "com.microsoft.sqlserver.jdbc.SQLServerDriver",
          "com.kobil.ssms.kernel.logic.jpa.SsmsSQLServerDialect", false,
          "jdbc:sqlserver://" + DEFAULT_HOST + ":1433;databaseName=" + DEFAULT_DB,
          ";encrypt=false"),

    ORACLE("oracle", 1521, "Oracle DB Server", "jdbc:oracle:thin",
           "oracle.jdbc.driver.OracleDriver",
           "org.hibernate.dialect.Oracle10gDialect", false,
           "jdbc:oracle:thin:@(DESCRIPTION=(LOAD_BALANCE=on)(ADDRESS=(PROTOCOL=TCP)(HOST="
           + DEFAULT_HOST + ")(PORT=1521))(CONNECT_DATA=(SERVICE_NAME=" + DEFAULT_DB + ")))",
           null),

    POSTGRESQL("postgresql", 5432, "PostgreSQL Server", "jdbc:postgresql",
               "org.postgresql.Driver",
               "com.kobil.ssms.kernel.logic.jpa.SsmsPostgreSqlDialect", false,
               "jdbc:postgresql://" + DEFAULT_HOST + ":5432/" + DEFAULT_DB,
               null),

    HSQL("hsql", 0, "HSSQL_Mem", "jdbc:hsqldb:mem", null,
         "org.hibernate.dialect.HSQLDialect", true, null, null);

    private String driver;
    private String hibernateDialect;
    private boolean forTestOnly;

    public String getDriver() { return driver; }
    public String getHibernateDialect() { return hibernateDialect; }
    public boolean isForTestOnly() { return forTestOnly; }
}
```

### 3. MySQL EntityManager Configuration with C3P0 Pool
**Pattern**: MySQL requires specific connection pool settings
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerMySqlProducer.java:58-69`

**AFTER**:
```java
protected Map<String, String> getSetting() {
    Map<String, String> settings = new HashMap<>();
    Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.MYSQL);

    String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
            + "/" + databaseProperties.getProperty(DATABASE_NAME);

    // C3P0 connection pool settings
    settings.put(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT, Integer.toString(30000));
    settings.put(HibernateC3P0ConnectionPoolSettings.TIMEOUT, Integer.toString(600));
    settings.put(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS, Integer.toString(30));
    settings.put(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY, Integer.toString(1000));
    settings.put(HibernateC3P0ConnectionPoolSettings.MIN_SIZE, Integer.toString(1));
    settings.put(HibernateC3P0ConnectionPoolSettings.MAX_SIZE, Integer.toString(15));

    settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
    settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
    settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
    settings.put("hibernate.dialect", "org.hibernate.dialect.MySQLInnoDBDialect");

    return settings;
}
```

### 4. PostgreSQL Connection Test Configuration
**Pattern**: PostgreSQL requires connection testing configuration
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerPostgreSqlProducer.java:55-63`

**AFTER**:
```java
protected Map<String, String> getSetting() {
    Map<String, String> settings = new HashMap<>();
    Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.POSTGRESQL);

    String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
            + "/" + databaseProperties.getProperty(DATABASE_NAME);

    // PostgreSQL connection testing
    settings.put("hibernate.c3p0.preferredTestQuery", "SELECT 1");
    settings.put("hibernate.c3p0.testConnectionOnCheckout", "true");

    settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
    settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
    settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
    settings.put("jakarta.persistence.jdbc.driver", DatabaseTypes.POSTGRESQL.getDriver());
    settings.put("hibernate.dialect", DatabaseTypes.POSTGRESQL.getHibernateDialect());

    return settings;
}
```

### 5. HSQL In-Memory Database for Testing
**Pattern**: HSQL configured for automated test suites with in-memory database
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerHSQLProducer.java:27-64`

**AFTER**:
```java
@ApplicationScoped
public class EntityManagerHSQLProducer extends EntityManagerProducerTest {
    private static final String SQLDB_URL = "jdbc:hsqldb:mem:ssms_db_test";
    private static final String SQLDB_PASS = "root";
    private static final String SQLDB_USER = "root";

    protected Map<String, String> getSetting() {
        Properties databaseProperties = UnitTestUtils.getDatabaseProperties(this.getDbType());

        String dburl = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_URL);
        String dbUsername = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_USER);
        String dbPass = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_PASS);

        Map<String, String> settings = new HashMap<>();
        settings.put("jakarta.persistence.jdbc.user", StringUtils.isEmpty(dbUsername) ? SQLDB_USER : dbUsername);
        settings.put("jakarta.persistence.jdbc.password", StringUtils.isEmpty(dbPass) ? SQLDB_PASS : dbPass);
        settings.put("jakarta.persistence.jdbc.url", StringUtils.isEmpty(dburl) ? SQLDB_URL : dburl);
        settings.put("hibernate.dialect", "org.hibernate.dialect.HSQLDialect");

        return settings;
    }

    @Override
    protected DatabaseTypes getDbType() {
        return DatabaseTypes.HSQL;
    }
}
```

### 6. Unified ID Generation with @SequenceGenerator
**Pattern**: Use GenerationType.AUTO with @SequenceGenerator for cross-database compatibility
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelGroup.java:40-41`

**AFTER**:
```java
@Entity
@Table(name = "KERNEL_GROUP")
public class KernelGroup implements Serializable {

    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy=GenerationType.AUTO, generator = "KERNELGROUPG1")
    @SequenceGenerator(name = "KERNELGROUPG1", sequenceName = "inc_kernel_group_id")
    private Long id;

    // Other fields
}
```

### 7. MS SQL Server URL Format
**Pattern**: MSSQL uses semicolon-delimited parameters in JDBC URL
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerMsSqlProducer.java:52-60`

**AFTER**:
```java
protected Map<String, String> getSetting() {
    Map<String, String> settings = new HashMap<>();
    Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.MSSQL);

    // MSSQL uses semicolon separator
    String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
            + ";databaseName="
            + databaseProperties.getProperty(DATABASE_NAME);

    settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
    settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
    settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
    settings.put("hibernate.dialect", DatabaseTypes.MSSQL.getHibernateDialect());

    return settings;
}
```

## Documentation
- Hibernate Dialect Best Practices: https://vladmihalcea.com/hibernate-dialect/
- Jakarta EE JPA Configuration: https://quarkus.io/guides/hibernate-orm
- Multi-Database JDBC Configuration: https://thorben-janssen.com/jdbc-connection-and-dialect-in-hibernate/

## Actions
1. Create DatabaseTypes enum with all 5 DBMS configurations (Oracle, MySQL, PostgreSQL, MSSQL, HSQL)
2. Implement separate EntityManager producer classes for each database
3. Configure database-specific connection pool settings (C3P0 for MySQL, connection testing for PostgreSQL)
4. Update entity ID generation to use @GeneratedValue with @SequenceGenerator for cross-database compatibility
5. Update JDBC URL formats per database requirements (semicolon for MSSQL, forward slash for others)
6. Ensure HSQL is configured with in-memory database for automated tests only (forTestOnly = true)
7. Set hibernate.dialect explicitly for each database in EntityManager settings


================================================================================


# Rule 10: Data Security & Encryption

## Detection Patterns
```bash
grep -r "DatabaseEncryption\|encryptDbData\|decryptDbData\|ENCRYPTION_KEY\|ENCRYPTION_ALGORITHM" --include="*.java"
grep -r "@Lob.*binaryValue\|PropertyFlags.VALUE_ENCRYPTED" --include="*.java"
grep -r "databaseEncryptionKey\|createDbCiphers" --include="*.{java,xml,properties}"
```

## Transformations

### 1. Encryption Infrastructure - No Changes Required
**Pattern**: Preserve existing `DatabaseEncryption` class and encryption mechanisms intact
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/dbenc/DatabaseEncryption.java`
**AFTER**:
```java
public class DatabaseEncryption {
    public static final String ENCRYPTION_ALGORITHM = "AES";
    public static final String ENCRYPTION_CRYPTOMODE = "CBC";
    public static final String ENCRYPTION_PADDING = "PKCS5PADDING";
    public static final byte[] ENCRYPTION_ALGORITHM_IV = { (byte) 0x00, (byte) 0x01, /* ... */ };

    // Encryption key distributed across multiple classes for security
    private static final String CODE_KEY_PART3 = "61737465724B6579";
    public static final byte[] ENCRYPTION_KEY = ByteUtils.hexStringToByteArray(
        KernelCVCertificateLogic.getPart1() +
        X509CertificateLogic.getPart2() +
        CODE_KEY_PART3 +
        LicenceManagementLogic.getPart4()
    );

    // Keep existing cipher initialization and encrypt/decrypt methods unchanged
    public static byte[] encryptDbData(byte[] data) throws DatabaseDecryptionException {
        synchronized (dataEncryptionCipher) {
            return dataEncryptionCipher.doFinal(data);
        }
    }

    public static byte[] decryptDbData(byte[] data) throws DatabaseDecryptionException {
        synchronized (dataDecryptionCipher) {
            return dataDecryptionCipher.doFinal(data);
        }
    }
}
```

### 2. Column-Based Encryption Entities - Preserve JPA Mappings
**Pattern**: Keep `@Lob` byte array columns and encryption flag logic intact
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelUserProperty.java:84-90,179-184`
**AFTER**:
```java
@Entity
@Table(name = "kernel_user_property")
public class KernelUserProperty extends KernelTenantBase implements KernelProperty {

    @Lob
    public byte[] getBinaryValue() {
        return this.binaryValue;
    }

    public void setBinaryValue(byte[] binaryValue) {
        this.binaryValue = binaryValue;
    }

    @Override
    @Transient
    public byte[] getDecryptedBinaryValue() {
        if ((flags & PropertyFlags.VALUE_ENCRYPTED.getKey()) == PropertyFlags.VALUE_ENCRYPTED.getKey()) {
            return decryptedBinaryValue;  // Use cached decrypted value
        } else {
            return binaryValue;  // Return unencrypted value directly
        }
    }
}
```

### 3. Salt-Based Encryption - Maintain Backward Compatibility
**Pattern**: Keep `SaltEncryption` utility using same key and IV
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/SaltEncryption.java:31,84-95`
**AFTER**:
```java
public class SaltEncryption {
    private static final AlgorithmParameterSpec spec =
        new IvParameterSpec(DatabaseEncryption.ENCRYPTION_ALGORITHM_IV);
    private static final int SALT_SIZE = 20;

    private static byte[] encryptData(final byte[] data) throws LogicLayerInternalErrorException {
        Cipher encryptionCipher = createCipher();
        encryptionCipher.init(
            Cipher.ENCRYPT_MODE,
            new SecretKeySpec(DatabaseEncryption.ENCRYPTION_KEY, DatabaseEncryption.ENCRYPTION_ALGORITHM),
            spec
        );
        return encryptionCipher.doFinal(data);
    }

    // Same IV and key ensures existing encrypted data remains decryptable
}
```

### 4. Encryption Key Initialization - Verify Key Loading
**Pattern**: Database encryption key loaded from config.xml, decrypted with code key
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/dbenc/DatabaseEncryption.java:96-115`
**AFTER**:
```java
public static void createDbCiphers(LocalConfig localConfig) throws DatabaseDecryptionException {
    String databaseEncryptionKey = localConfig.getDatabase().getDatabaseEncryptionKey();
    if (databaseEncryptionKey == null || databaseEncryptionKey.trim().isEmpty()) {
        throw new DatabaseDecryptionException("No Database Encryption key found in config.xml");
    }

    byte[] encryptedDbKey = Base64.decode(databaseEncryptionKey);
    DatabaseEncryption.createDbCiphers(encryptedDbKey);

    // Decrypts DB key using static ENCRYPTION_KEY (code key)
    // Initializes dataEncryptionCipher and dataDecryptionCipher
    // No key regeneration - existing keys must work
}
```

### 5. Test Encryption Backward Compatibility
**Pattern**: Verify existing encrypted data can be decrypted post-migration
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/utilities/tests/DatabaseEncryptionTest.java:46-53`
**AFTER**:
```java
@Test
public void encryptAndDecryptAesDeviceUniqueKeyWithValidKey()
    throws DatabaseDecryptionException, NoSuchAlgorithmException {

    // Create encryption key using existing mechanism
    byte[] encryptedDbKey = DatabaseEncryption.createNewEncryptedDbKey();
    byte[] deviceUniqueKey = create256BitAESKey().getEncoded();

    // Initialize ciphers with existing key
    DatabaseEncryption.createDbCiphers(encryptedDbKey);

    // Test round-trip encryption/decryption
    byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
    byte[] decryptedDeviceUniqueKey = DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);

    assertArrayEquals(deviceUniqueKey, decryptedDeviceUniqueKey,
        "encryption/decryption AES does not deliver same result");
}
```

## Documentation
- Java Cryptography: https://docs.oracle.com/javase/8/docs/technotes/guides/security/crypto/CryptoSpec.html
- JPA Attribute Converters: https://thorben-janssen.com/how-to-use-jpa-type-converter-to/
- Database Column Encryption: https://sultanov.dev/blog/database-column-level-encryption-with-spring-data-jpa/

## Actions
1. Verify `DatabaseEncryption` class remains unchanged in migration
2. Confirm `ENCRYPTION_KEY` parts from multiple classes are preserved
3. Validate `databaseEncryptionKey` in config.xml is not modified
4. Test decryption of existing encrypted columns (user properties, group properties)
5. Run `DatabaseEncryptionTest` suite to verify backward compatibility
6. Ensure no key regeneration occurs during migration
7. Validate `@Lob` byte array mappings remain intact
8. Confirm PropertyFlags.VALUE_ENCRYPTED logic unchanged
9. Test SaltEncryption with existing encrypted data
10. Document that encryption keys are distributed security mechanism (DO NOT consolidate)


================================================================================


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


================================================================================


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


================================================================================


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


================================================================================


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


================================================================================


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


================================================================================


# Rule 16: Entity Migration

## Detection Patterns
```bash
# Find entity classes with javax.persistence imports
grep -r "javax\.persistence" --include="*.java" | grep -E "@Entity|@Table|@Column|@Id|@Version"

# Find entity listener classes
grep -r "@PrePersist|@PostPersist|@PreUpdate|@PostUpdate|@PreRemove|@PostRemove" --include="*.java"

# Find Hibernate-specific annotations
grep -r "org\.hibernate\.annotations" --include="*.java" | grep -E "@Cache|@GenericGenerator|@Type"

# Find EntityManager usage with javax namespace
grep -r "javax\.persistence\.EntityManager" --include="*.java"
```

## Transformations

### 1. Jakarta Persistence Import Migration
**Pattern**: `javax.persistence.*` → `jakarta.persistence.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelTenantRoleReferenceData.java:3-7`
**AFTER**:
```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
```

### 2. Entity Class with Jakarta Annotations
**Pattern**: Update `@Entity`, `@Table`, `@Column`, `@Id`, `@Version` annotations to Jakarta namespace
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelTenantRoleReferenceData.java:12-14`
**AFTER**:
```java
@Entity
@Table(name="mT_role_reference_data")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelTenantRoleReferenceData {

    private int id;
    private String role;
    private long jpaVersion;

    @Id
    @Column(name="ks_id")
    public int getId() {
        return this.id;
    }

    @Version
    public long getJpaVersion() {
        return this.jpaVersion;
    }
}
```

### 3. Entity Listener Migration
**Pattern**: Update lifecycle callback annotations to Jakarta namespace
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/tenant/TenantEntityListener.java:5,19`
**AFTER**:
```java
import jakarta.persistence.PrePersist;

@UsedOutsideOfCDIContext
public class TenantEntityListener {

    @PrePersist
    public void addTenantIdBeforePersist(KernelTenantBaseInterface entity) {
        if (entity.getKsTid() == null) {
            TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
            UUID currentTenantID = tenantCtx.getKsTenantId();
            entity.setKsTid(currentTenantID);
        }
    }
}
```

### 4. Hibernate 6 ID Generator with IdGeneratorType
**Pattern**: Replace `@GenericGenerator` with `@IdGeneratorType` and `BeforeExecutionGenerator`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/entities/KernelUser.java:11-14,75-103`
**AFTER**:
```java
import org.hibernate.annotations.IdGeneratorType;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;

@Entity
@Table(name = "kernel_user")
public class KernelUser extends KernelTenantBase {

    @Id
    @GeneratedKsUidValue
    @Column(name = "ks_uid")
    public String getUid() {
        return this.ksUid;
    }

    @IdGeneratorType(KsUidGenerator.class)
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD})
    public @interface GeneratedKsUidValue {
    }

    public static class KsUidGenerator implements BeforeExecutionGenerator {
        Random random;

        public KsUidGenerator() {
            try {
                random = SecureRandom.getInstance("SHA1PRNG");
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public EnumSet<EventType> getEventTypes() {
            return EventTypeSets.INSERT_ONLY;
        }

        @Override
        public Object generate(SharedSessionContractImplementor session,
                             Object owner, Object currentValue, EventType eventType) {
            return generateRandomAlphaNumericString(64);
        }
    }
}
```

### 5. Hibernate Cache Annotations
**Pattern**: Update Hibernate cache annotations to work with Hibernate 6
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/entities/KernelUser.java:9-10,27`
**AFTER**:
```java
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "kernel_user")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE,
       region = "kernelUserEntity-cache")
public class KernelUser extends KernelTenantBase {
    // Entity fields and methods
}
```

### 6. EntityManager and Query API
**Pattern**: Update EntityManager usage with Jakarta imports and Hibernate 6 query hints
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/application/KernelUserLogic.java:6-14,36-37,59-62`
**AFTER**:
```java
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public static final String CACHEABLE = "org.hibernate.cacheable";
public static final String CACHE_REGION = "org.hibernate.cacheRegion";

public KernelUser getUser(@Nonnull String userLoginId) {
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
    Root<KernelUser> root = cQuery.from(KernelUser.class);
    cQuery.where(cb.equal(root.get(KernelUser_.userLoginId), userLoginId));

    return entityManager.createQuery(cQuery)
            .setHint(CACHEABLE, true)
            .setHint(CACHE_REGION, KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID)
            .getSingleResult();
}
```

## Documentation
- Hibernate 6.0 Migration Guide: https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html
- Jakarta Persistence Specification: https://jakarta.ee/specifications/persistence/3.0/
- Hibernate 6 Migration Tutorial: https://thorben-janssen.com/migrating-to-hibernate-6/
- IdGeneratorType JavaDoc: https://docs.jboss.org/hibernate/orm/6.0/javadocs/org/hibernate/annotations/IdGeneratorType.html

## Actions
1. Update all entity class imports from `javax.persistence.*` to `jakarta.persistence.*`
2. Update entity listener callback annotations to Jakarta namespace
3. Replace `@GenericGenerator` with `@IdGeneratorType` and implement `BeforeExecutionGenerator`
4. Update Hibernate cache annotations to use Hibernate 6 API
5. Update EntityManager and query API imports to Jakarta namespace
6. Verify query hints use correct Hibernate 6 constant names
7. Test entity persistence operations with new Hibernate 6 API


================================================================================


# Rule 17: Cache Management Modernization

## Detection Patterns

```bash
# Find entities with manual cache eviction callbacks
grep -r "@PostPersist\|@PostUpdate\|@PostRemove" --include="*.java" kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/

# Find JGroups communication logic for cache eviction
grep -r "KernelCommunicationInterface\|triggerEvict2ndCache" --include="*.java"

# Find persistence.xml configuration files
find . -name "persistence.xml" -type f

# Find entities with @Cache annotations
grep -r "@Cache" --include="*.java" kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/
```

## Transformations

### 1. Remove Manual Cache Eviction Callbacks

**Pattern**: Delete `@PostPersist`, `@PostUpdate`, `@PostRemove` methods that manually evict cluster caches
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/KernelUser.java:40-54`

**AFTER**:
```java
@Entity
@Table(name="kernel_user")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String QUERY_REGION_GET_KERNEL_USER_BY_LOGINID = "query.KernelUser.GetUserByLoginId";

	private List<KernelUserRoleMgt> userRoles;
	private List<KernelUserGroup> kernelUserGroups;

	// REMOVED: @PostUpdate, @PostRemove, @PostPersist callback methods
	// REMOVED: update2ndLayerCache() method
	// REMOVED: KernelCommunicationInterface and triggerEvict2ndCache calls

	public KernelUser() {
		super();
	}

	@OneToMany
	@JoinColumn(name = "ks_uid", referencedColumnName = "ks_uid")
	public List<KernelUserRoleMgt> getUserRoles() {
		return userRoles;
	}
	// ... rest of entity methods
}
```

**Files to Update**:
- KernelUser.java
- KernelConfig.java
- KernelRole.java
- KernelTenant.java
- KernelTextResource.java
- KernelUserProperty.java
- KernelGroupProperty.java
- KernelX509Certificate.java
- KernelX509CertificateExtension.java
- KernelAuditing.java

### 2. Remove Cache Eviction Imports

**Pattern**: Delete JGroups and manual cache eviction imports from entity classes
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/KernelUser.java:9-21`

**AFTER**:
```java
package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

// REMOVED: import javax.persistence.PostPersist;
// REMOVED: import javax.persistence.PostRemove;
// REMOVED: import javax.persistence.PostUpdate;
// REMOVED: import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
// REMOVED: import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
// REMOVED: import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
// REMOVED: import com.kobil.ssms.kernel.logic.util.CDIUtils;

@Entity
@Table(name="kernel_user")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {
	// ... entity implementation
}
```

### 3. Update Cache Concurrency Strategy

**Pattern**: Change `CacheConcurrencyStrategy.NONSTRICT_READ_WRITE` → `CacheConcurrencyStrategy.READ_WRITE`
**Source**: `https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate`

**AFTER**:
```java
@Entity
@Table(name="kernel_user")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {
	// READ_WRITE provides better consistency for distributed cache
	// Hazelcast will automatically synchronize cache across cluster nodes
}
```

### 4. Configure Hazelcast as 2nd-Level Cache Provider

**Pattern**: Add Hibernate cache properties to `persistence.xml`
**Source**: `https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate`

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
		<shared-cache-mode>ENABLE_SELECTIVE</shared-cache-mode>

		<!-- Entity classes -->
		<class>com.kobil.ssms.kernel.entity.KernelUser</class>
		<class>com.kobil.ssms.kernel.entity.KernelConfig</class>
		<!-- ... other entity classes ... -->

		<properties>
			<!-- Hibernate cache configuration -->
			<property name="hibernate.cache.use_second_level_cache" value="true" />
			<property name="hibernate.cache.use_query_cache" value="true" />
			<property name="hibernate.cache.region.factory_class"
			          value="com.hazelcast.hibernate.HazelcastLocalCacheRegionFactory" />
			<property name="hibernate.cache.hazelcast.instance_name" value="ssms-hazelcast-instance" />

			<!-- Optional: Hazelcast configuration file location -->
			<property name="hibernate.cache.hazelcast.configuration_file_path"
			          value="hazelcast.xml" />

			<property name="hibernate.show_sql" value="true" />
		</properties>
	</persistence-unit>
</persistence>
```

### 5. Add Hazelcast Maven Dependencies

**Pattern**: Add Hazelcast Hibernate integration to `pom.xml`
**Source**: `https://github.com/hazelcast/hazelcast-hibernate`

**AFTER**:
```xml
<dependencies>
	<!-- Hazelcast Hibernate second-level cache integration -->
	<dependency>
		<groupId>com.hazelcast</groupId>
		<artifactId>hazelcast-hibernate53</artifactId>
		<version>2.2.1</version>
	</dependency>

	<!-- Hazelcast core (if not already included) -->
	<dependency>
		<groupId>com.hazelcast</groupId>
		<artifactId>hazelcast</artifactId>
		<version>5.3.0</version>
	</dependency>
</dependencies>
```

**Note**: Use `hazelcast-hibernate5` for Hibernate 5.0-5.2, or `hazelcast-hibernate53` for Hibernate 5.3+

### 6. Create Hazelcast Configuration File

**Pattern**: Create `hazelcast.xml` for distributed cache configuration
**Source**: `https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate`

**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<hazelcast xmlns="http://www.hazelcast.com/schema/config"
           xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
           xsi:schemaLocation="http://www.hazelcast.com/schema/config
           http://www.hazelcast.com/schema/config/hazelcast-config-5.3.xsd">

	<instance-name>ssms-hazelcast-instance</instance-name>

	<network>
		<port auto-increment="true">5701</port>
		<join>
			<multicast enabled="true">
				<multicast-group>224.2.2.3</multicast-group>
				<multicast-port>54327</multicast-port>
			</multicast>
		</join>
	</network>

	<!-- Distributed map configuration for entity cache regions -->
	<map name="default">
		<backup-count>1</backup-count>
		<time-to-live-seconds>3600</time-to-live-seconds>
		<eviction eviction-policy="LRU" max-size-policy="PER_NODE" size="10000"/>
	</map>

	<!-- Query cache configuration -->
	<map name="query-cache-default">
		<backup-count>1</backup-count>
		<time-to-live-seconds>300</time-to-live-seconds>
	</map>
</hazelcast>
```

## Documentation

- Hazelcast Hibernate Integration: https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate
- Hazelcast Hibernate GitHub: https://github.com/hazelcast/hazelcast-hibernate
- Hibernate Second-Level Cache: https://docs.jboss.org/hibernate/stable/core.old/reference/en/html/performance-sessioncache.html
- Spring Boot Tutorial: https://docs.hazelcast.com/tutorials/springboot-hibernate

## Actions

1. Remove all `@PostPersist`, `@PostUpdate`, `@PostRemove` callback methods from 10 entity classes
2. Remove JGroups communication imports and LogicLayerException handling from entity classes
3. Update `@Cache` annotations from `NONSTRICT_READ_WRITE` to `READ_WRITE` strategy
4. Add Hazelcast dependencies (`hazelcast-hibernate53`, `hazelcast`) to `pom.xml`
5. Update `persistence.xml` with Hazelcast region factory and cache properties
6. Create `hazelcast.xml` configuration file with cluster and distributed map settings
7. Remove or deprecate `KernelCommunicationInterface.triggerEvict2ndCache()` method (no longer needed)
8. Verify automatic cache synchronization across cluster nodes via Hazelcast distributed maps


================================================================================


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


================================================================================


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


================================================================================


# Rule 20: SOAP API Backward Compatibility

## Detection Patterns
```bash
# Find SOAP service interfaces and implementations
grep -r "javax\.jws\|javax\.xml\.ws\|javax\.xml\.soap" --include="*.java"

# Find WSDL files
find . -name "*.wsdl"

# Find SOAP handler configurations
grep -r "@HandlerChain\|SOAPHandler\|@WebService" --include="*.java"

# Find SOAP client utilities
grep -r "BindingProvider\|Service\.create\|getPort" --include="*.java"
```

## Transformations

### 1. JAX-WS Annotations Migration
**Pattern**: `javax.jws.*` → `jakarta.jws.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/presentation/ws/BooksWs.java:1-24`
**AFTER**:
```java
package org.example.presentation.ws;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlSeeAlso;

@WebService
@XmlSeeAlso({Book.class, BookNotFoundException.class})
public interface BooksWs {
    @WebMethod
    @WebResult(name = "book")
    Book getBook(@WebParam(name = "title") String title) throws BookNotFoundException;

    @WebMethod
    @WebResult(name = "books")
    List<Book> getAllBooks();
}
```

### 2. SOAP Handler Migration
**Pattern**: `javax.xml.ws.handler.*` → `jakarta.xml.ws.handler.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/tracing/TraceWsHandler.java:17-23`
**AFTER**:
```java
import javax.xml.namespace.QName;
import jakarta.xml.soap.Node;
import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

public class TraceWsHandler implements SOAPHandler<SOAPMessageContext> {

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        Boolean outBoundProperty = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        String serviceWithNamespace = context.getOrDefault(MessageContext.WSDL_SERVICE, "N/A").toString();
        String operationWithNamespace = context.getOrDefault(MessageContext.WSDL_OPERATION, "N/A").toString();
        return true;
    }

    @Override
    public boolean handleFault(SOAPMessageContext context) {
        SOAPFault soapFault = context.getMessage().getSOAPBody().getFault();
        return true;
    }

    @Override
    public Set<QName> getHeaders() {
        return Collections.emptySet();
    }
}
```

### 3. SOAP Client BindingProvider Migration
**Pattern**: `javax.xml.ws.BindingProvider` → `jakarta.xml.ws.BindingProvider`
**Source**: `https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxwstojakartaws`
**AFTER**:
```java
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;

public class SoapClientUtil {

    public <T> T getServicePort(Class<T> portClass, String wsdlUrl, String namespace) {
        QName qName = new QName(namespace, portClass.getSimpleName());
        Service service = Service.create(new URL(wsdlUrl), qName);
        T port = service.getPort(portClass);

        // Configure binding provider
        BindingProvider bp = (BindingProvider) port;
        Map<String, Object> requestContext = bp.getRequestContext();
        requestContext.put(BindingProvider.SESSION_MAINTAIN_PROPERTY, true);
        requestContext.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, serviceUrl);

        return port;
    }
}
```

### 4. WSDL Contract Preservation
**Pattern**: Ensure WSDL namespace and structure remain unchanged
**Source**: `lib-kernel-soapclient/src/KernelServicesWs.wsdl:1-50`
**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<definitions targetNamespace="http://ws.kernel.ssms.kobil.com/"
             name="KernelServicesWs"
             xmlns="http://schemas.xmlsoap.org/wsdl/"
             xmlns:tns="http://ws.kernel.ssms.kobil.com/"
             xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/">
  <types>
    <xsd:schema>
      <xsd:import namespace="http://ws.kernel.ssms.kobil.com/" schemaLocation="KernelServicesWs_schema1.xsd"/>
    </xsd:schema>
  </types>
  <message name="getNodes">
    <part name="parameters" element="tns:getNodes"/>
  </message>
  <message name="getNodesResponse">
    <part name="parameters" element="tns:getNodesResponse"/>
  </message>
  <!-- WSDL namespace and operations remain identical -->
  <!-- Only Java implementation changes to jakarta.* packages -->
</definitions>
```

### 5. WebService Operation Naming
**Pattern**: Maintain explicit `operationName` for backward compatibility
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/presentation/ws/AsmServicesWs.java:8-14`
**AFTER**:
```java
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlSeeAlso;

@WebService
@XmlSeeAlso({AsmServices.class})
public interface AsmServicesWs {
    @WebMethod(operationName = "sendMessage")
    void sendMessage(@WebParam(name = "deviceId") String deviceId,
                    @WebParam(name = "message") String message);
}
```

## Documentation
- Jakarta XML Web Services Spec: https://jakarta.ee/specifications/xml-web-services/3.0/
- OpenRewrite JAX-WS Migration: https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxjwstojakartajws
- Jakarta EE 9 Migration Guide: https://jakarta.ee/specifications/platform/9/

## Actions
1. Update all `javax.jws.*` imports to `jakarta.jws.*` in @WebService interfaces
2. Update all `javax.xml.ws.*` imports to `jakarta.xml.ws.*` in SOAP handlers and clients
3. Update all `javax.xml.soap.*` imports to `jakarta.xml.soap.*` in SOAP message processing
4. Verify WSDL files remain unchanged (targetNamespace, operations, messages)
5. Test existing SOAP clients to ensure 100% backward compatibility
6. Validate response formats match SSMS-3 exactly
7. Run integration tests with existing SOAP clients without modifications


================================================================================


# Rule 21: SOAP API Availability

## Detection Patterns

```bash
# Find node type enum definitions
grep -r "enum.*SsmsNodeType\|MGT.*SVC.*MIT" --include="*.java"

# Find node type usage in configurations
grep -r "getSsmsNodeType\|setSsmsNodeType\|nodeType" --include="*.java"

# Find port configuration constants
grep -r "DEFAULT_MANGEMENT_PORT\|DEFAULT_SERVICES_PORT\|8443\|8445" --include="*.{java,xml,properties,yml}"

# Find web service endpoint configurations
grep -r "@WebService\|Endpoint\.publish\|endpointInterface" --include="*.java"

# Find node type checks and conditionals
grep -r "if.*nodeType\|switch.*nodeType\|SsmsNodeType\." --include="*.java"
```

## Transformations

### 1. Unified Node Configuration
**Pattern**: Remove node type differentiation, expose all APIs on all nodes
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/config/SsmsNodeType.java`
**AFTER**:
```java
package com.kobil.config;

// Node type enum removed - all nodes now unified
// All SOAP APIs available on all nodes

@XmlType
@XmlRootElement(name = "SsmsNodeConfig")
public class SsmsNodeConfig {

    private String internalUrl;
    private int mgtApiPort = 8443;  // MGT API port
    private int svcApiPort = 8445;  // SVC API port

    public SsmsNodeConfig() {}

    public int getMgtApiPort() {
        return mgtApiPort;
    }

    public int getSvcApiPort() {
        return svcApiPort;
    }
}
```

### 2. Port-Based API Separation
**Pattern**: Configure both MGT and SVC endpoints on separate ports per node
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/settings/config/ConnectionConfig.java:31-77`
**AFTER**:
```java
public class ConnectionConfig implements Cloneable, Serializable {

    public static final int DEFAULT_MANAGEMENT_PORT = 8443;
    public static final int DEFAULT_SERVICES_PORT = 8445;

    // Both APIs available on all nodes
    @NotNull(message = "{connection.config.port.notNull}")
    @DecimalMin(value = "1", message = "{connection.config.port.invalid}")
    @DecimalMax(value = "65535", message = "{connection.config.port.invalid}")
    private int mgtApiPort = DEFAULT_MANAGEMENT_PORT;

    @NotNull(message = "{connection.config.port.notNull}")
    @DecimalMin(value = "1", message = "{connection.config.port.invalid}")
    @DecimalMax(value = "65535", message = "{connection.config.port.invalid}")
    private int svcApiPort = DEFAULT_SERVICES_PORT;

    public int getMgtApiPort() {
        return mgtApiPort;
    }

    public int getSvcApiPort() {
        return svcApiPort;
    }
}
```

### 3. Multi-Port Web Service Deployment
**Pattern**: Deploy both MGT and SVC SOAP services on each node with port-based routing
**Source**: https://stackoverflow.com/questions/25743507 + `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/presentation/ws/AsmServices.java`
**AFTER**:
```java
@ApplicationScoped
public class SoapEndpointPublisher {

    @Inject
    ConnectionConfig config;

    @PostConstruct
    public void publishEndpoints() {
        // Publish MGT API on port 8443
        publishMgtServices();

        // Publish SVC API on port 8445
        publishSvcServices();
    }

    private void publishMgtServices() {
        String mgtUrl = "http://0.0.0.0:" + config.getMgtApiPort() + "/KernelManagement";
        Endpoint.publish(mgtUrl, new KernelManagementWsImpl());
    }

    private void publishSvcServices() {
        String svcUrl = "http://0.0.0.0:" + config.getSvcApiPort() + "/KernelServices";
        Endpoint.publish(svcUrl, new KernelServicesWsImpl());
    }
}
```

### 4. Remove Node Type Conditionals
**Pattern**: Eliminate runtime checks for node type differentiation
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/presentation/b2b/SsmsNode.java:21-48`
**AFTER**:
```java
public class SsmsNode implements Serializable, Cloneable {

    private String nodeID;
    private SsmsNodeState nodeState;
    private boolean online = false;
    // nodeType field removed

    private URL mgtApiUrl;  // Port 8443
    private URL svcApiUrl;  // Port 8445

    public URL getMgtApiUrl() {
        return mgtApiUrl;
    }

    public void setMgtApiUrl(URL mgtApiUrl) {
        this.mgtApiUrl = mgtApiUrl;
    }

    public URL getSvcApiUrl() {
        return svcApiUrl;
    }

    public void setSvcApiUrl(URL svcApiUrl) {
        this.svcApiUrl = svcApiUrl;
    }
}
```

### 5. Application Configuration
**Pattern**: Configure Quarkus/Jakarta EE to support multiple HTTP connectors
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/application.yml`
**AFTER**:
```yaml
# application.yml
quarkus:
  http:
    # Main MGT API port
    port: 8443
    ssl-port: 8443

    # Additional connector for SVC API
    additional-ports:
      - port: 8445
        name: svc-api

  # SOAP endpoint configuration
  soap:
    endpoints:
      management:
        port: 8443
        path: /KernelManagement
      services:
        port: 8445
        path: /KernelServices
```

## Documentation
- JAX-WS Multiple Endpoints: https://stackoverflow.com/questions/25743507
- Jakarta EE Web Services: https://jakarta.ee/specifications/web-services-metadata/
- Quarkus Multiple Ports: https://quarkus.io/guides/http-reference

## Actions
1. Remove `SsmsNodeType` enum and all references to MGT/SVC/MIT node types
2. Update `ConnectionConfig` to define both MGT and SVC API ports
3. Refactor `SsmsNode` to store both API URLs instead of node type
4. Remove all conditional logic based on `nodeType` field
5. Configure application server to listen on both ports 8443 and 8445
6. Deploy both MGT and SVC SOAP services on every node instance
7. Update deployment scripts to provision unified nodes
8. Update load balancer/proxy configurations for port-based routing
9. Test SOAP API accessibility on both ports for all nodes


================================================================================


# Rule 22: SOAP Authentication Preservation

## Detection Patterns
```bash
grep -r "import javax\.servlet\." --include="*.java" kernel/kernel-mgt/src/com/kobil/ssms/kernel/realm/
grep -r "import javax\.servlet\." --include="*.java" kernel/kernel-svc/src/com/kobil/ssms/kernel/servlet/
grep -r "SsmsLoginFilter\|SoapFilter" --include="*.java"
grep -r "getHttpBasicAuthentication\|LoginOperator\|portalId\|portalSharedSecret" --include="*.java"
grep -r "verifyManagementLogin\|ConnectionUtils\.extractUserCert" --include="*.java"
```

## Transformations

### 1. Servlet Package Migration (javax → jakarta)
**Pattern**: `javax.servlet.*` → `jakarta.servlet.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/ConnectionUtils.java:9`
**AFTER**:
```java
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
```

### 2. MGT-SOAP Authentication Filter Preservation
**Pattern**: Preserve `SsmsLoginFilter` authentication logic with jakarta imports
**Source**: `kernel/kernel-mgt/src/com/kobil/ssms/kernel/realm/SsmsLoginFilter.java:67-86` + `supporting_materials/SSMS4`
**AFTER**:
```java
import jakarta.servlet.Filter;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;

@WebFilter(filterName = "LoginFilter", urlPatterns = "/*")
public class SsmsLoginFilter implements Filter {

    private static final String URL_SOAP = "/soap";

    // Preserve existing authentication mechanisms
    private boolean isSoapRequest(HttpServletRequest httpServletRequest) {
        String servletPath = httpServletRequest.getServletPath();
        return servletPath.toLowerCase().startsWith(URL_SOAP);
    }

    private LoginOperator resolveLoginOperator(HttpServletRequest httpServletRequest) {
        LoginOperator operator = null;
        try {
            operator = ConnectionUtils.getHttpBasicAuthentication(httpServletRequest);
            if (operator != null) {
                logger.debug("Resolved operator=" + operator.operatorName + ", tenant=" + operator.tenantName);
            }
        } catch (LoginException e) {
            logger.warn("Basic Authorization Error: " + e.getMessage());
        }
        return operator;
    }

    // Preserve credential validation logic unchanged
    VerifyLoginResult loginResult = userSession.verifyManagementLogin(
        httpServletRequest, isSoapRequest, isAbsSyncRequest);
}
```

### 3. SVC-SOAP Portal Authentication Preservation
**Pattern**: Preserve `SoapFilter` portal authentication with jakarta imports
**Source**: `kernel/kernel-svc/src/com/kobil/ssms/kernel/servlet/SoapFilter.java:42-46,126-207`
**AFTER**:
```java
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter(filterName = "SOAPProtectionFilter", urlPatterns = "/soap/svc/*", asyncSupported = false)
public class SoapFilter implements Filter {

    // Preserve portal credential extraction
    String credentials = httpServletRequest.getHeader("Authorization");
    String ssmsPortalId = null;
    String ssmsPortalSharedSecret = null;

    if (credentials == null) {
        ssmsPortalId = request.getParameter("portalId");
        if (ssmsPortalId != null) {
            ssmsPortalSharedSecret = request.getParameter("portalSharedSecret");
            if (ssmsPortalSharedSecret == null) {
                logger.info("portalSharedSecret not delivered for ssmsPortalId=" + ssmsPortalId);
                ssmsPortalId = null;
            }
        }
    } else {
        // HTTP Basic Authentication parsing preserved
        String basicAuthEncoded = credentials.substring(6);
        String basicAuthClearText = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
        int idxSeparator = basicAuthClearText.indexOf(':');
        String portalIdAndTenantLoginId = basicAuthClearText.substring(0, idxSeparator);
        int tenantSeparator = portalIdAndTenantLoginId.indexOf('@');

        if (tenantSeparator != -1) {
            tenantLoginId = portalIdAndTenantLoginId.substring(tenantSeparator + 1);
            ssmsPortalId = portalIdAndTenantLoginId.substring(0, tenantSeparator);
        }
        ssmsPortalSharedSecret = basicAuthClearText.substring(idxSeparator + 1);
    }

    // Preserve portal service validation
    PortalService portalService = kernelConfigLogic.getPortalServicesConfig()
        .getPortals().get(ssmsPortalId);
    if (portalService == null) {
        ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
        return;
    }
    if (!portalService.getSharedSecret().equals(ssmsPortalSharedSecret)) {
        ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
        return;
    }
}
```

### 4. Authentication Utility Classes - Package Updates Only
**Pattern**: Update imports in `ConnectionUtils` and `LoginOperator` without logic changes
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/ConnectionUtils.java:9`
**AFTER**:
```java
// ConnectionUtils.java
package com.kobil.ssms.kernel.logic.logic.util;

import jakarta.servlet.http.HttpServletRequest;

public class ConnectionUtils {

    // Preserve existing getHttpBasicAuthentication method
    public static LoginOperator getHttpBasicAuthentication(HttpServletRequest request)
        throws LoginException {
        String credentials = request.getHeader("Authorization");
        if (credentials == null) {
            throw new LoginException("Authentication credentials are not populated");
        }
        // ... rest of logic unchanged
    }

    // Preserve existing extractUserCert method
    public static X509Certificate extractUserCert(HttpServletRequest httpServletRequest) {
        // ... logic unchanged
    }
}

// LoginOperator.java - NO CHANGES to class logic
package com.kobil.ssms.kernel.logic.logic.util;

public class LoginOperator {
    public String operatorName;
    public byte[] passPhrase;
    public String tenantName;

    public String getAsString() {
        String name = operatorName;
        if (tenantName != null && tenantName.isEmpty() == false) {
            name = name + "@" + tenantName;
        }
        return name;
    }
}
```

### 5. Logging Framework Update
**Pattern**: `org.apache.log4j.Logger` → `org.apache.logging.log4j.Logger`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/ConnectionUtils.java:12`
**AFTER**:
```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SsmsLoginFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(SsmsLoginFilter.class);
}

public class SoapFilter implements Filter {
    protected static final Logger logger = LogManager.getLogger(SoapFilter.class);
}
```

## Documentation
- Jakarta EE Servlet Migration: https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxservlettojakartaservlet
- Jakarta EE Platform: https://jakarta.ee/specifications/platform/10/
- Apache Tomcat 10 Migration Guide: https://tomcat.apache.org/migration-10.html

## Actions
1. Update all servlet imports from `javax.servlet.*` to `jakarta.servlet.*` in filter classes
2. Preserve MGT-SOAP authentication in `SsmsLoginFilter` (HTTP Basic Auth for admin users)
3. Preserve SVC-SOAP authentication in `SoapFilter` (portal credentials and shared secrets)
4. Maintain credential validation logic in `verifyManagementLogin()` without modifications
5. Update authentication utility classes (`ConnectionUtils`, `LoginOperator`) with jakarta imports only
6. Update logging imports from log4j to log4j2 (`LogManager.getLogger()`)
7. Verify `@WebFilter` annotations remain unchanged (compatible with jakarta.servlet)
8. Test authentication flows for both SOAP interfaces post-migration


================================================================================


# Rule 23: JAX-RS Framework Update

## Detection Patterns
```bash
# Find all JAX-RS imports to migrate
grep -r "import javax\.ws\.rs" --include="*.java"

# Find JAX-RS dependencies in Maven
grep -r "javax\.ws\.rs" --include="pom.xml"

# Find JAX-RS annotations usage
grep -r "@Path\|@GET\|@POST\|@PUT\|@DELETE\|@Consumes\|@Produces\|@QueryParam\|@PathParam" --include="*.java"
```

## Transformations

### 1. Core JAX-RS Annotation Imports
**Pattern**: `javax.ws.rs.*` → `jakarta.ws.rs.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/presentation/rs/AsmRestDevice.java:6-8`
**AFTER**:
```java
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.AsyncResponse;
import jakarta.ws.rs.container.Suspended;

@Path("/asm/rest/device")
public class AsmRestDevice {

    @GET
    @Consumes("application/text")
    @Produces("application/text")
    public String message() {
        return ":-)";
    }

    @POST
    @Consumes("application/text")
    @Produces("application/text")
    public void post(@QueryParam("message") final String message,
                     @Suspended final AsyncResponse asyncResponse) {
        asyncResponse.setTimeout(25, TimeUnit.SECONDS);
        asyncResponse.resume("Got it");
    }
}
```

### 2. JAX-RS Core Types (Response, Client)
**Pattern**: `javax.ws.rs.core.*` → `jakarta.ws.rs.core.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/rest/HealtyRest.java:5-7`
**AFTER**:
```java
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
@Path("/kernel")
public class HealtyRest {

    @GET
    @Path("/_liveness")
    public Response livenessCheck() {
        if(moduleManager.isAlive()) {
            return Response
                .status(Response.Status.OK)
                .build();
        } else {
            return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .build();
        }
    }
}
```

### 3. JAX-RS Client API
**Pattern**: `javax.ws.rs.client.*` → `jakarta.ws.rs.client.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/rest/BasicRestClient.java:5`
**AFTER**:
```java
import jakarta.ws.rs.client.Client;
import org.eclipse.microprofile.rest.client.RestClientBuilder;

public class BasicRestClient {
    protected Client client;

    protected void configure(RestClientConfiguration config) {
        RestClientBuilder builder = RestClientBuilder.newBuilder();
        builder.connectTimeout(connectTimeout, TimeUnit.SECONDS);
        builder.readTimeout(readTimeout, TimeUnit.SECONDS);
        builder.followRedirects(config.isFollowRedirects());
        this.client = builder.build(Client.class);
    }
}
```

### 4. Maven Dependency Update
**Pattern**: `javax.ws.rs:javax.ws.rs-api:2.x` → `jakarta.ws.rs:jakarta.ws.rs-api:3.x`
**Source**: `https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxwstojakartaws`
**AFTER**:
```xml
<dependency>
    <groupId>jakarta.ws.rs</groupId>
    <artifactId>jakarta.ws.rs-api</artifactId>
    <version>3.1.0</version>
</dependency>
```

### 5. JAX-RS Exception Classes
**Pattern**: `javax.ws.rs.WebApplicationException` → `jakarta.ws.rs.WebApplicationException`
**Source**: `https://jakarta.ee/specifications/restful-ws/3.0/apidocs/`
**AFTER**:
```java
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public void processRequest() {
    if (!isValid()) {
        throw new WebApplicationException(
            Response.status(Response.Status.BAD_REQUEST)
                .entity("Invalid request")
                .build()
        );
    }
}
```

## Documentation
- Jakarta RESTful Web Services 3.0 Specification: https://jakarta.ee/specifications/restful-ws/3.0/
- Jakarta RESTful Web Services API Docs: https://jakarta.ee/specifications/restful-ws/3.0/apidocs/
- OpenRewrite Migration Recipe: https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxwstojakartaws
- Red Hat JAX-RS Guide: https://docs.redhat.com/en/documentation/red_hat_jboss_enterprise_application_platform/7.4/html/developing_web_services_applications/developing_jakarta_restful_web_services_web_services

## Actions
1. Update all imports from `javax.ws.rs.*` to `jakarta.ws.rs.*` across Java files
2. Update Maven dependencies: change `javax.ws.rs:javax.ws.rs-api` to `jakarta.ws.rs:jakarta.ws.rs-api:3.1.0`
3. Replace exception handling: `javax.ws.rs.WebApplicationException` → `jakarta.ws.rs.WebApplicationException`
4. Update REST client imports: `javax.ws.rs.client.*` → `jakarta.ws.rs.client.*`
5. Test JSON/XML serialization with Jackson/JAXB bindings after migration
6. Verify async response handling with `jakarta.ws.rs.container.AsyncResponse`
7. Validate all HTTP method annotations (@GET, @POST, @PUT, @DELETE) work correctly


================================================================================


# Rule 24: AST Protocol Migration

## Detection Patterns

```bash
# Find Servlet-based AST protocol handlers
grep -r "extends HttpServlet" --include="*.java" | grep -i "ast\|asm"

# Find Servlet mappings in web.xml
grep -r "servlet-mapping\|url-pattern" --include="web.xml" | grep -i "ast\|asm"

# Find doGet/doPost methods in potential protocol handlers
grep -r "doGet\|doPost\|doDelete\|doPut" --include="*.java"

# Find HttpServletRequest/Response usage
grep -r "HttpServletRequest\|HttpServletResponse" --include="*.java"
```

## Transformations

### 1. Convert Servlet Class to JAX-RS Resource

**Pattern**: `extends HttpServlet` → `@Path` annotated class
**Source**: `kernel/kernel-mgt/src/com/kobil/ssms/kernel/presentation/rest/user/KernelUserRestServices.java:66-69`

**AFTER**:
```java
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Context;
import javax.servlet.http.HttpServletRequest;

@ApplicationScoped
@Path("/ast/protocol")
public class AstProtocolResource {

    @Context
    private HttpServletRequest servletRequest;

    // Constructor for CDI injection
    public AstProtocolResource() {
        // Initialize dependencies via CDI
    }
}
```

### 2. Convert doGet/doPost to JAX-RS Methods

**Pattern**: `doGet(HttpServletRequest, HttpServletResponse)` → `@GET/@POST` annotated methods
**Source**: `kernel/kernel-mgt/src/com/kobil/ssms/kernel/presentation/rest/user/KernelUserRestServices.java:218-259`

**AFTER**:
```java
@GET
@Path("{deviceId}")
@Produces(MediaType.APPLICATION_OCTET_STREAM)
public Response handleGetRequest(
        @PathParam("deviceId") String deviceId,
        @Context HttpServletRequest request) {

    // Extract protocol parameters
    String userId = request.getParameter("userId");
    String tenantId = request.getParameter("tenantId");

    // Process AST protocol logic
    byte[] responseData = processAstProtocolRequest(deviceId, userId, tenantId);

    return Response.ok(responseData)
            .header("Content-Type", "application/octet-stream")
            .build();
}

@POST
@Path("{deviceId}")
@Consumes(MediaType.APPLICATION_OCTET_STREAM)
@Produces(MediaType.APPLICATION_OCTET_STREAM)
public Response handlePostRequest(
        @PathParam("deviceId") String deviceId,
        byte[] requestData,
        @Context HttpServletRequest request) {

    // Process AST protocol message
    byte[] responseData = processAstProtocolMessage(deviceId, requestData);

    return Response.ok(responseData).build();
}
```

### 3. Inject Servlet Context with @Context

**Pattern**: `getServletContext()`, `getSession()` → `@Context` injection
**Source**: https://www.logicbig.com/tutorials/java-ee-tutorial/jax-rs/servlet-resources.html

**AFTER**:
```java
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@ApplicationScoped
@Path("/ast/protocol")
public class AstProtocolResource {

    @Context
    private HttpServletRequest servletRequest;

    @Context
    private ServletContext servletContext;

    @POST
    @Path("{deviceId}/session")
    public Response handleSessionRequest(@PathParam("deviceId") String deviceId) {
        // Access session
        HttpSession session = servletRequest.getSession();

        // Access servlet context
        String contextPath = servletContext.getContextPath();

        return Response.ok().build();
    }
}
```

### 4. Configure JAX-RS Application

**Pattern**: web.xml servlet mapping → `@ApplicationPath`
**Source**: `kernel/kernel-logic/src/com/kobil/ssms/kernel/presentation/rest/RestServicesResourceConfig.java:20`

**AFTER**:
```java
import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.jackson.internal.jackson.jaxrs.json.JacksonJsonProvider;

@ApplicationPath(value = "/rest")
public class RestServicesResourceConfig extends ResourceConfig {

    public RestServicesResourceConfig() {
        // Register JSON provider
        register(new JacksonJsonProvider());

        // Register AST protocol resource
        registerClass(AstProtocolResource.class);

        // Register other REST services
        for (Class<?> clazz : RestServiceRegistrationHandler.getClassesToRegister()) {
            registerClass(clazz);
        }
    }

    public void registerClass(Class<?> clazz) {
        if (!getClasses().contains(clazz)) {
            registerClasses(clazz);
        }
    }
}
```

### 5. Handle Binary Protocol Data

**Pattern**: `InputStream.read()`, `OutputStream.write()` → JAX-RS byte array handling
**Source**: AST Protocol Spec - supports binary message format with encryption

**AFTER**:
```java
@POST
@Path("{deviceId}/message")
@Consumes(MediaType.APPLICATION_OCTET_STREAM)
@Produces(MediaType.APPLICATION_OCTET_STREAM)
public Response processAstMessage(
        @PathParam("deviceId") String deviceId,
        byte[] encryptedMessage,
        @Context HttpServletRequest request) {

    try {
        // Decrypt and parse AST protocol message
        AstMessage message = astProtocolHandler.decrypt(encryptedMessage);

        // Process based on command type
        AstResponse response = astProtocolHandler.processCommand(message);

        // Encrypt and return response
        byte[] encryptedResponse = astProtocolHandler.encrypt(response);

        return Response.ok(encryptedResponse)
                .header("Content-Length", encryptedResponse.length)
                .build();

    } catch (AstProtocolException e) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(e.getMessage().getBytes())
                .build();
    }
}
```

### 6. Add Exception Handling with JAX-RS

**Pattern**: Servlet error handling → `WebApplicationException`
**Source**: `kernel/kernel-mgt/src/com/kobil/ssms/kernel/presentation/rest/user/KernelUserRestServices.java:154-155`

**AFTER**:
```java
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response.Status;

public class AstProtocolResource {

    @POST
    @Path("{deviceId}/activate")
    public Response activateDevice(@PathParam("deviceId") String deviceId) {

        if (StringUtils.isBlank(deviceId)) {
            throw new WebApplicationException(
                "Invalid device ID",
                Status.BAD_REQUEST
            );
        }

        try {
            astLogic.activateDevice(deviceId);
            return Response.status(Status.CREATED).build();

        } catch (DeviceNotFoundException e) {
            throw new WebApplicationException(
                "Device not found",
                Status.NOT_FOUND
            );
        } catch (ActivationException e) {
            throw new WebApplicationException(
                "Activation failed: " + e.getMessage(),
                Status.INTERNAL_SERVER_ERROR
            );
        }
    }
}
```

## Documentation

- JAX-RS Context Injection: https://www.logicbig.com/tutorials/java-ee-tutorial/jax-rs/servlet-resources.html
- JAX-RS Tutorial: https://docs.oracle.com/javaee/7/tutorial/jaxrs002.htm
- Jersey Resource Configuration: https://eclipse-ee4j.github.io/jersey.github.io/documentation/1.19.1/jax-rs.html
- AST Protocol Spec: `supporting_materials/SSMS3/architecture/architecture-and-specifications/ast-protocol-version-2-specification.md`

## Actions

1. Identify all Servlet classes handling AST protocol requests (grep for "extends HttpServlet" + AST/ASM)
2. Create new JAX-RS resource classes with `@Path("/ast/...")` and `@ApplicationScoped`
3. Convert `doGet`/`doPost`/`doPut`/`doDelete` methods to `@GET`/`@POST`/`@PUT`/`@DELETE` annotated methods
4. Replace direct `HttpServletRequest`/`HttpServletResponse` parameters with `@Context` injection
5. Update `RestServicesResourceConfig` to register new AST protocol resources
6. Remove servlet mappings from `web.xml` for migrated AST endpoints
7. Test AST protocol compatibility with mobile clients using existing test suites
8. Verify binary message handling preserves encryption and protocol integrity


================================================================================


# Rule 25: JSF Framework Modernization

## Detection Patterns
```bash
# Find Trinidad namespace declarations and component usage
grep -r "xmlns:tr=\|xmlns:trh=\|<tr:\|<trh:" --include="*.{jsp,xhtml,xml}"

# Find Trinidad dependencies
grep -r "trinidad-api\|trinidad-impl\|myfaces.trinidad" --include="pom.xml"

# Find Trinidad Java imports
grep -r "import org.apache.myfaces.trinidad" --include="*.java"
```

## Transformations

### 1. XML Namespace Updates
**Pattern**: `xmlns:tr="http://myfaces.apache.org/trinidad"` → Jakarta Faces namespaces
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:4-5`
**AFTER**:
```xml
<%@ taglib prefix="f"   uri="jakarta.faces.core"%>
<%@ taglib prefix="h"   uri="jakarta.faces.html"%>
<%@ taglib prefix="c"   uri="jakarta.tags.core"%>
```

### 2. Basic Input Components
**Pattern**: `<tr:inputText>` → `<h:inputText>`
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad with integrated label/message -->
<tr:inputText label="Name:" value="#{bean.name}" maximumLength="64" columns="33"/>

<!-- MyFaces Core equivalent -->
<h:panelGroup styleClass="form-group">
    <h:outputLabel for="nameInput" value="Name:" styleClass="control-label"/>
    <h:inputText id="nameInput" value="#{bean.name}"
                 maxlength="64" size="33" styleClass="form-control"/>
    <h:message for="nameInput" styleClass="help-block"/>
</h:panelGroup>
```

### 3. Command Components
**Pattern**: `<tr:commandButton>`, `<tr:commandLink>` → `<h:commandButton>`, `<h:commandLink>`
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad commandButton -->
<tr:commandButton id="doAddUser"
                  text="#{msg['button.add']}"
                  shortDesc="#{msg['button.add.desc']}"
                  action="#{bean.addUser}"
                  partialSubmit="true"/>

<!-- MyFaces Core equivalent -->
<h:commandButton id="doAddUser"
                 value="#{msg['button.add']}"
                 title="#{msg['button.add.desc']}"
                 action="#{bean.addUser}">
    <f:ajax execute="@form" render="@form"/>
</h:commandButton>
```

### 4. Table Component Migration
**Pattern**: `<tr:table>` → `<h:dataTable>` with PrimeFaces `<p:dataTable>` recommended
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad table with pagination/selection -->
<tr:table id="userTable"
          rows="#{pagerBean.pageSize}"
          value="#{bean.users}"
          var="user"
          rowSelection="multiple"
          emptyText="#{msg['table.empty']}">
    <tr:column>
        <f:facet name="header">
            <tr:commandLink text="#{msg['table.uid']}"/>
        </f:facet>
        <tr:outputText value="#{user.uid}"/>
    </tr:column>
</tr:table>

<!-- MyFaces Core with PrimeFaces -->
<p:dataTable id="userTable"
             rows="#{pagerBean.pageSize}"
             value="#{bean.users}"
             var="user"
             paginator="true"
             selection="#{bean.selectedUsers}"
             emptyMessage="#{msg['table.empty']}"
             rowKey="#{user.uid}">
    <p:column sortBy="#{user.uid}" headerText="#{msg['table.uid']}">
        <h:outputText value="#{user.uid}"/>
    </p:column>
</p:dataTable>
```

### 5. Layout Components
**Pattern**: `<tr:panelHeader>`, `<tr:panelGroupLayout>`, `<tr:panelHorizontalLayout>` → Standard HTML/CSS
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:23-24`
**AFTER**:
```xml
<!-- Trinidad layout -->
<tr:panelHeader text="#{navigationBean.title}">
</tr:panelHeader>
<tr:panelHorizontalLayout valign="middle">
    <tr:panelButtonBar>
        <tr:commandButton text="Add"/>
    </tr:panelButtonBar>
</tr:panelHorizontalLayout>

<!-- MyFaces Core equivalent -->
<div class="panel panel-default">
    <div class="panel-heading">
        <h:outputText value="#{navigationBean.title}"/>
    </div>
</div>
<div class="button-bar">
    <h:commandButton value="Add" styleClass="btn btn-primary"/>
</div>
```

### 6. Popup and Dialog Components
**Pattern**: `<tr:panelPopup>`, `useWindow="true"` → JavaScript modal or PrimeFaces dialog
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:171-177`
**AFTER**:
```xml
<!-- Trinidad popup -->
<tr:panelPopup icon="#{msg['icon.path']}"
               position="relative"
               shortDesc="#{msg['text.details']}">
    <tr:outputFormatted value="#{comment}"/>
</tr:panelPopup>

<!-- PrimeFaces dialog -->
<p:commandButton value="Show Details"
                 type="button"
                 onclick="PF('detailsDlg').show()"/>
<p:dialog id="detailsDlg"
          widgetVar="detailsDlg"
          modal="true">
    <h:outputText value="#{comment}" escape="false"/>
</p:dialog>
```

### 7. Action Listener Components
**Pattern**: `<tr:setActionListener>` → `<f:setPropertyActionListener>`
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:129-135`
**AFTER**:
```xml
<!-- Trinidad action listener -->
<tr:commandButton action="#{bean.removeUser}">
    <tr:setActionListener from="#{msg['dialog.text']}"
                          to="#{pageFlowScope.confirmationMessage}"/>
    <tr:setActionListener from="#{bean.dataTable}"
                          to="#{deletionBean.dataTable}"/>
</tr:commandButton>

<!-- JSF Core equivalent -->
<h:commandButton action="#{bean.removeUser}">
    <f:setPropertyActionListener target="#{pageFlowScope.confirmationMessage}"
                                  value="#{msg['dialog.text']}"/>
    <f:setPropertyActionListener target="#{deletionBean.dataTable}"
                                  value="#{bean.dataTable}"/>
</h:commandButton>
```

### 8. Attribute Name Changes
**Pattern**: Trinidad-specific attributes → Standard JSF attributes
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad attributes -->
text → value
shortDesc → title
inlineStyle → style
maximumLength → maxlength
columns → size
destination → value (for links)
secret="true" → type="password"

<!-- Example transformation -->
<tr:inputText value="#{bean.user}"
              shortDesc="Enter username"
              maximumLength="64"
              columns="33"/>

<h:inputText value="#{bean.user}"
             title="Enter username"
             maxlength="64"
             size="33"/>
```

### 9. Form Component Updates
**Pattern**: `<tr:form>` → `<h:form>`
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad form with file upload -->
<tr:form usesUpload="true">
    <!-- form content -->
</tr:form>

<!-- JSF Core equivalent -->
<h:form enctype="multipart/form-data">
    <!-- form content -->
</h:form>
```

### 10. Maven Dependencies
**Pattern**: `org.apache.myfaces.trinidad:trinidad-api` → Modern MyFaces + PrimeFaces
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/pom.xml:14-21`
**AFTER**:
```xml
<!-- Remove Trinidad dependencies -->
<dependencies>
    <!-- Add Jakarta Faces implementation -->
    <dependency>
        <groupId>org.apache.myfaces.core</groupId>
        <artifactId>myfaces-api</artifactId>
        <version>4.0.1</version>
    </dependency>
    <dependency>
        <groupId>org.apache.myfaces.core</groupId>
        <artifactId>myfaces-impl</artifactId>
        <version>4.0.1</version>
    </dependency>

    <!-- Add PrimeFaces for advanced components -->
    <dependency>
        <groupId>org.primefaces</groupId>
        <artifactId>primefaces</artifactId>
        <version>13.0.0</version>
        <classifier>jakarta</classifier>
    </dependency>
</dependencies>
```

### 11. Partial Rendering Updates
**Pattern**: `partialTriggers`, `partialSubmit` → `<f:ajax>`
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:36-47`
**AFTER**:
```xml
<!-- Trinidad partial triggers -->
<tr:inputText id="selectedUser"
              partialTriggers="doRemoveFilters doAdvancedSearch"/>
<tr:commandLink id="doSearch"
                action="#{bean.search}"
                partialSubmit="true"/>

<!-- JSF Core with Ajax -->
<h:inputText id="selectedUser">
    <f:ajax event="change" render="selectedUser"/>
</h:inputText>
<h:commandLink id="doSearch"
               action="#{bean.search}">
    <f:ajax execute="@form" render="@form"/>
</h:commandLink>
```

## Documentation
- Apache MyFaces Core: https://myfaces.apache.org/
- Jakarta Faces 4.0 Specification: https://jakarta.ee/specifications/faces/4.0/
- MyFaces Migration Guide: https://myfaces.apache.org/wiki/core/user-guide/migration-guide.html
- Trinidad Tag Conversion: http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html
- PrimeFaces Documentation: https://www.primefaces.org/documentation/

## Actions
1. Update Maven dependencies: Remove Trinidad, add MyFaces Core 4.0+ and PrimeFaces
2. Update XML namespaces in JSP/XHTML files from javax to jakarta
3. Convert Trinidad component tags to standard JSF equivalents
4. Replace Trinidad-specific attributes with JSF standard attributes
5. Migrate `<tr:table>` to `<p:dataTable>` for pagination/sorting features
6. Convert `partialTriggers`/`partialSubmit` to `<f:ajax>` tags
7. Replace `<tr:setActionListener>` with `<f:setPropertyActionListener>`
8. Update Trinidad dialog/popup windows to PrimeFaces `<p:dialog>` components
9. Refactor integrated label/message layouts to explicit JSF component structures
10. Test all forms, tables, and AJAX interactions for functional equivalence


================================================================================


# Rule 26: JSP to Facelets Migration

## Detection Patterns
```bash
# Find JSP files that need migration
find . -name "*.jsp" -type f

# Find JSP directives that need removal
grep -r "<%@\s*page\|<%@\s*taglib\|<%!\|<%=\|<%\s" --include="*.jsp"

# Find JSP includes to convert
grep -r "jsp:include\|<%@\s*include" --include="*.jsp"

# Find legacy namespace declarations
grep -r "java.sun.com/jsf\|xmlns.jcp.org/jsf" --include="*.{xhtml,xml}"
```

## Transformations

### 1. File Extension and DOCTYPE
**Pattern**: `*.jsp` → `*.xhtml` with XHTML DOCTYPE
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/index.xhtml:1-3`
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
```

### 2. Namespace Declaration Updates
**Pattern**: Legacy JSF namespaces → Jakarta Faces namespaces
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/template.xhtml:2-4`
**AFTER**:
```xhtml
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
```
**Migration Path**:
- `http://java.sun.com/jsf/*` → `jakarta.faces.*`
- `http://xmlns.jcp.org/jsf/html` → `jakarta.faces.html`
- `http://xmlns.jcp.org/jsf/core` → `jakarta.faces.core`
- `http://xmlns.jcp.org/jsf/facelets` → `jakarta.faces.facelets`

### 3. Template Composition Pattern
**Pattern**: Full page JSP → Facelets composition with template
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/book.xhtml:1-12`
**AFTER**:
```xhtml
<ui:composition template="/includes/template.xhtml"
                xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:ui="jakarta.faces.facelets">

    <ui:define name="title">Books</ui:define>

    <ui:define name="content">
        <div class="container mt-4">
            <h:outputText value="Welcome to the books Section" styleClass="display-5"/>
            <h:form>
                <!-- Form content here -->
            </h:form>
        </div>
    </ui:define>
</ui:composition>
```

### 4. Template Definition Pattern
**Pattern**: Base template with content insertion points
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml:7-21`
**AFTER**:
```xhtml
<h:head>
    <title><ui:insert name="title">Default Title</ui:insert></title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <h:outputStylesheet library="css" name="bootstrap.min.css" />
    <h:outputStylesheet library="css" name="custom-theme.css" />
</h:head>

<h:body id="bodyRoot" class="light-mode">
    <ui:insert name="header">
        <ui:include src="/includes/navbar.xhtml" />
    </ui:insert>
    <div class="page-wrapper">
        <main class="main-content"><ui:insert name="content"/></main>
    </div>
</h:body>
```

### 5. JSP Includes to Facelets Includes
**Pattern**: `jsp:include` → `ui:include`
**Source**: `https://javaee.github.io/javaserverfaces/2.1/migrationguide.html`
**AFTER**:
```xhtml
<!-- Replace jsp:include with ui:include -->
<ui:include src="/includes/navbar.xhtml" />
```

### 6. JSF Component Tags
**Pattern**: Standard JSF components with Jakarta namespaces
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/users.xhtml:14-47`
**AFTER**:
```xhtml
<h:form>
    <h:dataTable id="users"
                 summary="Users"
                 value="#{usersBean.users}"
                 var="user"
                 styleClass="table table-striped table-bordered"
                 headerClass="text-center">

        <h:column>
            <f:facet name="header">
                <h:outputText value="KS_UID"/>
            </f:facet>
            <h:outputText value="#{user.uid}"/>
        </h:column>

        <h:column>
            <f:facet name="header">
                <h:outputText value="User Login ID"/>
            </f:facet>
            <h:outputText value="#{user.userLoginId}"/>
        </h:column>
    </h:dataTable>
</h:form>
```

### 7. Page Directives and Scriptlets Removal
**Pattern**: Remove all JSP directives, declarations, and scriptlets
**Source**: `https://javaee.github.io/javaserverfaces/2.1/migrationguide.html`
**Notes**:
- Remove: `<%@ page ... %>`
- Remove: `<%@ taglib ... %>`
- Remove: `<%! ... %>` (declarations)
- Remove: `<%= ... %>` (expressions)
- Remove: `<% ... %>` (scriptlets)
- Replace expressions with EL: `#{bean.property}`

### 8. Resource Loading
**Pattern**: Use Facelets resource loading for CSS/JS
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/template.xhtml:10-11`
**AFTER**:
```xhtml
<h:outputStylesheet library="css" name="bootstrap.min.css" />
<h:outputStylesheet library="css" name="custom-theme.css" />
<h:outputScript library="js" name="application.js" />
```

## Documentation
- JSF 2.1 Migration Guide: https://javaee.github.io/javaserverfaces/2.1/migrationguide.html
- Jakarta Faces Specification: https://jakarta.ee/specifications/faces/
- Facelets Tag Library: https://jakarta.ee/specifications/faces/4.0/vdldoc/

## Actions
1. Rename all `.jsp` files to `.xhtml` in webapp directory
2. Replace DOCTYPE and add Jakarta Faces namespace declarations
3. Remove all JSP directives (`<%@ page %>`, `<%@ taglib %>`)
4. Remove all scriptlets (`<% %>`) and expressions (`<%= %>`) - replace with EL
5. Convert `jsp:include` to `ui:include` for dynamic includes
6. Create template files using `ui:composition` and `ui:define` patterns
7. Update resource references to use `h:outputStylesheet` and `h:outputScript`
8. Convert custom JSP tag libraries to Facelets taglib descriptors (`.taglib.xml`)
9. Validate all XHTML files are valid XML (well-formed)
10. Update web.xml to configure Facelets as default view handler


================================================================================


# Rule 27: Template System Modernization

## Detection Patterns
```bash
# Find JSP files using dynamic includes or Trinidad components
grep -r "<%@ page\|<%@ taglib\|<jsp:include\|<f:subview" --include="*.jsp"

# Find old Facelets namespace declarations
grep -r "xmlns:ui=\"http://java.sun.com/jsf/facelets\"\|xmlns:h=\"http://java.sun.com/jsf/html\"\|xmlns:f=\"http://java.sun.com/jsf/core\"" --include="*.{jsp,xhtml}"

# Find Trinidad component usage that needs migration
grep -r "tr:panelPage\|tr:commandNavigationItem\|tr:navigationPane" --include="*.jsp"
```

## Transformations

### 1. Namespace Declarations (Jakarta Migration)
**Pattern**: `javax.*/JSF` → `jakarta.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml:2-4`
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
```

### 2. Template Master File with ui:insert
**Pattern**: Replace dynamic JSP pages with Facelets template structure
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml`
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      lang="en">
<h:head>
    <title><ui:insert name="title">Default Title</ui:insert></title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <h:outputStylesheet library="css" name="bootstrap.min.css" />
    <h:outputStylesheet library="css" name="custom-theme.css" />
</h:head>
<h:body>
    <ui:insert name="header">
        <ui:include src="/includes/navbar.xhtml" />
    </ui:insert>
    <div class="page-wrapper">
        <header class="header"><ui:insert name="header"/></header>
        <main class="main-content"><ui:insert name="content"/></main>
        <footer class="footer"><ui:insert name="footer"/></footer>
    </div>
</h:body>
</html>
```

### 3. Client Pages using ui:composition with ui:define
**Pattern**: Convert JSP pages to composition-based Facelets
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/book.xhtml:1-14`
**AFTER**:
```xhtml
<ui:composition template="/includes/template.xhtml"
                xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:ui="jakarta.faces.facelets">

    <ui:define name="title">Page Title</ui:define>

    <ui:define name="content">
        <div class="container mt-4">
            <h:outputText value="Content Section" styleClass="display-5"/>
            <h:form>
                <h:inputText value='#{bean.property}'/>
                <h:commandButton action="#{bean.action}" value="Submit"/>
            </h:form>
        </div>
    </ui:define>
</ui:composition>
```

### 4. Reusable Component Includes with ui:component
**Pattern**: Replace `<f:subview>` and JSP fragments with `ui:component`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/navbar.xhtml:1-4`
**AFTER**:
```xhtml
<ui:component xmlns="http://www.w3.org/1999/xhtml"
              xmlns:ui="jakarta.faces.facelets"
              xmlns:h="jakarta.faces.html">
    <nav class="navbar navbar-expand-lg">
        <div class="container-fluid">
            <a class="navbar-brand" href="#">Brand</a>
            <div class="navbar-nav">
                <h:link outcome="nav_page1" value="Page 1" styleClass="nav-link"/>
                <h:link outcome="nav_page2" value="Page 2" styleClass="nav-link"/>
            </div>
        </div>
    </nav>
</ui:component>
```

### 5. Replace JSP Directives with Facelets DOCTYPE
**Pattern**: Remove `<%@ page %>` and `<%@ taglib %>` declarations
**Source**: https://docs.oracle.com/javaee/7/tutorial/jsf-facelets004.htm
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
<!-- No JSP directives needed -->
```

### 6. Replace Dynamic Includes with ui:include
**Pattern**: `<jsp:include page="..." />` → `<ui:include src="..." />`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml:16`
**AFTER**:
```xhtml
<!-- Static compile-time include -->
<ui:include src="/includes/navbar.xhtml" />
<ui:include src="/includes/footer.xhtml" />
```

### 7. File Extension and Location
**Pattern**: Move from `.jsp` to `.xhtml` with proper resource location
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/`
**AFTER**:
```
src/main/resources/META-INF/resources/
├── includes/
│   ├── template.xhtml
│   ├── navbar.xhtml
│   └── footer.xhtml
├── index.xhtml
├── page1.xhtml
└── page2.xhtml
```

## Documentation
- Jakarta Faces Facelets Guide: https://jakarta.ee/specifications/faces/
- JSF Facelets Templating Tutorial: https://docs.oracle.com/javaee/7/tutorial/jsf-facelets004.htm
- Facelets Tag Reference: https://docs.oracle.com/javaee/7/javaserver-faces-2-2/vdldocs-facelets/ui/tld-summary.html

## Actions
1. Create master template file with `ui:insert` tags for header, content, footer sections
2. Convert all `.jsp` files to `.xhtml` with `ui:composition` wrapping
3. Update namespace declarations from `javax.*` to `jakarta.*`
4. Replace `<f:subview>` with `ui:component` for reusable fragments
5. Replace `<jsp:include>` with `<ui:include src="..."/>` for static includes
6. Move files to `src/main/resources/META-INF/resources/` structure
7. Update navigation rules in `faces-config.xml` to reference `.xhtml` extensions
8. Test IDE autocomplete and validation for all Facelets tags


================================================================================


# Rule 28: Style Management Cleanup (Optional)

## Detection Patterns

```bash
# Find files with inline style attributes
grep -r 'style="' --include="*.{html,jsp,xhtml}" /path/to/project

# Find duplicate/repeating inline styles
grep -rh 'style="' --include="*.{html,jsp,xhtml}" | sort | uniq -c | sort -rn

# Identify CSS files for consolidation
find . -name "*.css" -type f
```

## Transformations

### 1. Extract Inline Styles to CSS Classes

**Pattern**: `style="property: value;"` → CSS class with semantic name
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:13-18`
**Reference**: https://cssguidelin.es/

**AFTER**:
```html
<!-- HTML -->
<img class="header-icon" src="../pictures/ssms_48.png" />
<span class="header-title">Smart Security Management Server</span>

<div class="header-logo-container">
  <img class="header-logo" src="../pictures/logo.png" />
</div>
```

```css
/* styles.css */
.header-icon {
  vertical-align: middle;
  width: 48px;
  height: 48px;
}

.header-title {
  vertical-align: middle;
}

.header-logo-container {
  text-align: right;
}

.header-logo {
  vertical-align: middle;
}
```

### 2. Convert Repeated Inline Styles to Reusable Classes

**Pattern**: Duplicate style declarations → Single CSS class
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:31-33`
**Reference**: https://cssguidelin.es/

**AFTER**:
```html
<!-- HTML -->
<p class="error-message">Internal Server Error</p>
<a href="../index.jsp" class="error-message error-message--link">Back to main page</a>
```

```css
/* styles.css - BEM-style naming */
.error-message {
  color: white;
  font-family: arial, verdana;
  margin-top: 5px;
  padding-top: 0px;
  margin-left: 30px;
  font-weight: normal;
}

.error-message--link {
  color: white;
}
```

### 3. Extract Complex Inline Background Styles

**Pattern**: `style="background-image: ...; background-repeat: ...; ..."` → CSS class
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:28-29`

**AFTER**:
```html
<!-- HTML -->
<div id="menu4" class="error error-banner">
  <p class="error-banner__text">Internal Server Error</p>
</div>
```

```css
/* styles.css */
.error-banner {
  background-image: url(../pictures/error_back.jpg);
  background-repeat: repeat-x;
  margin-top: 3px;
}

.error-banner__text {
  color: white;
  font-family: arial, verdana;
  margin-top: 5px;
  padding-top: 0px;
  margin-left: 30px;
  font-weight: normal;
}
```

### 4. Consolidate Layout Positioning Styles

**Pattern**: `style="width: ...; position: ...; height: ..."` → Layout class
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:42-43`

**AFTER**:
```html
<!-- HTML -->
<div class="error-content-layer">
  <table class="error-content-table" align="center">
    <!-- content -->
  </table>
</div>
```

```css
/* styles.css */
.error-content-layer {
  width: 100%;
  position: relative;
  height: 600px;
}

.error-content-table {
  width: 600px;
  margin-top: 150px;
}
```

### 5. Extract Typography Inline Styles to Semantic Classes

**Pattern**: Font/text inline styles → Typography classes
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:47-50`

**AFTER**:
```html
<!-- HTML -->
<p class="error-code">Error: 500</p>
<p class="error-description">
  An unexpected error occurred. <br />
  If the problem persists,<br />
  please contact an administrator.
</p>
```

```css
/* styles.css */
.error-code {
  font-family: Arial;
  font-size: 20px;
  font-weight: bold;
  color: #cc3333;
  margin-bottom: 0px;
  padding-bottom: 0px;
}

.error-description {
  margin-top: 0px;
  padding-top: 0px;
  font-family: Arial;
  font-size: 20px;
  font-weight: normal;
  color: black;
}
```

### 6. Apply BEM Naming Convention for Consistency

**Pattern**: Generic class names → BEM-structured names
**Reference**: https://cssguidelin.es/

**AFTER**:
```css
/* Block */
.error-page { }

/* Element */
.error-page__header { }
.error-page__banner { }
.error-page__content { }
.error-page__footer { }

/* Modifier */
.error-page--500 { }
.error-page--404 { }
```

## CSS Organization Best Practices

**Source**: https://cssguidelin.es/

### File Structure
```
/styles
  /base          - Reset, typography, global styles
  /components    - Buttons, forms, cards
  /layout        - Header, footer, grid
  /pages         - Page-specific styles
```

### Formatting Standards
- Use two-space indentation
- One selector per line
- One declaration per line
- Space after colons
- Always include trailing semicolons
- Use hyphen-delimited class names

### Class Naming Rules
- `.block` - Standalone component
- `.block__element` - Child of block
- `.block--modifier` - Variant of block
- Separate multiple classes with two spaces in HTML

## Documentation

- CSS Guidelines: https://cssguidelin.es/
- BEM Methodology: http://getbem.com/
- CSS Naming Conventions: https://www.freecodecamp.org/news/css-naming-conventions-that-will-save-you-hours-of-debugging-35cea737d849/

## Actions

1. Identify all HTML/JSP/XHTML files with inline `style=` attributes
2. Group duplicate inline styles and create reusable CSS classes
3. Apply BEM naming convention to new CSS classes
4. Create or update external CSS files with extracted styles
5. Replace inline `style=` attributes with semantic `class=` references
6. Consolidate CSS files if multiple stylesheets contain similar styles
7. Validate HTML still renders correctly after style extraction
8. Remove unused inline styles and verify no visual regressions


================================================================================


# Rule 29: Component Library Migration

## Detection Patterns

```bash
# Find Trinidad component usage in JSP/XHTML files
grep -r "xmlns:tr=\|xmlns:trh=\|<tr:\|<trh:" --include="*.{jsp,xhtml,xml}"

# Find custom fs: tag usage from lib-trinidad-additional-tags
grep -r "xmlns:fs=\|<fs:severityMessageBox" --include="*.{jsp,xhtml}"

# Find Trinidad API imports in Java files
grep -r "org\.apache\.myfaces\.trinidad\|javax\.faces\.webapp\.UIComponentELTag" --include="*.java"

# Find Trinidad dependency in Maven POMs
grep -r "trinidad-api\|lib-trinidad-additional-tags" --include="pom.xml"
```

## Transformations

### 1. Standard Trinidad Component to MyFaces Core
**Pattern**: Replace Trinidad components (`tr:`) with Jakarta Faces equivalents
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`

**AFTER**:
```xml
<%@ taglib prefix="f" uri="jakarta.faces.core"%>
<%@ taglib prefix="h" uri="jakarta.faces.html"%>

<!-- Input components -->
<h:inputText id="username" value="#{bean.username}"
    maxlength="50" size="20" styleClass="input-field"/>

<h:inputSecret id="password" value="#{bean.password}"
    maxlength="50" size="20"/>

<h:inputTextarea id="comments" value="#{bean.comments}"
    rows="5" cols="30"/>

<!-- Command components -->
<h:commandButton id="submit" value="Submit"
    action="#{bean.submit}" styleClass="button"/>

<h:commandLink id="link" value="Click here"
    action="#{bean.action}"/>

<!-- Selection components -->
<h:selectOneMenu id="choice" value="#{bean.selection}">
    <f:selectItems value="#{bean.items}"/>
</h:selectOneMenu>

<h:selectManyCheckbox id="options" value="#{bean.selections}"
    layout="pageDirection">
    <f:selectItems value="#{bean.options}"/>
</h:selectManyCheckbox>
```

### 2. Trinidad Form to Standard Jakarta Faces Form
**Pattern**: `<tr:form>` → `<h:form>`, handle file upload attribute changes
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`

**AFTER**:
```xml
<!-- Standard form -->
<h:form id="globalForm">
    <h:inputText id="field" value="#{bean.data}"/>
    <h:commandButton id="submit" value="Submit" action="#{bean.submit}"/>
</h:form>

<!-- Form with file upload -->
<h:form id="uploadForm" enctype="multipart/form-data">
    <h:inputFile id="file" value="#{bean.uploadedFile}"/>
    <h:commandButton id="upload" value="Upload" action="#{bean.upload}"/>
</h:form>
```

### 3. Trinidad Layout Components to PrimeFaces
**Pattern**: Replace Trinidad layout components with PrimeFaces equivalents
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/login/login.jsp:10-48`

**AFTER**:
```xml
<%@ taglib prefix="p" uri="jakarta.faces.primefaces"%>

<!-- Document wrapper -->
<h:head>
    <title>#{ssms_msg['application.branding.name']}</title>
    <h:outputStylesheet library="css" name="application.css"/>
</h:head>
<h:body styleClass="ks_body">
    <!-- Content -->
</h:body>

<!-- Panel layouts -->
<p:panel id="mainPanel" header="#{msg.title}">
    <h:panelGrid columns="2" styleClass="form-grid">
        <h:outputLabel for="firstName" value="First Name:"/>
        <h:inputText id="firstName" value="#{bean.firstName}"/>

        <h:outputLabel for="lastName" value="Last Name:"/>
        <h:inputText id="lastName" value="#{bean.lastName}"/>
    </h:panelGrid>
</p:panel>

<!-- Navigation -->
<p:menubar>
    <p:menuitem value="Home" url="/home" icon="pi pi-home"/>
    <p:menuitem value="Users" url="/users" icon="pi pi-users"/>
</p:menubar>

<!-- Status indicator -->
<p:ajaxStatus id="ajaxStatus" styleClass="ajax-status">
    <f:facet name="start">
        <p:graphicImage library="images" name="loading.gif"/>
    </f:facet>
</p:ajaxStatus>
```

### 4. Migrate Custom SeverityMessageBox Component
**Pattern**: Migrate `fs:severityMessageBox` to PrimeFaces `p:messages` with custom styling
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/src/de/flexsecure/myfaces/trinidad/taglib/tags/SeverityMessageBox.java:32-33`

**AFTER**:
```xml
<!-- Replace custom Trinidad tag -->
<!-- OLD: <fs:severityMessageBox severity="info" color="blue" escape="false"/> -->

<!-- With PrimeFaces messages component -->
<p:messages id="messages" severity="info" closable="true" escape="false">
    <p:effect type="bounce" event="load" delay="0"/>
</p:messages>

<style>
    .ui-messages-info {
        color: blue;
    }
</style>
```

**AFTER** (Java - if custom logic needed):
```java
package com.kobil.ssms.kernel.presentation.jsf.util;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class MessageHelper {

    public static void addMessage(String severity, String summary, String detail) {
        FacesMessage.Severity level = getSeverityLevel(severity);
        FacesMessage message = new FacesMessage(level, summary, detail);
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    private static FacesMessage.Severity getSeverityLevel(String severity) {
        if ("fatal".equalsIgnoreCase(severity)) {
            return FacesMessage.SEVERITY_FATAL;
        } else if ("error".equalsIgnoreCase(severity)) {
            return FacesMessage.SEVERITY_ERROR;
        } else if ("warn".equalsIgnoreCase(severity)) {
            return FacesMessage.SEVERITY_WARN;
        } else {
            return FacesMessage.SEVERITY_INFO;
        }
    }
}
```

### 5. Integrate Custom Components into Codebase
**Pattern**: Move custom component classes from jar to application codebase
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/src/`

**AFTER**:
```
# Directory structure after integration
kernel/kernel-mgt/src/main/java/com/kobil/ssms/kernel/presentation/jsf/components/
├── MessageBoxComponent.java
├── MessageBoxRenderer.java
└── util/
    └── MessageHelper.java

kernel/kernel-mgt/src/main/resources/META-INF/
├── faces-config.xml (updated with new component definitions)
└── resources/
    └── components/
        └── messageBox.xhtml (composite component)
```

**AFTER** (faces-config.xml):
```xml
<?xml version="1.0" encoding="UTF-8"?>
<faces-config xmlns="https://jakarta.ee/xml/ns/jakartaee"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee
    https://jakarta.ee/xml/ns/jakartaee/web-facesconfig_4_0.xsd"
    version="4.0">

    <component>
        <component-type>com.kobil.ssms.MessageBox</component-type>
        <component-class>com.kobil.ssms.kernel.presentation.jsf.components.MessageBoxComponent</component-class>
    </component>

    <render-kit>
        <renderer>
            <component-family>jakarta.faces.Output</component-family>
            <renderer-type>com.kobil.ssms.MessageBoxRenderer</renderer-type>
            <renderer-class>com.kobil.ssms.kernel.presentation.jsf.components.MessageBoxRenderer</renderer-class>
        </renderer>
    </render-kit>
</faces-config>
```

### 6. Update Java API Imports
**Pattern**: Replace Trinidad API imports with Jakarta Faces equivalents
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/src/de/flexsecure/myfaces/trinidad/taglib/tags/SeverityMessageBox.java:21-24`

**AFTER**:
```java
// Remove Trinidad-specific imports
import jakarta.faces.application.FacesMessage;
import jakarta.faces.application.FacesMessage.Severity;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.context.FacesContext;
import jakarta.faces.render.Renderer;

// For custom components (if migrating from UIComponentELTag)
public class MessageBoxComponent extends UIComponentBase {

    @Override
    public String getFamily() {
        return "jakarta.faces.Output";
    }

    // Component implementation
}
```

### 7. Remove Trinidad Dependencies from Maven POMs
**Pattern**: Remove `trinidad-api` and `lib-trinidad-additional-tags` dependencies
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/pom.xml:14-17`

**AFTER**:
```xml
<dependencies>
    <!-- Replace Trinidad with Jakarta Faces and PrimeFaces -->
    <dependency>
        <groupId>jakarta.faces</groupId>
        <artifactId>jakarta.faces-api</artifactId>
        <version>4.0.1</version>
        <scope>provided</scope>
    </dependency>

    <dependency>
        <groupId>org.primefaces</groupId>
        <artifactId>primefaces</artifactId>
        <version>13.0.0</version>
        <classifier>jakarta</classifier>
    </dependency>

    <!-- Remove these:
    <dependency>
        <groupId>org.apache.myfaces.trinidad</groupId>
        <artifactId>trinidad-api</artifactId>
    </dependency>
    <dependency>
        <groupId>com.kobil.ssms</groupId>
        <artifactId>lib-trinidad-additional-tags</artifactId>
    </dependency>
    -->
</dependencies>
```

### 8. Update Namespace Declarations in JSP/XHTML
**Pattern**: Replace Trinidad namespaces with Jakarta Faces and PrimeFaces
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/login/login.jsp:2-7`

**AFTER**:
```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="jakarta.faces.core"%>
<%@ taglib prefix="h" uri="jakarta.faces.html"%>
<%@ taglib prefix="p" uri="jakarta.faces.primefaces"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!-- Remove these:
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>
-->
```

## Documentation

- Apache MyFaces Trinidad Documentation: https://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/
- Trinidad to JSF Component Mapping: http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html
- PrimeFaces Documentation: https://www.primefaces.org/documentation/
- Jakarta Faces Specification: https://jakarta.ee/specifications/faces/4.0/

## Actions

1. **Map Trinidad components**: Inventory all `<tr:*>` and `<trh:*>` tags in JSP/XHTML files and create mapping to Jakarta Faces or PrimeFaces equivalents
2. **Extract custom components**: Copy source files from `lib-trinidad-additional-tags/src/` to `kernel/kernel-mgt/src/main/java/com/kobil/ssms/kernel/presentation/jsf/components/`
3. **Update component implementations**: Replace `UIComponentELTag` with `UIComponentBase`, update imports to Jakarta Faces APIs
4. **Migrate view files**: Replace Trinidad components in JSP/XHTML files with PrimeFaces or standard Jakarta Faces components, update namespace declarations
5. **Update faces-config.xml**: Migrate component and renderer definitions to Jakarta Faces 4.0 schema
6. **Remove dependencies**: Delete `lib-trinidad-additional-tags` module, remove Trinidad dependencies from POMs
7. **Test and validate**: Verify all pages render correctly, custom components work as expected, no runtime errors


================================================================================


# Rule 30: Platform Selection for Clustering

## Detection Patterns
```bash
# Detect JGroups clustering dependencies
grep -r "jgroups\|GossipRouter\|Communicator" --include="*.{java,xml}"

# Detect external clustering libraries
grep -r "hazelcast\|coherence" --include="pom.xml"

# Detect custom cluster management code
grep -r "ClusterMembership\|NodeManager\|cluster.*management" --include="*.java"

# Detect cache implementations without platform integration
grep -r "EvictLinkedHashMap\|custom.*cache" --include="*.java"
```

## Transformations

### 1. Maven Dependencies - Add Quarkus Infinispan
**Pattern**: Replace external clustering libraries with Quarkus native clustering
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:36` + `https://docs.quarkiverse.io/quarkus-infinispan-embedded/dev/`

**AFTER**:
```xml
<properties>
    <quarkus.platform.version>3.28.3</quarkus.platform.version>
    <quarkus-infinispan.version>1.2.1</quarkus-infinispan.version>
</properties>

<dependencies>
    <!-- Quarkus native distributed caching -->
    <dependency>
        <groupId>io.quarkiverse.infinispan</groupId>
        <artifactId>quarkus-infinispan-embedded</artifactId>
        <version>${quarkus-infinispan.version}</version>
    </dependency>

    <!-- High availability support -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-smallrye-health</artifactId>
    </dependency>
</dependencies>
```

### 2. Application Configuration - Enable Clustering
**Pattern**: Configure platform-native clustering and distributed caching
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/application.yml` + Web search results

**AFTER**:
```yaml
# application.yml
quarkus:
  # Native clustering configuration
  infinispan-embedded:
    clustered: true
    cluster-name: ssms-cluster

  # High availability features
  smallrye-health:
    root-path: /health
    liveness-path: /health/live
    readiness-path: /health/ready

  datasource:
    db-kind: h2
    username: sa
    password: ""
    jdbc:
      url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
      min-size: 2
      max-size: 10

  hibernate-orm:
    schema-management:
      strategy: drop-and-create
    packages: org.example.entities
```

### 3. Distributed Cache Implementation
**Pattern**: Replace custom cache with Quarkus Infinispan distributed cache
**Source**: `https://docs.quarkiverse.io/quarkus-infinispan-embedded/dev/` + Web search results

**AFTER**:
```java
import io.quarkus.infinispan.embedded.InfinispanEmbedded;
import org.infinispan.Cache;
import org.infinispan.configuration.cache.CacheMode;
import org.infinispan.configuration.cache.Configuration;
import org.infinispan.configuration.cache.ConfigurationBuilder;
import org.infinispan.manager.EmbeddedCacheManager;
import org.infinispan.commons.api.CacheContainerAdmin;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class DistributedCacheManager {

    @Inject
    EmbeddedCacheManager cacheManager;

    public <K, V> Cache<K, V> getOrCreateCache(String cacheName) {
        Configuration config = new ConfigurationBuilder()
            .clustering()
            .cacheMode(CacheMode.DIST_ASYNC)
            .build();

        return cacheManager.administration()
            .withFlags(CacheContainerAdmin.AdminFlag.VOLATILE)
            .getOrCreateCache(cacheName, config);
    }
}
```

### 4. Remove JGroups Dependencies
**Pattern**: Remove external clustering framework dependencies
**Source**: Current system analysis from `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jgroups/`

**AFTER**:
```xml
<!-- REMOVE these dependencies from pom.xml -->
<!--
<dependency>
    <groupId>org.jgroups</groupId>
    <artifactId>jgroups</artifactId>
</dependency>
-->

<!-- REMOVE gossip router and external cluster management -->
```

### 5. Health Check Implementation
**Pattern**: Implement platform-native high availability monitoring
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:114-117` + Quarkus health guide

**AFTER**:
```java
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;
import org.infinispan.health.Health;
import org.infinispan.manager.EmbeddedCacheManager;
import jakarta.inject.Inject;

@Liveness
@ApplicationScoped
public class ClusterHealthCheck implements HealthCheck {

    @Inject
    EmbeddedCacheManager cacheManager;

    @Override
    public HealthCheckResponse call() {
        Health health = cacheManager.getHealth();
        return HealthCheckResponse.named("cluster-health")
            .status(health.getClusterHealth().getHealthStatus().isHealthy())
            .withData("cluster-name", cacheManager.getClusterName())
            .withData("node-address", cacheManager.getAddress().toString())
            .build();
    }
}

@Readiness
@ApplicationScoped
public class CacheReadinessCheck implements HealthCheck {

    @Inject
    EmbeddedCacheManager cacheManager;

    @Override
    public HealthCheckResponse call() {
        boolean ready = cacheManager.getHealth()
            .getCacheHealth().values().stream()
            .allMatch(h -> h.getStatus().isHealthy());

        return HealthCheckResponse.named("cache-readiness")
            .status(ready)
            .build();
    }
}
```

## Documentation
- Quarkus Infinispan Embedded: https://docs.quarkiverse.io/quarkus-infinispan-embedded/dev/
- Quarkus Health Checks: https://quarkus.io/guides/smallrye-health
- Infinispan Cache Configuration: https://infinispan.org/docs/stable/titles/configuring/configuring.html
- Distributed Cache Guide: https://medium.com/geekculture/distributed-cache-layering-with-infinispan-and-quarkus-d8df4188efd4

## Actions
1. Add `quarkus-infinispan-embedded` dependency to pom.xml
2. Remove JGroups and external clustering dependencies from pom.xml
3. Delete custom cluster management code in `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jgroups/`
4. Configure `quarkus.infinispan-embedded.clustered=true` in application.yml
5. Replace custom cache implementations (EvictLinkedHashMap) with Infinispan distributed caches
6. Implement health checks for cluster monitoring using SmallRye Health
7. Remove GossipRouter and Communicator infrastructure
8. Update cache access patterns to use CDI-injected EmbeddedCacheManager
9. Configure cluster name and cache modes in application configuration
10. Test cluster formation and failover scenarios


================================================================================


# Rule 31: TLS Connectivity

## Detection Patterns
```bash
# Find datasource configurations
grep -r "quarkus\.datasource\|jdbc\.url\|datasource\.jdbc" --include="*.{properties,yml,yaml}" .

# Find JDBC URL configurations
grep -r "jdbc:postgresql\|jdbc:mysql\|jdbc:oracle\|jdbc:sqlserver" --include="*.{java,properties,yml,yaml}" .

# Find existing SSL/TLS configurations
grep -r "ssl=\|sslMode\|encrypt=\|sslProtocol\|enabledTLSProtocols" --include="*.{java,properties,yml,yaml,xml}" .

# Find JVM TLS configurations
grep -r "jdk\.tls\.client\.protocols\|https\.protocols\|sslEnabledProtocols" --include="*.{xml,properties,yml,yaml,sh}" .

# Find trust/keystore configurations
grep -r "trustStore\|keyStore\|trust-certificate\|key-certificate" --include="*.{java,properties,yml,yaml,xml}" .
```

## Transformations

### 1. Quarkus PostgreSQL TLS Configuration
**Pattern**: Enable TLS 1.1, 1.2, 1.3 for PostgreSQL connections
**Source**: `https://quarkus.io/guides/datasource`, `https://jdbc.postgresql.org/documentation/ssl/`
**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: postgresql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:postgresql://host:5432/database?ssl=true&sslmode=verify-full
      additional-jdbc-properties:
        sslrootcert: /path/to/ca.crt
        sslcert: /path/to/client.crt
        sslkey: /path/to/client.pk8
```

### 2. Quarkus MySQL TLS Configuration
**Pattern**: Enable TLS 1.2, 1.3 protocols for MySQL connections
**Source**: `https://dev.mysql.com/doc/connector-j/en/connector-j-reference-using-ssl.html`
**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: mysql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:mysql://host:3306/database?enabledTLSProtocols=TLSv1.2,TLSv1.3&sslMode=VERIFY_CA
      additional-jdbc-properties:
        trustCertificateKeyStoreUrl: file:/path/to/truststore.jks
        trustCertificateKeyStorePassword: ${TRUSTSTORE_PASSWORD}
        clientCertificateKeyStoreUrl: file:/path/to/keystore.jks
        clientCertificateKeyStorePassword: ${KEYSTORE_PASSWORD}
```

### 3. Quarkus Oracle TLS Configuration
**Pattern**: Configure TCPS protocol and TLS 1.2 for Oracle connections
**Source**: `https://docs.oracle.com/cd/B19306_01/java.102/b14355/sslthin.htm`
**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: oracle
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS=(PROTOCOL=TCPS)(HOST=host)(PORT=2484))(CONNECT_DATA=(SERVICE_NAME=service_name)))
      additional-jdbc-properties:
        oracle.net.ssl_version: "1.2"
        oracle.net.authentication_services: "TCPS"
        oracle.net.ssl_server_dn_match: "false"
        javax.net.ssl.trustStore: /path/to/truststore.jks
        javax.net.ssl.trustStorePassword: ${TRUSTSTORE_PASSWORD}
        javax.net.ssl.keyStore: /path/to/keystore.jks
        javax.net.ssl.keyStorePassword: ${KEYSTORE_PASSWORD}
```

### 4. Quarkus MSSQL TLS Configuration
**Pattern**: Enable TLS 1.2 (or 1.3 with MSSQL 2022+) for SQL Server connections
**Source**: `https://learn.microsoft.com/en-us/sql/connect/jdbc/understanding-ssl-support`, `https://github.com/Microsoft/mssql-jdbc/wiki/SSLProtocol`
**AFTER**:
```yaml
# TLS 1.2 (MSSQL Server 2012+)
quarkus:
  datasource:
    db-kind: mssql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:sqlserver://host:1433;databaseName=database;encrypt=true;sslProtocol=TLSv1.2;trustServerCertificate=false
      additional-jdbc-properties:
        trustStore: /path/to/truststore.jks
        trustStorePassword: ${TRUSTSTORE_PASSWORD}

# TLS 1.3 (MSSQL Server 2022+ with driver 10.1+)
quarkus:
  datasource:
    db-kind: mssql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:sqlserver://host:1433;databaseName=database;encrypt=strict
```

### 5. JVM Client TLS Protocol Configuration
**Pattern**: Enable TLS 1.1, 1.2, 1.3 at JVM level for outgoing connections
**Source**: `supporting_materials/SSMS3/howto/how-to-articles/ssms-with-tls13.md:18`
**AFTER**:
```properties
# application.properties or JVM arguments
quarkus.native.additional-build-args=-Djdk.tls.client.protocols=TLSv1.3,TLSv1.2,TLSv1.1
```

### 6. Reactive Datasource TLS Configuration
**Pattern**: Configure TLS with PEM certificates for reactive drivers
**Source**: `https://quarkus.io/guides/datasource`
**AFTER**:
```yaml
quarkus:
  datasource:
    reactive:
      # PostgreSQL SSL mode
      postgresql:
        ssl-mode: verify-full
      # MySQL SSL mode
      mysql:
        ssl-mode: required
      # MSSQL SSL enable
      mssql:
        ssl: true
      # Trust certificate (PEM format)
      trust-certificate-pem:
        certs: /path/to/ca-cert.pem
      # Client certificate (PEM format)
      key-certificate-pem:
        keys: /path/to/client-key.pem
        certs: /path/to/client-cert.pem
      # Or use JKS/PKCS12
      trust-certificate-jks:
        path: /path/to/truststore.jks
        password: ${TRUSTSTORE_PASSWORD}
      key-certificate-jks:
        path: /path/to/keystore.jks
        password: ${KEYSTORE_PASSWORD}
      # Hostname verification
      hostname-verification-algorithm: HTTPS
```

### 7. Multi-Datasource TLS Configuration
**Pattern**: Configure multiple named datasources with different TLS requirements
**Source**: `https://quarkus.io/guides/datasource`
**AFTER**:
```yaml
quarkus:
  datasource:
    # PostgreSQL datasource
    pg:
      db-kind: postgresql
      username: ${PG_USERNAME}
      password: ${PG_PASSWORD}
      jdbc:
        url: jdbc:postgresql://pghost:5432/db?ssl=true&sslmode=verify-full

    # MySQL datasource
    mysql:
      db-kind: mysql
      username: ${MYSQL_USERNAME}
      password: ${MYSQL_PASSWORD}
      jdbc:
        url: jdbc:mysql://mysqlhost:3306/db?enabledTLSProtocols=TLSv1.2,TLSv1.3&sslMode=VERIFY_CA

    # Oracle datasource
    oracle:
      db-kind: oracle
      username: ${ORACLE_USERNAME}
      password: ${ORACLE_PASSWORD}
      jdbc:
        url: jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS=(PROTOCOL=TCPS)(HOST=oraclehost)(PORT=2484))(CONNECT_DATA=(SERVICE_NAME=service)))
        additional-jdbc-properties:
          oracle.net.ssl_version: "1.2"

    # MSSQL datasource
    mssql:
      db-kind: mssql
      username: ${MSSQL_USERNAME}
      password: ${MSSQL_PASSWORD}
      jdbc:
        url: jdbc:sqlserver://mssqlhost:1433;databaseName=db;encrypt=true;sslProtocol=TLSv1.2
```

### 8. Certificate-Based Authentication Configuration
**Pattern**: Configure client certificates for database authentication
**Source**: `https://jdbc.postgresql.org/documentation/ssl/`, `https://quarkus.io/guides/datasource`
**AFTER**:
```yaml
# PostgreSQL with client certificate
quarkus:
  datasource:
    jdbc:
      url: jdbc:postgresql://host:5432/db?ssl=true&sslmode=verify-full&sslcert=/path/to/client.crt&sslkey=/path/to/client.pk8&sslrootcert=/path/to/ca.crt

# MySQL with client certificate
quarkus:
  datasource:
    jdbc:
      url: jdbc:mysql://host:3306/db?useSSL=true&requireSSL=true
      additional-jdbc-properties:
        clientCertificateKeyStoreUrl: file:/path/to/client-keystore.jks
        clientCertificateKeyStorePassword: ${CLIENT_KEYSTORE_PASSWORD}
        trustCertificateKeyStoreUrl: file:/path/to/truststore.jks
        trustCertificateKeyStorePassword: ${TRUSTSTORE_PASSWORD}
```

### 9. Non-TLS to TLS Migration Pattern
**Pattern**: Maintain backward compatibility during TLS rollout
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/application.yml:1`
**AFTER**:
```yaml
# Use profile-based configuration for gradual migration
%dev:
  quarkus:
    datasource:
      jdbc:
        url: jdbc:postgresql://localhost:5432/testdb  # Non-TLS for local dev

%prod:
  quarkus:
    datasource:
      jdbc:
        url: jdbc:postgresql://prodhost:5432/proddb?ssl=true&sslmode=verify-full  # TLS for production

# Or use environment variable toggle
quarkus:
  datasource:
    jdbc:
      url: ${DB_JDBC_URL:jdbc:postgresql://localhost:5432/db}  # Default non-TLS, override with TLS URL
```

## Documentation
- Quarkus Datasource Guide: https://quarkus.io/guides/datasource
- PostgreSQL JDBC SSL: https://jdbc.postgresql.org/documentation/ssl/
- MySQL Connector/J SSL: https://dev.mysql.com/doc/connector-j/en/connector-j-reference-using-ssl.html
- Oracle JDBC SSL: https://docs.oracle.com/cd/B19306_01/java.102/b14355/sslthin.htm
- MSSQL JDBC SSL: https://learn.microsoft.com/en-us/sql/connect/jdbc/understanding-ssl-support
- Java TLS Configuration: https://www.ibm.com/docs/en/sdk-java-technology/8?topic=customization-enabling-tls-13

## Actions
1. Update application.yml/properties files to add TLS-enabled JDBC URLs for all databases
2. Add additional-jdbc-properties for database-specific TLS parameters
3. Configure JVM arguments with -Djdk.tls.client.protocols=TLSv1.3,TLSv1.2,TLSv1.1
4. Create/configure trust stores and key stores with CA and client certificates
5. Test connections with each TLS version (1.1, 1.2, 1.3) to verify compatibility
6. Update test configurations to support both TLS and non-TLS modes
7. Document certificate paths and renewal procedures


================================================================================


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


================================================================================

