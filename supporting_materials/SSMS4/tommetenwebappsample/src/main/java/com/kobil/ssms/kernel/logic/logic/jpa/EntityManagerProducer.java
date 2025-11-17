package com.kobil.ssms.kernel.logic.logic.jpa;

import java.io.IOException;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;
import javax.sql.DataSource;
import jakarta.validation.constraints.NotNull;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Filter;
import org.hibernate.MappingException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Environment;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.interfaces.connectionpooling.ConnectionPoolSettingsInterface;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.settings.config.c3p0.HibernateC3P0ConnectionPoolSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.util.DatabaseUtils;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;

/**
 * Produces an entity manager from the given config file.
 * 
 * @author Alberstadt
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
@ApplicationScoped
public class EntityManagerProducer {

	protected static final String TRUE = "true";

	protected static final String FALSE = "false";

	private static final String ERROR_FAILED_TO_DECRYPT_DATABASE_PASSWORD = "Failed to initialise EntityManagerProducer. Failed to decrypt database password.";

	private static final Logger logger = LogManager.getLogger(EntityManagerProducer.class);

	@Inject
	protected LocalConfigProvider localConfigProvider;

	@Inject
	protected PathProvider pathProvider;

	@Inject
	private TenantContext tenantCtx;

	protected EntityManagerFactory emf = null;

	/**#46434 - currently there is only one framework used. Use this member to
	 * set the framework to be used. Therefore it is currently not cleared
	 * where the value for this member should be get (like a configuration
	 * value in config or a hidden advanced setting property)
	 * TODO #46434 - create a more generic approach (reading from
     * dependencies or in an advanced search property)
     */
	protected String connectionFrameworkToUse = null;
	
	/**
	 *  #46434 - currently there is only one framework used.
	 */
	protected ConnectionPoolSettingsInterface connectionSettings;

	@PostConstruct
	protected void init() { // NO_UCD
		LocalConfig localConfig = localConfigProvider.getLocalConfig();
		DatabaseConfig databaseConfig = localConfig.getDatabase();

		if (databaseConfig == null || !databaseConfig.isDatabaseConfigured()) {
			logger.error("!!! DATABASE IS NOT YET CONFIGURED !!!");
			throw new RuntimeException("Database connection is not configured");
		}

		dbType = DatabaseTypes.valueOf(databaseConfig.getDatabaseType());

		SsmsNodeType nodeType = SettingsProducer.getNodeType();

		Map<String, String> settings = generateSettings(databaseConfig);

		settings.putAll(nodeSpecificSettings(databaseConfig, nodeType));

		setupConnectionPool(databaseConfig, nodeType, settings);

		/*
		 * DBMS specific
		 */
		settings.put("hibernate.dialect", dbType.getHibernateDialect());

		connectionSettings.setConnectionPoolSettingTestQuery(settings, dbType);

		settings.put(Environment.DRIVER, dbType.getDriver());
		settings.put(Environment.URL, DatabaseUtils.getDatabaseURL(databaseConfig));

		/*
		 * ehCache specific
		 */
		settings.put("hibernate.cache.region.factory_class", "org.hibernate.cache.jcache.JCacheRegionFactory");
		settings.put("hibernate.javax.cache.provider", "org.ehcache.jsr107.EhcacheCachingProvider");
		settings.put("hibernate.cache.use_second_level_cache", TRUE);
		settings.put("hibernate.id.new_generator_mappings", FALSE);

		// Adding this property connects the 2nd level cache to jmx
		System.setProperty("tc.active", TRUE);

		settings.put("format_sql", FALSE);
		settings.put("hibernate.cache.use_query_cache", TRUE);
		settings.put("hibernate.cache.region_prefix", "");
		
		settings.put("hibernate.generate_statistics", TRUE);
		settings.put("hibernate.jmx.enabled", TRUE);
		settings.put("hibernate.jmx.usePlatformServer", TRUE);

		emf = initEntityManagerFactory(settings);
		
		SessionFactory sessionFactory = emf.unwrap(SessionFactory.class);
		logger.info("TODO out POC-JGROUPS");
//		new HibernateStatisticsCollector(sessionFactory, "ssms_" + CommunicationManager
//				.constructMemberName(localConfigProvider.getLocalNodeID(), SettingsProducer.getNodeType()))
//						.enablePerQueryMetrics().register();
	}

	/**
	 * preparation for future con pool fw change
	 */
	private void setupConnectionPool(DatabaseConfig databaseConfig, SsmsNodeType nodeType,
			Map<String, String> settings) {
		
		if (connectionFrameworkToUse != null
				&& connectionFrameworkToUse.equals(HibernateC3P0ConnectionPoolSettings.HBC3P0)) {
			connectionSettings = new HibernateC3P0ConnectionPoolSettings();
		} else {
			// currently use hibernate as default
			connectionSettings = new HibernateC3P0ConnectionPoolSettings();
		}
		connectionSettings.setConnectionPoolSettings(settings, databaseConfig, nodeType);
	}

	Map<String, String> nodeSpecificSettings(DatabaseConfig databaseConfig, @NotNull SsmsNodeType nodeType) {
		
		Objects.requireNonNull(nodeType, "Node Type must be set.");
		

		try {
			String userName;
			String password;
			String ehCacheConfigFile;
			
			switch (nodeType) {
			case MGT:
				userName = databaseConfig.getMgtUserName();
				password = databaseConfig.getDecryptedMgtPassword();
				ehCacheConfigFile = pathProvider.getEhCacheMgtFile().toURI().toURL().toString();
				break;
			case SVC:
				userName = databaseConfig.getSvcUserName();
				password = databaseConfig.getDecryptedSvcPassword();
				ehCacheConfigFile = pathProvider.getEhCacheSvcFile().toURI().toURL().toString();
				break;
			default:
				throw new RuntimeException("Unsupported nodeType: " + nodeType);
			}

			if(databaseConfig.isInstallationHeadless()){
				logger.info("This Is Headless Installation From EntityManagerProducer Belong Kernel");
					userName=databaseConfig.getAdminName();
					password=databaseConfig.getDecryptedAdminPassword();
			}

			Map<String, String> nodeSettings = new HashMap<>(5);
			nodeSettings.put("hibernate.connection.username", userName);
			nodeSettings.put("hibernate.connection.password", password);
			nodeSettings.put("hibernate.javax.cache.uri", ehCacheConfigFile);
			logger.info(String.format("Loading ehcache configuration for %s node from %s", nodeType.name(), ehCacheConfigFile));

			if (dbType == DatabaseTypes.ORACLE && !userName.equalsIgnoreCase(databaseConfig.getAdminName())) {
				String schema = databaseConfig.getAdminName();
				
				if (schema == null || schema.length() < 1 || schema.length() > 30 || schema.indexOf(' ') != -1) {
					throw new RuntimeException("rejected schema name: " + schema);
				}

				logger.info("Using schema: " + schema.toUpperCase());
				nodeSettings.put("hibernate.default_schema", schema.toUpperCase());
			}
			return nodeSettings;
		} catch (MalformedURLException mfue) {
			throw new RuntimeException("Illegal Cache Configuration; could not access file.", mfue);
		} catch (LogicLayerInternalErrorException e) {
			logger.error(ERROR_FAILED_TO_DECRYPT_DATABASE_PASSWORD, e);
			throw new RuntimeException(ERROR_FAILED_TO_DECRYPT_DATABASE_PASSWORD, e);
		}
	}

	@PreDestroy
	protected void deinit() {
		logger.info("stopping DBMS handling");
		if (emf != null) {
			emf.close();
			logger.debug("entity manager factory closed.");
		}
	}

	protected synchronized EntityManagerFactory initEntityManagerFactory(Map<String, String> settings) {
		logger.info("starting DBMS handling");
		EntityManagerFactory entityManagerFactory = new HibernatePersistenceProvider()
				.createContainerEntityManagerFactory(obtainPersistenceUnitInfo(), settings);

		logger.debug(() -> String.format("Creating Entity Manager Factory with %s", settings.toString()));
		return entityManagerFactory;
	}
			
	private List<String> getLocalManagedClassNames() {
		try {
			Enumeration<URL> persistenceXMLres = Thread.currentThread().getContextClassLoader()
					.getResources("META-INF/persistence.xml");
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

			List<String> classNames = new ArrayList<>();
			while (persistenceXMLres.hasMoreElements()) {
				URL persistenceXMLURL = persistenceXMLres.nextElement();
				DocumentBuilder builder = factory.newDocumentBuilder();
				Document persistenceDocument = builder.parse(persistenceXMLURL.openStream());
				XPath xPath = XPathFactory.newInstance().newXPath();
				NodeList result = (NodeList) xPath.evaluate("/persistence/persistence-unit/class/text()",
						persistenceDocument, XPathConstants.NODESET);
				for (int i = 0; i < result.getLength(); i++) {
					String className = result.item(i).getNodeValue();
					if (!classNames.contains(className)) {
						classNames.add(className);
					}
				}
			}
			return classNames;

		} catch (IOException | MappingException | ParserConfigurationException | XPathExpressionException
				| SAXException e) {
			logger.error("Error reading entity classes.", e);
			return Collections.emptyList();
		}
	}			

	/**
	 * the following stuff is legacy
	 */
	public DatabaseTypes getDBMSType() {
		return this.dbType;
	}

	/**
	 * LEGACY for connector framework
	 */
	protected DatabaseTypes dbType;

	private ClassLoader classLoaderWithSpecialDriverIfRequired(DatabaseTypes databaseType) {
		try {
			return DatabaseUtils.registerDatabaseDriver(databaseType);
		} catch (MalformedURLException | InstantiationException | IllegalAccessException | SQLException e) {
			throw new RuntimeException("Cannot load database driver. ", e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("Database driver not found. ", e);
		}
	}

	/**
	 * All Setting which can be modify by Additional Parameter, in CU ->
	 * Database view, in case of Direct JDBC URL, must be put here.
	 */
	private Map<String, String> generateSettings(DatabaseConfig databaseConfig) {

		Map<String, String> settings = new HashMap<>(50);

		if (logger.isDebugEnabled()) {
			settings.put("hibernate.show_sql", TRUE);
		}
		settings.put("jakarta.persistence.lock.timeout", "1000");
		settings.put("hibernate.jdbc.batch_size", "50");
		settings.put("hibernate.id.new_generator_mappings", FALSE);

		if (databaseConfig.getJpaHibernateProperties() == null
				|| databaseConfig.getJpaHibernateProperties().isEmpty()) {
			return settings;
		}

		for (String property : databaseConfig.getJpaHibernateProperties().split(",")) {
			String[] keyValuePair = property.split("=");
			if (keyValuePair != null && keyValuePair.length == 2 && keyValuePair[0] != null
					&& !keyValuePair[0].isEmpty()) {
				settings.put(keyValuePair[0], keyValuePair[1]);
			}
		}

		return settings;
	}

	private PersistenceUnitInfo obtainPersistenceUnitInfo() {
		return new PersistenceUnitInfo() {
			@Override
			public String getPersistenceUnitName() {
				return "ssms_" + KernelModuleControl.ID + "_" + SettingsProducer.getNodeType();
			}

			@Override
			public String getPersistenceProviderClassName() {
				return "org.hibernate.jpa.HibernatePersistenceProvider";
			}

			@Override
			public String getScopeAnnotationName() {
				return "";
			}

			@Override
			public List<String> getQualifierAnnotationNames() {
				return List.of();
			}

			@Override
			public PersistenceUnitTransactionType getTransactionType() {
				return PersistenceUnitTransactionType.RESOURCE_LOCAL;
			}

			@Override
			public DataSource getJtaDataSource() {
				return null;
			}

			@Override
			public DataSource getNonJtaDataSource() {
				return null;
			}

			@Override
			public List<String> getMappingFileNames() {
				return Collections.emptyList();
			}

			@Override
			public List<URL> getJarFileUrls() {
				return Collections.emptyList();
			}

			@Override
			public URL getPersistenceUnitRootUrl() {
				return null;
			}

			@Override
			public List<String> getManagedClassNames() {
				return getLocalManagedClassNames();
			}

			@Override
			public boolean excludeUnlistedClasses() {
				return false;
			}

			@Override
			public SharedCacheMode getSharedCacheMode() {
				return SharedCacheMode.ENABLE_SELECTIVE;
			}

			@Override
			public ValidationMode getValidationMode() {
				return ValidationMode.AUTO;
			}

			@Override
			public Properties getProperties() {
				Properties properties = new Properties();
				properties.put("hibernate.session_factory.interceptor",
						"com.kobil.ssms.kernel.logic.jpa.DbTraceInterceptor");
				return properties;
			}

			@Override
			public String getPersistenceXMLSchemaVersion() {
				return "2.2";
			}

			@Override
			public ClassLoader getClassLoader() {
				return classLoaderWithSpecialDriverIfRequired(dbType);
			}

			@Override
			public void addTransformer(ClassTransformer transformer) {
				logger.debug(()->String.format("Received transformer to be added: '%s'.", transformer.toString()));
			}

			@Override
			public ClassLoader getNewTempClassLoader() {
				return classLoaderWithSpecialDriverIfRequired(dbType);
			}
		};
	}

	/**
	 * Evicts entities from 2nd level entity cache and optionally query regions.
	 * If no id of the entity is provided, the whole entity region will be
	 * evicted.
	 * If one or more query region identifier are provided, those query regions
	 * will be (entirely) evicted.
	 * 
	 * 
	 * @param entityClass
	 * @param id
	 *            the id that references the
	 * @param regions
	 */
	public void evict2ndCache(@NotNull Class<?> entityClass, Serializable id, String... regions) {

		Objects.requireNonNull(entityClass, "Entity class must not be null");
		
		SessionFactory sf = (SessionFactory) emf;

		if (id == null) {
			logger.trace("No entity id provided: Evicting entity cache region of {}", entityClass.getName());
			sf.getCache().evictEntityData(entityClass);
		} else {
			logger.trace("Evicting entity of type {} with id {} from 2nd level entity cache", entityClass.getName(),
					id.toString());
			sf.getCache().evictEntityData(entityClass, id);
		}
		for (String region : regions) {
			sf.getCache().evictQueryRegion(region);
		}
	}

	/**
	 * this function should only be used by methods that must use an entity
	 * manager and are not called during a request. For Request(scoped) usage
	 * just usage normal injection!
	 * currently the only place where this is used is for application startup
	 * functions
	 * 
	 * @return
	 */
	public EntityManager getUnmanagedEntitymanager() {
		logger.trace(() -> String.format("Producing unmanaged EntityManager from: %s", emf.toString()));

		UUID tenantId = tenantCtx.getKsTenantId();
		EntityManager em = emf.createEntityManager();
		Session session = em.unwrap(Session.class);
		String filterName = "tenantFilter";
		Filter filter = session.getEnabledFilter(filterName);

		if (tenantId != null && filter == null) {
			filter = session.enableFilter(filterName);
			filter.setParameter("ks_tid", tenantId);
			filter.validate();
			logger.trace("Retrieved unmanaged EntityManager: " + em.toString() + "; filterName=" + filterName);
		} else {
			logger.trace(() -> String.format("Retrieved unmanaged EntityManager: %s", em.toString()));
		}
		return em;
	}

	protected void disposeEntityManager(@Disposes EntityManager em) {
		logger.trace("Disposing EntityManager: " + em.toString());

		try {
			if (em != null && em.isOpen()) {
				if (em.getTransaction() != null && em.getTransaction().isActive()) {
					logger.warn("Transaction is still active for EntityManager " + em.toString());
				}
				em.close();
			}
		} catch (Exception exp) {
			logger.info("Destroying EntityManager failed for " + em.toString(), exp);
		}
	}

	/**
	 * produce RequestScoped entity manager
	 * 
	 * @return
	 */
	@Produces
	@RequestScoped
	protected EntityManager produceEntityManager() { // InjectionPoint injectionPoint
		logger.trace(() -> String.format("Producing managed EntityManager from: %s", emf.toString()));

		UUID tenantId = tenantCtx.getKsTenantId();
		EntityManager em = emf.createEntityManager();
		Session session = em.unwrap(Session.class);
		String filterName = "tenantFilter";
		Filter filter = session.getEnabledFilter(filterName);

		if (tenantId != null && filter == null) {
			filter = session.enableFilter(filterName);
			filter.setParameter("ks_tid", tenantId);
			filter.validate();
			logger.trace("Retrieved managed EntityManager: " + em.toString() + "; filterName=" + filterName);
		} else {
			logger.trace(() -> String.format("Retrieved managed EntityManager: %s", em.toString()));
		}
		return em;
	}

	public EntityManager getUnmanagedEntitymanagerWithoutFilter() {
		EntityManager em = emf.createEntityManager();
		logger.trace(() -> String.format("Retrieved unmanaged EntityManager without hibernate filter: %s", em.toString()));
		return em;
	}
	
	public String getDatabaseTestQuery() {
		if (dbType.getType().equalsIgnoreCase(DatabaseTypes.ORACLE.getType())) {
			return ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_ORACLE;
		} else if (dbType.getType().equalsIgnoreCase(DatabaseTypes.HSQL.getType())) {
			return ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_HSQL;
		}
		else {
			return ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_OTHERDB;
		}
	}
	
	public void setDbtype(DatabaseTypes dbtype) {
		this.dbType = dbtype;
	}
}
