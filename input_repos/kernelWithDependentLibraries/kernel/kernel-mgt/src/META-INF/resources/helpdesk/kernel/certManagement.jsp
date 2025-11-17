<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<f:subview id="content_certMan"
	rendered="#{userSession.operatorViewPermission}">

	<f:loadBundle
		basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt"
		var="msgMgt" />

	<div class="mainPageHeader">
		<div class="header_container_left">
			<tr:panelHeader text="#{ssms_msg['view.certManagement.table.header']}">
			</tr:panelHeader>
			<div> </div>
		</div>
		<div class="middlebox">
			<tr:commandButton id="doCreateServerSSLCertificate" styleClass="ks_button_xlarge"
				text="#{ssms_msg['view.certManagement.button.createServerSSLCert.text']}"
				shortDesc="#{ssms_msg['view.certManagement.button.createServerSSLCert.description']}"
				action="dialog:createServerSSLCert"
				partialSubmit="true"
				useWindow="true" windowWidth="600" windowHeight="300"
				launchListener="#{serverSSLCertificateCreationBean.launchListener_createServerSSL}"
				returnListener="#{serverSSLCertificateCreationBean.returnListener_createServerSSL}"
				rendered="#{userSession.serverSSLCreatePermission}" >
			</tr:commandButton>
		</div>
	</div>
	<div class="clear_both"></div>
	
	<tr:panelGroupLayout id="messages"
		partialTriggers="certificateTable:doAddOperator1 certificateTable:doAddOperator2 certificateTable:removeCertButton1 certificateTable:removeCertButton2 certificateTable:blockCertButton1 certificateTable:blockCertButton2 certificateTable:reactivateCertButton1 certificateTable:reactivateCertButton2 certificateTable:changeOperator">
		<fs:severityMessageBox color="#cc0000" severity="error" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#FF8000" severity="warn" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="blue" severity="info" />
		<div class="clear_both"></div>
	</tr:panelGroupLayout>
	<tr:spacer height="14px" />
	<tr:table id="certificateTable" rows="#{pagerBean.pageSize}" rowSelection="#{(userSession.operatorManagePermission)? 'multiple':'none'}"
		value="#{roleCertificateManagementBean.certificateEntries}" var="cert"
		binding="#{roleCertificateManagementBean.roleCertificateTable}"
		emptyText="#{ssms_msg['view.certManagement.table.empty']}"
		partialTriggers="doAddOperator1 doAddOperator2 blockCertButton1 blockCertButton2 reactivateCertButton1 reactivateCertButton2 changeOperator">
		<c:set var="showall" scope="page" value="#{userSession.operatorManagePermission}" />

		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle">
				<c:if test="${showall}"> 
				<input type="checkbox" id="checkboxSelectAll"
					onmousedown="_uixt_index_ssms_index_certroles_content_certMan_certificateTable.multiSelect(!this.checked);return false;"/>
				<tr:outputText value="#{ssms_msg['component.table.text.all']}"/>
				</c:if>
				<div class="check_positioner">
					<table>
						<tr>
							<td><tr:panelButtonBar styleClass="button_bar">
							
								<tr:commandButton id="doAddOperator1"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.addOperator.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.addOperator.description']}"
									partialSubmit="true" action="dialog:editOperatorDialog"
									useWindow="true" windowWidth="600" windowHeight="400"
									rendered="#{userSession.operatorManagePermission}"
									launchListener="#{editOperatorBean.launchListener_clean}"
									returnListener="#{editOperatorBean.checkUpdate}">
									<tr:setActionListener from="false" to="#{editOperatorBean.editMode}" />
								</tr:commandButton>
								
								<tr:commandButton id="removeCertButton1"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.removeCert.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.removeCert.description']}"
									partialSubmit="true" useWindow="true" windowWidth="400"
									windowHeight="150"
									action="#{roleCertificateManagementBean.removeCheck}"
									rendered="#{userSession.operatorManagePermission}"
									returnListener="#{roleCertificateManagementBean.removeCertificate}">
									<tr:setActionListener
										from="#{ssms_msg['view.certManagement.button.remove.confirmation.text']}"
										to="#{pageFlowScope.confirmationMessage}" />
								</tr:commandButton>

								<tr:commandButton id="blockCertButton1"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.blockCert.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.blockCert.description']}"
									partialSubmit="true"
									action="#{roleCertificateManagementBean.blockCertificate}"
									rendered="#{userSession.operatorManagePermission}">
								</tr:commandButton>

								<tr:commandButton id="reactivateCertButton1"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.unblockCert.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.unblockCert.description']}"
									partialSubmit="true"
									action="#{roleCertificateManagementBean.unblockCertificate}"
									rendered="#{userSession.operatorManagePermission}">
								</tr:commandButton>

							</tr:panelButtonBar></td>
						</tr>
					</table>
				</div>
			</tr:panelHorizontalLayout>
		</f:facet>
		<tr:column width="20" align="center">
			<!-- if no action for this application, then display a transparent picture (for IE)
			REVIEW HIGH: certSN not sufficient -->
			<tr:image
				source="#{(empty roleCertificateManagementBean.certResults[cert.normalizedCertSN]) ? ssms_msg['application.icon.none'] : ssms_msg[roleCertificateManagementBean.certResults[cert.normalizedCertSN].path]}"
				shortDesc="#{(empty roleCertificateManagementBean.certResults[cert.normalizedCertSN]) ? '' : kernelUtilBean.resolveArguments(ssms_msg[roleCertificateManagementBean.certResults[cert.normalizedCertSN].comment], roleCertificateManagementBean.certResults[cert.normalizedCertSN].args)}" />
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.name']}" action="#{pagerBean.setSortingName('name')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'name'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- user ID -->
			<tr:outputText value="#{cert.name}" truncateAt="30"/>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.role']}" action="#{pagerBean.setSortingName('role.role')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'role.role'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- role -->
			<tr:outputText value="#{msgMgt[cert.role.role]}"/>
		</tr:column>
		<tr:column headerText="#{ssms_msg['view.certManagement.table.state']}">
			<!-- status -->
			<tr:outputText escape="false"
				value="#{ssms_msg[cert.stateWithBlocked]}" />
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.notBefore']}" action="#{pagerBean.setSortingName('notBefore')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'notBefore'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- not Before -->
			<tr:outputText value="#{cert.notBefore}">
				<tr:convertDateTime locale="#{facesContext.viewRoot.locale}" type="#{'both'}" />
			</tr:outputText>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.notAfter']}" action="#{pagerBean.setSortingName('notAfter')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'notAfter'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- not After -->
			<tr:outputText value="#{cert.notAfter}">
				<tr:convertDateTime locale="#{facesContext.viewRoot.locale}" type="#{'both'}" />
			</tr:outputText>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.subjectDN']}" action="#{pagerBean.setSortingName('normalizedSubjectDN')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'normalizedSubjectDN'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- subject DN -->
			<tr:outputText value="#{cert.normalizedSubjectDN}"></tr:outputText>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.certSN']}" action="#{pagerBean.setSortingName('normalizedCertSN')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'normalizedCertSN'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- the serial number -->
			<tr:outputText value="#{cert.normalizedCertSN}"></tr:outputText>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.lastUsed']}" action="#{pagerBean.setSortingName('lastUsed')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'lastUsed'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<!-- last login date -->
			<tr:outputText value="#{cert.lastUsed}">
				<tr:convertDateTime locale="#{facesContext.viewRoot.locale}" type="#{'both'}" />
			</tr:outputText>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.certManagement.table.failedLogins']}" action="#{pagerBean.setSortingName('failedLogins')}" immediate="true" styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && roleCertificateManagementBean.sortBy == 'failedLogins'}" source="#{roleCertificateManagementBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{cert.failedLogins}"></tr:outputText>
		</tr:column>

		<tr:column
			headerText="#{ssms_msg['view.certManagement.table.actions']}">
			<tr:panelHorizontalLayout>
				<tr:commandLink id="changeOperator"
					shortDesc="#{ssms_msg['view.certManagement.table.button.changeOperator.description']}"
					partialSubmit="true"
					action="#{roleCertificateManagementBean.action_editOperatorDialog}"
					useWindow="true" windowWidth="600" windowHeight="400"
					rendered="#{userSession.operatorManagePermission}"
					returnListener="#{editOperatorBean.checkUpdate}">
					<tr:setActionListener from="#{cert}"
						to="#{roleCertificateManagementBean.selectedCertificate}" />
					<tr:setActionListener from="#{cert}"
						to="#{editOperatorBean.certificateDataObject}" />
					<tr:setActionListener from="true" to="#{editOperatorBean.editMode}" />
					<tr:setActionListener from="false" to="#{editOperatorBean.reNew}" />
					<tr:image source="/pictures/icons/16/notebook_edit.png"
						styleClass="img_border" />
				</tr:commandLink>
				<tr:commandLink id="downloadCert"
					shortDesc="#{ssms_msg['view.certManagement.button.downloadX509Certificate.description']}"
					rendered="#{userSession.ssmsOperatorCertDownloadPermission and cert.valid}">
					<tr:image source="/pictures/icons/16/certificate_down.png"
						styleClass="img_border_mleft" />
					<tr:setActionListener from="#{cert.certSN}"
						to="#{roleCertificateManagementBean.selectedCertSN}" />
					<tr:setActionListener from="#{cert.issuerDN}"
						to="#{roleCertificateManagementBean.selectedIssuerDN}" />
					<tr:setActionListener from="#{cert}"
						to="#{roleCertificateManagementBean.selectedCertificate}" />
					<tr:fileDownloadActionListener
						filename="#{cert.name}-#{cert.certSN}.p12"
						contentType="application/force-download;"
						method="#{roleCertificateManagementBean.download}" />
				</tr:commandLink>
				<tr:commandLink id="doRenewCert"
					shortDesc="#{ssms_msg['view.certManagement.table.button.renew.description']}"
					partialSubmit="true" immediate="true"
					rendered="#{userSession.operatorManagePermission}" useWindow="true"
					windowWidth="600" windowHeight="400"
					action="#{roleCertificateManagementBean.action_editOperatorDialog}"
					returnListener="#{editOperatorBean.checkUpdate}">
					<tr:setActionListener from="#{cert}"
						to="#{roleCertificateManagementBean.selectedCertificate}" />
					<tr:setActionListener from="#{cert}"
						to="#{editOperatorBean.certToRenew}" />
					<tr:setActionListener from="true"
						to="#{editOperatorBean.reNew}" />
					<tr:setActionListener from="false"
						to="#{editOperatorBean.editMode}" />	
					<tr:image source="/pictures/icons/16/certificate_refresh.png"
						styleClass="img_border_mleft" />
				</tr:commandLink>
				<tr:commandLink id="doViewDetail"
					shortDesc="#{ssms_msg['view.certManagement.table.button.detail.description']}"
					partialSubmit="true" useWindow="true" windowHeight="380"
					windowWidth="640" action="#{roleCertificateManagementBean.action_certDetail}"
					returnListener="#{roleCertificateManagementBean.returnDetail}"
					rendered="#{userSession.operatorViewPermission}">
					<tr:setActionListener from="#{cert}"
						to="#{roleCertificateManagementBean.selectedCertificate}" />
					<tr:image source="/pictures/icons/16/document_certificate.png"
						styleClass="img_border_mleft" />
				</tr:commandLink>
			</tr:panelHorizontalLayout>
		</tr:column>

		<f:facet name="footer">
			<tr:panelHorizontalLayout valign="middle">
				<c:if test="${showall}"> 			
				<input type="checkbox" id="checkboxSelectAll2"
					onmousedown="_uixt_index_ssms_index_certroles_content_certMan_certificateTable.multiSelect(!this.checked);return false;"/>
				<tr:outputText value="#{ssms_msg['component.table.text.all']}"/>
				</c:if>
				<div class="check_positioner">
					<table>
						<tr>
							<td><tr:panelButtonBar>
								<tr:commandButton id="doAddOperator2"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.addOperator.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.addOperator.description']}"
									partialSubmit="true" action="dialog:editOperatorDialog"
									useWindow="true" windowWidth="600" windowHeight="400"
									rendered="#{userSession.operatorManagePermission}"
									launchListener="#{editOperatorBean.launchListener_clean}"
									returnListener="#{editOperatorBean.checkUpdate}">
									<tr:setActionListener from="false" to="#{editOperatorBean.editMode}" />
								</tr:commandButton>
								
								<tr:commandButton id="removeCertButton2"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.removeCert.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.removeCert.description']}"
									partialSubmit="true" useWindow="true" windowHeight="150"
									windowWidth="450"
									action="#{roleCertificateManagementBean.removeCheck}"
									rendered="#{userSession.operatorManagePermission}"
									returnListener="#{roleCertificateManagementBean.removeCertificate}">
									<tr:setActionListener
										from="#{ssms_msg['view.certManagement.button.remove.confirmation.text']}"
										to="#{pageFlowScope.confirmationMessage}" />
								</tr:commandButton>

								<tr:commandButton id="blockCertButton2"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.blockCert.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.blockCert.description']}"
									partialSubmit="true"
									action="#{roleCertificateManagementBean.blockCertificate}"
									rendered="#{userSession.operatorManagePermission}">
								</tr:commandButton>

								<tr:commandButton id="reactivateCertButton2"
									styleClass="ks_button_large"
									text="#{ssms_msg['view.certManagement.button.unblockCert.text']}"
									shortDesc="#{ssms_msg['view.certManagement.button.unblockCert.description']}"
									partialSubmit="true"
									action="#{roleCertificateManagementBean.unblockCertificate}"
									rendered="#{userSession.operatorManagePermission}">
								</tr:commandButton>
							</tr:panelButtonBar></td>
						</tr>
					</table>
				</div>
			</tr:panelHorizontalLayout>
		</f:facet>
	</tr:table>

	<tr:panelGroupLayout binding="#{pagerBean.pagerData}" partialTriggers="test">
		<jsp:include page="pager.jsp"/>
	</tr:panelGroupLayout>

</f:subview>