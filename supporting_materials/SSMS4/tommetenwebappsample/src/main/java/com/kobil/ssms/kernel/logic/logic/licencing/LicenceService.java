package com.kobil.ssms.kernel.logic.logic.licencing;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceException.LicenceErrorCode;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.logic.presentation.jsf.KernelTimeZoneBean;

/**
 * Read licence information from database and provide a
 * function to deliver restriction values.
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Markus Alberstadt / FlexSecure GmbH 
 * 
 */
@ApplicationScoped
public class LicenceService {

	private static final Logger logger = LogManager.getLogger(LicenceService.class);

	static final String CANNOT_FIND_A_MATCHING_CA_CERTIFICATE_IN_DATABASE = "Cannot find a matching ca certificate in database.";

	static final String NO_LICENCE_INFORMATION_AVAILABLE = "No licence information available.";

	@Inject
	private transient EntityManager em;

	@Inject
	transient ModuleManager moduleManager;

	@Inject
	transient LicenceLogic licenceLogic;

	@Inject
	KernelTimeZoneBean kernelTimeZoneBean;

	@Inject
	private transient X509CertificateLogic x509CertificateLogic;

	volatile Document licence = null;

	Map<String, ModuleLicenceInfo> licenceInfos = null;

	public Map<String, ModuleLicenceInfo> getLicenceInfos() {
		return licenceInfos;
	}

	public static class ModuleLicenceInfo implements Serializable {
		private static final long serialVersionUID = 1L;
		protected Calendar expiresOn;
		protected Map<String, Integer> values = new HashMap<String, Integer>();
	}

	/**
	 * Read licence file from database, verify signature and store
	 * the licence content do a document.
	 */
	private void readLicence() {
		logger.info("Reading licence file from database configuration.");

		try {
			Document licenceDocument = licenceLogic.readLicence();
			if (licenceDocument != null) {
				this.licence = licenceDocument;
				this.licenceInfos = licenceLogic.parseLicenceDocument(licenceDocument);
			}

		} catch (ParserConfigurationException e) {
			logger.warn(e.getMessage(), e);
			return;
		} catch (GeneralSecurityException e) {
			logger.warn(e.getMessage(), e);
			return;
		} catch (SAXException e) {
			logger.warn(e.getMessage(), e);
			return;
		} catch (IOException e) {
			logger.warn(e.getMessage(), e);
			return;
		} catch (CorruptedCodeException e) {
			logger.warn(e.getMessage(), e);
			return;
		} catch (PersistenceException e) {
			logger.warn("Failed to read licence.", e);
			return;
		} catch (RuntimeException e) {
			logger.warn(e.getMessage(), e);
			return;
		}
	}

	public boolean isLicenceMatchingCustomer(final InputStream licenceInputStream) throws LicenceException {

		try {
			KernelX509Certificate caCertificateEntity = x509CertificateLogic
					.retrieveKernelX509Certificate(CertificateProfiles.X509_CA);

			X509Certificate caCertificate = (X509Certificate) CertificateFactory.getInstance("X.509")
					.generateCertificate(new ByteArrayInputStream(caCertificateEntity.getCert()));

			if (!LicenceUtils.verifyCustomer(caCertificate, licenceInputStream)) {
				return false;
			}

			return true;

		} catch (LogicLayerInternalErrorException e) {
			logger.warn(CANNOT_FIND_A_MATCHING_CA_CERTIFICATE_IN_DATABASE, e);
			throw new LicenceException(CANNOT_FIND_A_MATCHING_CA_CERTIFICATE_IN_DATABASE);
		} catch (PersistenceException e) {
			logger.warn("Failed to check if licence does  match to customer.", e);
			throw new LicenceException("Error accessing the database", LicenceErrorCode.ERROR_GENERAL_ERROR, e);
		} catch (CertificateException e) {
			logger.warn("Failed to check if licence does  match to customer.", e);
			throw new LicenceException("Error receiving ca certificate from database",
					LicenceErrorCode.ERROR_GENERAL_ERROR, e);
		}

	}

	@PostConstruct
	void init() throws LicenceException {
		/**
		 * initially read licence
		 */
		readLicence();

	}

