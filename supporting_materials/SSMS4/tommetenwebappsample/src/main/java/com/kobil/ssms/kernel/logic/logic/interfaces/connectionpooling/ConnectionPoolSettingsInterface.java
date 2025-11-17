package com.kobil.ssms.kernel.logic.logic.interfaces.connectionpooling;

import java.util.Map;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType; // FIXME - if MIT is not to be integrated any longer use com.kobil.config.SsmsNodeType;

/**
 * Interface for database connection pool properties to be configured by
 * 
 * @author DM, KOBIL Systems GmbH, 
 * 
 * version :
 * * 02.2016 - DM - initial creation
 *
 */
public interface ConnectionPoolSettingsInterface {
	
	public static final String DEFAULT_CONNECTION_POOLING_FW = "HibernateC3P0";
	
	/**
	 * enumeration for diversion of minimal configuration purpose
	 * Currently we are supporting 
	 * <br>&bull; EMF - kernel in the {@link EntityManagerProducer} initialization of EntityManagerFactory
	 * <br>&bull; CU - ssms-app-configuration - SAEEntityManagerProducer initialization
	 */
	public enum ConnectionPoolMinConfigPurpose {
		EMF, // for init of EntityManagerFactory
		CU; // for SACEntityManagerProducer
	}
	
	public static final String ACQUIRE_INCREMENT = "ACQUIRE_INCREMENT";
	public static final String ACQUIRE_RETRY_ATTEMPTS = "ACQUIRE_RETRY_ATTEMPTS";
	public static final String ACQUIRE_RETRY_DELAY = "ACQUIRE_RETRY_DELAY";
	public static final String CHECKOUT_TIMEOUT = "CHECKOUT_TIMEOUT";
	/**
	 * databasePoolCheckConnectionInterval
	 */
	public static final String IDLE_TEST_PERIOD = "IDLE_TEST_PERIOD";
	public static final String MAX_IDLE_TIME_EXCESS_CONNECTIONS = "MAX_IDLE_TIME_EXCESS_CONNECTIONS";
	/**
	 * maximum connection pool size key 
	 */
	public static final String MAX_SIZE = "MAX_SIZE";
	public static final String MAX_STATEMENTS = "MAX_STATEMENTS";
	/**
	 * minimum connection pool size key 
	 */
	public static final String MIN_SIZE = "MIN_SIZE";
	public static final String NUM_HELPER_THREADS = "NUM_HELPER_THREADS";
	/**
	 * how long the unused db connection remains in the connection pool 
	 */
	public static final String TIMEOUT = "TIMEOUT";	
	
	/**
	 *  not part of the configuration file, used locally
	 */
	public static final String PREFERRED_TEST_QUERY = "PREFERRED_TEST_QUERY";  // not part of the configuration file, used locally
	public static final String PREFERRED_TEST_QUERY_ORACLE = "select 1 from sys.dual";  // not part of the configuration file, used locally
	public static final String PREFERRED_TEST_QUERY_OTHERDB = "select 1";  // not part of the configuration file, used locally
	public static final String PREFERRED_TEST_QUERY_HSQL = "SELECT 1 FROM \"INFORMATION_SCHEMA\".\"SYSTEM_USERS\"";  // not part of the configuration file, used locally

	public static final String CONNECTION_POOL_NAME = "CONNECTION_POOL_NAME";

	public String getConnectionPoolFrameworkName();
	
	/**
	 * it initial sets a map of <String>,<String> key value pairs of connection pool configuration property keys where
	 * <br>&bull; key is the <u>internally used</u> interface connection pool property key (i.e. <i>ACQUIRE_INCREMENT</i>}
	 * <br>&bull; value is the hibernate c3p0 property key value (i.e. <i>hibernate.c3p0.preferredTestQuery</i>)
	 */
	public void setCPPropertyKeys();
	
	
	/**
	 * Return the mapper of connection pool settings interface property keys and their keyvalues of the current used CP framework.
	 * The map has to be created in the constructor of this implementation class of this interface
	 */
	public Map<String,String> getCPPropertyKeys();
	
	/**
	 * acquire the values of the connection pool settings contained in the database config object of SSMS configuration file accordingly to the node type MGT or SVC
	 * 
	 * @param settings - Map<String,String> - an existing map to add the test query setting
	 * @param databaseConfig - {@link DatabaseConfig} - the database configuration object keeping the information about the 
	 *                       connection pool settings of configuration file to be set into param settings
	 * @param nodeType - {@link com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType} - containing the information for which node type the settings shall be copied
	 */	
	public void setConnectionPoolSettings(Map<String, String> settings, DatabaseConfig databaseConfig, SsmsNodeType nodeType) throws IllegalArgumentException;

	/**
	 * add setting of preferred test query specific to db system
	 * Currently it supports Oracle or others (means it is a specific select for Oracle and a default for all others)
	 * 
	 * @param settings - Map<String,String> - an existing map to add the test query setting
	 * @param dbType - DatabaseTypes - the type of database for which the test query should be add to the settings
	 */
	public void setConnectionPoolSettingTestQuery(Map<String, String> settings, DatabaseTypes dbType);

	/**
	 * to update an existing setting key value pair of connection pool settings
	 * 
	 * if it not exists, it currently does nothing else then a logging if the key is not contained - FIXME?
	 * 
	 * @param settings - Map<String,String> - an existing map to be changed (updated here)
	 * @param key - String - the key contained in the <i>settings</i> map to be updated
	 * @param value - String - the value related to the key contained in the <i>settings</i> to update to
	 */
	public void updConnectionPoolSettings(Map<String, String> settings, String key, String value);
	
	/**
	 * in some use cases a minimal configuration of connection pool settings is needed (i.e CU or during initialization of EntityManagerFactory)
	 * which will be destroyed after usage. It defines which connection pool properties must be set to which values.
	 * 
	 * @param settings - Map<String,String> - an existing map to be changed (updated here), should be a cloned one to be destroyed after usage
	 * @param purpose - String - constant defines for which use case (purpose) the minimal configuration should be created. This to decide internally which section
	 * of settings creation should be done.
	 */
	public void createMinimalConfiguration(Map<String, String> settings, ConnectionPoolMinConfigPurpose purpose);
	
}
