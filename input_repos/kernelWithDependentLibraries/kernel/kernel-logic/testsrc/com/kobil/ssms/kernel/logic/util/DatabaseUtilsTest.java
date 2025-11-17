package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.MalformedURLException;
import java.net.URL;

import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * 
 * This class contains test cases for {@link DatabaseUtils}.
 * 
 * @author Markus Alberstadt / Joachim Frank
 *
 */
public class DatabaseUtilsTest {

	private String mgtUserName = "mgt_user";
	private String mgtUserPassword = "123456";
	private String encryptedMgtPassword = "bVsllmVeyTiuSTiVUrmiv5DxMZVV1ALJWS/kWh4JmQc=";
	private String svcUserName = "svc_user";
	private String svcUserPassword = "123456";
	private String encryptedSvcPassword = "tQ5M7tEsMni/mLRBfReGY3qilfvr03iaiHoiomCMzuQ=";
	
	@SuppressWarnings("rawtypes")
	Class[] parameterTypes = new Class[] {DatabaseTypes.class, String.class};

	@BeforeClass
	public static void setup() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void correctAdditionalParameters_ParametersNull() throws Exception {
		String additionalParameters = null;

		Object[] objs = new Object[] {DatabaseTypes.MYSQL, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
			
		assertEquals("wrong return value", out, "");
	}

	@Test
	public void correctAdditionalParameters_ParametersEmpty() throws Exception {
		String additionalParameters = "";

		Object[] objs = new Object[] {DatabaseTypes.MYSQL, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, "");
	}

	@Test
	public void correctAdditionalParameters_ParametersBlank() throws Exception {
	
		String additionalParameters = " ";
		Object[] objs = new Object[] {DatabaseTypes.MYSQL, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, "");
	}

	@Test
	public void correctAdditionalParameters_MySqlWithoutQuestionMark() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "param1=value1&param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, "?param1=value1&param2=value2");
	}

