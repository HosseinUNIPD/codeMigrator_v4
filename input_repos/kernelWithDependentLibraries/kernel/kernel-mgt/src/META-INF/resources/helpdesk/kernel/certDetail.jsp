<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://java.sun.com/jstl/core" prefix="c"%>

<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<tr:form usesUpload="true">
			<div>
				<div class="profile_detail_head">
					<h:outputFormat
						value="#{ssms_msg['view.certManagement.detail.title']}">
					</h:outputFormat>
				</div>

				<div class="cert_detail">
					<table cellpadding="0" cellspacing="0" border="0" class="cert_detail_table" width="98%" align="center">
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.issuerDN']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.issuerDN}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.subjectDN']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.subjectDN}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.certSN']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.certSN}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.notBefore']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.notBefore}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.notAfter']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.notAfter}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.profile']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.profile}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.state']}"/>
							</td>
							<td>
								<tr:outputText escape="false" value="#{ssms_msg[roleCertificateManagementBean.selectedCertificate.stateWithBlocked]}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.name']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.name}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.email']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.email}"/>
							</td>
						</tr>
						<tr>
							<td>
								<tr:outputText value="#{ssms_msg['view.certManagement.detail.role']}"/>
							</td>
							<td>
								<tr:outputText value="#{roleCertificateManagementBean.selectedCertificate.role.role}"/>
							</td>
						</tr>
					</table>

					<div class="clear_both_ext"></div>
				</div>
				<div align="center">
					<br />
					<tr:commandButton styleClass="ks_button_medium"
						text="#{ssms_msg['application.text.close']}"
						action="#{roleCertificateManagementBean.closeDetail}" useWindow="true">
					</tr:commandButton>
				</div>
			</div>
		</tr:form>
	</tr:document>
</f:view>