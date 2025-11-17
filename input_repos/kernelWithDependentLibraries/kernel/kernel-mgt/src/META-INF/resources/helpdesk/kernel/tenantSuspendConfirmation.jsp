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
			<p class="conf_text_small">
				<h:outputFormat value="#{pageFlowScope.confirmationMessage}">
				<!-- Possibility to add one parameter to the message -->
				<f:param value="#{pageFlowScope.confirmationMessageParam}">
				</f:param>
				</h:outputFormat>

			</p>

			<p class="conf_text_small" style="color: darkgoldenrod; font-size:10px; font-style: italic; margin-top: -20px;">
				<h:outputFormat value="#{pageFlowScope.informationMessage}">
				<!-- Possibility to add one parameter to the message -->
					<f:param value="#{pageFlowScope.informationMessageParam}"/>
				</h:outputFormat>
			<hr>
			</p>


			<tr:panelGroupLayout id="messages"  binding="#{kernelTenantSuspendingBean.messageDisplay}" partialTriggers="::doSuspend,doNo" >
				<fs:severityMessageBox color="#cc0000" severity="error" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="#FF8000" severity="warn" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="blue" severity="info" />
				<div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="suspendForm">
				<tr:panelButtonBar>
					<tr:commandButton id="doSuspend" styleClass="ks_button_medium"
									  text="#{ssms_msg['dialog.confirmation.button.ok']}"
									  action="#{kernelTenantSuspendingBean.continueAction}">
					</tr:commandButton>
					<tr:commandButton id="doNo" styleClass="ks_button_medium"
									  text="#{ssms_msg['dialog.confirmation.button.close']}"
									  action="#{kernelTenantSuspendingBean.cancel}">
					</tr:commandButton>
				</tr:panelButtonBar>
			</tr:form>
		</center>

	</tr:document>
</f:view>
