package com.kobil.ssms.kernel.logic.logic.diagnostics;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.appender.RollingFileAppender;

import com.kobil.ssms.kernel.logic.entity.KernelVersion;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.settings.Kgui;
import com.kobil.ssms.kernel.logic.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.ssms.kernel.logic.logic.util.StringUtils;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;
import com.kobil.utils.FileUtils;

/**
 * Utils for creating diagnostics.
 * 
 * @author Roman Trenda
 */
public class DiagnosticUtils {


	private static final Logger logger = LogManager.getLogger(DiagnosticUtils.class);
	
	private static final String LOG_FILE_APPENDER = "Rolling";
	private static final String LOG_FILE_EXTENSION = ".log";
	private static final String LOG_FILE_DATE_PATTERN = ".yyyy-MM-dd";

	private static final String diagnosticsDirectory = "diagnostics";
	private static final String diagnosticZipFileAppendix = ".zip";
	private static final String mergedDiagnosticsFile = "diagnostics";
	public static final String diagnosticsAppendix = "_diagnostics.xml";
	public static final String settingsAppendix = "_settings.xml";
	
	public enum XMLElement {
		ATTRIBUTE,
		TAG
	}
	

	/**
	 * Saves the zipped diagnostics data file in the diagnostics directory.
	 * 
	 * @param diagnostics	The diagnostic data.
	 * @param fileName		The zip file name.
	 * 
	 * @return false in case of an error occurred; otherwise true
	 */
	public static boolean saveDiagnostics(final byte[] diagnostics, final String fileName) {
		// create the diagnostics directory
		File zipFilePath = new File(SettingsProducer.getSsmsHome().getAbsolutePath() + "/" + diagnosticsDirectory);
		if (!zipFilePath.exists() && !zipFilePath.mkdirs()) {
			logger.warn("Creating diagnostics directory " + zipFilePath + " failed, can not save diagnostics.");
			return false;
		}

		// set the zip file name
		String zipFileName = zipFilePath.getAbsolutePath() + "/" + fileName + diagnosticZipFileAppendix;

		FileOutputStream fileOutputStream = null;

		// write the diagnostics to the zip file
		try {
			fileOutputStream = new FileOutputStream(zipFileName);
			fileOutputStream.write(diagnostics);
		} catch (IOException e) {
			logger.warn("Could not save file [" + zipFileName + "]:", e);
			return false;
		} finally {
			StreamUtils.close(fileOutputStream);
		}

		logger.info("Saved diagnostics file " + zipFileName + ".");

		return true;
	}

	/**
	 * Creates one diagnostics file from several files.
	 *
	 * @return false in case of an error occurred; otherwise true
	 */
	public static boolean mergeDiagnosticFiles() {
		// get the diagnostics directory
		File zipFilePath = new File(SettingsProducer.getSsmsHome().getAbsolutePath() + "/" + diagnosticsDirectory);
		if (!zipFilePath.exists()) {
			logger.warn("Can not merge diagnostics, diagnostics directory [" + zipFilePath + "] is missing.");
			return false;
		}

		SimpleDateFormat dateAppendixFormat = new SimpleDateFormat("_yyyy-MM-dd_HHmmss");

		// set the zip file name
		String zipFileName = mergedDiagnosticsFile + dateAppendixFormat.format(new Date()) + diagnosticZipFileAppendix;
		String zipFileNameWithPath = zipFilePath.getAbsolutePath() + "/" + zipFileName;

		logger.info("Creating diagnostics result file " + zipFileNameWithPath + ".");

		// write the diagnostics to the zip file
		ZipOutputStream zipOutputStream = null;
		try {
			zipOutputStream = new ZipOutputStream(new FileOutputStream(zipFileNameWithPath));

			// get all diagnostic files
			for (final File fileEntry : zipFilePath.listFiles()) {
				if (fileEntry.getName().startsWith(mergedDiagnosticsFile)) {
					continue;
				}

				FileInputStream fileInputStream = null;
				byte[] bFile = new byte[(int) fileEntry.length()];

				try {
					fileInputStream = new FileInputStream(fileEntry);
					fileInputStream.read(bFile);
				} finally {
					StreamUtils.close(fileInputStream);
				}

				zipOutputStream.putNextEntry(new ZipEntry(fileEntry.getName()));
				zipOutputStream.write(bFile);
				logger.info("File added to diagnostics: " + fileEntry.getName());

				boolean flag = fileEntry.delete();
				assert (flag);
				if (flag == false) {
					logger.info("Could not delete file: " + fileEntry.getAbsolutePath());
				}
			}

		} catch (IOException e) {
			logger.warn("Could not create zip file:", e);
			return false;
		} finally {
			StreamUtils.close(zipOutputStream);
		}

		logger.info("Created diagnostics result file " + zipFileNameWithPath + ".");
		return true;
	}

