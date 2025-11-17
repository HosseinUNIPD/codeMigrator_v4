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
					value="#{ssms_msg['view.requests.dialog.rejectRequest.header']}"/>
			</p>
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

			<tr:form id="rejectForm" partialTriggers="doReject">
				<div>
					<h:inputTextarea style="height: 200px; resize:none ; overflow:auto" cols="60" title="#{ssms_msg['view.requests.dialog.rejectRequest.description']}"
									 value="#{eventRequestBean.currentEventRequest.result.message}" >
					</h:inputTextarea>
				</div>
				<table>
					<tr align="center">
						<td colspan="3" align="center"><tr:spacer height="10"></tr:spacer>
							<tr:panelButtonBar>
								<tr:commandButton id="doReject"
									  styleClass="ks_button_medium"
									  text="#{ssms_msg['view.requests.dialog.processRequest.reject']}"
									  action="#{eventRequestBean.action_rejectRequest}"
									  immediate="false">
								</tr:commandButton>
								<tr:commandButton id="doNo" styleClass="ks_button_medium"
									text="#{ssms_msg['application.text.close']}"
									action="#{eventRequestBean.action_cancelDialog(false)}"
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