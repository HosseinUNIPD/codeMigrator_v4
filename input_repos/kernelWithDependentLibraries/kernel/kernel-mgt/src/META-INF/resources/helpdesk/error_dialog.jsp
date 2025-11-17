<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<tr:document>
		<center>
			<p class="conf_text">
				<tr:outputText value="#{pageFlowScope.errorMessage}" />
			</p>

			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages" partialTriggers="doCreate">
				<fs:severityMessageBox color="#cc0000" severity="error" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="blue" severity="info" />
				<div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="licence_error_form">
				<tr:panelButtonBar>
					<tr:commandButton id="doOk" styleClass="ks_button_medium"
						text="#{ssms_msg['application.text.ok']}"
						action="#{errorDialog.ok}" immediate="false"></tr:commandButton>
				</tr:panelButtonBar>
			</tr:form>
		</center>
	</tr:document>
</f:view>
