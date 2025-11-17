<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<center>
			<p class="conf_text">
				<tr:outputText value="#{textresource_msg['dialog.addLanguage.input.header']}" />
			</p>

			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages" partialTriggers="doAddLanguage">
				<fs:severityMessageBox color="#cc0000" severity="error" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="#FF8000" severity="warn" />
				<div class="clear_both"></div>

				<fs:severityMessageBox color="blue" severity="info" />
				<div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="addLanguageForm">

				<table>
					<tr>
						<td><tr:outputLabel value="#{textresource_msg['view.dbTextResource.select.language.label']}">
							</tr:outputLabel></td>
						<td><tr:selectOneChoice simple="true" id="selectedLanguage" value="#{dbTextLanguageBeanKernel.selectedLanguage}"
								styleClass="selectedLanguage" autoSubmit="true" partialTriggers="doAddLanguage"
								valueChangeListener="#{dbTextLanguageBeanKernel.valueChangeListener_selectedLanguage}">
								<f:selectItem itemValue="#{dbTextLanguageBeanKernel.defaultSelectedConstant}"
									itemLabel="#{textresource_msg['view.dbTextResource.select.language.select']}" />
								<tr:forEach items="#{dbTextLanguageBeanKernel.availableLanguages}" var="lng">
									<f:selectItem itemLabel="#{lng}" itemValue="#{lng}" />
								</tr:forEach>
							</tr:selectOneChoice></td>
					</tr>
					<tr>
						<td><tr:outputLabel value="#{textresource_msg['view.dbTextResource.select.language.iso']}">
							</tr:outputLabel></td>
						<td><tr:outputLabel value="#{dbTextLanguageBeanKernel.selectedLanguageCode}" partialTriggers="selectedLanguage">
							</tr:outputLabel></td>
					</tr>

					<tr>
						<td colspan="2"></td>
					</tr>
					<tr>
						<td colspan="2" align="center"><tr:panelButtonBar>
								<tr:commandButton id="doAddLanguage" styleClass="ks_button_medium"
									text="#{textresource_msg['dialog.addLanguage.button.add']}" rendered="#{userSession.dbTextManagePermission}"
									action="#{dbTextLanguageBeanKernel.action_addLanguage}" immediate="false">
								</tr:commandButton>
								<tr:commandButton id="doCancel" styleClass="ks_button_medium"
									text="#{textresource_msg['dialog.button.cancel']}" action="#{dbTextLanguageBeanKernel.action_cancelDialog}"
									immediate="true">
								</tr:commandButton>
							</tr:panelButtonBar></td>
					</tr>
				</table>
			</tr:form>
		</center>
	</tr:document>
</f:view>
