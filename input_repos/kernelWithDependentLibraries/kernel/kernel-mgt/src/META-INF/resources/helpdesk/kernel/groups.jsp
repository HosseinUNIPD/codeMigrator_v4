<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<f:subview id="content_kernelGroup">
	<div class="mainPageHeader">
		
		<div class="header_container_left">
			<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'kernel'}">
				<tr:panelHeader text="#{ssmsNavigationBean.title}" />
			</h:panelGroup>
			<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'asm'}">
				<tr:panelHeader text="#{asmNavigationBean.title}" />
			</h:panelGroup>
			<div>
				<table cellpadding="0" cellspacing="0" border="0">
					<tr>
						<td>
						    <p class="filter_P">
						        <tr:outputText value="#{ssms_msg['view.groups.label.userFilter']}">
							    </tr:outputText>
							</p>
							<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'kernel'}">
								<tr:inputText id="selectedGroupNameKernel"
									value="#{kernelGroupBean.selectedGroupName}"
									styleClass="device_inputTable"
									partialTriggers="doRemoveFilters doAdvancedSearch"
									maximumLength="64"
									columns="33"
									onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_ssms:content_kernelGroup:doSearch', event, 1);}return true;">
								</tr:inputText>
							</h:panelGroup>
							<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'asm'}">
								<tr:inputText id="selectedGroupNameAsm"
									value="#{kernelGroupBean.selectedGroupName}"
									styleClass="device_inputTable"
									partialTriggers="doRemoveFilters doAdvancedSearch"
									maximumLength="64"
									columns="33"
									onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_asm:content_kernelGroup:doSearch', event, 1);}return true;">
								</tr:inputText>
							</h:panelGroup>
						</td>
						<td valign="bottom" class="filter_buttons">
							<tr:commandLink
								id="doSearch"
								shortDesc="#{ssms_msg['view.groups.button.searchUser.description']}"
								action="#{kernelGroupBean.addDefaultFilterWithReload}"
								partialSubmit="true" >
								<tr:image source="/pictures/icons/24/view.png"
									styleClass="img_border" />
							</tr:commandLink>
						</td>
						<td valign="bottom">
						    <tr:commandLink id="doRemoveFilters"
								shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
								action="#{kernelGroupBean.removeFilters}"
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
								windowWidth="700" windowHeight="250"
								launchListener="#{kernelGroupBean.launchListener_launchAdvancedSearch}"
								returnListener="#{kernelGroupBean.returnListener_saveAdvancedFilters}">
							</tr:commandLink>
						</td>
					</tr>
				</table>
			</div>
		</div>
		
		<div class="middlebox">
			<tr:panelHorizontalLayout valign="middle">
				<tr:commandButton id="doAutoGrouping" styleClass="ks_button_large"
						text="#{ssms_msg['view.groups.button.autoGrouping.text']}"
						shortDesc="#{ssms_msg['view.groups.button.autoGrouping.description']}" partialSubmit="true"
						action="#{kernelGroupBean.action_autoGrouping}"
						rendered="#{userSession.autoGroupingPermission}"

						useWindow="true" windowHeight="100" windowWidth="500"
						returnListener="#{kernelGroupBean.returnListener_autoGrouping}">

						<tr:setActionListener
							from="#{ssms_msg['view.groups.button.autoGrouping.confirmation.text']}"
							to="#{pageFlowScope.confirmationMessage}" />
				</tr:commandButton>
			</tr:panelHorizontalLayout>
		</div>
	</div>

	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{kernelGroupBean.messageDisplay}" partialTriggers="doSearch doRemoveFilters kernelGroupTable:doRemoveGroup1 kernelGroupTable:doRemoveGroup2 kernelGroupTable:doAddGroup1 kernelGroupTable:doAddGroup2 doAutoGrouping doUploadFile">
	    <fs:severityMessageBox color="#cc0000" severity="error" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" />
	    <div class="clear_both"></div>

	    <fs:severityMessageBox color="blue" severity="info" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>
	
	<tr:table id="groupTableOnlyForViewing" rows="#{pagerBean.pageSize}"
		binding="#{kernelGroupBean.groupTableOnlyForViewing}"
		value="#{kernelGroupBean.groups}" var="groupDto"
		rowBandingInterval="1"
		rendered="#{not userSession.groupManagePermission}"
		partialTriggers="::doSearch ::doRemoveFilters"
		emptyText="#{ssms_msg['view.groups.table.emptyText']}"  >

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.groups.table.name']}"
								action="#{pagerBean.setSortingName('groupName')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelGroupBean.sortBy == 'groupName'}" source="#{kernelGroupBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{groupDto.group.groupName}"></tr:outputText>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.groups.table.autoGroup']}"
								action="#{pagerBean.setSortingName('autoGroup')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelGroupBean.sortBy == 'autoGroup'}" source="#{kernelGroupBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{groupDto.group.autoGroup}"></tr:outputText>
		</tr:column>
		
		<tr:column
			headerText="#{ssms_msg['view.groups.table.kernelUserGroups']}">
			<tr:outputText value="#{groupDto.noOfUsersInGroup}"></tr:outputText>
		</tr:column>
	</tr:table>

	<tr:table id="kernelGroupTable" rows="#{pagerBean.pageSize}"
		binding="#{kernelGroupBean.groupTable}"
		value="#{kernelGroupBean.groups}" var="groupDto"
		rowBandingInterval="1" rowSelection="multiple"
		rendered="#{userSession.groupManagePermission}"
		partialTriggers="::doSearch ::doRemoveFilters ::doAutoGrouping doRemoveGroup1 doRemoveGroup2 doAddGroup1 doAddGroup2 "
		emptyText="#{ssms_msg['view.groups.table.emptyText']}"  >
		
		<f:facet name="header">
        	<tr:panelHorizontalLayout valign="middle">
        		<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'kernel'}">
					<input type="checkbox" id="checkboxSelectAll"
					    onmousedown="_uixt_index_ssms_content_kernelGroup_kernelGroupTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'asm'}">
					<input type="checkbox" id="checkboxSelectAll"
					    onmousedown="_uixt_index_asm_content_kernelGroup_kernelGroupTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<tr:outputText value="#{ssms_msg['component.table.text.all']}"  />

				<div class="check_positioner">

					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddGroup1" styleClass="ks_button"
									    shortDesc="#{ssms_msg['view.groups.button.add.group.description']}"
										text="#{ssms_msg['view.groups.button.add.group.text']}"
										action="dialog:manageGroup"
										partialSubmit="true"
										useWindow="true" windowHeight="350" windowWidth="500"
										returnListener="#{kernelGroupBean.returnListener_addGroup}">
										
										<tr:setActionListener from="add" to="#{kernelGroupBean.mode}" />
										
										<tr:setActionListener from="" to="#{kernelGroupBean.selectedKernelGroup}" />
										
									</tr:commandButton>
									
									<tr:commandButton id="doRemoveGroup1" styleClass="ks_button"
									    shortDesc="#{ssms_msg['view.groups.button.remove.group.description']}" 
										text="#{ssms_msg['view.groups.button.remove.group.text']}"
										action="#{kernelGroupBean.action_removeGroup}"
										partialSubmit="true"
										useWindow="true" windowHeight="600" windowWidth="800"
										returnListener="#{kernelGroupBean.returnListener_removeGroup}">

										<tr:setActionListener
											from="#{ssms_msg['dialog.groupDeletionConfirmation.text']}"
											to="#{pageFlowScope.confirmationMessage}" />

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
				source="#{(empty kernelGroupBean.results[groupDto.group.groupId]) ? ssms_msg['application.icon.none'] : ssms_msg[kernelGroupBean.results[groupDto.group.groupId].path]}"
				shortDesc="#{(empty kernelGroupBean.results[groupDto.group.groupId]) ? '' : kernelUtilBean.resolveArguments(ssms_msg[kernelGroupBean.results[groupDto.group.groupId].comment], kernelGroupBean.results[groupDto.group.groupId].args)}">
			</tr:image>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.groups.table.name']}"
								action="#{pagerBean.setSortingName('groupName')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelGroupBean.sortBy == 'groupName'}" source="#{kernelGroupBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{groupDto.group.groupName}"></tr:outputText>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.groups.table.autoGroup']}"
								action="#{pagerBean.setSortingName('autoGroup')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelGroupBean.sortBy == 'autoGroup'}" source="#{kernelGroupBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{groupDto.group.autoGroup}"></tr:outputText>
		</tr:column>	
		
		<tr:column
			headerText="#{ssms_msg['view.groups.table.kernelUserGroups']}">
			<tr:outputText value="#{groupDto.noOfUsersInGroup}"></tr:outputText>
		</tr:column>	

		<tr:column
			headerText="#{ssms_msg['view.groups.table.actions']}" >
			<tr:panelHorizontalLayout>
			
				<tr:commandLink id="doEditGroup"
					shortDesc="#{ssms_msg['view.groups.table.button.edit.group.description']}"
					partialSubmit="true" useWindow="true" windowHeight="350" windowWidth="500"
					action="dialog:manageGroup"
					returnListener="#{kernelGroupBean.checkUpdate}">
					
					<tr:setActionListener from="edit" to="#{kernelGroupBean.mode}" />
					
					<tr:setActionListener from="#{groupDto.group}" to="#{kernelGroupBean.selectedKernelGroup}" />
					
					<tr:image source="/pictures/icons/16/gear_edit.png"
						styleClass="img_border_mleft" />

				</tr:commandLink>

			</tr:panelHorizontalLayout>
		</tr:column>

		<f:facet name="footer">
        	<tr:panelHorizontalLayout valign="middle">
        		<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'kernel'}">
					<input type="checkbox" id="checkboxSelectAll2"
					    onmousedown="_uixt_index_ssms_content_kernelGroup_kernelGroupTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<h:panelGroup rendered="#{sessionScope['selectedModule'] == 'asm'}">
					<input type="checkbox" id="checkboxSelectAll2"
					    onmousedown="_uixt_index_asm_content_kernelGroup_kernelGroupTable.multiSelect(!this.checked);return false;" />
				</h:panelGroup>
				<tr:outputText value="#{ssms_msg['component.table.text.all']}"  />

				<div class="check_positioner">

					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddGroup2" styleClass="ks_button"
									    shortDesc="#{ssms_msg['view.groups.button.add.group.description']}"
										text="#{ssms_msg['view.groups.button.add.group.text']}"
										action="dialog:manageGroup"
										partialSubmit="true"
										useWindow="true" windowHeight="350" windowWidth="500"
										returnListener="#{kernelGroupBean.returnListener_addGroup}">
										
										<tr:setActionListener from="add" to="#{kernelGroupBean.mode}" />
										
										<tr:setActionListener from="" to="#{kernelGroupBean.selectedKernelGroup}" />
										
									</tr:commandButton>
									
									<tr:commandButton id="doRemoveGroup2" styleClass="ks_button"
									    shortDesc="#{ssms_msg['view.groups.button.remove.group.description']}" 
										text="#{ssms_msg['view.groups.button.remove.group.text']}"
										action="#{kernelGroupBean.action_removeGroup}"
										partialSubmit="true"
										useWindow="true" windowHeight="600" windowWidth="800"
										returnListener="#{kernelGroupBean.returnListener_removeGroup}">

										<tr:setActionListener
											from="#{ssms_msg['dialog.groupDeletionConfirmation.text']}"
											to="#{pageFlowScope.confirmationMessage}" />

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
				binding="#{kernelGroupBean.filterGroup}">

				<ul class="filterList">
					<li>
				    	<tr:outputText value="#{kernelGroupBean.filterLogicConnectorText}" styleClass="filter_output" />
					</li>
				</ul>

				<tr:iterator value="#{kernelGroupBean.filters}" var="filter">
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

	<tr:spacer height="40px" />
	
	<tr:panelGroupLayout binding="#{kernelGroupBean.importGroupTable}" rendered="#{userSession.groupManagePermission}">
		<fieldset style="width: 750px">
	  		<legend>Import</legend>
		
				<table id="importGroupTable">
					<tr align="left">
						<td align="left">
							<tr:outputLabel value="#{ssms_msg['view.groups.import.selectGroup.text']}" />
						</td>
						<td align="left">
							<tr:selectOneChoice simple="true" id="importGroupName"
								value="#{kernelGroupBean.selectedImportGroup}"
								partialTriggers="::doSearch ::doRemoveFilters ::doAutoGrouping doRemoveGroup1 doRemoveGroup2 doAddGroup1 doAddGroup2 "
								autoSubmit="true">
								<f:selectItems value="#{kernelGroupBean.selectableImportGroups}" />
							</tr:selectOneChoice>
						</td>
					</tr>
					<tr>
						<td align="left">
							<tr:outputLabel value="#{ssms_msg['view.groups.import.removeFromGroup.text']}" />
						</td>
						<td align="left">
							<tr:selectBooleanCheckbox id="removeFromGroup" value="#{kernelGroupBean.removeImportGroupUsers}" simple="true" />
						</td>
					</tr>
					<tr>
						<td align="left">
							<tr:outputLabel value="#{ssms_msg['view.groups.import.file.text']}" />
						</td>
						<td align="left"><input type="text" id="fileName" class="file_input_textbox_large" /></td>
						<td align="left">
						
							<div class="file_input_div" >
								<tr:image source="#{ssms_msg['application.icon.button.searchFile']}" />
								<tr:inputFile label="" value="#{kernelGroupBean.importGroupFile}" styleClass="file_input_hidden"
									onchange="javascript: document.getElementById('fileName').value = this.value"
									shortDesc="#{ssms_msg['application.button.fileupload.description']}" />
							</div>
						</td>
					</tr>
					<tr>
						<td>
							<tr:outputLabel value=" "/>
						</td>
					</tr>
					<tr>
						<td align="left">
							<tr:commandButton id="doUploadFile" styleClass="ks_button_medium"
									text="#{ssms_msg['view.groups.button.import.text']}"
									shortDesc="#{ssms_msg['view.groups.button.import.description']}"
									partialSubmit="true"
									useWindow="true" windowHeight="300" windowWidth="800"
									action="#{kernelGroupBean.action_uploadImportGroupFile}"
									returnListener="#{kernelGroupBean.returnListener_importGroup}">
							</tr:commandButton>
						</td>
					</tr>
				</table>
		</fieldset>
	</tr:panelGroupLayout>
	
</f:subview>
	