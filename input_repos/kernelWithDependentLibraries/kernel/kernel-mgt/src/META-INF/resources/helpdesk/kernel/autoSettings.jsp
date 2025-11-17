<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>

<f:subview id="content_autoConfig"
	rendered="#{userSession.advancedSettingsViewPermission}">
	
	
<div class="mainPageHeader">

	<tr:panelHeader text="Advanced-Settings" />

		<tr:panelGroupLayout id="messages">
			<fs:severityMessageBox color="#cc0000" severity="error"   />
			<div class="clear_both"></div>

			<fs:severityMessageBox color="#FF8000" severity="warn" />
			<div class="clear_both"></div>

			<fs:severityMessageBox color="blue" severity="info" />
			<div class="clear_both"></div>
		</tr:panelGroupLayout>


		<p />

		<tr:spacer height="20px" />

		<h:panelGrid cellpadding="0" cellspacing="0" styleClass="autosettings"
			binding="#{autoSettingsBean.htmlTable}" columns="5" columnClasses="autosettingscol1,autosettingscol2, autosettingscol3, autosettingscol4, autosettingscol5"	>
		</h:panelGrid>

		<p />

		<h:commandButton id="save" style="margin: 0px auto;  " value="Save"
			styleClass="ks_button_medium" action="#{autoSettingsBean.save}" type="submit"
			rendered="#{userSession.advancedSettingsManagePermission}" />

</div>
	

</f:subview>
