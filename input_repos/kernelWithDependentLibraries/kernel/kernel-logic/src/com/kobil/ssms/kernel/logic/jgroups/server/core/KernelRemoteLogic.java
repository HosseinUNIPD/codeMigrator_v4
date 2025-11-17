package com.kobil.ssms.kernel.logic.jgroups.server.core;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.ZipOutputStream;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.logic.diagnostics.DatabaseDiagnostics;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtils;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtils.XMLElement;
import com.kobil.ssms.kernel.logic.diagnostics.ModuleDiagnostics;
import com.kobil.ssms.kernel.logic.diagnostics.NodeDiagnostics;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.group.AutoGroupingState;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.jgroups.server.RemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcScope;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleControlException;
import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.utils.ValidationUtils;

/**
 * extends {@link RemoteLogic} that allows to direct RPC jgroups calls to other modules. 
 * The method {@link #rpc(SsmsRpcMethodCall)} that directs calls to implementation of {@link RemoteLogic} 
 * has been moved here from the ServerLogic class, which is now replaced by this class. 
 * 
 * This also means that the public methods of this class can be directly invoked without having to use {@link SsmsRpcMethodCall}
 * objects.
 * 
 * This class implements the interface {@code MethodLookup} to reduce the number of bytes 
 * that need to be transported per RPC call.
 *
 * @author Simon Kulessa
 */
@ApplicationScoped
@UsedOutsideOfRequestScope
public class KernelRemoteLogic extends RemoteLogic {
	
	private static final Logger logger = LogManager.getLogger(KernelRemoteLogic.class);
	
	public static final short SET_NODE_STATE = 0;
	public static final short GET_NODE_SYSTEM_INFORMATION = 1;
	public static final short CLUSTER_EVENT = 2;
	public static final short DIAGNOSTICS = 3;
	public static final short EVICT_2ND_CACHE = 4;
	public static final short SUBTENANT_DIAGNOSTIC = 5;
	public static final short AUTO_GROUPING = 6;

	@Inject
	ModuleManager moduleManager;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	EntityManagerProducer emp;

	@Inject
	LicenceService licenceService;

	@Inject
	KernelNodeLogic kernelNodeLogic;

	@Inject
	KernelCommunicationLogicAbstract kernelCommunicationLogic;

	@Inject
	InformationManager informationManager;
	
	@Inject
	SsmsMonitorManager ssmsMonitorManager;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	KernelGroupLogic kernelGroupLogic;
	
	private EvictionSampler sampler; 
	
	/**The nodeID of a node is not supposed to change during runtime,
	 * so we initialize the value and store it over here*/
	private String nodeID;

	// The nodeType of a node is not supposed to change during runtime,
	// so we initialize the value and store it over here
	private SsmsNodeType nodeType;
	
	@PostConstruct
	void init() {

		nodeID = localConfigProvider.getLocalNodeID();
		nodeType = SettingsProducer.getNodeType();
		
		assert (nodeType != null);
		sampler = new EvictionSampler(CommunicationManager.constructMemberName(nodeID, nodeType));
		ssmsMonitorManager.registerNewJmxMetric(sampler, EvictionSamplerMBean.class);
		methodList = new String[7];
		
		putMethod(SET_NODE_STATE, "setNodeState");
		putMethod(GET_NODE_SYSTEM_INFORMATION, "getNodeSystemInformations");
		putMethod(CLUSTER_EVENT, "clusterEvent");
		putMethod(DIAGNOSTICS, "diagnostics");
		putMethod(EVICT_2ND_CACHE, "evict2ndCache");
		putMethod(SUBTENANT_DIAGNOSTIC, "subTenantDiagnostics");
		putMethod(AUTO_GROUPING, "handleAutoGroupingRequest");
	}
	
	@Override
	public Object handle(short methodId, Object[] parameterValues) throws LogicLayerException, IOException {
		switch (methodId) {
		case SET_NODE_STATE:
			return setNodeState((SsmsNodeState) parameterValues[0]);
		case GET_NODE_SYSTEM_INFORMATION:
			return getNodeSystemInformations();
		case CLUSTER_EVENT:
			return clusterEvent((String)parameterValues[0], (int)parameterValues[1], parameterValues[2]);
		case DIAGNOSTICS:
			return diagnostics((Date) parameterValues[0]);
		case EVICT_2ND_CACHE:
			evict2ndCache((Class<?>) parameterValues[0], (Serializable)parameterValues[1], (String[])parameterValues[2]);
			return null;
		case SUBTENANT_DIAGNOSTIC:
			return subTenantDiagnostics();
		case AUTO_GROUPING:
			return handleAutoGroupingRequest();
		default:
			throw new IllegalArgumentException("Unexpected methodId: " + methodId);
		}
	}
	
