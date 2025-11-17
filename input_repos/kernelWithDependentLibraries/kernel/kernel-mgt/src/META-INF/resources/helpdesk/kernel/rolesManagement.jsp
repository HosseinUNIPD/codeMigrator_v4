<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_kernelRoles" rendered="#{userSession.roleViewPermission}">
	<div class="mainPageHeader">
		
		<div class="header_container_left">
			<tr:panelHeader text="#{ssms_msg['view.roleView.title']}">
			</tr:panelHeader>
			<div>
				<table cellpadding="0" cellspacing="0" border="0">
					<tr>
						<td>
						    <p class="filter_P">
						        <tr:outputText value="#{ssms_msg['view.roleView.label.roleFilter']}">
							    </tr:outputText>
							</p>
							<tr:inputText id="selectedRoleName"
								value="#{roleManagementBean.selectedRoleName}"
								styleClass="device_inputTable"
								partialTriggers="doRemoveFilters doAdvancedSearch"
								maximumLength="64"
								columns="33"
								onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_ssms:index_certroles:content_kernelRoles:doSearch', event, 1);}return true;">
							</tr:inputText>
						</td>
						<td valign="bottom" class="filter_buttons">
							<tr:commandLink
								id="doSearch"
								shortDesc="#{ssms_msg['view.roleView.button.searchRole.description']}"
								action="#{roleManagementBean.addDefaultFilterWithReload}"
								partialSubmit="true" >
								<tr:image source="/pictures/icons/24/view.png"
									styleClass="img_border" />
							</tr:commandLink>
						</td>
						<td valign="bottom">
						    <tr:commandLink id="doRemoveFilters"
								shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
								action="#{roleManagementBean.removeFilters}"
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
								useWindow="true" partialSubmit="true"
								windowWidth="690" windowHeight="250"
								launchListener="#{roleManagementBean.launchListener_launchAdvancedSearch}"
								returnListener="#{roleManagementBean.returnListener_saveAdvancedFilters}">
							</tr:commandLink>
						</td>
					</tr>
				</table>
			</div>
		</div>
	</div>
	
	<div class="clear_both"></div>
	<%-- action buttons are in table head are with surifx 1 and in footer with 2. Action Icons have no surfix --%>
	<tr:panelGroupLayout id="messages" binding="#{roleManagementBean.messageDisplay}" partialTriggers="doSearch doRemoveFilters rolesTable:doAddRoles1 rolesTable:doAddRoles2 rolesTable:doRemoveRoles1 rolesTable:doRemoveRoles2  rolesTable:doActivateRoles1 rolesTable:doActivateRoles2 rolesTable:doDeactivateRoles1 rolesTable:doDeactivateRoles2">
	    <fs:severityMessageBox color="#cc0000" severity="error" escape="false" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" escape="false" />
	    <div class="clear_both"></div>
	
	    <fs:severityMessageBox color="blue" severity="info" escape="false" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>
	
	<tr:table id="rolesTable" rows="#{pagerBean.pageSize}"
		binding="#{roleManagementBean.dataTable}"
		value="#{roleManagementBean.roles}" var="role"
		rowBandingInterval="1" rowSelection="multiple"
		partialTriggers="::doSearch ::doRemoveFilters doAddRole1 doAddRole2 doRemoveRoles1 doRemoveRoles2 doActivateRoles1 doActivateRoles2 doDeactivateRoles1 doDeactivateRoles2 doRenameRole"
		emptyText="#{ssms_msg['view.roleView.table.emptyText']}"  >
	
		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">
			
				<input type="checkbox" id="checkboxSelectAll"
			        onmousedown="_uixt_index_ssms_index_certroles_content_kernelRoles_rolesTable.multiSelect(!this.checked);return false;" />
				<tr:outputText value="#{ssms_msg['component.table.text.all']}"  />
				<div class="check_positioner">
				
					<table>
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddRoles1"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.add.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.add.description']}"
											partialSubmit="true" action="#{ roleManagementBean.action_openEditRolesDialog }"
											useWindow="true" windowWidth="700" windowHeight="260"
											rendered="#{userSession.roleManagePermission}"
											returnListener="#{ roleManagementBean.action_returnEditRolesDialog }">
											<tr:setActionListener from="1" to="#{editRolesBean.editMode}" />
									</tr:commandButton>
									<tr:commandButton id="doRemoveRoles1"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.remove.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.remove.description']}"
											partialSubmit="true" 
											action="#{roleManagementBean.action_removeRole}"
											useWindow="false"
											rendered="#{userSession.roleManagePermission}">
									</tr:commandButton>
									<tr:commandButton id="doActivateRoles1"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.activate.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.activate.description']}"
											partialSubmit="true" 
											action="#{roleManagementBean.action_activateRole}"
											useWindow="false"
											rendered="#{userSession.roleManagePermission}">
									</tr:commandButton>
									<tr:commandButton id="doDeactivateRoles1"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.deactivate.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.deactivate.description']}"
											partialSubmit="true" 
											action="#{roleManagementBean.action_deactivateRole}"
											useWindow="false"
											rendered="#{userSession.roleManagePermission}">
									</tr:commandButton>
								</tr:panelButtonBar>
							</td>
						</tr>
					</table>
	
				</div>
			</tr:panelHorizontalLayout>
		</f:facet>
	
		<tr:column width="20" align="center">
			<!-- if no action for this application, then display a transparent picture (for IE) -->
			<tr:image
 				source="#{(empty roleManagementBean.results[role.id]) ? ssms_msg['application.icon.none'] : ssms_msg[roleManagementBean.results[role.id].path]}"
 				shortDesc="#{(empty roleManagementBean.results[role.id]) ? '' : kernelUtilBean.resolveArguments(ssms_msg[roleManagementBean.results[role.id].comment], roleManagementBean.results[role.id].args)}">
 			</tr:image>
 		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.roleView.table.col.header.rolename']}"
								action="#{pagerBean.setSortingName('role')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleManagementBean.sortBy == 'role'}" source="#{roleManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{role.role}"/>
		</tr:column>

		<tr:column inlineStyle="text-align:center !important;">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.roleView.table.col.header.accessToAllUsers']}"
								action="#{pagerBean.setSortingName('accessToAllUsers')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleManagementBean.sortBy == 'accessToAllUsers'}" source="#{roleManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:image source="/pictures/icons/ok.png"
					  rendered="#{role.accessToAllUsers}"
					  shortDesc="#{ssms_msg['view.roleView.role.accessToAllUsers.description']}" />
			<tr:image source="/pictures/icons/nok.png"
					  rendered="#{not role.accessToAllUsers}"
					  shortDesc="#{ssms_msg['view.roleView.role.noAccessToAllUsers.description']}" />
		</tr:column>

		<tr:column inlineStyle="text-align:center !important; width:85px !important;">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.roleView.table.col.header.active']}"
								action="#{pagerBean.setSortingName('active')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleManagementBean.sortBy == 'active'}" source="#{roleManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:image source="/pictures/icons/ok.png"
					  rendered="#{role.active}"
					  shortDesc="#{ssms_msg['view.roleView.role.active.description']}" />
			<tr:image source="/pictures/icons/nok.png"
					  rendered="#{not role.active}"
					  shortDesc="#{ssms_msg['view.roleView.role.inactive.description']}" />
		</tr:column>

		<tr:column inlineStyle="text-align:center !important; width:85px !important;">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.roleView.table.col.header.systemRole']}"
								action="#{pagerBean.setSortingName('systemRole')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleManagementBean.sortBy == 'systemRole'}" source="#{roleManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:image source="/pictures/icons/ok.png"
					  rendered="#{role.systemRole}"
					  shortDesc="#{ssms_msg['view.roleView.role.systemRole.description']}" />
			<tr:image source="/pictures/icons/nok.png"
					  rendered="#{not role.systemRole}"
					  shortDesc="#{ssms_msg['view.roleView.role.noSystemRole.description']}" />
		</tr:column>

		<tr:column
			headerText="#{ssms_msg['view.roleView.table.col.header.actions']}" inlineStyle="width:85px !important;">
			<tr:panelHorizontalLayout>
			
				<tr:commandLink id="doRenameRole"
						shortDesc="#{ssms_msg['view.roleView.button.editRoles.rename.description']}"
						partialSubmit="true" action="#{ roleManagementBean.action_openEditRolesDialog }"
						useWindow="true" windowWidth="700" windowHeight="260"
					    rendered="#{userSession.roleManagePermission}"
					    disabled="#{role.systemRole}"
					    returnListener="#{roleManagementBean.returnListener_renameRole}">
						<tr:setActionListener from="2" to="#{editRolesBean.editMode}" />				    
						<tr:setActionListener from="#{role}" to="#{editRolesBean.selectedRole}" />
						<tr:image source="/pictures/icons/16/gear_edit.png" styleClass="img_border_mleft" rendered="#{not role.systemRole}" />
						<tr:image source="/pictures/icons/16/gear_edit_disabled.png" styleClass="img_border_mleft" rendered="#{role.systemRole}"
							shortDesc="#{ssms_msg['view.roleView.button.editRoles.rename.notpossible.description']}"/>
				</tr:commandLink>
			</tr:panelHorizontalLayout>
		</tr:column>
	
		<f:facet name="footer">
	       	<tr:panelHorizontalLayout valign="middle">
				<input type="checkbox" id="checkboxSelectAll2"
				    onmousedown="_uixt_index_ssms_index_certroles_content_kernelRoles_rolesTable.multiSelect(!this.checked);return false;" />
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />
	
				<div class="check_positioner">
	
					<table>
						<tr>
							<td>
							<tr:panelButtonBar>
									<tr:commandButton id="doAddRoles2"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.add.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.add.description']}"
											partialSubmit="true" action="#{ roleManagementBean.action_openEditRolesDialog }"
											useWindow="true" windowWidth="700" windowHeight="260"
											rendered="#{userSession.roleManagePermission}"
											returnListener="#{ roleManagementBean.action_returnEditRolesDialog }">
											<tr:setActionListener from="1" to="#{editRolesBean.editMode}" />
									</tr:commandButton>
									<tr:commandButton id="doRemoveRoles2"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.remove.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.remove.description']}"
											partialSubmit="true" 
											action="#{roleManagementBean.action_removeRole}"
											useWindow="false"
											rendered="#{userSession.roleManagePermission}">
									</tr:commandButton>
									<tr:commandButton id="doActivateRoles2"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.activate.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.activate.description']}"
											partialSubmit="true" 
											action="#{roleManagementBean.action_activateRole}"
											useWindow="false"
											rendered="#{userSession.roleManagePermission}">
									</tr:commandButton>
									<tr:commandButton id="doDeactivateRoles2"
											styleClass="ks_button_large"
											text="#{ssms_msg['view.roleView.button.deactivate.text']}"
											shortDesc="#{ssms_msg['view.roleView.button.deactivate.description']}"
											partialSubmit="true" 
											action="#{roleManagementBean.action_deactivateRole}"
											useWindow="false"
											rendered="#{userSession.roleManagePermission}">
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
			<tr:panelGroupLayout partialTriggers="doSearch doRemoveFilters"	binding="#{roleManagementBean.filterGroup}" rendered="#{not empty roleManagementBean.filterLogicConnectorText}">
	
				<ul class="filterList" >
					<li>
				    	<tr:outputText value="#{roleManagementBean.filterLogicConnectorText}" styleClass="filter_output"/>
					</li>
				</ul>
	
				<tr:iterator value="#{roleManagementBean.filters}" var="filter">
					<ul class="filterList">
						<li>
							<tr:outputText value="#{ssms_msg['ssms.usedfilters.description']} " styleClass="filter_output_font" />
							<tr:outputText
								value="#{ssms_msg[filter.columnInfoID]} #{ssms_msg[filter.condition]} #{not empty filter.label ? filter.label : filter.value}"
								styleClass="filter_output_value" />
						</li>
					</ul>
				</tr:iterator>
			</tr:panelGroupLayout>
		</div>
	</div>

</f:subview>
	