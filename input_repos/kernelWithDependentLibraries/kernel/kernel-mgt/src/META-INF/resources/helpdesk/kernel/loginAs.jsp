<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>


<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog" >
		<center>
			<p class="conf_text">
				<tr:outputText value="#{ssms_msg['dialog.tenantSwitch.header.text']}" />
			</p>
	
			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages">
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>
			<tr:form id="addSwitchForm">
			<tr align="left">
						<td>
							<tr:outputLabel value="#{ssms_msg['dialog.tenantSwitch.selectlabel.text']}">
							</tr:outputLabel>
						</td>
						<td colspan="2">
						<tr:selectOneChoice id="cselectedTenantId"
								simple ="true"
								unselectedLabel="#{ssms_msg['dialog.tenant.select']}"
								valueChangeListener="#{kernelTenantBean.valueChangeListener_selectedTenantId}">
								<tr:forEach items="#{kernelTenantBean.kernelTenantsSwitch}" var="kernelTenant">
									<f:selectItem itemLabel="#{kernelUtilBean.tenantIdGUI(kernelTenant)}" itemValue="#{kernelTenant.getId()}" />
								</tr:forEach>
							</tr:selectOneChoice>
						</td>
					</tr>
					<tr align="center">
						<td colspan="3" align="center"><tr:spacer height="10"></tr:spacer>
							<tr:panelButtonBar>
								<tr:commandButton id="doOk" 
									styleClass="ks_button_medium"
									text="#{ssms_msg['dialog.tenantSwitch.button.text']}"
									action="#{kernelTenantBean.completeSwitch}"
									immediate="false">
								</tr:commandButton>
								<tr:commandButton id="doCancel"  styleClass="ks_button_medium"
									text="#{ssms_msg['application.text.close']}" action="#{kernelTenantBean.action_cancelDialog}"
									immediate="true">
								</tr:commandButton>
							</tr:panelButtonBar>
							</tr:form>
		</center>
	</tr:document>
</f:view>
