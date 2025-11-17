package com.kobil.ssms.test;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import jakarta.annotation.PreDestroy;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;
import javax.sql.DataSource;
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
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.util.DatabaseUtils;

/**
 * 
 * @author tdesai
 *
 */
public abstract class EntityManagerProducerTest {

	@Inject
	private TenantContext tenantCtx;

	protected static Logger logger = LogManager.getLogger(EntityManagerProducerTest.class);
	
    static final String DATABASE_NAME = "database.name";
    
	private EntityManagerFactory emf = null;
	
	protected abstract Map<String, String> getSetting();

	protected abstract DatabaseTypes getDbType();

	public EntityManager produceEntityManager() throws Exception {
		logger.debug("produceEntityManager()");

		if (emf == null) {
			emf = createEntitymanagerFactory();
		}
		EntityManager em = emf.createEntityManager();
		UUID tenantId = tenantCtx.getKsTenantId();
		Session session = em.unwrap(Session.class);
		String filterName = "tenantFilter";
		if (DatabaseTypes.POSTGRESQL.equals(getDbType())) {
			filterName = filterName + "PostgreSQL";
		}
		Filter filter = session.getEnabledFilter(filterName);

		if (tenantId != null && filter == null) {
			filter = session.enableFilter(filterName);
			filter.setParameter("ks_tid", tenantId);
			filter.validate();
		}
		return em;
	}
	
	public void disposeEntityManager(EntityManager em) {
		logger.debug("Disposing entity manager");
		try {
			if (em != null && em.isOpen()) {
				if (em.getTransaction() != null && em.getTransaction().isActive()) {
					logger.warn("Transaction is still active");
				}
				em.close();
			}
		} catch (Exception exp) {
			logger.debug("Destroying entity manager", exp);
		}
	}

	public com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer produceEMP(){
		return getEntityManagerProducer();
	}
	
	private static ClassLoader classLoaderWithSpecialDriverIfRequired(DatabaseTypes databaseType) {
		try {
			return DatabaseUtils.registerDatabaseDriver(databaseType);
		} catch (MalformedURLException | InstantiationException | IllegalAccessException | SQLException e) {
			throw new RuntimeException("Cannot load database driver. ", e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("Database driver not found. ", e);
		}
	}
	
	private com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer getEntityManagerProducer() {
		return new com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer() {

			@Override
			public EntityManager getUnmanagedEntitymanager() {
				if (emf == null) {
					emf = createEntitymanagerFactory();
				}
				EntityManager em = emf.createEntityManager();
				UUID tenantId = tenantCtx.getKsTenantId();
				Session session = em.unwrap(Session.class);
				String filterName = "tenantFilter";
				if (DatabaseTypes.POSTGRESQL.equals(getDbType())) {
					filterName = filterName + "PostgreSQL";
				}
				Filter filter = session.getEnabledFilter(filterName);

				if (tenantId != null && filter == null) {
					filter = session.enableFilter(filterName);
					filter.setParameter("ks_tid", tenantId);
					filter.validate();
				}
				return em;

			}

			@Override
			public EntityManager getUnmanagedEntitymanagerWithoutFilter() {
				if (emf == null) {
					emf = createEntitymanagerFactory();
				}
				return emf.createEntityManager();
			}
		};

	}
		
	
	private EntityManagerFactory createEntitymanagerFactory() {
		Map<String, String> settings = getSetting();
		settings.put("hibernate.generate_statistics", "false");
		settings.put("hibernate.jdbc.batch_size", "50");
		settings.put("hibernate.id.new_generator_mappings", "false");

		settings.put("hibernate.cache.region.factory_class", "org.hibernate.cache.ehcache.EhCacheRegionFactory");
		settings.put("hibernate.cache.use_second_level_cache", "false");
		settings.put("format_sql", "false");
		settings.put("hibernate.cache.use_query_cache", "false");
		settings.put("hibernate.cache.region_prefix", "");
		
//    	settings.put("hibernate.show_sql", "true");
//    	settings.put("hibernate.use_sql_comments", "true");
		
		logger.debug(() -> String.format("Creating Entity Manager Factory with %s", settings.toString()));
		logger.info(() -> String.format(
				"Database connection is created to '%s' using dialect '%s' for user '%s' and passord '%s'.",
				settings.get("jakarta.persistence.jdbc.url"), settings.get("hibernate.dialect"),
				settings.get("jakarta.persistence.jdbc.user"), settings.get("jakarta.persistence.jdbc.password")));
		return new HibernatePersistenceProvider()
				.createContainerEntityManagerFactory(obtainPersistenceUnitInfo(), settings);
	}

	private PersistenceUnitInfo obtainPersistenceUnitInfo() {
		return new PersistenceUnitInfo() {
			@Override
			public String getPersistenceUnitName() {
				return "ssms_" + KernelModuleControl.ID;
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
				return classLoaderWithSpecialDriverIfRequired(getDbType());
			}

			@Override
			public void addTransformer(ClassTransformer transformer) {
				logger.debug(()->String.format("Received transformer to be added: '%s'.", transformer.toString()));
			}

			@Override
			public ClassLoader getNewTempClassLoader() {
				return null;
			}
		};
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


	@PreDestroy
	void deInit() {
		if (emf != null) {
			emf.close();
		}
	}

}
