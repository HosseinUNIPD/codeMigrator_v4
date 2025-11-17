<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>

<!-- This is a licenceConfirmation dialog. To use with the dialog framework from Trinidad -->
<f:view locale="#{localeBean.locale}">
	<tr:document>
		<center>
			<p class="conf_text">
				<h:outputText value="#{ssms_msg['view.licenceConfirmationManagement.header.text']}"/>
			</p>

		<div class="scrollcontainer" style="height: 350px;">
			<tr:table id="modules"
				value="#{licenceConfirmationBean.differences}" var="module" width="100%">
				<tr:column>
					<h:outputText value="#{ssms_msg[module.changeGradeResKey]}"/>
				</tr:column>
				<tr:column headerText="#{ssms_msg['view.licenceConfirmationManagement.table.module']}">
					<h:outputText value="#{module.name}" />
				</tr:column>
				<tr:column headerText="#{ssms_msg['view.licenceConfirmationManagement.table.restrictions']}">
					<tr:table id="restrictions" value="#{module.children}" var="difference" rendered="#{not empty module.children}" width="100%">
						<tr:column>
							<h:outputText value="#{ssms_msg[difference.changeGradeResKey]}" />
						</tr:column>
						<tr:column
							headerText="#{ssms_msg['view.licenceConfirmationManagement.table.restriction']}">
							<h:outputText value="#{difference.name}" />
						</tr:column>
						<tr:column
							headerText="#{ssms_msg['view.licenceConfirmationManagement.table.valueold']}">
							<h:outputText value="#{difference.oldValue}" />
						</tr:column>
						<tr:column
							headerText="#{ssms_msg['view.licenceConfirmationManagement.table.valuenew']}">
							<h:outputText value="#{difference.newValue}" />
						</tr:column>
					</tr:table>
				</tr:column>
			</tr:table>
		</div>
		
		<tr:form id="confirmationForm">
			<tr:panelButtonBar>
				<tr:commandButton id="doOk" styleClass="ks_button_medium"
					text="#{ssms_msg['dialog.confirmation.button.ok']}"
					action="#{licenceConfirmationBean.ok}" immediate="true">
				</tr:commandButton>
				<tr:commandButton id="doNo" styleClass="ks_button_medium"
					text="#{ssms_msg['dialog.confirmation.button.no']}"
					action="#{licenceConfirmationBean.cancel}" immediate="true">
				</tr:commandButton>
			</tr:panelButtonBar>
		</tr:form></center>
	</tr:document>
</f:view>