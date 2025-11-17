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
				<div class="asmUserScrollContainer">
					<tr:table id="uploadErrorTable"
						value="#{kernelGroupBean.deletionRequirements}"
						var="deletionRequirement" rowBandingInterval="1"
						rowSelection="none" rows="0" width="100%">
	
						<tr:column
							headerText="#{ssms_msg['dialog.groupDeletionConfirmation.state']}">
							<tr:outputText
								value="#{kernelGroupBean.getDescription(deletionRequirement)}"></tr:outputText>
						</tr:column>
	
						<f:facet name="detailStamp">
							<tr:table id="details" value="#{deletionRequirement.list}"
								var="vetoActionElement" rowBandingInterval="1" rows="0"
								width="100%">
	
								<tr:column
									headerText="#{ssms_msg['dialog.groupDeletionConfirmation.comment']}"
									rendered="#{deletionRequirement.reasonDisplayable}">
									<tr:outputFormatted
										value="#{kernelGroupBean.getReasonDescription(vetoActionElement)}"></tr:outputFormatted>
								</tr:column>
	
								<tr:column
									headerText="#{ssms_msg['view.groups.table.name']}">
									<tr:outputText
										value="#{vetoActionElement.ID.groupName}"></tr:outputText>
								</tr:column>
							</tr:table>
						</f:facet>
					</tr:table>
				</div>
				<tr:panelButtonBar>
					<tr:commandButton id="doOk" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.continue']}"
						action="#{kernelGroupBean.action_continue}"
						immediate="true">
					</tr:commandButton>
					<tr:commandButton id="doNo" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.cancel']}"
						action="#{kernelGroupBean.action_cancelDialog}" immediate="true">
					</tr:commandButton>
				</tr:panelButtonBar>
			</tr:form>
		</center>
	</tr:document>
</f:view>
