<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<f:subview id="startpage_default">

<f:loadBundle basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt" var="msgMgt" />
	<div class="main-content">
		<div id="mainPage">
		<tr:spacer height="20" />
			<tr:panelGroupLayout>
				<tr:outputText styleClass="header4"
					value="#{ssms_msg['application.loggedAs']} '#{userSession.name}' #{msgMgt['application.role.text']} '#{msgMgt[userSession.role.role]}' #{msgMgt['application.tenant.text']} '#{kernelUtilBean.userSessionTenantLoginId}'." />
				
				<BR /><BR />
				
				<tr:outputText styleClass="header4" 
					value="#{ssms_msg['application.clusterName.display.message']} '#{moduleNavigationBean.clusterName }'." />
					
				<BR /><BR />	
				
				<tr:outputText styleClass="header4" rendered="#{!kernelTenantBean.masterTenant}" 
					value="#{ssms_msg['application.tenantStatus.display.message']} '#{kernelTenantBean.fullTenantStatus}'." />
			</tr:panelGroupLayout>
			<h:panelGrid styleClass="descriptionContentPanelGrid">



			</h:panelGrid>
		</div>
	</div>

</f:subview>