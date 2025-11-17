<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/" %>

<f:view locale="#{localeBean.locale}" beforePhase="#{ssmsPhaseControlBean.beforePhase}">
	<tr:document title="#{ssms_msg['application.branding.name']}" styleClass="ks_body"  onload="StartTimer();" onmouseup="ResetTimer();">
		<f:facet name="metaContainer">
			<tr:group id="metaContainer">
				<meta http-equiv="X-UA-Compatible" content="IE=EmulateIE9" />
				<meta X-TenantID="X-UA-Compatible" content="YKB" />
			</tr:group>
		</f:facet>
		<tr:form usesUpload="true" id="globalForm" rendered="#{userSession.ssmsViewPermission}">
			<h:commandLink id="hiddenClientLogout" action="#{moduleNavigationBean.expiredbyinactivity}" value="click" style="display:none;" /><%-- #49685 --%>
			<table style="width: 100%">
				<tr>
					<td style="padding-left: 10px; width: 60%">
						<img style="vertical-align: middle; width: 48px; height: 48px" src="../pictures/ssms_48.png" /> &nbsp;
						<h:outputText value="#{moduleNavigationBean.bannerText}" styleClass="header1" style="vertical-align: middle; color: #{moduleNavigationBean.bannerColor}" />
					</td>
					<td style="width: 9%">
						<h:outputText styleClass="header3" style="width:100px" rendered="#{permissionEscape.testInstallation}" value="#{ssms_msg['message.test.installation']}" />
					</td>
					<td style="text-align: right; width: 5%">
						<div style="text-align: right; vertical-align: bottom;">
							<tr:commandLink id="changeLocaleDe" shortDesc="DE" action="#{localeBean.changeDe}" >
								<tr:image source="#{ssms_msg['changeLocal.icon.de']}" inlineStyle="border:0px;" />
							</tr:commandLink>
							<tr:commandLink id="changeLocaleEn" shortDesc="EN" action="#{localeBean.changeEn}">
								<tr:image source="#{ssms_msg['changeLocal.icon.en']}" inlineStyle="border:0px;margin-left: 10px;" />
							</tr:commandLink>
						</div>
					</td>
					<td style="text-align: right; width:10%">
						<div class="header6">
							<h:commandButton id="ssmsHomeButton" style="vertical-align: middle" image="../pictures/logo.png" action="#{moduleNavigationBean.restart}" />
						</div>
					</td>
					<td style="text-align: right; width: 16%">
						<tr:outputText id="tenantLoginIdOutputText"
									   partialTriggers="index_ssms:content_tenants:tenantTable:editTenant"
									   value="#{kernelUtilBean.userSessionTenantLoginId}"
									   styleClass="header1" inlineStyle="vertical-align: middle; color: #{moduleNavigationBean.bannerColor}" />
					</td>
				</tr>
			</table>
			<tr:panelPage>
				<f:facet name="navigation2">
					<tr:navigationPane hint="bar" styleClass="nav_bar">
						<tr:forEach items="#{moduleNavigationBean.list}" var="module">
							<tr:commandNavigationItem text="#{module.displayName}" action="#{module.navigateTo}"
								selected="#{module.moduleName == sessionScope['selectedModule']}" immediate="true"
								rendered="#{(module.viewPermission)}"
							/>
						</tr:forEach>
					</tr:navigationPane>
				</f:facet>
				<div align="right" class="logout">
					<tr:panelHorizontalLayout>
						<tr:commandLink shortDesc="#{ssms_msg['application.action.logout']}" action="#{moduleNavigationBean.logout}"
							immediate="true"
						>
							<tr:image source="/pictures/icons/24/exit.png" styleClass="imageMenu" />
						</tr:commandLink>
					</tr:panelHorizontalLayout>
				</div>
				<div align="right" class="suspendTenant" >
					<tr:commandLink
								shortDesc="#{ssms_msg['application.action.suspendTenant']}"
								disabled="#{kernelTenantSuspendingBean.isTenantSuspended() == true}"
								action="dialog:tenantSuspendConfirmation"
								useWindow="true" windowHeight="200" windowWidth="300"
								returnListener="#{kernelTenantSuspendingBean.redirectToSelf}"
								rendered="#{userSession.ssmsTenantSuspendPermission}">
						<tr:setActionListener
								from="#{ssms_msg['dialog.tenantSuspendingConfirmation.text']}"
								to="#{pageFlowScope.confirmationMessage}"/>
						<tr:setActionListener
								from="#{ssms_msg['dialog.tenantSuspendingConfirmation.inform']}"
								to="#{pageFlowScope.informationMessage}"/>
						<tr:image source="#{kernelTenantSuspendingBean.isTenantSuspended() ? '/pictures/icons/24/inactive_suspend.png' : '/pictures/icons/24/suspend_tenant.png' }" styleClass="imageMenu" />
					</tr:commandLink>
				</div>
				<div align="right" class="resumeTenant">
					<tr:commandLink
									shortDesc="#{ssms_msg['application.action.resumeTenant']}"
									disabled="#{kernelTenantSuspendingBean.isTenantSuspended() == false}"
									action="dialog:tenantResumeConfirmation"
									useWindow="true" windowHeight="200" windowWidth="300"
									returnListener="#{kernelTenantSuspendingBean.redirectToSelf}"
									rendered="#{userSession.ssmsTenantResumePermission}">
						<tr:setActionListener
								from="#{ssms_msg['dialog.tenantResumingConfirmation.text']}"
								to="#{pageFlowScope.confirmationMessage}" />
						<tr:image source="#{kernelTenantSuspendingBean.isTenantSuspended() ?'/pictures/icons/24/resume_tenant.png' :'/pictures/icons/24/inactive_resume.png' }" styleClass="imageMenu" />
					</tr:commandLink>
				</div>
			    <div align="right" class="switch">
							<tr:navigationPane hint="bar" styleClass="nav_bar">
								<tr:commandNavigationItem
										text="#{ssms_msg['application.tenantSwitch.navigation.text']}"
										action="dialog:kernelLoginAs"
										rendered="#{kernelTenantBean.isMasterTenant() or
										kernelTenantBean.isLoggedAs()}"
										partialSubmit="true"
										useWindow="true" windowHeight="200" windowWidth="400"
										returnListener="#{kernelTenantBean.redirectToSelf}">
										<f:actionListener binding="#{kernelTenantBean.refreshCombo()}" />
								</tr:commandNavigationItem>
						    </tr:navigationPane>
				</div>
				<c:set var="waitingRequests" value="#{eventRequestBean.numberWaitingRequests}"/>
				<tr:panelGroupLayout binding="#{eventRequestBean.notificationIcon}" partialTriggers="test">
					<tr:commandLink
									shortDesc="#{ssms_msg['application.action.requestsNotification']}"
									action="#{eventRequestBean.goEventRequests}" immediate="true"
									rendered="#{userSession.eventRequestManagePermission and waitingRequests gt 0}"
									styleClass="requestsNotification">
						<tr:image source="/pictures/icons/notification.png"/>
						<tr:outputText value="#{waitingRequests gt 99 ? '99+' : waitingRequests}" inlineStyle="color: white"
						styleClass="#{waitingRequests gt 99 ? 'shift3':(waitingRequests gt 19 ? 'shift2' : (waitingRequests gt 9 ? 'shift1' : '') ) }"/>
					</tr:commandLink>
				</tr:panelGroupLayout>
				<!-- module page -->
				<c:choose>
					<c:when test="${not empty sessionScope.selectedModule}">
						<jsp:include page="#{sessionScope.selectedModule}/index.jsp" />
					</c:when>
					<c:otherwise>
						<jsp:include page="intro.jsp" />
					</c:otherwise>
				</c:choose>
			</tr:panelPage>
		</tr:form>
	</tr:document>
</f:view>
<script type="text/javascript" >
<%-- history.go(1);  #50788 - if it is decided this command must be un-commented and it works to prevent go back one page by using browser history go back button --%>
var clientInactivityTimeout = ${moduleNavigationBean.getClientInactivityTimeout()};  <%-- default of ticket #49685, used jsp EL access '$' --%>
var timeoutTimer;

// Start timers.
function StartTimer() {
    timeoutTimer = setTimeout("IdleTimeout()", clientInactivityTimeout);
}
function IdleTimeout() {
	var jsfCommandLink = document.getElementById("hiddenClientLogout");
    jsfCommandLink.click();
}

// Reset timers.
function ResetTimer() {
    clearTimeout(timeoutTimer);
    StartTimer();
}

</script>