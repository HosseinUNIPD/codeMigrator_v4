# Rule 22: SOAP Authentication Preservation

## Detection Patterns
```bash
grep -r "import javax\.servlet\." --include="*.java" kernel/kernel-mgt/src/com/kobil/ssms/kernel/realm/
grep -r "import javax\.servlet\." --include="*.java" kernel/kernel-svc/src/com/kobil/ssms/kernel/servlet/
grep -r "SsmsLoginFilter\|SoapFilter" --include="*.java"
grep -r "getHttpBasicAuthentication\|LoginOperator\|portalId\|portalSharedSecret" --include="*.java"
grep -r "verifyManagementLogin\|ConnectionUtils\.extractUserCert" --include="*.java"
```

## Transformations

### 1. Servlet Package Migration (javax → jakarta)
**Pattern**: `javax.servlet.*` → `jakarta.servlet.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/ConnectionUtils.java:9`
**AFTER**:
```java
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
```

### 2. MGT-SOAP Authentication Filter Preservation
**Pattern**: Preserve `SsmsLoginFilter` authentication logic with jakarta imports
**Source**: `kernel/kernel-mgt/src/com/kobil/ssms/kernel/realm/SsmsLoginFilter.java:67-86` + `supporting_materials/SSMS4`
**AFTER**:
```java
import jakarta.servlet.Filter;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;

@WebFilter(filterName = "LoginFilter", urlPatterns = "/*")
public class SsmsLoginFilter implements Filter {

    private static final String URL_SOAP = "/soap";

    // Preserve existing authentication mechanisms
    private boolean isSoapRequest(HttpServletRequest httpServletRequest) {
        String servletPath = httpServletRequest.getServletPath();
        return servletPath.toLowerCase().startsWith(URL_SOAP);
    }

    private LoginOperator resolveLoginOperator(HttpServletRequest httpServletRequest) {
        LoginOperator operator = null;
        try {
            operator = ConnectionUtils.getHttpBasicAuthentication(httpServletRequest);
            if (operator != null) {
                logger.debug("Resolved operator=" + operator.operatorName + ", tenant=" + operator.tenantName);
            }
        } catch (LoginException e) {
            logger.warn("Basic Authorization Error: " + e.getMessage());
        }
        return operator;
    }

    // Preserve credential validation logic unchanged
    VerifyLoginResult loginResult = userSession.verifyManagementLogin(
        httpServletRequest, isSoapRequest, isAbsSyncRequest);
}
```

### 3. SVC-SOAP Portal Authentication Preservation
**Pattern**: Preserve `SoapFilter` portal authentication with jakarta imports
**Source**: `kernel/kernel-svc/src/com/kobil/ssms/kernel/servlet/SoapFilter.java:42-46,126-207`
**AFTER**:
```java
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter(filterName = "SOAPProtectionFilter", urlPatterns = "/soap/svc/*", asyncSupported = false)
public class SoapFilter implements Filter {

    // Preserve portal credential extraction
    String credentials = httpServletRequest.getHeader("Authorization");
    String ssmsPortalId = null;
    String ssmsPortalSharedSecret = null;

    if (credentials == null) {
        ssmsPortalId = request.getParameter("portalId");
        if (ssmsPortalId != null) {
            ssmsPortalSharedSecret = request.getParameter("portalSharedSecret");
            if (ssmsPortalSharedSecret == null) {
                logger.info("portalSharedSecret not delivered for ssmsPortalId=" + ssmsPortalId);
                ssmsPortalId = null;
            }
        }
    } else {
        // HTTP Basic Authentication parsing preserved
        String basicAuthEncoded = credentials.substring(6);
        String basicAuthClearText = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
        int idxSeparator = basicAuthClearText.indexOf(':');
        String portalIdAndTenantLoginId = basicAuthClearText.substring(0, idxSeparator);
        int tenantSeparator = portalIdAndTenantLoginId.indexOf('@');

        if (tenantSeparator != -1) {
            tenantLoginId = portalIdAndTenantLoginId.substring(tenantSeparator + 1);
            ssmsPortalId = portalIdAndTenantLoginId.substring(0, tenantSeparator);
        }
        ssmsPortalSharedSecret = basicAuthClearText.substring(idxSeparator + 1);
    }

    // Preserve portal service validation
    PortalService portalService = kernelConfigLogic.getPortalServicesConfig()
        .getPortals().get(ssmsPortalId);
    if (portalService == null) {
        ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
        return;
    }
    if (!portalService.getSharedSecret().equals(ssmsPortalSharedSecret)) {
        ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
        return;
    }
}
```

### 4. Authentication Utility Classes - Package Updates Only
**Pattern**: Update imports in `ConnectionUtils` and `LoginOperator` without logic changes
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/ConnectionUtils.java:9`
**AFTER**:
```java
// ConnectionUtils.java
package com.kobil.ssms.kernel.logic.logic.util;

import jakarta.servlet.http.HttpServletRequest;

public class ConnectionUtils {

    // Preserve existing getHttpBasicAuthentication method
    public static LoginOperator getHttpBasicAuthentication(HttpServletRequest request)
        throws LoginException {
        String credentials = request.getHeader("Authorization");
        if (credentials == null) {
            throw new LoginException("Authentication credentials are not populated");
        }
        // ... rest of logic unchanged
    }

    // Preserve existing extractUserCert method
    public static X509Certificate extractUserCert(HttpServletRequest httpServletRequest) {
        // ... logic unchanged
    }
}

// LoginOperator.java - NO CHANGES to class logic
package com.kobil.ssms.kernel.logic.logic.util;

public class LoginOperator {
    public String operatorName;
    public byte[] passPhrase;
    public String tenantName;

    public String getAsString() {
        String name = operatorName;
        if (tenantName != null && tenantName.isEmpty() == false) {
            name = name + "@" + tenantName;
        }
        return name;
    }
}
```

### 5. Logging Framework Update
**Pattern**: `org.apache.log4j.Logger` → `org.apache.logging.log4j.Logger`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/util/ConnectionUtils.java:12`
**AFTER**:
```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SsmsLoginFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(SsmsLoginFilter.class);
}

public class SoapFilter implements Filter {
    protected static final Logger logger = LogManager.getLogger(SoapFilter.class);
}
```

## Documentation
- Jakarta EE Servlet Migration: https://docs.openrewrite.org/recipes/java/migrate/jakarta/javaxservlettojakartaservlet
- Jakarta EE Platform: https://jakarta.ee/specifications/platform/10/
- Apache Tomcat 10 Migration Guide: https://tomcat.apache.org/migration-10.html

## Actions
1. Update all servlet imports from `javax.servlet.*` to `jakarta.servlet.*` in filter classes
2. Preserve MGT-SOAP authentication in `SsmsLoginFilter` (HTTP Basic Auth for admin users)
3. Preserve SVC-SOAP authentication in `SoapFilter` (portal credentials and shared secrets)
4. Maintain credential validation logic in `verifyManagementLogin()` without modifications
5. Update authentication utility classes (`ConnectionUtils`, `LoginOperator`) with jakarta imports only
6. Update logging imports from log4j to log4j2 (`LogManager.getLogger()`)
7. Verify `@WebFilter` annotations remain unchanged (compatible with jakarta.servlet)
8. Test authentication flows for both SOAP interfaces post-migration
