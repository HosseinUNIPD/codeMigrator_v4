<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>

<!-- This is the confirmation dialog. To use with the dialog framework from Trinidad -->
<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<center>
		<p class="conf_text">
			<tr:outputText value="#{ssms_msg['view.certManagement.dialog.ca.pwd.text']}" />
		</p>
		<tr:form id="caPwdForm">
			<tr:inputText secret="true" autoComplete="off" required="true"
				value="#{roleCertificateCreatorBean.signerKeyPass}"
				showRequired="false" />
				<p />
			<tr:panelButtonBar>
				<tr:commandButton id="doOk" styleClass="ks_button_medium"
					text="#{ssms_msg['dialog.confirmation.button.continue']}"
					action="#{roleCertificateCreatorBean.ok}" immediate="false"></tr:commandButton>
				<tr:commandButton id="doNo" styleClass="ks_button_medium"
					text="#{ssms_msg['dialog.confirmation.button.cancel']}"
					action="#{roleCertificateCreatorBean.no}" immediate="true"></tr:commandButton>
			</tr:panelButtonBar>
		</tr:form></center>
	</tr:document>
</f:view>