	@Test
	public void correctAdditionalParameters_MySqlWithQuestionMark() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "?param1=value1&param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, "?param1=value1&param2=value2");
	}

	@Test
	public void correctAdditionalParameters_MsSqlWithoutSemicolon() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MSSQL;
		String additionalParameters = "param1=value1;param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, ";param1=value1;param2=value2");
	}

	@Test
	public void correctAdditionalParameters_MsSqlWithSemicolon() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MSSQL;
		String additionalParameters = ";param1=value1;param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, ";param1=value1;param2=value2");
	}





	@Test
	public void correctAdditionalParameters_HsqlWithoutSemicolon() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.HSQL;
		String additionalParameters = "param1=value1;param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, ";param1=value1;param2=value2");
	}

	@Test
	public void correctAdditionalParameters_HsqlWithSemicolon() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.HSQL;
		String additionalParameters = ";param1=value1;param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, ";param1=value1;param2=value2");
	}

	@Test
	public void correctAdditionalParameters_OracleWithoutSemicolon() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.ORACLE;
		String additionalParameters = "param1=value1;param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, "");
	}

	@Test
	public void correctAdditionalParameters_OracleWithSemicolon() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.ORACLE;
		String additionalParameters = ";param1=value1;param2=value2";

		Object[] objs = new Object[] {databaseType, additionalParameters};
		String out = (String) ReflectionUtils.invokeStaticMethod(DatabaseUtils.class, "correctAdditionalParameters", objs, parameterTypes);
		assertEquals("wrong return value", out, "");
	}

	@Test
	public void getDatabaseURL_DatabaseConfigIsNull() {
		try {
			DatabaseUtils.getDatabaseURL(null);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "DatabaseConfig must not be null", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DatabaseTypeIsNull() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(null);
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Database type must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DatabaseTypeIsEmpty() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType("");
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Database type must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_IpAddressIsNull() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType("DatabaseType");
		databaseConfig.setIpAddress(null);
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "IP address must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_IpAddressIsEmpty() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType("DatabaseType");
		databaseConfig.setIpAddress("");
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "IP address must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DatabaseNameIsNull() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType("DatabaseType");
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName(null);
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Database name must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DatabaseNameIsEmpty() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType("DatabaseType");
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("");
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Database name must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DatabaseTypeUnknown() {
		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType("unknown");
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Invalid database type: unknown", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DirectUrl_IsNull() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "param1=value1&param2=value2";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		databaseConfig.setJdbcURLDirect(true);
		databaseConfig.setJdbcURL(null);
		
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "JDBC URL must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_DirectUrl_IsEmpty() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "param1=value1&param2=value2";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		databaseConfig.setJdbcURLDirect(true);
		databaseConfig.setJdbcURL("");
		
		try {
			DatabaseUtils.getDatabaseURL(databaseConfig);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "JDBC URL must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getDatabaseURL_MySql_ParameterGetsCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "param1=value1&param2=value2";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:mysql://IpAddress:3306/DatabaseName?param1=value1&param2=value2", dbUrl);
		assertEquals("wrong AdditionalParameters", "?param1=value1&param2=value2", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_MySql_ParameterGetsNotCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "?param1=value1&param2=value2";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:mysql://IpAddress:3306/DatabaseName?param1=value1&param2=value2", dbUrl);
		assertEquals("wrong AdditionalParameters", "?param1=value1&param2=value2", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_MySql_DirectUrl() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MYSQL;
		String additionalParameters = "param1=value1&param2=value2";
		String jdbcDirectUrl = "jdbcDirectUrl";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		databaseConfig.setJdbcURLDirect(true);
		databaseConfig.setJdbcURL(jdbcDirectUrl);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", jdbcDirectUrl + "?param1=value1&param2=value2", dbUrl);
		assertEquals("wrong AdditionalParameters", "?param1=value1&param2=value2", databaseConfig.getAdditionalParameters()); // parameter got corrected
	}

	@Test
	public void getDatabaseURL_MsSql_ParameterGetsCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MSSQL;
		String additionalParameters = "param1=value1";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:sqlserver://IpAddress:3306;databaseName=DatabaseName;param1=value1", dbUrl);
		assertEquals("wrong AdditionalParameters", ";param1=value1", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_MsSql_ParameterGetsNotCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MSSQL;
		String additionalParameters = ";param1=value1";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:sqlserver://IpAddress:3306;databaseName=DatabaseName;param1=value1", dbUrl);
		assertEquals("wrong AdditionalParameters", ";param1=value1", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_MsSql_DirectUrl() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.MSSQL;
		String additionalParameters = "param1=value1;param2=value2";
		String jdbcDirectUrl = "jdbcDirectUrl";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		databaseConfig.setJdbcURLDirect(true);
		databaseConfig.setJdbcURL(jdbcDirectUrl);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", jdbcDirectUrl + ";param1=value1;param2=value2", dbUrl);
		assertEquals("wrong AdditionalParameters", ";param1=value1;param2=value2", databaseConfig.getAdditionalParameters()); // parameter got corrected
	}



	/**Oracle does not support additional URL parameters
	 * @throws Exception
	 */
	@Test
	public void getDatabaseURL_Oracle_ParameterGetsCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.ORACLE;
		String additionalParameters = "param1=value1";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:oracle:thin:@IpAddress:3306/DatabaseName", dbUrl);
		assertEquals("wrong AdditionalParameters", "", databaseConfig.getAdditionalParameters());
	}

	/**Oracle doesnot support additional URL parameters
	 * @throws Exception
	 */
	@Test
	public void getDatabaseURL_Oracle_ParameterGetsNotCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.ORACLE;
		String additionalParameters = ";param1=value1";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:oracle:thin:@IpAddress:3306/DatabaseName", dbUrl);
		assertEquals("wrong AdditionalParameters", "", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_Oracle_DirectUrl() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.ORACLE;
		String additionalParameters = "param1=value1;param2=value2";
		String jdbcDirectUrl = "jdbcDirectUrl";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		databaseConfig.setJdbcURLDirect(true);
		databaseConfig.setJdbcURL(jdbcDirectUrl);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", jdbcDirectUrl + "", dbUrl);
		assertEquals("wrong AdditionalParameters", "", databaseConfig.getAdditionalParameters()); // parameter got corrected
	}

	@Test
	public void getDatabaseURL_HSql_ParameterGetsCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.HSQL;
		String additionalParameters = "param1=value1";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:hsqldb:mem:DatabaseName;param1=value1", dbUrl);
		assertEquals("wrong AdditionalParameters", ";param1=value1", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_HSql_ParameterGetsNotCorrected() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.HSQL;
		String additionalParameters = ";param1=value1";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", "jdbc:hsqldb:mem:DatabaseName;param1=value1", dbUrl);
		assertEquals("wrong AdditionalParameters", ";param1=value1", databaseConfig.getAdditionalParameters());
	}

	@Test
	public void getDatabaseURL_HSql_DirectUrl() throws Exception {
		DatabaseTypes databaseType = DatabaseTypes.HSQL;
		String additionalParameters = "param1=value1;param2=value2";
		String jdbcDirectUrl = "jdbcDirectUrl";

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setDatabaseType(databaseType.name());
		databaseConfig.setIpAddress("IpAddress");
		databaseConfig.setDatabaseName("DatabaseName");
		databaseConfig.setAdditionalParameters(additionalParameters);
		databaseConfig.setJdbcURLDirect(true);
		databaseConfig.setJdbcURL(jdbcDirectUrl);
		
		String dbUrl = DatabaseUtils.getDatabaseURL(databaseConfig);
		assertEquals("wrong url", jdbcDirectUrl + ";param1=value1;param2=value2", dbUrl);
		assertEquals("wrong AdditionalParameters", ";param1=value1;param2=value2", databaseConfig.getAdditionalParameters()); // parameter got corrected
	}

	@Test
	public void isSameMgtSvcUser_databaseConfigNull() throws LogicLayerInternalErrorException {

		try {
			DatabaseUtils.isSameMgtSvcUser(null);
			fail("Exception expected.");
		} catch (AssertionError e) {
			assertEquals(DatabaseUtils.DATABASE_CONFIG_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void isSameMgtSvcUser_differentUsers_sameClearTextPasswords() throws LogicLayerInternalErrorException {

		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, mgtUserPassword, null, svcUserName,
				svcUserPassword, null);
		assertFalse(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_differentUsers_sameEncryptedPasswords() throws LogicLayerInternalErrorException {

		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, null, encryptedMgtPassword, svcUserName, null,
				encryptedMgtPassword);
		assertFalse(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_differentUsers_differentClearTextPasswords() throws LogicLayerInternalErrorException {

		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, mgtUserPassword, null, svcUserName,
				"otherpassword", null);
		assertFalse(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_differentUsers_differentEncryptedPasswords() throws LogicLayerInternalErrorException {

		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, null, encryptedMgtPassword, svcUserName, null,
				encryptedSvcPassword);
		assertFalse(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_sameUsers_differentClearTextPasswords() throws LogicLayerInternalErrorException {
		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, mgtUserPassword, null, mgtUserName,
				"WrongPassword", null);
		assertFalse(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_sameUsers_differentEncryptedPasswords() throws LogicLayerInternalErrorException {
		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, null, encryptedMgtPassword, mgtUserName, null,
				"eddm0uqREMYHlWanXeLYaZFcKUkbamphkeO8a6QeHM4=");
		assertFalse(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_sameUsers_sameClearTextPasswords() throws LogicLayerInternalErrorException {

		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, mgtUserPassword, null, mgtUserName,
				mgtUserPassword, null);
		assertTrue(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void isSameMgtSvcUser_sameUsers_sameEncryptedPasswords() throws LogicLayerInternalErrorException {

		DatabaseConfig databaseConfig = createDatabaseConfig(mgtUserName, null, encryptedMgtPassword, mgtUserName, null,
				encryptedMgtPassword);
		assertTrue(DatabaseUtils.isSameMgtSvcUser(databaseConfig));
	}

	@Test
	public void determinDbDriversUrl_onlyMysqlLoaded() throws MalformedURLException {
		URL[] urls = DatabaseUtils.determineDbDriversUrls();
		assertEquals("There should be exactly one URL", 1, urls.length);
		// We get a URL in the form
		// jar:file:///C:\Workspaces\Mars\Trunk\Kobil_FS_SSMS\kernel\kernel-logic\..\..\ssms\testdata\config\dbdrivers\mysql.jar!/
		// Best we can do at the moment is, to cut out the "mysql.jar" part for testing.
		String url = urls[0].toString();
		assertEquals("Expected different URL", "mysql.jar", url.substring(url.length() - 11, url.length() - 2));
	}

	private static DatabaseConfig createDatabaseConfig(String mgtUserName, String mgtUserPassword,
			String encryptedMgtPassword, String svcUserName, String svcUserPassword, String encryptedSvcPassword) {

		DatabaseConfig databaseConfig = new DatabaseConfig();
		databaseConfig.setMgtUserName(mgtUserName);
		databaseConfig.setMgtPassword(mgtUserPassword);
		databaseConfig.setEncryptedMgtPassword(encryptedMgtPassword);
		databaseConfig.setSvcUserName(svcUserName);
		databaseConfig.setSvcPassword(svcUserPassword);
		databaseConfig.setEncryptedSvcPassword(encryptedSvcPassword);
		return databaseConfig;
	}

}
