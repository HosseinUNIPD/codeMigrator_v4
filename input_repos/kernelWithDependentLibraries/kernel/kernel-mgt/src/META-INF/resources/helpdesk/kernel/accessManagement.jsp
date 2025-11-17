<%@ page contentType="text/html; charset=UTF-8"	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<f:subview id="index_certroles">

	<tr:panelPage id="page">
		<f:facet name="navigation2">
			<!-- The main menu -->
			<tr:navigationPane hint="bar">

				<tr:commandNavigationItem
					text="#{ssms_msg['application.menu.certView']}"
					id="goRoleManagementView"
					action="#{roleNavigationBean.goCertificates}"
					immediate="true"
					selected="#{roleNavigationBean.selectedPage == 'certManagement'}"
					rendered="#{userSession.operatorViewPermission}">
				</tr:commandNavigationItem>

				<tr:commandNavigationItem
					text="#{ssms_msg['application.menu.roleManagementView']}"
					id="goRolesView"
					action="#{roleNavigationBean.goRoles}"
					immediate="true"
					selected="#{roleNavigationBean.selectedPage == 'rolesManagement'}"
					rendered="#{userSession.roleViewPermission}">
				</tr:commandNavigationItem>

				<tr:commandNavigationItem
					text="#{ssms_msg['application.menu.rolePermissionView']}"
					id="goRolePermissionView"
					action="#{roleNavigationBean.goRolePermissions}"
					immediate="true"
					selected="#{roleNavigationBean.selectedPage == 'rolePermissions'}"
					rendered="#{userSession.rolePermissionViewPermission}">
				</tr:commandNavigationItem>

			</tr:navigationPane>

			<div class="main-content">
				<div id="mainPage">
					<jsp:include
						page="#{roleNavigationBean.selectedPage}.jsp" />
				</div>
			</div>
			
		</f:facet>
	</tr:panelPage>

</f:subview>