<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<f:subview id="index_ssms">
	<tr:panelPage id="page">
		<f:facet name="navigation2">
			<!-- The main menu -->
			<tr:navigationPane hint="bar">
				<tr:commandNavigationItem text="#{ssms_msg['application.menu.info']}" id="goInfo" partialSubmit="true"
					action="#{ssmsNavigationBean.goInfo}" immediate="true" selected="#{ssmsNavigationBean.selectedPage == 'info'}"
					rendered="#{userSession.systemInfoPermission}"
				/>
				<tr:commandNavigationItem text="#{ssms_msg['application.menu.accessManagementView']}" id="goAccessManagement"
					action="#{ssmsNavigationBean.goAccessManagementMenu}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'accessManagement'}" rendered="#{userSession.accessManagementViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.tenants']}" id="goTenants"
					action="#{ssmsNavigationBean.goTenants}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'tenants'}" rendered="#{userSession.tenantsViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.requests']}" id="goEventRequests"
				    action="#{ssmsNavigationBean.goEventRequests}" immediate="true"
				    selected="#{ssmsNavigationBean.selectedPage == 'eventRequests'}" rendered="#{userSession.eventRequestViewPermission}"
				/>
				
				<tr:commandNavigationItem text="#{ssms_msg['application.menu.users']}" id="goUsers"
					action="#{ssmsNavigationBean.goUsers}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'users'}" rendered="#{userSession.userViewPermission}"
				/>
				
				<tr:commandNavigationItem text="#{ssms_msg['application.menu.portalServicesView']}" id="goPortalServices"
					action="#{ssmsNavigationBean.goPortalServices}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'portalServicesManagement'}" rendered="#{userSession.portalServicesViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.licenceManagementView']}" id="goLicManagement"
					partialSubmit="true" action="#{ssmsNavigationBean.goLicenceManagement}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'licenceManagement'}"
					rendered="#{userSession.licenceViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.kernelAuditingManagementView']}" id="goAuditingManagement"
					action="#{ssmsNavigationBean.goAuditingManagement}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'kernelAuditing'}"
					rendered="#{userSession.auditingViewPermission}"
				/>
				
				<tr:commandNavigationItem text="#{ssms_msg['application.menu.kernelMonitoringView']}" id="goMonitoring"
					action="#{ssmsNavigationBean.goMonitoring}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'monitoring'}"
					rendered="#{userSession.monitoringViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.iamSettingsView']}" id="goIamSettings"
					action="#{ssmsNavigationBean.goIamSettings}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'iamSettings'}"
					rendered="#{userSession.iamSettingsViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.storagePeriodView']}" id="goStoragePeriod"
				  	partialSubmit="true" action="#{ssmsNavigationBean.goStoragePeriod}" immediate="true"
				  	selected="#{ssmsNavigationBean.selectedPage == 'storagePeriod'}"
				  	rendered="#{userSession.storagePeriodViewPermission}"
				/>

				<tr:commandNavigationItem text="#{ssms_msg['application.menu.settings.view']}" id="goSettingsView"
					action="#{ssmsNavigationBean.goSettingsView}" immediate="true"
					selected="#{ssmsNavigationBean.selectedPage == 'autoSettings'}"
					rendered="#{userSession.advancedSettingsViewPermission}"
				>
				</tr:commandNavigationItem>


			</tr:navigationPane>
		</f:facet>

		
		<div class="main-content">
			<div id="mainPage">
				<jsp:include page="#{ssmsNavigationBean.selectedPage}.jsp" />
			</div>
		</div>
	</tr:panelPage>
</f:subview>