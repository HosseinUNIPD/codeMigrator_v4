package com.kobil.ssms.kernel.logic.logic.jgroups.server.core;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.diagnostics.DiagnosticUtils;
import com.kobil.ssms.kernel.logic.logic.diagnostics.ModuleData;
import com.kobil.ssms.kernel.logic.logic.diagnostics.ModuleDiagnostics;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleControlException;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.logic.settings.ParentSettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.module.ManifestHelper;
import com.kobil.ssms.kernel.logic.logic.settings.config.module.ModuleManifest;

/**
 * 
 * @author Simon Kulessa, Emanuel Galea
 *
 */
@ApplicationScoped
public class ModuleManager {

	private static final Logger logger = LogManager.getLogger(ModuleManager.class);

	@Inject
	@Any
	Instance<ModuleControl> modules;

	/**
	 * list of local detected (CDI) modules
	 */
	private Map<String, ModuleControl> modulesControlMap;
	
	@PostConstruct
	void init() {

		/**
		 * fill module control and module info list
		 */
		
		Map<String, ModuleControl> moduleControlMap = new HashMap<String, ModuleControl>();
		Iterator<ModuleControl> modulesIterator = modules.iterator();

		while (modulesIterator.hasNext()) {

			ModuleControl control = modulesIterator.next();
			assert (control != null);

			ModuleManifest moduleManifest = null;
			control.init();

			assert (moduleControlMap.containsKey(control.getModuleId()) == false) : "Module with identical id already registered: "
					+ control.getModuleId()
					+ " (Registered Class: "
					+ moduleControlMap.get(control.getModuleId()).getClass().getSimpleName()
					+ ", Current Class "
					+ control.getClass().getSimpleName() + ")";

			moduleControlMap.put(control.getModuleId(), control);

			try {
				moduleManifest = ManifestHelper.readModuleManifest(new File(SettingsProducer.getModulesDirectory(), control
						.getModuleId()));
			} catch (LogicLayerInternalErrorException e) {
				logger.error("Can't read manifest from module: " + control.getModuleId(), e);
			}

			if (moduleManifest == null) {
				moduleManifest = new ModuleManifest();
				moduleManifest.setModuleId(control.getModuleId());
				moduleManifest.setName(control.getModuleId());
				moduleManifest.setVersion("Manifest not found");
			}
			control.setModuleManifest(moduleManifest);	
		}
		modulesControlMap = Collections.unmodifiableMap(moduleControlMap);
	}

	public synchronized void startModules() {

		for (ModuleControl control : modulesControlMap.values()) {

			try {
				control.start();
			} catch (ModuleControlException e) {
				logger.error("Failed to start module: " + control.getModuleId(), e);
			}
		}
	}

	/**
	 * Starts a module
	 *
	 * If the stopReason is given as true any stopReason of the module will be voided.
	 * Only use this if you now that ALL the reasons for the module have been resolved.
	 *
	 * @param moduleId				id of the module
	 * @param resetStopReason		if true, 	the stopReason will be reset
	 * 								otherwise 	the module will only be started if there is no blocking reason
	 */
	public synchronized void startModule(String moduleId, boolean resetStopReason) {

		ModuleControl control = modulesControlMap.get(moduleId);
		if (control != null) {
			if (!control.isStarted()) {
				try {
					if (resetStopReason) {
						control.resetStopReasons();
					}
					control.start();
				} catch (ModuleControlException e) {
					logger.error("Failed to start module: " + control.getModuleId(), e);
				}
			}
		} else {
			logger.error("Failed to start unknown module: " + moduleId);
		}
	}

	/**
	 * Reset's the stopReason of the given module
	 *
	 * The call will be delegated to the related module.
	 * Nothing will happen even if the stopReason does not exist within the module.
	 *
	 * After calling this method a start of the module can be tried.
	 * If other blocking stopReasons are present, the module still won't start.
	 *
	 * @param moduleId			id of the module
	 * @param stopReason		stop reason
	 */
	// "TODO out POC-JGROUPS"
//	public synchronized void resetStopReason(String moduleId, ModuleStopReason stopReason) {
//
//		ModuleControl control = modulesControlMap.get(moduleId);
//		if (control != null) {
//			control.resetStopReason(stopReason);
//		} else {
//			logger.error("Failed to reset stopReason for unknown module: " + moduleId);
//		}
//	}

	/**
	 * This method only exists for downward compatibility
	 *
	 * @deprecated - use {@link #stopModule(String, ModuleStopReason)} instead
	 */
	@Deprecated
	public synchronized void stopModule(String moduleId) {
		logger.info("TODO out POC-JGROUPS");
//		this.stopModule(moduleId, ModuleStopReason.NO_REASON_SPECIFIED);
	}

	/**
	 * if module is not installed, then we ignores the stop.
	 * @param moduleId
	 */
	// "TODO out POC-JGROUPS"
//	public synchronized void stopModule(String moduleId, ModuleStopReason stopReason) {
//
//		ModuleControl control = modulesControlMap.get(moduleId);
//		if (control != null) {
//			if (control.isStarted()) {
//				try {
//					control.stop(stopReason);
//				} catch (ModuleControlException e) {
//					logger.error("Failed to stop module: " + control.getModuleId(), e);
//				}
//			} else {
//				control.addStopReason(stopReason);
//			}
//		} else {
//			logger.error("Failed to stop unknown module: " + moduleId);
//		}
//	}

