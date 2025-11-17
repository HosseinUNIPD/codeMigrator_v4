package com.kobil.ssms.kernel.logic.settings;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.auditing.SsmsAuditUtils;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.util.ObjectUtils;
import com.kobil.utils.ValidationUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import java.io.Serializable;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Emanuel Galea
 */
public abstract class ParentSettingsProducer implements Serializable {

	private static final long serialVersionUID = -142217362008818687L;

	private static final Logger logger = LogManager.getLogger(ParentSettingsProducer.class);

	private static final String DEFAULT_KEY =  "settings";

	/**
	 *  EntityManagerProducer should not be called from CU, because CU has its own
	 *  SacEntityManagerProducer. Therefore we passed EntityManager as parameter 
	 *  to read/write configuration from/to database. 
	 */
	@Inject
	protected EntityManagerProducer emp;

	@Inject
	protected KernelConfigLogic kernelConfigLogic;
	
	@Inject
	protected KernelTenantLogic kernelTenantLogic;

	@Inject
	protected UserSession userSession;

	@Inject
	protected SsmsAudit ssmsAudit;

	@Inject
	protected TenantContext tenantCtx;

	@Inject
	protected MasterTenant masterTenant;

	@Inject
	protected KernelCommunicationInterface kernelCommunication;

	/**
	 * This map contains settings for the different tenants.
	 */
	private Map<UUID, ModuleSettings> settingsMap = new ConcurrentHashMap<>();
	
	/**
	 * @param em
	 * @param moduleSettings
	 * @param triggerUpdate
	 * @throws LogicLayerException
	 */
	protected boolean writeConfig(EntityManager em, ModuleSettings moduleSettings, boolean triggerUpdate)
			throws JAXBException, SettingsException, LogicLayerException {

		verifySettings(moduleSettings);
		
		StringWriter writer = new StringWriter(1024);
		JAXBContext jc = JAXBContext.newInstance(getJaxbClasses());
		Marshaller marshaller = jc.createMarshaller();
		marshaller.setProperty(Marshaller.JAXB_FRAGMENT, Boolean.FALSE);
		marshaller.marshal(moduleSettings, writer);

		try {
			ModuleSettings oldModuleSettings = null;
			KernelConfig kernelConfig = kernelConfigLogic.getKernelConfig(em, null, getModuleId(), getKey(), false);
			
			if (kernelConfig == null) {
				kernelConfig = new KernelConfig();
				kernelConfig.setModuleID(getModuleId());
				kernelConfig.setKey(getKey());
			}
			String operatorName = null;
			Integer roleId = null;
			String ipAddress = null;
			if(userSession != null){
				//for audit

				if (kernelConfig.getValue() != null) {
					try {
						JAXBContext oldjc = JAXBContext.newInstance(getJaxbClasses());
						Unmarshaller oldunmarshaller = oldjc.createUnmarshaller();
						oldModuleSettings = (ModuleSettings) oldunmarshaller.unmarshal(new StringReader(kernelConfig.getValue()));
					} catch (JAXBException ex) {
						logger.warn(() ->"Previously saved settings could not be read. For auditing will be used default settings.", ex);
					}
				}

				if (oldModuleSettings == null) {
					try {
						oldModuleSettings = (ModuleSettings) getJaxbClasses()[0].newInstance();
					} catch (Exception ex) {
						logger.error("Could not get the new instance for ModuleSettings while audit processing.", ex);
					}
				}
				
				userSession.init();
				operatorName = userSession.getName();
				KernelRole role = userSession.getRole();
				if (role != null) {
					roleId = role.getId();
				}
				ipAddress = userSession.getIpAddress();
			}

			kernelConfig.setValue(writer.getBuffer().toString());

			em.getTransaction().begin();
			em.persist(kernelConfig);
			ssmsAudit.doAudit(em,KernelAuditingSubject.SSMSADVANCEDSETTINGS.getKey(),
					KernelAuditingAction.SSMSMODIFY.getKey(), getModuleId(), null,
					SsmsAuditUtils.getAuditDetailsByComparingObj(oldModuleSettings, moduleSettings),
					operatorName, roleId, ipAddress);
			em.getTransaction().commit();
		} catch (PersistenceException e) {
			logger.error("Failed to write the configuration", e);
			return false;
		} finally {
			EntityManagerHelper.rollbackActiveTransaction(em);
		}
		
		try {
			updateSettingsMap(moduleSettings);
		} catch (Exception e) {
			logger.error("Failed to Copy the Objects", e);
			throw new SettingsException("Failed to Copy the Objects");
		} 
		
		if(triggerUpdate) {
			triggerSettingsUpdate();
		}	
		
		return true;
	}
	
	private void updateSettingsMap(ModuleSettings moduleSettings) throws IllegalAccessException {
		UUID tenantId = tenantCtx.getKsTenantId();
		ModuleSettings targetSettingsObject = settingsMap.computeIfAbsent(tenantId, x->createFreshSettings());
		ObjectUtils.copyObjects(moduleSettings, targetSettingsObject);
	}

	protected abstract ModuleSettings createFreshSettings();

	// TODO: Check why we need unmanaged here.
	public boolean writeConfig(ModuleSettings moduleSettings, boolean triggerUpdate)
			throws JAXBException, SettingsException, LogicLayerException {
		EntityManager unmanagedEM = null;
		
		try {
			unmanagedEM = emp.getUnmanagedEntitymanager();
			return writeConfig(unmanagedEM, moduleSettings, triggerUpdate);
		} finally {
			EntityManagerHelper.close(unmanagedEM);
		}
	}
	