	@Override
	public String getModuleID() {
		return KernelModuleControl.ID;
	}

	@Override
	public SsmsRpcScope getRpcScope() {
		return SsmsRpcScope.LOGIC;
	}

	public String getNodeID() {
		return this.nodeID;
	}

	public SsmsNodeType getNodeType() {
		return this.nodeType;
	}

	public String getMemberName() {
		return CommunicationManager.constructMemberName(nodeID, nodeType);
	}

	public boolean isReachable() {
		logger.debug(() -> String.format("Received request to check whether the node (%s, %s) is reachable", nodeID,
				SettingsProducer.getNodeType()));
		return true;
	}

	public synchronized boolean setNodeState(SsmsNodeState nodeState) throws LogicLayerException {

		ValidationUtils.validateNotNull(nodeState, "nodeState must not be null");

		EntityManager em = null;
		try {
			em = emp.getUnmanagedEntitymanager();

			KernelNode node = kernelNodeLogic.retrieveKernelNode(em, nodeID, nodeType);
			SsmsNodeState currentState = node.getNodeState();
			logger.debug(() -> String.format("Received event for node (%s,%s) to change node state from '%s' to '%s'",
					nodeID, nodeType, currentState, nodeState));

			if (currentState != nodeState) {
				switch (nodeState) {
				case ENABLED:
					moduleManager.startModules();
					break;
				case DISABLED:
					moduleManager.stopModules();
					break;
				default: // nothing to do
					break;
				}

				try {
					em.getTransaction().begin();
					kernelNodeLogic.updateKernelNodeState(em, nodeID, nodeType, nodeState);
					em.getTransaction().commit();
				} catch (PersistenceException e) {
					if (em.getTransaction().isActive()) {
						em.getTransaction().rollback();
					}
					throw e;
				}

				return true;
			}

			return false;

		} finally {
			EntityManagerHelper.close(em);
		}
	}
	
	/**
	 * Comparator for setting the order of the modules in the system information.
	 */
	private static class ModuleInformationComparator implements Comparator<ModuleInformation>, Serializable {

		private static final long serialVersionUID = 1L;

		@Override
		public int compare(ModuleInformation o1, ModuleInformation o2) {
			return o1.getModuleManifest().getModuleId().compareTo(o2.getModuleManifest().getModuleId());
		}
	}

	public SsmsNodeSystemInfo getNodeSystemInformations() {

		logger.debug(() -> String.format("Received event for node (%s,%s) to update node system informations", nodeID,
				SettingsProducer.getNodeType()));

		SsmsNodeSystemInfo ssmsNodeSystemInfo = new SsmsNodeSystemInfo();
		List<ModuleInformation> modulesInformation = moduleManager.getModulesInformation();
		modulesInformation.sort(new ModuleInformationComparator());

		ssmsNodeSystemInfo.setModulesInformation(modulesInformation);
		ssmsNodeSystemInfo.setSsmsVersion(KernelModuleControl.getSsmsVersion());

		logger.debug(ssmsNodeSystemInfo.toString());

		return ssmsNodeSystemInfo;
	}

	/**
	 * @param moduleID
	 * @param clusterEvent
	 * @param obj
	 * @return
	 */
	public boolean clusterEvent(String moduleID, int clusterEvent, Object obj) {

		logger.debug(() -> String.format("Received cluster event '%s' for module '%s' on node (%s,%s)",
				ClusterEvent.describe(clusterEvent), moduleID, nodeID, SettingsProducer.getNodeType()));

		if (ClusterEvent.LICENCE_UPDATE == clusterEvent) {
			licenceService.licenceUpdated();
			moduleManager.clusterEventForAll(clusterEvent, obj); // inform all other modules
			return true;
		}

		try {
			moduleManager.clusterEvent(moduleID, clusterEvent, obj);
			return true;

		} catch (ModuleControlException e) {
			logger.error("Failed to update the module settings for " + moduleID, e);
			return false;
		}
	}

