<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:subview id="content_certMan"
	rendered="#{userSession.licenceViewPermission}">
	<div class="mainPageHeader">

		<h:panelGroup styleClass="header_container_left_cm"
			rendered="#{userSession.licenceUploadPermission}">

			<table>

				<tr>
					<td><tr:panelHeader
							text="#{ssms_msg['view.licenceManagement.licence.importData.title']}"
							size="3" /></td>
				</tr>
				<tr>
					<td><tr:outputText
							value="#{ssms_msg['view.licenceManagement.licence.importData.label.xmlUpload']}">
						</tr:outputText></td>
				</tr>

				<tr>
					<td class="search_cell" valign="top"><input type="text"
						id="fileName" class="file_input_textbox" readonly="readonly" /></td>

					<td valign="top">
						<div class="file_input_div">
							<tr:image
								source="#{ssms_msg['application.icon.button.searchFile']}" />
							<tr:inputFile label=""
								value="#{licenceManagementBean.licenceFile}"
								styleClass="file_input_hidden"
								onchange="javascript: document.getElementById('fileName').value = this.value"
								shortDesc="#{ssms_msg['application.button.fileupload.description']}">
							</tr:inputFile>
						</div>
					</td>
				</tr>
				<tr>
					<td>
						<div>
							<tr:panelButtonBar>
								<tr:commandButton id="doUploadLicence"
									styleClass="ks_button_medium"
									text="#{ssms_msg['view.licenceManagement.licence.importData.button.upload.text']}"
									shortDesc="#{ssms_msg['view.licenceManagement.licence.importData.button.upload.description']}"
									partialSubmit="true" useWindow="true"
									action="#{licenceManagementBean.uploadLicenceFile}"
									windowHeight="500" windowWidth="950"
									returnListener="#{licenceManagementBean.returnLicenceConfirmation}">
									<tr:image source="#{ssms_msg['application.icon.upload']}"
										styleClass="img_border" />
								</tr:commandButton>
							</tr:panelButtonBar>
						</div>
						<div class="clear_both"></div>
					</td>
				</tr>
			</table>
		</h:panelGroup>
	</div>
	<div class="clear_both"></div>
	<tr:spacer height="14px" />
	<p>
		<tr:panelGroupLayout id="messages"
			binding="#{licenceManagementBean.messageDisplay}"
			partialTriggers="::doUploadLicence">
			<fs:severityMessageBox color="#cc0000" severity="error" />
			<div class="clear_both"></div>

			<fs:severityMessageBox color="#FF8000" severity="warn" />
			<div class="clear_both"></div>

			<fs:severityMessageBox color="blue" severity="info" />
			<div class="clear_both"></div>
		</tr:panelGroupLayout>
	</p>
	<tr:table id="componentsList"
		value="#{licenceManagementBean.licencedComponents}" var="licInfo"
		rowBandingInterval="1" rowSelection="none" rows="25"
		partialTriggers="::doUploadLicence"
		emptyText="#{ssms_msg['view.licenceManagement.table.emptyText']}">

		<tr:column
			headerText="#{ssms_msg['view.licenceManagement.table.component.id']}">
			<tr:outputText value="#{licInfo.componentID}" />
		</tr:column>

		<tr:column
			headerText="#{ssms_msg['view.licenceManagement.table.component.restriction.restrictions']}">
			<tr:column
				headerText="#{ssms_msg['view.licenceManagement.table.component.restriction.key']}"
				sortable="false">
				<tr:iterator value="#{licInfo.restrictions}" var="restric">
					<tr:outputText value="#{restric.restrictionName}" />
					<br />
				</tr:iterator>
			</tr:column>

			<tr:column
				headerText="#{ssms_msg['view.licenceManagement.table.component.restriction.value']}"
				sortable="false">
				<tr:iterator value="#{licInfo.restrictions}" var="restric">
					<tr:outputText value="#{restric.restrictionValue}" />
					<br />
				</tr:iterator>
			</tr:column>

		</tr:column>

		<tr:column
			headerText="#{ssms_msg['view.licenceManagement.table.component.expirationDate']}">
			<tr:outputText value="#{licInfo.expirationDate}" />
		</tr:column>
	</tr:table>
	<tr:spacer height="28px" />
