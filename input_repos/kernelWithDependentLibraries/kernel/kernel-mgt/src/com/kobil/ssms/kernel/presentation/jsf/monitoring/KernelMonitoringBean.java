package com.kobil.ssms.kernel.presentation.jsf.monitoring;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelMonitoring;
import com.kobil.ssms.kernel.entity.KernelMonitoring_;
import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.info.KsEntry;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.query.SsmsQueryResultList;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.ResultEntry;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
@Named("kernelMonitoringBean")
@SessionScoped
public class KernelMonitoringBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelMonitoringBean.class);

	private static final String FILTERS = "kernelMonitoring.filters";

	private static final String FILTER_GROUP = "kernelMonitoring.filterGroup";

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.kernelMonitoring.error.dataRetrievalFailed";

	private static final String MESSAGE_RESULTSET_TOO_LARGE = "view.kernelMonitoring.info.tooMany";

	private static final String DEFAULT_SELECTED = "*";

	private static final String SELECTED_ALL_INFO = "view.kernelMonitoring.info.allSelected";

	private String selectedNodeId;

	private String selectedPeriod = PeriodType.DAY.name();

	private List<String> kernelNodes = new ArrayList<>();

	private transient List<MonitorRecordDto> monitoringDtos = new ArrayList<>();

	private transient MonitorRecordDtos selectedMonitoringDtos;

	private ComponentReference<UIXTable> monitoringItemsTable;

	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	private MonitorLogic monitorLogic;

	@Inject
	private KernelNodeLogic kernelNodeLogic;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	public enum PeriodType {
		DAY, WEEK, MONTH, YEAR
	}

	@Override
	protected String getPageFlowFilterCollectionKey() {
		return FILTERS;
	}

	@Override
	protected String getPageFlowFilterGroupKey() {
		return FILTER_GROUP;
	}

	@Override
	protected void setSelectedElements(Object o) {
		// setSelectedNodeId((String) o);
	}

	@Override
	public UIXTable getDataTable() {
		return getMonitoringItemsTable();
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_MONITORING;
	}

	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getMonitoringItemsTable();
		if (table != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	@Override
	protected void createDefaultFilter(String selectedElement) {
		setLogicalConnector(LogicalOperators.OR);
	}

	@Override
	public String getSelectedDefault() {
		return DEFAULT_SELECTED;
	}

	@Override
	public void removeFilters() {
		super.removeFilters();
		selectedPeriod = PeriodType.WEEK.name();
	}

	public String getDefaultSelectedConstant() {
		return DEFAULT_SELECTED;
	}

	public String getSelectedNodeId() {
		return (this.selectedNodeId == null ? DEFAULT_SELECTED : this.selectedNodeId);
	}

	public void setSelectedNodeId(String selectedNodeId) {
		if (selectedNodeId == null || selectedNodeId.isEmpty()) {
			this.selectedNodeId = null;
		} else {
			this.selectedNodeId = selectedNodeId;			
		}
	}

	public String getSelectedPeriod() {
		return selectedPeriod;
	}

	public void setSelectedPeriod(String selectedPeriod) {
		this.selectedPeriod = selectedPeriod;
	}

	public List<String> getKernelNodes() {
		return kernelNodes;
	}

	public List<MonitorRecordDto> getMonitoringDtos() {
		return monitoringDtos;
	}

	public MonitorRecordDtos getSelectedMonitoringDtos() {
		return selectedMonitoringDtos;
	}

	public void setSelectedMonitoringDtos(MonitorRecordDtos selectedMonitoringDtos) {
		this.selectedMonitoringDtos = selectedMonitoringDtos;
	}

	public UIXTable getMonitoringItemsTable() {
		return monitoringItemsTable == null ? null : monitoringItemsTable.getComponent();
	}

	public void setMonitoringItemsTable(UIXTable monitoringItemsTable) {
		this.monitoringItemsTable = ComponentReference.newUIComponentReference(monitoringItemsTable);
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	public Map<Object, ResultEntry> getResults() {
		return RequestResults.getStatusMap();
	}

	@PostConstruct
	public void init() {

		setSelectedNodeId(DEFAULT_SELECTED);

		List<KernelNode> kernelNodeEntities = new ArrayList<KernelNode>();
		try {
			kernelNodeEntities = kernelNodeLogic.getKernelNodes();
		} catch (PersistenceException e) {
			logger.error(e.getMessage(), e);
		}

		for (KernelNode kernelNode : kernelNodeEntities) {
			kernelNodes.add(MonitorLogic.createNodeIdentifier(kernelNode.getId().getNodeID(), kernelNode.getId()
					.getNodeType().toString()));
		}
	}

	public static String getDefaultFilterConstant() {
		return DEFAULT_SELECTED;
	}

	@CheckPermission(value = KernelPermissions.S_KERNEL_MONITORING_VIEW, messageFaces = MessagingStrategy.EXCEPTION)
	public void reloadMonitoringItems() {
		logger.info("reload MonitoringItems");
		
		List<KernelMonitoring> monitoringItems = new ArrayList<>();
		try {
			monitoringDtos.clear();

			CombinedFilter monitoringFilter = createCombinedFilter();

			SsmsQueryResultList<KernelMonitoring> monitoringListQueryResult = monitorLogic
					.getKernelMonitoringList(monitoringFilter);

			monitoringItems = monitoringListQueryResult.getResultList();

			monitoringDtos = monitorLogic.createMonitoringRecordDtoList(monitoringItems, selectedNodeId);

			if (monitoringListQueryResult.isTooLargeTableData()) {
				addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_RESULTSET_TOO_LARGE,
						kernelSettings.getTableMaximumLength());
			}
			logger.info("Number of found MonitoringItems: " + this.monitoringDtos.size());
		} catch (LogicLayerException | PersistenceException e) {
			logger.warn("Reloading of kernel monitoring data has failed", e);
			// clear the old data
			monitoringItems.clear();
			monitoringDtos.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		jsfKernelBean.addPartialTarget(getDataTable());
		jsfKernelBean.addPartialTarget(getFilterGroup());
		jsfKernelBean.addPartialTarget(getMessageDisplay());
		
		if(selectedNodeId.equals(DEFAULT_SELECTED)) {
			addFacesMessage(FacesMessage.SEVERITY_INFO, SELECTED_ALL_INFO);
		}
	}

	public void valueChangeListener_selectedNodeId(ValueChangeEvent e) {
		this.setSelectedNodeId((String) e.getNewValue());
	}

	@CheckPermission(value = KernelPermissions.S_KERNEL_MONITORING_VIEW, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_downloadMonitorRecords() {
		String nodeId;
		if (selectedNodeId == null || selectedNodeId.equals("*")) {
			nodeId = "allNodes";
		} else {
			nodeId = selectedNodeId;
		}
		logger.info("downloadMonitorRecords for nodeId=" + nodeId);

		selectedMonitoringDtos = new MonitorRecordDtos();
		for (MonitorRecordDto monitorRecordDto : monitoringDtos) {
			selectedMonitoringDtos.getMonitorRecords().add(monitorRecordDto);
		}

		byte[] xmlData;
		OutputStream outStream = null;
		try {
			xmlData = MonitorLogic.unmarshal(selectedMonitoringDtos);

			FacesContext facesContext = FacesContext.getCurrentInstance();
			ExternalContext externalContext = facesContext.getExternalContext();
			externalContext.responseReset();
			externalContext.setResponseContentType("application/octet-stream");
			externalContext.addResponseHeader("Content-Disposition", "attachment; filename=\"" + nodeId
					+ "-monitoring.xml\"");

			outStream = externalContext.getResponseOutputStream();
			outStream.write(xmlData);

			outStream.flush();
			facesContext.responseComplete();
		} catch (IOException | LogicLayerException e) {
			logger.warn("Failed to download monitoring records.", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);
			return;
		} finally {
			StreamUtils.close(outStream);
		}

		logger.info("downloadMonitorRecords succeeded. length=" + xmlData.length);
		jsfKernelBean.addPartialTarget(getMessageDisplay());
	}

	@CheckPermission(value = KernelPermissions.S_KERNEL_MONITORING_VIEW, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_downloadMonitorRecordsCsv() {
		OutputStream outStream = null;
		PrintWriter printWriter = null;
		String value;

		String nodeId;
		if (selectedNodeId == null || selectedNodeId.equals("*")) {
			nodeId = "allNodes";
		} else {
			nodeId = selectedNodeId;
		}
		logger.info("downloadMonitorRecordsCsv for nodeId=" + nodeId);

		try {
			FacesContext facesContext = FacesContext.getCurrentInstance();
			ExternalContext externalContext = facesContext.getExternalContext();
			externalContext.responseReset();
			externalContext.setResponseContentType("application/octet-stream");
			externalContext.addResponseHeader("Content-Disposition", "attachment; filename=\"" + nodeId
					+ "-monitoring.csv\"");

			outStream = externalContext.getResponseOutputStream();

			printWriter = new PrintWriter(outStream); // FIXME - Findbug complains about DM_DEFAULT_ENCODING , when convert byte[] into String a charset should be given .. but which to use here
			printWriter.append("TimeStamp\t");
			MonitorRecordDto monitorRecordDto = monitoringDtos.get(0);
			String moduleId;
			for (ModuleInformation moduleInformation : monitorRecordDto.getModuleInformation()) {
				moduleId = moduleInformation.getId();
				for (KsEntry ksEntry : moduleInformation.getModulePropertiesText()) {
					printWriter.append(moduleId);
					printWriter.append('-');
					printWriter.append(ksEntry.getName());
					printWriter.append('\t');
				}
			}

			for (MonitorRecordNodeDto monitorRecordNodeDto : monitorRecordDto.getNodes()) {
				printWriter.append("Node-");
				printWriter.append(monitorRecordNodeDto.getType());
				printWriter.append("-");
				printWriter.append(monitorRecordNodeDto.getNodeId());
				printWriter.append('\t');

			}
			/*
			 * Now the data
			 * 
			 */

			for (MonitorRecordDto monitorRecordDto2 : monitoringDtos) {
				printWriter.append("\r\n");
				printWriter.append(monitorRecordDto2.getMonitoringDate().toString());
				printWriter.append("\t");
				for (ModuleInformation moduleInformation : monitorRecordDto2.getModuleInformation()) {
					for (KsEntry ksEntry : moduleInformation.getModulePropertiesText()) {
						value = ksEntry.getValue();
						if (value.endsWith("KBytes")) {
							printWriter.append(value.substring(0, value.length() - 11));
						} else {
							printWriter.append(value);
						}
						printWriter.append('\t');
					}
				}

				for (MonitorRecordNodeDto monitorRecordNodeDto : monitorRecordDto2.getNodes()) {
					if (monitorRecordNodeDto.getState().equals("ONLINE")) {
						printWriter.append("1\t");
					} else {
						printWriter.append("0\t");
					}

				}
			}
			printWriter.append("\r\n");
			printWriter.flush();
			facesContext.responseComplete();
		} catch (IOException e) {
			logger.error("Failed to download monitoring records.", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);
			return;

		} finally {
			StreamUtils.close(printWriter);
			StreamUtils.close(outStream);
		}

		logger.info("downloadMonitorRecordsCsv succeeded." );
		jsfKernelBean.addPartialTarget(getMessageDisplay());
	}

	private CombinedFilter createCombinedFilter() {

		FilterCollection<UsableSearchFilter> monitoringFilter = this.getFilterCollection();
		if (monitoringFilter == null || monitoringFilter.isEmpty()) {
			addDefaultFilter();

			monitoringFilter = this.getFilterCollection();
			if (monitoringFilter == null) {
				monitoringFilter = new FilterCollection<>(LogicalOperators.AND);
			}
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(
				LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, monitoringFilter);

		assert (selectedPeriod != null);
		if (!selectedPeriod.equals("UNLIMITED")) {
			// Calculate the default time period starting date
			Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
			calendar.set(Calendar.HOUR_OF_DAY, 0);
			calendar.set(Calendar.MINUTE, 0);
			calendar.set(Calendar.SECOND, 0);
			calendar.set(Calendar.MILLISECOND, 0);

			PeriodType type = PeriodType.valueOf(selectedPeriod);
			switch (type) {
			case DAY:
				calendar.add(Calendar.DATE, -2);
				break;
			case WEEK:
				calendar.add(Calendar.DATE, -8);
				break;
			case MONTH:
				calendar.add(Calendar.MONTH, -1);
				calendar.add(Calendar.DATE, -1);
				break;
			case YEAR:
				calendar.add(Calendar.YEAR, -1);
				calendar.add(Calendar.DATE, -1);
				break;
			}

			InternalSearchFilter dateFilter = JPAFilterHelper.createDateInternalSearchFilter(1,
					KernelMonitoring_.timestamp, FilterConditionType.GREATER, calendar.getTime());

			internalFilters.addFilter(dateFilter);
		}

		return cFilter;

	}

}
