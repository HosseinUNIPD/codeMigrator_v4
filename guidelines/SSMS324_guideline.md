
# SSMS 3 to SSMS 4 Migration Rules

## Rule 1: Application Server Migration

1.1. Move from custom-extended Apache Tomcat to modern Jakarta EE platform (Quarkus preferred)
1.2. Evaluate and select target platform meeting non-functional requirements out-of-the-box
1.3. Remove all custom Tomcat extension code (CDI/Weld, JPA/Hibernate integration layers)

## Rule 2: Java Runtime Upgrade

2.1. Update Java runtime to **21 LTS** or **25 LTS**
2.2. Update all code to leverage modern Java features
2.3. Address deprecated API usage
2.4. Ensure compatibility with target Java version

## Rule 3: Dependency Management

3.1. Audit all dependencies for maintenance status
3.2. Replace unmaintained libraries with modern, well-supported alternatives (e.g., Replace Apache MyFaces Trinidad with current Apache MyFaces implementation)
3.3. Update maintained libraries to latest stable versions

## Rule 4: Deprecated Code Removal

4.1. Remove all deprecated SOAP API functions and endpoints
4.2. Identify deprecated code without alternatives and document recommended alternatives and best practices
4.3. Remove code from modules not being retained in SSMS-4
4.4. Remove feature-specific code for discontinued features (e.g., Address-Book synchronization (ABS))
4.5. Remove all Tomcat integration code that integrated EE frameworks into Tomcat

## Rule 5: Functional Module Consolidation

5.1. Merge all functional modules (Kernel, ASM, PAM, SVM, SecOVID, SOM) into unified codebase
5.2. Eliminate SVC/MGT node differentiation
5.3. Merge all module source code into single location
5.4. Eliminate node-type-specific code paths

## Rule 6: Maven Sub-Module Consolidation

6.1. Merge `mgt`, `svc`, and `logic` sub-modules into single source directory
6.2. Preserve original structure through package naming conventions:
   - Append `.logic` suffix to former logic module packages
   - Append `.mgt` suffix to former management module packages
   - Append `.svc` suffix to former service module packages
6.3. Create consolidated single-module Maven project containing all relevant source code

## Rule 7: Library Consolidation

7.1. Merge dependent libraries into main project codebase
7.2. Keep `lib-soapclient-*` as separate library
7.3. Keep `lib-codec-iaik` as separate library

## Rule 8: JPA/Hibernate Update

8.1. Update JPA from version 2.x to current specification
8.2. Update Hibernate from version 5.x to version provided by Quarkus
8.3. Update JPA annotations and APIs to current specification
8.4. Test compatibility with Hibernate version bundled with Quarkus

## Rule 9: Database Management System Support

9.1. Support all 4 production DBMS: Oracle, MS SQL Server, MySQL, PostgreSQL
9.2. Avoid structural schema changes (especially ID generation mechanisms)
9.3. Support HSQL for automated test suites
9.4. If features become unsupported, document alternatives with pros/cons analysis

## Rule 10: Data Security & Encryption

10.1. Keep column-based encryption intact
10.2. Ensure zero modification of existing encryption keys or customer secrets
10.3. Verify encryption mechanisms function identically post-migration
10.4. Test decryption of existing encrypted data
10.5. Confirm no key regeneration required

## Rule 11: Integration Testing Retention

11.1. Retain all existing IT (Integration Test) suites testing against real DBMS
11.2. Adjust test code for framework/library updates only
11.3. Preserve test logic and validation statements
11.4. All tests must pass against all supported DBMS before migration approval

## Rule 12: Transaction Management

12.1. Maintain principle: One business transaction = One database transaction = One connection maximum
12.2. Maintain existing transaction isolation and consistency guarantees
12.3. Preserve transaction boundary definitions
12.4. Preserve rollback behavior

## Rule 13: Connection Pooling

13.1. Replace C3PO connection pool with Quarkus built-in connection pool
13.2. Map C3PO configuration parameters to Quarkus equivalents
13.3. Test connection pool behavior under load
13.4. Ensure connection leak detection remains functional

## Rule 14: Database Initialization

14.1. Centralize database initialization (single entry point)
14.2. Remove module-delegated initialization logic
14.3. Consolidate schema version management

## Rule 15: Database Permission Model

15.1. Remove SVC/MGT database permission split
15.2. Consolidate database access permissions
15.3. Remove node-type-specific grants

## Rule 16: Entity Migration

16.1. Keep entities unchanged except where framework migration necessitates updates
16.2. Update annotations for Jakarta EE namespace migration
16.3. Apply API changes required by newer Hibernate versions
16.4. Replace deprecated methods
16.5. Preserve entity class structure, field mappings, relationship definitions, and named queries

