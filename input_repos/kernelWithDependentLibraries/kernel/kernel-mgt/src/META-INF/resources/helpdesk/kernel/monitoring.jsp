<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fs"  uri="http://www.flexsecure.de/"%>

<f:subview id="content_kernelMonitoringItems" rendered="#{userSession.monitoringViewPermission}">
	
	<div class="mainPageHeader">
		
		<div class="header_container_left">
			
			<tr:panelHeader text="#{ssmsNavigationBean.title}"></tr:panelHeader>
			
			<div>
				<table cellpadding="0" cellspacing="0" border="0">
					<tr>
						<td>
						    <p class="filter_P">
						        <tr:outputText value="#{ssms_msg['view.kernelMonitoring.label.dateFilter']}"></tr:outputText>
							</p>
						</td>
					</tr>
					<tr>
						<td>
							<tr:selectOneChoice id="selectedNodeId"
								simple ="true"
								autoSubmit="true"
								value="#{kernelMonitoringBean.selectedNodeId}"
								valueChangeListener="#{kernelMonitoringBean.valueChangeListener_selectedNodeId}">
								<f:selectItem itemLabel="#{ssms_msg['view.kernelMonitoring.select.nodeId.all']}" itemValue="#{kernelMonitoringBean.defaultSelectedConstant}" />
								<tr:forEach items="#{kernelMonitoringBean.kernelNodes}" var="kernelNodeId">
									<f:selectItem itemLabel="#{kernelNodeId}" itemValue="#{kernelNodeId}" />
								</tr:forEach>
							</tr:selectOneChoice>
						<td>
						<td>
							<tr:selectOneChoice simple="true" value="#{kernelMonitoringBean.selectedPeriod}" partialTriggers="doRemoveFilters">
								<f:selectItem itemLabel="#{ssms_msg['view.kernelMonitoring.selectedPeriod.unlimited']}" itemValue="UNLIMITED" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelMonitoring.selectedPeriod.day']}" itemValue="DAY" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelMonitoring.selectedPeriod.week']}" itemValue="WEEK" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelMonitoring.selectedPeriod.month']}" itemValue="MONTH" />
								<f:selectItem itemLabel="#{ssms_msg['view.kernelMonitoring.selectedPeriod.year']}" itemValue="YEAR" />
							</tr:selectOneChoice>						
						</td>		
						<td valign="bottom" class="filter_buttons">
							<tr:commandLink	id="doSearch"
								shortDesc="#{ssms_msg['view.kernelMonitoring.button.searchRecords.description']}"
								action="#{kernelMonitoringBean.addDefaultFilter}"
								partialSubmit="true" >
								<tr:image source="/pictures/icons/24/view.png" styleClass="img_border" />
							</tr:commandLink>
						</td>
						<td valign="bottom">
						    <tr:commandLink id="doRemoveFilters"
								shortDesc="#{ssms_msg['dialog.advancedSearch.button.reset.description']}"
								action="#{kernelMonitoringBean.removeFilters}"
								partialSubmit="true" >
								<tr:image source="/pictures/icons/24/view_delete.png" styleClass="img_border" />
						    </tr:commandLink>
						</td>
					</tr>
					<tr>
						<td class="right_black">
							<tr:commandLink id="doAdvancedSearch"
								text="#{ssms_msg['dialog.advancedSearch.link']}"
								action="dialog:advancedSearch"
								useWindow="true" partialSubmit="true" windowWidth="700" windowHeight="250"
								launchListener="#{kernelMonitoringBean.launchListener_launchAdvancedSearch}"
								returnListener="#{kernelMonitoringBean.returnListener_saveAdvancedFilters}">
							</tr:commandLink>
						</td>
					</tr>
				</table>
			</div>
		</div>
	</div>
	
	<div class="clear_both"></div>
	
	<tr:panelGroupLayout id="messages" binding="#{kernelMonitoringBean.messageDisplay}" partialTriggers="doSearch doRemoveFilters kernelMonitoringTable:doDownloadMonitorRecords kernelMonitoringTable:doDownloadMonitorRecords2">
	    <fs:severityMessageBox color="#cc0000" severity="error" />
	    <div class="clear_both"></div>
	    
		<fs:severityMessageBox color="#FF8000" severity="warn" />
	    <div class="clear_both"></div>

	    <fs:severityMessageBox color="blue" severity="info" />
	    <div class="clear_both"></div>
	</tr:panelGroupLayout>
	
	<tr:table id="kernelMonitoringTable" 
	    rows="#{userSession.rowsPerPage}"
		binding="#{kernelMonitoringBean.monitoringItemsTable}"
		value="#{kernelMonitoringBean.monitoringDtos}" 
		var="monitoringDto"
		varStatus="monitoringDtoStatus"
		rowBandingInterval="1"
		partialTriggers="::doSearch ::doRemoveFilters doDownloadMonitorRecords doDownloadMonitorRecords2"
		emptyText="#{ssms_msg['view.kernelMonitoring.table.emptyText']}" >
		
		<f:facet name="header">
			<tr:panelHorizontalLayout valign="middle" inlineStyle="vertical-align: middle;">
		
				<div class="check_positioner">
		
					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doDownloadMonitorRecords"
										styleClass="ks_button"
										text="#{ssms_msg['view.kernelMonitoring.table.button.downloadMonitorRecords.text']}"
										rendered="#{userSession.monitoringViewPermission}"
										action="#{kernelMonitoringBean.action_downloadMonitorRecords}">
									</tr:commandButton>
								</tr:panelButtonBar>
							</td>
							
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doDownloadMonitorRecordsCsv"
										styleClass="ks_button"
										text="#{ssms_msg['view.kernelMonitoring.table.button.downloadMonitorRecordsCsv.text']}"
										rendered="#{userSession.monitoringViewPermission}"
										action="#{kernelMonitoringBean.action_downloadMonitorRecordsCsv}">
									</tr:commandButton>
								</tr:panelButtonBar>
							</td>
						</tr>
					</table>
		
				</div>
			</tr:panelHorizontalLayout>
		</f:facet>

				
		<tr:column headerText="#{ssms_msg['view.kernelMonitoring.table.date']}"
			sortable="true" 
			sortProperty="monitoringDate">
			<tr:outputText value="#{monitoringDto.monitoringDate}">
				<tr:convertDateTime type="#{'both'}" dateStyle="#{'short'}" timeStyle="#{'short'}" timeZone="#{kernelTimeZoneBean.serverTimeZoneInPosixStyle }" />
			</tr:outputText>
		</tr:column>
		
		<tr:column headerText="#{ssms_msg['view.kernelMonitoring.table.nodeInfo']}">
			<tr:table id="kernelNodeInfoSubTable"
				value="#{monitoringDto.nodes}"
				var="node"
				rowBandingInterval="1">
			
				<tr:column headerText="#{ssms_msg['view.kernelMonitoring.table.nodeId']}">
					<tr:outputText value="#{node.nodeId}"/>
				</tr:column>
				
				<tr:column headerText="#{ssms_msg['view.kernelMonitoring.table.type']}">
					<tr:outputText value="#{node.type}"/>
				</tr:column>

				<tr:column headerText="#{ssms_msg['view.kernelMonitoring.table.state']}">
					<tr:outputText value="#{node.state}"/>
				</tr:column>
			</tr:table>
		</tr:column>
		
		<tr:column headerText="#{ssms_msg['view.kernelMonitoring.table.data']}">
			<tr:table id="kernelModuleSubTable"
				value="#{monitoringDto.moduleInformation}"
				var="module"
				rowBandingInterval="1">
				
				<tr:column>
					<tr:outputText value="#{module.id}" />
				</tr:column>
				
				<tr:column>
					<tr:table id="kernelPropertiesSubTable"
						value="#{module.modulePropertiesText}"
						var="moduleProperty"
						rowBandingInterval="1"
						width="100%">
						
						<tr:column>
							<tr:outputText value="#{moduleProperty.name}" />
						</tr:column>
						
						<tr:column>
							<tr:outputText value="#{moduleProperty.value}" />
						</tr:column>
					</tr:table>
				</tr:column>
			</tr:table>
		</tr:column>
		
		<f:facet name="footer">
			<tr:panelHorizontalLayout valign="middle" inlineStyle="vertical-align: middle;">
		
				<div class="check_positioner">
		
					<table cellpadding="0" cellspacing="0" border="0">
						<tr>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doDownloadMonitorRecords2"
										styleClass="ks_button"
										shortDesc="#{ssms_msg['view.kernelMonitoring.table.button.downloadMonitorRecords.text']}"
										text="#{ssms_msg['view.kernelMonitoring.table.button.downloadMonitorRecords.text']}"
										rendered="#{userSession.monitoringViewPermission}"
										action="#{kernelMonitoringBean.action_downloadMonitorRecords}">
									</tr:commandButton>
								</tr:panelButtonBar>
							</td>
							<td>
								<tr:panelButtonBar>
									<tr:commandButton id="doDownloadMonitorRecordsCsv2"
										styleClass="ks_button"
										text="#{ssms_msg['view.kernelMonitoring.table.button.downloadMonitorRecordsCsv.text']}"
										rendered="#{userSession.monitoringViewPermission}"
										action="#{kernelMonitoringBean.action_downloadMonitorRecordsCsv}">
									</tr:commandButton>
								</tr:panelButtonBar>
							</td>
						</tr>
					</table>
		
				</div>
			</tr:panelHorizontalLayout>
		</f:facet>
	</tr:table>
	
	<jsp:include page="rowsPerPage.jsp" />

	<div class="message_footer2">
		
		<div class="remove_filters">
			
			<tr:panelGroupLayout partialTriggers="doSearch doRemoveFilters"	binding="#{kernelMonitoringBean.filterGroup}">
				
				<tr:panelGroupLayout rendered="#{not empty kernelMonitoringBean.filters}">
				
					<ul class="filterList">
						<li>
					    	<tr:outputText value="#{kernelMonitoringBean.filterLogicConnectorText}" styleClass="filter_output" />
						</li>
					</ul>
					
					<tr:iterator value="#{kernelMonitoringBean.filters}" var="filter">
						<ul class="filterList">
							<li>
								<tr:outputText value="#{ssms_msg['ssms.usedfilters.description']} " styleClass="filter_output_font" />
								<tr:outputText value="#{ssms_msg[filter.columnInfoID]} #{ssms_msg[filter.condition]} #{not empty filter.label ? filter.label : filter.value}" styleClass="filter_output_value" />
							</li>
						</ul>
					</tr:iterator>
				
				</tr:panelGroupLayout>
			</tr:panelGroupLayout>
		</div>
	</div>
</f:subview>