	/**
	 * Gets the latest created diagnostics file.
	 * 
	 * @return	The latest created diagnostics file.
	 */
	public static File getLatestCreatedDiagnostics() {
		// get the diagnostics directory
		File zipFile = new File(SettingsProducer.getSsmsHome().getAbsolutePath() + "/" + diagnosticsDirectory);
		if (zipFile.exists() == false) {
			logger.info("zipFile does not exist: " + zipFile.getAbsolutePath());
			return null;
		}

		File latestDiagnosticsFile = null;

		for (final File fileEntry : zipFile.listFiles()) {
			String fileName = fileEntry.getName();
			if (!fileName.startsWith(mergedDiagnosticsFile) || !fileName.endsWith(diagnosticZipFileAppendix)) {
				continue;
			}

			if (latestDiagnosticsFile == null) {
				latestDiagnosticsFile = fileEntry;
			}

			if (latestDiagnosticsFile.getName().compareTo(fileName) < 0) {
				latestDiagnosticsFile = fileEntry;
			}
		}

		return latestDiagnosticsFile;
	}

	/**
	 * Deletes all created diagnostic files except the latest.
	 */
	public static void deleteOldDiagnostics() {
		logger.info("delete old diagnostics files");

		File latestDiagnostics = getLatestCreatedDiagnostics();

		if (latestDiagnostics == null) {
			return;
		}

		File zipFilePath = new File(SettingsProducer.getSsmsHome().getAbsolutePath() + "/" + diagnosticsDirectory);

		for (final File fileEntry : zipFilePath.listFiles()) {
			if (fileEntry.getName().equals(latestDiagnostics.getName())) {
				continue;
			}

			boolean flag = fileEntry.delete();
			assert (flag);
			if (flag == false) {
				logger.info("Could not delete file: " + fileEntry.getAbsolutePath());
			}
		}
	}

	/**
	 * Writes {@link NodeDiagnostics} to a zipOutputStream. 
	 * 
	 * @param zipOutputStream	The zip output stream to which this data shall be added.
	 * @param fileName			The file name of the data inside the zipped data bytes.
	 * @param nodeDiagnostics	The {@link NodeDiagnostics}.
	 * 
	 * @throws IOException
	 */
	public static void getZippedNodeDiagnostics(final ZipOutputStream zipOutputStream, final String fileName,
			final NodeDiagnostics nodeDiagnostics) throws IOException {
		zip(zipOutputStream, fileName, createNodeDiagnosticsXML(nodeDiagnostics));
	}

	/**
	 * Zips a byte array. 
	 * 
	 * @param zipOutputStream	The zip output stream to which this data shall be added.
	 * @param fileName			The file name of the data inside the zipped data bytes.
	 * @param data				The data.
	 * 
	 * @throws IOException
	 */
	private static void zip(final ZipOutputStream zipOutputStream, final String fileName, final byte[] data)
			throws IOException {
		ZipEntry zipEntry = new ZipEntry(fileName);
		zipOutputStream.putNextEntry(zipEntry);
		zipOutputStream.write(data);
		zipOutputStream.closeEntry();
	}

