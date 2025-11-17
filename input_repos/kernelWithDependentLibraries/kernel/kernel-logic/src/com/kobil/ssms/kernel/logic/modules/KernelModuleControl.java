package com.kobil.ssms.kernel.logic.modules;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Event;
import javax.enterprise.inject.Any;
import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.AuditingAction;
import com.kobil.ssms.kernel.logic.auditing.AuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManagerMBean;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.settings.config.module.ManifestHelper;
import com.kobil.ssms.kernel.logic.settings.config.module.ModuleManifest;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitorMBean;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitorMBean;
import com.kobil.ssms.kernel.monitor.ModuleControlMetrics;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Emanuel Galea
 *
 */
@ApplicationScoped
public abstract class KernelModuleControl extends ModuleControl {

	public static final String ID = "kernel";
	private static final int NEEDED_PERSISTENCE_VERSION = 6;
	public static final String RESTRICTION_MAX_PORTAL = "maxPortals";

	@Inject
	private SsmsSyncServiceProviderInterface syncServiceProvider;

	@Inject
	protected SsmsTasksManager ssmsTasksManager;

	@Inject
	SsmsMonitorManager ssmsMonitorManager;

	@Inject
	SyncServicesMonitor syncServicesMonitor;
	
	@Inject
	RequestsStatisticsManager requestsStatisticsManager;

	@Inject
	protected KernelModuleMonitor kernelModuleMonitor;
	
	@Inject
	private KernelTenantLogic kernelTenantLogic;

	@Inject
	private DefaultTenant defaultTenant;

	@Inject
	private IamSettingsProducer iamSettingsProducer;
	
	@Inject
	@Any
	private Event<KernelTenant> kernelTenantUpdateEvent;


	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.logic.modules.ModuleControl#init()
	 */
	public void init() {
		moduleId = ID;
		persistenceSchemaVersion = NEEDED_PERSISTENCE_VERSION;
		settingsProducer = CDIUtils.getReference(KernelSettingsProducer.class);
	}
	
	@Override
	public void start() throws ModuleControlException {

		super.start();

		ssmsMonitorManager.registerNewJmxMetric(syncServicesMonitor, SyncServicesMonitorMBean.class);
		ssmsMonitorManager.registerNewJmxMetric(requestsStatisticsManager, RequestsStatisticsManagerMBean.class);
		ssmsMonitorManager.registerNewJmxMetric(kernelModuleMonitor, KernelModuleMonitorMBean.class);

		if (isStarted()) {
			syncServiceProvider.onModuleStart();
		}
	}	
	
	@PreDestroy
	private void shutdown() {
		syncServiceProvider.onModuleShutdown();
	}
	

	/**
	 * not used for kernel
	 */
	@Override
	public int getCurrentNumberOfDevices(EntityManager em, String restrictionId) {
		return -1;
	}

	@Override
	public boolean clusterEvent(int eventType, Object object) throws ModuleControlException {
		super.clusterEvent(eventType, object); // this will update KernelSettings

		switch (eventType) {

		case ClusterEvent.PORTAL_SERVICES_UPDATE:
			PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
			portalServicesConfigEvent.fire(portalServicesConfig);
			return true;

		case ClusterEvent.ROLE_PERMISSION_UPDATE:
			if (rolePermissionAssignment != null && SettingsProducer.getNodeType() == SsmsNodeType.MGT) {
				try {
					rolePermissionAssignment.updateRolePermissionCache((Collection<Integer>) object);
				} catch (RuntimeException e) {
					throw new ModuleControlException(e);
				}

				return true;
			}
			break;

		case ClusterEvent.TENANT_UPDATE:
			try {
				KernelTenant kernelTenant = kernelTenantLogic.getKernelTenantByKsTenantId((UUID)object);
				kernelTenantUpdateEvent.fire(kernelTenant);
			} catch (KernelTenantException e) {
				logger.warn(String.format("Error retrieving tenant %s that was announced to have changed.",
						object.toString()), e);
				throw new IllegalArgumentException(String.format("Cannot process ksTenantId '%s'.",object.toString()));
			}
			return true;

		case ClusterEvent.DEFAULT_TENANT_UPDATE:
			defaultTenant.clearLocalCache();
			return true;

		// MUL-2740: besides KernelSettings the IamSettings must be updated on SETTINGS_UPDATE, too
		case ClusterEvent.SETTINGS_UPDATE:
			try {
				tenantCtx.initTenantLight((UUID)object);
				if (iamSettingsProducer != null) {
					iamSettingsProducer.updateSettings();
				}
			} catch (SettingsException | KernelTenantException e) {
				throw new ModuleControlException(e);
			}
			return true;

		default: // do nothing
		}
		return false;
	}

