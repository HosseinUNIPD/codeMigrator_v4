<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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
					<f:param value="#{pageFlowScope.confirmationMessageParam}"/>
				</h:outputFormat>
                <hr>
            </p>
            <tr:forEach items="#{kernelTenantDeletionBean.selectedTenantNames}" var="tenantId">
                <p>
                    <h:outputFormat style="font-weight: bold" value="#{tenantId}"/>
                </p>
            </tr:forEach>

			<tr:form id="confirmationForm">

				<tr:panelButtonBar>
					<tr:commandButton id="doOk" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.continue']}"
						action="#{kernelTenantDeletionBean.continueAction}"
						immediate="true">
					</tr:commandButton>
					<tr:commandButton id="doNo" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.cancel']}"
						action="#{kernelTenantDeletionBean.cancel}" immediate="true">
					</tr:commandButton>
				</tr:panelButtonBar>

			</tr:form>
		</center>
	</tr:document>
</f:view>
