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
