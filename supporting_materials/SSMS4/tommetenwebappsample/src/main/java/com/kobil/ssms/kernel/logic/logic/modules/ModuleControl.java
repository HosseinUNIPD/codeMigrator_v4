package com.kobil.ssms.kernel.logic.logic.modules;

import com.kobil.ssms.kernel.logic.logic.auditing.AuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.AuditingSubject;
import com.kobil.ssms.kernel.logic.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.logic.settings.ParentSettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.module.ModuleManifest;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.monitor.ModuleControlMetrics;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.enterprise.event.Event;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.net.URL;
import java.util.*;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

/**
 * this interface must be implemented by modules, that want to be used :)
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Simon Kulessa
 */
public abstract class ModuleControl {

	protected volatile boolean started;
	// "TODO out POC-JGROUPS"
	//protected Set<ModuleStopReason> stopReasons = new LinkedHashSet<>();
	
	protected String moduleId;
	protected int persistenceSchemaVersion;
	protected ParentSettingsProducer settingsProducer;

	protected boolean supportTextResource;
	protected ModuleManifest moduleManifest;

	protected static final Logger logger = LogManager.getLogger(ModuleControl.class);
	
	public static final String DEPLOYED_VERSION = "Deployed-Version";

	@Inject
	KernelConfigLogic kernelConfigLogic;

	@Inject
	EntityManager em;

	@Inject
	RolePermissionAssignment rolePermissionAssignment;

	@Inject
	@Any
	Event<PortalServicesConfig> portalServicesConfigEvent;

	@Inject
	protected TenantContext tenantCtx;

	public abstract void init();

	/**
	 * Check's the stop reason's to see whether the module can be started.
	 * If TRUE is returned all the stopReasons have been voided.
	 *
	 * @return		TRUE	proceed with the start of the module
	 * 				FALSE	do not proceed
	 */
	protected boolean startupCheck() {
		
		boolean doNotStart = false;
		logger.info("TODO out POC-JGROUPS");
//		for (ModuleStopReason reason : stopReasons) {
//			doNotStart = reason.isDoNotStart();
//		}
	
		if (doNotStart) {
			logger.warn("Module not started: " + moduleId + " - reason: " + getStopReasons());
			return false;
		}

		resetStopReasons();
		return true;
	}
	
	public void start() throws ModuleControlException {

		if (!startupCheck()) {
			return;
		}

		started = true;
		logger.info("Module started: " + moduleId);
	}

	private String getStopReasons() {
		StringBuilder builder = new StringBuilder();
		logger.info("TODO out POC-JGROUPS");
//		for (ModuleStopReason reason : stopReasons) {
//			if (builder.length() == 0) {
//				builder.append('(');
//			} else {
//				builder.append(", ");
//			}
//			builder.append(reason.name());
//		}
//		builder.append(')');
		
		return builder.toString();
	}

	// "TODO out POC-JGROUPS"
//	public void stop(ModuleStopReason stopReason) throws ModuleControlException {
//
//		assert (stopReason != null);
//
//		started = false;
//		logger.info("Module stopped: " + moduleId + " - reason: " + stopReason.name());
//
//		this.stopReasons.add(stopReason);
//
//	}

	public boolean clusterEvent(int eventType, Object object) throws ModuleControlException {
		logger.info("TODO out POC-JGROUPS");
//		logger.debug(() -> String.format("Processing cluster event '%s' in module '%s' for tenant '%s'.",
//				ClusterEvent.describe(eventType), moduleId, resolveToString(object)));
//
//		if (ClusterEvent.SETTINGS_UPDATE == eventType && settingsProducer != null) {
//			try {
//				tenantCtx.initTenantLight((UUID)object);
//				settingsProducer.updateSettings();
//			} catch (SettingsException | KernelTenantException e) {
//				throw new ModuleControlException(e);
//			}
//
//			return true;
//		}
//
		return false;
	}

	public void updateModuleProperties(ModuleInformation moduleInformation) {

		Class<? extends ModuleControl> clazz = this.getClass();
		String className = clazz.getSimpleName() + ".class";
		String classPath = this.getClass().getResource(className).toString();
		if (!classPath.startsWith("jar")) {
			// Class not from JAR
			return;
		}
		String manifestPath = classPath.substring(0, classPath.lastIndexOf("!") + 1) + "/META-INF/MANIFEST.MF";
		Manifest manifest;
		try {
			manifest = new Manifest(new URL(manifestPath).openStream());
			Attributes attr = manifest.getMainAttributes();
			moduleInformation.addProperty(ModuleControlMetrics.DEPLOYED_VERSION, attr.getValue("Implementation-Version"));
			moduleInformation.addProperty(ModuleControlMetrics.SCM_VERSION, attr.getValue("SCM-Revision"));
			moduleInformation.addProperty(ModuleControlMetrics.BUILT_ON, attr.getValue("Built-On"));
		} catch (Exception e) {
			logger.warn("Could not retrieve Jar Version: {}", e.getMessage());
		}
	}

