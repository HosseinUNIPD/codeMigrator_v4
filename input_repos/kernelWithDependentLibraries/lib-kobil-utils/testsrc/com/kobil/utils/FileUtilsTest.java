package com.kobil.utils;


import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

import org.junit.Test;

public class FileUtilsTest {
	private static final byte[] binaryData = {0x01, 0x02};

	@Test
	public void readBinaryFromFile_FileDoesNotExist() throws IOException {
		try {
			FileUtils.readBinaryFromFile(new File("Notexisting"));
			fail("Should throw FileNotFoundException");
		} catch (FileNotFoundException e) {
			assertEquals("Parameter is not a file or file does not exist", e.getMessage());
		}
	}

	@Test
	public void readBinaryFromFile_success() throws Exception {
		byte[] read = FileUtils.readBinaryFromFile(new File("./testdata/fileutils/testfile.txt"));
		byte[] expected = "ABCDEFGH".getBytes();
		assertArrayEquals(expected, read);
	}

	@Test
	public void readBinaryFromFile_success_EmptyFile() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile = new File(tempDir, "target.txt");
		FileOutputStream fos = null;
		try {
			fos = new FileOutputStream(tempFile);
			fos.write(new byte[]{});
			fos.flush();
		} finally {
			StreamUtils.close(fos);
		}
		
