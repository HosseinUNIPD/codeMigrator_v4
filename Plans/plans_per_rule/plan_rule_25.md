# Rule 25: JSF Framework Modernization

## Detection Patterns
```bash
# Find Trinidad namespace declarations and component usage
grep -r "xmlns:tr=\|xmlns:trh=\|<tr:\|<trh:" --include="*.{jsp,xhtml,xml}"

# Find Trinidad dependencies
grep -r "trinidad-api\|trinidad-impl\|myfaces.trinidad" --include="pom.xml"

# Find Trinidad Java imports
grep -r "import org.apache.myfaces.trinidad" --include="*.java"
```

## Transformations

### 1. XML Namespace Updates
**Pattern**: `xmlns:tr="http://myfaces.apache.org/trinidad"` → Jakarta Faces namespaces
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:4-5`
**AFTER**:
```xml
<%@ taglib prefix="f"   uri="jakarta.faces.core"%>
<%@ taglib prefix="h"   uri="jakarta.faces.html"%>
<%@ taglib prefix="c"   uri="jakarta.tags.core"%>
```

### 2. Basic Input Components
**Pattern**: `<tr:inputText>` → `<h:inputText>`
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad with integrated label/message -->
<tr:inputText label="Name:" value="#{bean.name}" maximumLength="64" columns="33"/>

<!-- MyFaces Core equivalent -->
<h:panelGroup styleClass="form-group">
    <h:outputLabel for="nameInput" value="Name:" styleClass="control-label"/>
    <h:inputText id="nameInput" value="#{bean.name}"
                 maxlength="64" size="33" styleClass="form-control"/>
    <h:message for="nameInput" styleClass="help-block"/>
</h:panelGroup>
```

### 3. Command Components
**Pattern**: `<tr:commandButton>`, `<tr:commandLink>` → `<h:commandButton>`, `<h:commandLink>`
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad commandButton -->
<tr:commandButton id="doAddUser"
                  text="#{msg['button.add']}"
                  shortDesc="#{msg['button.add.desc']}"
                  action="#{bean.addUser}"
                  partialSubmit="true"/>

<!-- MyFaces Core equivalent -->
<h:commandButton id="doAddUser"
                 value="#{msg['button.add']}"
                 title="#{msg['button.add.desc']}"
                 action="#{bean.addUser}">
    <f:ajax execute="@form" render="@form"/>
</h:commandButton>
```

### 4. Table Component Migration
**Pattern**: `<tr:table>` → `<h:dataTable>` with PrimeFaces `<p:dataTable>` recommended
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad table with pagination/selection -->
<tr:table id="userTable"
          rows="#{pagerBean.pageSize}"
          value="#{bean.users}"
          var="user"
          rowSelection="multiple"
          emptyText="#{msg['table.empty']}">
    <tr:column>
        <f:facet name="header">
            <tr:commandLink text="#{msg['table.uid']}"/>
        </f:facet>
        <tr:outputText value="#{user.uid}"/>
    </tr:column>
</tr:table>

<!-- MyFaces Core with PrimeFaces -->
<p:dataTable id="userTable"
             rows="#{pagerBean.pageSize}"
             value="#{bean.users}"
             var="user"
             paginator="true"
             selection="#{bean.selectedUsers}"
             emptyMessage="#{msg['table.empty']}"
             rowKey="#{user.uid}">
    <p:column sortBy="#{user.uid}" headerText="#{msg['table.uid']}">
        <h:outputText value="#{user.uid}"/>
    </p:column>
</p:dataTable>
```

### 5. Layout Components
**Pattern**: `<tr:panelHeader>`, `<tr:panelGroupLayout>`, `<tr:panelHorizontalLayout>` → Standard HTML/CSS
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:23-24`
**AFTER**:
```xml
<!-- Trinidad layout -->
<tr:panelHeader text="#{navigationBean.title}">
</tr:panelHeader>
<tr:panelHorizontalLayout valign="middle">
    <tr:panelButtonBar>
        <tr:commandButton text="Add"/>
    </tr:panelButtonBar>
</tr:panelHorizontalLayout>

<!-- MyFaces Core equivalent -->
<div class="panel panel-default">
    <div class="panel-heading">
        <h:outputText value="#{navigationBean.title}"/>
    </div>
</div>
<div class="button-bar">
    <h:commandButton value="Add" styleClass="btn btn-primary"/>
</div>
```

### 6. Popup and Dialog Components
**Pattern**: `<tr:panelPopup>`, `useWindow="true"` → JavaScript modal or PrimeFaces dialog
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:171-177`
**AFTER**:
```xml
<!-- Trinidad popup -->
<tr:panelPopup icon="#{msg['icon.path']}"
               position="relative"
               shortDesc="#{msg['text.details']}">
    <tr:outputFormatted value="#{comment}"/>
</tr:panelPopup>

<!-- PrimeFaces dialog -->
<p:commandButton value="Show Details"
                 type="button"
                 onclick="PF('detailsDlg').show()"/>
<p:dialog id="detailsDlg"
          widgetVar="detailsDlg"
          modal="true">
    <h:outputText value="#{comment}" escape="false"/>
</p:dialog>
```

