<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>

<f:subview id="content_rolePermissions"
	rendered="#{userSession.rolePermissionViewPermission}">

	<div class="mainPageHeader">
		<div class="header_container_left">
			<tr:panelHeader
				text="#{ssms_msg['application.menu.rolePermissionView']}" />
		</div>
	</div>

	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages"
		binding="#{rolePermissionBean.messageDisplay}" partialTriggers="rolePermissionTable:doReset1 rolePermissionTable:doReset2">
		<fs:severityMessageBox color="#cc0000" severity="error" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#FF8000" severity="warn" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="blue" severity="info" />
		<div class="clear_both"></div>
	</tr:panelGroupLayout>


	<tr:spacer height="20px" />

	<tr:outputText value="#{ssms_msg['view.rolePermissions.module']}" />

	<%-- doing it with onchange was implemented because of ticket 32763-issue3 --%>
	<tr:selectOneChoice simple="true" id="selectedModule"
 		value="#{rolePermissionBean.selectedModuleId}"
 		partialTriggers="rolePermissionTable:doReset1 rolePermissionTable:doReset2 ::changeModule"
 		styleClass="selectedModule"
 		valueChangeListener="#{rolePermissionBean.valueChangeListener_selectedModule}"
 		disabled="#{rolePermissionBean.changedData}" onchange="TrPage._autoSubmit('globalForm', 'index_ssms:index_certroles:content_rolePermissions:changeModule', event, 1); return true;">
 		<tr:forEach items="#{rolePermissionBean.availableModules}" var="module">
 			<f:selectItem itemLabel="#{module.label.toUpperCase()}" itemValue="#{module.value}" />
 		</tr:forEach>
 	</tr:selectOneChoice>

	<tr:spacer height="20px" />
	
	<tr:table id="rolePermissionTable" rows="#{userSession.rowsPerPage}"
		binding="#{rolePermissionBean.dataTable}"
		value="#{rolePermissionBean.permissionsOfModule}" var="permissionName"
		rowBandingInterval="1"
		partialTriggers="::selectedModule ::save ::changeModule doReset1 doReset2"
		emptyText="#{ssms_msg['view.rolePermissions.role.emptyText']}">

		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">
				<table>
					<tr>
						<td><tr:panelButtonBar>
								<tr:commandButton id="doReset1" styleClass="ks_button"
									shortDesc="#{ssms_msg['view.rolePermissions.role.permission.table.button.reset.description']}"
									text="#{ssms_msg['view.rolePermissions.role.permission.table.button.reset.text']}"
 									rendered="#{userSession.rolePermissionManagePermission}"
									action="#{rolePermissionBean.action_revert}"
									partialSubmit="true">
								</tr:commandButton>
							</tr:panelButtonBar>
						</td>
					</tr>
				</table>
			</tr:panelHorizontalLayout>
		</f:facet>

		<tr:column
			headerText="#{ssms_msg['view.rolePermissions.role.permission']}"
			id="permission" noWrap="true">
			<tr:outputText value="#{permissionName}" />
		</tr:column>
		
		<tr:column
			headerText="#{ssms_msg['view.rolePermissions.role.permission.desc']}"
			id="permissionDesc" noWrap="false">
			<tr:outputText value="#{rolePermissionBean.getPermissionDescription(permissionName)}" />
		</tr:column>
		<tr:forEach var="rolePermission"
			items="#{rolePermissionBean.getRolesPermission(permissionName)}">
			<tr:column headerText="#{rolePermission.role.role}" align="center" id="rolePermissionColumn" inlineStyle="min-width:80px;"
			 	rendered="#{ not empty rolePermission }" > <%-- why the rolePermission is null whenever a role is deactivated or deleted after this view has been called before deletion or deactivation of the role --%>
				<tr:selectBooleanCheckbox id="rolePermissionCheckbox"
					value="#{rolePermission.assigned}" 
					disabled="#{not userSession.rolePermissionManagePermission }"
					/>
			</tr:column>
		</tr:forEach>

		<f:facet name="footer">
			<tr:panelHorizontalLayout valign="middle">
				<table>
					<tr>
						<td><tr:panelButtonBar>
								<tr:commandButton id="doReset2" styleClass="ks_button"
									shortDesc="#{ssms_msg['view.rolePermissions.role.permission.table.button.reset.description']}"
									text="#{ssms_msg['view.rolePermissions.role.permission.table.button.reset.text']}"
									rendered="#{userSession.rolePermissionManagePermission}"
									action="#{rolePermissionBean.action_revert}"
									partialSubmit="true">
								</tr:commandButton>
							</tr:panelButtonBar>
						</td>
					</tr>
				</table>
			</tr:panelHorizontalLayout>
		</f:facet>
	</tr:table>
	
	<jsp:include page="rowsPerPage.jsp" />

	<p>
		<tr:commandButton id="save" styleClass="ks_button_medium"
			text="#{ssms_msg['application.text.save']}"
			shortDesc="#{ssms_msg['view.rolePermissions.save.description']}"
 			rendered="#{userSession.rolePermissionManagePermission}"
			action="#{rolePermissionBean.action_save}">
		</tr:commandButton>
		<tr:commandButton id="changeModule" inlineStyle="visibility:hidden; display:none;"
			action="#{rolePermissionBean.action_changeModule}">
		</tr:commandButton>		
	<p />

	<tr:panelGroupLayout>
		<br />
		<fieldset style="width: 500px">
	  		<legend>Import</legend>
		
			<table id="fileHandlingTable">
				<tr>
					<td align="left"><input type="text" id="fileName" class="file_input_textbox" /></td>
					<td align="left">
					
						<div class="file_input_div" >
							<tr:image source="#{ssms_msg['application.icon.button.searchFile']}" />
							<tr:inputFile label="" value="#{rolePermissionBean.rolePermissionsFile}" styleClass="file_input_hidden"
								onchange="javascript: document.getElementById('fileName').value = this.value"
								shortDesc="#{ssms_msg['view.rolePermissions.fileHandling.button.selectFile.description']}" />
						</div>
					</td>
					<td align="left">
						<tr:commandButton id="doUploadFile" styleClass="ks_button_medium"
								disabled="#{not userSession.rolePermissionManagePermission }"
								text="#{ssms_msg['view.rolePermissions.fileHandling.button.upload.text']}"
								shortDesc="#{ssms_msg['view.rolePermissions.fileHandling.button.upload.description']}"
								partialSubmit="false" 
								useWindow="true" windowHeight="#{rolePermissionBean.importConfirmationDialogHeight}" windowWidth="800"
								action="#{rolePermissionBean.action_uploadPermissionFile}"
								returnListener="#{rolePermissionBean.returnListener_uploadPermissionFile}">
						</tr:commandButton>
					</td>
				</tr>
			</table>
		</fieldset>
		<br />
		<fieldset style="width: 180px">
			<legend>Export</legend>
			<tr:commandButton id="doDownloadFile" styleClass="ks_button_medium"
				rendered="#{userSession.rolePermissionViewPermission}"
				text="#{ssms_msg['view.rolePermissions.fileHandling.button.download.text']}"
				shortDesc="#{ssms_msg['view.rolePermissions.fileHandling.button.download.description']}"
				action="#{rolePermissionBean.action_downloadPermissionFile}" >
			</tr:commandButton>
		</fieldset>
	</tr:panelGroupLayout>
</f:subview>
