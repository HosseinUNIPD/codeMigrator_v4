package com.kobil.ssms.test;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.util.DatabaseUtils;

/**
 * Class used to generate an EntityManager to be used
 * inside of unit tests without WELD being active.
 * 
 * @author Christian Valentin
 *
 */
public class EntityManagerCreator {

	private static final Logger logger = LogManager.getLogger(EntityManagerProducer.class);

	public static final String DATABASE_OPERATION_USER = "jakarta.persistence.jdbc.user";

	public static final String DATABASE_OPERATION_PASS = "jakarta.persistence.jdbc.password";

	public static final String DATABASE_OPERATION_DBURL = "jakarta.persistence.jdbc.url";

	public static final String DATABASE_OPERATION_DRIVER = "jakarta.persistence.jdbc.driver";

	private static Map<String, String> retrieveHSQLDatabaseProperties() {

		Properties prop;
		try {
			prop = UnitTestUtils.getDatabaseProperties(DatabaseTypes.HSQL);
		} catch (IOException e) {
			throw new RuntimeException("hsql database properties could not be read", e);
		}

		Map<String, String> settings = new HashMap<String, String>();

		settings.put(DATABASE_OPERATION_USER, UnitTestUtils.loadValue(prop, DatabaseUtils.DATABASE_USER));
		settings.put(DATABASE_OPERATION_PASS, UnitTestUtils.loadValue(prop, DatabaseUtils.DATABASE_PASS));
		settings.put(DATABASE_OPERATION_DBURL, UnitTestUtils.loadValue(prop, DatabaseUtils.DATABASE_URL));
		// settings.put("hibernate.show_sql", "true");

		return settings;
	}

	/**
	 * 
	 * @param moduleID
	 * @return
	 * @deprecated Use function getHSQLDBEntityManagerWithExtraDatabaseCreation from {@link EntityManagerCreator} instead.
	 */
	@Deprecated
	public static EntityManager getHSQLDBEntityManager(String moduleID) {

		Map<String, String> settings = retrieveHSQLDatabaseProperties();
		settings.put("hibernate.hbm2ddl.auto", "create-drop");

		return getEntityManager(moduleID, settings);
	}

	/**
	 * 
	 * @param moduleID
	 * @return
	 * @throws SQLException 
	 * @throws DBConnectorException 
	 * @throws IOException 
	 */
	public static EntityManager getHSQLDBEntityManagerWithExtraDatabaseCreation(String moduleID) throws Exception {

		assert (moduleID != null && moduleID.length() > 0);

		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, moduleID);

		Map<String, String> settings = retrieveHSQLDatabaseProperties();
		return getEntityManager(moduleID, settings);
	}

	/**
	 * creates an EntityManager, using the persistence.xml from the module as specified in
	 * moduleID.
	 * @param moduleID, String, contains the name of the module, which persistence.xml shall be used.
	 * @param dbConnectionProperties
	 * @return the created EntityManager
	 */
	public static EntityManager getEntityManager(String moduleID, Map<String, String> dbConnectionProperties) {

		HashMap<String, String> settings = new HashMap<String, String>();
		settings.putAll(dbConnectionProperties);

		if (dbConnectionProperties.get(DATABASE_OPERATION_DRIVER) != null
				&& dbConnectionProperties.get(DATABASE_OPERATION_DRIVER).contains("mysql")) {
			settings.put("hibernate.dialect", "org.hibernate.dialect.MySQLInnoDBDialect");
		} else if (dbConnectionProperties.get(DATABASE_OPERATION_DRIVER) == null
				&& dbConnectionProperties.get(DATABASE_OPERATION_DBURL).contains("hsqldb")) {
			// nothing special to do
		} else if (dbConnectionProperties.get(DATABASE_OPERATION_DRIVER) == null
				&& dbConnectionProperties.get(DATABASE_OPERATION_DBURL).contains("oracle")) {
			settings.put("hibernate.dialect", "org.hibernate.dialect.OracleDialect");
		} else {
			settings.put("hibernate.dialect", "org.hibernate.dialect.SQLServerDialect");
		}
		//if (logger.isDebugEnabled()) {
			settings.put("hibernate.show.sql", "true");
		//}
		settings.put("hibernate.cache.region.factory_class", "org.hibernate.cache.ehcache.EhCacheRegionFactory");
		settings.put("hibernate.cache.use_second_level_cache", "false");
		settings.put("hibernate.cache.region_prefix", "");
		settings.put("hibernate.id.new_generator_mappings", "false");

		EntityManagerFactory emf = Persistence.createEntityManagerFactory("ssms_" + moduleID, settings);
		return emf.createEntityManager();
	}
}
