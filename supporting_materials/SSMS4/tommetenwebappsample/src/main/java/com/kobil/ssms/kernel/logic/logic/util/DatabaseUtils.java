package com.kobil.ssms.kernel.logic.logic.util;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.utils.ValidationUtils;

/**
 * 
 * @author Emanuel Galea
 *
 */
public class DatabaseUtils {

	private static final Logger logger = LogManager.getLogger(DatabaseUtils.class);

	public static final String DATABASE_NAME = "database.name";
	public static final String DATABASE_USER = "database.operations.user";
	public static final String DATABASE_PASS = "database.operations.pass";
	public static final String DATABASE_URL = "database.operations.dbUrl";
	public static final String DATABASE_DRIVER = "database.operations.driver";
	public static final String DATABASE_TYPE = "database.operations.dbType";
	static final String DATABASE_CONFIG_MUST_NOT_BE_NULL = "databaseConfig must not be null";

	/**
	 * Used to generate Database URL from given database type.
	 */
	public static String getDatabaseURL(DatabaseConfig databaseConfig) {
		ValidationUtils.validateNotNull(databaseConfig, "DatabaseConfig must not be null");

		if (databaseConfig.getDatabaseType() == null || databaseConfig.getDatabaseType().isEmpty()) {
			throw new IllegalArgumentException("Database type must not be null or empty");
		}

		if (databaseConfig.getIpAddress() == null || databaseConfig.getIpAddress().isEmpty()) {
			throw new IllegalArgumentException("IP address must not be null or empty");
		}

		if (databaseConfig.getDatabaseName() == null || databaseConfig.getDatabaseName().isEmpty()) {
			throw new IllegalArgumentException("Database name must not be null or empty");
		}

		DatabaseTypes dbTypes = null;
		try {
			dbTypes = DatabaseTypes.valueOf(databaseConfig.getDatabaseType().toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Invalid database type: " + databaseConfig.getDatabaseType(), e);
		}

		String additionalParameters = correctAdditionalParameters(dbTypes, databaseConfig.getAdditionalParameters());
		if (additionalParameters.equals(databaseConfig.getAdditionalParameters()) == false) {
			// this will change the content of CU-field "Additional URL parameters" to the corrected value
			databaseConfig.setAdditionalParameters(additionalParameters);
		}

		String dbUrl = null;
		if(databaseConfig.isJdbcURLDirect()) {
			String jdbcURL = databaseConfig.getJdbcURL();
			if (jdbcURL == null || jdbcURL.isEmpty()) {
				throw new IllegalArgumentException("JDBC URL must not be null or empty");
			}
			dbUrl = jdbcURL + additionalParameters;
		} else {
			switch (dbTypes) {
			case MYSQL:
				// jdbc:mysql://localhost:3306/ssms_db?autoReconnect=true&jdbcCompliantTruncation=false
				dbUrl = dbTypes.getProtocol() + "://" + databaseConfig.getIpAddress()
						+ ":" + databaseConfig.getPort() + "/" + databaseConfig.getDatabaseName() + additionalParameters;
				break;
	
			case MSSQL:
				// jdbc:sqlserver://localhost:1433;databaseName=ssms_db
				dbUrl = dbTypes.getProtocol() + "://" + databaseConfig.getIpAddress() + ":" + databaseConfig.getPort()
						+ ";databaseName=" + databaseConfig.getDatabaseName() + additionalParameters;
				break;
			
			case HSQL:
				// https://razorsql.com/docs/help_hsqldb.html: jdbc:hsqldb:hsql://<host>:<port>/enrolments;user=aUserName;password=3xLVz
				dbUrl = dbTypes.getProtocol() + ":" + databaseConfig.getDatabaseName() + additionalParameters;
				break;
	
			case ORACLE:
				// http://www.orafaq.com/wiki/JDBC#Thin_driver
				// We use thin driver with services approach
				// jdbc:oracle:thin:[<user>/<password>]@//<host>[:<port>]/<service>
				// TODO why don't we use '@//' ???
				dbUrl = dbTypes.getProtocol() + ":@" + databaseConfig.getIpAddress()
						+ ":" + databaseConfig.getPort() + "/" + databaseConfig.getDatabaseName() + additionalParameters;
				break;
			case POSTGRESQL:
				// jdbc:postgresql://localhost:5432/ssms_db  (for TLS-secured you have to add: ?ssl=true)
				dbUrl = dbTypes.getProtocol() + "://" + databaseConfig.getIpAddress()
						+ ":" + databaseConfig.getPort() + "/" + databaseConfig.getDatabaseName() + additionalParameters;
				break;
			default:
				throw new IllegalArgumentException("Invalid database type.");
			}
		}	

		logger.info("database url: " + dbUrl);

		return dbUrl;
	}

	/**Ensure that the additional URL parameters start with the expected character. This ensures, that the databaseName (the preceding part in the URL) is correctly terminated.
	 * @param dbType database type (selected in CU)
	 * @param additionalParameters content of the CU-field "Additional URL Parameters"
	 * @return empty string, if additionalParameters was null or empty (after trimming); otherwise: the required prefix-character (due to the databaseType) was added, if missing 
	 */
	private static String correctAdditionalParameters(final DatabaseTypes dbType, String additionalParameters) {
		if (additionalParameters == null) {
			return "";
		}
		
		additionalParameters = additionalParameters.trim();
		if (additionalParameters.isEmpty() == true) {
			return "";
		}

		switch (dbType) {
		case MYSQL:
			// https://docs.oracle.com/javase/tutorial/jdbc/basics/connecting.html
			// jdbc:mysql://[host][,failoverhost...][:port]/[database][?propertyName1][=propertyValue1][&propertyName2][=propertyValue2]...
			if (additionalParameters.startsWith("?") == false) {
				additionalParameters = "?" + additionalParameters;
			}
			break;
		case MSSQL:
			// https://docs.microsoft.com/de-de/sql/connect/jdbc/building-the-connection-url?view=sql-server-2017
			// jdbc:sqlserver://[serverName[\instanceName][:portNumber]][;property=value[;property=value]]
			if (additionalParameters.startsWith(";") == false) {
				additionalParameters = ";" + additionalParameters;
			}
			break;
		case HSQL:
			// https://razorsql.com/docs/help_hsqldb.html
			// jdbc:hsqldb:hsql://<host>:<port>/enrolments;user=aUserName;password=3xLVz
			if (additionalParameters.startsWith(";") == false) {
				additionalParameters = ";" + additionalParameters;
			}
			break;
		case ORACLE:
			// Oracle does not support addition parameter in URL
			// http://www.orafaq.com/wiki/JDBC#Thin_driver
			// We use thin driver with services approach
			// jdbc:oracle:thin:[<user>/<password>]@//<host>[:<port>]/<service>
			additionalParameters = "";
			break;
		case POSTGRESQL:
			// https://jdbc.postgresql.org/documentation/head/connect.html
			// jdbc:postgresql://[host][:port]/[database][?propertyName1][=propertyValue1][&propertyName2][=propertyValue2]...
			if (additionalParameters.startsWith("?") == false) {
				additionalParameters = "?" + additionalParameters;
			}
			break;
		default:
			throw new IllegalArgumentException("Invalid database type.");
		}

		return additionalParameters;
	}

	/**
	 * Used to generate Database URL from given databaseConfig.
	 * 
	 * @param databaseConfig
	 * @return
	 */
	// TODO: duplicated code
	public static String getDatabaseShortURL(DatabaseConfig databaseConfig) {

		String databaseType = databaseConfig.getDatabaseType();
		String ipAddress = databaseConfig.getIpAddress();

		if (databaseType == null || databaseType.isEmpty()) {
			throw new IllegalArgumentException("Database type must not be null or empty");
		}

		if (ipAddress == null || ipAddress.isEmpty()) {
			throw new IllegalArgumentException("IP address must not be null or empty");
		}

		DatabaseTypes  dbTypes = null;
		try {
			dbTypes = DatabaseTypes.valueOf(databaseType);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Invalid database type.", e);
		}

		String dbUrl = null;
		
		if(databaseConfig.isJdbcURLDirect()) {
			if (databaseConfig.getJdbcURL() == null || databaseConfig.getJdbcURL().isEmpty()) {
				throw new IllegalArgumentException("JDBC URL must not be null or empty");
			}
			
			switch (dbTypes) {
			case MYSQL:
			case HSQL:
				dbUrl = databaseConfig.getJdbcURL().substring(0, databaseConfig.getJdbcURL().lastIndexOf("/") + 1)
						+ databaseConfig.getAdditionalParameters();
				break;

			case POSTGRESQL:
				dbUrl = databaseConfig.getJdbcURL().substring(0, databaseConfig.getJdbcURL().lastIndexOf("/") + 1);
				break;
			
			case MSSQL:
				dbUrl = databaseConfig.getJdbcURL().substring(0, databaseConfig.getJdbcURL().indexOf(";databaseName=") + 1);
				break;

			case ORACLE:
				dbUrl = databaseConfig.getJdbcURL();
				break;
			
			default:
				throw new IllegalArgumentException("Invalid database type.");
			}

		} else {

			switch (dbTypes) {
			case MYSQL:
				dbUrl = dbTypes.getProtocol() + "://" + ipAddress + ":" + databaseConfig.getPort() + "/"
						+ databaseConfig.getAdditionalParameters();
				break;

			case POSTGRESQL:
				dbUrl = dbTypes.getProtocol() + "://" + ipAddress + ":" + databaseConfig.getPort() + "/";
				break;
	
			case MSSQL:
				// jdbc:sqlserver://192.168.15.106:1433;databaseName=ssms_db
				dbUrl = dbTypes.getProtocol() + "://" + ipAddress + ":" + databaseConfig.getPort() + ";";
	
				break;
	
			case ORACLE:
				dbUrl = dbTypes.getProtocol() + ":@" + databaseConfig.getIpAddress() + ":" + databaseConfig.getPort() + "/" + databaseConfig.getDatabaseName();
				break;
	
			default:
				throw new IllegalArgumentException("Invalid database type.");
			}
		}	

		String additionalParameters = correctAdditionalParameters(dbTypes, databaseConfig.getAdditionalParameters());
		if (additionalParameters.equals(databaseConfig.getAdditionalParameters()) == false) {
			// this will change the content of CU-field "Additional URL parameters" to the corrected value
			databaseConfig.setAdditionalParameters(additionalParameters);
		}

		dbUrl = dbUrl + additionalParameters;

		logger.info("database URL : " + dbUrl);

		return dbUrl;

	}
	
	/**
	 * @param databaseType
	 * @throws MalformedURLException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 * @throws ClassNotFoundException
	 * @throws SQLException
	 */
	public static ClassLoader registerDatabaseDriver(DatabaseTypes databaseType) throws MalformedURLException,
	InstantiationException, IllegalAccessException, ClassNotFoundException, SQLException {

		ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
		if (databaseType.getDriver() == null) {
			return contextClassLoader;  // nothing to register.  
		} else if(databaseType == DatabaseTypes.ORACLE || databaseType == DatabaseTypes.MSSQL || databaseType == DatabaseTypes.POSTGRESQL) {
			Class.forName(databaseType.getDriver());
			return contextClassLoader;
		}

		URL[] urlArray = determineDbDriversUrls();
		URLClassLoader ucl = new URLClassLoader(urlArray, contextClassLoader);
		Driver driver = (Driver) Class.forName(databaseType.getDriver(), true, ucl).newInstance();
		
		// TODO why is this duplicated ???
		DriverManager.registerDriver(new SSMSDriver(driver));
		DriverManager.registerDriver(driver);
		logger.info("Driver successfully registered: " + driver.getClass().getName() + " v" + driver.getMajorVersion() + "." + driver.getMinorVersion());
		
		try {
			logger.info(String.format("Detected database drivers: '%s'", Collections.list(DriverManager.getDrivers())
					.stream().map(x -> x.getClass().getName() + " v" + x.getMajorVersion() + "." + x.getMinorVersion()).collect(Collectors.joining(", "))));
		} catch (Exception e) {
			logger.info("Detecting list of database drivers failed with " + e.toString());
		}
		return ucl;
	}

	
	private static final URL[] EMPTY_URLS = new URL[] {};
	
	static URL[] determineDbDriversUrls() throws MalformedURLException {
		File dbdriversFile = SettingsProducer.getDbdriversDirectory();
		if (!dbdriversFile.exists() || !dbdriversFile.isDirectory()) {
			return EMPTY_URLS;
		}

		File[] files = dbdriversFile.listFiles();
		if (files == null) {
			return EMPTY_URLS;
		}

		List<URL> urls = new ArrayList<>();
		for (File file : files) {
			// it must be three slashes (///) after jar:file:
			// for windows, we need to add it explicitly.
			String filePath = file.getAbsolutePath();
			if (!filePath.startsWith("/")) {
				filePath = '/' + file.getAbsolutePath();
			}

			URL u = new URL("jar:file://" + filePath + "!/");
			urls.add(u);
		}
		return urls.toArray(new URL[urls.size()]);
	}
	
	public static boolean isSameMgtSvcUser(DatabaseConfig databaseConfig) throws LogicLayerInternalErrorException {

		assert databaseConfig != null : DATABASE_CONFIG_MUST_NOT_BE_NULL;
		
		// Note: MA+JF were unsure, why a comparison of the passwords is done to evaluate, whether MgtUser and SvcUser are different.
		//       This password comparison was left untouched...

		String mgtPassword = databaseConfig.getDecryptedMgtPassword() != null ? databaseConfig.getDecryptedMgtPassword()
				: databaseConfig.getMgtPassword();
		String svcPassword = databaseConfig.getDecryptedSvcPassword() != null ? databaseConfig.getDecryptedSvcPassword()
				: databaseConfig.getSvcPassword();

		if (databaseConfig.getMgtUserName() != null && mgtPassword != null) {
			return databaseConfig.getMgtUserName().equals(databaseConfig.getSvcUserName()) && mgtPassword
					.equals(svcPassword);
		} else {
			return true;
		}
	}
		
	public static boolean isAdminUser(String adminName, String userName) {
		return userName == null || userName.equalsIgnoreCase(adminName);
	}
	
	public static boolean isMgtSvcUserSameAsAdmin(DatabaseConfig databaseConfig) {
		boolean mgtUserIsAdmin = DatabaseUtils.isAdminUser(databaseConfig.getAdminName(), databaseConfig.getMgtUserName());
		boolean svcUserIsAdmin = DatabaseUtils.isAdminUser(databaseConfig.getAdminName(), databaseConfig.getSvcUserName());

		return mgtUserIsAdmin && svcUserIsAdmin;
	}

}
