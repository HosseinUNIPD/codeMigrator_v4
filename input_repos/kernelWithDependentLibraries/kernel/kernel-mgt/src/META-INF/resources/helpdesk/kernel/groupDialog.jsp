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
				<tr:outputText value="#{ssms_msg['dialog.group.add.input.header']}" 
				rendered="#{kernelGroupBean.mode == 'add'}" />
				
				<tr:outputText value="#{ssms_msg['dialog.group.edit.input.header']}" 
				rendered="#{kernelGroupBean.mode == 'edit'}" />
			</p>
	
			<tr:panelGroupLayout id="messages" styleClass="messagePlaceholder">
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>
			
			<tr:form id="groupForm">
				
				<table>
					<tr>
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.group.input.groupName.description']}" />
						</td>
						<td>
						    <tr:inputText 
								  id="newGroupName"
								  value="#{kernelGroupBean.newGroupName}"
				    			  columns="33"
				    			  styleClass="application_inputTable"
					              disabled="#{not userSession.groupManagePermission}"
					              maximumLength="64">
							</tr:inputText>
						</td>
					</tr>
					<tr>
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.group.input.autoGroup.description']}" 
							rendered="#{kernelGroupBean.mode == 'edit' and kernelGroupBean.autoGroup == true}" />
						</td>
						<td>
						    <tr:selectBooleanCheckbox 
								  id="autoGroup"
								  value="#{kernelGroupBean.autoGroup}"
								  rendered="#{kernelGroupBean.mode == 'edit' and kernelGroupBean.autoGroup == true}"
					              disabled="#{not userSession.groupManagePermission}">
							</tr:selectBooleanCheckbox>
						</td>
					</tr>
					<tr><td colspan="2"></td></tr>
					<tr><td colspan="2" align="center">
						<tr:spacer height="10"/>
						<tr:panelButtonBar>
							<tr:commandButton id="doAddGroup" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.group.button.addGroup']}"
								rendered="#{userSession.groupManagePermission and kernelGroupBean.mode == 'add'}"
								action="#{kernelGroupBean.action_addGroup}"
								immediate="false">
							</tr:commandButton>
							
							<tr:commandButton id="doEditGroup" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.group.button.modifyGroup']}"
								rendered="#{userSession.groupManagePermission and kernelGroupBean.mode == 'edit'}"
								action="#{kernelGroupBean.action_modifyGroup}"
								immediate="false">
							</tr:commandButton>
							
							<tr:commandButton id="doCancel" styleClass="ks_button_medium"
								text="#{ssms_msg['application.text.close']}"
								action="#{kernelGroupBean.action_cancelDialog}" immediate="true">
							</tr:commandButton>
						</tr:panelButtonBar>
					</td></tr>
				</table>
			</tr:form>
		</center>
	</tr:document>
</f:view>
