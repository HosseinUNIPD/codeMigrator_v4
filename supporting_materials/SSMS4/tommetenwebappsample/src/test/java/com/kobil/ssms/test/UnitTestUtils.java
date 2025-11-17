package com.kobil.ssms.test;


import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.cert.CertificateException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.KeyStoreCreator;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.X509CertificateCreator;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.logic.util.*;
import com.kobil.ssms.kernel.logic.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.DatabaseUtils;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.logic.util.PropertiesUtils;
import com.kobil.ssms.kernel.logic.logic.util.SQLHelper;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.ssms.test.db.AbstractDBCreator;
import com.kobil.utils.ReflectionUtils;

import iaik.asn1.CodingException;
import iaik.asn1.structures.AlgorithmID;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;
import iaik.security.provider.IAIK;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;
import iaik.x509.X509Extensions;
import iaik.x509.extensions.AuthorityKeyIdentifier;
import iaik.x509.extensions.BasicConstraints;
import iaik.x509.extensions.KeyUsage;
import iaik.x509.extensions.SubjectKeyIdentifier;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Christian Valentin / FlexSecure GmbH
 * 
 */
public class UnitTestUtils {

	private static final Logger logger = LogManager.getLogger(UnitTestUtils.class);

	private static final int MAX_SIZE = 1024 * 1024; // 1 MB
	
	private static final IAIK IAIK_PROVIDER = IAIK.getInstance();

	public static void setSSMSHomeIfnotSet() {
		if (System.getProperty("SSMS_HOME") == null) {
			File ssmsHome = new File("../ssms/testdata/config/");
			if (!ssmsHome.exists()) {
				ssmsHome = new File("../../ssms/testdata/config/");
			}
			System.setProperty("SSMS_HOME", ssmsHome.getAbsolutePath());
		}
	}
	
	public static void setSSMSInstallIfnotSet() {
		if (System.getProperty("SSMS_INSTALL") == null) {
			File ssmsInstall = new File("../ssms/testdata/");
			if (!ssmsInstall.exists()) {
				ssmsInstall = new File("../../ssms/testdata/");
			}
			System.setProperty("SSMS_INSTALL", ssmsInstall.getAbsolutePath());
		}
	}
	
	public static void ensureIaikIsInstalled() {
		
		if (Security.getProvider(IAIK_PROVIDER.getName()) == null) {
			Security.insertProviderAt(IAIK_PROVIDER, 2);
		}
	}
	
	/**
	 * 
	 * @param outPath
	 *            , defines the path where the file shall be written to, must
	 *            not be null
	 * @param fileName
	 *            , defines the file name, must not be null
	 * @param binaryData
	 *            , data to be written, must not be null
	 * @throws IOException
	 */
	public static void writeBinaryToFile(File file, byte[] binaryData) throws IOException {
		assert (binaryData != null);
		FileOutputStream fos = null;
		try {
			fos = new FileOutputStream(file);
			fos.write(binaryData);
			fos.flush();
		} finally {
			StreamUtils.close(fos);
		}
	}

	/**
	 * read file contents into byte array
	 * 
	 * @param inputFile
	 *            file that is up to {@link UnitTestUtils#MAX_SIZE} big
	 * @return
	 * @throws IOException
	 */
	public static byte[] readBinaryFromFile(File inputFile) throws IOException {
		assert (inputFile != null);
		if (inputFile.length() > UnitTestUtils.MAX_SIZE) {
			throw new RuntimeException("this method handles only files up to " + UnitTestUtils.MAX_SIZE + " bytes");
		}
		FileInputStream fis = null;
		DataInputStream dis = null;
		byte[] result = new byte[(int) inputFile.length()];
		try {
			fis = new FileInputStream(inputFile);
			dis = new DataInputStream(fis);
			dis.readFully(result);
		} finally {
			StreamUtils.close(dis);
			StreamUtils.close(fis);
		}
		return result;
	}

