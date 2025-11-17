package com.kobil.ssms.kernel.logic.settings.config.c3p0;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.interfaces.connectionpooling.ConnectionPoolSettingsInterface;
import com.kobil.ssms.kernel.logic.interfaces.connectionpooling.ConnectionPoolSettingsInterface.ConnectionPoolMinConfigPurpose;
import com.kobil.ssms.kernel.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.settings.config.MgtDbConnectionPoolConfig;
import com.kobil.ssms.kernel.logic.settings.config.SvcDbConnectionPoolConfig;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class HibernateC3P0ConnectionPoolSettingsTest {
	
	private HibernateC3P0ConnectionPoolSettings testLogic; 
	
	@Before
	public void setup() {

		testLogic = new HibernateC3P0ConnectionPoolSettings();
//		LocalConfigProvider localConfigProvider = mock(LocalConfigProvider.class);
//		logic.configProvider = localConfigProvider;

	}
	
	@Test
	public void test01SetCPPropertyKeys(){
		Map<String, String> loadedMap = testLogic.getCPPropertyKeys();
		assertNotNull(loadedMap);
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.ACQUIRE_INCREMENT));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT));
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.ACQUIRE_RETRY_ATTEMPTS));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.ACQUIRE_RETRY_DELAY));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.CHECKOUT_TIMEOUT));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.IDLE_TEST_PERIOD));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.IDLE_TEST_PERIOD));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.MAX_IDLE_TIME_EXCESS_CONNECTIONS));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.MAX_IDLE_TIME_EXCESS_CONNECTIONS));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.MAX_SIZE));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.MAX_SIZE));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.MAX_STATEMENTS));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.MAX_STATEMENTS));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.MIN_SIZE));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.MIN_SIZE));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.NUM_HELPER_THREADS));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.NUM_HELPER_THREADS));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY));		
		assertTrue(loadedMap.containsKey(ConnectionPoolSettingsInterface.TIMEOUT));
		assertTrue(loadedMap.containsValue(HibernateC3P0ConnectionPoolSettings.TIMEOUT));		
	}
	
	@Test
	public void test02getConnectionPoolFrameworkName(){
		String fwName = testLogic.getConnectionPoolFrameworkName();
		assertNotNull(fwName);
		assertTrue(fwName.equals(HibernateC3P0ConnectionPoolSettings.HBC3P0));
	}
	
	@Test
	public void test03HBC3P0(){
		String testHbc3p0 = HibernateC3P0ConnectionPoolSettings.HBC3P0;
		assertTrue("hibernate.c3p0.".equals(testHbc3p0));
	}

	@Test
	public void test04SetConnectionPoolSettings_IllegalArg(){
		SsmsNodeType testNType = null;
		try{
			testLogic.setConnectionPoolSettings(null, null, testNType);
			fail("test04SetConnectionPoolSettings_IllegalArg failed: IllegalArgumentException expected but was not thrown.");
		} catch (Exception e){
			assertTrue(e instanceof IllegalArgumentException);
			assertEquals(e.getMessage(), "Paramater 'nodeType' may not be null.");
		}
	}
	
	@Test
	public void test05SetConnectionPoolSettingsMgt(){
		SsmsNodeType testNType = SsmsNodeType.MGT;
		Map<String, String> settings = new HashMap<String, String>();
		LocalConfig lc = readTestConfigFromXML();
		assertNotNull(lc);
		DatabaseConfig databaseConf = lc.getDatabase();
		try{
			testLogic.setConnectionPoolSettings(settings, databaseConf, testNType);
		} catch (Exception e) {
			fail("Failed to set connection pool settings for MGT node type: "+e.getMessage());
		}
		assertFalse(settings.isEmpty());
		MgtDbConnectionPoolConfig dbConfig = (MgtDbConnectionPoolConfig) databaseConf.getMgtConPoolConfig();
		assertNotNull(dbConfig);
		
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT).equals(Integer.toString(dbConfig.getAcquireIncrement())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS).equals(Integer.toString(dbConfig.getAcquireRetryAttempts())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY).equals(Integer.toString(dbConfig.getAcquireRetryDelay())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT).equals(Integer.toString(dbConfig.getCheckoutTimeout())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.IDLE_TEST_PERIOD));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.IDLE_TEST_PERIOD).equals(Integer.toString(dbConfig.getDatabasePoolCheckConnectionInterval())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MAX_IDLE_TIME_EXCESS_CONNECTIONS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_IDLE_TIME_EXCESS_CONNECTIONS).equals(Integer.toString(dbConfig.getMaxIdleTimeExcessConnections())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MAX_SIZE));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_SIZE).equals(Integer.toString(dbConfig.getDatabasePoolMaximum())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MAX_STATEMENTS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_STATEMENTS).equals(Integer.toString(dbConfig.getMaxStatements())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MIN_SIZE));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MIN_SIZE).equals(Integer.toString(dbConfig.getDatabasePoolMinimum())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.NUM_HELPER_THREADS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.NUM_HELPER_THREADS).equals(Integer.toString(dbConfig.getNumHelperThreads())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.TIMEOUT));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.TIMEOUT).equals(Integer.toString(dbConfig.getDatabasePoolTimeout())));
	}
	
	@Test
	public void test06SetConnectionPoolSettingsSvc(){
		SsmsNodeType testNType = SsmsNodeType.SVC;
		Map<String, String> settings = new HashMap<String, String>();
		LocalConfig lc = readTestConfigFromXML();
		assertNotNull(lc);
		DatabaseConfig databaseConf = lc.getDatabase();
		try{
			testLogic.setConnectionPoolSettings(settings, databaseConf, testNType);
		} catch (Exception e) {
			fail("Failed to set connection pool settings for SVC node type: "+e.getMessage());
		}
		assertFalse(settings.isEmpty());
		SvcDbConnectionPoolConfig dbConfig = (SvcDbConnectionPoolConfig) databaseConf.getSvcConPoolConfig();
		assertNotNull(dbConfig);
		
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT).equals(Integer.toString(dbConfig.getAcquireIncrement())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS).equals(Integer.toString(dbConfig.getAcquireRetryAttempts())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY).equals(Integer.toString(dbConfig.getAcquireRetryDelay())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT).equals(Integer.toString(dbConfig.getCheckoutTimeout())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.IDLE_TEST_PERIOD));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.IDLE_TEST_PERIOD).equals(Integer.toString(dbConfig.getDatabasePoolCheckConnectionInterval())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MAX_IDLE_TIME_EXCESS_CONNECTIONS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_IDLE_TIME_EXCESS_CONNECTIONS).equals(Integer.toString(dbConfig.getMaxIdleTimeExcessConnections())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MAX_SIZE));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_SIZE).equals(Integer.toString(dbConfig.getDatabasePoolMaximum())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MAX_STATEMENTS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_STATEMENTS).equals(Integer.toString(dbConfig.getMaxStatements())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.MIN_SIZE));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.MIN_SIZE).equals(Integer.toString(dbConfig.getDatabasePoolMinimum())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.NUM_HELPER_THREADS));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.NUM_HELPER_THREADS).equals(Integer.toString(dbConfig.getNumHelperThreads())));
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.TIMEOUT));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.TIMEOUT).equals(Integer.toString(dbConfig.getDatabasePoolTimeout())));
	}
	
	
	@Test
	public void test07SetConnectionPoolSettingTestQueryOracle(){
		Map<String, String> settings = new HashMap<String, String>();
		DatabaseTypes dbType = DatabaseTypes.ORACLE;
		testLogic.setConnectionPoolSettingTestQuery(settings, dbType);
		assertFalse(settings.isEmpty());
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY).equals(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_ORACLE));
	}	

	
	@Test
	public void test08SetConnectionPoolSettingTestQueryOtherDB(){
		Map<String, String> settings = new HashMap<String, String>();
		DatabaseTypes dbType = DatabaseTypes.HSQL;
		testLogic.setConnectionPoolSettingTestQuery(settings, dbType);
		assertFalse(settings.isEmpty());
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY).equals(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_OTHERDB));
		settings.clear();
		dbType = DatabaseTypes.MSSQL;
		testLogic.setConnectionPoolSettingTestQuery(settings, dbType);
		assertFalse(settings.isEmpty());
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY).equals(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_OTHERDB));
		settings.clear();
		dbType = DatabaseTypes.MYSQL;
		testLogic.setConnectionPoolSettingTestQuery(settings, dbType);
		assertFalse(settings.isEmpty());
		assertTrue(settings.containsKey(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY));
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.PREFERRED_TEST_QUERY).equals(ConnectionPoolSettingsInterface.PREFERRED_TEST_QUERY_OTHERDB));
	}
	
	@Test
	public void test09UpdConnectionPoolSettingsSvc(){
		// test preparations and validations
		SsmsNodeType testNType = SsmsNodeType.SVC;
		Map<String, String> settings = new HashMap<String, String>();
		LocalConfig lc = readTestConfigFromXML();
		assertNotNull(lc);
		DatabaseConfig databaseConf = lc.getDatabase();
		try{
			testLogic.setConnectionPoolSettings(settings, databaseConf, testNType);
		} catch (Exception e) {
			fail("Failed to set connection pool settings for SVC node type: "+e.getMessage());
		}
		assertFalse(settings.isEmpty());
		SvcDbConnectionPoolConfig dbConfig = (SvcDbConnectionPoolConfig) databaseConf.getSvcConPoolConfig();
		assertNotNull(dbConfig);
		assertTrue(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT).equals(Integer.toString(dbConfig.getAcquireIncrement())));
		//test section
		int acqIncBeforeUpd = Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT));
		testLogic.updConnectionPoolSettings(settings, HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT, "1");
		int acqIncAfterUpd = Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT));
		assertFalse(acqIncBeforeUpd==acqIncAfterUpd);
		assertTrue(acqIncAfterUpd==1);
	}
	
	
	@Test
	public void test10CreateMinimalConfigurationEMF(){
		// test preparations and validations
		SsmsNodeType testNType = SsmsNodeType.MGT;
		Map<String, String> settings = new HashMap<String, String>();
		LocalConfig lc = readTestConfigFromXML();
		assertNotNull(lc);
		DatabaseConfig databaseConf = lc.getDatabase();
		try{
			testLogic.setConnectionPoolSettings(settings, databaseConf, testNType);
		} catch (Exception e) {
			fail("Failed to set connection pool settings for MGT node type: "+e.getMessage());
		}
		ConnectionPoolMinConfigPurpose purpose = ConnectionPoolMinConfigPurpose.EMF;
		testLogic.createMinimalConfiguration(settings, purpose);
		assertFalse(settings.isEmpty());
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.MIN_SIZE)) == 1);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_SIZE)) == 1);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.NUM_HELPER_THREADS)) == 1);
	}
	
	
	
	@Test
	public void test11CreateMinimalConfigurationCU(){
		// test preparations and validations
		SsmsNodeType testNType = SsmsNodeType.MGT;
		Map<String, String> settings = new HashMap<String, String>();
		LocalConfig lc = readTestConfigFromXML();
		assertNotNull(lc);
		DatabaseConfig databaseConf = lc.getDatabase();
		try{
			testLogic.setConnectionPoolSettings(settings, databaseConf, testNType);
		} catch (Exception e) {
			fail("Failed to set connection pool settings for MGT node type: "+e.getMessage());
		}
		ConnectionPoolMinConfigPurpose purpose = ConnectionPoolMinConfigPurpose.CU;
		testLogic.createMinimalConfiguration(settings, purpose);
		assertFalse(settings.isEmpty());
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.MIN_SIZE)) == 4);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_SIZE)) == 20);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.ACQUIRE_INCREMENT)) == 1);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.IDLE_TEST_PERIOD)) == 600);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT)) == 30000);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.TIMEOUT)) == 3600);
		assertTrue(Integer.valueOf(settings.get(HibernateC3P0ConnectionPoolSettings.MAX_STATEMENTS)) == 10);
	}
	
	private LocalConfig readTestConfigFromXML() {
		try {
			File fConfigXMLFile = new File("testdata/connectionPoolSettings/config_new.xml");
			// read config.xml into local XML object of LocalConfig
			JAXBContext jc = JAXBContext.newInstance(LocalConfig.class);
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			return (LocalConfig) unmarshaller.unmarshal(fConfigXMLFile);
		} catch (JAXBException e) {
			fail("Error reading config file - testdata/connectionPoolSettings/config_new.xml");
		}
		return null;
	}	
}
