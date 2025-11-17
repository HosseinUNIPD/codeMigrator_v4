# Rule 26: JSP to Facelets Migration

## Detection Patterns
```bash
# Find JSP files that need migration
find . -name "*.jsp" -type f

# Find JSP directives that need removal
grep -r "<%@\s*page\|<%@\s*taglib\|<%!\|<%=\|<%\s" --include="*.jsp"

# Find JSP includes to convert
grep -r "jsp:include\|<%@\s*include" --include="*.jsp"

# Find legacy namespace declarations
grep -r "java.sun.com/jsf\|xmlns.jcp.org/jsf" --include="*.{xhtml,xml}"
```

## Transformations

### 1. File Extension and DOCTYPE
**Pattern**: `*.jsp` → `*.xhtml` with XHTML DOCTYPE
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/index.xhtml:1-3`
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
```

### 2. Namespace Declaration Updates
**Pattern**: Legacy JSF namespaces → Jakarta Faces namespaces
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/template.xhtml:2-4`
**AFTER**:
```xhtml
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
```
**Migration Path**:
- `http://java.sun.com/jsf/*` → `jakarta.faces.*`
- `http://xmlns.jcp.org/jsf/html` → `jakarta.faces.html`
- `http://xmlns.jcp.org/jsf/core` → `jakarta.faces.core`
- `http://xmlns.jcp.org/jsf/facelets` → `jakarta.faces.facelets`

### 3. Template Composition Pattern
**Pattern**: Full page JSP → Facelets composition with template
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/book.xhtml:1-12`
**AFTER**:
```xhtml
<ui:composition template="/includes/template.xhtml"
                xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:ui="jakarta.faces.facelets">

    <ui:define name="title">Books</ui:define>

    <ui:define name="content">
        <div class="container mt-4">
            <h:outputText value="Welcome to the books Section" styleClass="display-5"/>
            <h:form>
                <!-- Form content here -->
            </h:form>
        </div>
    </ui:define>
</ui:composition>
```

### 4. Template Definition Pattern
**Pattern**: Base template with content insertion points
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml:7-21`
**AFTER**:
```xhtml
<h:head>
    <title><ui:insert name="title">Default Title</ui:insert></title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <h:outputStylesheet library="css" name="bootstrap.min.css" />
    <h:outputStylesheet library="css" name="custom-theme.css" />
</h:head>

<h:body id="bodyRoot" class="light-mode">
    <ui:insert name="header">
        <ui:include src="/includes/navbar.xhtml" />
    </ui:insert>
    <div class="page-wrapper">
        <main class="main-content"><ui:insert name="content"/></main>
    </div>
</h:body>
```

### 5. JSP Includes to Facelets Includes
**Pattern**: `jsp:include` → `ui:include`
**Source**: `https://javaee.github.io/javaserverfaces/2.1/migrationguide.html`
**AFTER**:
```xhtml
<!-- Replace jsp:include with ui:include -->
<ui:include src="/includes/navbar.xhtml" />
```

### 6. JSF Component Tags
**Pattern**: Standard JSF components with Jakarta namespaces
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/users.xhtml:14-47`
**AFTER**:
```xhtml
<h:form>
    <h:dataTable id="users"
                 summary="Users"
                 value="#{usersBean.users}"
                 var="user"
                 styleClass="table table-striped table-bordered"
                 headerClass="text-center">

        <h:column>
            <f:facet name="header">
                <h:outputText value="KS_UID"/>
            </f:facet>
            <h:outputText value="#{user.uid}"/>
        </h:column>

        <h:column>
            <f:facet name="header">
                <h:outputText value="User Login ID"/>
            </f:facet>
            <h:outputText value="#{user.userLoginId}"/>
        </h:column>
    </h:dataTable>
</h:form>
```

### 7. Page Directives and Scriptlets Removal
**Pattern**: Remove all JSP directives, declarations, and scriptlets
**Source**: `https://javaee.github.io/javaserverfaces/2.1/migrationguide.html`
**Notes**:
- Remove: `<%@ page ... %>`
- Remove: `<%@ taglib ... %>`
- Remove: `<%! ... %>` (declarations)
- Remove: `<%= ... %>` (expressions)
- Remove: `<% ... %>` (scriptlets)
- Replace expressions with EL: `#{bean.property}`

### 8. Resource Loading
**Pattern**: Use Facelets resource loading for CSS/JS
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/template.xhtml:10-11`
**AFTER**:
```xhtml
<h:outputStylesheet library="css" name="bootstrap.min.css" />
<h:outputStylesheet library="css" name="custom-theme.css" />
<h:outputScript library="js" name="application.js" />
```

## Documentation
- JSF 2.1 Migration Guide: https://javaee.github.io/javaserverfaces/2.1/migrationguide.html
- Jakarta Faces Specification: https://jakarta.ee/specifications/faces/
- Facelets Tag Library: https://jakarta.ee/specifications/faces/4.0/vdldoc/

## Actions
1. Rename all `.jsp` files to `.xhtml` in webapp directory
2. Replace DOCTYPE and add Jakarta Faces namespace declarations
3. Remove all JSP directives (`<%@ page %>`, `<%@ taglib %>`)
4. Remove all scriptlets (`<% %>`) and expressions (`<%= %>`) - replace with EL
5. Convert `jsp:include` to `ui:include` for dynamic includes
6. Create template files using `ui:composition` and `ui:define` patterns
7. Update resource references to use `h:outputStylesheet` and `h:outputScript`
8. Convert custom JSP tag libraries to Facelets taglib descriptors (`.taglib.xml`)
9. Validate all XHTML files are valid XML (well-formed)
10. Update web.xml to configure Facelets as default view handler
