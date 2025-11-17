package com.kobil.ssms.kernel.logic.licencing;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
@ApplicationScoped
public class LicenceManagementLogic {

	/**
	 * This is a part of the encryption key, used by {@link}DatabaseEncryption.java.
	 * This key is distributed and hidden in some non related classes for security reasons. 
	 */
	private static final String CODE_KEY_PART4 = "5724B65795724B65";

	public static String getPart4() {
		return CODE_KEY_PART4;
	}

	
	public static final String CONFIG_ACTIVELICENCE_FILE = "activelicence.file";
	
	@Inject
	EntityManager em;
	
	@Inject
	KernelConfigLogic kernelConfigLogic;
	
	@Inject
	transient UserSession userSession;

	@Inject
	transient LocaleBean locale;
	
	@Inject
	transient SsmsAudit ssmsAudit;
	
	/**
	 * writes a new licence to the data base, overwriting the old value,
	 * creating a new one if none exists.
	 * 
	 * @param value
	 *            String, contains the licence xml string.
	 */
	@Transactional
	public void writeLicenceToDB(String value) {
		boolean userSessionIsLoggedIn = userSession.isLoggedIn();
		KernelConfig kernelConfig = kernelConfigLogic
				.getKernelConfig(KernelModuleControl.ID, CONFIG_ACTIVELICENCE_FILE);

		if (kernelConfig == null) {
			kernelConfig = new KernelConfig();
			kernelConfig.setValue(value);
			kernelConfig.setModuleID(KernelModuleControl.ID);
			kernelConfig.setKey(CONFIG_ACTIVELICENCE_FILE);
			em.persist(kernelConfig);

			if (userSessionIsLoggedIn) {
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSLICENCE.getKey(), KernelAuditingAction.SSMSIMPORT.getKey(), 
						KernelModuleControl.ID, null, SSMSMessages.getMessage("view.licenceManagement.info.licence.newimported", locale.getLocale()));
			}
		} else {
			kernelConfig.setValue(value);

			if (userSessionIsLoggedIn) {
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSLICENCE.getKey(), KernelAuditingAction.SSMSIMPORT.getKey(),
						KernelModuleControl.ID, null,
						SSMSMessages.getMessage("view.licenceManagement.info.licence.updated", locale.getLocale()));
			}	
		}
	}
}
