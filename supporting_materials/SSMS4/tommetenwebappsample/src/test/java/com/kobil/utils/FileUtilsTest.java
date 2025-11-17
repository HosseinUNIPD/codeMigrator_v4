package com.kobil.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;

class FileUtilsTest {
	private static final byte[] binaryData = {0x01, 0x02};

	@Test
    void readBinaryFromFile_FileDoesNotExist() throws IOException {
		try {
			FileUtils.readBinaryFromFile(new File("Notexisting"));
			Assertions.fail("Should throw FileNotFoundException");
		} catch (FileNotFoundException e) {
			Assertions.assertEquals("Parameter is not a file or file does not exist", e.getMessage());
		}
	}

	@Test
    void readBinaryFromFile_success() throws Exception {
		byte[] read = FileUtils.readBinaryFromFile(new File("./testdata/fileutils/testfile.txt"));
		byte[] expected = "ABCDEFGH".getBytes();
		Assertions.assertArrayEquals(expected, read);
	}

	@Test
    void readBinaryFromFile_success_EmptyFile() throws Exception {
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
		Assertions.assertArrayEquals(new byte[]{}, read);
	}

	@Test
    void writeBinaryToFile_FileIsNull() throws Exception {
		try {
			FileUtils.writeBinaryToFile(null, binaryData);
			Assertions.fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("file must not be null", e.getMessage());
		}
	}

	@Test
    void writeBinaryToFile_DataIsNull() throws IOException {
		try {
			FileUtils.writeBinaryToFile(new File("someFile.file"), null);
			Assertions.fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("binaryData must not be null or empty", e.getMessage());
		}
	}