	/**
	 * return extension of a filename (without dot), if the file has no
	 * extension, the empty string is returned
	 * 
	 * @param file
	 * @return
	 */
	public static String getSuffix(File file) {
		String filename = file.getName();
		int dotPos = filename.lastIndexOf('.');
		if (dotPos == -1) {
			return "";
		}
		return filename.substring(dotPos + 1);
	}

	public static String readFileIntoString(File file) throws IOException {

		assert (file != null);

		StringBuilder contents = new StringBuilder();
		BufferedReader reader = null;

		try {
			reader = new BufferedReader(new FileReader(file));
			String text = null;

			while ((text = reader.readLine()) != null) {
				contents.append(text).append(System.getProperty("line.separator"));
			}
			return contents.toString();
		} catch (IOException e) {
			throw (e);
		} finally {
			StreamUtils.close(reader);
		}
	}

	/**
	 * 
	 * @param p12File
	 * @return
	 * @throws IOException
	 * @throws PKCSParsingException
	 */
	public static PKCS12 loadPKCS12FromFile(File p12File) throws IOException, PKCSParsingException {
		FileInputStream is = null;
		try {
			is = new FileInputStream(p12File);
			return new PKCS12(is);
		} finally {
			StreamUtils.close(is);
		}
	}

	/**
	 * create temporary directory
	 * 
	 * @return
	 * @throws IOException
	 */
	public static File createTempDirectory(String id) throws IOException {
		String prefix = id == null ? "" : "-" + id;

		File tempDir = null;
		while ((tempDir == null) || (tempDir.exists())) {
			tempDir = new File(System.getProperty("java.io.tmpdir"), "ssms-tmp" + prefix + System.nanoTime());
		}
		if (!tempDir.mkdir()) {
			throw new IOException("could not create " + tempDir.getAbsolutePath());
		}
		tempDir.deleteOnExit();
		return tempDir;
	}

	public static File createTempDirectory() throws IOException {
		return createTempDirectory(null);
	}

	private static void deleteDirectory(File path) {
		if (path.exists()) {
			File[] files = path.listFiles();
			for (File file : files) {
				if (file.isDirectory()) {
					deleteDirectory(file);
				} else {
					file.delete();
				}
			}
		}
		path.delete();
	}

	public static void cleanTempDirectories(final String id) {
		File tempBaseDir = new File(System.getProperty("java.io.tmpdir"));
		File[] tempBaseDirContents = tempBaseDir.listFiles(new FileFilter() {

			@Override
			public boolean accept(File pathname) {
				return pathname.isDirectory() && pathname.getName().startsWith("ssms-tmp-" + id);
			}
		});
		for (File ssmsTmpDir : tempBaseDirContents) {
			deleteDirectory(ssmsTmpDir);
		}
	}