	/**
	 * Read expire date for this moduleID from licence. <br>
	 * Note: The time zone of the {@link Calendar} is GMT.
	 *  
	 * @param moduleID
	 *            the ID of the module
	 * @return expire date (time zone is GMT) for the specified moduleID
	 */
	public Calendar getModuleExpiresOn(String moduleID) {
		Map<String, ModuleLicenceInfo> licenceInfos1 = this.licenceInfos;
		if (licenceInfos1 == null) {
			throw new LicenceException(NO_LICENCE_INFORMATION_AVAILABLE);
		}
		ModuleLicenceInfo moduleLicenceInfo = licenceInfos1.get(moduleID);
		if (moduleLicenceInfo == null) {
			throw new LicenceException("Expiration date for module [" + moduleID
					+ "] was not found in licence - is there a licence for this module installed?");
		}
		return licenceInfos1.get(moduleID).expiresOn;
	}

	/**
	 * Read restiction value for this moduleID and restrictionID from licence.
	 * 
	 * @param moduleID
	 *            the ID of the module
	 * @param restrictionID
	 *            the ID of the restriction
	 * @return restriction value for the specified moduleID and restrictionID
	 * @throws LicenceException
	 *             if something went wrong meanwhile the creation of the xPath
	 *             expression if the restriction value is null if no licence
	 *             information available
	 */
	public int getRestrictionValue(String moduleID, String restrictionID) {
		if (licenceInfos == null) {
			throw new LicenceException(NO_LICENCE_INFORMATION_AVAILABLE);
		}
		ModuleLicenceInfo moduleLicenceInfo = licenceInfos.get(moduleID);
		if (moduleLicenceInfo == null) {
			throw new LicenceException(
					"Restriction value (" + restrictionID + ") for module " + moduleID + " is null.");
		}
		Integer value = moduleLicenceInfo.values.get(restrictionID);
		if (value == null) {
			return 0;
		}
		return value.intValue();
	}

	/**
	 * get active licence
	 * 
	 * @return xml-document representing the licence or NULL if no licence is
	 *         currently active
	 */
	public Node getActiveLicence() {
		// copy the reference to a method scope variable
		Document licence1 = this.licence;
		if (licence1 == null) {
			return null;
		}
		return licence1.cloneNode(true);
	}

	/**
	 * Called when a licence update (e.g. via GUI) was performed, so the licence
	 * object is updated immediately.
	 * 
	 * @throws LicenceException
	 */
	public void licenceUpdated() throws LicenceException {
		this.readLicence();
	}

	/**
	 * Verifies if the license of the given moduleId is expired. <br>
	 * Note: The time zone GMT is used to verify if the license is expired. 
	 * 
	 * @param moduleId
	 * 			The ID of the module.
	 * 
	 * @return	<code>true</code> if the license is NOT expired.
	 * 
	 * @throws LicenceException
	 * 			if the license is expired.
	 */
	public boolean checkExpired(String moduleId) {
		if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES)) {
			return true;
		}
		Calendar expiresOn = getModuleExpiresOn(moduleId);

		Calendar currentGmtTime = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT"));
		if (expiresOn.before(currentGmtTime)) {
			throw new LicenceException("Licence expired on: " + kernelTimeZoneBean.formatDateTime(expiresOn.getTime())
					+ ". For module " + moduleId);
		}
		return true;
	}

	/**
	 * Verifies if the license, according to the given moduleId, expires within the next month.
	 * 
	 * @param moduleId
	 * 			The Id of the module.
	 * 
	 * @return A {@link Date} containing the expire date of the license, if the license expires within the next month. 
	 *         <code>NULL</code> if the license doesn't expire within the next month.
	 *         
	 * @throws LicenceException
	 */
	public Date expiredSoon(String moduleId) {
		checkExpired(moduleId);
		Calendar expiresOn = getModuleExpiresOn(moduleId);
		Calendar oneMonthInFuture = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		oneMonthInFuture.add(Calendar.MONTH, 1);
		if (expiresOn.before(oneMonthInFuture)) {
			return expiresOn.getTime();
		}
		return null;
	}

	/** This method shall be called, whenever a new device shall be created.
	 * 
	 * @param moduleId
	 * @param restrictionId
	 * @return
	 * @throws LicenceException
	 */
	public boolean isMaxDevices(String moduleId, String restrictionId) throws LicenceException {
		if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES)) {
			return false;
		}

		int numberOfAllowedDevices = getRestrictionValue(moduleId, restrictionId);
		ModuleControl moduleControl = moduleManager.getModuleControl(moduleId);
		int numberOfDevices = moduleControl.getCurrentNumberOfDevices(em, restrictionId);

		if (numberOfDevices < numberOfAllowedDevices) {
			return true;
		}

		String msg = "Licence exceeded: used devices=" + numberOfDevices + ", " + restrictionId + "="
				+ numberOfAllowedDevices;
		throw new LicenceException(msg);
	}
}
