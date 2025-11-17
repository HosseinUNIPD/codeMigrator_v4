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
				<h:outputFormat value="#{pageFlowScope.confirmationMessage}">
					<!-- Possibility to add one parameter to the message -->
					<f:param value="#{pageFlowScope.confirmationMessageParam}">
					</f:param>

				</h:outputFormat>
			</p>

			<div class="clear_both"></div>

			<tr:spacer height="10"></tr:spacer>

			<tr:form id="confirmationForm">
				<div class="dbKeyScrollContainer">
					<tr:table id="uploadErrorTable"
						value="#{dbDeletionBeanKernel.selection}"
						var="selection" rowBandingInterval="1"
						rowSelection="none" rows="0" width="100%">
	
						<tr:column
							sortable="false">
							<tr:panelPopup height="30" position="relative" xoffset="-200" yoffset="-40"
								rendered="#{selection.length() gt 30}">
								<f:facet name="trigger">
									<tr:outputText value="#{selection}" truncateAt="30" />
								</f:facet>
								<tr:outputText value="#{selection}" />
							</tr:panelPopup>			
							<tr:outputText value="#{selection}" rendered="#{selection.length() le 30}"></tr:outputText>
						</tr:column>
					</tr:table>
				</div>
				<p>
				<tr:panelButtonBar>
					<tr:commandButton id="doOk" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.continue']}"
						action="#{dbDeletionBeanKernel.action_continueAction}"
						immediate="true">
					</tr:commandButton>
					<tr:commandButton id="doNo" styleClass="ks_button_medium"
						text="#{ssms_msg['application.text.close']}"
						action="#{dbDeletionBeanKernel.action_cancelDialog}"
						immediate="true">
					</tr:commandButton>
				</tr:panelButtonBar>
			</tr:form>
		</center>
	</tr:document>
</f:view>