### 7. Action Listener Components
**Pattern**: `<tr:setActionListener>` → `<f:setPropertyActionListener>`
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:129-135`
**AFTER**:
```xml
<!-- Trinidad action listener -->
<tr:commandButton action="#{bean.removeUser}">
    <tr:setActionListener from="#{msg['dialog.text']}"
                          to="#{pageFlowScope.confirmationMessage}"/>
    <tr:setActionListener from="#{bean.dataTable}"
                          to="#{deletionBean.dataTable}"/>
</tr:commandButton>

<!-- JSF Core equivalent -->
<h:commandButton action="#{bean.removeUser}">
    <f:setPropertyActionListener target="#{pageFlowScope.confirmationMessage}"
                                  value="#{msg['dialog.text']}"/>
    <f:setPropertyActionListener target="#{deletionBean.dataTable}"
                                  value="#{bean.dataTable}"/>
</h:commandButton>
```

### 8. Attribute Name Changes
**Pattern**: Trinidad-specific attributes → Standard JSF attributes
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad attributes -->
text → value
shortDesc → title
inlineStyle → style
maximumLength → maxlength
columns → size
destination → value (for links)
secret="true" → type="password"

<!-- Example transformation -->
<tr:inputText value="#{bean.user}"
              shortDesc="Enter username"
              maximumLength="64"
              columns="33"/>

<h:inputText value="#{bean.user}"
             title="Enter username"
             maxlength="64"
             size="33"/>
```

### 9. Form Component Updates
**Pattern**: `<tr:form>` → `<h:form>`
**Source**: `http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html`
**AFTER**:
```xml
<!-- Trinidad form with file upload -->
<tr:form usesUpload="true">
    <!-- form content -->
</tr:form>

<!-- JSF Core equivalent -->
<h:form enctype="multipart/form-data">
    <!-- form content -->
</h:form>
```

### 10. Maven Dependencies
**Pattern**: `org.apache.myfaces.trinidad:trinidad-api` → Modern MyFaces + PrimeFaces
**Source**: `input_repos/kernelWithDependentLibraries/lib-trinidad-additional-tags/pom.xml:14-21`
**AFTER**:
```xml
<!-- Remove Trinidad dependencies -->
<dependencies>
    <!-- Add Jakarta Faces implementation -->
    <dependency>
        <groupId>org.apache.myfaces.core</groupId>
        <artifactId>myfaces-api</artifactId>
        <version>4.0.1</version>
    </dependency>
    <dependency>
        <groupId>org.apache.myfaces.core</groupId>
        <artifactId>myfaces-impl</artifactId>
        <version>4.0.1</version>
    </dependency>

    <!-- Add PrimeFaces for advanced components -->
    <dependency>
        <groupId>org.primefaces</groupId>
        <artifactId>primefaces</artifactId>
        <version>13.0.0</version>
        <classifier>jakarta</classifier>
    </dependency>
</dependencies>
```

### 11. Partial Rendering Updates
**Pattern**: `partialTriggers`, `partialSubmit` → `<f:ajax>`
**Source**: `input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/helpdesk/kernel/users.jsp:36-47`
**AFTER**:
```xml
<!-- Trinidad partial triggers -->
<tr:inputText id="selectedUser"
              partialTriggers="doRemoveFilters doAdvancedSearch"/>
<tr:commandLink id="doSearch"
                action="#{bean.search}"
                partialSubmit="true"/>

<!-- JSF Core with Ajax -->
<h:inputText id="selectedUser">
    <f:ajax event="change" render="selectedUser"/>
</h:inputText>
<h:commandLink id="doSearch"
               action="#{bean.search}">
    <f:ajax execute="@form" render="@form"/>
</h:commandLink>
```

## Documentation
- Apache MyFaces Core: https://myfaces.apache.org/
- Jakarta Faces 4.0 Specification: https://jakarta.ee/specifications/faces/4.0/
- MyFaces Migration Guide: https://myfaces.apache.org/wiki/core/user-guide/migration-guide.html
- Trinidad Tag Conversion: http://svn.apache.org/repos/asf/myfaces/site/publish/trinidad/spec-diff.html
- PrimeFaces Documentation: https://www.primefaces.org/documentation/

## Actions
1. Update Maven dependencies: Remove Trinidad, add MyFaces Core 4.0+ and PrimeFaces
2. Update XML namespaces in JSP/XHTML files from javax to jakarta
3. Convert Trinidad component tags to standard JSF equivalents
4. Replace Trinidad-specific attributes with JSF standard attributes
5. Migrate `<tr:table>` to `<p:dataTable>` for pagination/sorting features
6. Convert `partialTriggers`/`partialSubmit` to `<f:ajax>` tags
7. Replace `<tr:setActionListener>` with `<f:setPropertyActionListener>`
8. Update Trinidad dialog/popup windows to PrimeFaces `<p:dialog>` components
9. Refactor integrated label/message layouts to explicit JSF component structures
10. Test all forms, tables, and AJAX interactions for functional equivalence
