package com.kobil.utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Stack;

/**
 * 
 * @author manuel
 * 
 */
public class FileUtils {
	
	private static final int DEFAULT_BUFFER_SIZE = 4096;
	
	public static byte[] readBinaryFromFile(File file) throws IOException {

		if (!ValidationUtils.checkFileExists(file)) {
			throw new FileNotFoundException("Parameter is not a file or file does not exist");
		}

		byte[] result = new byte[(int) file.length()];
		InputStream input = null;
		int totalBytesRead = 0;
		try {
			input = new BufferedInputStream(new FileInputStream(file));
			while (totalBytesRead < result.length) {
				int bytesRemaining = result.length - totalBytesRead;
				// input.read() returns -1, 0, or more
				int bytesRead = input.read(result, totalBytesRead, bytesRemaining);
				if (bytesRead > 0) {
					totalBytesRead = totalBytesRead + bytesRead;
				}
			}
		} finally {
			StreamUtils.close(input);
		}
		return result;
	}
	
	public static void writeBinaryToFile(File file, byte[] binaryData)
			throws IOException {
		
		ValidationUtils.validateNotNull(file, "file must not be null");
		ValidationUtils.validateNonEmptyArray(binaryData, "binaryData must not be null or empty");

		FileOutputStream fos = null;
		try {
			fos = new FileOutputStream(file);
			fos.write(binaryData);
			fos.flush();
		} finally {
			StreamUtils.close(fos);
		}
	}
	
	public static void writeStreamToFile(File file, InputStream is) throws IOException {

		assert (is != null) : "Error, is is null.";
		assert (file != null) : "Error, file is null.";

		FileOutputStream fos = null;
		try {
			fos = new FileOutputStream(file);
			int read = 0;
			byte[] bytes = new byte[1024];

			while ((read = is.read(bytes)) != -1) {
				fos.write(bytes, 0, read);
			}
			fos.flush();
		} finally {
			StreamUtils.close(is);
			StreamUtils.close(fos);
		}
	}
	
	public static void fileCopy(File source, File dest) throws IOException {
		fileCopy(source, dest, DEFAULT_BUFFER_SIZE);
	}
	
	/**
	 * @param source
	 * @param dest
	 * @param bufferSize A buffer size of 65536 may be faster than the default value of 4096, when large files are cpoied.
	 * @throws IOException
	 */
	public static void fileCopy(File source, File dest, int bufferSize) throws IOException {
		
		ValidationUtils.validateNotNull(source, "Parameter source must not be null.");
		ValidationUtils.validateNotNull(dest, "Parameter dest must not be null.");

		if (dest.exists() && dest.isDirectory()) {
			throw new IOException("Could not copy to file '" + dest.getCanonicalPath()
					+ "'. A directory with this name already exists.");
		}
		
		// ensure that out-directory exists
		File parent = dest.getParentFile();

		// if it is a root folder we do not need to (and we can not) create anything
		if (parent != null) {
			if (!parent.exists()) {
				if (!parent.mkdirs()) {
					throw new IOException("Could not create directory: " + parent.getCanonicalPath());
				}
			} else if (parent.isFile()) {
				throw new IOException("Could not copy to directory '" + parent.getCanonicalPath()
						+ "'. A file with this name already exists.");
			}
		} else if (!dest.exists()) {
			throw new IOException("Destination does not exist and can not be created : " + dest.getCanonicalPath());
		}

		FileInputStream fis = null;
		FileOutputStream fos = null;

		try {
			fis = new FileInputStream(source);
			fos = new FileOutputStream(dest);

			fileCopy(fis, fos, bufferSize);

		} finally {
			StreamUtils.close(fos);
			StreamUtils.close(fis);
		}
	}

	public static void fileCopy(InputStream fis, OutputStream fos) throws IOException {
		fileCopy(fis, fos, DEFAULT_BUFFER_SIZE);
	}
	