	/**Adds the ssms log file to a zip output stream. 
	 * @param zipOutputStream	The zip output stream to which this data shall be added.
	 * @param nodeId			The nodeId to which this data belongs.
	 * @param logDate			The date when the log file was created.
	 * @param maxFileSize		Maximum file size. If a file is larger than this value, it will be truncated.
	 */
	public static void getZippedLog(final ZipOutputStream zipOutputStream, final String nodeId, final Date logDate,
			final long maxFileSize) {
		try {
			org.apache.logging.log4j.core.Logger loggerImpl = (org.apache.logging.log4j.core.Logger) logger;
			RollingFileAppender appender = (RollingFileAppender) loggerImpl.getAppenders().get(LOG_FILE_APPENDER);

			if (appender != null && logDate != null) {
				String logFileName = (appender).getFileName();

				if (logFileName.endsWith(LOG_FILE_EXTENSION)) {
					logFileName = logFileName.substring(0, logFileName.length() - LOG_FILE_EXTENSION.length());
				}

				SimpleDateFormat ssmsLogFileDateAppendixFormat = new SimpleDateFormat(LOG_FILE_DATE_PATTERN);
				String logDateNowString = ssmsLogFileDateAppendixFormat.format(new Date());
				String logDateString = ssmsLogFileDateAppendixFormat.format(logDate);
				String ssmsLogFileDateAppendix = logDateString.equals(logDateNowString) ? "" : logDateString;

				File logFile = new File(logFileName + ssmsLogFileDateAppendix + LOG_FILE_EXTENSION);

				// get log file from today
				getZippedFile(zipOutputStream, logFile, nodeId, true, maxFileSize);
			} else {
				logger.warn(
						"Could not get SSMS log file(s). The logger's configuration file does not have the correct appender name ["
								+ LOG_FILE_APPENDER + "] configured");
			}
		} catch (Exception e) {
			logger.warn("Error while getting SSMS log file(s): " + e);
		}
	}

	/**
	 * Adds a file to a zip output stream.
	 * @param zipOutputStream	The zip output stream to which the file's data shall be added.
	 * @param file				The file to be added to the zipOutputStream.
	 * @param nodeId			The nodeId to which this data belongs.
	 * @param printErrorLog		If file does not exist, this will be logged with level 'warn' in case of true, otherwise level will be 'trace'
	 * @param maxFileSize		Maximum file size. If a file is larger than this value, it will be truncated.
	 */
	public static void getZippedFile(final ZipOutputStream zipOutputStream, final File file, final String nodeId,
			final boolean printErrorLog, final long maxFileSize) {
		getZippedFile(zipOutputStream, false, null, file, nodeId, printErrorLog, maxFileSize);
	}

	/**Adds a file to a zip output stream. 
	 * @param zipOutputStream	The zip output stream to which the file's data shall be added.
	 * @param createSubDir		If true, a subdirectory is added, the subDir parameter defines the directory name. 
	 * @param subDir	 		If not null, the file will be added to this subdirectory.
	 * @param file				The file to be added to the zipOutputStream.
	 * @param nodeId			The nodeId to which this data belongs.
	 * @param printErrorLog		If file does not exist, this will be logged with level 'warn' in case of true, otherwise level will be 'trace'
	 * @param maxFileSize		Maximum file size. If a file is larger than this value, it will be truncated.
	 */
	public static void getZippedFile(final ZipOutputStream zipOutputStream, final boolean createSubDir,
			final String subDir, final File file, final String nodeId, final boolean printErrorLog,
			final long maxFileSize) {
		if (file == null) {
			return;
		}

		String fileName = file.getName();

		if (!file.exists()) {
			if (printErrorLog) {
				logger.warn("Could not zip file [" + fileName + "]. File does not exist.");
			} else {
				logger.trace("Could not zip file [" + fileName + "]. File does not exist.");
			}

			return;
		}

		logger.info("Generating zipped file: " + fileName);

		try {
			String subdirToCreate = subDir;
			if (subdirToCreate != null) {
				if (createSubDir) {
					ZipEntry zipEntry = new ZipEntry(subdirToCreate);
					zipOutputStream.putNextEntry(zipEntry);
				}

				subdirToCreate = subdirToCreate + "/";
			} else {
				subdirToCreate = "";
			}

			ZipEntry zipEntry = new ZipEntry(subdirToCreate + nodeId + "_" + fileName);
			zipOutputStream.putNextEntry(zipEntry);

			// read file
			RandomAccessFile randomAccessFile = null;
			try {

				if (maxFileSize > 0 && file.length() > maxFileSize) {
					String msg = "Diagnostic file truncated. FileSize=" + file.length() + ", FileTruncTo="
							+ maxFileSize + ", FileName=" + file.getAbsolutePath();
					logger.warn(msg);
					zipOutputStream.write(msg.getBytes(StandardCharsets.UTF_8));
					randomAccessFile = new RandomAccessFile(file, "r");
					randomAccessFile.seek(file.length() - maxFileSize);

				} else {
					randomAccessFile = new RandomAccessFile(file, "r");
				}

				byte[] buffer = new byte[1024 * 8];

				int len;
				while ((len = randomAccessFile.read(buffer)) > 0) {
					zipOutputStream.write(buffer, 0, len);
				}
			} finally {
				try {
					randomAccessFile.close();
				} catch (Exception exp) {
					logger.warn("Exception while zipping file [" + file.getAbsolutePath() + "].", exp);
				}
			}

			zipOutputStream.closeEntry();
		} catch (IOException e) {
			logger.warn("Could not zip file: " + e.getMessage(), e);
			return;
		}

		logger.info("Generated zipped file: " + fileName);
	}

