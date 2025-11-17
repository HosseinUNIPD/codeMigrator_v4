<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog" >
		<center>
			<p class="conf_text">
				<tr:outputText value="#{ssms_msg['dialog.tenant.add.input.header']}" rendered="#{kernelTenantBean.mode == 'ADD'}" />
				<tr:outputText value="#{ssms_msg['dialog.tenant.edit.input.header']}" rendered="#{kernelTenantBean.mode == 'EDIT'}" />
			</p>
	
			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages" partialTriggers="doSaveTenant"> 
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="tenantDialogForm">
				
				<table>
					<tr>
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.tenant.input.tenantId.description']}" />
						</td>
						<td>
						    <h:inputText
                                    id="newTenantId" maxlength="64"
                                    value="#{kernelTenantBean.kernelTenantOperator.kernelTenant.tenantId}"
                                    size="33" required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.tenantId']}"
                                    disabled="#{not userSession.tenantManagePermission}" validatorMessage="#{ssms_msg['dialog.tenant.error.invalid.tenantId']}">
					        	<tr:validateRegExp pattern="#{'[a-zA-Z0-9-]+'}"/>
					        </h:inputText>
						</td>
					</tr>
					<h:column rendered="#{kernelTenantBean.kernelTenantOperator.kernelTenant.master == 'false'}">
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['application.certificate.shared']}" 
								for="tenantShared" />
						</td>
						<td>
							<h:selectBooleanCheckbox id="tenantShared" value="#{kernelTenantBean.kernelTenantOperator.kernelTenant.shared}"/>
					</tr>
					</h:column>
					<h:column  rendered="#{kernelTenantBean.defaultFlagModificationAllowed}">
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['view.tenants.table.defaultTenant']}" 
								for="defaultTenant" />
						</td>
						<td>
							<h:selectBooleanCheckbox id="defaultTenant"
								value="#{kernelTenantBean.kernelTenantOperator.kernelTenant.defaultTenant}"/>
					</tr>
					</h:column>
					<tr>
						<td>
							<div style="margin-top: 5em;"></div>
						</td>
						<td>
							<div style="margin-top: 25px">
								<h:outputLabel value="#{ssms_msg['SUPER_ADMIN']}" styleClass="header4"/>
							</div>
						</td>
					</tr>
					<h:column rendered="#{kernelTenantBean.mode == 'ADD'}">
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['application.certificate.commonName']}"
								for="sslCommonName" />
						</td>
						<td>
							<h:inputText id="sslCommonName" size="40" maxlength="64"
								disabled="#{kernelTenantBean.mode == 'EDIT'}" required="true"
								requiredMessage="#{ssms_msg['dialog.tenant.required.commonName']}"
								value="#{kernelTenantBean.kernelTenantOperator.operator.commonName}">
							</h:inputText>
					</tr>
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['application.certificate.organization']}" 
								for="sslOrganization" />
						</td>
						<td>
							<h:inputText id="sslOrganization" size="40" maxlength="65" required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.organization']}"
								disabled="#{kernelTenantBean.mode == 'EDIT'}" value="#{kernelTenantBean.kernelTenantOperator.operator.organization}" />
						</td>
					</tr>
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['application.certificate.countryCode']}" 
								for="sslCountryCode" />
						</td>
						<td>
							<h:inputText id="sslCountryCode" size="2" required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.countryCode']}"
								disabled="#{kernelTenantBean.mode == 'EDIT'}" maxlength="2" value="#{kernelTenantBean.kernelTenantOperator.operator.countryCode}" />
						</td>
					</tr>
					</h:column>

					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['view.certificates.ssl.popup.input.email']}" 
								for="email" />
						</td>
						<td>
							<h:inputText id="email" size="40" maxlength="32" required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.email']}"
								value="#{kernelTenantBean.kernelTenantOperator.kernelTenant.contactEmail}" />
						</td>
					</tr>
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['view.certificates.ssl.popup.input.phone']}" 
								for="phone" />
						</td>
						<td>
							<h:inputText id="phone" size="40" maxlength="32" required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.phone']}"
								value="#{kernelTenantBean.kernelTenantOperator.kernelTenant.contactPhone}" />
						</td>
					</tr>
					<h:column rendered="#{kernelTenantBean.mode == 'ADD'}">
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['view.certificates.ssl.popup.input.transportKeyPass']}" 
								for="sslP12Pass" />
						</td>
						<td>
							<h:inputSecret id="sslP12Pass" autocomplete="off"  required="true"
								requiredMessage="#{ssms_msg['dialog.tenant.required.transportKey']}"
								value="#{kernelTenantBean.kernelTenantOperator.operator.passPhrase}" />
						</td>
					</tr>
					<tr>
						<td>
							<h:outputLabel 
								value="#{ssms_msg['view.certificates.ssl.popup.input.confirmTransport']}" 
								for="sslP12ConfirmPass" />
						</td>
						<td>
							<h:inputSecret id="sslP12ConfirmPass" autocomplete="off" required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.confirmPassphrase']}"
								value="#{kernelTenantBean.kernelTenantOperator.operator.confirmPassPhrase}" />
						</td>
					</tr>
					<tr>
						<td>
						</td>
					</tr>
					<tr>
						<td>
							<h:outputLabel value="#{ssms_msg['view.certificates.ssl.popup.input.caPassphrase']}" 
								for="sslCaPass"  rendered="#{not ssmsCaManagementBean.saved}"/>
						</td>
						<td>
							<h:inputSecret id="sslCaPass" autocomplete="off"  required="true" requiredMessage="#{ssms_msg['dialog.tenant.required.caKey']}"
								value="#{kernelTenantBean.kernelTenantOperator.operator.caKeyStorePassphrase}" rendered="#{not ssmsCaManagementBean.saved}" maxlength="64"/>
						</td>
					</tr>
					</h:column>
					<tr><td colspan="2"></td></tr>
					<tr><td colspan="2" align="center">
						<tr:panelButtonBar>
							<tr:commandButton id="doAddTenant" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.tenant.button.add']}"
								rendered="#{userSession.tenantManagePermission && kernelTenantBean.mode == 'ADD'}"
								action="#{kernelTenantBean.action_addTenant}"
								immediate="false"
							    onclick="showLoadingScreen(this)"
							/>
							<tr:commandButton id="doSaveTenant" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.tenant.button.save']}"
								rendered="#{userSession.tenantManagePermission && kernelTenantBean.mode == 'EDIT'}"
								action="#{kernelTenantBean.action_saveTenant}"
								onclick="showLoadingScreen(this)"
								useWindow="true" windowHeight="150" windowWidth="400"
								immediate="false"
								partialSubmit="false"
							    returnListener="#{kernelTenantBean.returnListener_saveTenant}">
								<tr:setActionListener
											from="#{ssms_msg['dialog.tenant.save.confirmation']}"
											to="#{pageFlowScope.confirmationMessage}" />
							</tr:commandButton>
							<tr:commandButton id="doCancel" styleClass="ks_button_medium"
								text="#{ssms_msg['application.text.close']}"
								action="#{kernelTenantBean.action_cancelDialog}" immediate="true" />
						</tr:panelButtonBar>
					</td></tr>
				</table>
			</tr:form>
		</center>
	</tr:document>

	<jsp:include page="../loader.jsp" />

</f:view>
