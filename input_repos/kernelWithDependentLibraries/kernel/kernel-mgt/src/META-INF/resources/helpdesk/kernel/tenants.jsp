<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_tenants" rendered="#{userSession.tenantsViewPermission}">
<div class="mainPageHeader">
	
	<div class="header_container_left">
		<tr:panelHeader text="#{ssmsNavigationBean.title}">
		</tr:panelHeader>
		<div>
			<table cellpadding="0" cellspacing="0" border="0">
				<tr>
					<td>
					    <p class="filter_P">
					        <tr:outputText value="#{ssms_msg['view.tenants.label.tenantsFilter']}">
						    </tr:outputText>
						</p>
						<tr:inputText id="selectedTenant"
							value="#{kernelTenantBean.selectedTenant}"
							styleClass="device_inputTable"
							partialTriggers="doRemoveFilters doAdvancedSearch"
							maximumLength="64"
							columns="33"
							onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_ssms:content_tenants:doSearch', event, 1);}return true;">
						</tr:inputText>
					</td>
					<td valign="bottom" class="filter_buttons">
						<tr:commandLink
							id="doSearch"
							shortDesc="#{ssms_msg['view.tenants.button.searchTenant.description']}"
							action="#{kernelTenantBean.addDefaultFilterWithReload}"
							partialSubmit="true" >
							<tr:image source="/pictures/icons/24/view.png"
								styleClass="img_border" />
						</tr:commandLink>
					</td>
					<td valign="bottom">
					    <tr:commandLink id="doRemoveFilters"
							shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
							action="#{kernelTenantBean.removeFilters}"
							partialSubmit="true" >
							<tr:image source="/pictures/icons/24/view_delete.png"
								styleClass="img_border" />
					    </tr:commandLink>
					</td>
				</tr>
				<tr>
					<td class="right_black">
						<tr:commandLink id="doAdvancedSearch"
							text="#{ssms_msg['dialog.advancedSearch.link']}"
							action="dialog:advancedSearch"
							useWindow="true" partialSubmit="true" windowWidth="700" windowHeight="250"
							launchListener="#{kernelTenantBean.launchListener_launchAdvancedSearch}"
							returnListener="#{kernelTenantBean.returnListener_saveAdvancedFilters}">
						</tr:commandLink>
					</td>
				</tr>
			</table>
		</div>
	</div>
