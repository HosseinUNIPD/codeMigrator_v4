<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">

	<f:loadBundle
		basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt"
		var="msgMgt" />

	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text">
				<tr:outputText
					value="#{ssms_msg['view.roleView.dialog.editRoles.header.add']}"
					rendered="#{editRolesBean.editMode == 1}" />

				<tr:outputText
					value="#{ssms_msg['view.roleView.dialog.editRoles.header.rename']}"
					rendered="#{editRolesBean.editMode == 2}" />
			</p>
					
			<tr:panelGroupLayout id="messages"
				binding="#{editRolesBean.messageDisplay}"
				partialTriggers="doAdd doRename">
				<fs:severityMessageBox color="#cc0000" severity="error" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="#FF8000" severity="warn" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="#275296" severity="info" />
				<div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="editRolesForm"
				partialTriggers="doAdd doRename">
				<table>
					<tr align="left">
						<td colspan="2"><tr:outputLabel
								value="#{ssms_msg['view.roleView.inputtext.field_changeRole.renameold.text']}"
								rendered="#{editRolesBean.editMode == 2}" /></td>
						<td><tr:outputText value="#{editRolesBean.selectedRole.role}"
								rendered="#{editRolesBean.editMode == 2}" />
						</td>
					</tr>
					<tr align="left">
						<td colspan="2"><tr:outputLabel
								value="#{ssms_msg['view.roleView.inputtext.field_changeRole.add.text']}"
								rendered="#{editRolesBean.editMode == 1}" /> <tr:outputLabel
								value="#{ssms_msg['view.roleView.inputtext.field_changeRole.renamenew.text']}"
								rendered="#{editRolesBean.editMode == 2}" /></td>
						<td><tr:inputText maximumLength="64" id="changeRole"
								simple="true"
								shortDesc="#{ssms_msg['view.roleView.inputtext.field_changeRole.description']}"
								value="#{editRolesBean.newRoleName}" 
								disabled="#{editRolesBean.saved}"/></td>
					</tr>
					<tr align="left">
						<td colspan="2">
							<tr:outputLabel value="#{ssms_msg['view.roleView.check.accessToAllUsers.text']}" /> 
						</td>
						<td>
							<tr:selectBooleanCheckbox id="accessToAllUsers1"
								simple="true" value="#{editRolesBean.accessToAllUsers}" 
								rendered="#{editRolesBean.editMode == 1}" />
						
							<tr:selectBooleanCheckbox id="accessToAllUsers2"
								simple="true" value="#{editRolesBean.accessToAllUsers}" 
								disabled="#{editRolesBean.selectedRole.systemRole }"
								rendered="#{editRolesBean.editMode == 2}" />
						</td>
					</tr>						
					<c:set value="#{editRolesBean.editMode}" var="editMode" />
					<c:if test="${ editMode == 1}">
						<tr align="left">
							<td colspan="2"><tr:outputLabel
									value="#{ssms_msg['view.roleView.inputtext.field_rolecopy.text']}" />
							</td>
							<td>
							<tr:selectOneChoice simple="true" id="copyRolePerm"
								shortDesc="#{ssms_msg['view.roleView.inputtext.field_rolecopy.description']}"
								value="#{editRolesBean.selectedRoleId}"
								styleClass="certSelect" >
								<tr:forEach items="#{editRolesBean.availableRoles}" var="role" >
									<f:selectItem itemLabel="#{msgMgt[role.role]}" itemValue="#{role.id}"  />
								</tr:forEach>
							</tr:selectOneChoice>
							</td>
						</tr>						
					</c:if>
					
					<tr align="center">
						<td colspan="5" align="center"><tr:spacer height="10"></tr:spacer>
							<tr:panelButtonBar>
								<tr:commandButton id="doAdd" styleClass="ks_button_large"
									text="#{ssms_msg['view.roleView.button.addRole.text']}"
									shortDesc="#{ssms_msg['view.roleView.button.addRole.description']}"
									action="#{editRolesBean.action_addRole}" immediate="false"
									rendered="#{editRolesBean.editMode == 1}">
								</tr:commandButton>
								<tr:commandButton id="doRename" styleClass="ks_button_large"
									text="#{ssms_msg['view.roleView.button.rename.text']}"
									shortDesc="#{ssms_msg['view.roleView.button.rename.description']}"
									action="#{editRolesBean.action_renameRole}" immediate="false"
									rendered="#{editRolesBean.editMode == 2}"
									disabled="#{editRolesBean.saved}">
								</tr:commandButton>
								<tr:commandButton id="doNo" styleClass="ks_button_large"
									text="#{ssms_msg['application.text.close']}"
									action="#{editRolesBean.action_cancel}" immediate="true">
								</tr:commandButton>
							</tr:panelButtonBar></td>
					</tr>

				</table>
			</tr:form>
		</center>
	</tr:document>
</f:view>
