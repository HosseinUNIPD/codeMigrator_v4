# Rule 27: Template System Modernization

## Detection Patterns
```bash
# Find JSP files using dynamic includes or Trinidad components
grep -r "<%@ page\|<%@ taglib\|<jsp:include\|<f:subview" --include="*.jsp"

# Find old Facelets namespace declarations
grep -r "xmlns:ui=\"http://java.sun.com/jsf/facelets\"\|xmlns:h=\"http://java.sun.com/jsf/html\"\|xmlns:f=\"http://java.sun.com/jsf/core\"" --include="*.{jsp,xhtml}"

# Find Trinidad component usage that needs migration
grep -r "tr:panelPage\|tr:commandNavigationItem\|tr:navigationPane" --include="*.jsp"
```

## Transformations

### 1. Namespace Declarations (Jakarta Migration)
**Pattern**: `javax.*/JSF` → `jakarta.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml:2-4`
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
```

### 2. Template Master File with ui:insert
**Pattern**: Replace dynamic JSP pages with Facelets template structure
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml`
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      lang="en">
<h:head>
    <title><ui:insert name="title">Default Title</ui:insert></title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <h:outputStylesheet library="css" name="bootstrap.min.css" />
    <h:outputStylesheet library="css" name="custom-theme.css" />
</h:head>
<h:body>
    <ui:insert name="header">
        <ui:include src="/includes/navbar.xhtml" />
    </ui:insert>
    <div class="page-wrapper">
        <header class="header"><ui:insert name="header"/></header>
        <main class="main-content"><ui:insert name="content"/></main>
        <footer class="footer"><ui:insert name="footer"/></footer>
    </div>
</h:body>
</html>
```

### 3. Client Pages using ui:composition with ui:define
**Pattern**: Convert JSP pages to composition-based Facelets
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/book.xhtml:1-14`
**AFTER**:
```xhtml
<ui:composition template="/includes/template.xhtml"
                xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:ui="jakarta.faces.facelets">

    <ui:define name="title">Page Title</ui:define>

    <ui:define name="content">
        <div class="container mt-4">
            <h:outputText value="Content Section" styleClass="display-5"/>
            <h:form>
                <h:inputText value='#{bean.property}'/>
                <h:commandButton action="#{bean.action}" value="Submit"/>
            </h:form>
        </div>
    </ui:define>
</ui:composition>
```

### 4. Reusable Component Includes with ui:component
**Pattern**: Replace `<f:subview>` and JSP fragments with `ui:component`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/navbar.xhtml:1-4`
**AFTER**:
```xhtml
<ui:component xmlns="http://www.w3.org/1999/xhtml"
              xmlns:ui="jakarta.faces.facelets"
              xmlns:h="jakarta.faces.html">
    <nav class="navbar navbar-expand-lg">
        <div class="container-fluid">
            <a class="navbar-brand" href="#">Brand</a>
            <div class="navbar-nav">
                <h:link outcome="nav_page1" value="Page 1" styleClass="nav-link"/>
                <h:link outcome="nav_page2" value="Page 2" styleClass="nav-link"/>
            </div>
        </div>
    </nav>
</ui:component>
```

### 5. Replace JSP Directives with Facelets DOCTYPE
**Pattern**: Remove `<%@ page %>` and `<%@ taglib %>` declarations
**Source**: https://docs.oracle.com/javaee/7/tutorial/jsf-facelets004.htm
**AFTER**:
```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:f="jakarta.faces.core">
<!-- No JSP directives needed -->
```

### 6. Replace Dynamic Includes with ui:include
**Pattern**: `<jsp:include page="..." />` → `<ui:include src="..." />`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/includes/template.xhtml:16`
**AFTER**:
```xhtml
<!-- Static compile-time include -->
<ui:include src="/includes/navbar.xhtml" />
<ui:include src="/includes/footer.xhtml" />
```

### 7. File Extension and Location
**Pattern**: Move from `.jsp` to `.xhtml` with proper resource location
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/META-INF/resources/`
**AFTER**:
```
src/main/resources/META-INF/resources/
├── includes/
│   ├── template.xhtml
│   ├── navbar.xhtml
│   └── footer.xhtml
├── index.xhtml
├── page1.xhtml
└── page2.xhtml
```

## Documentation
- Jakarta Faces Facelets Guide: https://jakarta.ee/specifications/faces/
- JSF Facelets Templating Tutorial: https://docs.oracle.com/javaee/7/tutorial/jsf-facelets004.htm
- Facelets Tag Reference: https://docs.oracle.com/javaee/7/javaserver-faces-2-2/vdldocs-facelets/ui/tld-summary.html

## Actions
1. Create master template file with `ui:insert` tags for header, content, footer sections
2. Convert all `.jsp` files to `.xhtml` with `ui:composition` wrapping
3. Update namespace declarations from `javax.*` to `jakarta.*`
4. Replace `<f:subview>` with `ui:component` for reusable fragments
5. Replace `<jsp:include>` with `<ui:include src="..."/>` for static includes
6. Move files to `src/main/resources/META-INF/resources/` structure
7. Update navigation rules in `faces-config.xml` to reference `.xhtml` extensions
8. Test IDE autocomplete and validation for all Facelets tags
