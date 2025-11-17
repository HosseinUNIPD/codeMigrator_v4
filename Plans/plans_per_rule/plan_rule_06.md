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
