package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.utils.FileUtils;

@ApplicationScoped
public class LaxFileProvider {

	static final String LAX_KEY_OPTION_ADDITIONAL = "lax.nl.java.option.additional";
    private static final Logger logger = LogManager.getLogger(LaxFileProvider.class);
    private static final String FILENAME_SSMS_LAX = "SSMS.lax";
    private static final String DIR_BACKUP = "backup";
    private static final String DIR_LAX = "lax";
    static final String PARAMETER_MINIMUM_MEMORY_JVM = "-Xms";
    private static final String PARAMETER_MAXIMUM_MEMORY_JVM = "-Xmx";

    static final String UNIT_MINIMUM_MEMORY_JVM = "m";
    private static final String UNIT_MAXIMUM_MEMORY_JVM = "m";

    private static final String EXPERIMENTAL_OPTIONS = "-XX:+UnlockExperimentalVMOptions";
    private static final String CGROUP_MEMORY_LIMIT_FOR_HEAP = "-XX:+UseCGroupMemoryLimitForHeap";
    
    static final String PARAMETER_NOT_FOUND_IN_LAX_FILE = "Parameter not found in lax file: ";
    static final String UNIT_NOT_FOUND = "Unit not found: ";
    
    private File laxFile;

	private volatile String laxData = null;

	static final String NEW_LINE = System.lineSeparator();

	private static final String PREFIX_SYSTEM_PROPERTY = "-D";
	private static final String PREFIX_MINUS_X_PROPERTY = "-X";
	private static final String PREFIX_MINUS_XX_PROPERTY = "-XX:";
	private static final String PREFIX_JAVA_AGENT_PROPERTY = "-javaagent:";

	// These system properties are set by the installer. It is not allowed to update / remove these properties by CU.
	private static String SSMS_INSTALL = "-DSSMS_INSTALL";
	private static String SSMS_HOME = "-DSSMS_HOME";
	private static String CATALINA_HOME = "-Dcatalina.home";
	private static String CATALINA_BASE = "-Dcatalina.base";
	private static String ENDORSED = "-Djava.endorsed.dirs";
	private static String TMPDIR = "-Djava.io.tmpdir";
	private static String LOGGING_MANAGER = "-Djava.util.logging.manager";
	private static String LOGGING_CONFIG_FILE = "-Djava.util.logging.config.file";
	private static String ALLOW_ENCODED_SLASH = "-Dorg.apache.tomcat.util.buf.UDecoder.ALLOW_ENCODED_SLASH";
	private static String ALLOW_BACKSLASH = "-Dorg.apache.catalina.connector.CoyoteAdapter.ALLOW_BACKSLASH";
	private static String TRUSTSTORE = "-Djavax.net.ssl.trustStore";
	private static String TRUSTSTORE_PASSWORD = "-Djavax.net.ssl.trustStorePassword";
	private static String TLS_CLIENT_PROTOCOLS = "-Djdk.tls.client.protocols";
	private static String TRUSTSTORE_TYPE = "-Djavax.net.ssl.trustStoreType";

	private static String LF = "\r";
	private static String CRLF = "\r\n";

	public static String[] fixSystemProperties = { SSMS_INSTALL, SSMS_HOME, CATALINA_HOME, CATALINA_HOME, CATALINA_BASE,
			ENDORSED, TMPDIR, LOGGING_MANAGER, LOGGING_CONFIG_FILE, ALLOW_ENCODED_SLASH, ALLOW_BACKSLASH,
			ALLOW_BACKSLASH, TRUSTSTORE, TRUSTSTORE_PASSWORD, TLS_CLIENT_PROTOCOLS };

	private Set<String> fixSystemPropertiesSet;
    
	@Inject
	private JvmOptionsParser jvmOptionsParser;
	
    private File getBackupDirectory() {
        return new File(SettingsProducer.getSsmsInstall(), DIR_BACKUP);
    }

    private File getBackupLaxDirectory() {
        return new File(getBackupDirectory(), DIR_LAX);
    }

    @PostConstruct
    void init() {
        laxFile = new File(SettingsProducer.getSsmsInstall(), FILENAME_SSMS_LAX);
        logger.info("Lax file: " + laxFile.getAbsolutePath());

		laxData = readLaxFile(laxFile);

		fixSystemPropertiesSet = new HashSet<>();
		Collections.addAll(fixSystemPropertiesSet, fixSystemProperties);
    }