	/**
	 * If the settings can not be read, it will be used a default settings.
	 *
	 * @param em - EntityManager
	 */
	protected void readConfig(EntityManager em) {
		ModuleSettings readModuleSettings;

		KernelConfig kernelConfig = kernelConfigLogic.getKernelConfig(em, null, getModuleId(), getKey(), false);

		if (kernelConfig == null) {
			readModuleSettings = createFreshSettings();
		} else {
			try {
				JAXBContext jc = JAXBContext.newInstance(getJaxbClasses());
				Unmarshaller unmarshaller = jc.createUnmarshaller();
				readModuleSettings = (ModuleSettings) unmarshaller.unmarshal(new StringReader(kernelConfig.getValue()));
			} catch (JAXBException ex) {
				logger.error("Settings could not be read, using default settings instead", ex);
				readModuleSettings = createFreshSettings();
				readModuleSettings.setDefaultLoaded(true);
			}
		}

		try {
			updateSettingsMap(readModuleSettings);
		}  catch (IllegalAccessException ex) {
			logger.error("Failed to update settings map while read settings.", ex);
		}
	}

	/**
	 * 
	 * @throws SettingsException
	 */
	public void readConfig() throws SettingsException {
		EntityManager unmanagedEM = null;
		
		try {
			unmanagedEM = emp.getUnmanagedEntitymanager();
			readConfig(unmanagedEM);
		} finally {
			EntityManagerHelper.close(unmanagedEM);
		}
	}

	protected abstract String getModuleId();

	protected String getKey() {
		return DEFAULT_KEY;
	}

	public ModuleSettings getModuleSettings() {
		if (!settingsMap.containsKey(tenantCtx.getKsTenantId())) {
			try {
				readConfig();
			} catch (SettingsException e) {
				logger.error("Error updating settings", e);
			}
		}
		return settingsMap.get(tenantCtx.getKsTenantId());
	}

	protected ModuleSettings retrieveSettingsForTenantId(UUID tenantId) {
		return settingsMap.get(tenantId);
	}

	protected ModuleSettings retrieveSettingsForMasterTenant() {
		return settingsMap.get(masterTenant.getKsTenantId());
	}

	public void setModuleSettings(ModuleSettings moduleSettings) {
		settingsMap.put(tenantCtx.getKsTenantId(), moduleSettings);
	}

	public Map<UUID, ModuleSettings> getAllSettingsForAllTenants() throws SettingsException, KernelTenantException {
		if (tenantCtx.isCurrentTenantMaster()) {
			prePopulateSettings();
			Map<UUID, ModuleSettings> allSettings = new HashMap<>();
			if (settingsMap != null && !settingsMap.isEmpty()) { // just in case
				for (Map.Entry<UUID, ModuleSettings> settings : settingsMap.entrySet()) {
					try {
						allSettings.put(settings.getKey(), (ModuleSettings) settings.getValue().clone());
					} catch (Exception e) {
						throw new SettingsException(
								"Error trying to get/clone settings for ksTid: " + settings.getKey().toString(), e);
					}
				}
			}
			return allSettings;
		} else {
			throw new SettingsException("Only MASTER can get list of all settings");
		}
	}

	private void prePopulateSettings() throws SettingsException, KernelTenantException {
		List<KernelTenant> activeTenants = kernelTenantLogic.getAllActiveKernelTenants();
		try {
			for (KernelTenant tenant : activeTenants) {
				if (!settingsMap.containsKey(tenant.getId())) {
					try {
						tenantCtx.initTenantLight(tenant.getId());
						readConfig();
					} catch (KernelTenantException kre) {
						logger.error("Error during switch to tenantId: {}; {}", tenant.getTenantId(), kre.getMessage());
					}
				}
			}
		} finally {
			tenantCtx.initTenantLight(masterTenant.getKsTenantId());
		}
	}

	protected abstract Class<?>[] getJaxbClasses();

	public void updateSettings() throws SettingsException  {
		readConfig();
	}
	
	/**
	 * @param settings
	 * @throws SettingsException
	 */
	private <E> void verifySettings(E settings) throws SettingsException {

		ValidationUtils.validateNotNull(settings, "Error: settings must not be null.");

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();

		Set<ConstraintViolation<E>> errorSet = validator.validate(settings);
		if (!errorSet.isEmpty()) {
			throw new SettingsException(errorSet);
		}
	}
	
	private void triggerSettingsUpdate() throws LogicLayerException {
		if(kernelCommunication == null) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "Failed to trigger the settings update");
		}

		UUID tenantId = tenantCtx.getKsTenantId();
		logger.info("Trigger the settings update: module=" + getModuleId() + ", tenantId=" + tenantId.toString() + ", tenantName=" + tenantCtx.getTenantId());
		List<NodeResponse<Boolean>> responseList = kernelCommunication.triggerClusterEventWithoutMe(getModuleId(),
				ClusterEvent.SETTINGS_UPDATE, tenantId);
		String msg = KernelCommunicationLogic.getUpdatedMessage(responseList, Locale.ENGLISH);
		if (msg.length() > 0 ) {
			throw new LogicLayerException(KernelErrorCodes.SETTINGS_UPDATE_FAILED_ON_CLUSTER, msg); 
		} 
	}
}
