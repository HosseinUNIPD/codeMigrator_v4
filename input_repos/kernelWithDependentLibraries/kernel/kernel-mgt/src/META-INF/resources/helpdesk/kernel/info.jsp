<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>

<f:subview id="content_nodeManagement" rendered="#{userSession.systemInfoPermission}">

	<div class="mainPageHeader">
		
		<tr:panelHeader text="#{ssmsNavigationBean.title}">
		<br />
		</tr:panelHeader>
	</div>
	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{infoBean.messageDisplay}">
		<fs:severityMessageBox color="#cc0000" severity="error" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#FF8000" severity="warn" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="blue" severity="info" />
		<div class="clear_both"></div>
	</tr:panelGroupLayout>
	
	<tr:panelButtonBar>
		<tr:commandButton id="diagnostics" styleClass="ks_button_medium"
			text="#{ssms_msg['view.info.button.createDiagnostics.text']}"
			shortDesc="#{ssms_msg['view.info.button.createDiagnostics.description']}"
			action="dialog:diagnosticsDialog"
			launchListener="#{infoBean.launchListener_diagnostics}"
			returnListener="#{infoBean.returnListener_diagnostics}"
			useWindow="true" windowWidth="600" windowHeight="300" >
			
			<tr:setActionListener
				from="#{ssms_msg['view.info.dialog.diagnostics.header']}"
				to="#{pageFlowScope.confirmationMessage}" />
			
		</tr:commandButton>		
     </tr:panelButtonBar>
     
     <p></p>

	<tr:table id="nodeManagementTable" rows="#{userSession.rowsPerPage}" value="#{infoBean.nodes}" var="node" varStatus="nodeManagementStatus"
		rowBandingInterval="1"
		emptyText="#{ssms_msg['view.nodeManagement.table.emptyText']}">

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.nodeId']}" 
			sortable="true" sortProperty="data.ssmsNode.nodeID">
				<tr:outputText value="#{node.data.ssmsNode.nodeID}" />
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.nodeType']}"
			sortable="true" sortProperty="data.ssmsNode.nodeType">
			<tr:outputText value="#{node.data.ssmsNode.nodeType}" />
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.state']}"
			sortable="true" sortProperty="state">
			<tr:outputText value="#{node.state}" />
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.info.node.ssms.version']}">
			<tr:outputText value="#{node.data.ssmsVersion}" />
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.internalUrl']}">
			<tr:outputText value="#{node.data.ssmsNode.internalUrl}" />
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.externalUrl']}">
			<tr:outputText value="#{node.data.ssmsNode.externalUrl}" />
		</tr:column>
		
		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.modules']}">

			<tr:table id="moduleStatusTable" 
					  value="#{node.data.modulesInformation}" 
					  var="module" 
					  varStatus="moduleStatusTableStatus"
					  rowBandingInterval="1"
					  emptyText="#{ssms_msg['view.nodeManagement.table.noModuleInformationAvailable']}"
					  width="100%">
			
				<tr:column headerText="#{ssms_msg['view.nodeManagement.table.moduleName']}">
					<tr:outputText value="#{module.moduleManifest.name}" />
				</tr:column>

				<tr:column headerText="#{ssms_msg['view.nodeManagement.table.version']}">
					<tr:outputText value="#{module.deployedModuleVersion}" />
				</tr:column>

				<tr:column headerText="#{ssms_msg['view.nodeManagement.table.status']}">
					<tr:outputText rendered="#{module.started}" value="#{ssms_msg['view.nodeManagement.table.active']}" />
					<tr:outputText rendered="#{not module.started}" value="#{ssms_msg['view.nodeManagement.table.inactive']}" />
				</tr:column>
				
				<tr:column headerText="#{ssms_msg['view.nodeManagement.table.actions']}">
				<tr:panelPopup position="relative" xoffset="-400" yoffset="-100" height="500" width="500">
				<f:facet name="trigger">
					<tr:image source="/pictures/icons/24/information.png" 
						shortDesc="#{ssms_msg['view.nodeManagement.button.showSystemProperties.description']}"
						styleClass="img_border_mleft"  />
				</f:facet>
				<div>
					<p class="conf_text">
						<tr:outputText value=" Module Information" />
					</p>
					<tr:table id="systemPropTable" 
						  value="#{module.modulePropertiesTextExcludeDeployedModuleVersion}" 
						  var="prop" 
						  rowBandingInterval="1" rows="50"
						  emptyText="#{ssms_msg['view.nodeManagement.table.nosystemprop']}"
						  width="100%">
				
					<tr:column headerText="Name">
						<tr:outputText value="#{prop.name}" />
					</tr:column>
	
					<tr:column headerText="Value">
						<tr:outputText value="#{prop.value}" />
					</tr:column>
	
				</tr:table>
			</div>
			</tr:panelPopup>
		</tr:column>
				
				
				
				
				
			</tr:table>
			
		</tr:column>
		
		
	</tr:table>
	
	<jsp:include page="rowsPerPage.jsp" />

	<tr:spacer height="50" />

	<tr:panelHeader text="#{ssms_msg['view.info.database.info']}" />
	<table cellpadding="0" cellspacing="0" border="0" class="infotable">
		<tr>
			<td class="infotable_td"><h:outputFormat escape="false" value="#{ssms_msg['view.info.database.type']}:" /></td>
			<td class="infotable_td2"><b> <h:outputFormat escape="false"
						value="#{infoBean.persistentInformation.databaseType}"
					/>
			</b></td>
		</tr>
		<tr>
			<td class="infotable_td"><h:outputFormat escape="false" value="#{ssms_msg['view.info.database.schemaversion']}:" />
			</td>
			<td class="infotable_td2"><b> <h:outputFormat escape="false"
						value="#{infoBean.persistentInformation.schemaVersions}"
					/>
			</b></td>
		</tr>
	</table>

	

</f:subview>
