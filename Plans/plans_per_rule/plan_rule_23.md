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
