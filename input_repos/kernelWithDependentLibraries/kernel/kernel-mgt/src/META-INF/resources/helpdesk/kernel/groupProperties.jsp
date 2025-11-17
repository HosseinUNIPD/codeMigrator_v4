<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_groupProperties" rendered="#{asmPermissions.groupPropertiesViewPermission}">
<div class="mainPageHeader">

	<div class="header_container_left">
		<tr:panelHeader text="#{propertiesNavigationBean.title}">
		</tr:panelHeader>
		<div>
			<table cellpadding="0" cellspacing="0" border="0">
				<tr>
					<td>
					    <p class="filter_P">
					        <tr:outputText value="#{ssms_msg['view.groupProperties.label.groupFilter']}">
						    </tr:outputText>
						</p>
						<tr:inputText id="selectedGroupProperty"
							value="#{groupPropertiesBean.selectedGroupProperty}"
							styleClass="device_inputTable"
							partialTriggers="doRemoveFilters doAdvancedSearch"
							maximumLength="64"
							columns="33"
							onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_asm:index_ssms:content_groupProperties:doSearch', event, 1);}return true;">
						</tr:inputText>
					</td>
					<td valign="bottom" class="filter_buttons">
						<tr:commandLink
							id="doSearch"
							shortDesc="#{ssms_msg['view.groupProperties.button.searchGroup.description']}"
							action="#{groupPropertiesBean.addDefaultFilterWithReload}"
							partialSubmit="true" >
							<tr:image source="/pictures/icons/24/view.png"
								styleClass="img_border" />
						</tr:commandLink>
					</td>
					<td valign="bottom">
					    <tr:commandLink id="doRemoveFilters"
							shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
							action="#{groupPropertiesBean.removeFilters}"
							partialSubmit="true" >
							<tr:image source="/pictures/icons/24/view_delete.png"
								styleClass="img_border" />
					    </tr:commandLink>
					</td>
				</tr>
				<tr>
					<td class="right_black">
						<tr:commandLink id="doAdvancedSearch"
							text="#{ssms_msg['dialog.advancedSearch.link']}"
							action="dialog:advancedSearch"
							useWindow="true" partialSubmit="true" windowWidth="700" windowHeight="250"
							launchListener="#{groupPropertiesBean.launchListener_launchAdvancedSearch}"
							returnListener="#{groupPropertiesBean.returnListener_saveAdvancedFilters}">
						</tr:commandLink>
					</td>
				</tr>
			</table>
		</div>
	</div>
</div>
	<div class="clear_both"></div>
	
	<tr:panelGroupLayout id="messages" binding="#{groupPropertiesBean.messageDisplay}" partialTriggers="doSearch doRemoveFilters">
	    <fs:severityMessageBox color="#cc0000" severity="error" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" />
	    <div class="clear_both"></div>

	    <fs:severityMessageBox color="blue" severity="info" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>
	
	<tr:table id="groupPropertyTable" rows="#{pagerBean.pageSize}"
 		binding="#{groupPropertiesBean.groupPropertiesTable}" 
 		value="#{groupPropertiesBean.groupProperties}" var="groupProperty" 
 		rowBandingInterval="1" 
		partialTriggers="::doSearch ::doRemoveFilters" 
		emptyText="#{ssms_msg['view.groupProperties.table.emptyText']}" >

		<tr:column headerText="#{ssms_msg['view.groupProperties.tableHeader.propertyId']}">
 			<tr:outputText value="#{groupProperty.id}" />
 		</tr:column>
		
 		<tr:column headerText="#{ssms_msg['view.groupProperties.tableHeader.groupId']}"> 
 			<tr:outputText value="#{groupProperty.kernelGroup.groupName}" /> 
 		</tr:column> 
		
		<tr:column headerText="#{ssms_msg['view.groupProperties.tableHeader.propertyName']}"> 
 			<tr:outputText value="#{groupProperty.key}" /> 
 		</tr:column> 
		
		<tr:column headerText="#{ssms_msg['view.groupProperties.tableHeader.propertyValue']}">
			<tr:outputText value="#{groupProperty.guiValue}"
			shortDesc="#{(groupProperty.guiValue == '***') ? ssms_msg['ssms.confidential.description'] : ''}" />
		</tr:column>
	</tr:table>

	<tr:panelGroupLayout binding="#{pagerBean.pagerData}" partialTriggers="test">
		<jsp:include page="/helpdesk/kernel/pager.jsp"/>
	</tr:panelGroupLayout>

	<div class="clear_both"></div>

	<div class="message_footer2">

		<div class="remove_filters">

			<tr:panelGroupLayout partialTriggers="doSearch doRemoveFilters"
				binding="#{asmDevicePropertiesBean.filterGroup}">

				<tr:panelGroupLayout rendered="#{not empty groupPropertiesBean.filters}">
					<ul class="filterList">
						<li>
					    	<tr:outputText value="#{groupPropertiesBean.filterLogicConnectorText}" styleClass="filter_output" />
						</li>
					</ul>

					<tr:iterator value="#{groupPropertiesBean.filters}" var="filter">
						<ul class="filterList">
							<li>
								<tr:outputText value="#{ssms_msg['ssms.usedfilters.description']} " styleClass="filter_output_font" />
								<tr:outputText
									value="#{asm_msg[filter.columnInfoID]} #{ssms_msg[filter.condition]} #{filter.value}"
									styleClass="filter_output_value" />
							</li>
						</ul>
					</tr:iterator>
				</tr:panelGroupLayout>
			</tr:panelGroupLayout>
		</div>
	</div>
</f:subview>
