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
