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