	/**
	 * Adds a file to a zip output stream. 
	 * 
	 * @param zipOutputStream	The zip output stream to which this data shall be added.
	 * @param data				The data to be zipped.
	 * @param fileName			The file name where the data shall be put in.
	 * @param nodeId			The nodeId to which this data belongs.
	 */
	public static void getZippedDataAsFile(final ZipOutputStream zipOutputStream, final byte[] data,
			final String fileName, final String nodeId) {
		if (data == null) {
			return;
		}

		logger.info("Generating zipped file: " + fileName);

		try {
			ZipEntry zipEntry = new ZipEntry(nodeId + "_" + fileName);
			zipOutputStream.putNextEntry(zipEntry);

			zipOutputStream.write(data);

			zipOutputStream.closeEntry();
		} catch (IOException e) {
			logger.warn("Could not zip data: " + e.getMessage(), e);
			return;
		}

		logger.info("Generated zipped file " + fileName);
	}

	/**
	 * Creates XML data for a given {@link NodeDiagnostics}.
	 * 
	 * @param nodeDiagnostics	The {@link NodeDiagnostics}.
	 * 
	 * @return	XML data as byte array.
	 */
	public static byte[] createNodeDiagnosticsXML(final NodeDiagnostics nodeDiagnostics) {
		return marshall(nodeDiagnostics);
	}

	/**
	 * Creates XML data for a given module settings.
	 * 
	 * @param moduleSettings	The settings class.
	 * 
	 * @return	XML data as byte array.
	 */
	public static <T> byte[] getSettingsXML(ModuleSettings moduleSettings) {
		ModuleSettings moduleSettingsTo;
		try {
			moduleSettingsTo = (ModuleSettings) moduleSettings.clone();
		} catch (CloneNotSupportedException e1) {
			return null;
		}

		Class<?> objectClass = moduleSettingsTo.getClass();
		int modifiers;
		for (Field field : objectClass.getDeclaredFields()) {
			modifiers = field.getModifiers();
			if (Modifier.isStatic(modifiers) || (Modifier.isFinal(modifiers)) || (Modifier.isTransient(modifiers))) {
				continue;
			}
			field.setAccessible(true);
			Class<?> cls = field.getType();
			if (cls.equals(String.class)) {
				Kgui kgui = field.getAnnotation(Kgui.class);
				if (kgui != null && kgui.password()) {
					try {
						field.set(moduleSettingsTo, "****");
					} catch (Exception e) {
						logger.warn("Could not write hidden password: " + e.getMessage(), e);
					}
				}
			}
		}
		return marshall(moduleSettingsTo);
	}

