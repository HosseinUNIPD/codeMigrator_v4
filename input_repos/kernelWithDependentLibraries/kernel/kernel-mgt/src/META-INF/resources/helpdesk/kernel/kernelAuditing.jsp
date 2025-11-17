<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs" uri="http://www.flexsecure.de/"%>

<f:subview id="content_kernelAuditing" rendered="#{userSession.auditingViewPermission}">
	<div class="mainPageHeader">

		<div class="header_container_left">
			<tr:panelHeader text="#{ssmsNavigationBean.title}">
			</tr:panelHeader>
			<div>
				<table cellpadding="0" cellspacing="0" border="0">
					<tr>
						<td colspan="5">
						    <p class="filter_P">
						        <tr:outputText value="#{ssms_msg['view.kernelAuditing.label.auditFilter']}">
							    </tr:outputText>
							</p>
						</td>
					</tr>
					<tr>
						<td>
							<tr:inputText id="searchString" simple="true" value="#{kernelAuditingBean.searchString}"
								partialTriggers="doRemoveFilters doAdvancedSearch" maximumLength="64" columns="33"
								onkeydown="if (event.keyCode == 13) {TrPage._autoSubmit('globalForm', 'index_ssms:content_kernelAuditing:doSearch', event, 1);}return true;">
							</tr:inputText>
						</td>
						<td>&nbsp;</td>
						<td>
							<tr:selectOneChoice simple="true" value="#{kernelAuditingBean.selectedPeriod}" partialTriggers="doRemoveFilters">
								<f:selectItem itemLabel="#{ssms_msg['view.kernelAuditing.selectedPeriod.unlimited']}" itemValue="UNLIMITED" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelAuditing.selectedPeriod.day']}" itemValue="DAY" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelAuditing.selectedPeriod.week']}" itemValue="WEEK" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelAuditing.selectedPeriod.month']}" itemValue="MONTH" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelAuditing.selectedPeriod.year']}" itemValue="YEAR" />
							</tr:selectOneChoice>						
						</td>							
						<td valign="bottom" class="filter_buttons">
								<tr:commandLink id="doSearch" 
									shortDesc="#{ssms_msg['view.kernelAuditing.button.searchAudits.description']}"
									action="#{kernelAuditingBean.addDefaultFilterWithReload}"
									partialSubmit="true" >
									<tr:image source="/pictures/icons/24/view.png" styleClass="img_border" />
								</tr:commandLink> 
						</td>
						<td valign="bottom">
							<tr:commandLink id="doRemoveFilters"
									shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
									action="#{kernelAuditingBean.removeFilters}"
									partialSubmit="true" >
									<tr:image source="/pictures/icons/24/view_delete.png" styleClass="img_border" />
							</tr:commandLink>
						</td>
					</tr>
					<tr>
						<td class="right_black" colspan="5">
							<tr:commandLink id="doAdvancedSearch"
								text="#{ssms_msg['dialog.advancedSearch.link']}" action="dialog:advancedSearch" useWindow="true"
								partialSubmit="true" windowWidth="700" windowHeight="250"
								launchListener="#{kernelAuditingBean.launchListener_launchAdvancedSearch}"
								returnListener="#{kernelAuditingBean.returnListener_saveAdvancedFilters}">
							</tr:commandLink>
						</td>
					</tr>
				</table>
			</div>
		</div>
	</div>
	<div class="clear_both"></div>

	<tr:panelGroupLayout id="messages" binding="#{kernelAuditingBean.messageDisplay}" partialTriggers="doSearch doRemoveFilters ">
		<fs:severityMessageBox color="#cc0000" severity="error" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#FF8000" severity="warn" />
		<div class="clear_both"></div>

		<fs:severityMessageBox color="#275296" severity="info" />
		<div class="clear_both"></div>
	</tr:panelGroupLayout>

	<tr:table id="kernelAuditingTableID" rows="#{pagerBean.pageSize}"
		binding="#{kernelAuditingBean.kernelAuditingTable}"
		value="#{kernelAuditingBean.auditings}" var="auditList" 
		rowBandingInterval="1"
		partialTriggers="::doSearch ::doRemoveFilters" emptyText="#{ssms_msg['view.kernelAuditing.table.emptyText']}">

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.auditingtimestamp']}"
								action="#{pagerBean.setSortingName('auditTimestamp')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditTimestamp'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{auditList.auditTimestamp}">
				<tr:convertDateTime type="#{'both'}" dateStyle="#{kernelTimeZoneBean.dateStyle}"	timeStyle="#{kernelTimeZoneBean.timeStyle}"	/>
			</tr:outputText>
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.module']}"
								action="#{pagerBean.setSortingName('auditModuleId')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditModuleId'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{ kernelAuditingBean.getModuleDisplayName(auditList.auditModuleId) }"/>
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.subject']}"
								action="#{pagerBean.setSortingName('auditSubject')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditSubject'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{ kernelAuditingBean.getSubjectDescription(auditList.auditModuleId, auditList.auditSubject)}"
						   rendered="#{auditList.auditSubject != null}" />
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.action']}"
								action="#{pagerBean.setSortingName('auditAction')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditAction'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{ kernelAuditingBean.getActionDescription(auditList.auditModuleId, auditList.auditAction)}" />
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.subjectid']}"
								action="#{pagerBean.setSortingName('auditSubjectId')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditSubjectId'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<c:set var="subjectIdMessage" value="#{auditList.auditSubjectId}"/>
			<tr:panelPopup height="50" position="relative" xoffset="-100" yoffset="-60"	rendered="#{subjectIdMessage.length() gt 40}">
				<f:facet name="trigger">
					<tr:outputText value="#{subjectIdMessage}" truncateAt="40" />
				</f:facet>
				<tr:outputText value="#{subjectIdMessage}" />
			</tr:panelPopup>
			<tr:outputText value="#{subjectIdMessage}" rendered="#{subjectIdMessage.length() le 40}" />
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.details']}"
								action="#{pagerBean.setSortingName('auditDetails')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditDetails'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<c:set var="reportMessage" value="#{auditList.auditDetails}"/>
			<tr:panelPopup height="50" position="relative" xoffset="-100" yoffset="-60"	rendered="#{reportMessage.length() gt 60}">
				<f:facet name="trigger">
					<tr:outputText value="#{reportMessage}" truncateAt="60" />
				</f:facet>
				<tr:outputText value="#{reportMessage}" />
			</tr:panelPopup>
			<tr:outputText value="#{reportMessage}" rendered="#{reportMessage.length() le 60}" />
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.operator']}"
								action="#{pagerBean.setSortingName('auditOperatorName')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'auditOperatorName'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{auditList.auditOperatorName}" />
		</tr:column>

		<tr:column noWrap="true" headerNoWrap="true">
			<f:facet name="header">
				<tr:commandLink text="#{ssms_msg['view.kernelAuditing.table.header.operatorrole']}"
								action="#{pagerBean.setSortingName('kernelRole')}"
								immediate="true"
								styleClass="table-header"
								disabled="#{!pagerBean.dataExists}">
					<tr:image rendered="#{pagerBean.dataExists && kernelAuditingBean.sortBy == 'kernelRole'}" source="#{kernelAuditingBean.ascending ? '/pictures/icons/sort_asc.gif' : '/pictures/icons/sort_desc.gif'}"/>
				</tr:commandLink>
			</f:facet>
			<tr:outputText value="#{auditList.auditOperatorRole}" />
		</tr:column>

		<tr:column headerText="#{ssms_msg['view.kernelAuditing.table.header.ipAddress']}" sortable="false" sortProperty="ipAddress" noWrap="true" headerNoWrap="true">
			<tr:outputText value="#{auditList.ipAddress}" />
		</tr:column>
		
	</tr:table>

	<tr:panelGroupLayout binding="#{pagerBean.pagerData}" partialTriggers="test">
		<jsp:include page="pager.jsp"/>
	</tr:panelGroupLayout>

	<div class="clear_both"></div>

	<div class="message_footer2">

		<div class="remove_filters">

			<tr:panelGroupLayout partialTriggers="doSearch doRemoveFilters" binding="#{kernelAuditingBean.filterGroup}" rendered="#{not empty kernelAuditingBean.filterLogicConnectorText}">

				<ul class="filterList">
					<li><tr:outputText value="#{kernelAuditingBean.filterLogicConnectorText}" styleClass="filter_output" /></li>
				</ul>

				<tr:iterator value="#{kernelAuditingBean.filters}" var="filter">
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
