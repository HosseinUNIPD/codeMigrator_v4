<%@ page contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">

<f:loadBundle basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt" var="msgMgt" />

	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text">
				<tr:outputText
					value="#{eventRequestBean.requestHeader}"/>
			</p>
		<c:set var="expired" value="${eventRequestBean.showExpiredMessage()}" />
		<c:set var="tenantDeactivated" value="${eventRequestBean.showTenantDeactivatedWarning()}" />
		<tr:panelGroupLayout id="messages"
				binding="#{eventRequestBean.messageDisplay}"
				partialTriggers="doOk">
				<fs:severityMessageBox color="#cc0000" severity="error" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="#FF8000" severity="warn" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="#275296" severity="info" />
				<div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:table width="98%"
					  value="#{eventRequestBean.currentEventRequest.details}" 
					  rendered="#{not empty eventRequestBean.currentEventRequest.details}"
					  var="eventRequestDetails" inlineStyle="border-style: none;" >
				<tr:column>
					<tr:outputText value="#{ssms_msg[eventRequestDetails.key]}" />
				</tr:column>

				<tr:column>
					<tr:outputText value="#{eventRequestDetails.value}" />
				</tr:column>
			</tr:table>
			<tr:form id="requestForm" partialTriggers="doApprove">
				<table style="padding-top: 10px;">
					<tr align="left">
						<td>
							<tr:outputLabel
									value="#{ssms_msg['view.certManagement.dialog.caPassPhrase.text']}" 
									rendered="#{eventRequestBean.currentEventRequest.kernelEventRequest.type.caPassPhraseRequired && !eventRequestBean.requestExpired}"/>
						</td>
						<td colspan="2">
							<tr:inputText maximumLength="64" id="caPassPhrase"
								simple="true"
								shortDesc="#{ssms_msg['view.certManagement.dialog.caPassPhrase.description']}"
								rendered="#{eventRequestBean.currentEventRequest.kernelEventRequest.type.caPassPhraseRequired && !eventRequestBean.requestExpired}"
								value="#{eventRequestBean.caPassPhrase}"
								secret="true"
								autoComplete="off"
								immediate="true"/>
						</td>	
					</tr>
					<tr align="center">
						<td colspan="3" align="center"><tr:spacer height="10"></tr:spacer>
							<tr:panelButtonBar>
								<tr:commandButton id="doApprove"
									styleClass="ks_button_medium"
									text="#{ssms_msg['view.requests.dialog.processRequest.approve']}"
									action="#{eventRequestBean.action_approveRequest}"
									disabled="#{eventRequestBean.requestApproved || eventRequestBean.requestExpired}"
									immediate="false">
								</tr:commandButton>
								<tr:commandButton id="doReject"
									  styleClass="ks_button_medium"
									  text="#{ssms_msg['view.requests.dialog.processRequest.reject']}"
									  action="#{eventRequestBean.action_rejectRequestDialog}"
									  returnListener="#{eventRequestBean.returnListener_rejectRequest}"
									  disabled="#{eventRequestBean.requestApproved}"
									  immediate="false">
								</tr:commandButton>
								<tr:commandButton id="doNo" styleClass="ks_button_medium"
									text="#{ssms_msg['application.text.close']}"
									action="#{eventRequestBean.action_cancelDialog(true)}"
									immediate="true">
								</tr:commandButton>
							</tr:panelButtonBar>
						</td>
					</tr>

				</table>
			</tr:form>
		<center>
	</tr:document>
</f:view>