<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<!-- This is the confirmation dialog. To use with the dialog framework from Trinidad -->
<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text_small">
				<h:outputFormat value="#{pageFlowScope.confirmationMessage}">
					<!-- Possibility to add one parameter to the message -->
					<f:param value="#{pageFlowScope.confirmationMessageParam}">
					</f:param>
				</h:outputFormat>
				
				<tr:panelGroupLayout id="messages"
					partialTriggers="doCreateDiagnostics pollid">
					
					<fs:severityMessageBox color="#cc0000" severity="error" />
					<div class="clear_both"></div>

					<fs:severityMessageBox color="#FF7000" severity="warn" />
					<div class="clear_both"></div>

					<fs:severityMessageBox color="#275296" severity="info" />
					<div class="clear_both"></div>
				</tr:panelGroupLayout>

				<tr:form id="confirmationForm">
				
					<tr:outputText
						value="#{diagnosticProgressBean.latestCreatedDiagnosticsText}"
						partialTriggers="pollid"
						rendered="#{diagnosticProgressBean.diagnosticsFileCreated and not diagnosticProgressBean.creatingDiagnostics}" />

					<tr:spacer height="25" />

					<tr:inputDate id="logDateFrom" columns="11"
						label="#{ssms_msg['dialog.diagnosticProgress.logDate']}"
						value="#{diagnosticProgressBean.logDate}" autoSubmit="true" >
						<tr:convertDateTime type="#{'date'}" dateStyle="#{kernelTimeZoneBean.dateStyle}" />
					</tr:inputDate>

					<tr:spacer height="25" />

					<tr:outputText
						value="#{ssms_msg['dialog.diagnosticProgress.warning']}"
						partialTriggers="doCreateDiagnostics doDownloadDiagnostics"
						rendered="#{not diagnosticProgressBean.creatingDiagnostics and not diagnosticProgressBean.diagnosticsCreated}" />

					<tr:poll id="pollid" interval="1000"
						rendered="#{diagnosticProgressBean.runPoller}" />
					<tr:panelGroupLayout
						rendered="#{diagnosticProgressBean.creatingDiagnostics or diagnosticProgressBean.diagnosticsCreated}">
						<tr:progressIndicator id="progressid"
							value="#{diagnosticProgressBean.progressModel}"
							partialTriggers="pollid">
							<tr:outputFormatted styleUsage="instruction"
								value="#{diagnosticProgressBean.progressText}" />
						</tr:progressIndicator>
					</tr:panelGroupLayout>

					<tr:spacer height="25" />

					<tr:panelButtonBar>
						<tr:commandButton id="doCreateDiagnostics"
							styleClass="ks_button_large"
							text="#{ssms_msg['dialog.diagnosticProgress.button.createDiagnostics']}"
							action="#{diagnosticProgressBean.action_create}" immediate="true">
						</tr:commandButton>
						<tr:commandButton id="doDownloadDiagnostics"
							styleClass="ks_button_large"
							text="#{ssms_msg['dialog.diagnosticProgress.button.downloadDiagnostics']}"
							action="#{diagnosticProgressBean.action_download}"
							immediate="true"
							disabled="#{not diagnosticProgressBean.diagnosticsFileCreated or diagnosticProgressBean.creatingDiagnostics}"
							partialTriggers="pollid">
						</tr:commandButton>
						<tr:commandButton id="doCancelDiagnostics"
							styleClass="ks_button_large"
							text="#{ssms_msg['dialog.diagnosticProgress.button.cancelDiagnostics']}"
							action="#{diagnosticProgressBean.action_cancel}" immediate="true">
						</tr:commandButton>
					</tr:panelButtonBar>
				</tr:form>
		</center>
	</tr:document>
</f:view>