	@Override
	public String getResourceClassName() {
		return SSMSMessages.class.getName();
	}

	@Override
	public void updateModuleProperties(ModuleInformation moduleInformation) {
		super.updateModuleProperties(moduleInformation);
		moduleInformation.addProperty(ModuleControlMetrics.SSMS_VERSION, getSsmsVersion());

		kernelModuleMonitor.updateModuleInfo(moduleInformation);

		moduleInformation.addProperty(ModuleControlMetrics.NODE_STARTED_ON, kernelModuleMonitor.getNodeStartedOn());
		moduleInformation.addProperty(ModuleControlMetrics.SYSTEM_DEFAULT_LANGUAGE, kernelModuleMonitor.getSystemDefaultLanguage());
		moduleInformation.addProperty(ModuleControlMetrics.SYSTEM_DEFAULT_CHARSET, kernelModuleMonitor.getSystemDefaultCharset());
		moduleInformation.addProperty(ModuleControlMetrics.SYSTEM_TIME, kernelModuleMonitor.getSystemTime());

		moduleInformation.addPropertyInt(ModuleControlMetrics.AVAILABLE_PROCESSORS, kernelModuleMonitor.getAvailableProcessors());

		moduleInformation.addPropertyKb(ModuleControlMetrics.MAX_MEMORY, kernelModuleMonitor.getMaxMemory());
		moduleInformation.addPropertyKb(ModuleControlMetrics.TOTAL_MEMORY, kernelModuleMonitor.getTotalMemory());
		moduleInformation.addPropertyKb(ModuleControlMetrics.FREE_MEMORY, kernelModuleMonitor.getFreeMemory());
		moduleInformation.addPropertyKb(ModuleControlMetrics.TOTAL_FREE_MEMORY, kernelModuleMonitor.getTotalFreeMemory());
		moduleInformation.addPropertyInt(ModuleControlMetrics.ACTIVE_THREADS, kernelModuleMonitor.getActiveThreads());
		moduleInformation.addProperty(ModuleControlMetrics.INSTALL_PATH, kernelModuleMonitor.getInstallPath());
		moduleInformation.addProperty(ModuleControlMetrics.CONFIGURATION_PATH, kernelModuleMonitor.getConfigurationPath());

		moduleInformation.addProperty(ModuleControlMetrics.DB_POOL_NAME, kernelModuleMonitor.getDBPoolName());
		try {
			moduleInformation.addPropertyInt(ModuleControlMetrics.DB_NUM_BUSY_CONNECTIONS, kernelModuleMonitor.getDBNumBusyConnections());
			moduleInformation.addPropertyInt(ModuleControlMetrics.DB_NUM_IDLE_CONNECTIONS, kernelModuleMonitor.getDBNumIdleConnections());
			moduleInformation.addPropertyInt(ModuleControlMetrics.DB_NUM_CONNECTIONS, kernelModuleMonitor.getDBNumConnections());
			moduleInformation.addPropertyInt(ModuleControlMetrics.DB_NUM_USER_POOLS, kernelModuleMonitor.getDBNumUserPools());
			moduleInformation.addPropertyInt(ModuleControlMetrics.DB_THREAD_POOL_SIZE, kernelModuleMonitor.getDBThreadPoolSize());
			moduleInformation.addPropertyInt(ModuleControlMetrics.DB_THREAD_POOL_NUM_ACTIVE_THREADS, kernelModuleMonitor.getDBThreadPoolNumActiveThreads());
			moduleInformation.addProperty(ModuleControlMetrics.DB_LAST_CONNECTION_TEST_FAILURE, kernelModuleMonitor.getDBLastConnectionTestFailure());
		} catch (SQLException e) {
			logger.error("Could not retrieved c3p0 statistics.", e);
		}

		// SsmsTaskExecutor Pool Information
		moduleInformation.addPropertyInt(ModuleControlMetrics.TASK_POOL_ACTIVE, kernelModuleMonitor.getTaskPoolActive());
		moduleInformation.addPropertyInt(ModuleControlMetrics.TASK_POOL_POOL_SIZE, kernelModuleMonitor.getTaskPoolPoolSize());
		moduleInformation.addPropertyInt(ModuleControlMetrics.TASK_POOL_LARGEST_POOL_SIZE, kernelModuleMonitor.getTaskPoolLargestPoolSize());
		moduleInformation.addPropertyLong(ModuleControlMetrics.TASK_POOL_COMPLETED_TASK, kernelModuleMonitor.getTaskPoolCompletedTask());
		moduleInformation.addPropertyLong(ModuleControlMetrics.TASK_POOL_TASK, kernelModuleMonitor.getTaskPoolTask());

		// SsmsTaskExecutor for OneShot tasks Pool Information
		moduleInformation.addPropertyInt(ModuleControlMetrics.TASK_POOL_ONE_SHOT_TASK_ACTIVE, kernelModuleMonitor.getTaskPoolActiveOneShotTask());
		moduleInformation.addPropertyInt(ModuleControlMetrics.TASK_POOL_POOL_ONE_SHOT_TASK_SIZE, kernelModuleMonitor.getTaskPoolPoolSizeOneShotTask());
		moduleInformation.addPropertyInt(ModuleControlMetrics.TASK_POOL_ONE_SHOT_TASK_LARGEST_POOL_SIZE, kernelModuleMonitor.getTaskPoolLargestPoolSizeOneShotTask());
		moduleInformation.addPropertyLong(ModuleControlMetrics.TASK_POOL_ONE_SHOT_TASK_COMPLETED_TASK, kernelModuleMonitor.getTaskPoolCompletedTaskOneShotTask());
		moduleInformation.addPropertyLong(ModuleControlMetrics.TASK_POOL_ONE_SHOT_TASK, kernelModuleMonitor.getTaskPoolTaskOneShotTask());

		moduleInformation.addProperty(ModuleControlMetrics.SYSTEM_PROPERTIES, kernelModuleMonitor.getSystemProperties());

	}

	public static String getSsmsVersion() {
		String ssmsVersion = "?.?.?";
		try {
			ModuleManifest manifest = ManifestHelper.readModuleManifest(SettingsProducer.getSsmsInstall());
			if (manifest != null) {
				ssmsVersion = manifest.getVersion();
			}
		} catch (LogicLayerInternalErrorException e) {
			logger.error("Cannot read manifest file.", e);
		}
		return ssmsVersion;
	}

	/**
	 * returns a Set of all propagated KernelAuditingActions
	 */
	@Override
	public Set<AuditingSubject> getAuditingSubjects() {
		return new HashSet<>(Arrays.asList(KernelAuditingSubject.values()));
	}

	/**
	 * returns a Set of all propagated KernelAuditingActions
	 */
	@Override
	public Set<AuditingAction> getAuditingActions() {
		return new HashSet<>(Arrays.asList(KernelAuditingAction.values()));
	}
}
