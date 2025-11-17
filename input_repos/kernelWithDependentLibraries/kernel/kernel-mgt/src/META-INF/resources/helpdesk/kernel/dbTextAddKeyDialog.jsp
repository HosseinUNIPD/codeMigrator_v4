<%@ page language="java" contentType="text/html; charset=UTF-8"	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<%-- using the initialFocusId needs to set the accessibility-mode config parameter to inaccessible in trinidad-config.xml (side effects ??)--%>
	<tr:document styleClass="modal_dialog" initialFocusId="newKey">
		<center>
			<p class="conf_text">
				<tr:outputText value="#{textresource_msg['dialog.addKey.input.header']}" />
			</p>
	
			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages" partialTriggers="doAddKey">
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="addUserForm">
				
				<table>
					<tr>
						<td align="left">
							<tr:outputText value="#{ssms_msg['ssms.mandatory.field.symbol']}" styleClass="red" />
							<tr:outputLabel value="#{textresource_msg['dialog.addKey.input.key.description']}">
							</tr:outputLabel>
						</td>
						<td align="left">
						    <tr:inputText 
								  id="newKey"
								  value="#{dbAddKeyBeanKernel.newKey}"
				    			  columns="64"
				    			  simple="true"
					               maximumLength="64">
							</tr:inputText>
						</td>
					</tr>
					<%-- Password input in clear text UTF-8 --%>
					<tr>
						<td align="left">
							<tr:outputLabel value="#{textresource_msg['dialog.addKey.input.value.description']}">
							</tr:outputLabel>
						</td>
						<td align="left">
						    <h:inputTextarea style="width: 450px; height: 120px"
						    	  id="newValue"
								  value="#{dbAddKeyBeanKernel.newValue}"
				    			  rows="6"
				    			>
							</h:inputTextarea>
						</td>
					</tr>
					<tr><td colspan="2"></td></tr>
					<tr><td colspan="2" align="center">
						<tr:panelButtonBar>
							<tr:commandButton id="doAddKey" styleClass="ks_button_medium"
								text="#{textresource_msg['dialog.button.add']}"
								shortDesc="#{textresource_msg['dialog.addKey.button.addKey.description']}"
								rendered="#{userSession.dbTextManagePermission}"
								action="#{dbAddKeyBeanKernel.action_continueAction}"
								immediate="false">
							</tr:commandButton>
							<tr:commandButton id="doCancel" styleClass="ks_button_medium"
								text="#{ssms_msg['application.text.close']}"
								action="#{dbAddKeyBeanKernel.action_cancelDialog}" immediate="true">
							</tr:commandButton>
						</tr:panelButtonBar>
					</td></tr>
				</table>
			</tr:form>
		</center>
	</tr:document>
</f:view>
