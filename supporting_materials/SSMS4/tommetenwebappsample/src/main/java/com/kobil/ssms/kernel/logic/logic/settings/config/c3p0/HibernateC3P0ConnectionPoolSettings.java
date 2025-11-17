package com.kobil.ssms.kernel.logic.logic.settings.config.c3p0;

import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.interfaces.connectionpooling.ConnectionPoolSettingsInterface;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.DbConnectionPoolConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.MgtDbConnectionPoolConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.SvcDbConnectionPoolConfig;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType; // FIXME - if MIT is not to be integrated any longer use com.kobil.config.SsmsNodeType;
import com.kobil.utils.ValidationUtils;

/**
 * Implementation of ConnectionPoolSettingsInterface for Hibernate C3P0 framework
 * 
 * @author DM, KOBIL Systems GmbH, 
 * 
 * version :
 * * 02.2016 - DM - initial creation
 *
 */
public class HibernateC3P0ConnectionPoolSettings implements ConnectionPoolSettingsInterface {
	
	private static final Logger logger = LogManager.getLogger(HibernateC3P0ConnectionPoolSettings.class);
	
	/**
	 * default constructor setting the map of internal used 
	 */
	public HibernateC3P0ConnectionPoolSettings() {
		setCPPropertyKeys();
	}
	
	private Map<String, String> mapCPKeys = new HashMap<String, String>();
	/**
	 * constants for internally used hibernate c3p0 keys
	 */
	public static final String HBC3P0 = "hibernate.c3p0.";
	public static final String ACQUIRE_INCREMENT = HBC3P0+"acquire_increment";
	public static final String ACQUIRE_RETRY_ATTEMPTS = HBC3P0+"acquireRetryAttempts";
	public static final String ACQUIRE_RETRY_DELAY = HBC3P0+"acquireRetryDelay";
	public static final String CHECKOUT_TIMEOUT = HBC3P0+"checkoutTimeout";
	public static final String IDLE_TEST_PERIOD = HBC3P0+"idle_test_period";
	public static final String MAX_IDLE_TIME_EXCESS_CONNECTIONS = HBC3P0+"maxIdleTimeExcessConnections";
	public static final String MAX_SIZE = HBC3P0+"max_size";
	public static final String MAX_STATEMENTS = HBC3P0+"max_statements";
	public static final String MIN_SIZE = HBC3P0+"min_size";
	public static final String NUM_HELPER_THREADS = HBC3P0+"numHelperThreads";
	public static final String TIMEOUT = HBC3P0+"timeout";
	public static final String DATASOURCE_NAME = HBC3P0 + "dataSourceName";
	
	 // not part of the configuration file, used locally
	public static final String PREFERRED_TEST_QUERY = HBC3P0+"preferredTestQuery"; // not part of the configuration file, used locally
	
	/**
	 * it initial sets a map of <String>,<String> key value pairs of Hibernate C3P0 connection pool configuration property keys
	 * <br>&bull; key is the <u>internally used</u> interface connection pool property key (i.e. <i>PREFERRED_TEST_QUERY</i>}
	 * <br>&bull; value is the hibernate c3p0 property key value (i.e. <i>hibernate.c3p0.preferredTestQuery</i>)
	 */
	@Override
	public void setCPPropertyKeys() {
		mapCPKeys.put(ConnectionPoolSettingsInterface.ACQUIRE_INCREMENT,ACQUIRE_INCREMENT);
		mapCPKeys.put(ConnectionPoolSettingsInterface.ACQUIRE_RETRY_ATTEMPTS, ACQUIRE_RETRY_ATTEMPTS);
		mapCPKeys.put(ConnectionPoolSettingsInterface.ACQUIRE_RETRY_DELAY, ACQUIRE_RETRY_DELAY);
		mapCPKeys.put(ConnectionPoolSettingsInterface.CHECKOUT_TIMEOUT, CHECKOUT_TIMEOUT);
		mapCPKeys.put(ConnectionPoolSettingsInterface.IDLE_TEST_PERIOD, IDLE_TEST_PERIOD);
		mapCPKeys.put(ConnectionPoolSettingsInterface.MAX_IDLE_TIME_EXCESS_CONNECTIONS, MAX_IDLE_TIME_EXCESS_CONNECTIONS);
		mapCPKeys.put(ConnectionPoolSettingsInterface.MAX_SIZE, MAX_SIZE);
		mapCPKeys.put(ConnectionPoolSettingsInterface.MAX_STATEMENTS, MAX_STATEMENTS );
		mapCPKeys.put(ConnectionPoolSettingsInterface.MIN_SIZE, MIN_SIZE);
		mapCPKeys.put(ConnectionPoolSettingsInterface.NUM_HELPER_THREADS, NUM_HELPER_THREADS);
		mapCPKeys.put(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY, PREFERRED_TEST_QUERY);
		mapCPKeys.put(ConnectionPoolSettingsInterface.TIMEOUT, TIMEOUT);
		mapCPKeys.put(ConnectionPoolSettingsInterface.CONNECTION_POOL_NAME, DATASOURCE_NAME);
	}
	
