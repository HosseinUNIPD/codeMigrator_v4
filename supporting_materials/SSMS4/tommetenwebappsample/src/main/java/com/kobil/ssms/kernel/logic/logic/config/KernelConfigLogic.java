package com.kobil.ssms.kernel.logic.logic.config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.entity.KernelConfig_;
import com.kobil.ssms.kernel.logic.entity.KernelNode;
import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAuditUtils;
import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceManagementLogic;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.logic.util.HibernateUtils;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.utils.ValidationUtils;
import com.kobil.utils.string.StringUtils;

/**
 * @author Simon Kulessa
 * @author galea.FUERTH
 */

@ApplicationScoped
public class KernelConfigLogic {

	public static final Logger logger = LogManager.getLogger(KernelConfigLogic.class);

	private static final String CANNOT_UNMARSHALL_PORTAL_SERVICES_CONFIG = "Cannot unmarshall PortalServicesConfig";
	private static final String KERNEL_PORTAL_SERVICES = "KernelPortalServices";
	public static final String CONFIG_CONNECTION = "kernel.config.connection";
	public static final String ASM_ENCRYPTED_PRIVATEKEY_PASSPHRASE_CONFIGURATION_KEY = "asm.encryptedkey.passphrase";
	public static final String SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE = "ssmsca.encryptedkey.passphrase";

	@Inject
	EntityManager em;

	@Inject
	KernelNodeLogic kernelNodeLogic;

	@Inject
	UserSession userSession;

	@Inject
	SsmsAudit ssmsAudit;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	public static ConnectionConfig unmarshalConnectionConfig(byte[] connectionConfigArray) throws LogicLayerException {

		ValidationUtils.validateNotNull(connectionConfigArray, "Connection config can not be null or empty");

		ConnectionConfig connectionConfig;

		InputStream inputStream = null;
		try {
			inputStream = new ByteArrayInputStream(connectionConfigArray);

			JAXBContext jc = JAXBContext.newInstance(ConnectionConfig.class);
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			connectionConfig = (ConnectionConfig) unmarshaller.unmarshal(inputStream);

			return connectionConfig;
		} catch (JAXBException e) {
			throw new LogicLayerException(KernelErrorCodes.CONNECTION_CONFIG_COULD_NOT_BE_PARSED,
					"Cannot read connection config from database.", e);

		} finally {
			StreamUtils.close(inputStream);
		}
	}

	public static ByteArrayOutputStream marshalConnectionConfig(ConnectionConfig connectionConfig)
			throws LogicLayerException {

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		try {
			JAXBContext jc = JAXBContext.newInstance(ConnectionConfig.class);
			Marshaller marshaller = jc.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			marshaller.marshal(connectionConfig, outputStream);

			return outputStream;
		} catch (Exception e) {
			throw new LogicLayerException(KernelErrorCodes.CONNECTION_CONFIG_COULD_NOT_BE_PARSED,
					"Cannot marshal connection configuration.", e);
		}
	}

	public ConnectionConfig getConnectionConfig(String nodeID) throws LogicLayerException {

		ValidationUtils.validateNotNull(nodeID, "nodeID must not be null");
		ValidationUtils.validateRange(nodeID.length(), 1, 20, "nodeID is invalid: " + nodeID);

		KernelConfig ssmsConfigEntityBean = getKernelConfig(nodeID, KernelModuleControl.ID, CONFIG_CONNECTION);

		if (ssmsConfigEntityBean == null) {
			return null;
		}
		return unmarshalConnectionConfig(ssmsConfigEntityBean.getValue().getBytes(StandardCharsets.UTF_8));
	}

	public ConnectionConfig retrieveConnectionConfig(EntityManager em1, String nodeID) throws LogicLayerException {

		ValidationUtils.validateNotNull(nodeID, "nodeID must not be null");
		ValidationUtils.validateRange(nodeID.length(), 1, 20, "nodeID is invalid: " + nodeID);

		KernelConfig ssmsConfigEntityBean = getKernelConfig(em1, nodeID, KernelModuleControl.ID, CONFIG_CONNECTION,
				false);

		if (ssmsConfigEntityBean == null) {
			throw new LogicLayerException(KernelErrorCodes.CONNECTION_CONFIG_NOT_FOUND,
					"Connection config could not be loaded");
		}

		return unmarshalConnectionConfig(ssmsConfigEntityBean.getValue().getBytes(StandardCharsets.UTF_8));
	}

