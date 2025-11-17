package com.kobil.ssms.kernel.logic.settings.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link LaxFileProvider}. 
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class LaxFileProviderTest {

	private static final File LAX_FILE_SRC = new File("./testdata/laxFileProvider/SSMS.lax");
	private static final String LAX_TESTS = "laxTests-install";
	private static final String SSMS_BACKUP = "backup";
	private static final String SSMS_HOME = "home";

	private static final String NEW_LINE = LaxFileProvider.NEW_LINE;

	private static final int XMS_IN_LAX_FILE = 1024;
	private static final int XMX_IN_LAX_FILE = 2048;
	
	private static final String PLACEHOLDER_LINE = "Placeholder line";
	private static final String TRUST_STORE = "-Djavax.net.ssl.trustStore=\"C:\\Program Files\\KOBIL Systems\\SSMS\\jre\\lib\\security\\cacerts\"";
	private static final String TRUST_STORE_PASSWORD = "-Djavax.net.ssl.trustStorePassword=changeit";
	private static final String OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR = "-Dlog4j2.ContextDataInjector=io.opencensus.contrib.logcorrelation.log4j2.OpenCensusTraceContextDataInjector";
	private static final String MY_SYSTEM_PROPERTY_I = "-Dmy.system.property_I=myValue_I";
	private static final String MY_SYSTEM_PROPERTY_II = "-Dmy.system.property_II=myValue_II";
	private static final String XMS = "-Xms1024m";
	private static final String XMX = "-Xmx2048m";
	private static final String MY_MINUSX_PROPERTY_I = "-XmyProperty_I_1024m";
	private static final String MY_MINUSX_PROPERTY_II = "-XmyProperty_II_1024m";
	private static final String MY_MINUSX_PROPERTY_III = "-XmyProperty_III_1024m";
	private static final String GC = "-XX:+UseG1GC";
	private static final String MAX_GC_PAUSE_MILLIS = "-XX:MaxGCPauseMillis=200";
	private static final String MY_MINUSXX_PROPERTY_I = "-XX:myProperty_I";
	private static final String MY_MINUSXX_PROPERTY_II = "-XX:myProperty_II";
	private static final String MY_MINUSXX_PROPERTY_III = "-XX:myProperty_III";
	
	private static final String JAVA_AGENT = "-javaagent:\"C:\\KOBIL Systems\\SSMS\\2_3_0\\prometheus\\jmx_prometheus_javaagent-0.13.0.jar=9099:C:\\KOBIL Systems\\SSMS\\2_3_0\\prometheus\\prometheus-exporter.yml\"";

	private static final List<String> fixSystemProperties = Arrays.asList(TRUST_STORE, TRUST_STORE_PASSWORD);
	private Path laxFakeInstallFolder;
	
	@Before
	public void setup() throws Exception {
		laxFakeInstallFolder = Files.createTempDirectory(LAX_TESTS);
		Path laxFakeHomeFolder = laxFakeInstallFolder.resolve(Paths.get(SSMS_HOME));
		Files.createDirectory(laxFakeHomeFolder);
		Files.createDirectory(laxFakeInstallFolder.resolve(Paths.get(SSMS_BACKUP)));
		
		System.setProperty("SSMS_INSTALL", laxFakeInstallFolder.toString());
		System.setProperty("SSMS_HOME", laxFakeHomeFolder.toString());

		ReflectionUtils.setPrivateStaticField(SettingsProducer.class, "ssmsInstallDir", laxFakeInstallFolder.toFile());
		ReflectionUtils.setPrivateStaticField(SettingsProducer.class, "configBaseDir", laxFakeHomeFolder.toFile());		

		Files.copy(LAX_FILE_SRC.toPath(), laxFakeInstallFolder.resolve(Paths.get("SSMS.lax")));
	}

	@After
	public void tearDown() throws IOException {
		// delete temporary folder
		Files.walk(this.laxFakeInstallFolder).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
	}

	/**
	 * removes folders that were created during individual @Before calls.
	 * This is done in @AfterClass to ensure that directories are deleted that were created
	 * in a test that afterwards failed.  
	 */
	@AfterClass
	public static void removeTmpFolders() {
		resetSsmsInstall();
		resetSsmsHome();
	}

	private static void resetSsmsInstall() {
		File ssmsInstall_usual = new File("../ssms/testdata/");
		if (!ssmsInstall_usual.exists()) {
			ssmsInstall_usual = new File("../../ssms/testdata/");
		}
		System.setProperty("SSMS_INSTALL", ssmsInstall_usual.getAbsolutePath());
	}

	private static void resetSsmsHome() {
		File ssmsHome_usual = new File("../ssms/testdata/config/");
		if (!ssmsHome_usual.exists()) {
			ssmsHome_usual = new File("../../ssms/testdata/config/");
		}
		System.setProperty("SSMS_HOME", ssmsHome_usual.getAbsolutePath());
	}

	@Test
	public void getMinimumMemoryJvm_successful() {
		LaxFileProvider laxFileProvider = new LaxFileProvider();
		laxFileProvider.init();

		int minimumJvmMemory = laxFileProvider.getMinimumMemoryJvm();

		assertEquals(XMS_IN_LAX_FILE, minimumJvmMemory);
	}

	@Test
	public void getMaximumMemoryJvm_successful() {
		LaxFileProvider laxFileProvider = new LaxFileProvider();
		laxFileProvider.init();

		int maximumJvmMemory = laxFileProvider.getMaximumMemoryJvm();

		assertEquals(XMX_IN_LAX_FILE, maximumJvmMemory);
	}
	
	@Test
	public void extractMaximumMemoryJvm() {
		LaxFileProvider laxFileProvider = new LaxFileProvider();
		
		//--------------------------------------------
		// Case: no -Xmx in string
		int expected = -1;
		String additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m";
		int extracted = laxFileProvider.extractMaximumMemoryJvmFromLax(additionalOptions);
		assertEquals(expected, extracted);
		
		//--------------------------------------------
		// Case: no closing 'm' in string
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx1234";
		extracted = laxFileProvider.extractMaximumMemoryJvmFromLax(additionalOptions);
		assertEquals(expected, extracted);
		
		//--------------------------------------------
		// Case: string is from a usual SSMS.lax
		expected = 2048;
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx"
				+ expected
				+ "m -XX:MaxPermSize=512m -Dcatalina.home=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Dcatalina.base=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Djava.endorsed.dirs=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\endorsed\" -Djava.io.tmpdir=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\temp\" -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager -Djava.util.logging.config.file=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\conf\\logging.properties\"";
		extracted = laxFileProvider.extractMaximumMemoryJvmFromLax(additionalOptions);
		assertEquals(expected, extracted);
		
		//--------------------------------------------
		// Case: -Xmx is at the begin of the string
		additionalOptions = "-Xmx"
				+ expected
				+ "m -DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m";
		extracted = laxFileProvider.extractMaximumMemoryJvmFromLax(additionalOptions);
		assertEquals(expected, extracted);
		
		//--------------------------------------------
		// Case: -Xmx is at the end of the string
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx"
				+ expected
				+ "m";
		extracted = laxFileProvider.extractMaximumMemoryJvmFromLax(additionalOptions);
		assertEquals(expected, extracted);
		
		//--------------------------------------------
		// Case: -Xmx is at the end of the string
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms1024m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Dcatalina.home=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Dcatalina.base=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Djava.endorsed.dirs=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\endorsed\" -Djava.io.tmpdir=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\temp\" -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager -Djava.util.logging.config.file=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\conf\\logging.properties\" \"-javaagent:C:\\KOBIL Systems\\SSMS\\2_3_0\\prometheus\\jmx_prometheus_javaagent-0.13.0.jar=9099:C:\\KOBIL Systems\\SSMS\\2_3_0\\prometheus\\prometheus-exporter.yml\""
				+ expected
				+ "m";
		extracted = laxFileProvider.extractMaximumMemoryJvmFromLax(additionalOptions);
		assertEquals(expected, extracted);
	}
	
	@Test
	public void replaceMaximumMemoryJvm() throws Exception {
		LaxFileProvider laxFileProvider = new LaxFileProvider();
		
		int maximumMemoryJvm = 123456;
		
		//--------------------------------------------
		// Case: no -Xmx in string -> add options for dockerized SSMS (SSMSP-10)
		String expected = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap";
		String additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m";

		String outcome = laxFileProvider.replaceMaximumMemoryJvm(maximumMemoryJvm, additionalOptions);
		assertEquals("Additional options were not added.", expected, outcome);
		
		
		//--------------------------------------------
		// Case: no closing 'm' in string
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx1234";
		try {
			laxFileProvider.replaceMaximumMemoryJvm(maximumMemoryJvm, additionalOptions);
			fail("Exception expected");
		} catch (Exception e) {
			assertEquals("Unit not found: m", e.getMessage());
		}
		
		//--------------------------------------------
		// Case: string is from a usual SSMS.lax
		expected = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx"
				+ maximumMemoryJvm
				+ "m -XX:MaxPermSize=512m -Dcatalina.home=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Dcatalina.base=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Djava.endorsed.dirs=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\endorsed\" -Djava.io.tmpdir=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\temp\" -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager -Djava.util.logging.config.file=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\conf\\logging.properties\"";
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx2048m "
				+ "-XX:MaxPermSize=512m -Dcatalina.home=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Dcatalina.base=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\" -Djava.endorsed.dirs=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\endorsed\" -Djava.io.tmpdir=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\temp\" -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager -Djava.util.logging.config.file=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\tomcat\\conf\\logging.properties\"";
		outcome = laxFileProvider.replaceMaximumMemoryJvm(maximumMemoryJvm, additionalOptions);
		assertEquals(expected, outcome);
		
		//--------------------------------------------
		// Case: -Xmx is at the begin of the string
		expected = "-Xmx"
				+ maximumMemoryJvm
				+ "m -DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m";
		additionalOptions = "-Xmx2048m -DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m";
		outcome = laxFileProvider.replaceMaximumMemoryJvm(maximumMemoryJvm, additionalOptions);
		assertEquals(expected, outcome);
		
		//--------------------------------------------
		// Case: -Xmx is at the end of the string
		expected = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx"
				+ maximumMemoryJvm
				+ "m";
		additionalOptions = "-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\2_3_0\" -DSSMS_HOME=\"C:\\KOBIL Systems\\SSMS\\2_3_0\\home\" -Xms512m -Xmx2048m";
		outcome = laxFileProvider.replaceMaximumMemoryJvm(maximumMemoryJvm, additionalOptions);
		assertEquals(expected, outcome);
	}
	
	@Test
	public void replaceMinimumMemoryJvm_parameterXMS_notExistInLaxFile() throws Exception {
		LaxFileProvider laxFileProvider = new LaxFileProvider();

		int minimumMemoryJvm = 2048;
		String addditionalOptions = "-DSSMS_INSTALL=\"C:\\Program Files\\KOBIL Systems\\SSMS\" -DSSMS_HOME=\"C:\\Program Files\\KOBIL Systems\\SSMS\\home\" -Xmx4096m -XX:MaxPermSize=512m";

		try {
			laxFileProvider.replaceMinimumMemoryJvm(minimumMemoryJvm, addditionalOptions);
			fail("Eception expected.");
		} catch (Exception e) {
			assertEquals(LaxFileProvider.PARAMETER_NOT_FOUND_IN_LAX_FILE + LaxFileProvider.PARAMETER_MINIMUM_MEMORY_JVM,
					e.getMessage());
		}
	}

	@Test
	public void replaceMinimumMemoryJvm_parameterXMS_incomplete() throws Exception {
		LaxFileProvider laxFileProvider = new LaxFileProvider();

		int minimumMemoryJvm = 2048;
		String addditionalOptions = "-DSSMS_INSTALL=\"C:\\Program Files\\KOBIL Systems\\SSMS\" -DSSMS_HOME=\"C:\\Program Files\\KOBIL Systems\\SSMS\\home\" -Xmx4096m -XX:MaxPermSize=512m -Xms512";

		try {
			laxFileProvider.replaceMinimumMemoryJvm(minimumMemoryJvm, addditionalOptions);
			fail("Eception expected.");
		} catch (Exception e) {
			assertEquals(LaxFileProvider.UNIT_NOT_FOUND + LaxFileProvider.UNIT_MINIMUM_MEMORY_JVM, e.getMessage());
		}
	}

	@Test
	public void replaceMinimumMemoryJvm_successful() throws Exception {
		LaxFileProvider laxFileProvider = new LaxFileProvider();

		int minimumMemoryJvm = 2048;
		String addditionalOptions = "-DSSMS_INSTALL=\"C:\\Program Files\\KOBIL Systems\\SSMS\" -DSSMS_HOME=\"C:\\Program Files\\KOBIL Systems\\SSMS\\home\" -Xmx4096m -XX:MaxPermSize=512m -Xms512m";

		String outcome = laxFileProvider.replaceMinimumMemoryJvm(minimumMemoryJvm, addditionalOptions);

		String expected = "-DSSMS_INSTALL=\"C:\\Program Files\\KOBIL Systems\\SSMS\" -DSSMS_HOME=\"C:\\Program Files\\KOBIL Systems\\SSMS\\home\" -Xmx4096m -XX:MaxPermSize=512m -Xms"
				+ minimumMemoryJvm + "m";

		assertEquals(expected, outcome);
	}

	@Test
	public void storeMemoryJvm_success() throws Exception {
		LaxFileProvider laxFileProvider = new LaxFileProvider();
		laxFileProvider.init();

		int minimumJvmMemory = laxFileProvider.getMinimumMemoryJvm();
		int maximumJvmMemory = laxFileProvider.getMaximumMemoryJvm();

		assertEquals(XMS_IN_LAX_FILE, minimumJvmMemory);
		assertEquals(XMX_IN_LAX_FILE, maximumJvmMemory);

		int newMinimumJvmMemory = 2048;
		int newMaximumJvmMemory = 4096;

		laxFileProvider.storeMemoryJvm(newMaximumJvmMemory, newMinimumJvmMemory);

		assertEquals(newMinimumJvmMemory, laxFileProvider.getMinimumMemoryJvm());
		assertEquals(newMaximumJvmMemory, laxFileProvider.getMaximumMemoryJvm());
	}

	@Test
	public void getAdditionalSystemProperties() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();

		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" +
				fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		ReflectionUtils.setPrivateField(laxFileProvider, "laxData", laxData); 

		String out = laxFileProvider.getAdditionalSystemProperties();
		assertEquals("filtered AdditionalSystemProperties are wrong", OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I, out);
	}

	@Test
	public void replaceAdditionalSystemProperties_addNewProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();

		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " + JAVA_AGENT +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		String adjustedLaxData = laxFileProvider
				.replaceAdditionalSystemProperties(OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR, laxData);

		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " + JAVA_AGENT +" " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR);
	}

	@Test
	public void replaceAdditionalSystemProperties_addNewProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I, laxData);

		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR, MY_SYSTEM_PROPERTY_I);
	}

	@Test
	public void replaceAdditionalSystemProperties_removeProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties("", laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +  
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, false, OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties("", laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +  
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, false, OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR, MY_SYSTEM_PROPERTY_I);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeSingleProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(MY_SYSTEM_PROPERTY_I, laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_SYSTEM_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_SYSTEM_PROPERTY_I);
		validateLaxData(adjustedLaxData, false, OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeSeveralProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR + " " + MY_SYSTEM_PROPERTY_I + " " + MY_SYSTEM_PROPERTY_II +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(MY_SYSTEM_PROPERTY_I, laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_SYSTEM_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_SYSTEM_PROPERTY_I);
		validateLaxData(adjustedLaxData, false, OPEN_CENSUS_TRACE_CONTEXT_DATA_INJECTOR, MY_SYSTEM_PROPERTY_II);
	}

	@Test
	public void provideExternalKeystores_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();

		String expected = "-Dcatalina.base=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\\\\tomcat\" -Djava.endorsed.dirs=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\\\\tomcat\\\\endorsed\" -Djava.io.tmpdir=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\\\\tomcat\\\\temp\" -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager -Dcatalina.home=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\\\\tomcat\" -Djava.util.logging.config.file=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\\\\tomcat\\\\conf\\\\logging.properties\" -DSSMS_HOME=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\\\\home\" -DSSMS_INSTALL=\"C:\\\\KOBIL Systems\\\\SSMS\\\\2_3_0\" -Xms1024m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Djavax.net.ssl.trustStore=KOBIL Systems\\ssms\\ssms_install\\jre\\lib\\security\\cacerts\\truststore -Djavax.net.ssl.trustStorePassword=test -Djavax.net.ssl.trustStoreType=JKS";
		String outcome = laxFileProvider.provideExternalKeystores("KOBIL Systems\\ssms\\ssms_install\\jre\\lib\\security\\cacerts\\truststore","test","JKS");
		int start = outcome.indexOf("-Dcatalina.base");
		int end = outcome.indexOf("#   LAX.NL.VALID.VM.LIST");
		assertEquals(expected, outcome.substring(start,end).trim());

	}

	@Test
	public void storeAdditionalSystemProperties_correct_VmArguments() throws Exception {

		LaxFileProvider laxFileProvider = createLaxFileProvider();
		int newMaximumJvmMemory = -1;
		int newMinimumJvmMemory = 2048;

		laxFileProvider.storeMemoryJvm(newMaximumJvmMemory, newMinimumJvmMemory);
		// Case: no -Xmx in string -> add options for dockerized SSMS (SSMSP-10)
		//String expected = "-XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap";
		String outcome = laxFileProvider
				.provideExternalKeystores("KOBIL Systems\\ssms\\ssms_install\\jre\\lib\\security\\cacerts\\truststore",
						"test", "JKS");
		String expected ="-XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap";

		int start = outcome.indexOf(" -XX:+UnlockExperimentalVMOptions");
		int end = outcome.indexOf("Heap");
		assertEquals(expected, outcome.substring(start, end+4).trim());

	}
	
	@Test
	public void replaceAdditionalSystemProperties_addNewMinusXProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();

		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		String adjustedLaxData = laxFileProvider
				.replaceAdditionalSystemProperties(MY_MINUSX_PROPERTY_I, laxData);

		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSX_PROPERTY_I);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_addNewMinusXProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(
				MY_MINUSX_PROPERTY_I + " " + MY_MINUSX_PROPERTY_II, laxData);

		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I + " " + MY_MINUSX_PROPERTY_II + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSX_PROPERTY_I, MY_MINUSX_PROPERTY_II);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeMinusXProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties("", laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +  
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, false, MY_MINUSX_PROPERTY_I);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeMinusXProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I + " " + MY_MINUSX_PROPERTY_II +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties("", laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +  
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, false, MY_MINUSX_PROPERTY_I, MY_MINUSX_PROPERTY_II);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeSingleMinusXProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I + " " + MY_MINUSX_PROPERTY_II +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(MY_MINUSX_PROPERTY_I, laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSX_PROPERTY_I);
		validateLaxData(adjustedLaxData, false, MY_MINUSX_PROPERTY_II);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeSeveralMinusXProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I + " " + MY_MINUSX_PROPERTY_II + " " + MY_MINUSX_PROPERTY_III +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(MY_MINUSX_PROPERTY_I, laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSX_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSX_PROPERTY_I);
		validateLaxData(adjustedLaxData, false, MY_MINUSX_PROPERTY_II, MY_MINUSX_PROPERTY_III);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_addNewMinusXXProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();

		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		String adjustedLaxData = laxFileProvider
				.replaceAdditionalSystemProperties(MY_MINUSXX_PROPERTY_I, laxData);

		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSXX_PROPERTY_I);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_addNewMinusXXProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(
				MY_MINUSXX_PROPERTY_I + " " + MY_MINUSXX_PROPERTY_II, laxData);

		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I + " " + MY_MINUSXX_PROPERTY_II +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;

		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSXX_PROPERTY_I, MY_MINUSXX_PROPERTY_II);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeMinusXXProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I + 
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties("", laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +  
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, false, MY_MINUSXX_PROPERTY_I);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeMinusXXProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I + " " + MY_MINUSXX_PROPERTY_II +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties("", laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " +  
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, false, MY_MINUSXX_PROPERTY_I, MY_MINUSXX_PROPERTY_II);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeSingleMinusXXProperty_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I + " " + MY_MINUSXX_PROPERTY_II +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(MY_MINUSXX_PROPERTY_I, laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSXX_PROPERTY_I);
		validateLaxData(adjustedLaxData, false, MY_MINUSXX_PROPERTY_II);
	}
	
	@Test
	public void replaceAdditionalSystemProperties_removeSeveralMinusXXProperties_success() throws Exception {
		LaxFileProvider laxFileProvider = createLaxFileProvider();
		
		String laxData = PLACEHOLDER_LINE + NEW_LINE + 		
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + fixSystemProperties.get(0) + " " + fixSystemProperties.get(1) + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I + " " + MY_MINUSXX_PROPERTY_II + " " + MY_MINUSXX_PROPERTY_III +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		String adjustedLaxData = laxFileProvider.replaceAdditionalSystemProperties(MY_MINUSXX_PROPERTY_I, laxData);
		
		String expectedLaxData = PLACEHOLDER_LINE + NEW_LINE + 
				LaxFileProvider.LAX_KEY_OPTION_ADDITIONAL + "=" + TRUST_STORE + " " + TRUST_STORE_PASSWORD + " " + 
				XMS + " " + XMX + " " + GC + " " + MAX_GC_PAUSE_MILLIS + " " +
				MY_MINUSXX_PROPERTY_I +
				NEW_LINE + PLACEHOLDER_LINE + NEW_LINE;
		
		assertEquals(expectedLaxData, adjustedLaxData);
		validateLaxData(adjustedLaxData, true, MY_MINUSXX_PROPERTY_I);
		validateLaxData(adjustedLaxData, false, MY_MINUSXX_PROPERTY_II, MY_MINUSXX_PROPERTY_III);
	}
	
	private static LaxFileProvider createLaxFileProvider() {
		LaxFileProvider laxFileProvider = new LaxFileProvider();
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		ReflectionUtils.setPrivateField(laxFileProvider, "jvmOptionsParser", jvmOptionsParser);
		laxFileProvider.init();
		return laxFileProvider;
	}

	private static void validateLaxData(final String adjustedLaxData, final boolean addProperty,
			final String... additionalSystemProperties) {
		for (String systemProperty : fixSystemProperties) {
			if (adjustedLaxData.contains(systemProperty) == false) {
				fail("System property " + systemProperty + " missing in adjusted lax file [" + adjustedLaxData + "].");
			}
		}

		if (addProperty) {
			for (String additionalSystemProperty : additionalSystemProperties) {
				if (adjustedLaxData.contains(additionalSystemProperty) == false) {
					fail("Additional system property " + additionalSystemProperty + " missing in adjusted lax file ["
							+ adjustedLaxData + "].");
				}
			}
		} else {
			// remove property
			for (String additionalSystemProperty : additionalSystemProperties) {
				if (adjustedLaxData.contains(additionalSystemProperty)) {
					fail("Additional system property " + additionalSystemProperty
							+ " must not exist in adjusted lax file [" + adjustedLaxData + "].");
				}
			}
		}
	}
}
