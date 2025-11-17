<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>

<!-- This is the confirmation dialog. To use with the dialog framework from Trinidad -->
<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<center>
            <p class="conf_text_small">
                <h:outputFormat value="#{pageFlowScope.confirmationMessage}" escape="false">
	                <!-- Possibility to add one parameter to the message -->
				    <f:param value="#{pageFlowScope.confirmationMessageParam}">
				    </f:param>

		        </h:outputFormat>
		    </p>
		    <tr:form id="confirmationForm">
				<tr:panelButtonBar>
					<tr:commandButton id="doOk" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.ok']}"
						action="#{confirmationBean.ok}" immediate="true">
					</tr:commandButton>
					<tr:commandButton id="doNo" styleClass="ks_button_medium"
						text="#{ssms_msg['dialog.confirmation.button.no']}"
						action="#{confirmationBean.no}" immediate="true">
					</tr:commandButton>
				</tr:panelButtonBar>
			</tr:form>
			<br>
		</center>
	</tr:document>
</f:view>