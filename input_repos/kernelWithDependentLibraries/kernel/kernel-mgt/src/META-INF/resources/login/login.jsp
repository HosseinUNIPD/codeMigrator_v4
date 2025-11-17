<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>

<f:view locale="#{localeBean.locale}">
	<tr:document title="#{ssms_msg['application.branding.name']}" styleClass="ks_body" initialFocusId="operatorName">
		<f:facet name="metaContainer">
			<tr:group id="metaContainer">
				<meta http-equiv="X-UA-Compatible" content="IE=EmulateIE9" />
			</tr:group>
		</f:facet>
		<tr:form id="globalForm" defaultCommand="doLogin">
			<table style="width: 100%">
				<tr>
					<td><tr:image inlineStyle="vertical-align: middle; width: 48px; height: 48px" source="/pictures/ssms_48.png" />
						&nbsp; <h:outputText value="#{ssms_msg['application.branding.bannerText']}" styleClass="header1"
							style="vertical-align: middle; color: #{moduleNavigationBean.bannerColor}" /></td>

					<td style="text-align: left;"><tr:statusIndicator styleClass="visibleindicator" /></td>

					<td><h:outputText styleClass="header3" rendered="#{permissionEscape.testInstallation}"
							value="#{ssms_msg['message.test.installation']}" /></td>
					<td style="text-align: right;">
						<div style="text-align: right; vertical-align: bottom;">
							<tr:commandLink id="changeLocaleDe" shortDesc="DE" action="#{operatorLoginBean.changeDe}">
								<tr:image source="#{ssms_msg['changeLocal.icon.de']}" inlineStyle="border:0px;" />
							</tr:commandLink>
							<tr:commandLink id="changeLocaleEn" shortDesc="EN" action="#{operatorLoginBean.changeEn}">
								<tr:image source="#{ssms_msg['changeLocal.icon.en']}" inlineStyle="border:0px;margin-left: 10px;" />
							</tr:commandLink>
						</div>
					</td>
					<td style="text-align: right; width: 150px">
						<div class="header6">
							<h:commandButton style="vertical-align: middle" image="/pictures/logo.png" action="#{operatorLoginBean.restart}" />
						</div>
					</td>
				</tr>
			</table>

			<tr:panelPage>
				<f:facet name="navigation2">
					<tr:navigationPane hint="bar" styleClass="nav_bar">&nbsp;
					</tr:navigationPane>
				</f:facet>
			</tr:panelPage>

			<center>
				<tr:spacer height="60px" />
				<tr:panelBox styleClass="modal_dialog" contentStyle="border-width:0px"
					inlineStyle="border-width:2px;border-color:#778899">
					<tr:panelHeader text="#{ssms_msg['view.login.header']}" />
					<tr:panelGroupLayout id="messages" binding="#{operatorLoginBean.messageDisplay}" partialTriggers="doLogin"
						styleClass="messagePlaceholder">
						<fs:severityMessageBox color="#cc0000" severity="error" />
						<fs:severityMessageBox color="#FF8000" severity="warn" />
						<fs:severityMessageBox color="blue" severity="info" />
					</tr:panelGroupLayout>
					<tr:panelHorizontalLayout halign="left" rendered="#{operatorLoginBean.enableOperatorCredentialAuthentication}">
						<tr:outputLabel value="#{ssms_msg['view.login.text']}" />
					</tr:panelHorizontalLayout>
					<tr:spacer height="10px" />
					<tr:panelFormLayout rows="6" labelAlignment="start" rendered="#{operatorLoginBean.enableOperatorCredentialAuthentication}">
						<tr:inputText label="#{ssms_msg['view.login.tenantId']}" simple="false" id="tenantName"
							value="#{operatorLoginBean.tenantName}" columns="50" maximumLength="81" />
						<tr:spacer height="5px" />
						<tr:inputText label="#{ssms_msg['view.login.operatorName']}" simple="false" id="operatorName"
							value="#{operatorLoginBean.operatorName}" columns="50" maximumLength="81" />
						<tr:spacer height="5px" />
						<tr:inputText label="#{ssms_msg['view.login.password']}" secret="true" simple="false" id="password"
							value="#{operatorLoginBean.password}" columns="50" maximumLength="256" />
						<tr:spacer height="10px" />
						<f:facet name="footer">
							<tr:panelButtonBar halign="right">
								<tr:commandButton id="doLogin" styleClass="ks_button_medium" text="#{ssms_msg['view.login.login']}"
									action="#{operatorLoginBean.action_login}" immediate="false">
								</tr:commandButton>
							</tr:panelButtonBar>
						</f:facet>
					</tr:panelFormLayout>
					
					<tr:panelHorizontalLayout halign="left" rendered="#{operatorLoginBean.enableOperatorCredentialAuthentication == false}" >
						<tr:outputLabel value="#{ssms_msg['view.login.mgs.notAllowed']}" styleClass="warning3" />
					</tr:panelHorizontalLayout>
					
					
				</tr:panelBox>
			</center>
		</tr:form>
		<!-- set the default input focus -->
		<script>
			window.onload = function() {
				var operatorName = document.getElementById('tenantName');
				if (!operatorName.value) {
					operatorName.focus();
				} else {
					document.getElementById('password').focus();
				}
			}
		</script>
	</tr:document>
</f:view>
