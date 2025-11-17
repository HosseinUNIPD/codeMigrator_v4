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

				<tr:form id="confirmationForm">
					<p class="conf_text_small">
					<h:outputFormat value="#{ssms_msg['dialog.importGroup.header']}"></h:outputFormat>
				
					<tr:poll id="pollid" interval="2000"
						rendered="#{kernelGroupBean.runGroupImportPoller}" />
					<tr:panelGroupLayout
						rendered="true">
						<tr:progressIndicator id="progressid"
							value="#{kernelGroupBean.progressModel}"
							partialTriggers="pollid">
							<tr:outputFormatted styleUsage="instruction"
								value="#{kernelGroupBean.progressText}" />
						</tr:progressIndicator>
					</tr:panelGroupLayout>

					<tr:spacer height="25" />

				<tr:panelButtonBar partialTriggers="pollid">
					<tr:commandButton id="doExecute" styleClass="ks_button_medium"
						disabled="#{not kernelGroupBean.importDataAnalysisFinished}"
						text="#{ssms_msg['dialog.groupImport.button.execute']}"
						action="#{kernelGroupBean.action_executeImportGroup}" immediate="true">
					</tr:commandButton>
					<tr:commandButton id="doCancel" styleClass="ks_button_medium"
						rendered="#{not kernelGroupBean.importDataAssignmentFinished}"
						disabled="#{not kernelGroupBean.importDataAnalysisFinished}"
						text="#{ssms_msg['dialog.groupImport.button.cancel']}"
						action="#{confirmationBean.no}" immediate="true">
					</tr:commandButton>
					<tr:commandButton id="doClose" styleClass="ks_button_medium"
						rendered="#{kernelGroupBean.importDataAssignmentFinished}"
						text="#{ssms_msg['dialog.groupImport.button.close']}"
						action="#{confirmationBean.no}" immediate="true">
					</tr:commandButton>
				</tr:panelButtonBar>
				</tr:form>
		</center>
	</tr:document>
</f:view>