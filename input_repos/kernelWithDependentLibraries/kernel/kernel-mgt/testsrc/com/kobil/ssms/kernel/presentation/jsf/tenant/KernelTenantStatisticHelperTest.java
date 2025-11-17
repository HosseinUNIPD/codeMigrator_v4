package com.kobil.ssms.kernel.presentation.jsf.tenant;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import org.apache.log4j.Logger;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.util.SSMSDriver;
import com.kobil.ssms.test.UnitTestUtils;

public class KernelTenantStatisticHelperTest {
	
	private final static Logger logger = Logger.getLogger(KernelTenantStatisticHelperTest.class);
	
	public EntityManager getEntityManager() {
		
		File dbdriversFile = null;
		
		try {
			logger.debug("Start Entity Manager Test");
			UnitTestUtils.setSSMSInstallIfnotSet();
			
			dbdriversFile = new File(System.getProperty("SSMS_INSTALL") + "/dbdrivers");
			
			logger.debug("dbdriver file path" + dbdriversFile);
			
			List<URL> urls = new ArrayList<URL>();
			
			logger.debug("dbdriver filepath" + dbdriversFile);
			
			if(dbdriversFile.exists() && dbdriversFile.isDirectory()) {
				
				File[] files = dbdriversFile.listFiles();
				
				for(File file : files) {
					logger.debug("dbdriver jar file path :: " + file.getAbsolutePath());
					URL u = new URL("jar:file:/" + file.getAbsolutePath() +"!/");
					urls.add(u);
				}
			} else {
				fail("dbdrivers folder does not exist at SSMS_Home directory: " + dbdriversFile.getAbsolutePath());
			}
			
			URL[] urlArray = urls.toArray(new URL[urls.size()]);
			
			String classname = "com.mysql.jdbc.Driver";
			URLClassLoader ucl = new URLClassLoader(urlArray);
			Driver driver = (Driver)Class.forName(classname, true, ucl).newInstance();
			DriverManager.registerDriver(new SSMSDriver(driver));
			//Thread.currentThread().setContextClassLoader(ucl);
		} catch (MalformedURLException e) {
			throw new RuntimeException(e);
		} catch (InstantiationException e) {
			throw new RuntimeException(e);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		
		
		Map<String, String> settings = new HashMap<String, String>();
		
		settings.put("javax.persistence.jdbc.user", "root");
		settings.put("javax.persistence.jdbc.password", "root");
//		settings.put("javax.persistence.jdbc.driver", "com.mysql.jdbc.Driver");
		settings.put("javax.persistence.jdbc.url", "jdbc:mysql://127.0.0.1:3306/ssms_db");
		settings.put("hibernate.dialect", "org.hibernate.dialect.MySQLInnoDBDialect");
		settings.put("javax.persistence.lock.timeout", "1000");
		settings.put("hibernate.show.sql", "true");
		
		
		/**
		 * ehCache specific 
		 */
		settings.put("hibernate.cache.region.factory_class", "org.hibernate.cache.ehcache.EhCacheRegionFactory");
		settings.put("hibernate.cache.use_second_level_cache", "false");
		settings.put("format_sql", "false");
		settings.put("hibernate.cache.use_query_cache", "false");
		settings.put("hibernate.cache.region_prefix", "");
		
		
		EntityManagerFactory emf = Persistence.createEntityManagerFactory("ssms_kernel", settings);
		assertNotNull(emf);
		
		EntityManager em = emf.createEntityManager();
		assertNotNull(em);
		
		return em;
	}
	
	@Test
	public void testGetCertCountQuery() {
		EntityManager entityManager = getEntityManager();
		KernelTenantStatisticHelper kernelTenantStatisticHelper
			= new KernelTenantStatisticHelper();
		kernelTenantStatisticHelper.entityManager = entityManager;
		//kernelTenantStatisticHelper.localeBean = new LocaleBean();
		//kernelTenantStatisticHelper.getCertCountQuery("MASTER");
		//kernelTenantStatisticHelper.getCertCountQuery(null);
	}

}