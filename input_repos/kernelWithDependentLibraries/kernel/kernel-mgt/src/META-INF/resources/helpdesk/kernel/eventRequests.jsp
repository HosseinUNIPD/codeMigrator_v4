<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_requests" rendered="#{userSession.eventRequestViewPermission}">
<div class="mainPageHeader">
	
	<div class="header_container_left">
		<tr:panelHeader text="#{ssmsNavigationBean.title}">
		</tr:panelHeader>
		<div>
			<table cellpadding="0" cellspacing="0" border="0">
				<tr>
					<td>
					    <p class="filter_P">
					        <tr:outputText value="#{ssms_msg['view.requests.label.requestsFilter']}">
						    </tr:outputText>
						</p>
						<tr:inputText id="selectedRequest"
							value="#{eventRequestBean.selectedRequest}"
							styleClass="device_inputTable"
							partialTriggers="doRemoveFilters doAdvancedSearch"
							maximumLength="64"
							columns="33"
							onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_ssms:content_requests:doSearch', event, 1);}return true;">
						</tr:inputText>
					</td>
					<td valign="bottom" class="filter_buttons">
						<tr:commandLink
							id="doSearch"
							shortDesc="#{ssms_msg['view.requests.button.searchRequest.description']}"
							action="#{eventRequestBean.addDefaultFilterWithReload}"
							partialSubmit="true" >
							<tr:image source="/pictures/icons/24/view.png"
								styleClass="img_border" />
						</tr:commandLink>
					</td>
					<td valign="bottom">
					    <tr:commandLink id="doRemoveFilters"
							shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
							action="#{eventRequestBean.removeFilters}"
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
							launchListener="#{eventRequestBean.launchListener_launchAdvancedSearch}"
							returnListener="#{eventRequestBean.returnListener_saveAdvancedFilters}">
						</tr:commandLink>
					</td>
				</tr>
			</table>
		</div>
	</div>
</div>

	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{eventRequestBean.messageDisplay}" partialTriggers="doSearch
        doRemoveFilters requestsTable:processRequest">
	    <fs:severityMessageBox color="#cc0000" severity="error" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" escape="false" />
	    <div class="clear_both"></div>

	    <fs:severityMessageBox color="blue" severity="info" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>

	<tr:table id="requestsTable" rows="#{pagerBean.pageSize}"
			  binding="#{eventRequestBean.dataTable}"
			  value="#{eventRequestBean.eventRequests}" var="eventRequest"
			  rowBandingInterval="1" rowSelection="none"
			  partialTriggers="::doSearch ::doRemoveFilters processRequest"
			  emptyText="#{ssms_msg['view.requests.table.emptyText']}"  >

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.id']}"
								action="#{pagerBean.setSortingName('id')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'id'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequest.id}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.type']}"
								action="#{pagerBean.setSortingName('type')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'type'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequestBean.enumTypeLocalization(eventRequest.type)}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.status']}"
								action="#{pagerBean.setSortingName('status')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'status'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequestBean.enumStatusLocalization(eventRequest.status)}"/>
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.createDate']}"
								action="#{pagerBean.setSortingName('createDate')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'createDate'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequest.createDate}">
				<tr:convertDateTime type="#{'both'}" dateStyle="#{kernelTimeZoneBean.dateStyle}" timeStyle="#{kernelTimeZoneBean.timeStyle}"	/>
			</tr:outputText>
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.lastUpdate']}"
								action="#{pagerBean.setSortingName('lastUpdate')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'lastUpdate'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequest.lastUpdate}">
				<tr:convertDateTime type="#{'both'}" dateStyle="#{kernelTimeZoneBean.dateStyle}"	timeStyle="#{kernelTimeZoneBean.timeStyle}"	/>
			</tr:outputText>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.requestedFrom']}"
								action="#{pagerBean.setSortingName('ownerTenant.tenantId')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'ownerTenant.tenantId'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequest.ownerTenant.tenantId}" shortDesc="#{eventRequest.ownerTenant.id}"/>
		</tr:column>

		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.requestedBy']}"
								action="#{pagerBean.setSortingName('owner.name')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'owner.name'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequest.owner.name}" shortDesc="#{eventRequest.owner.email}"/>
		</tr:column>
		<tr:column>
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.requests.table.recipient']}"
								action="#{pagerBean.setSortingName('recipient.tenantId')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && eventRequestBean.sortBy == 'recipient.tenantId'}" source="#{eventRequestBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{eventRequest.recipient.tenantId}" shortDesc="#{eventRequest.recipient.id}"/>
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.nodeManagement.table.actions']}">
			<tr:panelHorizontalLayout>
				<tr:commandLink id="processRequest"
								useWindow="true" windowWidth="600" windowHeight="400"
								partialSubmit="true"
								action="#{eventRequestBean.action_processRequestDialog(eventRequest)}"
								shortDesc="#{ssms_msg['view.requests.table.button.process.description']}"
								returnListener="#{eventRequestBean.returnListener_reloadData}"
								rendered="#{(eventRequest.status == 'WAITING' or eventRequest.status == 'REJECTED')
								and eventRequestBean.isRecipient(eventRequest)
								and userSession.eventRequestManagePermission}">
					<tr:image source="/pictures/icons/16/gear_run.png" styleClass="img_border_mleft" shortDesc="#{ssms_msg['view.requests.table.button.process.description']}"/>
				</tr:commandLink>
				<tr:commandLink id="information"
								useWindow="true" windowWidth="600" windowHeight="400"
								partialSubmit="true"
								action="#{eventRequestBean.action_infoRequestDialog(eventRequest)}"
								shortDesc="#{ssms_msg['view.requests.table.button.information.description']}"
								rendered="#{eventRequest.status == 'APPROVED' or eventRequest.expired
								or not eventRequestBean.isRecipient(eventRequest)
								or not userSession.eventRequestManagePermission}">
					<tr:image source="/pictures/icons/16/information.png" styleClass="img_border_mleft" shortDesc="#{ssms_msg['view.requests.table.button.information.description']}"/>
				</tr:commandLink>
			</tr:panelHorizontalLayout>

		</tr:column>	

	</tr:table>

	<tr:panelGroupLayout binding="#{pagerBean.pagerData}" partialTriggers="test">
		<jsp:include page="pager.jsp"/>
	</tr:panelGroupLayout>

	<div class="clear_both"></div>

	<div class="message_footer2">

		<div class="remove_filters">
			<tr:panelGroupLayout partialTriggers="doSearch doRemoveFilters"
				binding="#{eventRequestBean.filterGroup}">

				<ul class="filterList">
					<li><tr:outputText value="#{eventRequestBean.filterLogicConnectorText}" styleClass="filter_output" /></li>
				</ul>

				<tr:iterator value="#{eventRequestBean.filters}" var="filter">
					<ul class="filterList">
						<li><tr:outputText value="#{ssms_msg['ssms.usedfilters.description']} " styleClass="filter_output_font" />
							<tr:outputText value="#{ssms_msg[filter.columnInfoID]} #{ssms_msg[filter.condition]} #{not empty filter.label ? filter.label : filter.value}"
								styleClass="filter_output_value"
							/></li>
					</ul>
				</tr:iterator>
			</tr:panelGroupLayout>
		</div>
	</div>
</f:subview>