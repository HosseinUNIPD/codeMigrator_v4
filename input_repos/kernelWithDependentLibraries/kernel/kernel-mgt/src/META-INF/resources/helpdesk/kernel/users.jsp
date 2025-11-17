<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_users" rendered="#{userSession.userViewPermission}">
<div class="mainPageHeader">

<script type = "text/javascript">
		/* Workaround for #66763 */
		function retrieveKeyCode(event) {  
			if (event.keyCode == undefined) {
				event = window.event;
			}
	    	return event.keyCode;
		}
	</script>
	
	<div class="header_container_left">
		<tr:panelHeader text="#{ssmsNavigationBean.title}">
		</tr:panelHeader>
		<div>
			<table cellpadding="0" cellspacing="0" border="0">
				<tr>
					<td>
					    <p class="filter_P">
					        <tr:outputText value="#{ssms_msg['view.users.label.userFilter']}">
						    </tr:outputText>
						</p>
						<tr:inputText id="selectedUser"
							value="#{kernelUserBean.selectedUser}"
							styleClass="device_inputTable"
							partialTriggers="doRemoveFilters doAdvancedSearch"
							maximumLength="64"
							columns="33"
							onkeydown="if (retrieveKeyCode(event)== 13) {TrPage._autoSubmit('globalForm', 'index_ssms:content_users:doSearch', event, 1);}return true;">
						</tr:inputText>
					</td>
					<td valign="bottom" class="filter_buttons">
						<tr:commandLink
							id="doSearch"
							shortDesc="#{ssms_msg['view.users.button.searchUser.description']}"
							action="#{kernelUserBean.addDefaultFilterWithReload}"
							partialSubmit="true" >
							<tr:image source="/pictures/icons/24/view.png"
								styleClass="img_border" />
						</tr:commandLink>
					</td>
					<td valign="bottom">
					    <tr:commandLink id="doRemoveFilters"
							shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
							action="#{kernelUserBean.removeFilters}"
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
							launchListener="#{kernelUserBean.launchListener_launchAdvancedSearch}"
							returnListener="#{kernelUserBean.returnListener_saveAdvancedFilters}">
						</tr:commandLink>
					</td>
				</tr>
			</table>
		</div>
	</div>