	/**
	 * @param moduleId
	 * @return
	 */
	public ModuleControl getModuleControl(String moduleId) {
		return modulesControlMap.get(moduleId);
	}

	/**
	 * @param moduleId
	 * @return
	 */
	public boolean isModuleStarted(String moduleId) {
		ModuleControl control = modulesControlMap.get(moduleId);
		if (control == null) {
			return false;
		} else {
			return control.isStarted();
		}
	}


	public synchronized void stopModules() {
		logger.info("TODO out POC-JGROUPS");
//		for (ModuleControl control : modulesControlMap.values()) {
//
//			try {
//				control.stop(ModuleStopReason.STOP_ALL_MODULES);
//			} catch (ModuleControlException e) {
//				logger.error("Failed to stop module: " + control.getModuleId(), e);
//			}
//		}
	}

	public void clusterEvent(String moduleID, int clusterEvent, Object obj) throws ModuleControlException {

		assert (modulesControlMap != null);

		ModuleControl moduleControl = modulesControlMap.get(moduleID);
		if (moduleControl == null) {
			throw new IllegalArgumentException("module with id [" + moduleID + "] not found on this node");
		}
		moduleControl.clusterEvent(clusterEvent, obj);
	}
	
	/**
	 * 
	 * 
	 * @param moduleInformation
	 * @return list of diagnostics for each module
	 */
	public List<ModuleDiagnostics> diagnostics() {

		assert (modulesControlMap != null);

		List<ModuleDiagnostics> moduleDiagnosticsList = new ArrayList<ModuleDiagnostics>();

		// for all modules
		for (Entry<String, ModuleControl> entrySet : modulesControlMap.entrySet()) {
			ModuleControl moduleControl = entrySet.getValue();
			// try {
			// get the diagnostics for the module
			ModuleDiagnostics moduleDiagnostics = new ModuleDiagnostics();
			moduleDiagnostics.setModuleId(moduleControl.getModuleId());
			moduleDiagnostics.setModuleInformation(moduleControl.getModuleInformation());
			
			ParentSettingsProducer parentSettingsProducer = moduleControl.getSettingsProducer();
			if (parentSettingsProducer != null) {
				ModuleSettings moduleSettings  = parentSettingsProducer.getModuleSettings();
			
				ModuleData moduleData = new ModuleData();
				moduleData.setSettings(DiagnosticUtils.getSettingsXML(moduleSettings));
				
				moduleDiagnostics.setData(moduleData);
			}

			// add the diagnostics data of this module
			moduleDiagnosticsList.add(moduleDiagnostics);
		}

		return moduleDiagnosticsList;
	}

	

	/**
	 * @param clusterEvent
	 * @param obj
	 * @throws LogicLayerInternalErrorException
	 */
	public void clusterEventForAll(int clusterEvent, Object obj) {
		for (ModuleControl moduleControl : modulesControlMap.values()) {
			if (KernelModuleControl.ID.equals(moduleControl.getModuleId())) {
				continue;
			}
			try {
				moduleControl.clusterEvent(clusterEvent, obj);
			} catch (ModuleControlException e) {
				logger.error("clusterEvenForAll failed: " + moduleControl.getModuleId(), e);
			}
		}
	}

	public List<ModuleInformation> getModulesInformation() {
		ArrayList<ModuleInformation> modulesInformation = new ArrayList<>(modulesControlMap.size());
		for (ModuleControl control : modulesControlMap.values()) {
			modulesInformation.add(control.getModuleInformation());
		}
		return modulesInformation;
	}
	
	public Map<String, ModuleControl> getModulesControlMap() {
		return modulesControlMap;
	}
	
	//private static final Logger logger = LogManager.getLogger(ModuleManager.class);
		/**
		 * First implementation of readiness / liveliness check servlet.
		 * 
		 * Something like this
		 * 		if (CDIUtils.getReference(ModuleManager.class).isAlive()) {
				return 200;
			} else {
				return 500;
			}

		 * 
		 * Later on, we can add special isAlive method to all {@link ModuleControl} implementations (each module has one for SVC and MGT),
		 * if need to run specific checks on each module.
		 * - joined the cluster successfully (i.e. is jgroups master or can reach it); 
		 *   (e.g. view is {node1-mgt, node2-svc}, I'm "node2-svc" --> I'm alive
		 *   This will not detect split-brain!
		 *   Two clusters: e.g. {node1-mgt, node2-svc} and {node2-mgt, node1-svc}
		 * 
		 * Please note that k8s will restart pods that fail liveness checks!
		 * 
		 * @return combined status of all modules installed.
		 */
		public boolean isAlive() {
			for (Map.Entry<String, ModuleControl> entry : modulesControlMap.entrySet()) {
				ModuleControl moduleControl =  entry.getValue();
				if(!moduleControl.isStarted()) {
					return false;
				}
				
			}
			return true;
		}
		
	
}