## Rule 17: Cache Management Modernization

17.1. Remove all explicit cluster cache eviction code from entities (remove `@PostPersist`, `@PostUpdate`, `@PostRemove` callback methods)
17.2. Configure distributed or replicated 2nd-level cache (Hazelcast recommended)
17.3. Verify automatic cache synchronization across cluster nodes

## Rule 18: Entity Deduplication

18.1. Identify all duplicated entities created for modularization (e.g., `SVM_KERNEL_USER`)
18.2. Consolidate to single canonical entity definition
18.3. Update all references to use canonical entity
18.4. Remove duplicate entity classes

## Rule 19: Persistence Unit Simplification

19.1. Replace custom `EntityManagerProducer` implementations with standard Persistence Unit configuration
19.2. Use single Persistence Unit backed by standard DataSource
19.3. Use standard CDI-based EntityManager injection
19.4. Document secure database initialization approach (encrypted credentials → PU/DataSource mapping)

## Rule 20: SOAP API Backward Compatibility

20.1. Maintain **100% backward compatibility** with SSMS-3 SOAP APIs
20.2. Ensure existing SOAP clients continue functioning without modification
20.3. Make no breaking changes to WSDL contracts
20.4. Verify WSDL remains unchanged or backward-compatible
20.5. Ensure response formats identical to SSMS-3

## Rule 21: SOAP API Availability

21.1. Provide both MGT and SVC APIs on **all nodes**
21.2. MGT API must only be accessible via port 8443; SVC API must only be accessible via port 8445
21.3. Eliminate node type differentiation at deployment level

## Rule 22: SOAP Authentication Preservation

22.1. Preserve SVC-SOAP portal authentication (end-user portal credentials)
22.2. Preserve MGT-SOAP ADMIN-User authentication (administrative user credentials)
22.3. Retain authentication mechanisms without modification
22.4. Verify credential validation logic unchanged

## Rule 23: JAX-RS Framework Update

23.1. Update JAX-RS to current specification (Jakarta RESTful Web Services)
23.2. Update JAX-RS annotations to Jakarta namespace
23.3. Rebase implementations to current specification
23.4. Verify JSON/XML serialization compatibility

## Rule 24: AST Protocol Migration

24.1. Migrate ASM AST protocol from Servlet to JAX-RS framework
24.2. Analyze current Servlet implementation
24.3. Design JAX-RS resource structure for AST protocol
24.4. Implement protocol handlers as JAX-RS endpoints
24.5. Test protocol compatibility with existing mobile clients

## Rule 25: JSF Framework Modernization

25.1. Migrate from Apache MyFaces Trinidad to modern Apache MyFaces
25.2. Retain existing UI design (no visual redesign required)
25.3. Focus on technology update only

## Rule 26: JSP to Facelets Migration

26.1. Replace all JSP pages with Facelets XHTML templates
26.2. Update page directives and namespaces
26.3. Migrate tag libraries to Facelets equivalents

## Rule 27: Template System Modernization

27.1. Replace dynamic template includes with JSF components and Facelets templating
27.2. Ensure full IDE support for template development
27.3. Enable compile-time validation of component usage

## Rule 28: Style Management Cleanup (Optional)

28.1. Move inline style attributes to CSS files and stylesheets
28.2. Use CSS classes for reusable styles

## Rule 29: Component Library Migration

29.1. Map each Trinidad component to modern Apache MyFaces equivalent
29.2. Migrate or rebuild custom Trinidad tags from `lib-trinidad-additional-tags.jar`
29.3. Remove dependency on `lib-trinidad-additional-tags.jar`
29.4. Integrate custom components directly into SSMS-4 codebase

## Rule 30: Platform Selection for Clustering

30.1. Select platform with native clustering and high availability support (Quarkus recommended)
30.2. Ensure no external dependencies for cluster management or communication
30.3. Use built-in distributed caching
30.4. Leverage platform-native high availability features

## Rule 31: TLS Connectivity

31.1. SSMS 4 must support TLS 1.1, TLS 1.2 and TLS 1.3 on incoming and outgoing connections
31.2. Support TLS-encrypted connections to all database servers (Oracle, MS SQL, MySQL, PostgreSQL)
31.3. Support certificate-based authentication where applicable
31.4. Maintain compatibility with existing non-TLS deployments during transition

## Rule 32: Integration Test Quality Assurance

32.1. Retain all existing integration tests
32.2. Update only framework/library API calls required by migration
32.3. Preserve all test logic and validation criteria
32.4. Ensure 100% of retained tests pass before migration approval
32.5. Add new tests for new functionality