	public boolean isStarted() {
		return started;
	}

	public String getModuleId() {
		return moduleId;
	}

	public int getPersistenceSchemaVersion() {
		return persistenceSchemaVersion;
	}

	public abstract int getCurrentNumberOfDevices(EntityManager em, String restrictionId);

	public boolean isSupportTextResource() {
		return supportTextResource;
	}

	/*
	 * This method has to be overwritten by the modules
	 * 
	 */
	public abstract String getResourceClassName();

	public ModuleManifest getModuleManifest() {
		return moduleManifest;
	}

	public void setModuleManifest(ModuleManifest moduleManifest) {
		this.moduleManifest = moduleManifest;
	}

	public ModuleInformation getModuleInformation() {
		ModuleInformation moduleInformation = new ModuleInformation(moduleManifest, isStarted());
		updateModuleProperties(moduleInformation);
		return moduleInformation;
	}

	public ParentSettingsProducer getSettingsProducer() {
		return settingsProducer;
	}

	// "TODO out POC-JGROUPS"
//	public void addStopReason(ModuleStopReason stopReason) {
//		this.stopReasons.add(stopReason);
//	}

	/**
	 * Removes all stopReasons from this module.
	 *
	 * Use with care,
	 * you might want to use {@link #resetStopReason(ModuleStopReason)} instead.
	 */
	public void resetStopReasons() {
		logger.info("TODO out POC-JGROUPS");
//		this.stopReasons.clear();
	}

	/**
	 * Removes the specified stop reason from this module
	 *
	 * Use this if a specific stopReason does not allow a restart
	 * and this reason has been resolved.
	 */
	// "TODO out POC-JGROUPS"
//	public void resetStopReason(ModuleStopReason stopReason) {
//		this.stopReasons.remove(stopReason);
//	}

	/**Will be called to perform a restLogin for the certain module.
	 * @param parameterMap (contains for example Constants.RESTLOGIN_AST_LOGINOTP)
	 * @return
	 */
	public Map<String, Object> restLogin(Map<String, String []> parameterMap) {
		return null;
	}
	
	/**Will be called to perform a restLogout for the certain module.
	 * @param loginResultMap This is the map, which was created with the login.
	 */
	public void restLogout(Map<String, Object> loginResultMap) {
	}

	/**Will be called after a successful restLogin for a certain module (authModuelId).
	 * @param authModuelId Id of the module, against the successful authentication was performed.
	 * @param map this is the map, which was received from method ModuleControl.restLogin.
	 * @return 0 in case of success. Otherwise a HttpResponseCode, which will be delivered to client.
	 */
	public int restLoggedIn(String authModuelId, Map<String, Object> map) {
		return jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN;
	}

	public List<String> getRestAuthenticationModules() {
		return null;
	}	

	public List<String> getRestBasicAuthenticationMethods() {
		return new ArrayList<>();
	}	
	
	/**
	 * this method must be overwritten by each module which wants to audit its management auditing subjects
	 * @return Set<{@link AuditingSubject}>
	 */
	public Set<AuditingSubject> getAuditingSubjects(){
		return Collections.emptySet();
	}

	/**
	 * this method must be overwritten by each module which wants to audit its management auditing actions
	 * @return Set<AuditingAction>
	 */
	public Set<AuditingAction> getAuditingActions(){
		return Collections.emptySet();
	}
	
	/**
	 * this method must be overwritten by each module which wants to trace and restricted any soap methods parameters.
	 * 
	 * @return Map<String, String> map of method name and its parameter as key and value, respectively.
	 *  
	 */
	public Map<String, List<String>> getSoapTracingRestrictions(){
		return Collections.emptyMap();
	}

	private String resolveToString(Object object) {
		if (object == null) {
			return "<not set>";
		}
		if (object instanceof String) {
			return (String)object;
		}
		if (object instanceof UUID) {
			return ((UUID)object).toString();
		}
		return "not resolved";
	}
}