	/**
	 * 
	 * 
	 * @param logDate
	 * @return
	 * @throws LogicLayerException
	 * @throws IOException
	 */
	public synchronized byte[] diagnostics(Date logDate) throws LogicLayerException, IOException {
		
		logger.info("start gathering diagnostic informations");
		
		long maxFileSize = (1024 * 1024) * kernelSettings.getDiagnosticsMaxFileSize();
		
		// set common node info
		NodeDiagnostics nodeDiagnostics = new NodeDiagnostics();
		nodeDiagnostics.setNodeId(nodeID);
		nodeDiagnostics.setNodeType(nodeType.name());

		SsmsNode ssmsNode = DiagnosticUtils.getSsmsNode(kernelCommunicationLogic.getNodes(), nodeID, nodeType);
		if (ssmsNode != null) {
			nodeDiagnostics.setOnline(ssmsNode.isOnline());
			nodeDiagnostics.setState(ssmsNode.getNodeState().name());
			nodeDiagnostics.setInternalUrl(ssmsNode.getInternalUrl().toString());
			nodeDiagnostics.setExternalUrl(ssmsNode.getExternalUrl().toString());
		}

		// set database info
		DatabaseDiagnostics databaseDiagnostics = new DatabaseDiagnostics();
		databaseDiagnostics.setDatabaseType(informationManager.getDataBaseType());
		databaseDiagnostics.setSchemaVersions(DiagnosticUtils.kernelVersions2schemaVersions(informationManager
				.getKernelSchemaVersions()));
		nodeDiagnostics.setDatabaseDiagnostics(databaseDiagnostics);
		
		// set modules specific info
		List<ModuleDiagnostics> moduleDiagnostics = moduleManager.diagnostics();
		nodeDiagnostics.setModuleDiagnostics(moduleDiagnostics);
		logger.info("... gathered database related informations");
		
		// zip information
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED); // level 9 was too slow, so we use level 1
														// instead because the resulting size is not much different
		
