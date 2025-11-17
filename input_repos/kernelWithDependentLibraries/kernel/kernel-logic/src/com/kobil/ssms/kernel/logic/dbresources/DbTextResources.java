package com.kobil.ssms.kernel.logic.dbresources;

import com.kobil.ssms.kernel.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.entity.KernelTextResource;
import com.kobil.ssms.kernel.entity.KernelTextResource_;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException.TextResourceErrorCode;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import org.apache.log4j.Logger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.*;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

/**
 * This class implements the logic of the database resource bundles.
 * 
 * @author Roman Trenda
 *
 */
@ApplicationScoped
public class DbTextResources {

	private static final Logger LOGGER = Logger.getLogger(DbTextResources.class);

	public static final String LANGUAGE_DEFAULT = "default";

	@Inject
	EntityManager entityManager;


	@Inject
	protected KernelCommunicationInterface kernelCommunication;
	@Inject
	SsmsAudit ssmsAudit;

	@Inject
	TenantContext tenantCtx;


	/**
	 * Saves a resource bundle to the database. If a matching entry already exists, the resource bundle is replaced.
	 * 
	 * @param moduleId			The module id for which the resource bundle shall be saved.
	 * @param language			The language for which the resource bundle shall be saved.
	 * @param country			The country for which the resource bundle shall be saved.
	 * @param variant			The variant for which the resource bundle shall be saved.
	 * @param resourceBundle	The resource bundle which shall be saved.
	 * 
	 * @return	True, if the save was successful, else false.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 * 				TextResourceLogicException.GENERAL_ERROR			if the properties could not be converted to byte array
	 */
	@Transactional
	public boolean saveDbTextResource(final String moduleId, final String language, final String country,
			final String variant, final ResourceBundle resourceBundle) throws TextResourceLogicException {
		return saveDbTextResource(moduleId, language, country, variant, getProperties(resourceBundle));
	}

