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
