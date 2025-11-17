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
