package com.kobil.ssms.test;

public class MyLogEntry {
	public static final String ERROR = "ERROR";
	public static final String WARN = "WARN";
	public static final String INFO = "INFO";
	public static final String DEBUG = "DEBUG";

	private String message;
	private String level;

	public MyLogEntry(String message, String level) {
		super();
		this.message = message;
		this.level = level;
	}

	public String getMessage() {
		return message;
	}

	public String getLevel() {
		return level;
	}

}
