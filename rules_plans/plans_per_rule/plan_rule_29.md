# Rule 29: Component Library Migration

## Detection Patterns

```bash
# Find Trinidad component usage in JSP/XHTML files
grep -r "xmlns:tr=\|xmlns:trh=\|<tr:\|<trh:" --include="*.{jsp,xhtml,xml}"

# Find custom fs: tag usage from lib-trinidad-additional-tags
grep -r "xmlns:fs=\|<fs:severityMessageBox" --include="*.{jsp,xhtml}"

# Find Trinidad API imports in Java files
grep -r "org\.apache\.myfaces\.trinidad\|javax\.faces\.webapp\.UIComponentELTag" --include="*.java"

# Find Trinidad dependency in Maven POMs
grep -r "trinidad-api\|lib-trinidad-additional-tags" --include="pom.xml"
```

## Transformations

### 1. Standard Trinidad Component to MyFaces Core
**Pattern**: Replace Trinidad components (`tr:`) with Jakarta Faces equivalents
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`

**AFTER**:
```xml
<%@ taglib prefix="f" uri="jakarta.faces.core"%>
<%@ taglib prefix="h" uri="jakarta.faces.html"%>

<!-- Input components -->
<h:inputText id="username" value="#{bean.username}"
    maxlength="50" size="20" styleClass="input-field"/>

<h:inputSecret id="password" value="#{bean.password}"
    maxlength="50" size="20"/>

<h:inputTextarea id="comments" value="#{bean.comments}"
    rows="5" cols="30"/>

<!-- Command components -->
<h:commandButton id="submit" value="Submit"
    action="#{bean.submit}" styleClass="button"/>

<h:commandLink id="link" value="Click here"
    action="#{bean.action}"/>

<!-- Selection components -->
<h:selectOneMenu id="choice" value="#{bean.selection}">
    <f:selectItems value="#{bean.items}"/>
</h:selectOneMenu>

<h:selectManyCheckbox id="options" value="#{bean.selections}"
    layout="pageDirection">
    <f:selectItems value="#{bean.options}"/>
</h:selectManyCheckbox>
```

### 2. Trinidad Form to Standard Jakarta Faces Form
**Pattern**: `<tr:form>` → `<h:form>`, handle file upload attribute changes
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`

**AFTER**:
```xml
<!-- Standard form -->
<h:form id="globalForm">
    <h:inputText id="field" value="#{bean.data}"/>
    <h:commandButton id="submit" value="Submit" action="#{bean.submit}"/>
</h:form>

<!-- Form with file upload -->
<h:form id="uploadForm" enctype="multipart/form-data">
    <h:inputFile id="file" value="#{bean.uploadedFile}"/>
    <h:commandButton id="upload" value="Upload" action="#{bean.upload}"/>
</h:form>
```

### 3. Trinidad Layout Components to PrimeFaces
**Pattern**: Replace Trinidad layout components with PrimeFaces equivalents
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/login/login.jsp:10-48`

**AFTER**:
```xml
<%@ taglib prefix="p" uri="jakarta.faces.primefaces"%>

<!-- Document wrapper -->
<h:head>
    <title>#{ssms_msg['application.branding.name']}</title>
    <h:outputStylesheet library="css" name="application.css"/>
</h:head>
<h:body styleClass="ks_body">
    <!-- Content -->
</h:body>

<!-- Panel layouts -->
<p:panel id="mainPanel" header="#{msg.title}">
    <h:panelGrid columns="2" styleClass="form-grid">
        <h:outputLabel for="firstName" value="First Name:"/>
        <h:inputText id="firstName" value="#{bean.firstName}"/>

        <h:outputLabel for="lastName" value="Last Name:"/>
        <h:inputText id="lastName" value="#{bean.lastName}"/>
    </h:panelGrid>
</p:panel>

<!-- Navigation -->
<p:menubar>
    <p:menuitem value="Home" url="/home" icon="pi pi-home"/>
    <p:menuitem value="Users" url="/users" icon="pi pi-users"/>
</p:menubar>

<!-- Status indicator -->
<p:ajaxStatus id="ajaxStatus" styleClass="ajax-status">
    <f:facet name="start">
        <p:graphicImage library="images" name="loading.gif"/>
    </f:facet>
</p:ajaxStatus>
```

### 4. Migrate Custom SeverityMessageBox Component
**Pattern**: Migrate `fs:severityMessageBox` to PrimeFaces `p:messages` with custom styling
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/src/de/flexsecure/myfaces/trinidad/taglib/tags/SeverityMessageBox.java:32-33`

**AFTER**:
```xml
<!-- Replace custom Trinidad tag -->
<!-- OLD: <fs:severityMessageBox severity="info" color="blue" escape="false"/> -->

<!-- With PrimeFaces messages component -->
<p:messages id="messages" severity="info" closable="true" escape="false">
    <p:effect type="bounce" event="load" delay="0"/>
</p:messages>

<style>
    .ui-messages-info {
        color: blue;
    }
</style>
```

