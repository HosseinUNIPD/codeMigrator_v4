package com.kobil.ssms.kernel.logic.logic.settings;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.KeystoreConnectorType;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;

/**
 * Provides a SettingsProducer 
 * 
 * @author Emanuel Galea
 */
public class SettingsProducer {

	public enum FileType {
		P12(".p12"), JKS(".jks");

		private String type;

		private FileType(String type) {
			this.type = type;
		}

		public String getType() {
			return type;
		}
	}

	private SettingsProducer() {
	}

	public static final String ENV_SSMS_HOME = "SSMS_HOME";
	public static final String ENV_SSMS_INSTALL = "SSMS_INSTALL";
	public static final String CERTS = "certs";
	public static final String DBDRIVERS = "dbdrivers";
	private static final String MODULES = "modules";
	public static final String LOGS = "logs";
	private static final String JGROUPS_CONFIGURATION_FILE = "communication.xml";
	private static final String DIRECTORY_CLUSTERING = "clustering";
	private static final String PASSWORD_RESTRICTION = "password_restriction";

	public static final String RC_TRUSTSTORE = "truststore.jks";
	public static final String RC_KEYSTORE = "remoteConsole.p12";
	public static final char[] DEFAULT_PWD = new char[] { '1', '2', '3', '4', '5', '6' };

	private static final Logger logger = LogManager.getLogger(SettingsProducer.class);

	private static File configBaseDir = calculateSsmsHome();

	private static File ssmsInstallDir = calculateSsmsInstall();

	private static boolean mgtRunning = false;

	private static boolean svcRunning = false;

	public static File getSsmsHome() {
		return configBaseDir;
	}

	public static Properties getSystemProperties() {
		try {
			Properties properties = System.getProperties();
			if (logger.isDebugEnabled()) {
				dumpVars("Property: ", new HashMap(properties));
			}
			return properties;
		} catch (Exception e) {
			logger.error("Cannot retrieve system properties", e);
		}
		return new Properties();
	}

	public static Map<String, String> getSystemEnv() {
		try {
			Map<String, String> environment = System.getenv();
			if (logger.isDebugEnabled()) {
				dumpVars("Environment: ", environment);
			}
			return environment;
		} catch (Exception e) {
			logger.error("Cannot retrieve system environment", e);
		}
		return null;
	}

	private static void dumpVars(String prefix, Map<String, ?> m) {
		List<String> keys = new ArrayList<String>(m.keySet());
		Collections.sort(keys);
		for (String k : keys) {
			logger.debug(prefix + k + ":\t" + m.get(k));
		}
	}

	public static File getSsmsInstall() {
		return ssmsInstallDir;
	}

	/**
	 * @return
	 */
	private static File calculateSsmsHome() {
		File ssmsHomeFile = null;

		/*
		 * first check for java property, so that we easily can overwrite this
		 * (also in unit tests, environment variables are hard to overwrite :) )
		 */
		if (System.getProperty(ENV_SSMS_HOME) != null) {
			ssmsHomeFile = new File(System.getProperty(ENV_SSMS_HOME));
			logger.info("SSMS_HOME specified by java global property (" + ssmsHomeFile.getAbsolutePath() + ")");
		} else if (System.getenv(ENV_SSMS_HOME) != null) {
			ssmsHomeFile = new File(System.getenv(ENV_SSMS_HOME));
			logger.info("SSMS_HOME specified by environment variable (" + ssmsHomeFile.getAbsolutePath() + ")");
		}
		if (ssmsHomeFile == null) {
			throw new RuntimeException(
					"please specify SSMS_HOME by system environment variable or java system property");
		}

		if (!ssmsHomeFile.exists()) {
			throw new RuntimeException("specified SSMS_HOME does not exist: " + ssmsHomeFile.getAbsolutePath());
		}
		if (!ssmsHomeFile.isDirectory()) {
			throw new RuntimeException("specified SSMS_HOME is not a directory: " + ssmsHomeFile.getAbsolutePath());
		}
		return ssmsHomeFile;
	}

