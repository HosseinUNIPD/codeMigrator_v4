<%@ page contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">

<f:loadBundle basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt" var="msgMgt" />

	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text">
				<tr:outputText
					value="#{eventRequestBean.infoRequestHeader}"/>
			</p>
			<tr:table width="98%"
				rendered="#{not empty eventRequestBean.currentEventRequest.details}"
				value="#{eventRequestBean.currentEventRequest.details}"
				var="eventRequestDetails" inlineStyle="border-style: none;">
				<tr:column>
					<tr:outputText value="#{ssms_msg[eventRequestDetails.key]}" />
				</tr:column>

				<tr:column>
					<tr:outputText value="#{eventRequestDetails.value}" />
				</tr:column>
			</tr:table>

			<tr:form id="infoForm">
			<table style="padding-top: 10px;">
				<tr align="left">
					<td><tr:outputLabel
							value="#{ssms_msg['view.requests.dialog.infoRequest.status']}:" />
					</td>
					<td colspan="2">
						<tr:outputLabel value="#{eventRequestBean.enumStatusLocalization(eventRequestBean.currentEventRequest.kernelEventRequest.status)}" />
					</td>
				</tr>
				<tr align="left">
					<td style="vertical-align: top;"><tr:outputLabel
							value="#{ssms_msg['view.requests.dialog.infoRequest.rejectReason']}:"
							rendered="#{eventRequestBean.currentEventRequest.kernelEventRequest.status == 'REJECTED'}" />
					</td>
					<td colspan="2">
						<h:inputTextarea style="height: 50px; resize:none ; overflow:auto" cols="60"
										 value="#{eventRequestBean.currentEventRequest.result.message}" readonly="true"
										 rendered="#{eventRequestBean.currentEventRequest.kernelEventRequest.status == 'REJECTED'}"/>
					</td>
				</tr>
				<tr align="left">
					<td style="vertical-align: top;"><tr:outputLabel
							value="#{ssms_msg['view.requests.dialog.infoRequest.appConfigurationBundle']}:"
							rendered="#{eventRequestBean.currentEventRequest.kernelEventRequest.status == 'APPROVED'
							and eventRequestBean.currentEventRequest.kernelEventRequest.type == 'BUNDLE_REQUEST'}" />
					</td>
					<td colspan="2">
						<tr:commandLink id="downloadBundle"
										shortDesc="#{ssms_msg['view.requests.dialog.infoRequest.description.appConfigurationBundle']}"
										rendered="#{eventRequestBean.currentEventRequest.kernelEventRequest.status == 'APPROVED'
										and eventRequestBean.currentEventRequest.kernelEventRequest.type == 'BUNDLE_REQUEST'}"
										action="#{eventRequestBean.action_downloadBundle}">
							<tr:image source="/pictures/icons/16/certificate_down.png"
									  styleClass="img_border_mleft" />
						</tr:commandLink>
					</td>
				</tr>
				<tr align="center">
					<td colspan="3" align="center"><tr:spacer height="10"></tr:spacer>
						<tr:commandButton id="doClose" styleClass="ks_button_medium"
							text="#{ssms_msg['application.text.close']}"
							action="#{eventRequestBean.action_cancelDialog(true)}"
							immediate="true">
						</tr:commandButton>
					</td>
				</tr>
			</table>
			</tr:form>
		<center>
	</tr:document>
</f:view>