</div>



	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{kernelTenantBean.messageDisplay}" partialTriggers="doSearch
        doRemoveFilters tenantTable:doRemoveTenant1 tenantTable:doRemoveTenant2 tenantTable:doAddTenant1
        tenantTable:doAddTenant2 tenantTable:doRoleAccessAuth1 tenantTable:doRoleAccessAuth2 
        tenantTable:doActivateTenant1 tenantTable:doActivateTenant2 tenantTable:doDeactivateTenant1 tenantTable:doDeactivateTenant2">
	    <fs:severityMessageBox color="#cc0000" severity="error" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" escape="false" />
	    <div class="clear_both"></div>

	    <fs:severityMessageBox color="blue" severity="info" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>

	<tr:table id="tenantTable" rows="#{pagerBean.pageSize}"
		binding="#{kernelTenantBean.dataTable}"
		value="#{kernelTenantBean.tenants}" var="tenantDto"
		rowBandingInterval="1" rowSelection="multiple"
		partialTriggers="::doSearch ::doRemoveFilters doRemoveTenant1 doRemoveTenant2 doAddTenant1 doAddTenant2
		    doRoleAccessAuth1 doRoleAccessAuth2 doActivateTenant1 doActivateTenant2 doDeactivateTenant1 doDeactivateTenant2"
		emptyText="#{ssms_msg['view.tenants.table.emptyText']}"  >

		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">

				<input type="checkbox" id="checkboxSelectAll"
			        onmousedown="_uixt_index_ssms_content_tenants_tenantTable.multiSelect(!this.checked);return false;" />
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />
				<div class="check_positioner">

					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddTenant1" styleClass="ks_button"
										text="#{ssms_msg['view.tenants.button.add.tenant.text']}"
										rendered="#{userSession.tenantManagePermission}"
										action="#{kernelTenantBean.addInTenantDialog}"
										partialSubmit="true"
										useWindow="true" windowHeight="600" windowWidth="600"
										returnListener="#{kernelTenantBean.returnListener_addTenant}">
									</tr:commandButton>

									<tr:commandButton id="doActivateTenant1" styleClass="ks_button"
										text="#{ssms_msg['view.tenants.button.activate.tenant.text']}"
										rendered="#{userSession.tenantManagePermission}"
										action="#{kernelTenantDeletionBean.action_activateTenant}"
										partialSubmit="true"
										useWindow="true" windowHeight="300" windowWidth="500"
										returnListener="#{kernelTenantDeletionBean.returnListener_activateTenant}">

										<tr:setActionListener
											from="#{ssms_msg['dialog.tenantActivationConfirmation.text']}"
											to="#{pageFlowScope.confirmationMessage}" />

										<tr:setActionListener
											from="#{kernelTenantBean.dataTable}"
											to="#{kernelTenantDeletionBean.dataTable}" />
									</tr:commandButton>
									
									<tr:commandButton id="doDeactivateTenant1" styleClass="ks_button"
										text="#{ssms_msg['view.tenants.button.deactivate.tenant.text']}"
										rendered="#{userSession.tenantManagePermission}"
										action="#{kernelTenantDeletionBean.action_deactivateTenant}"
										partialSubmit="true"
										useWindow="true" windowHeight="300" windowWidth="500"
										returnListener="#{kernelTenantDeletionBean.returnListener_deactivateTenant}">

										<tr:setActionListener
											from="#{ssms_msg['dialog.tenantDeactivationConfirmation.text']}"
											to="#{pageFlowScope.confirmationMessage}" />

										<tr:setActionListener
											from="#{kernelTenantBean.dataTable}"
											to="#{kernelTenantDeletionBean.dataTable}" />

									</tr:commandButton>

									<tr:commandLink actionListener="#{kernelTenantBean.fillTenantStatistics('*')}"
											shortDesc="#{ssms_msg['view.tenant.table.button.infoTenant.description']}"
											partialSubmit="true" action="dialog:infoTenantDialog"
											useWindow="true" windowWidth="600" windowHeight="500"
											rendered="#{userSession.operatorManagePermission}">
										<tr:image source="/pictures/icons/16/information.png" 
											shortDesc="#{ssms_msg['view.nodeManagement.button.showSystemProperties.description']}"
											styleClass="img_border_mleft"  />
									</tr:commandLink>	
								</tr:panelButtonBar>

							</td>
						</tr>
					</table>

				</div>
			</tr:panelHorizontalLayout>
		</f:facet>

		<tr:column width="20" align="center">

			<c:set var="tenant" value="#{tenantDto.kernelTenant}" />
            <c:set var="comment" value="#{(empty kernelTenantBean.results[tenantDto.kernelTenant.id]) ? '' : kernelUtilBean.resolveArguments(ssms_msg[kernelTenantBean.results[tenantDto.kernelTenant.id].comment], kernelTenantBean.results[tenantDto.kernelTenant.id].args)}" />
            <c:set var="linebreakCheck" value="#{kernelUtilBean.contains(comment, '<br>')}" />
            <c:set var="tenantIdGUI" value="#{kernelUtilBean.tenantIdGUI(tenantDto.kernelTenant)}" />

            <!-- if no action for this application, then display a transparent picture (for IE) -->
            <tr:image
                source="#{(empty kernelTenantBean.results[tenant.id]) ? ssms_msg['application.icon.none'] : ssms_msg[kernelTenantBean.results[tenant.id].path]}"
                shortDesc="#{comment}"
                rendered="#{not linebreakCheck}">
            </tr:image>

            <!-- in case the message contains linebreak, display it differently -->
            <tr:panelPopup
                icon="#{(empty kernelTenantBean.results[tenant.id]) ? ssms_msg['application.icon.none'] : ssms_msg[kernelTenantBean.results[tenant.id].path]}"
                position="relative" styleClass="infoPopup"
                shortDesc="#{ssms_msg['application.text.clickForDetails']}"
                rendered="#{linebreakCheck}">
                <tr:outputFormatted value="#{comment}" styleClass="infoPopup" />
            </tr:panelPopup>
			
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.tenants.table.id']}"
								action="#{pagerBean.setSortingName('id')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelTenantBean.sortBy == 'id'}" source="#{kernelTenantBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{tenant.id}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.tenants.table.tenantLoginId']}"
								action="#{pagerBean.setSortingName('tenantId')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelTenantBean.sortBy == 'tenantId'}" source="#{kernelTenantBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{tenantIdGUI}"/>
		</tr:column>
		
		<tr:column
			headerText="#{ssms_msg['view.tenants.table.status']}">
			<tr:outputText value="#{tenantDto.statusGUI}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.tenants.table.shared']}"
								action="#{pagerBean.setSortingName('shared')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelTenantBean.sortBy == 'shared'}" source="#{kernelTenantBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{tenant.shared}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.tenants.table.defaultTenant']}"
								action="#{pagerBean.setSortingName('defaultTenant')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelTenantBean.sortBy == 'defaultTenant'}" source="#{kernelTenantBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{tenant.defaultTenant}"/>
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.actions']}">
			<tr:panelHorizontalLayout>
				<tr:commandLink id="infoTenant" actionListener="#{kernelTenantBean.fillTenantStatistics(tenant.tenantId)}"
						shortDesc="#{ssms_msg['view.tenant.table.button.infoTenant.description']}"
						partialSubmit="true" action="dialog:infoTenantDialog"
						useWindow="true" windowWidth="600" windowHeight="500"
						rendered="#{userSession.operatorManagePermission}">
					<tr:image source="/pictures/icons/16/information.png" 
						shortDesc="#{ssms_msg['view.tenant.table.button.infoTenant.description']}"
						styleClass="img_border_mleft"  />
				</tr:commandLink>	
				<tr:commandLink id="editTenant" actionListener="#{kernelTenantBean.fillTenantToEdit(tenant)}"
								shortDesc="#{ssms_msg['dialog.tenant.edit.input.header']}"
								partialSubmit="true" action="dialog:tenantDialog"
								useWindow="true" windowWidth="600" windowHeight="600"
								rendered="#{userSession.operatorManagePermission}"
								returnListener="#{kernelTenantBean.returnListener_addTenant}">
					<tr:setActionListener from="EDIT" to="#{kernelTenantBean.mode}" />
					<tr:image source="/pictures/icons/16/notebook_edit.png" styleClass="img_border" shortDesc="#{ssms_msg['dialog.tenant.edit.input.header']}"/>
				</tr:commandLink>
				<tr:commandLink id="downloadCert"
								shortDesc="#{ssms_msg['dialog.serverSSLCert.button.download.description']}"
								rendered="#{userSession.ssmsOperatorCertDownloadPermission}">
					<tr:image source="/pictures/icons/16/certificate_down.png" styleClass="img_border_mleft" shortDesc="#{ssms_msg['dialog.serverSSLCert.button.download.description']}"/>
					<tr:setActionListener from="#{tenant}" to="#{kernelTenantBean.selectedTenantForExport}" />
                    <tr:fileDownloadActionListener
                            method="#{kernelTenantBean.exportTenantSuperAdminCertificate}" />
				</tr:commandLink>
			</tr:panelHorizontalLayout>

		</tr:column>	

		<f:facet name="footer">
        	<tr:panelHorizontalLayout valign="middle">
				<input type="checkbox" id="checkboxSelectAll2"
				    onmousedown="_uixt_index_ssms_content_tenants_tenantTable.multiSelect(!this.checked);return false;" />
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />

				<div class="check_positioner">

					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddTenant2" styleClass="ks_button"
										text="#{ssms_msg['view.tenants.button.add.tenant.text']}"
										rendered="#{userSession.tenantManagePermission}"
										action="#{kernelTenantBean.action_prepareTenantDialog}"
										partialSubmit="true"
										useWindow="true" windowHeight="600" windowWidth="600"
										returnListener="#{kernelTenantBean.returnListener_addTenant}">
									</tr:commandButton>

 									<tr:commandButton id="doActivateTenant2" styleClass="ks_button"
 										text="#{ssms_msg['view.tenants.button.activate.tenant.text']}"
 										rendered="#{userSession.tenantManagePermission}"
 										action="#{kernelTenantDeletionBean.action_activateTenant}"
 										partialSubmit="true"
 										useWindow="true" windowHeight="300" windowWidth="500"
 										returnListener="#{kernelTenantDeletionBean.returnListener_activateTenant}">

 										<tr:setActionListener
 											from="#{ssms_msg['dialog.tenantActivationConfirmation.text']}"
 											to="#{pageFlowScope.confirmationMessage}" />

 										<tr:setActionListener
 											from="#{kernelTenantBean.dataTable}"
 											to="#{kernelTenantDeletionBean.dataTable}" />

 									</tr:commandButton>

									<tr:commandButton id="doDeactivateTenant2" styleClass="ks_button"
										text="#{ssms_msg['view.tenants.button.deactivate.tenant.text']}"
										rendered="#{userSession.tenantManagePermission}"
										action="#{kernelTenantDeletionBean.action_deactivateTenant}"
										partialSubmit="true"
										useWindow="true" windowHeight="300" windowWidth="500"
										returnListener="#{kernelTenantDeletionBean.returnListener_deactivateTenant}">

										<tr:setActionListener
												from="#{ssms_msg['dialog.tenantDeactivationConfirmation.text']}"
												to="#{pageFlowScope.confirmationMessage}" />

										<tr:setActionListener
												from="#{kernelTenantBean.dataTable}"
												to="#{kernelTenantDeletionBean.dataTable}" />

									</tr:commandButton>
									
								</tr:panelButtonBar>
							</td>
						</tr>
					</table>

				</div>
			</tr:panelHorizontalLayout>
		</f:facet>
	</tr:table>

	<tr:panelGroupLayout binding="#{pagerBean.pagerData}" partialTriggers="test">
		<jsp:include page="pager.jsp"/>
	</tr:panelGroupLayout>

	<div class="clear_both"></div>

	<div class="message_footer2">

		<div class="remove_filters">
			<tr:panelGroupLayout partialTriggers="doSearch doRemoveFilters"
				binding="#{kernelTenantBean.filterGroup}">

				<ul class="filterList">
					<li><tr:outputText value="#{kernelTenantBean.filterLogicConnectorText}" styleClass="filter_output" /></li>
				</ul>

				<tr:iterator value="#{kernelTenantBean.filters}" var="filter">
					<ul class="filterList">
						<li><tr:outputText value="#{ssms_msg['ssms.usedfilters.description']} " styleClass="filter_output_font" />
							<tr:outputText value="#{ssms_msg[filter.columnInfoID]} #{ssms_msg[filter.condition]} #{not empty filter.label ? filter.label : filter.value}"
								styleClass="filter_output_value"
							/></li>
					</ul>
				</tr:iterator>
			</tr:panelGroupLayout>
		</div>
	</div>

</f:subview>
	