	/**
	 * @return
	 */
	private static File calculateSsmsInstall() {
		File ssmsInstallFile = null;

		/*
		 * first check for java property, so that we easily can overwrite this
		 * (also in unit tests, environment variables are hard to overwrite :) )
		 */
		if (System.getProperty(ENV_SSMS_INSTALL) != null) {
			ssmsInstallFile = new File(System.getProperty(ENV_SSMS_INSTALL));
			logger.info("SSMS_INSTALL specified by java global property (" + ssmsInstallFile.getAbsolutePath() + ")");
		} else if (System.getenv(ENV_SSMS_INSTALL) != null) {
			ssmsInstallFile = new File(System.getenv(ENV_SSMS_INSTALL));
			logger.info("SSMS_INSTALL specified by environment variable (" + ssmsInstallFile.getAbsolutePath() + ")");
		}
		if (ssmsInstallFile == null) {
			throw new RuntimeException(
					"please specify SSMS_INSTALL by system environment variable or java system property");
		}

		if (!ssmsInstallFile.exists()) {
			throw new RuntimeException("specified SSMS_INSTALL does not exist: " + ssmsInstallFile.getAbsolutePath());
		}
		if (!ssmsInstallFile.isDirectory()) {
			throw new RuntimeException("specified SSMS_INSTALL is not a directory: "
					+ ssmsInstallFile.getAbsolutePath());
		}
		return ssmsInstallFile;
	}

	/**
	 * @return
	 */
	public static File getConfigUtil() {
		File configUtilFile = new File(ssmsInstallDir, "configutil");

		if (!configUtilFile.exists()) {
			throw new RuntimeException("SSMS_INSTALL does not contain configutil directory: "
					+ configUtilFile.getAbsolutePath());
		}
		if (!configUtilFile.isDirectory()) {
			throw new RuntimeException("SSMS_INSTALL does not contain configutil directory: "
					+ configUtilFile.getAbsolutePath());
		}

		return configUtilFile;
	}

	public static void setMgtRunning(boolean mgtRunning) {
		SettingsProducer.mgtRunning = mgtRunning;
		if (mgtRunning) {
			SettingsProducer.svcRunning = false;
		}
	}

	public static void setSvcRunning(boolean svcRunning) {
		SettingsProducer.svcRunning = svcRunning;
		if (svcRunning) {
			SettingsProducer.setMgtRunning(false);
		}
	}

	public static SsmsNodeType getNodeType() {

		assert !(mgtRunning && svcRunning): "SettingsProducer must not be configured for SVC and MGT at the same time.";
		if (mgtRunning) {
			return SsmsNodeType.MGT;
		} else if (svcRunning) {
			return SsmsNodeType.SVC;
		} else {
			return null;
		}
	}

	public static File getCertsDirectory() {
		return new File(SettingsProducer.getSsmsHome(), CERTS);
	}

	public static File getDbdriversDirectory() {
			return new File(SettingsProducer.getSsmsHome(), DBDRIVERS);
	}

	public static File getRemoteConsoleTruststore() {
		return new File(getCertsDirectory(), RC_TRUSTSTORE);
	}

	public static File getKeystore(KeystoreConnectorType connectorType, FileType type) {
		return new File(getCertsDirectory(), connectorType.name().toLowerCase() + type.getType());
	}

	public static File getJGroupsConfigurationFile() {
		return new File(new File(SettingsProducer.getSsmsHome(), DIRECTORY_CLUSTERING), JGROUPS_CONFIGURATION_FILE);
	}

	public static File getModulesDirectory() {
		return new File(SettingsProducer.getSsmsInstall(), MODULES);
	}

	public static File getPwdRestrictionDirectory() {
		return new File(SettingsProducer.getSsmsHome(), PASSWORD_RESTRICTION);
	}

	public static boolean isSvcRunning() {
		return svcRunning;
	}

	public static boolean isMgtRunning() {
		return mgtRunning;
	}
}
