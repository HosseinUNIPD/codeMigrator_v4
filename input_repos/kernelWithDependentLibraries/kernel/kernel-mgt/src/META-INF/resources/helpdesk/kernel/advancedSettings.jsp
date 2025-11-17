<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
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

				<tr:commandNavigationItem
					text="#{ssms_msg['application.menu.simplesettings.view']}"
					id="goSettingsView"
					action="#{advancedSettingsNavigationBean.goSettingsView}"
					immediate="true"
					selected="#{advancedSettingsNavigationBean.selectedPage == 'autoSettings'}"
					rendered="#{userSession.advancedSettingsViewPermission}">
				</tr:commandNavigationItem>

				<tr:commandNavigationItem
					text="#{textresource_msg['application.menu.dbtextresources.view']}"
					id="goDbTextResourcesView"
					action="#{advancedSettingsNavigationBean.goDbTextResourcesView}"
					immediate="true"
					selected="#{advancedSettingsNavigationBean.selectedPage == 'dbTextResources'}"
					rendered="#{userSession.dbTextResourcesViewPermission and advancedSettingsNavigationBean.supportTextResource}">
				</tr:commandNavigationItem>

			</tr:navigationPane>

			<div class="main-content">
				<div id="mainPage">
					<jsp:include
						page="#{advancedSettingsNavigationBean.selectedPage}.jsp" />
				</div>
			</div>

		</f:facet>
	</tr:panelPage>

</f:subview>