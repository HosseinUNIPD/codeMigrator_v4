<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text">
				<tr:outputText value="#{ssms_msg['dialog.groupAssignment.input.header']}" />
			</p>
			
			<tr:outputLabel id="groupInputMessage" value="#{kernelGroupSelectionBean.groupInputMessage}" inlineStyle="visibility:hidden"></tr:outputLabel>
	
			<tr:panelGroupLayout id="messages" binding="#{kernelGroupSelectionBean.messageDisplay}" partialTriggers="groupInputMessage doAssignGroup" styleClass="messagePlaceholder">
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>			

			<tr:form id="groupAssignmentForm">
				<table align="center" class="left-align">
					<tr>
						<td class="tablePlaceholder">
							<tr:outputText value="#{ssms_msg['ssms.mandatory.field.symbol']}" styleClass="red" />
							<tr:outputLabel value="#{ssms_msg['dialog.groupAssignment.input.groupName.description']}" />
						</td>
						<td>
							<tr:inputText
								id="groupNameInput"
								value="#{kernelGroupSelectionBean.groupNameInput}"
								onkeydown="window.setTimeout(function submit() {document.getElementById('doSearch').click(); return false;}, 2000); return true;"
								styleClass="searchSelectUsers" 
								simple="true" 
							/>			
						</td>
						<td width="50">
							<tr:commandLink
								id="doSearch"
								partialSubmit="false"
								rendered="true"
								action="#{kernelGroupSelectionBean.action_reloadGroup}" >
								<tr:image source="/pictures/icons/24/view.png" styleClass="img_border" />
							</tr:commandLink>
						</td>
					</tr>
					<tr>
						<td></td>
						<td colspan="2">
							<tr:selectOneListbox id="availableGroups" styleClass="selectUsers" simple="true"
								value="#{kernelGroupSelectionBean.selectedGroup}"
								disabled="#{not kernelGroupSelectionBean.selectableGroupsAvailable}"
								partialTriggers=":doSearch"
								autoSubmit="true">

								<tr:forEach var="group" items="#{kernelGroupSelectionBean.selectableGroups}">
									<f:selectItem itemLabel="#{group.groupName}" itemValue="#{group.groupName}" />
								</tr:forEach>
							</tr:selectOneListbox>
						</td>
						<td class="tablePlaceholder" width="50">
							&nbsp;
						</td>
					</tr>
					
					<tr align="center">
						<td colspan="3" align="center">
							<tr:spacer height="10"></tr:spacer>
							<tr:panelButtonBar>
								<tr:commandButton id="doAssignGroup" styleClass="ks_button_medium"
									text="#{ssms_msg['dialog.groupAssignment.button.assign']}"
									action="#{kernelGroupSelectionBean.action_assignGroup}"
									immediate="false">
								</tr:commandButton>
								<tr:commandButton id="doCancel" styleClass="ks_button_medium"
									text="#{ssms_msg['application.text.close']}"
									action="#{kernelGroupSelectionBean.action_cancelDialog}"
									immediate="true">
								</tr:commandButton>
							</tr:panelButtonBar>
						</td>
					</tr>
				</table>
			</tr:form>
		</center>	
	</tr:document>
</f:view>
