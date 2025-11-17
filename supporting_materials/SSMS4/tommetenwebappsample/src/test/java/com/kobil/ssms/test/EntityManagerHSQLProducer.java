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

import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.util.DatabaseUtils;

/**
 * 
 * @author tdesai
 *
 */
@ApplicationScoped
public class EntityManagerHSQLProducer extends EntityManagerProducerTest {

	private static final String SQLDB_URL = "jdbc:hsqldb:mem:ssms_db_test";
	
	private static final String SQLDB_PASS = "root";
	
	private static final String SQLDB_USER = "root";
	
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
		Properties databaseProperties;
		try {
			databaseProperties = UnitTestUtils.getDatabaseProperties(this.getDbType());

			String dburl = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_URL);
			String dbUsername = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_USER);
			String dbPass = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_PASS);
			//String databaseName = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_NAME);
			
			Map<String, String> settings = new HashMap<>();
			
			settings.put("jakarta.persistence.jdbc.user", StringUtils.isEmpty(dbUsername) ? SQLDB_USER : dbUsername);
			settings.put("jakarta.persistence.jdbc.password", StringUtils.isEmpty(dbPass) ? SQLDB_PASS : dbPass );
			settings.put("jakarta.persistence.jdbc.url",StringUtils.isEmpty(dburl) ? SQLDB_URL: dburl);
			settings.put("hibernate.dialect", "org.hibernate.dialect.HSQLDialect");
			return settings; 
		} catch (IOException e) {
			throw new RuntimeException("Failed to load config file for HSQL", e);
		}
	}
	
	@Override
	protected DatabaseTypes getDbType() {
		return DatabaseTypes.HSQL;
	}
}