		byte[] read = FileUtils.readBinaryFromFile(tempFile);
		assertArrayEquals(new byte[]{}, read);
	}

	@Test
	public void writeBinaryToFile_FileIsNull() throws Exception {
		try {
			FileUtils.writeBinaryToFile(null, binaryData);
			fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			assertEquals("file must not be null", e.getMessage());
		}
	}

	@Test
	public void writeBinaryToFile_DataIsNull() throws IOException {
		try {
			FileUtils.writeBinaryToFile(new File("someFile.file"), null);
			fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			assertEquals("binaryData must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void writeBinaryToFile_success() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile = new File(tempDir, "target.txt");
		FileUtils.writeBinaryToFile(tempFile, binaryData);
		byte[] read = FileUtils.readBinaryFromFile(tempFile);
		assertArrayEquals(binaryData, read);
	}

	@Test
	public void writeStreamToFile_success() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile1 = new File(tempDir, "target1.txt");
		FileUtils.writeBinaryToFile(tempFile1, binaryData);
		byte[] read1 = FileUtils.readBinaryFromFile(tempFile1);
		assertArrayEquals("data1 not equal", binaryData, read1);
		
	    DataInputStream dataIn = new DataInputStream(new FileInputStream(tempFile1));
		File tempFile2 = new File(tempDir, "target2.txt");
		FileUtils.writeStreamToFile(tempFile2, dataIn);
		byte[] read2 = FileUtils.readBinaryFromFile(tempFile2);
		assertArrayEquals("data2 not equal", binaryData, read2);
	}
	
	@Test
	public void fileCopy_ToRoot() throws Exception {

		File targetLocation = mock(File.class);
		when(targetLocation.getParent()).thenReturn(null);
		when(targetLocation.exists()).thenReturn(false);
		when(targetLocation.getCanonicalPath()).thenReturn("Z:\\somepath\\");

		try {
			FileUtils.fileCopy(new File("./testdata/fileutils/testfile.txt"), targetLocation, 1);
			fail("Exception expected");
		} catch (IOException e) {
			assertEquals("Destination does not exist and can not be created : Z:\\somepath\\", e.getMessage());
		}
	}

	@Test
	public void fileCopy_SourceIsNull() throws Exception {
		try {
			FileUtils.fileCopy((File)null, (File)null);
			fail("Should throw IllegalArgumentException");
		} catch (IllegalArgumentException e) {
			assertEquals("Parameter source must not be null.", e.getMessage());
		}
	}

	@Test
	public void fileCopy_DestIsNull() throws Exception {
		File test = File.createTempFile("test", null);
		test.deleteOnExit();
		try {
			FileUtils.fileCopy(test, null);
			fail("Should throw IllegalArgumentException");
		} catch (IllegalArgumentException e) {
			assertEquals("Parameter dest must not be null.", e.getMessage());
		}
	}

	@Test
	public void fileCopy_TargetIsExistingDirectory() throws Exception {
		File test = File.createTempFile("test", null);
		//--------------------------------------------
		// Case: Target is an existing directory
		File targetIsExistingDirectory = FileUtils.createTempDirectory();
		try {
			FileUtils.fileCopy(test, targetIsExistingDirectory);
			fail("Should throw Exception");
		} catch (Exception e) {
			assertEquals("Could not copy to file '" + targetIsExistingDirectory.getCanonicalPath() + "'. A directory with this name already exists.", e.getMessage());
		}
	}

	@Test
	public void fileCopy_fails() throws Exception {
		File test = File.createTempFile("test", null);	
		//--------------------------------------------
		// Case: Parent of the target is a file (should be a directory!)
		File dir = FileUtils.createTempDirectory();
		File parentIsFile = new File(dir, "parent.txt");
		FileUtils.writeBinaryToFile(parentIsFile, new byte[32]);
		File target = new File(parentIsFile, "target");
		try {
			FileUtils.fileCopy(test, target);
			fail("Should throw Exception");
		} catch (Exception e) {
			assertEquals("Could not copy to directory '" + parentIsFile.getCanonicalPath() + "'. A file with this name already exists.", e.getMessage());
		}
	}
	
	@Test
	public void fileCopy_DirMustBeCreated() throws Exception {
		int megaBytes = 1;
		File bigFile = createTmpBigFile(megaBytes);

		File dir = FileUtils.createTempDirectory();
		File parent = new File(dir, "parent");
		File target = new File(parent, "target");
		FileUtils.fileCopy(bigFile, target);
		assertEquals("file exists", true, target.exists() && target.isFile());
		assertEquals("file length", megaBytes*1024*1024, target.length());
	}
	
	@Test
	public void fileCopy_LargeFile() throws Exception {
		//--------------------------------------------
		// Case: On Windows systems there were problems in former times, when files >64MB should be copied.
		//       Test this scenario.
		int megaBytes = 70;
		File bigFile = createTmpBigFile(megaBytes);
		File target = File.createTempFile("target", null);
		target.deleteOnExit();
		FileUtils.fileCopy(bigFile, target);
		assertEquals("file exists", true, target.exists() && target.isFile());
		assertEquals("file length", megaBytes*1024*1024, target.length());
	}

	@Test
	public void deleteNonEmptyDirectory_DirDoesNotExist() throws IOException {
		File dir = new File("DoesNotExist");
		FileUtils.deleteNonEmptyDirectory(dir, true);
	}

	@Test
	public void deleteNonEmptyDirectory_DirIsNotADir() throws Exception {
		File test = File.createTempFile("test", null);
		try {
			FileUtils.deleteNonEmptyDirectory(test, true);
			fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Path does not point to a directory: " + test.getAbsolutePath(), e.getMessage());
		}
	}

	@Test
	public void deleteNonEmptyDirectory_success() throws Exception {
		//--------------------------------------------
		// Case: Delete the root directory, too.
		File root = createSampleDirectory();		
		FileUtils.deleteNonEmptyDirectory(root, true);
		assertEquals("dir must no more exist", false, root.exists());
		
		//--------------------------------------------
		// Case: Do not delete the root directory.
		root = createSampleDirectory();		
		FileUtils.deleteNonEmptyDirectory(root, false);
		assertEquals("dir must exist", true, root.exists());
		assertEquals("dir must be empty", 0, root.listFiles().length);
	}

	@Test
	public void copyDirectory_SourceIsNull() throws Exception {
		try {
			FileUtils.copyDirectory(null, new File("someFile.txt"), false);
			fail("IOException expected");
		} catch (IOException e) {
			assertEquals("source must not be null", e.getMessage());
		}
	}

	@Test
	public void copyDirectory_DestinationIsNull() throws Exception {
		try {
			FileUtils.copyDirectory(new File("someFile.txt"), null, false);
			fail("IOException expected");
		} catch (IOException e) {
			assertEquals("destination must not be null", e.getMessage());
		}
	}

	@Test
	public void copyDirectory_CannotReadFromDirectory() throws Exception {
		File sourceFile = new File("someFile.txt");
		File tempDir = FileUtils.createTempDirectory();
		File tempFile1 = new File(tempDir, "target1.txt");
		try {
			FileUtils.copyDirectory(sourceFile, tempFile1, false);
			fail("IOException expected");
		} catch (IOException e) {
			assertEquals("Cannot read from directory " + sourceFile.getAbsolutePath(), e.getMessage());
		}
	}

	@Test
	public void copyDirectory_DestinationIsFile() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile = new File(tempDir, "target.txt");
		FileUtils.writeBinaryToFile(tempFile, binaryData);
		try {
			FileUtils.copyDirectory(new File("someFile.txt"), tempFile, false);
			fail("IOException expected");
		} catch (IOException e) {
			assertEquals("File found, where a directory is expected: " + tempFile.getAbsolutePath(), e.getMessage());
		}
	}

	@Test
	public void copyDirectory_success_CopyRoot() throws Exception {
		File targetLocation = FileUtils.createTempDirectory(null);
		FileUtils.copyDirectory(new File("./testdata/fileutils/"), targetLocation, true);
		File expectedDir = new File(targetLocation, "/fileutils/");
		assertEquals("dir created", true, expectedDir.exists() && expectedDir.isDirectory());
		
		File expectedFile = new File(targetLocation, "/fileutils/testfile.txt");
		assertEquals("file created " + expectedFile, true, expectedFile.exists() && expectedFile.isFile());
		byte[] read = FileUtils.readBinaryFromFile(expectedFile);
		byte[] expected = "ABCDEFGH".getBytes();
		assertArrayEquals("arrays differ 1", expected, read);
		expectedFile = new File(targetLocation, "/fileutils/testfile1.txt");
		assertEquals("file created " + expectedFile, true, expectedFile.exists() && expectedFile.isFile());
		read = FileUtils.readBinaryFromFile(expectedFile);
		expected = "abcd1234efghi".getBytes();
		assertArrayEquals("arrays differ 2", expected, read);
	}

	@Test
	public void copyDirectory_success_NotCopyRoot() throws Exception {
		File targetLocation = FileUtils.createTempDirectory(null);
		FileUtils.copyDirectory(new File("./testdata/fileutils/"), targetLocation, false);
		File expectedDir = new File(targetLocation, "/fileutils/");
		assertEquals("dir must not be created", false, expectedDir.exists());
		
		File expectedFile = new File(targetLocation, "testfile.txt");
		assertEquals("file created " + expectedFile, true, expectedFile.exists() && expectedFile.isFile());
		byte[] read = FileUtils.readBinaryFromFile(expectedFile);
		byte[] expected = "ABCDEFGH".getBytes();
		assertArrayEquals("arrays differ 2", expected, read);
		expectedFile = new File(targetLocation, "testfile1.txt");
		assertEquals("file created " + expectedFile, true, expectedFile.exists() && expectedFile.isFile());
		read = FileUtils.readBinaryFromFile(expectedFile);
		expected = "abcd1234efghi".getBytes();
		assertArrayEquals("arrays differ 2", expected, read);
	}

	private static File createTmpBigFile(int in_megs) throws IOException {
		byte[] buffer = new byte[1024*1024];
		Arrays.fill(buffer, (byte)32);
		File bigFile = File.createTempFile("bigFile", null);
		bigFile.deleteOnExit();
		FileOutputStream dsl_fos = new FileOutputStream(bigFile);
		for (int i = 0; i < in_megs; i++) {
			dsl_fos.write(buffer);
		}
		dsl_fos.close();
		return bigFile;
	}

	private File createSampleDirectory() throws IOException {
		File root = FileUtils.createTempDirectory();
		File sub1 = new File(root, "sub1");
		assertEquals(true, sub1.mkdirs());
		File file1 = new File(sub1, "file1.txt");
		FileUtils.writeBinaryToFile(file1, new byte[32]);
		File sub11 = new File(sub1, "sub11");
		assertEquals(true, sub11.mkdirs());
		return root;
	}
}