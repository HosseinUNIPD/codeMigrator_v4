package com.kobil.ssms.test;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.util.DatabaseUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.RequestScoped;
import javax.enterprise.inject.Disposes;
import javax.enterprise.inject.Produces;
import javax.persistence.EntityManager;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 
 * @author tdesai
 *
 */
@ApplicationScoped
public class EntityManagerPostgreSqlProducer extends EntityManagerProducerTest {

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
			databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.POSTGRESQL);

			String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
					+ "/"
					+ databaseProperties.getProperty(DATABASE_NAME);

			settings.put("hibernate.c3p0.preferredTestQuery","SELECT 1");
			settings.put("hibernate.c3p0.testConnectionOnCheckout","true");

			settings.put("javax.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
			settings.put("javax.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
			settings.put("javax.persistence.jdbc.url", fullDbUrl);

			settings.put("javax.persistence.jdbc.driver", DatabaseTypes.POSTGRESQL.getDriver());
			settings.put("hibernate.dialect", DatabaseTypes.POSTGRESQL.getHibernateDialect());
	
			return settings;
		} catch (IOException e) {
			throw new RuntimeException("Failed to load config file for mysql", e);
		}
	}
	
	@Override
	protected DatabaseTypes getDbType() {
		return DatabaseTypes.POSTGRESQL;
	}
}
