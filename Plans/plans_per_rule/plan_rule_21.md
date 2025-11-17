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