	@Test
    void writeBinaryToFile_success() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile = new File(tempDir, "target.txt");
		FileUtils.writeBinaryToFile(tempFile, binaryData);
		byte[] read = FileUtils.readBinaryFromFile(tempFile);
		Assertions.assertArrayEquals(binaryData, read);
	}

	@Test
    void writeStreamToFile_success() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile1 = new File(tempDir, "target1.txt");
		FileUtils.writeBinaryToFile(tempFile1, binaryData);
		byte[] read1 = FileUtils.readBinaryFromFile(tempFile1);
		Assertions.assertArrayEquals(binaryData, read1, "data1 not equal");
		
	    DataInputStream dataIn = new DataInputStream(new FileInputStream(tempFile1));
		File tempFile2 = new File(tempDir, "target2.txt");
		FileUtils.writeStreamToFile(tempFile2, dataIn);
		byte[] read2 = FileUtils.readBinaryFromFile(tempFile2);
		Assertions.assertArrayEquals(binaryData, read2, "data2 not equal");
	}
	
	@Test
    void fileCopy_ToRoot() {
		MyMockFile targetLocation = new MyMockFile("Z:\\somepath");

		try {
			FileUtils.fileCopy(new File("./testdata/fileutils/testfile.txt"), targetLocation, 1);
			Assertions.fail("Exception expected");
		} catch (IOException e) {
			Assertions.assertEquals("Destination does not exist and can not be created : Z:\\somepath", e.getMessage());
		}
	}

	@Test
    void fileCopy_SourceIsNull() throws Exception {
		try {
			FileUtils.fileCopy(null, (File)null);
			Assertions.fail("Should throw IllegalArgumentException");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Parameter source must not be null.", e.getMessage());
		}
	}

	@Test
    void fileCopy_DestIsNull() throws Exception {
		File test = File.createTempFile("test", null);
		test.deleteOnExit();
		try {
			FileUtils.fileCopy(test, null);
			Assertions.fail("Should throw IllegalArgumentException");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Parameter dest must not be null.", e.getMessage());
		}
	}

	@Test
    void fileCopy_TargetIsExistingDirectory() throws Exception {
		File test = File.createTempFile("test", null);
		//--------------------------------------------
		// Case: Target is an existing directory
		File targetIsExistingDirectory = FileUtils.createTempDirectory();
		try {
			FileUtils.fileCopy(test, targetIsExistingDirectory);
			Assertions.fail("Should throw Exception");
		} catch (Exception e) {
			Assertions.assertEquals("Could not copy to file '" + targetIsExistingDirectory.getCanonicalPath() + "'. A directory with this name already exists.", e.getMessage());
		}
	}

	@Test
    void fileCopy_fails() throws Exception {
		File test = File.createTempFile("test", null);	
		//--------------------------------------------
		// Case: Parent of the target is a file (should be a directory!)
		File dir = FileUtils.createTempDirectory();
		File parentIsFile = new File(dir, "parent.txt");
		FileUtils.writeBinaryToFile(parentIsFile, new byte[32]);
		File target = new File(parentIsFile, "target");
		try {
			FileUtils.fileCopy(test, target);
			Assertions.fail("Should throw Exception");
		} catch (Exception e) {
			Assertions.assertEquals("Could not copy to directory '" + parentIsFile.getCanonicalPath() + "'. A file with this name already exists.", e.getMessage());
		}
	}
	
	@Test
    void fileCopy_DirMustBeCreated() throws Exception {
		int megaBytes = 1;
		File bigFile = createTmpBigFile(megaBytes);

		File dir = FileUtils.createTempDirectory();
		File parent = new File(dir, "parent");
		File target = new File(parent, "target");
		FileUtils.fileCopy(bigFile, target);
        Assertions.assertTrue(target.exists() && target.isFile(), "file exists");
		Assertions.assertEquals(megaBytes*1024*1024, target.length(), "file length");
	}
	
	@Test
    void fileCopy_LargeFile() throws Exception {
		//--------------------------------------------
		// Case: On Windows systems there were problems in former times, when files >64MB should be copied.
		//       Test this scenario.
		int megaBytes = 70;
		File bigFile = createTmpBigFile(megaBytes);
		File target = File.createTempFile("target", null);
		target.deleteOnExit();
		FileUtils.fileCopy(bigFile, target);
        Assertions.assertTrue(target.exists() && target.isFile(), "file exists");
		Assertions.assertEquals(megaBytes*1024*1024, target.length(), "file length");
	}

	@Test
    void deleteNonEmptyDirectory_DirDoesNotExist() throws IOException {
		File dir = new File("DoesNotExist");
		FileUtils.deleteNonEmptyDirectory(dir, true);
	}

	@Test
    void deleteNonEmptyDirectory_DirIsNotADir() throws Exception {
		File test = File.createTempFile("test", null);
		try {
			FileUtils.deleteNonEmptyDirectory(test, true);
			Assertions.fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Path does not point to a directory: " + test.getAbsolutePath(), e.getMessage());
		}
	}

	@Test
    void deleteNonEmptyDirectory_success() throws Exception {
		//--------------------------------------------
		// Case: Delete the root directory, too.
		File root = createSampleDirectory();		
		FileUtils.deleteNonEmptyDirectory(root, true);
        Assertions.assertFalse(root.exists(), "dir must no more exist");
		
		//--------------------------------------------
		// Case: Do not delete the root directory.
		root = createSampleDirectory();		
		FileUtils.deleteNonEmptyDirectory(root, false);
        Assertions.assertTrue(root.exists(), "dir must exist");
		Assertions.assertEquals(0, Objects.requireNonNull(root.listFiles()).length, "dir must be empty");
	}

	@Test
    void copyDirectory_SourceIsNull() {
		try {
			FileUtils.copyDirectory(null, new File("someFile.txt"), false);
			Assertions.fail("IOException expected");
		} catch (IOException e) {
			Assertions.assertEquals("source must not be null", e.getMessage());
		}
	}

	@Test
    void copyDirectory_DestinationIsNull() {
		try {
			FileUtils.copyDirectory(new File("someFile.txt"), null, false);
			Assertions.fail("IOException expected");
		} catch (IOException e) {
			Assertions.assertEquals("destination must not be null", e.getMessage());
		}
	}

	@Test
    void copyDirectory_CannotReadFromDirectory() throws Exception {
		File sourceFile = new File("someFile.txt");
		File tempDir = FileUtils.createTempDirectory();
		File tempFile1 = new File(tempDir, "target1.txt");
		try {
			FileUtils.copyDirectory(sourceFile, tempFile1, false);
			Assertions.fail("IOException expected");
		} catch (IOException e) {
			Assertions.assertEquals("Cannot read from directory " + sourceFile.getAbsolutePath(), e.getMessage());
		}
	}

	@Test
    void copyDirectory_DestinationIsFile() throws Exception {
		File tempDir = FileUtils.createTempDirectory();
		File tempFile = new File(tempDir, "target.txt");
		FileUtils.writeBinaryToFile(tempFile, binaryData);
		try {
			FileUtils.copyDirectory(new File("someFile.txt"), tempFile, false);
			Assertions.fail("IOException expected");
		} catch (IOException e) {
			Assertions.assertEquals("File found, where a directory is expected: " + tempFile.getAbsolutePath(), e.getMessage());
		}
	}

	@Test
    void copyDirectory_success_CopyRoot() throws Exception {
		File targetLocation = FileUtils.createTempDirectory(null);
		FileUtils.copyDirectory(new File("./testdata/fileutils/"), targetLocation, true);
		File expectedDir = new File(targetLocation, "/fileutils/");
        Assertions.assertTrue(expectedDir.exists() && expectedDir.isDirectory(), "dir created");
		
		File expectedFile = new File(targetLocation, "/fileutils/testfile.txt");
        Assertions.assertTrue(expectedFile.exists() && expectedFile.isFile(), "file created " + expectedFile);
		byte[] read = FileUtils.readBinaryFromFile(expectedFile);
		byte[] expected = "ABCDEFGH".getBytes();
		Assertions.assertArrayEquals(expected, read, "arrays differ 1");
		expectedFile = new File(targetLocation, "/fileutils/testfile1.txt");
        Assertions.assertTrue(expectedFile.exists() && expectedFile.isFile(), "file created " + expectedFile);
		read = FileUtils.readBinaryFromFile(expectedFile);
		expected = "abcd1234efghi".getBytes();
		Assertions.assertArrayEquals(expected, read, "arrays differ 2");
	}

	@Test
    void copyDirectory_success_NotCopyRoot() throws Exception {
		File targetLocation = FileUtils.createTempDirectory(null);
		FileUtils.copyDirectory(new File("./testdata/fileutils/"), targetLocation, false);
		File expectedDir = new File(targetLocation, "/fileutils/");
        Assertions.assertFalse(expectedDir.exists(), "dir must not be created");
		
		File expectedFile = new File(targetLocation, "testfile.txt");
        Assertions.assertTrue(expectedFile.exists() && expectedFile.isFile(), "file created " + expectedFile);
		byte[] read = FileUtils.readBinaryFromFile(expectedFile);
		byte[] expected = "ABCDEFGH".getBytes();
		Assertions.assertArrayEquals(expected, read, "arrays differ 2");
		expectedFile = new File(targetLocation, "testfile1.txt");
        Assertions.assertTrue(expectedFile.exists() && expectedFile.isFile(), "file created " + expectedFile);
		read = FileUtils.readBinaryFromFile(expectedFile);
		expected = "abcd1234efghi".getBytes();
		Assertions.assertArrayEquals(expected, read, "arrays differ 2");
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
        Assertions.assertTrue(sub1.mkdirs());
		File file1 = new File(sub1, "file1.txt");
		FileUtils.writeBinaryToFile(file1, new byte[32]);
		File sub11 = new File(sub1, "sub11");
        Assertions.assertTrue(sub11.mkdirs());
		return root;
	}
}