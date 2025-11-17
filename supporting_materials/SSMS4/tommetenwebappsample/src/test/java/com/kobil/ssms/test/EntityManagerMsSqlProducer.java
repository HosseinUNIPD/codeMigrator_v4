package com.kobil.ssms.test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.util.DatabaseUtils;

/**
 * 
 * @author tdesai
 *
 */
@ApplicationScoped
public class EntityManagerMsSqlProducer extends EntityManagerProducerTest {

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
	public com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer produceEMP(){
		return super.produceEMP();
	}

	protected Map<String, String> getSetting(){
		Map<String, String> settings = new HashMap<>();
		
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();

		Properties databaseProperties;
		
		try {
			databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.MSSQL);

			String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
					+ ";databaseName="
					+ databaseProperties.getProperty(DATABASE_NAME);
	
			settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
			settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
			settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
		
			settings.put("hibernate.dialect", DatabaseTypes.MSSQL.getHibernateDialect());
	
			return settings;
		} catch (IOException e) {
			throw new RuntimeException("Failed to load config file for mssql", e);
		}
	}

	@Override
	protected DatabaseTypes getDbType() {
		return DatabaseTypes.MSSQL;
	}
}