</div>
	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{kernelUserBean.messageDisplay}" partialTriggers="doSearch doRemoveFilters userTable:doRemoveUser1 userTable:doRemoveUser2 userTable:doAddUser1 userTable:doAddUser2 userTable:doRoleAccessAuth1 userTable:doRoleAccessAuth2">
	    <fs:severityMessageBox color="#cc0000" severity="error" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" escape="false" />
	    <div class="clear_both"></div>

	    <fs:severityMessageBox color="blue" severity="info" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>

	<tr:table id="userTable" rows="#{pagerBean.pageSize}"
		binding="#{kernelUserBean.dataTable}"
		value="#{kernelUserBean.users}" var="user"

		rowBandingInterval="1" rowSelection="multiple"
		partialTriggers="::doSearch ::doRemoveFilters doRemoveUser1 doRemoveUser2 doAddUser1 doAddUser2 doRoleAccessAuth1 doRoleAccessAuth2"
		emptyText="#{ssms_msg['view.users.table.emptyText']}">

		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">

				<input type="checkbox" id="checkboxSelectAll"
			        onmousedown="_uixt_index_ssms_content_users_userTable.multiSelect(!this.checked);return false;" />
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />
				<div class="check_positioner">

					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddUser1" styleClass="ks_button"
										text="#{ssms_msg['view.users.button.add.user.text']}"
										shortDesc="#{ssms_msg['view.users.button.add.user.description']}"
										rendered="#{userSession.userManagePermission}"
										action="#{kernelUserBean.action_prepareUserDialog}"
										partialSubmit="true"
										useWindow="true" windowHeight="200" windowWidth="400"
										returnListener="#{kernelUserBean.returnListener_addUser}">
									</tr:commandButton>
									
									<tr:commandButton id="doRemoveUser1" styleClass="ks_button"
										text="#{ssms_msg['view.users.button.remove.user.text']}"
										shortDesc="#{ssms_msg['view.users.button.remove.user.description']}"
										rendered="#{userSession.userManagePermission}"
										action="#{kernelUserDeletionBean.action_removeUser}"
										partialSubmit="true"
										useWindow="true" windowHeight="600" windowWidth="800"
										returnListener="#{kernelUserBean.returnListener_removeUser}">

										<tr:setActionListener
											from="#{ssms_msg['dialog.userDeletionConfirmation.text']}"
											to="#{pageFlowScope.confirmationMessage}" />

										<tr:setActionListener
											from="#{kernelUserBean.dataTable}"
											to="#{kernelUserDeletionBean.dataTable}" />

									</tr:commandButton>
									
									<tr:commandButton id="doRoleAccessAuth1" styleClass="ks_button"
									   	shortDesc="#{ssms_msg['view.users.button.roleAccessAuth.description']}"
										text="#{ssms_msg['view.users.button.roleAccessAuth.text']}"
										rendered="#{userSession.userManagePermission}"
										action="#{kernelUserBean.action_roleAccessAuthorizationDialog}"
										partialSubmit="true"
										useWindow="true" windowHeight="450" windowWidth="400"
										returnListener="#{kernelUserBean.returnListener_roleAccessAuthorization}">
									</tr:commandButton>
								</tr:panelButtonBar>

							</td>
						</tr>
					</table>

				</div>
			</tr:panelHorizontalLayout>
		</f:facet>

		<tr:column width="20" align="center">

            <c:set var="comment" value="#{(empty kernelUserBean.results[user.uid]) ? '' : kernelUtilBean.resolveArguments(ssms_msg[kernelUserBean.results[user.uid].comment], kernelUserBean.results[user.uid].args)}" />
            <c:set var="linebreakCheck" value="#{kernelUtilBean.contains(comment, '<br>')}" />

            <!-- if no action for this application, then display a transparent picture (for IE) -->
            <tr:image
                source="#{(empty kernelUserBean.results[user.uid]) ? ssms_msg['application.icon.none'] : ssms_msg[kernelUserBean.results[user.uid].path]}"
                shortDesc="#{comment}"
                rendered="#{not linebreakCheck}">
            </tr:image>

            <!-- in case the message contains linebreak, display it differently -->
            <tr:panelPopup
                icon="#{(empty kernelUserBean.results[user.uid]) ? ssms_msg['application.icon.none'] : ssms_msg[kernelUserBean.results[user.uid].path]}"
                position="relative" styleClass="infoPopup"
                shortDesc="#{ssms_msg['application.text.clickForDetails']}"
                rendered="#{linebreakCheck}">
                <tr:outputFormatted value="#{comment}" styleClass="infoPopup" />
            </tr:panelPopup>
			
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.users.table.uid']}"
								action="#{pagerBean.setSortingName('uid')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelUserBean.sortBy == 'uid'}" source="#{kernelUserBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{user.uid}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.users.table.userLoginId']}"
								action="#{pagerBean.setSortingName('userLoginId')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelUserBean.sortBy == 'userLoginId'}" source="#{kernelUserBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{user.userLoginId}"/>
		</tr:column>

		<tr:column
			headerText="#{ssms_msg['view.users.table.authorizedRole']}" sortable="false" >
			<tr:iterator value="#{user.userRoles}" var="userRole" varStatus="userRoleStatus">
				<h:outputText value="#{userRole.kernelRole.role}" rendered="#{userRoleStatus.index == 0}"/>
				<h:outputText value=", #{userRole.kernelRole.role}" rendered="#{userRoleStatus.index > 0}"/>
			</tr:iterator>
		</tr:column>
		
		<tr:column headerText="#{ssms_msg['view.users.table.actions']}">
			<tr:panelHorizontalLayout>
				<tr:commandLink id="doModifyUser"
					shortDesc="#{ssms_msg['view.users.table.button.actions.modifyUser.description']}"
					partialSubmit="true" useWindow="true"
					windowHeight="220" windowWidth="400"
					rendered="#{userSession.userManagePermission && kernelUserBean.allowToChangeUserID}"
					action="dialog:userDialog">
					<tr:setActionListener from="#{user}"
						to="#{kernelUserBean.userForModification}" />
					<tr:image source="/pictures/icons/16/user_edit.png"
						styleClass="img_border_mleft" />
				</tr:commandLink>			
				<tr:commandLink id="doShowModules"
					shortDesc="#{ssms_msg['view.users.table.button.actions.showModules.description']}"
					partialSubmit="true" useWindow="true"
					windowHeight="180" windowWidth="500"
					action="#{kernelUserBean.action_prepareUserModulesDialog(user.uid)}">
					<tr:image source="/pictures/icons/16/note_view.png"	styleClass="img_border_mleft" />
				</tr:commandLink>
			</tr:panelHorizontalLayout>
		</tr:column>	

		<f:facet name="footer">
        	<tr:panelHorizontalLayout valign="middle">
				<input type="checkbox" id="checkboxSelectAll2"
				    onmousedown="_uixt_index_ssms_content_users_userTable.multiSelect(!this.checked);return false;" />
				<tr:outputText value="#{ssms_msg['component.table.text.all']}" />

				<div class="check_positioner">

					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doAddUser2" styleClass="ks_button"
										text="#{ssms_msg['view.users.button.add.user.text']}"
										shortDesc="#{ssms_msg['view.users.button.add.user.description']}"
										rendered="#{userSession.userManagePermission}"
										action="#{kernelUserBean.action_prepareUserDialog}"
										partialSubmit="true"
										useWindow="true" windowHeight="200" windowWidth="400"
										returnListener="#{kernelUserBean.returnListener_addUser}">
									</tr:commandButton>
									
									<tr:commandButton id="doRemoveUser2" styleClass="ks_button"
										text="#{ssms_msg['view.users.button.remove.user.text']}"
										shortDesc="#{ssms_msg['view.users.button.remove.user.description']}"
										rendered="#{userSession.userManagePermission}"
										action="#{kernelUserDeletionBean.action_removeUser}"
										partialSubmit="true"
										useWindow="true" windowHeight="600" windowWidth="800"
										returnListener="#{kernelUserBean.returnListener_removeUser}">

										<tr:setActionListener
											from="#{ssms_msg['dialog.userDeletionConfirmation.text']}"
											to="#{pageFlowScope.confirmationMessage}" />

										<tr:setActionListener
											from="#{kernelUserBean.dataTable}"
											to="#{kernelUserDeletionBean.dataTable}" />

									</tr:commandButton>
									
									<tr:commandButton id="doRoleAccessAuth2" styleClass="ks_button"
									   	shortDesc="#{ssms_msg['view.users.button.roleAccessAuth.description']}"
										text="#{ssms_msg['view.users.button.roleAccessAuth.text']}"
										rendered="#{userSession.userManagePermission}"
										action="#{kernelUserBean.action_roleAccessAuthorizationDialog}"
										partialSubmit="true"
										useWindow="true" windowHeight="450" windowWidth="400"
										returnListener="#{kernelUserBean.returnListener_roleAccessAuthorization}">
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
				binding="#{kernelUserBean.filterGroup}">

				<ul class="filterList">
					<li>
				    	<tr:outputText value="#{kernelUserBean.filterLogicConnectorText}" styleClass="filter_output" />
					</li>
				</ul>

				<tr:iterator value="#{kernelUserBean.filters}" var="filter">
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
	