</f:subview>

<f:subview id="content_ssmsCa"
		   rendered="#{userSession.ssmsCaManagementViewPermission}">
	<div class="clear_both"></div>
	<tr:spacer height="14px" />

	<tr>
		<td><tr:panelHeader
				text="#{ssms_msg['view.licenceManagement.ssmsCaManagement.title']}"
				size="3"  /></td>
	</tr>

	<tr:spacer height="14px" />
	<tr>
		<td><tr:outputLabel
				value="#{ssms_msg['view.licenceManagement.ssmsCaManagement.approve']}" inlineStyle="padding-left: 4px; font-size: 13px"/>
		</td>
		<tr:spacer width="7px" />
		<tr:image source="#{ssmsCaManagementBean.saved ? '/pictures/icons/ok.png' : '/pictures/icons/nok.png' }" />
	</tr>
	<tr:spacer height="14px" />

	<table>
		<h:column>
			<tr>
				<td>
					<h:outputLabel value="#{ssms_msg['view.licenceManagement.info.ssmsCaPassword']}"
								   for="CaPass" />
				</td>
				<td>
					<h:inputSecret id="CaPass" autocomplete="off"   requiredMessage="#{ssms_msg['dialog.tenant.required.caKey']}"
								   value="#{ssmsCaManagementBean.CApass}" maxlength="64"/>
					<tr:spacer width="7px" />
					<tr:commandButton id="saveCaPass" styleClass="ks_button_medium" inlineStyle="padding-top: 4px"
						text="#{ssms_msg['application.text.save']}"
						shortDesc="#{ssms_msg['view.licenceManagement.ssmsCaManagement.button.save.description']}"
						disabled="#{ssmsCaManagementBean.saved == true}"
						action="#{ssmsCaManagementBean.action_saveSsmsCa}"
						immediate="false"
						rendered="#{userSession.ssmsCaManagePermission}"/>
					<tr:spacer width="7px" />
					<tr:commandButton id="removeCaPass" styleClass="ks_button_medium" inlineStyle="padding-top: 4px"
						text="#{ssms_msg['application.text.remove']}"
						shortDesc="#{ssms_msg['view.licenceManagement.ssmsCaManagement.button.remove.description']}"
						disabled="#{ssmsCaManagementBean.saved == false}"
						action="#{ssmsCaManagementBean.action_removeSsmsCa}"
						immediate="false"
						rendered="#{userSession.ssmsCaManagePermission}"/>
				</td>
			</tr>
		</h:column>
	</table>
	<table>
		<tr>
			<td>
				<div>
					<tr:panelButtonBar>
						<tr:commandButton id="doDownloadSsmsCa"
							styleClass="ks_button_medium"
							text="#{ssms_msg['view.licenceManagement.ssmsCaManagement.button.download.text']}"
							shortDesc="#{ssms_msg['view.licenceManagement.ssmsCaManagement.button.download.description']}"
							action="#{ssmsCaManagementBean.action_downloadSsmsCa}"
							rendered="#{userSession.ssmsCaManagePermission}">
						</tr:commandButton>
					</tr:panelButtonBar>
				</div>
				<tr:spacer height="14px" />
				<div>
					<tr:panelButtonBar>
						<tr:commandButton id="doChangeSsmsCaPassword"
							styleClass="ks_button_medium"
							text="#{ssms_msg['view.licenceManagement.ssmsCaManagement.button.changePassword.text']}"
							shortDesc="#{ssms_msg['view.licenceManagement.ssmsCaManagement.button.changePassword.description']}"
							partialSubmit="true" useWindow="true"
							action="dialog:editSsmsCaDialog" windowWidth="540"
							windowHeight="300"
							rendered="#{userSession.ssmsCaManagePermission}"
							launchListener="#{editSsmsCaBean.launchListener_clean}">
						</tr:commandButton>
					</tr:panelButtonBar>
				</div>
				<div class="clear_both"></div>
			</td>
		</tr>
	</table>
</f:subview>