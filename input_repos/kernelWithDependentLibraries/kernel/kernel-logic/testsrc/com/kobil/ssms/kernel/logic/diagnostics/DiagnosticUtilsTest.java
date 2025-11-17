package com.kobil.ssms.kernel.logic.diagnostics;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelVersion;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtils.XMLElement;
import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.utils.FileUtils;

/**
 * 
 * This class contains test cases for {@link DiagnosticUtils}.
 * 
 * @author Joachim Frank
 *
 */
public class DiagnosticUtilsTest {

	private static File diagnosticsDir;

	private static File dirTomcatSsmsLogs;
	private static File dirTomcatCuLogs;

	private static File dirTestData;
	
	private static File dirTestDataTomcatLogs;
	
	private static	File dirTestDataDiagnostics;

	@BeforeClass
	public static void setup() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();

		diagnosticsDir = new File(SettingsProducer.getSsmsHome().getAbsolutePath(), "diagnostics");
		dirTomcatSsmsLogs = new File(SettingsProducer.getSsmsHome().getAbsolutePath(), "/logs/tomcat/ssms/");
		dirTomcatCuLogs = new File(SettingsProducer.getSsmsHome().getAbsolutePath(), "/logs/tomcat/configutil/");

		dirTestData = (new File(SettingsProducer.getSsmsHome().getAbsolutePath())).getParentFile();
		
		dirTestDataTomcatLogs = new File(dirTestData, "tomcatLogs");

