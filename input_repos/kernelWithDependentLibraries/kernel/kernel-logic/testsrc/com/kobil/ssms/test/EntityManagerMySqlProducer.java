package com.kobil.ssms.test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.RequestScoped;
import javax.enterprise.inject.Disposes;
import javax.enterprise.inject.Produces;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.settings.config.c3p0.HibernateC3P0ConnectionPoolSettings;
import com.kobil.ssms.kernel.logic.util.DatabaseUtils;


/**
 * 
 * @author tdesai
 *
 */
@ApplicationScoped
public class EntityManagerMySqlProducer extends EntityManagerProducerTest {

	@Produces
	@RequestScoped
	public EntityManager produceEntityManager() throws Exception {
		return super.produceEntityManager();
	}
	
	public void disposeEntityManager(@Disposes EntityManager em) {
		super.disposeEntityManager(em);
	}

	@Produces
	@ApplicationScoped
	public com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer produceEMP(){
		return super.produceEMP();
	}

	protected Map<String, String> getSetting() {
		Map<String, String> settings = new HashMap<>();
		
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();

		Properties databaseProperties;

		try {
			databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.MYSQL);

			String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
					+ "/"
					+ databaseProperties.getProperty(DATABASE_NAME);
	
			settings.put(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT, Integer.toString(30000)); // milliseconds
			settings.put(HibernateC3P0ConnectionPoolSettings.TIMEOUT, Integer.toString(600));
			settings.put(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS, Integer.toString(30));
			settings.put(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY, Integer.toString(1000));
			settings.put(HibernateC3P0ConnectionPoolSettings.MIN_SIZE, Integer.toString(1));
			settings.put(HibernateC3P0ConnectionPoolSettings.MAX_SIZE, Integer.toString(15));

			settings.put("javax.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
			settings.put("javax.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
			settings.put("javax.persistence.jdbc.url", fullDbUrl);
	
			settings.put("hibernate.dialect", "org.hibernate.dialect.MySQLInnoDBDialect");
	
			return settings;
		} catch (IOException e) {
			throw new RuntimeException("Failed to load config file for mysql", e);
		}
	}
	
	@Override
	protected DatabaseTypes getDbType() {
		return DatabaseTypes.MYSQL;
	}
}
