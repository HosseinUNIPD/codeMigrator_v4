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
	        <p class="font_white">
	            <h:outputFormat value="#{pageFlowScope.warningMessage}">
		            <!-- Possibility to add one parameter to the message -->
		            <f:param value="#{pageFlowScope.warningMessageParam}">
		            </f:param>
	            </h:outputFormat>
            </p>
        	<br /> 
            <tr:form id="confirmationForm">
	            <tr:panelButtonBar>
	                <tr:commandButton id="doContinue" styleClass="ks_button_medium"
	                    text="#{ssms_msg['dialog.confirmation.button.continue']}"
	                    action="#{confirmationBean.continueAction}" immediate="true">
	                </tr:commandButton>
				</tr:panelButtonBar>
	        </tr:form>
	    </center>
    </tr:document>
</f:view>