**AFTER** (Java - if custom logic needed):
```java
package com.kobil.ssms.kernel.presentation.jsf.util;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class MessageHelper {

    public static void addMessage(String severity, String summary, String detail) {
        FacesMessage.Severity level = getSeverityLevel(severity);
        FacesMessage message = new FacesMessage(level, summary, detail);
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    private static FacesMessage.Severity getSeverityLevel(String severity) {
        if ("fatal".equalsIgnoreCase(severity)) {
            return FacesMessage.SEVERITY_FATAL;
        } else if ("error".equalsIgnoreCase(severity)) {
            return FacesMessage.SEVERITY_ERROR;
        } else if ("warn".equalsIgnoreCase(severity)) {
            return FacesMessage.SEVERITY_WARN;
        } else {
            return FacesMessage.SEVERITY_INFO;
        }
    }
}
```

### 5. Integrate Custom Components into Codebase
**Pattern**: Move custom component classes from jar to application codebase
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/src/`

**AFTER**:
```
# Directory structure after integration
kernel/kernel-mgt/src/main/java/com/kobil/ssms/kernel/presentation/jsf/components/
├── MessageBoxComponent.java
├── MessageBoxRenderer.java
└── util/
    └── MessageHelper.java

kernel/kernel-mgt/src/main/resources/META-INF/
├── faces-config.xml (updated with new component definitions)
└── resources/
    └── components/
        └── messageBox.xhtml (composite component)
```

**AFTER** (faces-config.xml):
```xml
<?xml version="1.0" encoding="UTF-8"?>
<faces-config xmlns="https://jakarta.ee/xml/ns/jakartaee"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee
    https://jakarta.ee/xml/ns/jakartaee/web-facesconfig_4_0.xsd"
    version="4.0">

    <component>
        <component-type>com.kobil.ssms.MessageBox</component-type>
        <component-class>com.kobil.ssms.kernel.presentation.jsf.components.MessageBoxComponent</component-class>
    </component>

    <render-kit>
        <renderer>
            <component-family>jakarta.faces.Output</component-family>
            <renderer-type>com.kobil.ssms.MessageBoxRenderer</renderer-type>
            <renderer-class>com.kobil.ssms.kernel.presentation.jsf.components.MessageBoxRenderer</renderer-class>
        </renderer>
    </render-kit>
</faces-config>
```

### 6. Update Java API Imports
**Pattern**: Replace Trinidad API imports with Jakarta Faces equivalents
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/src/de/flexsecure/myfaces/trinidad/taglib/tags/SeverityMessageBox.java:21-24`

**AFTER**:
```java
// Remove Trinidad-specific imports
import jakarta.faces.application.FacesMessage;
import jakarta.faces.application.FacesMessage.Severity;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.context.FacesContext;
import jakarta.faces.render.Renderer;

// For custom components (if migrating from UIComponentELTag)
public class MessageBoxComponent extends UIComponentBase {

    @Override
    public String getFamily() {
        return "jakarta.faces.Output";
    }

    // Component implementation
}
```

### 7. Remove Trinidad Dependencies from Maven POMs
**Pattern**: Remove `trinidad-api` and `lib-trinidad-additional-tags` dependencies
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/pom.xml:14-17`

**AFTER**:
```xml
<dependencies>
    <!-- Replace Trinidad with Jakarta Faces and PrimeFaces -->
    <dependency>
        <groupId>jakarta.faces</groupId>
        <artifactId>jakarta.faces-api</artifactId>
        <version>4.0.1</version>
        <scope>provided</scope>
    </dependency>

    <dependency>
        <groupId>org.primefaces</groupId>
        <artifactId>primefaces</artifactId>
        <version>13.0.0</version>
        <classifier>jakarta</classifier>
    </dependency>

    <!-- Remove these:
    <dependency>
        <groupId>org.apache.myfaces.trinidad</groupId>
        <artifactId>trinidad-api</artifactId>
    </dependency>
    <dependency>
        <groupId>com.kobil.ssms</groupId>
        <artifactId>lib-trinidad-additional-tags</artifactId>
    </dependency>
    -->
</dependencies>
```

### 8. Update Namespace Declarations in JSP/XHTML
**Pattern**: Replace Trinidad namespaces with Jakarta Faces and PrimeFaces
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/login/login.jsp:2-7`

**AFTER**:
```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="jakarta.faces.core"%>
<%@ taglib prefix="h" uri="jakarta.faces.html"%>
<%@ taglib prefix="p" uri="jakarta.faces.primefaces"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!-- Remove these:
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>
-->
```

## Documentation

- Apache MyFaces Trinidad Documentation: https://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/
- Trinidad to JSF Component Mapping: http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html
- PrimeFaces Documentation: https://www.primefaces.org/documentation/
- Jakarta Faces Specification: https://jakarta.ee/specifications/faces/4.0/

## Actions

1. **Map Trinidad components**: Inventory all `<tr:*>` and `<trh:*>` tags in JSP/XHTML files and create mapping to Jakarta Faces or PrimeFaces equivalents
2. **Extract custom components**: Copy source files from `lib-trinidad-additional-tags/src/` to `kernel/kernel-mgt/src/main/java/com/kobil/ssms/kernel/presentation/jsf/components/`
3. **Update component implementations**: Replace `UIComponentELTag` with `UIComponentBase`, update imports to Jakarta Faces APIs
4. **Migrate view files**: Replace Trinidad components in JSP/XHTML files with PrimeFaces or standard Jakarta Faces components, update namespace declarations
5. **Update faces-config.xml**: Migrate component and renderer definitions to Jakarta Faces 4.0 schema
6. **Remove dependencies**: Delete `lib-trinidad-additional-tags` module, remove Trinidad dependencies from POMs
7. **Test and validate**: Verify all pages render correctly, custom components work as expected, no runtime errors
