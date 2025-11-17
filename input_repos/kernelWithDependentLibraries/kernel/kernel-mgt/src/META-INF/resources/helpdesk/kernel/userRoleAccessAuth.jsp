<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog" >
		<center>
			<p class="conf_text">
				<tr:outputText value="#{ssms_msg['dialog.userRoleAccessAuth.header']}" />
			</p>
	
			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages">
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="userRoleAccessAuthForm">
				
				<table style="border-collapse: collapse;" cellpadding="10" >
					<tr style="border:thin solid black">
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.userRoleAccessAuth.label.user.text']}" />
						</td>
						<td style="margin-left:5px">
							<tr:outputLabel value="#{kernelUserRoleAccessAuthBean.selectedUserId}" 
								rendered="#{not empty kernelUserRoleAccessAuthBean.selectedUserId}" />
							<tr:outputLabel value="#{ssms_msg['dialog.userRoleAccessAuth.label.multipleUser.text']}" 
								rendered="#{empty kernelUserRoleAccessAuthBean.selectedUserId}" />
						</td>
					</tr>				
					<tr>
						<td valign="top">
							<tr:outputLabel value="#{ssms_msg['dialog.userRoleAccessAuth.select.roles.text']}">
							</tr:outputLabel>
						</td>
						<td>
							
							<div style="width: 200px; height: 250px; overflow-x: auto; overflow-y: auto; text-align: left;">
							    <tr:selectManyCheckbox 
									  id="selectedRoleIds"
									  value="#{kernelUserRoleAccessAuthBean.selectedRoleIds}"
						              disabled="#{not userSession.userManagePermission}">
						              <f:selectItems value="#{kernelUserRoleAccessAuthBean.roles}" />
								</tr:selectManyCheckbox>
							</div>	
							<p />	
										              													              	
						</td>
					</tr>
					</table>
					<p />
				
						<tr:panelButtonBar>
							<tr:commandButton id="doRoleAccessAuth" styleClass="ks_button_medium"
								text="#{ssms_msg['application.text.ok']}"
								rendered="#{userSession.userManagePermission}"
								action="#{kernelUserRoleAccessAuthBean.action_roleAccessAuthorization}"
								immediate="false">
							</tr:commandButton>
							<tr:commandButton id="doCancel" styleClass="ks_button_medium"
								text="#{ssms_msg['application.text.close']}"
								action="#{kernelUserBean.action_cancelDialog}" immediate="true">
							</tr:commandButton>
						</tr:panelButtonBar>
				
			</tr:form>
		</center>
	</tr:document>
</f:view>