		try {
			DiagnosticUtils.getZippedNodeDiagnostics(zipOutputStream, nodeID + "_" + nodeType.name()
					+ DiagnosticUtils.diagnosticsAppendix, nodeDiagnostics);
			logger.info("... gathered node diagnostics");

			// add log file
			DiagnosticUtils.getZippedLog(zipOutputStream, nodeID, logDate, maxFileSize);

			// add zipped log if necessary
			if (addAdditionalMgtNodeData()) {
				// add maxConfigValues.properties
				File maxPropertiesFile = new File(SettingsProducer.getSsmsHome() + "/" + "maxConfigValues.properties");
				DiagnosticUtils.getZippedFile(zipOutputStream, maxPropertiesFile, nodeID, true, maxFileSize);

				File configUtilConfigXml = new File(SettingsProducer.getSsmsHome() + "/configutil/config.xml");
				DiagnosticUtils.getZippedFileWithoutSecrets(zipOutputStream, configUtilConfigXml, nodeID,
						maxFileSize, XMLElement.TAG, Arrays.asList("databaseEncryptionKey")); 

				File serverXml = new File(SettingsProducer.getSsmsInstall() + "/tomcat/conf/server.xml");
				DiagnosticUtils.getZippedFileWithoutSecrets(zipOutputStream, serverXml, nodeID, maxFileSize,
						XMLElement.ATTRIBUTE, Arrays.asList("truststorePass", "keystorePass"));

				File ehcacheMGTXml = new File(SettingsProducer.getSsmsHome() + "/ehcache/ehcache3-MGT.xml");
				DiagnosticUtils.getZippedFile(zipOutputStream, ehcacheMGTXml, nodeID, true, maxFileSize);
				
				// add tomcat logs
				DiagnosticUtils.getZippedTomcatLogs(zipOutputStream, nodeID, logDate, maxFileSize);
				logger.info("... gathered tomcat logs");
				
				// add zipped module settings
				for (ModuleDiagnostics moduleDiagnostic : moduleDiagnostics) {
					if (moduleDiagnostic.getData() == null) {
						continue;
					}
					
					byte[] moduleSettings = moduleDiagnostic.getData().getSettings(); 
					if (moduleSettings != null) {
						DiagnosticUtils.getZippedDataAsFile(zipOutputStream, moduleSettings, moduleDiagnostic.getModuleId() + DiagnosticUtils.settingsAppendix, nodeID);
					}
				}
				logger.info("... gathered module related settings files");
			}
			
			if (addAdditionalSvcNodeData()) {
				// add ehcache3-SVC.xml				
				File ehcacheSVCXml = new File(SettingsProducer.getSsmsHome() + "/ehcache/ehcache3-SVC.xml");
				DiagnosticUtils.getZippedFile(zipOutputStream, ehcacheSVCXml, nodeID, true, maxFileSize);
				
				logger.info("... gathered (optional) ehcache3-SVC.xml ");
			}
			
			StreamUtils.close(zipOutputStream);
			
			return baos.toByteArray();
		} finally {
			
			logger.info("finished gathering diagnostic informations");
			StreamUtils.close(baos);
		}
	}
	
	/**
	 * 
	 * 
	 * 
	 * @return
	 * @throws LogicLayerException
	 * @throws IOException
	 */
	public synchronized byte[] subTenantDiagnostics() throws LogicLayerException {
		
		logger.info("start gathering subTenantdiagnostic informations");
		
		// set common node info
		NodeDiagnostics nodeDiagnostics = new NodeDiagnostics();
		nodeDiagnostics.setNodeId(nodeID);
		nodeDiagnostics.setNodeType(nodeType.name());

		SsmsNode ssmsNode = DiagnosticUtils.getSsmsNode(kernelCommunicationLogic.getNodes(), nodeID, nodeType);
		if (ssmsNode != null) {
			nodeDiagnostics.setOnline(ssmsNode.isOnline());
			nodeDiagnostics.setState(ssmsNode.getNodeState().name());
			nodeDiagnostics.setInternalUrl(ssmsNode.getInternalUrl().toString());
			nodeDiagnostics.setExternalUrl(ssmsNode.getExternalUrl().toString());
		}

		// set database info
		DatabaseDiagnostics databaseDiagnostics = new DatabaseDiagnostics();
		databaseDiagnostics.setDatabaseType(informationManager.getDataBaseType());
		databaseDiagnostics.setSchemaVersions(DiagnosticUtils.kernelVersions2schemaVersions(informationManager
				.getKernelSchemaVersions()));
		nodeDiagnostics.setDatabaseDiagnostics(databaseDiagnostics);
		
		// set modules specific info
		List<ModuleDiagnostics> moduleDiagnostics = moduleManager.diagnostics();
		nodeDiagnostics.setModuleDiagnostics(moduleDiagnostics);

		logger.info("... gathered database related informations");
		
		// zip information
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED); // level 9 was too slow, so we use level 1
														// instead because the resulting size is not much different
		try {
			// add zipped log if necessary
			if (addAdditionalMgtNodeData()) {
				// add zipped module settings
				for (ModuleDiagnostics moduleDiagnostic : moduleDiagnostics) {
					if (moduleDiagnostic.getData() == null) {
						continue;
					}
					
					byte[] moduleSettings = moduleDiagnostic.getData().getSettings(); 
					if (moduleSettings != null) {
						DiagnosticUtils.getZippedDataAsFile(zipOutputStream, moduleSettings, moduleDiagnostic.getModuleId() 
								+ DiagnosticUtils.settingsAppendix, nodeID);
					}
				}
				
				logger.info("... gathered module related settings xml");
			}
			
			StreamUtils.close(zipOutputStream);
			
			return baos.toByteArray();
		} finally {
			
			logger.info("finished gathering diagnostic informations");
			StreamUtils.close(baos);
		}
	}

	/**
	 * @return
	 * @throws LogicLayerException
	 */
	private boolean addAdditionalMgtNodeData() throws LogicLayerException {
		return (nodeType == SsmsNodeType.MGT ||
				(nodeType == SsmsNodeType.SVC && !kernelCommunicationLogic.isActiveMember(nodeID, SsmsNodeType.MGT)));
	}
	
	/**
	 * @return
	 * @throws LogicLayerException
	 */
	private boolean addAdditionalSvcNodeData() throws LogicLayerException {
		return (nodeType == SsmsNodeType.SVC ||
				(nodeType == SsmsNodeType.MGT && !kernelCommunicationLogic.isActiveMember(nodeID, SsmsNodeType.SVC)));
	}

	public void evict2ndCache(Class<?> entityClass, Serializable id, String... queryRegion) {
		if (logger.isDebugEnabled()) {
			logger.debug("Received evict2ndCache Class={} ID={} Regions={}", entityClass.getName(), id,
					Arrays.toString(queryRegion));
		}
		// TODO can we get more details (e.g. from region) ??
		// Received evict2ndCache Class=com.kobil.ssms.kernel.entity.KernelX509CertificateExtension ID=com.kobil.ssms.kernel.entity.KernelX509CertificatePK@172e7f55 Region=[Ljava.lang.String;@328a1334
		
		sampler.inc(entityClass.getName()); // drive statistics
		
		emp.evict2ndCache(entityClass, id, queryRegion);
	}
	
	public AutoGroupingState handleAutoGroupingRequest() {
		if (kernelCommunicationLogic.isMaster() && SettingsProducer.getNodeType() == SsmsNodeType.MGT) {
			try {
				return kernelGroupLogic.runAutoGroupingProcessOnThisNode();
			} catch (Exception e) {
				logger.error("Error during handleAutoGroupingRequest.", e);
				return AutoGroupingState.FAILED;
			}
		} else {
			return AutoGroupingState.NOT_SUPPORTED_BY_NODE;
		}
	}
	
}