	/**
	 * Marshalls a jaxb object and returns the resulted XML as byte array..
	 * 
	 * @param marshallObject	The jaxb object to be marshalled. 
	 *  
	 * @return	XML data as byte array.
	 */
	private static byte[] marshall(final Object marshallObject) {
		ByteArrayOutputStream baos = null;

		try {
			baos = new ByteArrayOutputStream();

			JAXBContext jc = JAXBContext.newInstance(marshallObject.getClass());
			Marshaller marshaller = jc.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			marshaller.marshal(marshallObject, baos);

			return baos.toByteArray();
		} catch (JAXBException e) {
			logger.warn("Could not marshall data:", e);
			return null;
		} finally {
			StreamUtils.close(baos);
		}
	}

	/**
	 * Converts a list of {@link KernelVersion} to a list of {@link SchemaVersion}
	 *  
	 * @param kernelVersions	The list of {@link KernelVersion}.
	 * 
	 * @return	A list of {@link SchemaVersion}.
	 */
	public static List<SchemaVersion> kernelVersions2schemaVersions(final List<KernelVersion> kernelVersions) {
		assert kernelVersions != null : "kernelVersions must not be null";
		
		List<SchemaVersion> schemaVersions = new ArrayList<SchemaVersion>();
		
		for (KernelVersion kernelVersion : kernelVersions) {
			SchemaVersion schemaVersion = new SchemaVersion();
			schemaVersion.setSchema(kernelVersion.getKey());
			schemaVersion.setVersion(kernelVersion.getVersion());

			schemaVersions.add(schemaVersion);
		}

		return schemaVersions;
	}

	/**
	 * Finds the matching {@link SsmsNode} in a list of {@link SsmsNode}.
	 * 
	 * @param ssmsNodes	The list of {@link SsmsNode}.
	 * @param nodeId	The node id to search for.
	 * @param nodeType	The node type to search for.
	 * 
	 * @return	The matching {@link SsmsNode} or null if none was found.
	 * 
	 * @throws LogicLayerException
	 */
	public static SsmsNode getSsmsNode(final Set<SsmsNode> ssmsNodes, final String nodeId, final SsmsNodeType nodeType)
			throws LogicLayerException {
		if (ssmsNodes == null || nodeId == null) {
			return null;
		}

		for (SsmsNode ssmsNode : ssmsNodes) {
			if (nodeId.equals(ssmsNode.getNodeID()) && nodeType == ssmsNode.getNodeType()) {
				return ssmsNode;
			}
		}

		return null;
	}

	/**
	 * Adds the SSMS and CU tomcat log files to a zip output stream.  
	 * 
	 * @param zipOutputStream	The zip output stream to which this data shall be added.
	 * @param nodeID			The nodeId to which this data belongs.
	 * @param logDate			The date when the log file was created. If null, the current time will be used.
	 * @param maxFileSize		Maximum file size. If data is larger than this value, it will be truncated.
	 */
	public static void getZippedTomcatLogs(final ZipOutputStream zipOutputStream, final String nodeID,
			final Date logDate, final long maxFileSize) {
		// get the log date String of the log files
		Date logFileDate = logDate;

		if (logFileDate == null) {
			logFileDate = GregorianCalendar.getInstance().getTime();
		}

		SimpleDateFormat ssmsLogFileDateAppendixFormat = new SimpleDateFormat(LOG_FILE_DATE_PATTERN);

		String logFileDateString = ssmsLogFileDateAppendixFormat.format(logFileDate);

		// get the SSMS tomcat logs
		getZippedTomcatLogs(zipOutputStream, "/logs/tomcat/ssms/", "tomcat/ssms", nodeID, logFileDateString,
				maxFileSize);

		// get the CU tomcat logs
		getZippedTomcatLogs(zipOutputStream, "/logs/tomcat/configutil/", "tomcat/configutil", nodeID,
				logFileDateString, maxFileSize);
	}