	@Transactional
	public void storeConnectionConfig(String nodeID, ConnectionConfig config) throws LogicLayerException {
		logger.info("storeConnectionConfig for nodeId=" + nodeID);

		ValidationUtils.validateNotNull(nodeID, "nodeID must not be null");
		ValidationUtils.validateRange(nodeID.length(), 1, 20, "nodeID is invalid: " + nodeID);

		ByteArrayOutputStream out = null;
		try {
			out = marshalConnectionConfig(config);

			KernelConfig ssmsConfigEntityBean = getKernelConfig(nodeID, KernelModuleControl.ID, CONFIG_CONNECTION,
					false);

			if (ssmsConfigEntityBean == null) {

				ssmsConfigEntityBean = new KernelConfig();
				ssmsConfigEntityBean.setNodeID(nodeID);
				ssmsConfigEntityBean.setModuleID(KernelModuleControl.ID);
				ssmsConfigEntityBean.setKey(CONFIG_CONNECTION);
				ssmsConfigEntityBean.setValue(out.toString(StringUtils.ENCODING_UTF8));
				if (tenantCtx.isCurrentTenantMaster()) {
					ssmsConfigEntityBean.setKsTid(tenantCtx.getKsTenantId());
				}

			} else {
				ssmsConfigEntityBean.setValue(out.toString(StringUtils.ENCODING_UTF8));
			}

			em.persist(ssmsConfigEntityBean);

			logger.info("storeConnectionConfig succeeded");
		} catch (UnsupportedEncodingException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "The UTF-8 encoding is not supported", e);
		} finally {
			StreamUtils.close(out);
		}
	}

	public String getSecureUrlForServices() throws LogicLayerException {

		ConnectionConfig connectionConfig = null;

		try {
			KernelNode svcNode = kernelNodeLogic.getAnySvcNode();

			if (svcNode != null) {
				assert (svcNode.getId() != null);
				assert (svcNode.getId().getNodeID() != null);
				assert (!svcNode.getId().getNodeID().trim().isEmpty());
				connectionConfig = this.getConnectionConfig(svcNode.getId().getNodeID());
			}

			if (connectionConfig != null && svcNode != null) {

				String servicesWebAppName = connectionConfig.getSvcWebAppName();
				int externalSecurePort = connectionConfig.getExternalServicesSecurePort();

				StringBuilder url = new StringBuilder("https://" + svcNode.getExternalHostName());

				if (externalSecurePort != 443) {
					url.append(":" + externalSecurePort);
				}

				url.append("/" + servicesWebAppName + "/");
				return url.toString();
			}
		} catch (LogicLayerException e) {
			throw new LogicLayerException(e.getErrorCode(), "Cannot generate secure URL for services ", e);
		}

		return null;
	}

	@Transactional
	public void removeKernelConfigEntriesForNode(String nodeID) {

		ValidationUtils.validateNotNull(nodeID, "Error, nodeID must not be null.");
		ValidationUtils.validateRange(nodeID.length(), 1, 20, "Error, nodeID is invalid: " + nodeID);

		// Note: Think of using JPQL (for performance)
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelConfig> cq = cb.createQuery(KernelConfig.class);
		Root<KernelConfig> root = cq.from(KernelConfig.class);

		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		Predicate nodePredicate = cb.equal(root.get(KernelConfig_.nodeID), nodeID);
		cq.select(root);
		cq.where(cb.and(nodePredicate, tenantPredicate));

		List<KernelConfig> kernelConfigEntries = em.createQuery(cq).getResultList();
		for (KernelConfig config : kernelConfigEntries) {
			em.remove(config);
		}
	}

	public KernelConfig getKernelConfig(String moduleID, String key) {
		return getKernelConfig(null, moduleID, key);
	}

	public KernelConfig getKernelConfig(String nodeID, String moduleID, String key) {
		return getKernelConfig(em, nodeID, moduleID, key, false);
	}

	public KernelConfig getKernelConfig(String nodeID, String moduleID, String key, boolean decrypt) {
		return getKernelConfig(em, nodeID, moduleID, key, decrypt);
	}


	/**
	 * @param em - Entity Manager to use
	 * @param nodeID to look for or {@code null}, if not related to nodeId 
	 * @param moduleID module Id to look for
	 * @param key of the configuration element
	 * @param decrypt ATTENTION: If this flag is true, the decrypted value is returned in the method getDecryptedValue()!!!!
	 * @return kernel configuration element
	 */
	public KernelConfig getKernelConfig(EntityManager em, String nodeID, String moduleID, String key, boolean decrypt) {
		return getKernelConfig(em, nodeID, moduleID, key, decrypt, null);
	}

	/**
	 * @param em - Entity Manager to use
	 * @param nodeID to look for or {@code null}, if not related to nodeId
	 * @param moduleID module Id to look for
	 * @param key of the configuration element
	 * @param decrypt ATTENTION: If this flag is true, the decrypted value is returned in the method getDecryptedValue()!!!!
	 * @param specificTenantId - tenantID of a tenant which kernel config we want to retrieve. If null - current tenant will be used (or MASTER - for master ONLY configs)
	 * @return kernel configuration element
	 */
	public KernelConfig getKernelConfig(EntityManager em, String nodeID, String moduleID, String key, boolean decrypt, UUID specificTenantId) {

		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<KernelConfig> cQuery = cb.createQuery(KernelConfig.class);

			Root<KernelConfig> kernelConfigRoot = cQuery.from(KernelConfig.class);

			Predicate predTenantId;

			if(specificTenantId == null) {
				if (isMasterConfig(key)) {
					predTenantId = cb.equal(kernelConfigRoot.get(KernelTenantBase_.ksTid), masterTenant.getKsTenantId());
	            } else {
	        		predTenantId = cb.equal(kernelConfigRoot.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
	            }
			} else {
				predTenantId = cb.equal(kernelConfigRoot.get(KernelTenantBase_.ksTid), specificTenantId);
			}


			Predicate pNodeId;
			if (nodeID == null) {
				pNodeId = cb.isNull(kernelConfigRoot.get(KernelConfig_.nodeID));
			} else {
				pNodeId = cb.equal(kernelConfigRoot.get(KernelConfig_.nodeID), nodeID);
			}

			Predicate pModuleId = cb.equal(kernelConfigRoot.get(KernelConfig_.moduleID), moduleID);
			Predicate pKey = cb.equal(kernelConfigRoot.get(KernelConfig_.key), key);

			Predicate whereCond = cb.and(predTenantId, pNodeId, pModuleId, pKey);
			cQuery.where(whereCond);

            KernelConfig kernelConfig = em.createQuery(cQuery)
					.setHint(HibernateUtils.CACHEABLE, true)
					.setHint(HibernateUtils.CACHE_REGION, KernelConfig.QUERY_REGION)
            		.getSingleResult();

			if (decrypt) {
				try {
					byte[] encryptedValue = Base64.decode(kernelConfig.getValue());
					byte[] data = DatabaseEncryption.decryptDbData(encryptedValue);
					kernelConfig.setDecryptedValue(new String(data, StandardCharsets.UTF_8));
				} catch (DatabaseDecryptionException e) {
					logger.error("Cannot decrypt ConfigKey:" + key, e);
					return null;
				} catch (CorruptedCodeException e) {
					logger.error("Cannot decode base64 ConfigKey:" + key, e);
					return null;
				}
			}
			return kernelConfig;
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * @param em       - Entity Manager to use
	 * @param nodeID   to look for or {@code null}, if not related to nodeId
	 * @param moduleID module Id to look for
	 * @param key      of the configuration element
	 * @param decrypt  ATTENTION: If this flag is true, the decrypted value is
	 *                 returned in the method getDecryptedValue()!!!!
	 * @return #List<KernelConfig>
	 */
	private List<KernelConfig> getKernelConfigForActiveTenantsOnly(EntityManager em, String nodeID, String moduleID,
			String key, boolean decrypt) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelConfig> cQuery = cb.createQuery(KernelConfig.class);

		Root<KernelConfig> kernelConfigRoot = cQuery.from(KernelConfig.class);
		Root<KernelTenant> kernelTenantRoot = cQuery.from(KernelTenant.class);

		cQuery.select(kernelConfigRoot);

		Predicate pNodeId;
		if (nodeID == null) {
			pNodeId = cb.isNull(kernelConfigRoot.get(KernelConfig_.nodeID));
		} else {
			pNodeId = cb.equal(kernelConfigRoot.get(KernelConfig_.nodeID), nodeID);
		}
		Predicate pModuleId = cb.equal(kernelConfigRoot.get(KernelConfig_.moduleID), moduleID);
		Predicate pKey = cb.equal(kernelConfigRoot.get(KernelConfig_.key), key);
		Predicate onlyActiveTenants = cb.and(
			cb.equal(kernelConfigRoot.get(KernelTenantBase_.ksTid), kernelTenantRoot.get(KernelTenant_.id)),
			cb.equal(kernelTenantRoot.get(KernelTenant_.status), TenantStatus.ACTIVE)
		);


		cQuery.where(cb.and(pNodeId, pModuleId, pKey, onlyActiveTenants));

		List<KernelConfig> kernelConfigs = em.createQuery(cQuery).getResultList();
		if (decrypt) {
			try {
				for (KernelConfig kernelConfig : kernelConfigs) {
					byte[] encryptedValue = Base64.decode(kernelConfig.getValue());
					byte[] data = DatabaseEncryption.decryptDbData(encryptedValue);
					kernelConfig.setDecryptedValue(new String(data, StandardCharsets.UTF_8));
				}
			} catch (DatabaseDecryptionException e) {
				logger.error("Cannot decrypt ConfigKey:" + key, e);
				return null;
			} catch (CorruptedCodeException e) {
				logger.error("Cannot decode base64 ConfigKey:" + key, e);
				return null;
			}
		}
		return kernelConfigs;
	}

	private boolean isMasterConfig(Object key) {
		return Objects.equals(key, LicenceManagementLogic.CONFIG_ACTIVELICENCE_FILE) ||
				Objects.equals(key, KernelConfigLogic.CONFIG_CONNECTION) ||
				Objects.equals(key, KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE);
	}

	/**
	 * @param nodeID to look for or {@code null}, if not related to nodeId 
	 * @param moduleID module Id to look for
	 * @param key of the configuration element
	 * @param value to store
	 * @param encrypt whether to encrypt or not
	 * @throws DatabaseDecryptionException
	 */
	public void storeKernelConfig(String nodeID, String moduleID, String key, String value, boolean encrypt)
			throws DatabaseDecryptionException {
		storeKernelConfig(em, nodeID, moduleID, key, value, encrypt);
	}

	/**
	 * @param em Entity Manager to use
	 * @param nodeID to look for or {@code null}, if not related to nodeId 
	 * @param moduleID module Id to look for
	 * @param key of the configuration element
	 * @param value to store
	 * @param encrypt whether to encrypt or not
	 * @throws DatabaseDecryptionException
	 */
	public void storeKernelConfig(EntityManager em, String nodeID, String moduleID, String key, String value,
			boolean encrypt) throws DatabaseDecryptionException {

		KernelConfig kernelConfig = new KernelConfig();
		kernelConfig.setNodeID(nodeID);
		kernelConfig.setModuleID(moduleID);
		kernelConfig.setKey(key);
		if (tenantCtx.isCurrentTenantMaster()) {
			kernelConfig.setKsTid(tenantCtx.getKsTenantId());
		}
		if (encrypt) {
			byte[] encrptValue = DatabaseEncryption.encryptDbData(value.getBytes(StandardCharsets.UTF_8));
			kernelConfig.setValue(Base64.encode(encrptValue));
		} else {
			kernelConfig.setValue(value);
		}
		em.persist(kernelConfig);	
	}

	public void updateKernelConfig(String nodeID, String moduleID, String key, String value, boolean encript)
			throws DatabaseDecryptionException {

		// null is a valid value for nodeID
		ValidationUtils.validateNonEmptyString(moduleID, "moduleID must not be null or empty");
		ValidationUtils.validateNonEmptyString(key, "key must not be null or empty");
		ValidationUtils.validateNonEmptyString(value, "value must not be null or empty");

		updateKernelConfig(em, nodeID, moduleID, key, value, encript);
	}

	public void updateKernelConfig(EntityManager em1, String nodeID, String moduleID, String key, String value,
			boolean encrypt) throws DatabaseDecryptionException {

		ValidationUtils.validateNotNull(em1, "em must not be null");
		// null is a valid value for nodeID
		ValidationUtils.validateNonEmptyString(moduleID, "moduleID must not be null or empty");
		ValidationUtils.validateNonEmptyString(key, "key must not be null or empty");
		ValidationUtils.validateNonEmptyString(value, "value must not be null or empty");

		KernelConfig kernelConfig = getKernelConfig(em1, nodeID, moduleID, key, false);

		if (kernelConfig != null) {
			if (encrypt) {
				byte[] encrptValue = DatabaseEncryption.encryptDbData(value.getBytes(StandardCharsets.UTF_8));
				kernelConfig.setValue(Base64.encode(encrptValue));
			} else {
				kernelConfig.setValue(value);
			}
		} else {
			if (logger.isDebugEnabled()) {
				logger.debug("cannot update kernel config [nodeId=" + nodeID + ", moduleId=" + moduleID + " and key="
						+ key + "], no matching config exist");
			}
		}
	}

	public void removeKernelConfigEntries(String nodeID, String moduleID, String key) {

		// Note: Think of using JPQL (for performance)
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelConfig> cq = cb.createQuery(KernelConfig.class);
		Root<KernelConfig> root = cq.from(KernelConfig.class);

		Predicate nodeIdPre;
		if (nodeID == null) {
			nodeIdPre = cb.isNull(root.get(KernelConfig_.nodeID));
		} else {
			nodeIdPre = cb.equal(root.get(KernelConfig_.nodeID), nodeID);
		}

		Predicate moduleIdPre;
		if (moduleID == null) {
			moduleIdPre = cb.isNull(root.get(KernelConfig_.moduleID));
		} else {
			moduleIdPre = cb.equal(root.get(KernelConfig_.moduleID), moduleID);
		}

		Predicate keyPre = cb.equal(root.get(KernelConfig_.key), key);

		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cq.select(root);
		cq.where(cb.and(nodeIdPre, moduleIdPre, keyPre, tenantPredicate));

		List<KernelConfig> kernelConfigEntries = em.createQuery(cq).getResultList();
		for (KernelConfig config : kernelConfigEntries) {
			em.remove(config);
		}
	}

	public void addOrUpdateKernelConfig(String nodeID, String moduleID, String key, String value, boolean encript)
			throws DatabaseDecryptionException {
		addOrUpdateKernelConfig(em, nodeID, moduleID, key, value, encript);
	}

	public void addOrUpdateKernelConfig(EntityManager em1, String nodeID, String moduleID, String key, String value,
			boolean encrypt) throws DatabaseDecryptionException {
		KernelConfig kernelConfig = getKernelConfig(em1, nodeID, moduleID, key, false);

		if (kernelConfig != null) {
			if (encrypt) {
				byte[] encryptValue = DatabaseEncryption.encryptDbData(value.getBytes(StandardCharsets.UTF_8));
				kernelConfig.setValue(Base64.encode(encryptValue));
			} else {
				kernelConfig.setValue(value);
			}
		} else {
			storeKernelConfig(em1, nodeID, moduleID, key, value, encrypt);
		}
	}

	/**
	 * @return portal services configuration for current tenant
	 */
	public PortalServicesConfig getPortalServicesConfig() {
		return getPortalServicesConfig(null);
	}

	/**
	 * @param tenantId - {@link UUID} id of {@link KernelTenant}. If null - current context's tenant will be used
	 * @return portal services configuration for specific tenant
	 */
	public PortalServicesConfig getPortalServicesConfig(UUID tenantId) {
		KernelConfig kernelConfig = getKernelConfig(em, null, KernelModuleControl.ID, KERNEL_PORTAL_SERVICES,
				true, tenantId);

		if (kernelConfig == null) {
			logger.info("Cannot find KernelConfig with key=" + KERNEL_PORTAL_SERVICES);
			return new PortalServicesConfig();
		}

		try {
			JAXBContext jc = JAXBContext.newInstance(PortalServicesConfig.class);
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			return (PortalServicesConfig) unmarshaller.unmarshal(new StringReader(kernelConfig.getDecryptedValue()));
		} catch (JAXBException exp) {
			logger.error(CANNOT_UNMARSHALL_PORTAL_SERVICES_CONFIG);
			return new PortalServicesConfig();
		}
	}

	/**
	 * @return portal services configuration for all ACTIVE Tenants
	 */
	public List<PortalServicesConfig> getPortalServicesConfigsForActiveTenants() {
		List<PortalServicesConfig> portalServicesConfigs = null;
		List<KernelConfig> kernelConfigs = getKernelConfigForActiveTenantsOnly(em, null, KernelModuleControl.ID,
				KERNEL_PORTAL_SERVICES, true);

		if (kernelConfigs == null || kernelConfigs.isEmpty()) {
			return new LinkedList<>();
		}
		portalServicesConfigs = new LinkedList<>();
		for (KernelConfig kernelConfig : kernelConfigs) {
			try {
				JAXBContext jc = JAXBContext.newInstance(PortalServicesConfig.class);
				Unmarshaller unmarshaller = jc.createUnmarshaller();
				portalServicesConfigs.add((PortalServicesConfig) unmarshaller
						.unmarshal(new StringReader(kernelConfig.getDecryptedValue())));
			} catch (JAXBException exp) {
				logger.error(CANNOT_UNMARSHALL_PORTAL_SERVICES_CONFIG, exp);
				return new LinkedList<>();
			}
		}
		return portalServicesConfigs;
	}
	
	/**
	 * Management function for add, remove, modify of all defined portal services.
	 * It stores all portalServiceConfig items in a single KernelConfig database entry
	 * with nodeid 'KernelPortalServices'.
	 * The PortalServiceConfig items will be XML marshaled before storing it.
	 * The marshaled configurations will be encrypted before storing it.
	 *  
	 * @throws JAXBException
	 * @throws DatabaseDecryptionException 
	 */
	@Transactional
	public void  storeUpdatePortalServicesConfig(PortalServicesConfig portalServicesConfig) throws JAXBException,
			DatabaseDecryptionException {
		StringWriter writer = new StringWriter();
		try {
			JAXBContext jc = JAXBContext.newInstance(PortalServicesConfig.class);
			Marshaller marshaller = jc.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			marshaller.marshal(portalServicesConfig, writer);
			if (getKernelConfig(em, null, KernelModuleControl.ID, KERNEL_PORTAL_SERVICES, false) == null) {
				storeKernelConfig(null, KernelModuleControl.ID, KERNEL_PORTAL_SERVICES, writer.toString(), true);
			} else {
				updateKernelConfig(null, KernelModuleControl.ID, KERNEL_PORTAL_SERVICES, writer.toString(), true);
			}

			// do audit portal services
			if (userSession != null) {
				PortalServicesConfig portalServicesConfigDB = getPortalServicesConfig();
				doPortalAudit(portalServicesConfigDB, portalServicesConfig);
			}
		} finally {
			StreamUtils.close(writer);
		}
	}

	private void doPortalAudit(PortalServicesConfig portalServicesConfigDB, PortalServicesConfig portalServicesConfig) {

		for (Entry<String, PortalService> stringPortalServiceEntry1 : portalServicesConfigDB.getPortals().entrySet()) {
			String portalidDB = stringPortalServiceEntry1.getKey();
			if (portalServicesConfig.getPortals().containsKey(portalidDB)) {
				// find out, if anything changed
				Map<String, PortalService> portals = portalServicesConfigDB.getPortals();
				String differences = SsmsAuditUtils
						.getAuditDetailsByComparingObj(portals.get(portalidDB), portals.get(portalidDB));
				if (differences != null && !differences.isEmpty()) {
					ssmsAudit.doAudit(KernelAuditingSubject.SSMSPORTALSERVICE.getKey(),
							KernelAuditingAction.SSMSMODIFY.getKey(), KernelModuleControl.ID, portalidDB,
							differences);
				}
			} else {
				// portalservice has been removed, do audit
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSPORTALSERVICE.getKey(),
						KernelAuditingAction.SSMSREMOVE.getKey(), KernelModuleControl.ID, portalidDB, null);
			}
		}

		for (Entry<String, PortalService> stringPortalServiceEntry : portalServicesConfig.getPortals().entrySet()) {
			String portalidAct = stringPortalServiceEntry.getKey();
			if (!portalServicesConfigDB.getPortals().containsKey(portalidAct)) {
				// portal service has been add, do audit
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSPORTALSERVICE.getKey(),
						KernelAuditingAction.SSMSADD.getKey(), KernelModuleControl.ID, portalidAct,
						"Comments: " + portalServicesConfig.getPortals().get(portalidAct).getComments());
			}
		}
	}

	public String getSsmsCaPassPhrase() {
		KernelConfig kernelConfig = getKernelConfig(null, KernelModuleControl.ID,
				SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE, true);
		if (kernelConfig == null) {
			return null;
		}

		return kernelConfig.getDecryptedValue();
	}
}
