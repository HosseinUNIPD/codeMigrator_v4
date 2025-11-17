<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">

	<f:loadBundle
		basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt"
		var="msgMgt" />

	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text">
				<tr:outputText
					value="#{ssms_msg['view.licenceManagement.ssmsCaManagement.dialog.changeSsmsCaPassword.header']}" />

				<tr:panelBorderLayout
					inlineStyle="border-width: 4px; border-style:double; border-color: red; margin: 15px; padding: 5px; text-align: left"
					rendered="#{editSsmsCaBean.saved}">
					<tr:outputText
						value="#{ssms_msg['view.licenceManagement.editSsmsCa.info.passwordChanged']}"
						inlineStyle="font-weight: bold" />
				</tr:panelBorderLayout>

				<tr:spacer height="14px" rendered="#{editSsmsCaBean.saved}" />

				<tr:panelGroupLayout id="messages"
					binding="#{editSsmsCaBean.messageDisplay}" partialTriggers="doOk">
					<fs:severityMessageBox color="#cc0000" severity="error" />
					<div class="clear_both"></div>

					<fs:severityMessageBox color="#FF8000" severity="warn" />
					<div class="clear_both"></div>

					<fs:severityMessageBox color="#275296" severity="info" />
					<div class="clear_both"></div>
				</tr:panelGroupLayout>

				<tr:form id="editSsmsCaForm" partialTriggers="doOk">
					<table>
						<tr align="left">
							<td colspan="2"><tr:outputLabel
									value="#{ssms_msg['view.licenceManagement.inputtext.field_oldPassPhrase.text']}" />
							</td>
							<td><tr:inputText maximumLength="256" id="passPhraseOld"
									autoSubmit="true" simple="true"
									shortDesc="#{ssms_msg['view.licenceManagement.inputtext.field_oldPassPhrase.description']}"
									value="#{editSsmsCaBean.oldPassPhrase}" secret="true" autoComplete="off"
									immediate="true" /></td>
						</tr>

						<tr align="left">
							<td colspan="2"><tr:outputLabel
									value="#{ssms_msg['view.licenceManagement.inputtext.field_passPhrase.text']}" />
							</td>
							<td><tr:inputText maximumLength="64" id="passPhrase"
									partialTriggers="showPassword" simple="true"
									shortDesc="#{ssms_msg['view.licenceManagement.inputtext.field_passPhrase.description']}"
									value="#{editSsmsCaBean.passPhrase}"
									secret="#{not editSsmsCaBean.showClientPassword}"
									autoComplete="off"
									immediate="true" /></td>
							<td><tr:selectBooleanCheckbox id="showPassword"
									text="#{ssms_msg['view.licenceManagement.dialog.button.showPassword.text']}"
									value="#{editSsmsCaBean.showClientPassword}"
									simple="true"
									autoSubmit="true"
									immediate="true" /></td>
						</tr>

						<tr align="left">
							<td colspan="2"><tr:outputLabel
									value="#{ssms_msg['view.licenceManagement.inputtext.field_passPhraseConfirm.text']}" />
							</td>
							<td><tr:inputText maximumLength="64"
									id="passPhraseConfirmation"
									partialTriggers="passPhrase showPassword" simple="true"
									shortDesc="#{ssms_msg['view.licenceManagement.inputtext.field_passPhraseConfirm.description']}"
									value="#{editSsmsCaBean.passPhraseConfirmation}"
									secret="#{not editSsmsCaBean.showClientPassword}"
									disabled="#{editSsmsCaBean.showClientPassword}"
									autoComplete="off"
									immediate="true" /></td>
						</tr>

						<tr align="center">
							<td colspan="5" align="center"><tr:spacer height="10"></tr:spacer>
								<tr:panelButtonBar>
									<tr:commandButton id="doOk" styleClass="ks_button_medium"
										text="#{ssms_msg['dialog.confirmation.button.OK']}"
										action="#{editSsmsCaBean.action_changePassword}"
										immediate="false">
									</tr:commandButton>
									<tr:commandButton id="doNo" styleClass="ks_button_medium"
										text="#{ssms_msg['application.text.close']}"
										action="#{editSsmsCaBean.action_cancel}" immediate="true">
									</tr:commandButton>
								</tr:panelButtonBar></td>
						</tr>

					</table>
				</tr:form>
		</center>
	</tr:document>
</f:view>
