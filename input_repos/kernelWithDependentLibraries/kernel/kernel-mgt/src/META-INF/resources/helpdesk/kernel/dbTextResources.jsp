<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>

<f:subview id="content_dbTextResource" rendered="#{userSession.dbTextResourcesViewPermission}">

	<div class="mainPageHeader">
		<div class="header_container_left">
			<tr:panelHeader text="#{textresource_msg['application.menu.dbtextresources.view']}" />
		</div>	
	</div>

	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{dbTextResourceBeanKernel.messageDisplay}"
		partialTriggers="selectedLanguage dbTextResourcesTable:doAddKey1 dbTextResourcesTable:doAddKey2 dbTextResourcesTable:doDeleteKey1 dbTextResourcesTable:doDeleteKey2 dbTextResourcesTable:doResetValue dbTextResourcesTable:doChangeValue dbTextResourcesTable:doUndo1 dbTextResourcesTable:doUndo2 dbTextResourcesTable:doUndoAll1 dbTextResourcesTable:doUndoAll2 dbTextResourcesTable:doDeleteValue fileHandlingTable:doUploadFile fileHandlingTable:doDownloadFile">
		<fs:severityMessageBox color="#cc0000" severity="error" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#FF8000" severity="warn" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="blue" severity="info" />
		<div class="clear_both"></div>
	</tr:panelGroupLayout>


	<tr:spacer height="20px" />

	<tr:outputText value="#{textresource_msg['view.dbTextResource.select.language.label']}" />

	<tr:panelGroupLayout binding="#{dbTextResourceBeanKernel.bindDropdown}" partialTriggers="test">
		<tr:selectOneChoice simple="true" id="selectedLanguage" value="#{dbTextResourceBeanKernel.selectedLanguage}"
			styleClass="#{((dbTextResourceBeanKernel.changedLanguage || dbTextResourceBeanKernel.changedData) ? 'item-disabled' : 'selectedLanguage') }"
			autoSubmit="true"
			partialTriggers="doAddLanguage doDeleteLanguage dbTextResourcesTable:doAddKey1 dbTextResourcesTable:doAddKey2 dbTextResourcesTable:doDeleteKey1 dbTextResourcesTable:doDeleteKey2 dbTextResourcesTable:doResetValue dbTextResourcesTable:doChangeValue dbTextResourcesTable:doUndo1 dbTextResourcesTable:doUndo2 dbTextResourcesTable:doDeleteValue dbTextResourcesTable:doUndoAll1 dbTextResourcesTable:doUndoAll2"
			valueChangeListener="#{dbTextResourceBeanKernel.valueChangeListener_selectedLanguage}">
			<f:selectItem itemValue="#{dbTextResourceBeanKernel.defaultSelectedConstant}"
				itemLabel="#{textresource_msg['view.dbTextResource.select.language.default']}" />
			<tr:forEach items="#{dbTextResourceBeanKernel.recalcedAvailableLanguages}" var="lng">
				<f:selectItem itemLabel="#{lng}" itemValue="#{lng}" />
			</tr:forEach>
		</tr:selectOneChoice>
	</tr:panelGroupLayout>

	<p />

	<tr:panelGroupLayout binding="#{dbTextResourceBeanKernel.bindButton}" partialTriggers="test">
		<tr:commandButton id="doAddLanguage" styleClass="ks_button"
						  text="#{textresource_msg['view.dbTextResource.button.addLanguage']}" partialSubmit="true" useWindow="true" windowHeight="250"
						  windowWidth="400" action="dialog:dbTextAddLanguageDialog"
						  disabled="#{dbTextResourceBeanKernel.changedLanguage || dbTextResourceBeanKernel.changedData}"
						  returnListener="#{dbTextResourceBeanKernel.returnListener_addLanguage}" rendered="#{userSession.dbTextManagePermission}"/>
	</tr:panelGroupLayout>
	&nbsp;&nbsp;
	<tr:commandButton id="doDeleteLanguage" styleClass="ks_button"
		text="#{textresource_msg['view.dbTextResource.button.deleteLanguage']}" action="#{dbDeletionBeanKernel.action_removeLanguage}"
		returnListener="#{dbTextResourceBeanKernel.returnListener_removeLanguage}"
		rendered="#{userSession.dbTextManagePermission}" partialSubmit="true" useWindow="true" windowHeight="270"
		windowWidth="500">
		<tr:setActionListener from="#{textresource_msg['dialog.dbTextResource.DeletionLanguageConfirmation.text']}"
			to="#{pageFlowScope.confirmationMessage}"
		/>
	</tr:commandButton>
	<p />
   
	<tr:table id="dbTextResourcesTable" rows="#{userSession.rowsPerPage}"
		binding="#{dbTextResourceBeanKernel.dataTable}" value="#{dbTextResourceBeanKernel.textResourceValues}" var="textResources"
		rowBandingInterval="1" rowSelection="multiple"
		partialTriggers="::selectedLanguage doAddKey1 doAddKey2 doDeleteKey1 doDeleteKey2 doResetValue doChangeValue doUndo1 doUndo2 doDeleteValue doUndoAll1 doUndoAll2 ::doUploadFile"
		emptyText="#{textresource_msg['view.dbTextResource.table.emptyText']}">

		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'asm'}">
					<input type="checkbox" id="checkboxSelectAll"
						onmousedown="_uixt_index_asm_index_ssms_content_dbTextResource_dbTextResourcesTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'fcm'}">
					<input type="checkbox" id="checkboxSelectAll"
						onmousedown="_uixt_index_fcm_index_ssms_content_dbTextResource_dbTextResourcesTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'secovid'}">
					<input type="checkbox" id="checkboxSelectAll"
						onmousedown="_uixt_index_secovid_index_ssms_content_dbTextResource_dbTextResourcesTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>					
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />
				<div class="check_positioner">

					<table>
						<tr>
							<td><tr:panelButtonBar>
									<tr:commandButton id="doAddKey1" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.add.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.addKey.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="dialog:dbTextAddKeyDialog" partialSubmit="true"
										useWindow="true" windowHeight="350" windowWidth="1000"
										returnListener="#{dbTextResourceBeanKernel.returnListener_addTextResources}" >
									</tr:commandButton>

									<tr:commandButton id="doDeleteKey1" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.deleteKey.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.deleteKey.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="#{dbTextResourceBeanKernel.action_removeKeys}"
										partialSubmit="true" >
									</tr:commandButton>

									<tr:commandButton id="doUndo1" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.undo.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.undo.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="#{dbTextResourceBeanKernel.action_undoChanges}"
										partialSubmit="true" disabled="#{not dbTextResourceBeanKernel.changedData}">
									</tr:commandButton>

									<tr:commandButton id="doUndoAll1" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.undoAll.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.undoAll.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="#{dbTextResourceBeanKernel.action_undoAllChanges}"
										partialSubmit="true" disabled="#{not dbTextResourceBeanKernel.changedData}">
									</tr:commandButton>

								</tr:panelButtonBar></td>
						</tr>
					</table>

				</div>
			</tr:panelHorizontalLayout>
		</f:facet>

		<tr:column headerText="#{textresource_msg['view.dbTextResource.table.col.header.key']}" sortable="true" sortProperty="key">

			<tr:outputText value="#{textResources.key}"></tr:outputText>
		</tr:column>
		<tr:column headerText="#{textresource_msg['view.dbTextResource.table.col.header.value']}" sortable="true" sortProperty="value">
			<tr:inputText columns="180" id="doChangeValue" value="#{textResources.value}"
				valueChangeListener="#{dbTextResourceBeanKernel.valueChangeListener_valueChanged}" autoSubmit="true"
				rendered="#{userSession.dbTextManagePermission}" rows="3" wrap="soft" >
			</tr:inputText>

		</tr:column>
		<tr:column inlineStyle="text-align:center !important;"
			headerText="#{textresource_msg['view.dbTextResource.table.col.header.state']}" sortable="true" sortProperty="state"
			width="50" >
			<tr:image source="/pictures/icons/16/add.png" rendered="#{textResources.added}"
				shortDesc="#{textresource_msg['textResourceValue.added']}" />
			<tr:image source="/pictures/icons/16/notebook_edit.png" rendered="#{textResources.edited}"
				shortDesc="#{textresource_msg['textResourceValue.edited']}" />
			<tr:image source="/pictures/icons/16/delete.png" rendered="#{textResources.deleted}"
				shortDesc="#{textresource_msg['textResourceValue.deleted']}" />
		</tr:column>
		<tr:column inlineStyle="text-align:center !important;"
			headerText="#{textresource_msg['view.dbTextResource.table.col.header.actions']}" width="60" >
			<tr:panelHorizontalLayout>
				<tr:commandLink id="doDeleteValue" rendered="#{userSession.dbTextManagePermission}"
					shortDesc="#{textresource_msg['view.dbTextResource.table.action.delete.description']}"
					action="#{dbTextResourceBeanKernel.action_removeKey}" partialSubmit="true" useWindow="false" >
					<tr:setActionListener from="#{textResources}" to="#{dbTextResourceBeanKernel.selectedTextResource}" />
					<tr:image source="/pictures/icons/16/delete.png" styleClass="img_border_mleft" />
				</tr:commandLink>
				<tr:commandLink id="doResetValue" rendered="#{userSession.dbTextManagePermission}"
					shortDesc="#{textresource_msg['view.dbTextResource.table.action.reset.description']}"
					action="#{dbTextResourceBeanKernel.action_resetValue}" partialSubmit="true" useWindow="false" >
					<tr:setActionListener from="#{textResources}" to="#{dbTextResourceBeanKernel.selectedTextResource}" />
					<tr:image source="/pictures/icons/16/undo.png" styleClass="img_border_mleft" />
				</tr:commandLink>
			</tr:panelHorizontalLayout>
		</tr:column>

		<f:facet name="footer">
			<tr:panelHorizontalLayout valign="middle">
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'asm'}">
					<input type="checkbox" id="checkboxSelectAll2"
						onmousedown="_uixt_index_asm_index_ssms_content_dbTextResource_dbTextResourcesTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'fcm'}">
					<input type="checkbox" id="checkboxSelectAll2"
						onmousedown="_uixt_index_fcm_index_ssms_content_dbTextResource_dbTextResourcesTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'secovid'}">
					<input type="checkbox" id="checkboxSelectAll2"
						onmousedown="_uixt_index_secovid_index_ssms_content_dbTextResource_dbTextResourcesTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>				
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />

				<div class="check_positioner">

					<table>
						<tr>
							<td><tr:panelButtonBar>
									<tr:commandButton id="doAddKey2" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.add.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.addKey.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="dialog:dbTextAddKeyDialog" partialSubmit="true"
										useWindow="true" windowHeight="350" windowWidth="1000"
										returnListener="#{dbTextResourceBeanKernel.returnListener_addTextResources}" >
									</tr:commandButton>

									<tr:commandButton id="doDeleteKey2" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.deleteKey.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.deleteKey.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="#{dbTextResourceBeanKernel.action_removeKeys}"
										partialSubmit="true" >
									</tr:commandButton>

									<tr:commandButton id="doUndo2" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.undo.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.undo.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="#{dbTextResourceBeanKernel.action_undoChanges}"
										partialSubmit="true" disabled="#{not dbTextResourceBeanKernel.changedData}">
									</tr:commandButton>

									<tr:commandButton id="doUndoAll2" styleClass="ks_button"
										shortDesc="#{textresource_msg['view.dbTextResource.table.button.undoAll.description']}"
										text="#{textresource_msg['view.dbTextResource.table.button.undoAll.text']}"
										rendered="#{userSession.dbTextManagePermission}" action="#{dbTextResourceBeanKernel.action_undoAllChanges}"
										partialSubmit="true" disabled="#{not dbTextResourceBeanKernel.changedData}">
									</tr:commandButton>
								</tr:panelButtonBar></td>

						</tr>

					</table>

				</div>
			</tr:panelHorizontalLayout>
		</f:facet>

	</tr:table>

	<jsp:include page="rowsPerPage.jsp" />

	<p />
		
	<fieldset style="width: 500px">
  		<legend>Import</legend>
	
		<table id="fileHandlingTable">
			<tr>
				<td align="left"><input type="text" id="fileName" class="file_input_textbox" /></td>
				<td align="left">
				
					<div class="file_input_div" >
						<tr:image source="#{ssms_msg['application.icon.button.searchFile']}" />
						<tr:inputFile label="" value="#{dbTextResourceBeanKernel.propertiesFile}" styleClass="file_input_hidden"
							onchange="javascript: document.getElementById('fileName').value = this.value"
							shortDesc="#{textresource_msg['view.dbTextResource.fileHandling.button.selectFile.description']}" />
					</div>
				</td>
				<td align="left">
					<tr:commandButton id="doUploadFile" styleClass="ks_button_medium"
							text="#{textresource_msg['view.dbTextResource.fileHandling.button.upload.text']}"
							shortDesc="#{textresource_msg['view.dbTextResource.fileHandling.button.upload.description']}"
							partialSubmit="false" 
							action="#{dbTextResourceBeanKernel.action_uploadFile}">
					</tr:commandButton>
				</td>
			</tr>
		</table>
	</fieldset>
	<p>
	<tr:commandButton id="save" styleClass="ks_button_medium" text="#{textresource_msg['application.text.save']}"
		rendered="#{userSession.dbTextManagePermission}"
		shortDesc="#{textresource_msg['view.dbTextResource.fileHandling.button.save.description']}"
		action="#{dbTextResourceBeanKernel.action_save}" >
	</tr:commandButton>
	<p />
	<br />
	<fieldset style="width: 180px">
		<legend>Export</legend>
		<tr:commandButton id="doDownloadFile" styleClass="ks_button_medium"
			text="#{textresource_msg['view.dbTextResource.fileHandling.button.download.text']}"
			shortDesc="#{textresource_msg['view.dbTextResource.fileHandling.button.download.description']}"
			action="#{dbTextResourceBeanKernel.action_downloadFile}" >
		</tr:commandButton>
	</fieldset>	

</f:subview>
