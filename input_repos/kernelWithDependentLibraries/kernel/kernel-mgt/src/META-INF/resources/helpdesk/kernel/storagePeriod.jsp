<%@ page contentType="text/html; charset=UTF-8"
		 pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:subview id="content_storagePeriod"
	rendered="#{userSession.storagePeriodViewPermission}">
	<div class="mainPageHeader">
			<tr:panelHeader
					text="#{ssms_msg['view.storagePeriod.title']}"
					size="3" />
	</div>
	<div class="clear_both"></div>
	<tr:spacer height="14px" />
	<p>
		<tr:panelGroupLayout id="messages"
			binding="#{storagePeriodManagementBean.messageDisplay}"
			partialTriggers="::doStartDataRemoval">
			<fs:severityMessageBox color="#cc0000" severity="error" />
			<div class="clear_both"></div>

			<fs:severityMessageBox color="#FF8000" severity="warn" />
			<div class="clear_both"></div>

			<fs:severityMessageBox color="blue" severity="info" />
			<div class="clear_both"></div>
		</tr:panelGroupLayout>
	</p>

	<tr:panelGroupLayout partialTriggers="doStartDataRemoval"><tr:poll id="pollId" interval="2000" rendered="#{storagePeriodManagementBean.runPoller}" pollListener="#{storagePeriodManagementBean.pollListener}"/></tr:panelGroupLayout>

	<tr:spacer height="20px" rendered="#{userSession.storagePeriodManagePermission}"/>

	<tr:panelHeader
			text="#{ssms_msg['view.storagePeriod.management.title']}"
			size="3" rendered="#{userSession.storagePeriodManagePermission}"/>

	<tr:spacer height="5px" rendered="#{userSession.storagePeriodManagePermission}"/>

	<table>
		<tr>
			<td>
				<tr:outputText value="#{ssms_msg['view.storagePeriod.management.period']}"
							   rendered="#{userSession.storagePeriodManagePermission}">
				</tr:outputText>
			</td>
			<td>
				<tr:inputText id="storagePeriod"
							  value="#{storagePeriodManagementBean.storagePeriod}"
							  maximumLength="2"
							  columns="2"
							  rendered="#{userSession.storagePeriodManagePermission}">
				</tr:inputText>
			</td>
			<td>
				<tr:selectBooleanCheckbox
						id="dryRun"
						text="#{ssms_msg['view.storagePeriod.management.dryRun']}"
						shortDesc="#{ssms_msg['view.storagePeriod.management.dryRun.description']}"
						value="#{storagePeriodManagementBean.dryRun}"
						simple="true"
						rendered="#{userSession.storagePeriodManagePermission}"/>
			</td>
			<td>
				<tr:panelButtonBar partialTriggers="doStartDataRemoval doStopDataRemoval pollId">
					<tr:commandButton id="doStartDataRemoval"
									  styleClass="ks_button_large"
									  text="#{ssms_msg['view.storagePeriod.management.startTask.text']}"
									  shortDesc="#{ssms_msg['view.storagePeriod.management.startTask.description']}"
									  partialSubmit="true"
									  useWindow="true" windowHeight="160" windowWidth="450"
									  action="#{storagePeriodManagementBean.action_startDataRemoval}"
									  returnListener="#{storagePeriodManagementBean.returnListener_startDataRemoval}"
									  rendered="#{userSession.storagePeriodManagePermission and not storagePeriodManagementBean.dataRemovalTaskRunning}">

					</tr:commandButton>
					<tr:commandButton id="doStopDataRemoval"
									  styleClass="ks_button_large"
									  text="#{ssms_msg['view.storagePeriod.management.stopTask.text']}"
									  shortDesc="#{ssms_msg['view.storagePeriod.management.stopTask.description']}"
									  action="#{storagePeriodManagementBean.action_stopDataRemoval}"
									  rendered="#{userSession.storagePeriodManagePermission and storagePeriodManagementBean.dataRemovalTaskRunning}">
					</tr:commandButton>
				</tr:panelButtonBar>
				<div class="clear_both"></div>
			</td>
		</tr>
	</table>

	<tr:spacer height="20px" rendered="#{userSession.storagePeriodManagePermission}"/>
	<tr:panelHeader
			text="#{ssms_msg['view.storagePeriod.currentState.title']}"
			size="3"/>
	<tr:spacer height="10px" />
	<tr:outputText partialTriggers="doStartDataRemoval pollId" value="#{storagePeriodManagementBean.currentState}" />

	<tr:spacer height="20px" />
	<tr:panelHeader
			text="#{ssms_msg['view.storagePeriod.management.combinedStatistic.title']}"
			size="3"/>
	<tr:spacer height="15px" />

	<tr:table id="combinateStatistic"
			  value="#{storagePeriodManagementBean.combinedStatistic}" var="combStat"
			  rowBandingInterval="1" rowSelection="none" rows="25"
			  partialTriggers="pollId"
			  emptyText="#{ssms_msg['view.storagePeriod.table.emptyText']}">

		<tr:column
				headerText="#{ssms_msg['view.storagePeriod.table.module']}">
			<tr:outputText value="#{combStat.moduleId}" />
		</tr:column>

		<tr:column
				headerText="#{ssms_msg['view.storagePeriod.table.numberOfRemovedEntities']}">
			<tr:outputText value="#{combStat.amountOfRemovedObjects}" />
		</tr:column>
	</tr:table>

	<tr:spacer height="20px" />
	<tr:panelHeader
			text="#{ssms_msg['view.storagePeriod.newestStatistic.title']}"
			size="3"/>
	<tr:spacer height="15px" />
	<tr:table id="newestStatistic"
		value="#{storagePeriodManagementBean.newestStatistic}" var="statistic"
		rowBandingInterval="1" rowSelection="none" rows="25"
		partialTriggers="pollId"
		emptyText="#{ssms_msg['view.storagePeriod.newestStatistic.emptyText']}">

		<tr:column
			headerText="#{ssms_msg['view.storagePeriod.newestStatistic.module']}">
			<tr:outputText value="#{statistic.module}" />
		</tr:column>

		<tr:column
			headerText="#{ssms_msg['view.storagePeriod.newestStatistic.details']}">
			<tr:column
				headerText="#{ssms_msg['view.storagePeriod.newestStatistic.dryRun']}">
				<tr:outputText value="#{statistic.data.dryRun}" />
			</tr:column>

			<tr:column
					headerText="#{ssms_msg['view.storagePeriod.newestStatistic.storagePeriod']}">
				<tr:outputText value="#{statistic.data.storagePeriod}" />
			</tr:column>

			<tr:column
					headerText="#{storagePeriodManagementBean.columnForNewestStatistic}">
				<tr:outputText value="#{statistic.data.amountOfRemovedObjects}" />
			</tr:column>

			<tr:column
					headerText="#{ssms_msg['view.storagePeriod.newestStatistic.date']}">
				<tr:outputText value="#{statistic.data.time}" />
			</tr:column>
		</tr:column>
	</tr:table>

	<tr:spacer height="20px" />
	<tr:panelHeader
			text="#{ssms_msg['view.storagePeriod.settings.title']}"
			size="3"/>
	<tr:spacer height="15px" />
	<tr:table id="backgroundJobSettings"
			  value="#{storagePeriodManagementBean.backgroundJobSettings}" var="settigns"
			  rowBandingInterval="1" rowSelection="none">
		<tr:column
				headerText="#{ssms_msg['view.storagePeriod.settings.name']}">
			<tr:outputText value="#{settigns.name}" />
		</tr:column>
		<tr:column
				headerText="#{ssms_msg['view.storagePeriod.settings.value']}">
			<tr:outputText value="#{settigns.value}" />
		</tr:column>
	</tr:table>
</f:subview>