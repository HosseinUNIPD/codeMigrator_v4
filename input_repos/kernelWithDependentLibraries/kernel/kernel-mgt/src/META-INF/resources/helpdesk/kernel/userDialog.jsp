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
				<tr:outputText value="#{ssms_msg['dialog.user.add.input.header']}" rendered="#{kernelUserBean.mode == 'ADD'}" />
				<tr:outputText value="#{ssms_msg['dialog.user.edit.input.header']}" rendered="#{kernelUserBean.mode == 'EDIT'}" />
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

			<tr:form id="userDialogForm">
				
				<table>
					<tr>
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.user.input.userId.description']}"
								rendered="#{kernelUserBean.mode == 'EDIT'}" />
						</td>
						<td>
							<tr:outputLabel value="#{kernelUserBean.selectedUserID}"
								rendered="#{kernelUserBean.mode == 'EDIT'}" />
	
						</td>
					</tr>					
					<tr>
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.user.input.userLoginId.description']}" />
						</td>
						<td>
						    <tr:inputText 
								  id="newUserLoginID"
								  value="#{kernelUserBean.newUserLoginID}"
				    			  columns="33"
				    			  styleClass="application_inputTable"
					              disabled="#{not userSession.userManagePermission}"
					              maximumLength="64">
							</tr:inputText>
						</td>
					</tr>
					<tr><td colspan="2"></td></tr>
					<tr><td colspan="2" align="center">
						<tr:panelButtonBar>
							<tr:commandButton id="doAddUser" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.user.button.add']}"
								rendered="#{userSession.userManagePermission && kernelUserBean.mode == 'ADD'}"
								action="#{kernelUserBean.action_addUser}"
								immediate="false" />
							<tr:commandButton id="doSaveUser" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.user.button.save']}"
								rendered="#{userSession.userManagePermission && kernelUserBean.mode == 'EDIT'}"
								action="#{kernelUserBean.action_saveUser}"
								immediate="false" />
							<tr:commandButton id="doCancel" styleClass="ks_button_medium"
								text="#{ssms_msg['application.text.close']}"
								action="#{kernelUserBean.action_cancelDialog}" immediate="true" />
						</tr:panelButtonBar>
					</td></tr>
				</table>
			</tr:form>
		</center>
	</tr:document>
</f:view>
