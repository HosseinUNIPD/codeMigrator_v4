package com.kobil.ssms.kernel.logic.logic.licencing;

import java.io.*;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TimeZone;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.logic.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceDifference.Grade;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceService.ModuleLicenceInfo;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.ssms.kernel.logic.presentation.jsf.KernelTimeZoneBean;

/**
 * Class for reading the licence
 * 
 * @author Simon Kulessa
 */
@ApplicationScoped
public class LicenceLogic {

	private static final Logger logger = LogManager.getLogger(LicenceLogic.class);
	
	@Inject
	private transient EntityManager em;
	
	@Inject
	transient KernelConfigLogic kernelConfigLogic;

	@Inject
	KernelTimeZoneBean kernelTimeZoneBean;

	private DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

	// attention: XPathFactory is not re-entrant. While one of the newInstance
	// methods is being invoked, applications may not attempt to recursively
	// invoke a newInstance method, even from the same thread.
	private XPathFactory xPathFactory = XPathFactory.newInstance();

	private static final String ISSUER = "CN=KOBIL SSMS Root CA,O=KOBIL Systems,C=DE";
	private static final String SERIAL = "00000000201701181638025337799385";
	private static final String SERIAL_OLD = "00000000201302191021435666829643";
	
	/**
	 * Reads the licence data from the database and converts it into a xml document. 
	 * If no licence is found null is returned.
	 * If reading or parsing of the licence fails an exception is thrown.
	 *
	 * @return			licence xml document or null in case no licence exist
	 *
	 * @throws ParserConfigurationException
	 * @throws LicenceException
	 * @throws GeneralSecurityException
	 * @throws CorruptedCodeException
	 * @throws IOException
	 * @throws SAXException
	 */
	public synchronized Document readLicence() throws ParserConfigurationException, LicenceException,
			GeneralSecurityException, CorruptedCodeException, IOException, SAXException {

		KernelConfig ssmsConfigEntityBean = kernelConfigLogic.getKernelConfig(em, null,
				KernelModuleControl.ID, LicenceManagementLogic.CONFIG_ACTIVELICENCE_FILE, false);
		
		if (ssmsConfigEntityBean != null) {
			DocumentBuilder builder = null;
			builder = factory.newDocumentBuilder();

			InputStream licenceInputStream = null;
			try {
				licenceInputStream = new ByteArrayInputStream(ssmsConfigEntityBean.getValue().getBytes());

				/*
				 * For now, we use the production key and the workspace
				 * test key for licence verification In case both
				 * verifications fail, the licence is refused. This has to
				 * be changed later on with a better mechanism.
				 */
				if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES_IMPORT_CHECK) == false) {

					if (!LicenceUtils.verifySignature(Utils.generateRSAPublicKeyFromDEREncoding(Base64
							.decode(LicencePublicKey.base64EncodedPubKey)), licenceInputStream)) {
						licenceInputStream.close();
						licenceInputStream = new ByteArrayInputStream(ssmsConfigEntityBean.getValue().getBytes());
						if (!LicenceUtils
								.verifySignature(Utils.generateRSAPublicKeyFromDEREncoding(Base64
										.decode(LicencePublicKey.base64EncodedProductionRootPublicKey)),
										licenceInputStream)) {
							logger.warn("Licence has invalid signature");
							throw new LicenceException("Failed to verify licence signature");
						}
						logger.trace("Licence verified with kobil production key.");

					} else {
						logger.trace("Licence verified with test key.");
					}
				}
				// TODO customer check

				return builder.parse(new InputSource(new StringReader(ssmsConfigEntityBean.getValue())));

			} finally {
				StreamUtils.close(licenceInputStream);
			}
		}

		return null;
	}

	/**
	 * Converts the xml document of the licence into a map containing the necessary informations per module id. <br>
	 * Note: 
	 * <ul>
	 * <li> The time zone of the licence expire date will be set to GMT. </li>
	 * <li> The time of the licence expire date will be set to 23:59:59.999. </li>
	 * </ul>
	 *
	 * @param licence				xml document of the licence
	 * @return						map containing the licence information per module 
	 *
	 * @throws LicenceException		in case the licence document can not be parsed
	 */
	public synchronized Map<String, ModuleLicenceInfo> parseLicenceDocument(Document licence) throws LicenceException {
		
		Map<String, ModuleLicenceInfo> result = new HashMap<String, ModuleLicenceInfo>();

		XPath xPath = xPathFactory.newXPath();
		try {
			Object xpathResult = xPath.evaluate("/licence/products/product[@id='ssms']/components/component", licence,
					XPathConstants.NODESET);
			if (xpathResult != null && xpathResult instanceof NodeList) {
				NodeList nodeList = (NodeList) xpathResult;
				for (int i = 0; i < nodeList.getLength(); i++) {
					ModuleLicenceInfo moduleLicenceInfo = new ModuleLicenceInfo();
					Node node = nodeList.item(i);
					// get moduleID
					String moduleID = node.getAttributes().getNamedItem("id").getTextContent();
					// get expiresOn
					String expiresOn = node.getAttributes().getNamedItem("expiresOn").getTextContent();
					moduleLicenceInfo.expiresOn = createCalendarFromLicenceExpirationDateString(expiresOn);
					// get restriction values
					NodeList restrictions = node.getChildNodes();
					for (int j = 0; j < restrictions.getLength(); j++) {
						Node restrictionNode = restrictions.item(j);
						if (restrictionNode.getNodeType() == Node.ELEMENT_NODE) {
							String restrictionID = restrictionNode.getAttributes().getNamedItem("id").getTextContent();
							String restrictionValue = restrictionNode.getTextContent().trim();
							moduleLicenceInfo.values.put(restrictionID, Integer.parseInt(restrictionValue));
						}

					}
					// put into result
					result.put(moduleID, moduleLicenceInfo);
				}
			}
		} catch (XPathExpressionException e) {
			throw new LicenceException("Cannot create xPath expression for licence restriction retrieval", e);
		}
		return result;
	}

	/**
	 * Returns whether this is a test installation or not.
	 *
	 * @param em			entity manager
	 * @return				<code>true</code> if test installation. <br>
	 * 		   				<code>false</code> otherwise.
	 */
	public boolean isTestInstallation(EntityManager em) {
		KernelX509Certificate testCa = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER, SERIAL));
		if (testCa == null) {
			testCa = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER, SERIAL_OLD));
		}
		return testCa != null;
	}

	@Transactional
	public String saveSsmsCAPassword(String ssmsCaPassword) throws DatabaseEncryption.DatabaseDecryptionException {

		KernelConfig config = kernelConfigLogic
				.getKernelConfig(null, KernelModuleControl.ID, KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE,
						true);
		if (config == null) {
			kernelConfigLogic.storeKernelConfig(null, KernelModuleControl.ID,
					KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE, ssmsCaPassword, true);
		} else {
			kernelConfigLogic.updateKernelConfig(null, KernelModuleControl.ID,
					KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE, ssmsCaPassword, true);
		}

		return ssmsCaPassword;

	}

	@Transactional
	public void removeSsmsCAPassword() {
		kernelConfigLogic.removeKernelConfigEntries(null, KernelModuleControl.ID,
				KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE);
	}

	/**
	 * Compares the existing license with the uploaded new license and shows the differences. <br>
	 * Note: The license expire dates will be shown according to the time zone configured at {@link KernelSettings#setServerTimeZone(String)}.
	 * 
	 * @param currentLicence
	 * 			The current license.
	 * @param licenceBytes
	 * 			The uploaded new license.
	 * 
	 * @return The differences between existing and uploaded new license.
	 * 
	 * @throws IOException
	 */
	public List<LicenceDifference> compareLicences(Node currentLicence, byte[] licenceBytes) throws IOException {

		assert (currentLicence != null) : "currentLicence can not be null";

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		Document uploadedLicence;
		try {
			uploadedLicence = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(licenceBytes));
		} catch (SAXException e) {
			throw new IOException(e.getMessage(), e);
		} catch (IOException e) {
			throw new IOException(e.getMessage(), e);
		} catch (ParserConfigurationException e) {
			throw new IOException(e.getMessage(), e);
		}

		List<LicenceComponent> dataBaseLicenceComponents = LicenceUtils.getComponentList(currentLicence);
		List<LicenceComponent> uploadedLicenceComponents = LicenceUtils.getComponentList(uploadedLicence);
		return checkLicenceFileComponentsForChanges(dataBaseLicenceComponents, uploadedLicenceComponents);
	}

	/**
	 * Convert the plain license data to a format that can be shown at the GUI. <br>
	 * Note: The license expire dates will be shown according to the time zone configured at {@link KernelSettings#setServerTimeZone(String)}.
	 * 
	 * @param licenceInfo
	 * 			The plain license data.
	 * 
	 * @return All license informations to be shown at the GUI.
	 */
	public List<LicenceComponent> getComponentList(Map<String, ModuleLicenceInfo> licenceInfo) {

		List<LicenceComponent> licenceComponents = new ArrayList<LicenceComponent>();
		Iterator<Entry<String, ModuleLicenceInfo>> moduleIter = licenceInfo.entrySet().iterator();

		String moduleName;
		Entry<String, ModuleLicenceInfo> module;

		ModuleLicenceInfo moduleLicenceInfo;
		Iterator<Entry<String, Integer>> restrictionIter;
		Entry<String, Integer> entry;

		while (moduleIter.hasNext()) {
			module = moduleIter.next();

			moduleName = module.getKey();
			moduleLicenceInfo = module.getValue();

			restrictionIter = moduleLicenceInfo.values.entrySet().iterator();
			ArrayList<RestrictionInfoObject> restrictionInfoObjects = new ArrayList<RestrictionInfoObject>(
					moduleLicenceInfo.values.size());
			while (restrictionIter.hasNext()) {
				entry = restrictionIter.next();
				restrictionInfoObjects
						.add(new RestrictionInfoObject(entry.getKey(), Integer.toString(entry.getValue())));
			}

			String displayExpiresOn = kernelTimeZoneBean.formatDateTime(moduleLicenceInfo.expiresOn.getTime());
			LicenceComponent licenceComponent = new LicenceComponent(moduleName, displayExpiresOn,
					restrictionInfoObjects);
			licenceComponents.add(licenceComponent);

		}
		return licenceComponents;
	}

	/**
	 * Compares two lists of license components for updates and down grades.
	 * Result is a list contains all changed components with a rating of update/downgrade.
	 * 
	 * @param oldComponents
	 * 			Components of the current license.
	 * @param newComponents
	 * 			Components of the uploaded new license.
	 * 
	 * @return A {@link List} of changes, never null. 
	 */
	List<LicenceDifference> checkLicenceFileComponentsForChanges(List<LicenceComponent> oldComponents,
			List<LicenceComponent> newComponents) {

		assert (oldComponents != null);
		assert (newComponents != null);
		assert (newComponents.size() > 0);

		List<LicenceDifference> result = new ArrayList<LicenceDifference>();

		// no licence in data base
		if (oldComponents.size() == 0) {
			for (LicenceComponent newComponent : newComponents) {
				result.add(LicenceUtils.getCompleteChangedModuleDifferenceObject(newComponent.getComponentID(),
						LicenceDifference.Grade.UPGRADE));
			}
			return result;
		}
		// looking for complete component down grades
		for (LicenceComponent oldComponent : oldComponents) {
			boolean componentFound = false;
			for (LicenceComponent newComponent : newComponents) {
				if (oldComponent.getComponentID().equalsIgnoreCase(newComponent.getComponentID())) {
					componentFound = true;
					// check the component found in both licences for
					// differences in the content
					List<LicenceDifference> diffs = getComponentChanges(oldComponent, newComponent);

					if (diffs.size() > 0) {
						LicenceDifference licenceDifferenceObject = new LicenceDifference(
								newComponent.getComponentID());
						licenceDifferenceObject.addDifferenceObjects(diffs);
						licenceDifferenceObject.setChangeGrade(LicenceUtils.calculateGradeOfDifferencesSet(diffs));
						result.add(licenceDifferenceObject);
					} else {
						// components are equal
						break;
					}

				}
			}
			if (!componentFound) {
				result.add(LicenceUtils.getCompleteChangedModuleDifferenceObject(oldComponent.getComponentID(),
						LicenceDifference.Grade.DOWNGRADE));
			}
		}

		// looking for upgrades
		for (LicenceComponent newComponent : newComponents) {
			boolean componentFound = false;
			for (LicenceComponent oldComponent : oldComponents) {
				if (newComponent.getComponentID().equalsIgnoreCase(oldComponent.getComponentID())) {
					componentFound = true;
					break;
				}
			}
			if (!componentFound) {
				result.add(LicenceUtils.getCompleteChangedModuleDifferenceObject(newComponent.getComponentID(),
						LicenceDifference.Grade.UPGRADE));
			}
		}
		return result;
	}

	private List<LicenceDifference> getComponentChanges(LicenceComponent oldObj, LicenceComponent newObj) {
		List<LicenceDifference> result = new ArrayList<LicenceDifference>();

		// compare expiration date
		Date oldDate = createDateFromLicenceExpirationDateString(oldObj.getExpirationDate());

		Date newDate = createDateFromLicenceExpirationDateString(newObj.getExpirationDate());

		if (!oldDate.equals(newDate)) {
			LicenceDifference expirationDate = new LicenceDifference("expiration date");
			expirationDate.setOldValue(kernelTimeZoneBean.formatDateTime(oldDate));
			expirationDate.setNewValue(kernelTimeZoneBean.formatDateTime(newDate));
			if (oldDate.before(newDate)) {
				expirationDate.setChangeGrade(Grade.UPGRADE);
			} else {
				expirationDate.setChangeGrade(Grade.DOWNGRADE);
			}
			result.add(expirationDate);
		}

		boolean restrictionFound = false;

		// check for complete restriction down grades and partial down grades
		for (RestrictionInfoObject resOld : oldObj.getRestrictions()) {

			for (RestrictionInfoObject resNew : newObj.getRestrictions()) {

				// check for restriction value changes
				if (resOld.getRestrictionName().equals(resNew.getRestrictionName())) {
					restrictionFound = true;

					int oldRestrictionValue = Integer.valueOf(resOld.getRestrictionValue());
					int newRestrictionValue = Integer.valueOf(resNew.getRestrictionValue());
					boolean restrictionEqual = oldRestrictionValue == newRestrictionValue;

					if (!restrictionEqual) {
						LicenceDifference resChanged = new LicenceDifference(resOld.getRestrictionName());
						resChanged.setOldValue(resOld.getRestrictionValue());
						resChanged.setNewValue(resNew.getRestrictionValue());

						if (oldRestrictionValue > newRestrictionValue) {
							// down grade, old > new
							resChanged.setChangeGrade(Grade.DOWNGRADE);
						} else if (oldRestrictionValue < newRestrictionValue) {
							// upgrade, new > old
							resChanged.setChangeGrade(Grade.UPGRADE);
						}

						result.add(resChanged);
					}
				}
			}

			if (!restrictionFound) {
				result.add(LicenceUtils.getCompleteChangedRestrictionDifference(resOld.getRestrictionName(),
						resOld.getRestrictionValue(), Grade.DOWNGRADE));
			}
		}

		// check for complete restriction upgrades
		restrictionFound = false;
		for (RestrictionInfoObject resNew : newObj.getRestrictions()) {
			for (RestrictionInfoObject resOld : oldObj.getRestrictions()) {
				if (resOld.getRestrictionName().equals(resNew.getRestrictionName())) {
					restrictionFound = true;
					break;
				}
			}

			// complete restriction upgrade
			if (restrictionFound == false) {
				result.add(LicenceUtils.getCompleteChangedRestrictionDifference(resNew.getRestrictionName(),
						resNew.getRestrictionValue(), Grade.UPGRADE));
			}
		}

		return result;
	}

	/**
	 * Create a {@link Calendar} containing the expire date of the license. <br>
	 * Note: 
	 * <ul>
	 * <li> The time zone will be set to GMT. </li>
	 * <li> The time will be set to 23:59:59.999. </li>
	 * </ul>
	 * 
	 * @param licenceDateString
	 * 			The expire date of the license. Format must be yyyy-MM-dd. This is only ensured, when we call this method after reading from licence file (there the format is yyyy-MM-dd).
	 * 
	 * @return A {@link Calendar} containing the expire date of the license.
	 */
	private static Calendar createCalendarFromLicenceExpirationDateString(final String licenceDateString) {
		assert licenceDateString != null : "licenceDateString must not be null";
		String[] dateParts = licenceDateString.split("-");
		assert dateParts.length == 3 : "licenceDateString must have the format yyyy-MM-dd";
		Calendar calendar = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		calendar.set(Calendar.MILLISECOND, calendar.getMaximum(Calendar.MILLISECOND));
		calendar.set(Calendar.SECOND, calendar.getMaximum(Calendar.SECOND));
		calendar.set(Calendar.MINUTE, calendar.getMaximum(Calendar.MINUTE));
		calendar.set(Calendar.HOUR_OF_DAY, calendar.getMaximum(Calendar.HOUR_OF_DAY));
		calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dateParts[2]));
		calendar.set(Calendar.MONTH, Integer.parseInt(dateParts[1]) - 1);
		calendar.set(Calendar.YEAR, Integer.parseInt(dateParts[0]));
		return calendar;
	}

	/**
	 * Create a {@link Date} containing the expire date of the license. <br>
	 * Note: 
	 * <ul>
	 * <li> The time zone will be set to GMT. </li>
	 * <li> The time will be set to 23:59:59.999. </li>
	 * </ul>
	 * 
	 * @param licenceDateString
	 * 			The expire date of the license. Format must be yyyy-MM-dd.
	 * 
	 * @return A {@link Date} containing the expire date of the license.
	 */
	static Date createDateFromLicenceExpirationDateString(final String licenceDateString) {
		return createCalendarFromLicenceExpirationDateString(licenceDateString).getTime();
	}
}