	/**After copying the streams will not be closed!
	 * @param fis
	 * @param fos
	 * @param bufferSize
	 * @throws IOException
	 */
	public static void fileCopy(InputStream fis, OutputStream fos, int bufferSize) throws IOException {
		
		ValidationUtils.validateNotNull(fis, "Parameter fis must not be null.");
		ValidationUtils.validateNotNull(fos, "Parameter fos must not be null.");
		ValidationUtils.validateRange(bufferSize, 1, Integer.MAX_VALUE, "Parameter bufferSize must be a positive integer");

		byte[] buf = new byte[bufferSize];

		int r = fis.read(buf);
		while (r != -1) {
			fos.write(buf, 0, r);
			r = fis.read(buf);
		}
	}
	
	/**
	 * Copy a directory with all its files and all sub-directories.
	 * 
	 * @param source
	 *            The source directory.
	 * @param destination
	 *            The target directory. If it does not exist, it will be created.
	 * @param bCopyRoot
	 *            false: only the directories and files underneath sourceLocation are copied; true: inside
	 *            targetLocation a directory with the name of sourceLocation is created and all files/directories are
	 *            copied to it
	 * @throws IOException
	 */
    public static void copyDirectory(File source, File destination, boolean bCopyRoot) throws IOException {
    	
    	if (source == null) {
    		throw new IOException("source must not be null");
    	}

    	if (bCopyRoot) {
    	    String sourceName = source.getName();
            if (sourceName.length() == 0) { // A root directory (e.g. 'C:\') is selected (how does this work under Unix??).
                // Construct a path from the absolute name.
                sourceName = source.getAbsolutePath();
                sourceName = sourceName.substring(0, 1); // 'C:\' -> 'C'
            }
    		destination = new File(destination, sourceName);
    	}
    	
    	if (destination == null) {
    		throw new IOException("destination must not be null");
    	}

    	// TODO replace recursive calls by iterative calls!
    	recursiveCopyDirectory(source, destination);
    }


    // If targetLocation does not exist, it will be created.
	private static void recursiveCopyDirectory(File source, File destination) throws IOException {

		if (source.isFile()) {
			fileCopy(source, destination);
			return;
		}

		//------------------------
		// directory

		if (!destination.exists()) {
			if (!destination.mkdirs()) {
				throw new IOException("Could not create directory: " + destination.getCanonicalPath());
			}
		} else { // directory exists -> check, whether it is really a directory
			if (destination.isFile()) {
				throw new IOException("File found, where a directory is expected: " + destination.getAbsolutePath());
			}
		}

		String[] children = source.list();
		if (children == null) { // can be null!
			throw new IOException("Cannot read from directory " + source.getAbsolutePath());
		}
		
		for (int i = 0; i < children.length; i++) {
			recursiveCopyDirectory(new File(source, children[i]), new File(destination, children[i]));
		}
	}

	/**Delete sub-folders and files from a non-empty directory.
	 * @param directory directory to be cleared.
	 * @param deleteRoot false: the root directory will NOT be deleted.
	 * @throws Exception
	 */
	public static void deleteNonEmptyDirectory(File directory, boolean deleteRoot) throws IOException {
		
		if (!directory.exists()) {
			return;
		} else if (!directory.isDirectory()) {
			throw new IllegalArgumentException("Path does not point to a directory: " + directory.getAbsolutePath());
		}

		Stack<File> stack = new Stack<File>();
		
		if (deleteRoot) {
			stack.add(directory);
		}
		else {
			File[] files = directory.listFiles();
			if (files == null) {
				throw new IOException("Could not list files for directory: " + directory.getAbsolutePath());
			}
			for (File f : files) {
				stack.push(f);
			}
		}
		
		while (!stack.isEmpty()) {

			File file = stack.pop();

			if (file.exists()) {
				if (file.isFile()) {
					if (!file.delete()) {
						throw new IOException("Could not delete file: " + file.getAbsolutePath());
					}
				} else {
					File[] files = file.listFiles();
					if (files == null) {
						throw new IOException("Could not list files for directory: " + file.getAbsolutePath());
					}
					if (files.length == 0) {
						if (!file.delete()) {
							throw new IOException("Could not delete directory: " + file.getAbsolutePath());
						}
					} else {					
						stack.push(file);
						for (File f : files) {
							stack.push(f);
						}
					}
				}
			}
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
			tempDir = new File(System.getProperty("java.io.tmpdir"), "portalLib-tmp" + prefix + System.nanoTime());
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
}
