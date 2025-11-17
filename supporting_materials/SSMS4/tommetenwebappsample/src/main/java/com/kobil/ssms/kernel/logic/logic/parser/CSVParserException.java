package com.kobil.ssms.kernel.logic.logic.parser;

/**
 * 
 * @author Simon Kulessa
 *
 */
public class CSVParserException extends Exception {

	private static final long serialVersionUID = -7706851284077487994L;
	CSVParserResults error;
	private String[] data;

	public CSVParserException(CSVParserResults error, String... data) {
		super();
		this.error = error;
		this.data = data;
	}

	public CSVParserException(CSVParserResults error, Throwable t) {
		super(t);
		this.error = error;
	}

	public CSVParserResults getErrorCode() {
		return error;
	}

	public String[] getData() {
		return data;
	}
}
