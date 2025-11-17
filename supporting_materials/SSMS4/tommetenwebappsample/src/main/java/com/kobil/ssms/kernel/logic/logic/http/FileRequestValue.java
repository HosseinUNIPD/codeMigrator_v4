package com.kobil.ssms.kernel.logic.logic.http;

import java.io.File;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class FileRequestValue extends RequestValue {

	private File file;
	private String filename;

	public FileRequestValue(String keyName, String filename, File file) {
		super(keyName, filename);
		this.file = file;
		this.filename = filename;
	}

	@Override
	public ValueTypes getValueType() {
		return ValueTypes.FILE;
	}

	public File getFile() {
		return file;
	}

	public String getFilename() {
		return filename;
	}

}
