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
	
			<div class="clear_both"></div>

			<tr:panelGroupLayout id="messages">
			    <fs:severityMessageBox color="#cc0000" severity="error" />
			    <div class="clear_both"></div>
			    
				<fs:severityMessageBox color="#FF8000" severity="warn" />
			    <div class="clear_both"></div>
		
			    <fs:severityMessageBox color="blue" severity="info" />
			    <div class="clear_both"></div>
			</tr:panelGroupLayout>

			<tr:form id="userDialogForm">

				<div>
					<div class="profile_detail_head">
						<h:outputFormat  
							value="#{ssms_msg['dialog.tenant.utilization']} for (#{kernelTenantBean.getTenantIdFromStatistics()})">
						</h:outputFormat>
					</div>
					<tr:table width="98%"
						value="#{kernelTenantBean.tenantStatistics}" var="tenantStatistic" >
						<tr:column>
							<tr:outputText value="#{ssms_msg[tenantStatistic.utilizationType]}" />
						</tr:column>
						
						<tr:column>
							<tr:outputText value="#{tenantStatistic.amount}" />
						</tr:column>
					</tr:table>
				</div>
			</tr:form>
		</center>
	</tr:document>
</f:view>