	/**
	 * Adds the tomcat log files from a directory to a zip output stream.  
	 * 
	 * @param zipOutputStream		The zip output stream to which this data shall be added.
	 * @param logDir				The directory where to search for the log files.
	 * @param zipSubDir				An optional sub directory where the log files shall be added to the zip file. 
	 * @param nodeID				The nodeId to which this data belongs.
	 * @param logFileDateString		The date when the log file was created.
	 * @param maxFileSize			Maximum file size. If data is larger than this value, it will be truncated.
	 */
	private static void getZippedTomcatLogs(final ZipOutputStream zipOutputStream, final String logDir,
			final String zipSubDir, final String nodeID, final String logFileDateString, final long maxFileSize) {
		// get all files from the tomcat log directory which contain the log date and ".log"
		String tomcatLogDirectory = SettingsProducer.getSsmsHome() + logDir;

		File dir = new File(tomcatLogDirectory);

		if (dir.isDirectory() == false) {
			logger.info("No Tomcat logfiles found in directory [" + tomcatLogDirectory + "]");
			return;
		}

		String[] filteredFileList = dir.list(new DiagnosticFileFilter(logFileDateString + ".log"));

		// add all found files to the diagnostics
		if (filteredFileList != null) {
			for (String fileName : filteredFileList) {
				File logFile = new File(tomcatLogDirectory + fileName);
				DiagnosticUtils.getZippedFile(zipOutputStream, false, zipSubDir, logFile, nodeID, true, maxFileSize);
			}
		}
	}

	public static void getZippedFileWithoutSecrets(ZipOutputStream zipOutputStream, File fileOriginal, String nodeID,
			long maxFileSize, XMLElement tag, List<String> secretParameters) {
		if (fileOriginal == null) {
			return;
		}

		String fileName = fileOriginal.getName();

		if (fileOriginal.exists() == false) {
			logger.warn("Could not zip file [" + fileName + "]. File does not exist.");
			return;
		}

		logger.info("Generating zipped file: " + fileName);
		
		File copiedFile = new File(SettingsProducer.getSsmsHome() + "/" + fileName);
		
		try {
			FileUtils.fileCopy(fileOriginal, copiedFile);
			maskSecretData(copiedFile, tag, secretParameters);
		} catch (IOException e) {
			logger.warn("Could not copy file from " + fileOriginal.getAbsolutePath() + " to "
					+ copiedFile.getAbsolutePath() + ": " + e.getMessage(), e);
			return;
		}
		getZippedFile(zipOutputStream, copiedFile, nodeID, true, maxFileSize);
		
		boolean flag = copiedFile.delete();
		assert (flag);
		if (flag == false) {
			logger.info("Could not delete file: " + copiedFile.getAbsolutePath());
		}
		logger.info("Generated zipped file: " + fileName);
	}

	private static void maskSecretData(File file, XMLElement xmlElement, List<String> secretParameters) throws IOException {
		if (file != null && secretParameters != null && secretParameters.isEmpty() == false && xmlElement != null) {
			if (XMLElement.TAG.equals(xmlElement)) {
				secretParameters = secretParameters.stream()
					// map for ex: databaseEncryptionKey into
					// (<databaseEncryptionKey>).*?(</databaseEncryptionKey>)
					.map(secretParameter -> "(<" + secretParameter + ">).*?" + "(</" + secretParameter + ">)")
					.collect(Collectors.toList());

			} else if (XMLElement.ATTRIBUTE.equals(xmlElement)) {
				secretParameters = secretParameters.stream()
					// map for ex: keystorePass into (keystorePass=").*?(")
					.map(secretParameter -> "(" + secretParameter + "=\").*?(\")").collect(Collectors.toList());
			} else {
				logger.warn("Unexpected xmlElement...");
				return;
			}

			List<String> regexs = secretParameters;

			Path path = Paths.get(file.getAbsolutePath());
			Stream<String> lines = Files.lines(path);
			// we cannot use regex1|regex2|regex3... because we need to capture groups
			List<String> replaced = lines.map(line -> StringUtils.replaceMultipleRegexs(line, regexs, "$1*****$2"))
					.collect(Collectors.toList());
			Files.write(path, replaced);
			lines.close();
		}
	}
}