		dirTestDataDiagnostics = new File(dirTestData, "diagnostics");
	}

	@Before
	public void before() throws Exception {
		deleteDirectories();
	}

	@After
	public void after() throws Exception {
		deleteDirectories();
	}

	@Test
	public void getZippedNodeDiagnostics() throws Exception {
		String nodeId = "nodeIDWithÄ";
		SsmsNodeType ssmsNodeType = SsmsNodeType.MGT;
		SsmsNodeState nodeState = SsmsNodeState.ENABLED;
		boolean online = true;
		String externalUrl = "http://externalUrl";
		String internalUrl = "http://internalUrl";
	
		NodeDiagnostics nodeDiagnostics = new NodeDiagnostics();
		nodeDiagnostics.setNodeId(nodeId);
		nodeDiagnostics.setNodeType(ssmsNodeType.name());
		nodeDiagnostics.setOnline(online);
		nodeDiagnostics.setState(nodeState.name());
		nodeDiagnostics.setInternalUrl(internalUrl);
		nodeDiagnostics.setExternalUrl(externalUrl);
		
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		
		try {
			DiagnosticUtils.getZippedNodeDiagnostics(zipOutputStream, nodeId + "_" + ssmsNodeType.name() + "_diagnostics.xml", nodeDiagnostics);
			
			byte[] zipFileBytes = baos.toByteArray();
			List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
			assertEquals("wrong size of zipEntries", 1, zipEntries.size());
			assertEquals("wrong name of zipEntry", "nodeIDWithÄ_MGT_diagnostics.xml", zipEntries.get(0).getName());
			validateZipEntry_NodeDiagnostics(zipFileBytes, "nodeIDWithÄ_MGT_diagnostics.xml", nodeId, online, nodeState.name(), ssmsNodeType.name(), internalUrl, externalUrl);
		} finally {
			StreamUtils.close(zipOutputStream);
			StreamUtils.close(baos);
		}
	}

	@Test
	public void saveDiagnostics() throws Exception {
		byte[] diagnosticsData = "diagnosticsDataaaaaaaaaaaaaaaaaaaabbbbbbbbbbbbbbbbbccccccccccccccc".getBytes();
		String fileName = "diagnosticTest";

		boolean out = DiagnosticUtils.saveDiagnostics(diagnosticsData, fileName);
		assertTrue("wrong return value", out);

		File expectdZipFile = new File(diagnosticsDir, fileName + ".zip");
		assertTrue("file does not exist: " + expectdZipFile.getAbsolutePath(), expectdZipFile.exists());
	}

	/**Method must return false, when the file cannot be overridden
	 * @throws Exception
	 */
	@Test
	public void saveDiagnostics_FileCannotBeOverridden() throws Exception {
		String fileName = "diagnosticTest";
		File zipFile = new File(diagnosticsDir, fileName + ".zip");
		byte[] diagnosticsData = "diagnostics".getBytes();

		boolean out = DiagnosticUtils.saveDiagnostics(diagnosticsData, fileName);
		assertTrue("wrong return value", out);
		assertTrue("file does not exist: " + zipFile.getAbsolutePath(), zipFile.exists());

		// make the file 'not-writable' -> method must return false
		zipFile.setWritable(false);
		out = DiagnosticUtils.saveDiagnostics(diagnosticsData, fileName);
		assertFalse("wrong return value", out);
	}

	@Test
	public void mergeDiagnosticFiles_DiagnosticsDirDoesNotExist() throws Exception {
		boolean out = DiagnosticUtils.mergeDiagnosticFiles();
		assertFalse("wrong return value", out);
	}

	/**Several zipFiles will be collected to one file diagnostics_YYYY-MM-DD_hhmmss.zip
	 * and will be then deleted.
	 * @throws Exception
	 */
	@Test
	public void mergeDiagnosticFiles() throws Exception {
		// copy diagnostics files to the position, where SSMS will search for them
		File dest1 = KernelTestHelper.copyFileToTestLocation("MGT_frank-tp.zip", dirTestDataDiagnostics, diagnosticsDir);
		File dest2 = KernelTestHelper.copyFileToTestLocation("SVC_frank-tp.zip", dirTestDataDiagnostics, diagnosticsDir);
		File dest3 = KernelTestHelper.copyFileToTestLocation("diagnostics_2019-03-12_111308.zip", dirTestDataDiagnostics, diagnosticsDir);

		SimpleDateFormat dateAppendixFormat = new SimpleDateFormat("_yyyy-MM-dd_HHmmss");
		String expectedFilenameBeforeCall = "diagnostics" + dateAppendixFormat.format(new Date()) + ".zip";

		boolean out = DiagnosticUtils.mergeDiagnosticFiles();
		String expectedFilenameAfterCall = "diagnostics" + dateAppendixFormat.format(new Date()) + ".zip";
		assertTrue("wrong return value", out);
		assertFalse("file must not exist: " + dest1.getAbsolutePath(), dest1.exists());
		assertFalse("file must not exist: " + dest2.getAbsolutePath(), dest2.exists());
		assertTrue("old diagnostics file must exist: " + dest3.getAbsolutePath(), dest3.exists());
		File[] listFiles = diagnosticsDir.listFiles();
		assertEquals("2 zipFiles must exist", 2, listFiles.length);
		
		// new zipFile must be created -> validate it
		File newFile = null;
		for (File file : listFiles) {
			if (file.getName().equals(dest3.getName())) {
				continue;
			}
			newFile = file;
		}
		if (expectedFilenameBeforeCall.equals(expectedFilenameAfterCall)) {
			assertEquals("new file has wrong name", expectedFilenameBeforeCall, newFile.getName()); 
		} else {
			assertTrue("new file has wrong name: " + newFile.getName() + "/" + expectedFilenameBeforeCall + "/" + expectedFilenameAfterCall, newFile.getName().equals(expectedFilenameBeforeCall) || newFile.getName().equals(expectedFilenameAfterCall));
		}
		
		byte[] zipFileBytes = FileUtils.readBinaryFromFile(newFile);
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 2, zipEntries.size());
		int found = 0;
		StringBuilder sb = new StringBuilder(100);
		for (ZipEntry zipEntry : zipEntries) {
			String filename = zipEntry.getName();
			sb.append(" " + filename);
			if (filename.equals(dest1.getName()) || filename.equals(dest2.getName())) {
				found++;
			}
		}
		assertEquals("zipEntries have wrong name(s):" + sb.toString(), 2, found);
	}

	@Test
	public void deleteOldDiagnostics_DiagnosticsDirDoesNotExist() throws Exception {
		// Note: nothing to validate; this test only increases test-coverage
		DiagnosticUtils.deleteOldDiagnostics();
	}

	@Test
	public void deleteOldDiagnostics_OneZipFile() throws Exception {
		File dest1 = KernelTestHelper.copyFileToTestLocation("diagnostics_2019-03-12_111308.zip", dirTestDataDiagnostics, diagnosticsDir);

		DiagnosticUtils.deleteOldDiagnostics();
		
		assertTrue("file must exist: " + dest1.getAbsolutePath(), dest1.exists() == true);
	}

	@Test
	public void deleteOldDiagnostics_TwoZipFile() throws Exception {
		File dest1 = KernelTestHelper.copyFileToTestLocation("diagnostics_2019-03-12_111308.zip", dirTestDataDiagnostics, diagnosticsDir);
		File dest2 = KernelTestHelper.copyFileToTestLocation("diagnostics_2019-02-26_121314.zip", dirTestDataDiagnostics, diagnosticsDir);

		DiagnosticUtils.deleteOldDiagnostics();
		
		assertTrue("file must exist: " + dest1.getAbsolutePath(), dest1.exists());
		assertFalse("file must be deleted: " + dest1.getAbsolutePath(), dest2.exists());
	}

	@Test
	public void getZippedFile_FileIsNull() throws Exception {
		// Note: nothing to validate; this test only increases test-coverage
		File file = null;
		DiagnosticUtils.getZippedFile(null, file, null,	true, 0);
	}

	@Test
	public void getZippedFile_FileDoesNotExist() throws Exception {
		// Note: nothing to validate; this test only increases test-coverage
		File file = new File(diagnosticsDir, "fileDoesNotExist");
		DiagnosticUtils.getZippedFile(null, file, null,	true, 0);
	}

	@Test
	public void getZippedFile_success() throws Exception {
		assertTrue("could not create directory " + diagnosticsDir.getAbsolutePath(), diagnosticsDir.mkdirs());

		File dataFile = new File(diagnosticsDir.getAbsolutePath(), "testData.txt");
		assertTrue("could not create file " + dataFile.getAbsolutePath(), dataFile.createNewFile());
		byte[] binaryData = "binaryData".getBytes();
		FileUtils.writeBinaryToFile(dataFile, binaryData);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED);
		String nodeId = "nodeId";
		long maxFileSize = 0; // unlimited
		boolean printErrorLog = true;

		DiagnosticUtils.getZippedFile(zipOutputStream, dataFile, nodeId, printErrorLog, maxFileSize);
		
		StreamUtils.close(zipOutputStream);
		byte[] zipFileBytes = baos.toByteArray();
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 1, zipEntries.size());
		String expectedZipEntryName = "nodeId_testData.txt";
		assertEquals("wrong name of zipEntry", expectedZipEntryName, zipEntries.get(0).getName());
		validateZipEntry(zipFileBytes, expectedZipEntryName, binaryData);
	}
	
	@Test
	public void getZippedFileWithoutSecrets_Tag() throws Exception {
		assertTrue("could not create directory " + diagnosticsDir.getAbsolutePath(), diagnosticsDir.mkdirs());

		File dataFile = new File(diagnosticsDir.getAbsolutePath(), "testData.txt");
		assertTrue("could not create file " + dataFile.getAbsolutePath(), dataFile.createNewFile());
		byte[] binaryData = ("<databaseEncryptionKey>SECRET_KEY</databaseEncryptionKey>\n" +
		"<anotherTag1>doesnot matter</anotherTag1>\n" +
		"<anotherTag2>doesnot matter</anotherTag2>").getBytes();
		FileUtils.writeBinaryToFile(dataFile, binaryData);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED);
		String nodeId = "nodeId";
		long maxFileSize = 0; // unlimited

		DiagnosticUtils.getZippedFileWithoutSecrets(zipOutputStream, dataFile, nodeId, maxFileSize, XMLElement.TAG,
				Arrays.asList("databaseEncryptionKey"));
		
		StreamUtils.close(zipOutputStream);
		byte[] zipFileBytes = baos.toByteArray();
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 1, zipEntries.size());
		String expectedZipEntryName = "nodeId_testData.txt";
		assertEquals("wrong name of zipEntry", expectedZipEntryName, zipEntries.get(0).getName());
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "<databaseEncryptionKey>*****</databaseEncryptionKey>");
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "<anotherTag1>doesnot matter</anotherTag1>");
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "<anotherTag2>doesnot matter</anotherTag2>");
	}
	
	@Test
	public void getZippedFileWithoutSecrets_Attribute() throws Exception {
		assertTrue("could not create directory " + diagnosticsDir.getAbsolutePath(), diagnosticsDir.mkdirs());

		File dataFile = new File(diagnosticsDir.getAbsolutePath(), "testData.txt");
		assertTrue("could not create file " + dataFile.getAbsolutePath(), dataFile.createNewFile());
		byte[] binaryData = ("<Connector keystorePass=\"123456\" attr1=\"someValue\" " +
		"attr2=\"someValue\"" +
		"attr3=\"someValue\"" +
		"truststorePass=\"123456\" />" ).getBytes();
		FileUtils.writeBinaryToFile(dataFile, binaryData);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED);
		String nodeId = "nodeId";
		long maxFileSize = 0; // unlimited

		DiagnosticUtils.getZippedFileWithoutSecrets(zipOutputStream, dataFile, nodeId, maxFileSize,
				XMLElement.ATTRIBUTE, Arrays.asList("keystorePass", "truststorePass"));
		
		StreamUtils.close(zipOutputStream);
		byte[] zipFileBytes = baos.toByteArray();
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 1, zipEntries.size());
		String expectedZipEntryName = "nodeId_testData.txt";
		assertEquals("wrong name of zipEntry", expectedZipEntryName, zipEntries.get(0).getName());
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "keystorePass=\"*****\"");
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "truststorePass=\"*****\"");
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "attr1=\"someValue\"");
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "attr2=\"someValue\"");
		validateZipEntryContains(zipFileBytes, expectedZipEntryName, "attr3=\"someValue\"");
	}

	/**The file's data will be truncated to the given maxFileSize.
	 * <br>Note: there will be a prefix (informing about the truncation) written to the zipped data!
	 * @throws Exception
	 */
	@Test
	public void getZippedFile_FileGetsTruncated() throws Exception {
		long maxFileSize = 30;
		byte[] binaryData = "12345678901234567890123456789012345678901234567890".getBytes(); // 50 characters; larger than maxFileSize

		assertTrue("could not create directory " + diagnosticsDir.getAbsolutePath(), diagnosticsDir.mkdirs());

		File dataFile = new File(diagnosticsDir.getAbsolutePath(), "testData.txt");
		assertTrue("could not create file " + dataFile.getAbsolutePath(), dataFile.createNewFile());
		FileUtils.writeBinaryToFile(dataFile, binaryData);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED);
		String nodeId = "nodeId";
		boolean printErrorLog = true;

		DiagnosticUtils.getZippedFile(zipOutputStream, dataFile, nodeId, printErrorLog, maxFileSize);

		StreamUtils.close(zipOutputStream);
		byte[] zipFileBytes = baos.toByteArray();
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 1, zipEntries.size());
		String expectedZipEntryName = "nodeId_testData.txt";
		assertEquals("wrong name of zipEntry", expectedZipEntryName, zipEntries.get(0).getName());

		// Note: there will be a prefix (informing about the truncation) written to the zipped data!
		String prefix = "Diagnostic file truncated. FileSize=" + dataFile.length() + ", FileTruncTo="
				+ maxFileSize + ", FileName=" + dataFile.getAbsolutePath();
		byte[] prefixData = prefix.getBytes();
		byte[] expectedData = new byte[(int) (prefixData.length + maxFileSize)];
		System.arraycopy(prefixData, 0, expectedData, 0, prefixData.length);
		System.arraycopy(binaryData, 0, expectedData, prefixData.length, (int) maxFileSize);
		validateZipEntry(zipFileBytes, expectedZipEntryName, expectedData);
	}

	@Test
	public void getZippedTomcatLogs_success() throws Exception {
		assertTrue("could not create directory " + diagnosticsDir.getAbsolutePath(), diagnosticsDir.mkdirs());

		// copy tomcat log files (ssms and configutil) to the position, where SSMS will search for them
		File fileLocalhost = KernelTestHelper.copyFileToTestLocation("localhost.2019-02-27.log", dirTestDataTomcatLogs, dirTomcatSsmsLogs);
		File fileCatalina = KernelTestHelper.copyFileToTestLocation("catalina.2019-02-27.log", dirTestDataTomcatLogs, dirTomcatSsmsLogs);
		File fileManager = KernelTestHelper.copyFileToTestLocation("manager.2019-02-27.log", dirTestDataTomcatLogs, dirTomcatCuLogs);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED);
		String nodeId = "nodeId";
		long maxFileSize = 0; // unlimited
		Date logDate = setupDate_2019_02_27(); // we collect logfiles of this special date

		DiagnosticUtils.getZippedTomcatLogs(zipOutputStream, nodeId, logDate, maxFileSize);
		StreamUtils.close(zipOutputStream);
		
		/* We can store as a file on disk for manual checks.
		String zipDatei = "beispiel.zip";
		FileOutputStream fileOutputStream = new FileOutputStream(zipDatei);
		baos.writeTo(fileOutputStream);
        File file = new File(zipDatei);
        System.out.println("The file was saved as: " + file.getAbsolutePath());
        */

		String[] expectedZipEntryNames = {"tomcat/ssms/nodeId_catalina.2019-02-27.log", "tomcat/ssms/nodeId_localhost.2019-02-27.log", "tomcat/configutil/nodeId_manager.2019-02-27.log"};
		int[] expectedLength = {(int) fileCatalina.length(), (int) fileLocalhost.length(), (int) fileManager.length()};
		KernelTestHelper.validateZipEntriesNameAndLength(baos.toByteArray(), 3, expectedZipEntryNames, expectedLength);
	}

	@Test
	public void getZippedLog() throws Exception {
		// Note: nothing to validate; this test only increases test-coverage
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);

		DiagnosticUtils.getZippedLog(zipOutputStream, "nodeId", new Date(), 0);
		StreamUtils.close(zipOutputStream);
	}

	@Test
	public void getZippedDataAsFile_success() throws Exception {
		assertTrue("could not create directory " + diagnosticsDir.getAbsolutePath(), diagnosticsDir.mkdirs());

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
		zipOutputStream.setLevel(Deflater.BEST_SPEED);
		byte[] data = "data getZippedDataAsFile_success".getBytes();
		String filename = "asm" + DiagnosticUtils.settingsAppendix;
		String nodeId = "nodeId";

		DiagnosticUtils.getZippedDataAsFile(zipOutputStream, data, filename, nodeId);
		StreamUtils.close(zipOutputStream);

		byte[] zipFileBytes = baos.toByteArray();
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 1, zipEntries.size());
		String expectedZipEntryName = "nodeId_asm_settings.xml";
		assertEquals("wrong name of zipEntry", expectedZipEntryName, zipEntries.get(0).getName());
		validateZipEntry(zipFileBytes, expectedZipEntryName, data);
	}

	@Test
	public void getSettingsXML() throws Exception {
		KernelSettingsMaster kernelSettings = new KernelSettingsMaster();
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setAddressBookTimeoutRead(123);

		byte[] data = DiagnosticUtils.getSettingsXML(kernelSettings);
		
		// create xml from data and validate some fields
		KernelSettings out = (KernelSettings) KernelTestHelper.unmarshall(new String(data, StandardCharsets.UTF_8), KernelSettingsMaster.class);
		assertEquals("wrong LogLevel", kernelSettings.getLogLevel(), out.getLogLevel());
		assertEquals("wrong state", true, out.isEnableOperatorCredentialAuthentication());
		assertEquals("wrong online", 123, out.getAddressBookTimeoutRead());
	}

	@Test
	public void getSsmsNode_SetSsmsNodesIsNull() throws Exception {
		Set<SsmsNode> set = null;
		SsmsNode out = DiagnosticUtils.getSsmsNode(set, "nodeId", SsmsNodeType.MGT);
		assertNull("null expected", out);
	}

	@Test
	public void getSsmsNode_NodeIdIsNull() throws Exception {
		SsmsNode ssmsNode = KernelTestHelper.setupSsmsNodeSimple("nodeId", SsmsNodeType.MGT);
		Set<SsmsNode> set = new HashSet<SsmsNode>();
		set.add(ssmsNode);
		SsmsNode out = DiagnosticUtils.getSsmsNode(set, null, SsmsNodeType.MGT);
		assertNull("null expected", out);
	}

	@Test
	public void getSsmsNode_NodeIdIsEmpty() throws Exception {
		SsmsNode ssmsNode = KernelTestHelper.setupSsmsNodeSimple("nodeId", SsmsNodeType.MGT);
		Set<SsmsNode> set = new HashSet<SsmsNode>();
		set.add(ssmsNode);
		SsmsNode out = DiagnosticUtils.getSsmsNode(set, "", SsmsNodeType.MGT);
		assertNull("null expected", out);
	}

	@Test
	public void getSsmsNode_NodeTypeIsNull() throws Exception {
		SsmsNode ssmsNode = KernelTestHelper.setupSsmsNodeSimple("nodeId", SsmsNodeType.MGT);
		Set<SsmsNode> set = new HashSet<SsmsNode>();
		set.add(ssmsNode);
		SsmsNode out = DiagnosticUtils.getSsmsNode(set, "nodeId", null);
		assertNull("null expected", out);
	}

	@Test
	public void getSsmsNode_SetSsmsNodesIsEmpty() throws Exception {
		Set<SsmsNode> set = new HashSet<SsmsNode>();
		SsmsNode out = DiagnosticUtils.getSsmsNode(set, "nodeId", SsmsNodeType.MGT);
		assertNull("null expected", out);
	}

	@Test
	public void getSsmsNode_NotFound() throws Exception {
		SsmsNode ssmsNode = KernelTestHelper.setupSsmsNodeSimple("nodeId", SsmsNodeType.MGT);
		Set<SsmsNode> set = new HashSet<SsmsNode>();
		set.add(ssmsNode);
		SsmsNode out = DiagnosticUtils.getSsmsNode(set, "nodeIdNotContained", SsmsNodeType.MGT);
		assertNull("null expected", out);
	}

	@Test
	public void getSsmsNode_Found() throws Exception {
		String nodeId = "nodeId";
		SsmsNodeType type = SsmsNodeType.MGT;
		SsmsNode ssmsNode = KernelTestHelper.setupSsmsNodeSimple(nodeId, type);
		Set<SsmsNode> set = new HashSet<SsmsNode>();
		set.add(ssmsNode);
		SsmsNode ssmsNodeFound = DiagnosticUtils.getSsmsNode(set, nodeId, type);
		assertNotNull("ssmsNodeFound must be found", ssmsNodeFound);
		assertEquals("wrong nodeId", nodeId, ssmsNodeFound.getNodeID());
		assertEquals("wrong type", type, ssmsNodeFound.getNodeType());
	}

	@Test
	public void kernelVersions2schemaVersions_ListIsEmpty() {
		List<KernelVersion> kernelVersions = new ArrayList<>();
		List<SchemaVersion> schemaVersions =  DiagnosticUtils.kernelVersions2schemaVersions(kernelVersions);
		assertEquals("wrong size", 0, schemaVersions.size());
	}

	@Test
	public void kernelVersions2schemaVersions() {
		String key1 = "key1";
		String version1 = "version1";
		String key2 = "key2";
		String version2 = "version2";
		KernelVersion kernelVersion1 = KernelTestHelper.setupKernelVersion(key1, version1);
		KernelVersion kernelVersion2 = KernelTestHelper.setupKernelVersion(key2, version2);

		List<KernelVersion> kernelVersions = new ArrayList<>();
		kernelVersions.add(kernelVersion1);
		kernelVersions.add(kernelVersion2);

		List<SchemaVersion> schemaVersions =  DiagnosticUtils.kernelVersions2schemaVersions(kernelVersions);
		assertEquals("wrong size", 2, schemaVersions.size());
	}

	@Test
	public void databaseDiagnostics_success(){
		DatabaseDiagnostics databaseDiagnostics = new DatabaseDiagnostics();
		String databaseType = "DB_TYPE";
		databaseDiagnostics.setDatabaseType(databaseType);
		databaseDiagnostics.setSchemaVersions(null);
		List<SchemaVersion> schemaVersions = databaseDiagnostics.getSchemaVersions();
		assertEquals(databaseType, databaseDiagnostics.getDatabaseType() );
		Assert.assertNull(schemaVersions);
		Assert.assertEquals(databaseType, databaseDiagnostics.getDatabaseType() );
	}

	@Test
	public void diagnosticsEvent_success(){
		DiagnosticsEvent diagnosticsEvent = new DiagnosticsEvent(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED);
		Assert.assertEquals(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, diagnosticsEvent.getDiagnosticsEventType());
		Assert.assertEquals(0, diagnosticsEvent.getProgressValue());
		Assert.assertEquals(0, diagnosticsEvent.getProgressMin());
		Assert.assertEquals(0, diagnosticsEvent.getProgressMax());
		Assert.assertEquals("", diagnosticsEvent.getCurrentNode());
		String currentNode = "CN#A";
		diagnosticsEvent.setCurrentNode(currentNode);
		Assert.assertEquals(currentNode, diagnosticsEvent.getCurrentNode());
		diagnosticsEvent = new DiagnosticsEvent(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, currentNode);
		Assert.assertEquals(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, diagnosticsEvent.getDiagnosticsEventType());
		Assert.assertEquals(0, diagnosticsEvent.getProgressValue());
		Assert.assertEquals(currentNode, diagnosticsEvent.getCurrentNode());
		int progressValue = 10;
		diagnosticsEvent = new DiagnosticsEvent(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, progressValue);
		Assert.assertEquals(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, diagnosticsEvent.getDiagnosticsEventType());
		Assert.assertEquals(progressValue, diagnosticsEvent.getProgressValue());
		Assert.assertEquals("", diagnosticsEvent.getCurrentNode());
		int progressMin = 100;
		int progressMax = 200;
		diagnosticsEvent = new DiagnosticsEvent(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, progressMin, progressMax);
		Assert.assertEquals(DiagnosticsEvent.DiagnosticsEventType.PROGRESS_CHANGED, diagnosticsEvent.getDiagnosticsEventType());
		Assert.assertEquals(0, diagnosticsEvent.getProgressValue());
		Assert.assertEquals("", diagnosticsEvent.getCurrentNode());
		Assert.assertEquals(progressMin, diagnosticsEvent.getProgressMin());
		Assert.assertEquals(progressMax, diagnosticsEvent.getProgressMax());
		diagnosticsEvent.setProgressMin(progressMin*10);
		Assert.assertEquals(progressMin*10, diagnosticsEvent.getProgressMin());
		diagnosticsEvent.setProgressMax(progressMax*10);
		Assert.assertEquals(progressMax*10, diagnosticsEvent.getProgressMax());
		diagnosticsEvent.setProgressValue(progressValue*10);
		Assert.assertEquals(progressValue*10, diagnosticsEvent.getProgressValue());
	}

	@Test
	public void check_complex_entities(){
		ModuleData moduleData = new ModuleData();
		moduleData.setSettings(null);
		moduleData.setSomeData(null);
		Assert.assertEquals(null, moduleData.getSettings());
		Assert.assertEquals(null, moduleData.getSomeData());
		NodeDiagnostics nodeDiagnostics = new NodeDiagnostics();
		nodeDiagnostics.setModuleDiagnostics(null);
		Assert.assertEquals(null, nodeDiagnostics.getModuleDiagnostics());
		nodeDiagnostics.setDatabaseDiagnostics(null);
		Assert.assertEquals(null, nodeDiagnostics.getDatabaseDiagnostics());
		SchemaVersion schemaVersion = new SchemaVersion();
		schemaVersion.setSchema(null);
		Assert.assertEquals(null,schemaVersion.getSchema());
		schemaVersion.setVersion(null);
		Assert.assertEquals(null,schemaVersion.getVersion());
	}

	@Test
	public void moduleDiagnostics_success(){
		ModuleDiagnostics moduleDiagnostics = new ModuleDiagnostics();
		String moduleId = "moduleId";
		moduleDiagnostics.setModuleId(moduleId);
		Assert.assertEquals(moduleId, moduleDiagnostics.getModuleId());
		ModuleInformation moduleInformation = new ModuleInformation();
		moduleDiagnostics.setModuleInformation(moduleInformation);
		Assert.assertEquals(moduleInformation, moduleDiagnostics.getModuleInformation());
		ModuleData moduleData = new ModuleData();
		moduleDiagnostics.setData(moduleData);
		Assert.assertEquals(moduleData, moduleDiagnostics.getData());
	}

	private void deleteDirectories() throws IOException {
		if (diagnosticsDir != null && diagnosticsDir.exists()) {
			FileUtils.deleteNonEmptyDirectory(diagnosticsDir, true);
		}

		if (dirTomcatSsmsLogs != null && dirTomcatSsmsLogs.exists()) {
			FileUtils.deleteNonEmptyDirectory(dirTomcatSsmsLogs, true);
		}
		if (dirTomcatCuLogs != null && dirTomcatCuLogs.exists()) {
			FileUtils.deleteNonEmptyDirectory(dirTomcatCuLogs, true);
		}
	}

	private void validateZipEntry_NodeDiagnostics(byte[] zipFileBytes, String entryName, String nodeId, boolean online,
			String ssmsNodeStateName, String ssmsNodeTypeName, String internalUrl, String externalUrl)
			throws Exception {
		ByteArrayOutputStream bos = null;
		ZipInputStream zipInputStream = null;
		byte[] buffer = new byte[1024];
		int read = 0;

		try {
			zipInputStream = new ZipInputStream(new ByteArrayInputStream(zipFileBytes));
			
			ZipEntry zipEntry;
			while ((zipEntry = zipInputStream.getNextEntry()) != null) {
				
				if (entryName.equals(zipEntry.getName()) == false) {
					continue;
				}

				while ((read = zipInputStream.read(buffer, 0, buffer.length)) > 0) {
					bos = new ByteArrayOutputStream();
					bos.write(buffer, 0, read);
					byte[] zipEntryData = bos.toByteArray();

					String xml = new String(zipEntryData, StandardCharsets.UTF_8);
					NodeDiagnostics nodeDiagnosticsFromZip = (NodeDiagnostics) KernelTestHelper.unmarshall(xml, NodeDiagnostics.class);
					assertEquals("wrong nodeId", nodeId, nodeDiagnosticsFromZip.getNodeId());
					assertEquals("wrong state", ssmsNodeStateName, nodeDiagnosticsFromZip.getState());
					assertEquals("wrong online", online, nodeDiagnosticsFromZip.isOnline());
					assertEquals("wrong nodeType", ssmsNodeTypeName, nodeDiagnosticsFromZip.getNodeType());
					assertEquals("wrong InternalUrl", internalUrl, nodeDiagnosticsFromZip.getInternalUrl());
					assertEquals("wrong ExternalUrl", externalUrl, nodeDiagnosticsFromZip.getExternalUrl());
					return;
				}
			}
		} finally {
			zipInputStream.closeEntry();
			StreamUtils.close(bos);
		}
	}

	private void validateZipEntry(byte[] zipFileBytes, String entryName, byte[] binaryData) throws Exception {
		ZipInputStream zis = null;
		byte[] buffer = new byte[1024];
		int read = 0;
		ZipEntry zipEntry;
		ByteArrayOutputStream bos = null;
		
		try {
			zis = new ZipInputStream(new ByteArrayInputStream(zipFileBytes));
			while ((zipEntry = zis.getNextEntry()) != null) {
				if (entryName.equals(zipEntry.getName()) == false) {
					continue;
				}
				while ((read = zis.read(buffer, 0, buffer.length)) > 0) {
					bos = new ByteArrayOutputStream();
					bos.write(buffer, 0, read);
					byte[] contentRead = bos.toByteArray();

					assertArrayEquals("read data are wrong", binaryData, contentRead);
					return;
				}
			}
			fail("no zipEntry found with name=" + entryName);
		} finally {
			StreamUtils.close(bos);
			StreamUtils.close(zis);
		}
	}
	
	private void validateZipEntryContains(byte[] zipFileBytes, String entryName, String expectedString) throws IOException {
		ZipInputStream zis = null;
		byte[] buffer = new byte[1024];
		int read = 0;
		ZipEntry zipEntry;
		ByteArrayOutputStream bos = null;
		
		try {
			zis = new ZipInputStream(new ByteArrayInputStream(zipFileBytes));
			while ((zipEntry = zis.getNextEntry()) != null) {
				if (entryName.equals(zipEntry.getName()) == false) {
					continue;
				}
				while ((read = zis.read(buffer, 0, buffer.length)) > 0) {
					bos = new ByteArrayOutputStream();
					bos.write(buffer, 0, read);
					byte[] contentRead = bos.toByteArray();
					
					String content = new String(contentRead);

					assertTrue("read data are wrong", content.contains(expectedString));
					return;
				}
			}
			fail("no zipEntry found with name=" + entryName);
		} finally {
			StreamUtils.close(bos);
			StreamUtils.close(zis);
		}
		
	}

	private Date setupDate_2019_02_27() {
		Calendar cal = GregorianCalendar.getInstance();
		cal.set(2019, 1, 27);
		return cal.getTime();
	}


}