    private String readLaxFile(File laxFile1) {

        if (laxFile1.exists() == false) {
            logger.warn("File not found: " + laxFile1.getAbsolutePath());
            return "";
        }

        String currentLine;
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(laxFile1))) {
            while ((currentLine = br.readLine()) != null) {
                sb.append(currentLine);
                sb.append(NEW_LINE);
            }
            return sb.toString();
        } catch (Exception e) {
            logger.warn("Reading lax file failed: " + laxFile1.getAbsolutePath(), e);
            return "";
        }
    }

    public int getMinimumMemoryJvm() {
        int minimumMemoryJvm = extractMinimumMemoryJvmFromLax(laxData);
        logger.info("minimumMemoryJvm from lax file: " + minimumMemoryJvm);
        return minimumMemoryJvm;
    }
    
    public int getMaximumMemoryJvm() {
        int maximumMemoryJvm = extractMaximumMemoryJvmFromLax(laxData);
        logger.info("maximumMemoryJvm from lax file: " + maximumMemoryJvm);
        return maximumMemoryJvm;
    }

	public void storeMemoryJvm(int maximumMemoryJvm, int minimumMemoryJvm) throws Exception {
        String newLaxData;

        if (laxFile.exists()) {
            createBackup(laxFile);

            newLaxData = replaceMaximumMemoryJvm(maximumMemoryJvm, laxData);
            newLaxData = replaceMinimumMemoryJvm(minimumMemoryJvm, newLaxData);
		} else {
			throw new Exception("Lax file [ " + laxFile.getAbsolutePath() + " ] does not exist!");
		}

        saveToFile(newLaxData, laxFile);

        if (maximumMemoryJvm != -1) {
            // reload the data
            laxData = readLaxFile(laxFile);
        }
    }

    private void saveToFile(String data, File laxFile1) throws IOException {
        try (BufferedWriter output = new BufferedWriter(new FileWriter(laxFile1))) {
            output.write(data);
        }
    }

    String replaceMinimumMemoryJvm(int minimumMemoryJvm, String s) throws Exception {
		// Example: -Xms4096m

		int startPos = s.indexOf(PARAMETER_MINIMUM_MEMORY_JVM);
		if (startPos == -1) {
			throw new Exception(PARAMETER_NOT_FOUND_IN_LAX_FILE + PARAMETER_MINIMUM_MEMORY_JVM);
		}

		startPos = startPos + PARAMETER_MINIMUM_MEMORY_JVM.length();

		String before = s.substring(0, startPos);

		String restString = s.substring(startPos);

		// find closing 'm'
		int endPos = restString.indexOf(UNIT_MINIMUM_MEMORY_JVM);
		if (endPos == -1) {
			throw new RuntimeException(UNIT_NOT_FOUND + UNIT_MINIMUM_MEMORY_JVM);
		}

		String after = restString.substring(endPos);

		return before + minimumMemoryJvm + after;
	}
    
    String replaceMaximumMemoryJvm(int maximumMemoryJvm, String s) throws Exception {
        // Example: -Xmx4096m

        int startPos = s.indexOf(PARAMETER_MAXIMUM_MEMORY_JVM);
        if (startPos == -1 || maximumMemoryJvm == -1) {
            // SSMSP-10: We assume SSMS is running in a dockerized environment, thus no -Xmx option is deployed
            // In that case, we won't throw an exception anymore, but instead make sure the experimental VM options
            // needed for the dockerized SSMS are correctly deployed.
            // Setting maximumMemoryJvm to -1 is a hidden feature that deletes the -Xmx option and sets the docker
            // options
            return ensureOptionsForDockerizedSsms(s);
        }

        startPos = startPos + PARAMETER_MAXIMUM_MEMORY_JVM.length();

        String before = s.substring(0, startPos);

        String restString = s.substring(startPos);

        // find closing 'm'
        int endPos = restString.indexOf(UNIT_MAXIMUM_MEMORY_JVM);
        if (endPos == -1) {
            throw new RuntimeException(UNIT_NOT_FOUND + UNIT_MAXIMUM_MEMORY_JVM);
        }

        String after = restString.substring(endPos);

        return before + maximumMemoryJvm + after;
    }

    public String ensureOptionsForDockerizedSsms(String s) {
        s = s.replaceAll("-Xmx[0-9]+m ", "");

        int experimentalIdx = s.indexOf(EXPERIMENTAL_OPTIONS);
        int cgroupMemLimitIdx = s.indexOf(CGROUP_MEMORY_LIMIT_FOR_HEAP);

        if (experimentalIdx != -1 && cgroupMemLimitIdx != -1) {
            return s;
        }

        int additionalOptionsIdx = s.indexOf(LAX_KEY_OPTION_ADDITIONAL);
        if (additionalOptionsIdx == -1) {
            additionalOptionsIdx = 0;
        }

        //After discussion we decided to do workaround..
        String lineSep = "\n";
        if(s.indexOf(LF) >= 0) {
            if(s.indexOf(CRLF) >= 0) {
               	lineSep = CRLF;
            } else {
       			lineSep = LF;
       		}
        }
        // Find end of line after additional options key
        int lineBreakIdx = s.indexOf(lineSep, additionalOptionsIdx);
        if (lineBreakIdx == -1) {
            lineBreakIdx = s.length();
        }

        // Add the new options, that aren't already present
        String addOptions = "";
        if (experimentalIdx == -1) {
            addOptions += " " + EXPERIMENTAL_OPTIONS;
        }
        if (cgroupMemLimitIdx == -1) {
            addOptions += " " + CGROUP_MEMORY_LIMIT_FOR_HEAP;
        }

        // Splice the new options into the string before the line break at the end of the additional options line
        return s.substring(0, lineBreakIdx) + addOptions + s.substring(lineBreakIdx);
    }

	public String provideExternalKeystores(String path, String password, String type) throws Exception {
		String removedLaxData = extractTruststoreFromLax(laxData);
		if (removedLaxData != null)
			laxData = laxData.replaceAll(removedLaxData.replace("\\", Matcher.quoteReplacement(File.separator)), "");

		String keyStore =
				TRUSTSTORE + "=" + path + " " + TRUSTSTORE_PASSWORD + "=" + password + " " + TRUSTSTORE_TYPE + "="
						+ type;

		storeAdditionalSystemProperties(keyStore);
		return laxData;
	}

	private int extractMinimumMemoryJvmFromLax(String laxContent) {
		// Example: -Xms2048m

		int startPos = laxContent.indexOf(PARAMETER_MINIMUM_MEMORY_JVM);
		if (startPos == -1) {
			logger.warn(PARAMETER_NOT_FOUND_IN_LAX_FILE + PARAMETER_MINIMUM_MEMORY_JVM);
			return -1;
		}

		String restString = laxContent.substring(startPos + PARAMETER_MINIMUM_MEMORY_JVM.length());

		// find closing 'm'
		int endPos = restString.indexOf(UNIT_MINIMUM_MEMORY_JVM);
		if (endPos == -1) {
			logger.warn(UNIT_NOT_FOUND + UNIT_MINIMUM_MEMORY_JVM);
			return -1;
		}

		String val = restString.substring(0, endPos);
		try {
			return Integer.parseInt(val);
		} catch (NumberFormatException e) {
			logger.warn("Invalid number: " + val);
			return -1;
		}
	}

	private String extractTruststoreFromLax(String laxContent) {
		int startPos = laxContent.indexOf(TRUSTSTORE);
		int endPos = laxContent.indexOf(EXPERIMENTAL_OPTIONS);
		int space = laxContent.indexOf("#   LAX.NL.VALID.VM.LIST");
		String val = null;
		if (startPos == -1)
			return null;
		if (endPos == -1) {
			val = laxContent.substring(startPos, space).trim();
		}
		if (startPos != -1 && endPos != -1) {
			val = laxContent.substring(startPos, endPos).trim();
		}

		return val;

	}

    public int extractMaximumMemoryJvmFromLax(String laxContent) {
        // Example: -Xmx4096m

        int startPos = laxContent.indexOf(PARAMETER_MAXIMUM_MEMORY_JVM);
        if (startPos == -1) {
            logger.warn(PARAMETER_NOT_FOUND_IN_LAX_FILE + PARAMETER_MAXIMUM_MEMORY_JVM);
            return -1;
        }

        String restString = laxContent.substring(startPos + PARAMETER_MAXIMUM_MEMORY_JVM.length());

        // find closing 'm'
        int endPos = restString.indexOf(UNIT_MAXIMUM_MEMORY_JVM);
        if (endPos == -1) {
            logger.warn(UNIT_NOT_FOUND + UNIT_MAXIMUM_MEMORY_JVM);
            return -1;
        }

        String val = restString.substring(0, endPos);
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            logger.warn("Invalid number: " + val);
            return -1;
        }
    }

    private void createBackup(File laxFile1) throws Exception {
        File backupDir = getBackupLaxDirectory();
        if (backupDir.exists() == false && backupDir.mkdirs() == false) {
            throw new Exception("Cannot create directory " + backupDir.getAbsolutePath());
        }

        File backupFile = new File(backupDir, laxFile1.getName());
        try {
            FileUtils.fileCopy(laxFile1, backupFile);
        } catch (IOException e) {
            throw new Exception("Cannot create backup file " + backupFile.getAbsolutePath(), e);
        }
    }

	/**Read section lax.nl.java.option.additional from lax-file and return those parameters -D, -X, -XX:, -javaagent, which shall be displayed in 'Additional System Properties'.
	 * @return
	 * @throws Exception
	 */
	public String getAdditionalSystemProperties() throws Exception {
		int additionalOptionsLineStartPos = laxData.indexOf(LAX_KEY_OPTION_ADDITIONAL);
		// +1 to add '='
		int additionalOptionsValueStartPos = additionalOptionsLineStartPos + LAX_KEY_OPTION_ADDITIONAL.length() + 1;
		int additionalOptionsLineEndPos = laxData.indexOf(NEW_LINE, additionalOptionsLineStartPos);

		String additionalOptionsFromLax = laxData.substring(additionalOptionsValueStartPos, additionalOptionsLineEndPos);
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(additionalOptionsFromLax);

		return filterForAdditionalSystemProperties(jvmOptionsContainer);
	}

	private String filterForAdditionalSystemProperties(final JvmOptionsContainer jvmOptionsContainer) {
		Map<String, String> allSystemPropertiesFromLax = jvmOptionsContainer.getParamsMinusD();
		List<String> minusXfromLax = jvmOptionsContainer.getParamsMinusX();
		List<String> minusXXfromLax = jvmOptionsContainer.getParamsMinusXX();
		List<String> minusJavaAgentfromLax = jvmOptionsContainer.getParamsMinusJavaAgent();
		
		StringBuffer additionalSystemProperties = new StringBuffer(1024);

		// System properties (starting with -D) which are set by the installer must not be returned.
		for (Entry<String, String> entry : allSystemPropertiesFromLax.entrySet()) {
			if (fixSystemPropertiesSet.contains(PREFIX_SYSTEM_PROPERTY + entry.getKey()) == false) {
				additionalSystemProperties.append(PREFIX_SYSTEM_PROPERTY + entry.getKey()).append("=")
						.append(entry.getValue()).append(" ");
			}
		}

		// MinusX properties which are set by the installer (-Xms and -Xmx) must not be returned.
		for (String minusX : minusXfromLax) {
			if ((minusX.startsWith("ms") || minusX.startsWith("mx")) && minusX.endsWith("m") == false) {
				additionalSystemProperties.append(PREFIX_MINUS_X_PROPERTY + minusX).append(" ");
			}
		}

		// MinusXX properties which are set by the installer (-XX:+UseG1GC, -XX:MaxGCPauseMillis, +UseCGroupMemoryLimitForHeap and +UnlockExperimentalVMOptions) must not be returned.
		for (String minusXX : minusXXfromLax) {
			if (minusXX.equals("+UseG1GC")
					|| minusXX.startsWith("MaxGCPauseMillis")
					|| minusXX.startsWith("+UnlockExperimentalVMOptions")
					|| minusXX.startsWith("+UseCGroupMemoryLimitForHeap")) {
				continue;
			}
			additionalSystemProperties.append(PREFIX_MINUS_XX_PROPERTY + minusXX).append(" ");
		}

		// MinusJavaAgent properties must be returned.
		for (String minusJA : minusJavaAgentfromLax) {
			additionalSystemProperties.append(PREFIX_JAVA_AGENT_PROPERTY + minusJA).append(" ");
		}

		return additionalSystemProperties.toString().trim();
	}
    
	public void storeAdditionalSystemProperties(String additionalSystemProperties) throws Exception {
		if (additionalSystemProperties == null) {
			additionalSystemProperties = "";
		}

		String newLaxData;

		if (laxFile.exists()) {
			createBackup(laxFile);
			laxData = readLaxFile(laxFile);

			newLaxData = replaceAdditionalSystemProperties(additionalSystemProperties, laxData);
		} else {
			throw new Exception("Lax file [ " + laxFile.getAbsolutePath() + " ] does not exist!");
		}

		saveToFile(newLaxData, laxFile);

		// reload the data
		laxData = readLaxFile(laxFile);
	}

	String replaceAdditionalSystemProperties(final String additionalSystemProperties, final String laxData)
			throws Exception {
		int additionalOptionsLineStartPos = laxData.indexOf(LAX_KEY_OPTION_ADDITIONAL);
		// +1 to add '='
		int additionalOptionsValueStartPos = additionalOptionsLineStartPos + LAX_KEY_OPTION_ADDITIONAL.length() + 1;
		int additionalOptionsLineEndPos = laxData.indexOf(NEW_LINE, additionalOptionsLineStartPos);

		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser
				.parse(laxData.substring(additionalOptionsValueStartPos, additionalOptionsLineEndPos));

		String replacedAdditionalOptions = replaceAdditionalSystemProperties(additionalSystemProperties,
				jvmOptionsContainer.getParamsMinusD(), jvmOptionsContainer.getParamsMinusX(), jvmOptionsContainer.getParamsMinusXX(), jvmOptionsContainer.getParamsMinusJavaAgent());

		return buildNewLaxData(laxData, additionalOptionsValueStartPos, additionalOptionsLineEndPos,
				replacedAdditionalOptions);
	}

	private String replaceAdditionalSystemProperties(final String additionalSystemProperties,
			final Map<String, String> allSystemPropertiesFromCurrentLax, final List<String> minusXfromLax,
			final List<String> minusXXfromLax, final List<String> minusJavaAgentfromLax) {
		StringBuffer replacedAdditionalOptions = new StringBuffer(1024);

		// System properties (starting with -D) which are set by the installer cannot be changed (update / remove) by CU. 
		// Take them from LAX file.
		// Other properties will be ignored to support a remove operation.
		for (Entry<String, String> entry : allSystemPropertiesFromCurrentLax.entrySet()) {
			if (fixSystemPropertiesSet.contains(PREFIX_SYSTEM_PROPERTY + entry.getKey())) {
				replacedAdditionalOptions.append(PREFIX_SYSTEM_PROPERTY + entry.getKey()).append("=")
						.append(entry.getValue()).append(" ");
			}
		}

		// MinusX properties which are set by the installer (-Xms and -Xmx) cannot be changed (update / remove) by CU.
		// Take them from LAX file.
		// Other properties will be ignored to support a remove operation.
		for (String minusX : minusXfromLax) {
			if ((minusX.startsWith("ms") || minusX.startsWith("mx")) && minusX.endsWith("m")) {
				replacedAdditionalOptions.append(PREFIX_MINUS_X_PROPERTY + minusX).append(" ");
			}
		}

		// MinusXX properties which are set by the installer (-XX:+UseG1GC, -XX:MaxGCPauseMillis, +UseCGroupMemoryLimitForHeap and +UnlockExperimentalVMOptions) cannot be changed
		// (update / remove) by CU.
		// Take them from LAX file.
		// Other properties will be ignored to support a remove operation.
		for (String minusXX : minusXXfromLax) {
			if (minusXX.equals("+UseG1GC")
					|| minusXX.startsWith("MaxGCPauseMillis")
					|| minusXX.startsWith("+UnlockExperimentalVMOptions")
					|| minusXX.startsWith("+UseCGroupMemoryLimitForHeap")) {
				replacedAdditionalOptions.append(PREFIX_MINUS_XX_PROPERTY + minusXX).append(" ");
			}
		}

		// MinusJavaAgent properties cannot be changed
		// (update / remove) by CU.
		// Take them from LAX file.
		// Other properties will be ignored to support a remove operation.
		for (String minusJA : minusJavaAgentfromLax) {
			replacedAdditionalOptions.append(PREFIX_JAVA_AGENT_PROPERTY + minusJA).append(" ");
		}


		// Add additional system properties from CU.
		return (replacedAdditionalOptions.toString() + additionalSystemProperties).trim();
	}

	private String buildNewLaxData(final String laxData, final int additionalOptionsValueStartPos,
			int additionalOptionsLineEndPos, String replacedAdditionalOptions) {
		String before = laxData.substring(0, additionalOptionsValueStartPos);
		String after = laxData.substring(additionalOptionsLineEndPos);
		return before + replacedAdditionalOptions + after;
	}
}
