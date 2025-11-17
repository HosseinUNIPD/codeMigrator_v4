<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_portalServices" rendered="#{userSession.portalServicesViewPermission}">

<f:loadBundle basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt" var="msgMgt" />

<div class="mainPageHeader">
		<div class="header_container_left">
			<tr:panelHeader text="PortalServices" />
		</div>	
	</div>

	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{portalServicesBean.messageDisplay}" partialTriggers="portalServicesTable:doAddPortal portalServicesTable:doDeletePortal">
		<fs:severityMessageBox color="#cc0000" severity="error" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#FF8000" severity="warn" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="blue" severity="info" />
		<div class="clear_both"></div>
	</tr:panelGroupLayout>
	
	<tr:table id="portalServicesTable" 
		rows="#{userSession.rowsPerPage}"
		binding="#{portalServicesBean.dataTable}" value="#{portalServicesBean.portals}" var="portals"
		rowBandingInterval="1" rowSelection="multiple"
		partialTriggers="doAddPortal doDeletePortal"
		>

		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">
			
				<input type="checkbox" id="checkboxSelectAll"
			        onmousedown="_uixt_index_ssms_content_portalServices_portalServicesTable.multiSelect(!this.checked);return false;" />

				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />

				<div class="check_positioner">

					<table>
						<tr>
							<td><tr:panelButtonBar>
									
									<tr:commandButton id="doReload" styleClass="ks_button_medium"
									    shortDesc="#{msgMgt['view.portalServices.table.button.reloadPortal.description']}" 
									    text="#{msgMgt['application.text.reload']}"
										rendered="#{userSession.portalServicesManagePermission}"
										action="#{portalServicesBean.action_reload}" >
									</tr:commandButton>
							
									<tr:commandButton id="doAddPortal" styleClass="ks_button"
										shortDesc="#{msgMgt['view.portalServices.table.button.addPortal.description']}"
										text="#{msgMgt['view.portalServices.table.button.addPortal.text']}"
										rendered="#{userSession.portalServicesManagePermission}" action="#{portalServicesBean.action_addPortal}" partialSubmit="true" >
									</tr:commandButton>

									<tr:commandButton id="doDeletePortal" styleClass="ks_button"
									    shortDesc="#{msgMgt['view.portalServices.table.button.deletePortal.description']}"
										text="#{msgMgt['view.portalServices.table.button.deletePortal.text']}"
										rendered="#{userSession.portalServicesManagePermission}" action="#{portalServicesBean.action_removePortal}"
										partialSubmit="true" >
									</tr:commandButton>

								</tr:panelButtonBar></td>
						</tr>
					</table>

				</div>
			</tr:panelHorizontalLayout>
		</f:facet>

		<tr:column headerText="#{msgMgt['view.portalServices.table.col.header.portalId']}" sortable="true" sortProperty="portalId">
			<tr:inputText columns="32" id="doPortalId" value="#{portals.portalId}"	>
			</tr:inputText>
		</tr:column>
		<tr:column headerText="#{msgMgt['view.portalServices.table.col.header.sharedSecret']}" sortable="false" >
			<tr:inputText columns="32" id="doSharedSecret" value="#{portals.sharedSecret}"
				rendered="#{userSession.portalServicesManagePermission}" >
			</tr:inputText>

		</tr:column>
		<tr:column headerText="#{msgMgt['view.portalServices.table.col.header.comments']}" sortable="false" >
			<tr:inputText columns="100" id="doComments" value="#{portals.comments}" >
			</tr:inputText>

		</tr:column>

	</tr:table>
	
	<jsp:include page="rowsPerPage.jsp" />
	
	<p />
	
	<tr:commandButton id="doSave" styleClass="ks_button_medium" text="#{msgMgt['application.text.save']}"
	    shortDesc="#{msgMgt['view.portalServices.table.button.savePortal.description']}"
		rendered="#{userSession.portalServicesManagePermission}"
		action="#{portalServicesBean.action_save}" >
	</tr:commandButton>
	

</f:subview>