	/**
	 * Return the mapper of connection pool settings interface property keys and their keyvalues of the current used CP framework.
	 * The map is created in the constructor of this class
	 */
	public Map<String, String> getCPPropertyKeys(){
		return this.mapCPKeys;
	}

	/**
	 * acquire the values of the C3P0 settings contained in the database config object accordingly to the node type MGT or SVC
	 * 
	 * @param settings - Map<String,String> - an existing map to add the test query setting
	 * @param databaseConfig - {@link DatabaseConfig} - the database configuration object keeping the information about the 
	 *                       connection pool settings of configuration file to be set into param settings
	 * @param nodeType - {@link com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType} - containing the information for which node type the settings shall be copied
	 */
	@Override
	public void setConnectionPoolSettings(Map<String, String> settings, DatabaseConfig databaseConfig, SsmsNodeType nodeType) throws IllegalArgumentException {
		ValidationUtils.validateNotNull(nodeType, "Paramater 'nodeType' may not be null.");
		DbConnectionPoolConfig dbConfig;
		if(nodeType == SsmsNodeType.MGT) {
			dbConfig = databaseConfig.getMgtConPoolConfig();
		}
		else if (nodeType == SsmsNodeType.SVC) {
			dbConfig = databaseConfig.getSvcConPoolConfig();
		} else {
			// like MIT
			logger.debug("Not supported node type: " + nodeType);
			return;
		}
		settings.put(ACQUIRE_INCREMENT, Integer.toString(dbConfig.getAcquireIncrement()));
		settings.put(ACQUIRE_RETRY_ATTEMPTS, Integer.toString(dbConfig.getAcquireRetryAttempts()));
		settings.put(ACQUIRE_RETRY_DELAY, Integer.toString(dbConfig.getAcquireRetryDelay()));
		settings.put(CHECKOUT_TIMEOUT, Integer.toString(dbConfig.getCheckoutTimeout())); // milliseconds
		settings.put(IDLE_TEST_PERIOD, Integer.toString(dbConfig.getDatabasePoolCheckConnectionInterval()));
		settings.put(MAX_IDLE_TIME_EXCESS_CONNECTIONS, Integer.toString(dbConfig.getMaxIdleTimeExcessConnections()));
		settings.put(MAX_SIZE, Integer.toString(dbConfig.getDatabasePoolMaximum()));
		settings.put(MAX_STATEMENTS, Integer.toString(dbConfig.getMaxStatements()));
		settings.put(MIN_SIZE, Integer.toString(dbConfig.getDatabasePoolMinimum()));
		settings.put(NUM_HELPER_THREADS, Integer.toString(dbConfig.getNumHelperThreads()));
		settings.put(TIMEOUT, Integer.toString(dbConfig.getDatabasePoolTimeout()));
		settings.put(DATASOURCE_NAME, "ssms-db-pool_" + nodeType);
	}

	@Override
	public void setConnectionPoolSettingTestQuery(Map<String, String> settings, DatabaseTypes dbType) {
		if (dbType == DatabaseTypes.ORACLE) {
			settings.put(PREFERRED_TEST_QUERY, ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_ORACLE);
		} else {
			settings.put(PREFERRED_TEST_QUERY, ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_OTHERDB);
		}
	}

	/**
	 * to update an existing setting key value pair of C3P0 settings
	 * 
	 * @param settings - Map<String,String> - an existing map to be changed (updated here)
	 * @param key - String - the key contained in the <i>settings</i> map to be updated
	 * @param value - String - the value related to the key contained in the <i>settings</i> to update to
	 */
	@Override
	public void updConnectionPoolSettings(Map<String, String> settings,	String key, String value) throws IllegalArgumentException {
		ValidationUtils.validateNotNull(settings, "Parameter settings may not be null.");
		ValidationUtils.validateNonEmptyString(key, "Parameter 'key' may not be null or empty.");
		settings.put(key, value);
	}
	

	@Override
	public void createMinimalConfiguration(Map<String, String> settings, ConnectionPoolMinConfigPurpose purpose) {
		if(purpose == ConnectionPoolMinConfigPurpose.EMF){
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.MAX_SIZE), "1");
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.MIN_SIZE), "1");
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.NUM_HELPER_THREADS), "1"); // new setting accordingly to #46431
		} else if (purpose == ConnectionPoolMinConfigPurpose.CU){
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.ACQUIRE_INCREMENT), "1");			
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.CHECKOUT_TIMEOUT), "30000");//30 secs
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.IDLE_TEST_PERIOD), "600");// 10 minutes
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.MAX_SIZE), "20");
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.MAX_STATEMENTS), "10");
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.MIN_SIZE), "4");
			updConnectionPoolSettings(settings, this.mapCPKeys.get(ConnectionPoolSettingsInterface.TIMEOUT), "3600");// 1 hour
		}
	}
		
	
	/**
	 * keeps the framework name short cut.
	 * Might be used to create new keys
	 */
	@Override
	public String getConnectionPoolFrameworkName() {
		return HBC3P0;
	}

}