	/**
	 * Saves a resource bundle to the database. If a matching entry already exists, the resource bundle is replaced.
	 *
	 * @param moduleId			The module id for which the resource bundle shall be saved.
	 * @param language			The language for which the resource bundle shall be saved.
	 * @param country			The country for which the resource bundle shall be saved.
	 * @param variant			The variant for which the resource bundle shall be saved.
	 * @param properties		The properties which shall be saved.
	 *
	 * @return	True, if the save was successful, else false.
	 *
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 * 				TextResourceLogicException.GENERAL_ERROR			if the properties could not be converted to byte array
	 */
	@Transactional
	public boolean saveDbTextResourceWithoutTriggerUpdate(final String moduleId, final String language, final String country,
									  final String variant, final Properties properties) throws TextResourceLogicException {
		try {
			return saveDbTextResourceWithoutTriggerUpdate(moduleId, language, country, variant, properties2Bytes(properties));
		} catch (IOException e) {
			throw new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR, "unable to serialize", e);
		}
	}


	/**
	 * Saves a resource bundle to the database. If a matching entry already exists, the resource bundle is replaced.
	 * 
	 * @param moduleId			The module id for which the resource bundle shall be saved.
	 * @param language			The language for which the resource bundle shall be saved.
	 * @param country			The country for which the resource bundle shall be saved.
	 * @param variant			The variant for which the resource bundle shall be saved.
	 * @param properties		The properties which shall be saved.
	 * 
	 * @return	True, if the save was successful, else false.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 * 				TextResourceLogicException.GENERAL_ERROR			if the properties could not be converted to byte array
	 */
	@Transactional
	public boolean saveDbTextResource(final String moduleId, final String language, final String country,
			final String variant, final Properties properties) throws TextResourceLogicException {
		try {
			return saveDbTextResource(moduleId, language, country, variant, properties2Bytes(properties));
		} catch (IOException e) {
			throw new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR, "unable to serialize", e);
		}
	}

	/**
	 * Saves a resource bundle to the database. If a matching entry already exists, the resource bundle is replaced.
	 *
	 * @param moduleId			The module id for which the resource bundle shall be saved.
	 * @param language			The language for which the resource bundle shall be saved.
	 * @param country			The country for which the resource bundle shall be saved.
	 * @param variant			The variant for which the resource bundle shall be saved.
	 * @param bytes				The properties byte array which shall be saved.
	 *
	 * @return	True, if the save was successful, else false.
	 *
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	@Transactional
	public boolean saveDbTextResource(final String moduleId, final String language, final String country,
									  final String variant, final byte[] bytes) throws TextResourceLogicException {
		boolean result = saveDbTextResourceWithoutTriggerUpdate(moduleId, language, country, variant, bytes);
		triggerTextResourcesUpdate(new DbTextResourceKey(moduleId, language, country));
		return result;
	}

	/**
	 * Saves a resource bundle to the database. If a matching entry already exists, the resource bundle is replaced.
	 * 
	 * @param moduleId			The module id for which the resource bundle shall be saved.
	 * @param language			The language for which the resource bundle shall be saved.
	 * @param country			The country for which the resource bundle shall be saved.
	 * @param variant			The variant for which the resource bundle shall be saved.
	 * @param bytes				The properties byte array which shall be saved.
	 * 
	 * @return	True, if the save was successful, else false.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	@Transactional
	public boolean saveDbTextResourceWithoutTriggerUpdate(final String moduleId, final String language, final String country,
			final String variant, final byte[] bytes) throws TextResourceLogicException {
		KernelTextResource kernelTextResource = getTextResource(moduleId, language, country);

		boolean exists = true;
		if (kernelTextResource == null) {
			// create a new entity and set some initial values
			kernelTextResource = new KernelTextResource();
			kernelTextResource.setModuleId(moduleId);
			kernelTextResource.setLanguage(language);
			kernelTextResource.setCountry(country);
			kernelTextResource.setVariant(variant);

			exists = false;
		}

		// set the content
		kernelTextResource.setContent(bytes);

		// update the last change date
		kernelTextResource.setLastChange(Calendar.getInstance().getTime());

		try {
			entityManager.persist(kernelTextResource);
			// do audit
			ssmsAudit.doAudit(
					KernelAuditingSubject.SSMSTEXTRESOURCE.getKey(),
					(exists ? KernelAuditingAction.SSMSMODIFY.getKey() : KernelAuditingAction.SSMSADD.getKey()),
					KernelModuleControl.ID,
					String.valueOf(kernelTextResource.getId()),
					"TextResource changed: for moduleid: " + kernelTextResource.getModuleId()
							+ ", language: " + kernelTextResource.getLanguage()
							+ (country == null ? "" : ", country: " + kernelTextResource.getCountry())
							+ (variant == null ? "" : ", variant: " + kernelTextResource.getVariant()));
		} catch (EntityExistsException e) {
			LOGGER.warn("Saving resource bundle failed.", e);

			throw new TextResourceLogicException(TextResourceErrorCode.ENTITY_EXISTS,
					"Could not save new resource bundle.");
		}

		return true;
	}

	/**
	 * Gets a resource bundle byte array from the database.
	 * 
	 * @param moduleId		The module id for which the resource bundle shall be get.
	 * @param language		The language for which the resource bundle shall be get.
	 * @param country		The country for which the resource bundle shall be get.
	 * @param variant		The variant for which the resource bundle shall be get.
	 * 
	 * @return	The resource bundle as byte array if a single matching entry was found in the database or null if no entry was found.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 * 				TextResourceLogicException.GENERAL_ERROR			if the properties could not be converted to byte array
	 */
	public byte[] getDbTextResourceAsBytes(final String moduleId, final String language, final String country)
			throws TextResourceLogicException {

		try {
			Properties properties = getDbTextResourceProperties(moduleId, language, country);

			if (properties == null) {
				return null;
			}

			return properties2Bytes(properties);
		} catch (IOException e) {
			throw new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR, "unable to serialize", e);
		}
	}

	/**
	 * Gets a resource bundle from the database.
	 * 
	 * @param moduleId		The module id for which the resource bundle shall be get.
	 * @param language		The language for which the resource bundle shall be get.
	 * @param country		The country for which the resource bundle shall be get.
	 * @param variant		The variant for which the resource bundle shall be get.
	 * 
	 * @return	The resource bundle if a single matching entry was found in the database or null if no entry was found.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	public ResourceBundle getDbTextResource(final String moduleId, final String language, final String country)
			throws TextResourceLogicException {

		Properties properties = getDbTextResourceProperties(moduleId, language, country);

		if (properties == null) {
			return null;
		}

		return new DbResourceBundle(properties);
	}

	/**
	 * Gets resource bundle properties from the database.
	 * 
	 * @param moduleId		The module id for which the resource bundle shall be get.
	 * @param language		The language for which the resource bundle shall be get.
	 * @param country		The country for which the resource bundle shall be get.
	 * @param variant		The variant for which the resource bundle shall be get.
	 * 
	 * @return	The resource bundle as properties if a single matching entry was found in the database or null if no entry was found.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	public Properties getDbTextResourceProperties(final String moduleId, final String language, final String country)
			throws TextResourceLogicException {
		KernelTextResource defaultTextResource = getTextResource(moduleId, null, null);
		KernelTextResource languageTextResource = getTextResource(moduleId, language, null);

		Properties mergedProps = null;

		if (defaultTextResource != null) {
			try {
				mergedProps = bytes2Properties(defaultTextResource.getContent());
			} catch (IOException e) {
				throw new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR,
						"unable to deserialize default resources", e);
			}
		}

		if (languageTextResource != null) {
			try {
				mergedProps = mergeProperties(mergedProps, bytes2Properties(languageTextResource.getContent()));
			} catch (IOException e) {
				throw new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR,
						"unable to deserialize language specific resources", e);
			}
		}

		return mergedProps;
	}

	/**
	 * Merges two Properties. The keys of the second Properties replace the keys in the first Properties.
	 * 
	 * @param props1	The first properties.
	 * @param props2	The second properties.
	 * 
	 * @return	The merged properties.
	 */
	protected Properties mergeProperties(Properties props1, Properties props2) {
		Properties mergedProperties = new Properties();

		if (props1 != null) {
			for (Entry<Object, Object> entry : props1.entrySet()) {
				mergedProperties.put(entry.getKey(), entry.getValue());
			}
		}

		if (props2 != null) {
			for (Entry<Object, Object> entry : props2.entrySet()) {
				mergedProperties.put(entry.getKey(), entry.getValue());
			}
		}

		return mergedProperties;
	}

	/**
	 * Gets a list with text resource properties from the database.
	 * 
	 * @param moduleId		The module id for which the resource bundle shall be get.
	 * @param language		The language for which the resource bundle shall be get.
	 * @param country		The country for which the resource bundle shall be get.
	 * @param variant		The variant for which the resource bundle shall be get.
	 * 
	 * @return	The properties if a single matching entry was found in the database or null if no entry was found.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	public List<TextResourceValue> getDbTextResourceList(final String moduleId, final String language,
			final String country, final String variant) throws TextResourceLogicException {
		KernelTextResource kernelTextResource = getTextResource(moduleId, language, country);

		if (kernelTextResource == null) {
			return null;
		}

		Properties properties;
		try {
			properties = bytes2Properties(kernelTextResource.getContent());
		} catch (IOException e) {
			throw new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR, "", e);
		}

		List<TextResourceValue> resultList = new ArrayList<TextResourceValue>();
		for (Entry<Object, Object> entry : properties.entrySet()) {
			resultList.add(new TextResourceValue((String) entry.getKey(), (String) entry.getValue()));
		}

		return resultList;
	}

	/**
	 * Removes a resource bundle from the database.
	 * 
	 * @param moduleId		The module id which resource bundle shall be removed.
	 * @param language		The language which resource bundle shall be removed.
	 * @param country		The country which resource bundle shall be removed.
	 * @param variant		The variant which resource bundle shall be removed.
	 * 
	 * @return	True, if the resource bundle was removed, false if no matching entry was found.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	@Transactional
	public boolean removeDbTextResource(final String moduleId, final String language, final String country,
			final String variant) throws TextResourceLogicException {
		KernelTextResource kernelTextResource = getTextResource(moduleId, language, country);

		if (kernelTextResource != null) {
			entityManager.remove(kernelTextResource);

			triggerTextResourcesUpdate(new DbTextResourceKey(moduleId, language, country));

			return true;
		}

		return false;
	}

	/**
	 * Converts a resource bundle to properties.
	 * 
	 * @param resourceBundle	The resource bundle which shall be converted.
	 * 
	 * @return	The converted properties.
	 */
	public static Properties getProperties(final ResourceBundle resourceBundle) {
		Properties properties = new Properties();

		Enumeration<String> keys = resourceBundle.getKeys();
		while (keys.hasMoreElements()) {
			String key = keys.nextElement();
			properties.put(key, resourceBundle.getString(key));
		}

		return properties;
	}

	/**
	 * Gets a KernelTextResource from the database.
	 * 
	 * @param moduleId		The module id for which the KernelTextResource shall be get.
	 * @param language		The language for which the KernelTextResource shall be get.
	 * @param country		The country for which the KernelTextResource shall be get.
	 * @param variant		The variant for which the KernelTextResource shall be get.
	 * 
	 * @return	The KernelTextResource if a single matching entry was found or null if no entry was found.
	 * 
	 * @throws TextResourceLogicException
	 * 				TextResourceLogicException.NON_UNIQUE_RESULT		if more than one result was found. (should never happen)
	 */
	public KernelTextResource getTextResource(final String moduleId, final String language, final String country)
			throws TextResourceLogicException {

		// if the cache has no matching entry, load the kernel text resources from the database
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelTextResource> cQuery = cb.createQuery(KernelTextResource.class);
		Root<KernelTextResource> root = cQuery.from(KernelTextResource.class);

		cQuery.select(root);

		Predicate moduleIdPre = cb.equal(root.get(KernelTextResource_.moduleId), moduleId);

		Predicate languagePre = null;
		if (language == null) {
			languagePre = cb.isNull(root.get(KernelTextResource_.language));
		} else {
			languagePre = cb.equal(root.get(KernelTextResource_.language), language);
		}

		Predicate countryPre = null;
		if (country == null) {
			countryPre = cb.isNull(root.get(KernelTextResource_.country));
		} else {
			countryPre = cb.equal(root.get(KernelTextResource_.country), country);
		}
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(cb.and(moduleIdPre, languagePre, countryPre, tenantPredicate));

		try {
			return entityManager.createQuery(cQuery).setHint("org.hibernate.cacheable", true)
					.setHint("org.hibernate.cacheRegion", KernelTextResource.QUERY_REGION).getSingleResult();
		} catch (NoResultException e) {
			return null;
		} catch (NonUniqueResultException e) {
			throw new TextResourceLogicException(TextResourceErrorCode.NON_UNIQUE_RESULT,
					"Non unique result when getting resurce bundle.");
		}
	}

	private boolean triggerTextResourcesUpdate(DbTextResourceKey dbTextResourceKey) {
		try {

			if (LOGGER.isDebugEnabled())
				LOGGER.debug("Triggering update of DB text resources for " + dbTextResourceKey + ".");

			List<NodeResponse<Boolean>> responseList = kernelCommunication.triggerClusterEvent(
					dbTextResourceKey.getModuleId(), ClusterEvent.DB_RESOURCES_UPDATE, dbTextResourceKey);

			String msg = KernelCommunicationLogic.getUpdatedMessage(responseList, Locale.ENGLISH);
			if (msg.length() > 0) {
				LOGGER.debug(msg);
			}

		} catch (LogicLayerException e) {
			if (LOGGER.isDebugEnabled())
				LOGGER.debug("Got exception while triggering update of DB text resources cache.", e);

			return false;
		}

		if (LOGGER.isDebugEnabled())
			LOGGER.debug("Triggered change of DB text resources.");

		return true;
	}

	public Set<String> getAvailableLanguages(final String moduleId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelTextResource> cQuery = cb.createQuery(KernelTextResource.class);
		Root<KernelTextResource> root = cQuery.from(KernelTextResource.class);

		cQuery.select(root);

		Predicate moduleIdPre = cb.equal(root.get(KernelTextResource_.moduleId), moduleId);
		Predicate languagePre = cb.isNotNull(root.get(KernelTextResource_.language));
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(moduleIdPre, languagePre, tenantPredicate));

		TypedQuery<KernelTextResource> typedQuery = entityManager.createQuery(cQuery)
				.setHint("org.hibernate.cacheable", true)
				.setHint("org.hibernate.cacheRegion", KernelTextResource.QUERY_REGION);

		List<KernelTextResource> kernelTextResources = null;

		try {
			kernelTextResources = typedQuery.getResultList();
		} catch (NoResultException e) {
			return null;
		}

		Set<String> availableLanguages = new HashSet<String>();

		for (KernelTextResource kernelTextResource : kernelTextResources) {
			availableLanguages.add(kernelTextResource.getLanguage());
		}

		return availableLanguages;
	}

	/**
	 * Converts properties to byte array.
	 * 
	 * @param properties	The properties which shall be converted.
	 * 
	 * @return	The converted byte array.<br>
	 * Note: The byte array always ends with a \r\n
	 * 
	 * @throws IOException
	 */
	private byte[] properties2Bytes(Properties properties) throws IOException {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		properties.store(byteArrayOutputStream, "");

		return byteArrayOutputStream.toByteArray();
	}

	/**
	 * Converts byte array to properties.
	 * 
	 * @param bytes	The byte array which shall be converted.
	 * 
	 * @return	The converted properties.
	 * 
	 * @throws IOException
	 */
	private Properties bytes2Properties(byte[] bytes) throws IOException {
		Properties properties = new Properties();
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
		properties.load(byteArrayInputStream);

		return properties;
	}
}
