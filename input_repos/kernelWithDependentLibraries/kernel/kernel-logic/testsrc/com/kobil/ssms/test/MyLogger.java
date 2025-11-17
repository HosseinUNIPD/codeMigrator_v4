package com.kobil.ssms.test;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

public class MyLogger extends Logger {
	private List<MyLogEntry> logEntries = new ArrayList<>();

	public MyLogger(String name) {
		super(name);
	}

	public void error(final Object message) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.ERROR));
	}

	public void warn(final Object message) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.WARN));
	}

	public void warn(final Object message, Throwable t) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.WARN));
	}

	public void info(final Object message) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.INFO));
	}

	public void debug(final Object message) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.DEBUG));
	}

	public MyLogEntry getLastLogEntry() {
		if (logEntries.isEmpty()) {
			return null;
		}
		return logEntries.get(logEntries.size() - 1);
	}

	public MyLogEntry getLastButOneLogEntry() {
		if (logEntries.size() < 2) {
			return null;
		}
		return logEntries.get(logEntries.size() - 2);
	}

	public void reset() {
		this.logEntries.clear();
	}
	
	@Override
	public boolean isDebugEnabled() {
		return true;
	}
}
