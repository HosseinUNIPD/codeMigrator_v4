<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<div style="margin-top: 0px; margin-left: 0px; overflow-y: auto">
		<tr:document styleClass="modal_dialog">
			<center>
				<p class="conf_text">
					<tr:outputText
						value="#{ssms_msg['dialog.serverSSLCert.input.header']}" />
				</p>

				<tr:panelGroupLayout id="messages">
					<fs:severityMessageBox color="#cc0000" severity="error" />
					<div class="clear_both"></div>

					<fs:severityMessageBox color="#FF8000" severity="warn" />
					<div class="clear_both"></div>

					<fs:severityMessageBox color="blue" severity="info" />
					<div class="clear_both"></div>
				</tr:panelGroupLayout>
			</center>

			<tr:form id="serverSSLCertForm" usesUpload="true">
			
				<table align="center" class="left-align">
					<tr align="left">
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.serverSSLCert.input.pkcs10File']}"
							                inlineStyle="min-width: 250px" />
						</td>
						<td class="search_cell">
							<input type="text" id="fileName_pkcs10" class="file_input_textbox" readonly="readonly" />
						</td>
						<td>
							<div class="file_input_div">
								<tr:image source="#{ssms_msg['application.icon.button.searchFile']}" />
								<tr:inputFile label=""
									value="#{serverSSLCertificateCreationBean.pkcs10File}"
									styleClass="file_input_hidden"
									onchange="javascript: document.getElementById('fileName_pkcs10').value = this.value"
									shortDesc="#{ssms_msg['application.button.fileupload.description']}">
								</tr:inputFile>
							</div>
						</td>
					</tr>
					<tr>
						<td>
							<tr:outputLabel
									value="#{ssms_msg['dialog.serverSSLCert.input.caPassphrase.text']}"
									rendered="#{not ssmsCaManagementBean.saved}"/>
						</td>
						<td colspan="2">
							<tr:inputText maximumLength="256" id="caPassPhrase"
								simple="true"
								shortDesc="#{ssms_msg['dialog.serverSSLCert.input.caPassphrase.description']}"
								value="#{serverSSLCertificateCreationBean.caPassPhrase}"
								secret="true"
								autoComplete="off"
								immediate="true"
								partialTriggers="certProfile"
								rendered="#{not ssmsCaManagementBean.saved}"/>
						</td>
					</tr>
					<tr>
						<td colspan="3">
							
							<tr:spacer height="10">
							</tr:spacer>
							
							<tr:panelButtonBar
								halign="center">
								<tr:commandButton id="doCreateCertificate"
									styleClass="ks_button_medium"
									text="#{ssms_msg['dialog.serverSSLCert.button.create.text']}"
									shortDesc="#{ssms_msg['dialog.serverSSLCert.button.create.description']}"
									partialSubmit="false"
									action="#{serverSSLCertificateCreationBean.action_createServerSSLCertificate}"
									disabled="#{not userSession.serverSSLCreatePermission}"
									useWindow="true" windowHeight="700" windowWidth="1000">
									<tr:image source="#{ssms_msg['application.icon.upload']}"
										styleClass="img_border" />
								</tr:commandButton>
								<tr:commandButton id="doDownloadCertificate"
									styleClass="ks_button_medium"
									text="#{ssms_msg['dialog.serverSSLCert.button.download.text']}"
									shortDesc="#{ssms_msg['dialog.serverSSLCert.button.download.description']}"
									action="#{serverSSLCertificateCreationBean.action_downloadServerSSLCertificate}"
									disabled="#{not serverSSLCertificateCreationBean.certificateCreated or not userSession.serverSSLCreatePermission}" />
								<tr:commandButton id="doClose" styleClass="ks_button_medium"
									text="#{ssms_msg['application.text.close']}"
									action="#{serverSSLCertificateCreationBean.action_closeDialog}"
									immediate="true" />
							</tr:panelButtonBar>
						</td>
					</tr>
				</table>
			</tr:form>
		</tr:document>
	</div>
</f:view>
