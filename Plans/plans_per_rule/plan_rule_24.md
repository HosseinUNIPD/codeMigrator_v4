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