	/**
	 * 
	 * @param p8Path
	 * @return
	 * @throws InvalidKeyException
	 * @throws IOException
	 */
	public static EncryptedPrivateKeyInfo loadPKCS8FromFile(File p8Path) throws InvalidKeyException, IOException {
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(p8Path);
			return new EncryptedPrivateKeyInfo(fis);
		} finally {
			StreamUtils.close(fis);
		}
	}

	public static CVCertificate loadCVCertificateFromFile(File cvCertPath) throws IOException, CodingException {
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(cvCertPath);
			return new CVCertificate(fis);
		} finally {
			StreamUtils.close(fis);
		}
	}

	private static KeyStore createTrustStore(X509Certificate rootCert, X509Certificate caCert)
			throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException,
			IOException {

		KeyStore ks = KeyStore.getInstance("JCEKS", "SunJCE");
		ks.load(null);
		ks.setCertificateEntry("root", rootCert);
		ks.setCertificateEntry("ca", caCert);
		return ks;
	}

	/**
	 * 
	 * @throws CertificateException
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws NoSuchProviderException
	 * @deprecated has hardcoded paths
	 */
	@Deprecated
	public static void testTrustStoreCreation() throws CertificateException, FileNotFoundException, IOException,
			KeyStoreException, NoSuchAlgorithmException, NoSuchProviderException {

		X509Certificate rootCertificate = new X509Certificate(new FileInputStream(
				"../ssms-dist/testdata/init/test-ssms-root-ca.crt"));
		X509Certificate caCertificate = new X509Certificate(new FileInputStream(
				"../ssms-dist/testdata/init/test-ssms-ca.crt"));

		createTrustStore(rootCertificate, caCertificate).store(new FileOutputStream("c:/temp/ssms-cas.jks"),
				"123456".toCharArray());
	}

	@Deprecated
	public void testCACertificateTransformation() throws CertificateException, IOException,
			X509ExtensionException, NoSuchAlgorithmException, CodingException, InvalidKeyException, PKCSException {

		AlgorithmID sigAlg = new AlgorithmID("1.2.840.113549.1.1.5", "sha1WithRSAEncryption", "SHA/RSA");

		X509Extensions extensions = new X509Extensions();

		X509Certificate oldCACert = new X509Certificate(new FileInputStream("../ssms-dist/testdata/init/ssl-ca.crt"));

		X509Certificate rootCert = new X509Certificate(new FileInputStream(
				"../ssms-dist/testdata/init/test-ssms-root.crt"));

		extensions.addExtension(new SubjectKeyIdentifier(oldCACert.getPublicKey()));
		extensions.addExtension(new AuthorityKeyIdentifier(new SubjectKeyIdentifier(rootCert.getPublicKey()).get()));

		BasicConstraints bc = new BasicConstraints(true, 1);
		bc.setCritical(true);
		extensions.addExtension(bc);

		KeyUsage ku = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign);
		ku.setCritical(true);
		extensions.addExtension(ku);

		PKCS12 signerP12 = new PKCS12(new FileInputStream("testdata/init/test-ssms-root.p12"));

		PrivateKey signerKey = PKIUtils.extractPrivateKeyFromP12(signerP12, "123456");

		X509Certificate newCACert = X509CertificateCreator.createCertificate(new Name(oldCACert
				.getSubjectX500Principal().getEncoded()), new Name(rootCert.getSubjectX500Principal().getEncoded()),
				oldCACert.getSerialNumber(), oldCACert.getPublicKey(), extensions, sigAlg, signerKey, oldCACert
						.getNotBefore(), oldCACert.getNotAfter());

		PKCS12 oldCAP12 = UnitTestUtils.loadPKCS12FromFile(new File("testdata/init/test-ssms-ca.p12"));
		PrivateKey caPrivKey = PKIUtils.extractPrivateKeyFromP12(oldCAP12, "123456");
		PKCS12 newCAP12 = KeyStoreCreator.createPKCS12(caPrivKey, newCACert, "123456");
		newCAP12.writeTo(new FileOutputStream("c:/temp/newCa.p12"));
	}

	public static Properties getDatabaseProperties(final DatabaseTypes dbType) throws IOException {
		setSSMSHomeIfnotSet();
		return PropertiesUtils.loadProp(getDatabaseConfigFile(dbType));
	}
	
	public static String loadValue(Properties prop, String key) {
		String temp = prop.getProperty(key);
		if (temp == null || temp.isEmpty()) {
			throw new RuntimeException("database properties error - " + key + " is undefined");
		}
		return temp;
	}

	private static File getDatabaseConfigFile(DatabaseTypes dbType) {
		File configFile;
		if ((System.getenv("HUDSON_URL") != null) || (System.getenv("JENKINS_URL") != null)) {
			// running in hudson
			configFile = new File(SettingsProducer.getSsmsHome(), "jenkins-" + dbType.name().toLowerCase()
					+ "-ssms-config.properties");
		} else {
			configFile = new File(SettingsProducer.getSsmsHome(), "junit-" + dbType.name().toLowerCase()
					+ "-ssms-config.properties");
		}
		logger.debug("loading database configuration from " + configFile.getAbsolutePath());
		return configFile;
	}

	/**
	 * create database table for given database type and for given modules.
	 * 
	 * @param dbmstype type of database. Either sql, mssql or hsql. default is hsql
	 * @param modules List of module name that need to be
	 * @param useCreativeIterative If true, an experimental dependency handling is used
	 * @throws Exception
	 */
	public static void createDatabaseTable(final DatabaseTypes dbType, String moduleName)
			throws Exception {
		
		setSSMSHomeIfnotSet();
		setSSMSInstallIfnotSet();

		Properties databaseProperties = getDatabaseProperties(dbType);

		String dburl = loadValue(databaseProperties, DatabaseUtils.DATABASE_URL);
		String dbUsername = loadValue(databaseProperties, DatabaseUtils.DATABASE_USER);
		String dbPass = loadValue(databaseProperties, DatabaseUtils.DATABASE_PASS);
		String databaseName = loadValue(databaseProperties, DatabaseUtils.DATABASE_NAME);

		switch (dbType) {
		case MYSQL:
			try{
				DatabaseUtils.registerDatabaseDriver(dbType);
			} catch (Exception e) {
				throw new Exception("Cannot register database driver", e);
			}
			
			// create Mysql Database
			if (recreateMysqlDatabase(dburl, dbUsername, dbPass, databaseName)) {

				// change database URL to select already created database
				dburl = dburl + "/" + databaseName;

			} else {
				throw new RuntimeException("Exception during creating database.");
			}

			break;

		case MSSQL:
			try{
				DatabaseUtils.registerDatabaseDriver(dbType);
			} catch (Exception e) {
				throw new Exception("Cannot register database driver", e);
			}

			// create Mssql Database
			if (recreateMssqlDatabase(dburl, dbUsername, dbPass, databaseName)) {

				// change database URL to select already created database
				dburl = dburl + ";databaseName=" + databaseName;

			} else {
				throw new RuntimeException("Exception during creating database.");
			}
			break;
			
		case ORACLE:
			try{
				DatabaseUtils.registerDatabaseDriver(dbType);
			} catch (Exception e) {
				throw new Exception("Cannot register database driver", e);
			}
			
			dburl = dburl + "/" + databaseName;
			
			break;
		case POSTGRESQL:
			try{
				EntityManagerProducer emp = CDIUtils.getReference(EntityManagerProducer.class);
				emp.setDbtype(dbType);
				DatabaseUtils.registerDatabaseDriver(dbType);
			} catch (Exception e) {
				throw new Exception("Cannot register database driver", e);
			}

			// create PostgreSQL Database
			if (recreatePostgreSqlDatabase(dburl + "/", dbUsername, dbPass, databaseName)) {

				// change database URL to select already created database
				dburl = dburl + "/" + databaseName;

			} else {
				throw new RuntimeException("Exception during creating database.");
			}

			break;

		case HSQL:
			// For HSQLDb database is automatically created. So we don't need to
			// create it manually.
			// no special dbdriver is used
			break;

		default:
			throw new RuntimeException("Invalid database type specified.");
		}

		Connection con = null;
		try {
			con = DriverManager.getConnection(dburl, dbUsername, dbPass);

			AbstractDBCreator dbCreator = AbstractDBCreator.retrieveInstance(moduleName);
			dbCreator.createIterative(dbType, con);

		} catch (InstantiationException e) {
			throw new RuntimeException(e);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		} catch (Throwable t) {
			t.printStackTrace();
			throw new RuntimeException(t);
		} finally {
			SQLHelper.close(con);
		}
	}

	public static boolean recreateDatabase(Properties prop, DatabaseTypes dbType) throws SQLException {

		if (prop == null) {
			throw new IllegalArgumentException("Propertie, containing databace connection informations, is not set.");
		}

		if (dbType == null) {
			throw new IllegalArgumentException("Database type, is not set.");
		}

		String dburl = prop.getProperty(DatabaseUtils.DATABASE_URL);
		if (dburl == null || dburl.trim().isEmpty()) {
			throw new IllegalArgumentException("Database url is null or empty.");
		}

		String dbUsername = prop.getProperty(DatabaseUtils.DATABASE_USER);
		if (dbUsername == null || dbUsername.trim().isEmpty()) {
			throw new IllegalArgumentException("Database user is null or empty.");
		}

		String dbPass = prop.getProperty(DatabaseUtils.DATABASE_PASS);
		if (dbPass == null || dbPass.trim().isEmpty()) {
			throw new IllegalArgumentException("Database password is null or empty.");
		}

		String databaseName = prop.getProperty(DatabaseUtils.DATABASE_NAME);
		if (databaseName == null || databaseName.trim().isEmpty()) {
			throw new IllegalArgumentException("Database name is null or empty.");
		}

		switch (dbType) {
		case MYSQL:
			return recreateMysqlDatabase(dburl, dbUsername, dbPass, databaseName);

		case MSSQL:
			return recreateMssqlDatabase(dburl, dbUsername, dbPass, databaseName);
		default:
			break;
		}

		throw new IllegalArgumentException("Unknown dbType: " + dbType);
	}

	private static boolean recreateMysqlDatabase(String dburl, String dbUsername, String dbPass, String databaseName)
			throws SQLException {
		Connection con = null;
		Statement stmt = null;
		try {
			System.out.println("dbUrl: " + dburl + ", dbUsername=" + dbUsername + ", dbPass " + dbPass);
			con = DriverManager.getConnection(dburl, dbUsername, dbPass);
			stmt = con.createStatement();
			stmt.execute("DROP DATABASE IF EXISTS `" + databaseName + "`");
			stmt.execute("FLUSH TABLES");
			stmt.execute("CREATE DATABASE `" + databaseName + "`");
			stmt.execute("FLUSH PRIVILEGES");
			return true;
		} catch (SQLException e) {
			logger.error("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
			throw new SQLException("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
		} finally {
			SQLHelper.close(stmt);
			SQLHelper.close(con);
		}
	}

	private static boolean recreatePostgreSqlDatabase(String dburl, String dbUsername, String dbPass, String databaseName)
			throws SQLException {
		Connection con = null;
		Statement stmt = null;
		try {
			System.out.println("dbUrl: " + dburl + ", dbUsername=" + dbUsername + ", dbPass " + dbPass);
			con = DriverManager.getConnection(dburl, dbUsername, dbPass);
			stmt = con.createStatement();
			stmt.execute("DROP DATABASE IF EXISTS \"" + databaseName + "\" WITH (FORCE)");
			stmt.execute("CREATE DATABASE \"" + databaseName + "\"");
			return true;
		} catch (SQLException e) {
			logger.error("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
			throw new SQLException("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
		} finally {
			SQLHelper.close(stmt);
			SQLHelper.close(con);
		}
	}

	private static boolean recreateMssqlDatabase(String dburl, String dbUsername, String dbPass, String databaseName)
			throws SQLException {

		Connection con = null;
		Statement stmt = null;
		try {
			con = DriverManager.getConnection(dburl, dbUsername, dbPass);
			stmt = con.createStatement();
			stmt.execute("IF db_id('" + databaseName + "') IS NULL CREATE DATABASE " + databaseName
					+ " collate Latin1_General_CI_AS");
			stmt.execute("ALTER DATABASE " + databaseName + " SET READ_COMMITTED_SNAPSHOT ON");
		} catch (SQLException e) {
			logger.error("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
			throw new SQLException("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
		} finally {
			SQLHelper.close(stmt);
			SQLHelper.close(con);
		}

		ResultSet rs = null;
		ResultSet rs1 = null;
		try {
			// Open Connection on given database.
			dburl = dburl + ";databaseName=" + databaseName;
			con = DriverManager.getConnection(dburl, dbUsername, dbPass);
			stmt = con.createStatement();

			// Delete all foreign keys before deleting tables
			rs = stmt
					.executeQuery("SELECT  OBJECT_NAME(fk.parent_object_id) AS fk_table_name, fk.name as fk_name FROM sys.foreign_keys fk JOIN	sys.tables tbl ON tbl.OBJECT_ID = fk.referenced_object_id");
			while (rs.next()) {
				stmt = con.createStatement();
				stmt.execute("ALTER TABLE " + rs.getString(1) + " DROP CONSTRAINT " + rs.getString(2));
			}

			// Delete all Database tables
			stmt = con.createStatement();
			rs1 = stmt.executeQuery("SELECT [TABLE_NAME] FROM [INFORMATION_SCHEMA].[TABLES]");
			String tableName;
			while (rs1.next()) {
				tableName = rs1.getString(1);
				stmt = con.createStatement();
				stmt.execute("IF EXISTS (SELECT [TABLE_NAME] FROM [INFORMATION_SCHEMA].[TABLES] WHERE [TABLE_NAME] = '"
						+ tableName + "') DROP TABLE " + tableName);
			}
			return true;
		} catch (SQLException e) {
			throw new SQLException("Cannot execute Statement. errorCode=" + e.getErrorCode() + ", sqlState="
					+ e.getSQLState(), e);
		} finally {
			SQLHelper.close(rs);
			SQLHelper.close(rs1);
			SQLHelper.close(stmt);
			SQLHelper.close(con);
		}
	}
	
	public static void uninstallAllDatabaseTables(DatabaseTypes dbType, String moduleName) {
		
		setSSMSHomeIfnotSet();
		setSSMSInstallIfnotSet();

		Connection con = null;
		try {
			Properties databaseProperties = getDatabaseProperties(dbType);

			String dburl = loadValue(databaseProperties, DatabaseUtils.DATABASE_URL);
			String dbUsername = loadValue(databaseProperties, DatabaseUtils.DATABASE_USER);
			String dbPass = loadValue(databaseProperties, DatabaseUtils.DATABASE_PASS);
			String databaseName = loadValue(databaseProperties, DatabaseUtils.DATABASE_NAME);

			switch (dbType) {
			case MYSQL:
			case POSTGRESQL:
				DatabaseUtils.registerDatabaseDriver(dbType);
				dburl = dburl + "/" + databaseName;
				break;
				
			case MSSQL:
				DatabaseUtils.registerDatabaseDriver(dbType);
				dburl = dburl + ";databaseName=" + databaseName;
				break;
				
			case ORACLE:
				DatabaseUtils.registerDatabaseDriver(dbType);
				dburl = dburl + "/" + databaseName;
				break;
				
			case HSQL:
				break;
				
			default :
				throw new RuntimeException("Invalid database type specified.");
			}	
			
			con = DriverManager.getConnection(dburl, dbUsername, dbPass);

			AbstractDBCreator dbCreator = AbstractDBCreator.retrieveInstance(moduleName);
			dbCreator.uninstallAllDatabaseTables(dbType, con);
			
		} catch (InstantiationException e) {
			throw new RuntimeException(e);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		} catch (IOException e) {
			throw new RuntimeException(e);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			SQLHelper.close(con);
		}
		
	}
	
	public static void setPermissionEscape(String... escapes) throws NoSuchFieldException, IllegalAccessException {
		Set<String> escapeSet = null;
		if (escapes != null) {
			escapeSet = new HashSet<String>();
			for (int i = 0; i < escapes.length; i++) {
				escapeSet.add(escapes[i]);
			}			
		}
		ReflectionUtils.setPrivateStaticField(PermissionEscape.class, "escapeSet", escapeSet);
	}

	public static void replaceLogger(Class clazz, MyLogger myLogger) throws Exception {
		Field field = clazz.getDeclaredField("logger");
		field.setAccessible(true);
		
		Field modifiersField = Field.class.getDeclaredField("modifiers");
		modifiersField.setAccessible(true);
		modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

		field.set(clazz, myLogger);
	}

	public static void replaceLoggingLogger(Class clazz, MyLoggingLogger myLogger) throws Exception {
		Field field = clazz.getDeclaredField("logger");
		field.setAccessible(true);

		Field modifiersField = Field.class.getDeclaredField("modifiers");
		modifiersField.setAccessible(true);
		modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

		field.set(clazz, myLogger);
	}


	// please do not remove, I will complete or remove until SSMS-MT finished
	public static Class<?>[] getDependencies(Class<? extends EntityManagerProducerTest> producerClass, Class<?> clazz) {

		Set<Class> dependencies = new HashSet<>();

		List<Class> processedClasses = new ArrayList<>();
		DependencyQueue<Class> queue = new DependencyQueue<>();

		try {
			Class<?> aClass = Thread.currentThread().getContextClassLoader().loadClass(clazz.getName());
			Field[] declaredFields = aClass.getSuperclass().getDeclaredFields(); // because all-things happening inside of abstract class

			List<Class> firstLeafClasses = new ArrayList<>();
			for (Field declaredField : declaredFields) {
				if (declaredField.getAnnotation(Inject.class) != null) {
					firstLeafClasses.add(declaredField.getType());
				}
			}

			// add first classes those are injected to test class
			for (Class firstLeafClass : firstLeafClasses) {
				queue.push(firstLeafClass);
			}

			while (! queue.isEmpty()) {
				Class polledClz = queue.pop();
				boolean contains = processedClasses.contains(polledClz);
				if (! contains) {
					processedClasses.add(polledClz);							// don't produce same class again
					dependencies.add(polledClz);								// add processed bean to dependencies
					List<Class> injectedFields = getInjectedFields(polledClz);	// add processed bean's leafs
					for (Class injectedClass : injectedFields) {
						boolean contains1 = processedClasses.contains(injectedClass);
						if (! contains1) {
							queue.push(injectedClass);
						}
					}

				}
			}

		} catch (ClassNotFoundException e) {
			logger.error(e.getMessage());
		}

		// TODO out POC-KERNEL_LOGIC_TEST
		//  processForSpecialCases(dependencies);

		// add test scope entityManager and remove real-one
		dependencies.add(producerClass);
		dependencies.remove(EntityManagerProducer.class);
		return dependencies.stream().toArray(Class[]::new);
	}

	// TODO out POC-KERNEL_LOGIC_TEST
//	private static Map<Class, Class> interfaceToImplementation = new HashMap<>();
//	static {
//		interfaceToImplementation.put(SsmsAudit.class, KernelJunitTestAuditingLogic.class);
//		interfaceToImplementation.put(KernelCommunicationInterface.class, KernelCommunicationLogic.class);
//	}

	// TODO out POC-KERNEL_LOGIC_TEST
//	private static void processForSpecialCases(Set<Class> dependencies) {
//		for (Map.Entry<Class, Class> classClassEntry : interfaceToImplementation.entrySet()) {
//			dependencies.remove(classClassEntry.getKey());
//			dependencies.add(classClassEntry.getValue());
//		}
//	}

	private static List<Class> getInjectedFields(Class clazz) {
		List<Class> injectedFields = new ArrayList<>();
		for (Field declaredField : clazz.getDeclaredFields()) {
			if (declaredField.getAnnotation(Inject.class) != null) {
				injectedFields.add(declaredField.getType());
			}
		}
		return injectedFields;
	}

	static class DependencyQueue<T> {

		private final Set<T> dataSet = new TreeSet<>();

		boolean isEmpty() {
			return dataSet.isEmpty();
		}

		void push(T obj) {
			dataSet.add(obj);
		}

		T pop() {
			if (dataSet.iterator().hasNext()) {
				final T next = dataSet.iterator().next();
				dataSet.remove(next);
				return next;
			} else {
				throw new NoSuchElementException("");
			}
		}
	}

	public static String getDatabaseSchema() {
		EntityManagerProducer emp = CDIUtils.getReference(EntityManagerProducer.class);
		DatabaseTypes dbType = emp.getDBMSType();

		String schema = null;
		try {
			if (DatabaseTypes.ORACLE.equals(dbType)) {
				schema = getDatabaseProperties(DatabaseTypes.ORACLE).getProperty(DatabaseUtils.DATABASE_USER);
			} else  if (DatabaseTypes.HSQL.equals(dbType) || DatabaseTypes.POSTGRESQL.equals(dbType) ) {
				schema = "public";
			} else {
				schema = getDatabaseProperties(dbType).getProperty(DatabaseUtils.DATABASE_NAME);
			}
		} catch (IOException skip) {}
		return schema;
	}
}
