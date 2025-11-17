package com.kobil.ssms.kernel.logic;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelMonitoring;
import com.kobil.ssms.kernel.entity.KernelMonitoring_;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.info.KsEntry;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.query.SsmsQueryResultList;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.TracingUtils;
import com.kobil.ssms.kernel.presentation.b2b.MonitoringParam;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.KernelMonitoringBean;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.MonitorRecordDto;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.MonitorRecordDtos;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.MonitorRecordNodeDto;
import com.kobil.utils.StreamUtils;

/**
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
@ApplicationScoped
public class MonitorLogic {

	@Inject
	SsmsTasksManager ssmsTasksManager;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	EntityManager entityManager;

	@Inject
	KernelCommunicationLogicAbstract kernelCommunicationLogic;

	@Inject
	private KernelCommunicationInterface kernelCommunicationInterface;

	int lastMonitoringStatisticInterval; // minutes

	private static Logger logger = Logger.getLogger(MonitorLogic.class);
	
	private static final String COLLECTED_MONITORING = "Collected Monitoring Data";
	
	private static final String NOT_PROCESSED_MSG = "Collected Monitoring Data is not processed, because this SSMS is not master.";

	int addIntervals = 0;

	public void init() {
		lastMonitoringStatisticInterval = kernelSettings.getMonitoringStatisticInterval();
		addIntervals = 0;
		if (lastMonitoringStatisticInterval > 0) {
			try {
				ssmsTasksManager.executeWithInterval(new MonitorTask(), 2, lastMonitoringStatisticInterval,
						TimeUnit.MINUTES);
			} catch (SsmsTaskException e) {
				logger.error("Failed to schedule MonitorTask.", e);
				throw new RuntimeException(e);
			}
		}

	}

	public void listenSettings(@Observes KernelSettings kernelmSettings) {
		if (kernelSettings.getMonitoringStatisticInterval() == lastMonitoringStatisticInterval) {
			return;
		}
		addIntervals = 0;
		lastMonitoringStatisticInterval = kernelSettings.getMonitoringStatisticInterval();
		if (lastMonitoringStatisticInterval > 0) {
			try {
				ssmsTasksManager.executeWithInterval(new MonitorTask(), 2, lastMonitoringStatisticInterval,
						TimeUnit.MINUTES);
			} catch (SsmsTaskException e) {
				logger.error("Failed to schedule MonitorTask.", e);
				throw new RuntimeException(e);
			}
		}

	}

	@Transactional
	public void getherDataAndDeleteHistory() {
		TraceManager traceManager = CDIUtils.getReference(TraceManager.class);
		if (kernelCommunicationLogic.isMaster() == false) {
			traceManager.putAttribute(Constants.TRACING_INFO_ATTR, TracingUtils.getStringAttributeValue(NOT_PROCESSED_MSG));
			return;
		}

		List<NodeResponse<SsmsNodeSystemInfo>> nodes;

		try {
			nodes = kernelCommunicationInterface.getNodeSystemInformations();
		} catch (LogicLayerException e) {
			logger.error("cannot retrieve node system informations", e);
			nodes = new ArrayList<>();
		}
		logger.debug("Collecting Monitoring data from " + nodes.size() + " nodes: " + nodes);

		List<MonitorRecordNode> monitorNodes = new ArrayList<>(nodes.size());
		MonitorRecordNode monitorRecordNode;
		Collection<ModuleInformation> moduleInformations;
		ArrayList<KsEntry> propertyEntries;
		for (NodeResponse<SsmsNodeSystemInfo> nodeResponse : nodes) {

			moduleInformations = nodeResponse.getData().getModulesInformation();
			if (moduleInformations != null) {
				for (ModuleInformation moduleInformation : moduleInformations) {
					moduleInformation.setModuleManifest(null);
					propertyEntries = new ArrayList<>();
					for (KsEntry ksEntry : moduleInformation.getModuleProperties()) {
						if (ksEntry.getName().contains(Constants.MONITORING_SEPERATOR)) {
							propertyEntries.add(ksEntry);
						}
					}
					moduleInformation.setModuleProperties(propertyEntries);
				}
			}

			monitorRecordNode = new MonitorRecordNode(nodeResponse.getNodeID(), nodeResponse.getNodeType().name(),
					nodeResponse.getState().name(), moduleInformations);
			monitorNodes.add(monitorRecordNode);
		}

		StringWriter stringWriter = new StringWriter();
		MonitorRecord monitorRecord = new MonitorRecord(monitorNodes);
		JAXBContext jc;
		try {
			jc = JAXBContext.newInstance(MonitorRecord.class);
			Marshaller marshaller = jc.createMarshaller();
			marshaller.marshal(monitorRecord, stringWriter);
		} catch (JAXBException exp) {
			logger.warn("Can't serialize the monitoring data", exp);
			stringWriter.append(exp.toString());
		}
		KernelMonitoring kernelMonitorig = new KernelMonitoring(new Date(), stringWriter.toString());
		entityManager.persist(kernelMonitorig);

		// should we delete history

		if (addIntervals > 0) {
			addIntervals -= lastMonitoringStatisticInterval;
			return;
		}
		addIntervals = 60;
		/*
		 * Do history eviction every hour
		 */
		GregorianCalendar calendar = new GregorianCalendar();
		int hour = calendar.get(Calendar.HOUR_OF_DAY);
		hour = hour - kernelSettings.getMonitoringHistory();
		calendar.set(Calendar.HOUR_OF_DAY, hour);

		List<KernelMonitoring> kernelMonitorings = getKernelMonitoringOlderThan(calendar.getTime());
		processTimeoutEntries(kernelMonitorings);
		traceManager.putAttribute(Constants.TRACING_INFO_ATTR, TracingUtils.getStringAttributeValue(COLLECTED_MONITORING));
	}

	/**
	 * @param kernelMonitorings
	 */
	private void processTimeoutEntries(List<KernelMonitoring> kernelMonitorings) {
		int count = 0;
		for (KernelMonitoring timedOutItem : kernelMonitorings) {
			try {
				entityManager.remove(timedOutItem);
				count++;
			} catch (PersistenceException pe) {
				logger.error("Could not remove timed out nonce entry. " + pe.getMessage(), pe);
			}
		}
		if (logger.isDebugEnabled()) {
			logger.debug(count + " monitoring record(s) removed.");
		}
	}

	/**
	 * @param pointInTime
	 * @return list of kernel monitoring records
	 */
	public List<KernelMonitoring> getKernelMonitoringOlderThan(final Date pointInTime) {

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelMonitoring> cQuery = cb.createQuery(KernelMonitoring.class);
		Root<KernelMonitoring> root = cQuery.from(KernelMonitoring.class);
		cQuery.select(root);

		Predicate pointInTimePredicate = cb.lessThanOrEqualTo(root.get(KernelMonitoring_.timestamp), pointInTime);
		cQuery.where(pointInTimePredicate);

		TypedQuery<KernelMonitoring> typedQuery = entityManager.createQuery(cQuery);
		typedQuery.setMaxResults(kernelSettings.getTableMaximumLength()); // limit the amount returned
		return typedQuery.getResultList();
	}

	/**
	 * @param monitoringParam
	 * @return list of kernel monitoring records
	 */
	public List<KernelMonitoring> getKernelMonitoring(MonitoringParam monitoringParam) {

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelMonitoring> cQuery = cb.createQuery(KernelMonitoring.class);
		Root<KernelMonitoring> root = cQuery.from(KernelMonitoring.class);
		cQuery.select(root);

		Predicate fromPredicate = null;
		if (monitoringParam.getFromDate() != null) {
			fromPredicate = cb.greaterThanOrEqualTo(root.get(KernelMonitoring_.timestamp),
					monitoringParam.getFromDate());
			cQuery.where(cb.and(fromPredicate));
		}
		Predicate toPredicate = null;
		if (monitoringParam.getToDate() != null) {
			toPredicate = cb.lessThanOrEqualTo(root.get(KernelMonitoring_.timestamp), monitoringParam.getToDate());
			if (fromPredicate == null) {
				cQuery.where(cb.and(toPredicate));
			} else {
				cQuery.where(cb.and(toPredicate, fromPredicate));
			}

		}

		TypedQuery<KernelMonitoring> typedQuery = entityManager.createQuery(cQuery);

		if (monitoringParam.getOffset() > 0) {
			typedQuery.setFirstResult(monitoringParam.getOffset());
		}

		typedQuery.setMaxResults(monitoringParam.getRowLimit()); // limit the amount returned
		return typedQuery.getResultList();
	}

	public static String createNodeIdentifier(final String nodeId, final String nodeType) {
		return nodeId + "-" + nodeType;
	}

	public List<MonitorRecordDto> createMonitoringRecordDtoList(final List<KernelMonitoring> monitoringItems,
			final String filter) throws LogicLayerException {

		List<MonitorRecordDto> monitoringRecordsDtos = new ArrayList<>();

		for (KernelMonitoring monitoringItem : monitoringItems) {

			MonitorRecord monitorRecord = unmarshal(monitoringItem);

			List<ModuleInformation> moduleInformations = new ArrayList<>();

			boolean moduleInformationsExist = gatherModuleInformations(monitorRecord, moduleInformations, filter);

			if (moduleInformationsExist) {

				List<MonitorRecordNodeDto> nodes = gatherNodes(monitorRecord, filter);

				// Show only records in GUI which are containing module informations.
				monitoringRecordsDtos
						.add(new MonitorRecordDto(monitoringItem.getTimestamp(), nodes, moduleInformations));
			}
		}

		return monitoringRecordsDtos;

	}

	public static byte[] unmarshal(final MonitorRecordDtos monitorRecords) throws LogicLayerException {

		ByteArrayOutputStream outputStream = null;
		try {
			outputStream = new ByteArrayOutputStream();
			JAXBContext jc = JAXBContext.newInstance(MonitorRecordDtos.class);
			Marshaller marshaller = jc.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			marshaller.marshal(monitorRecords, outputStream);
		} catch (JAXBException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "Failed to marshal object.", e);
		} finally {
			StreamUtils.close(outputStream);
		}

		return outputStream.toByteArray();

	}

	private static MonitorRecord unmarshal(final KernelMonitoring kernelMonitoring) throws LogicLayerException {

		try {
			JAXBContext jc = JAXBContext.newInstance(MonitorRecord.class);
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			StringReader reader = new StringReader(kernelMonitoring.getData());
			MonitorRecord monitorRecord = (MonitorRecord) unmarshaller.unmarshal(reader);
			return monitorRecord;
		} catch (JAXBException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "Failed to unmarshal object.", e);
		}

	}

	private static boolean gatherModuleInformations(final MonitorRecord monitorRecord,
			List<ModuleInformation> moduleInformations, final String filter) {

		boolean moduleInformationsExist = false;

		if (KernelMonitoringBean.getDefaultFilterConstant().equals(filter)) {

			for (MonitorRecordNode monitorRecordNode : monitorRecord.getNodes()) {

				Collection<ModuleInformation> moduleInformationsCollection = monitorRecordNode.getModulesInformation();
				if (moduleInformationsCollection != null) {
					for (ModuleInformation moduleInformation : moduleInformationsCollection) {

						removeCountProperties(moduleInformation);

						if (!moduleInformation.getModuleProperties().isEmpty()) {
							moduleInformationsExist = true;

							if (moduleInformations.contains(moduleInformation)) {
								gatherModuleInformations(moduleInformations, moduleInformation);
							} else {
								moduleInformations.add(moduleInformation);
							}
						}
					}
				}
			}
		} else {

			for (MonitorRecordNode monitorRecordNode : monitorRecord.getNodes()) {

				String nodeIdentifier = createNodeIdentifier(monitorRecordNode.getNodeId(), monitorRecordNode.getType());

				if (nodeIdentifier.equals(filter)) {

					Collection<ModuleInformation> moduleInformationsCollection = monitorRecordNode
							.getModulesInformation();
					if (moduleInformationsCollection != null) {
						for (ModuleInformation moduleInformation : moduleInformationsCollection) {

							if (!moduleInformation.getModuleProperties().isEmpty()) {
								moduleInformationsExist = true;
								moduleInformations.add(moduleInformation);
							}
						}
					}
				}
			}
		}

		return moduleInformationsExist;

	}

	private static void gatherModuleInformations(List<ModuleInformation> moduleInformations,
			final ModuleInformation moduleInformation) {

		List<KsEntry> newProperties = moduleInformation.getModuleProperties();
		boolean foundProperty;

		for (KsEntry newPropwerty : newProperties) {
			foundProperty = false;

			for (ModuleInformation existingModuleInformation : moduleInformations) {

				if (moduleInformation.getId().equals(existingModuleInformation.getId())) {

					List<KsEntry> existingProperties = existingModuleInformation.getModuleProperties();

					for (KsEntry existingProperty : existingProperties) {

						if (newPropwerty.getName().equals(existingProperty.getName())) {
							int existingValue = Integer.parseInt(existingProperty.getValue());
							int newValue = Integer.parseInt(newPropwerty.getValue());
							existingProperty.setValue(Integer.toString((existingValue + newValue)));
							foundProperty = true;
							break;
						}
					}

					if (!foundProperty) {
						existingModuleInformation.addProperty(newPropwerty.getName(), newPropwerty.getValue());
					}
				}
			}
		}

	}

	private static void removeCountProperties(ModuleInformation moduleInformation) {

		List<KsEntry> moduleProperties = moduleInformation.getModuleProperties();
		List<KsEntry> tempModuleProperties = new ArrayList<>();

		for (KsEntry moduleProperty : moduleProperties) {
			if (!moduleProperty.getName().endsWith(Constants.MONITORING_COUNT)) {
				tempModuleProperties.add(moduleProperty);
			}
		}

		moduleInformation.setModuleProperties(tempModuleProperties);

	}

	private static List<MonitorRecordNodeDto> gatherNodes(final MonitorRecord monitorRecord, final String filter) {

		List<MonitorRecordNodeDto> monitorRecordNodeDtos = new ArrayList<>();

		for (MonitorRecordNode node : monitorRecord.getNodes()) {

			String nodeIdentifier = createNodeIdentifier(node.getNodeId(), node.getType());

			if (KernelMonitoringBean.getDefaultFilterConstant().equals(filter) || nodeIdentifier.equals(filter)) {
				monitorRecordNodeDtos.add(new MonitorRecordNodeDto(node.getNodeId(), node.getType(), node.state));
			}

		}

		return monitorRecordNodeDtos;

	}

	public SsmsQueryResultList<KernelMonitoring> getKernelMonitoringList(final CombinedFilter cFilters)
			throws LogicLayerException {

		return getKernelMonitoringList(cFilters, null, null);

	}

	private SsmsQueryResultList<KernelMonitoring> getKernelMonitoringList(final CombinedFilter cFilters,
			final Integer rowLimit, final Integer offset) throws LogicLayerException {

		if (cFilters == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Filter must not be null");
		}

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();

		CriteriaQuery<KernelMonitoring> criteriaQuery = cb.createQuery(KernelMonitoring.class);

		Root<KernelMonitoring> kernelMonitoringRoot = criteriaQuery.from(KernelMonitoring.class);

		criteriaQuery.orderBy(cb.desc(kernelMonitoringRoot.get(KernelMonitoring_.timestamp)));

		Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, kernelMonitoringRoot, cFilters);
		if (whereCond != null) {
			criteriaQuery.where(whereCond);
		}

		TypedQuery<KernelMonitoring> typedQuery = entityManager.createQuery(criteriaQuery);
		if (rowLimit == null) {
			typedQuery.setMaxResults(kernelSettings.getTableMaximumLength() + 1);
		} else {
			typedQuery.setMaxResults(rowLimit);
		}

		if (offset != null) {
			typedQuery.setFirstResult(offset);
		}

		List<KernelMonitoring> result = typedQuery.getResultList();

		SsmsQueryResultList<KernelMonitoring> kernelListQueryResult = new SsmsQueryResultList<KernelMonitoring>();
		if (rowLimit == null && result != null && result.size() > kernelSettings.getTableMaximumLength()) {
			kernelListQueryResult.setTooLargeTableData(true);
			result.remove(kernelSettings.getTableMaximumLength());
		}

		kernelListQueryResult.setResultList(result);

		return kernelListQueryResult;

	}

}
