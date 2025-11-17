package com.kobil.ssms.test;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.message.EntryMessage;
import org.apache.logging.log4j.message.FlowMessageFactory;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.MessageFactory;
import org.apache.logging.log4j.util.MessageSupplier;
import org.apache.logging.log4j.util.Supplier;

public class MyLoggingLogger implements Logger {
	private List<MyLogEntry> logEntries = new ArrayList<>();

	public MyLoggingLogger() {
	}

	@Override
	public void error(String message) {
		logEntries.add(new MyLogEntry(message, MyLogEntry.ERROR));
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

	@Override
	public void warn(String message) {
		logEntries.add(new MyLogEntry(message, MyLogEntry.WARN));
	}

	public void info(final Object message) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.INFO));
	}

	@Override
	public void info(String message) {
		logEntries.add(new MyLogEntry(message, MyLogEntry.INFO));
	}

	public void debug(final Object message) {
		logEntries.add(new MyLogEntry((String) message, MyLogEntry.DEBUG));
	}

	@Override
	public void debug(String message) {
		logEntries.add(new MyLogEntry(message, MyLogEntry.DEBUG));
	}

	@Override
	public void debug(Supplier<?> messageSupplier) {
		logEntries.add(new MyLogEntry((String) messageSupplier.get(), MyLogEntry.DEBUG));
		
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

	public MyLogEntry getLastButSecondLogEntry() {
		if (logEntries.size() < 3) {
			return null;
		}
		return logEntries.get(logEntries.size() - 3);
	}

	public MyLogEntry getLastButThirdLogEntry() {
		if (logEntries.size() < 4) {
			return null;
		}
		return logEntries.get(logEntries.size() - 4);
	}

	public void reset() {
		this.logEntries.clear();
	}

	@Override
	public void catching(Level level, Throwable throwable) {
		
		
	}

	@Override
	public void catching(Throwable throwable) {
		
		
	}

	@Override
	public void debug(Marker marker, Message message) {
		
		
	}

	@Override
	public void debug(Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void debug(Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void debug(Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void debug(Marker marker, CharSequence message) {
	}

	@Override
	public void debug(Marker marker, CharSequence message, Throwable throwable) {
	}

	@Override
	public void debug(Marker marker, Object message) {
	}

	@Override
	public void debug(Marker marker, Object message, Throwable throwable) {
	}

	@Override
	public void debug(Marker marker, String message) {
	}

	@Override
	public void debug(Marker marker, String message, Object... params) {
	}

	@Override
	public void debug(Marker marker, String message, Supplier<?>... paramSuppliers) {
	}

	@Override
	public void debug(Marker marker, String message, Throwable throwable) {
	}

	@Override
	public void debug(Marker marker, Supplier<?> messageSupplier) {
	}

	@Override
	public void debug(Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
	}

	@Override
	public void debug(Message message) {
		
		
	}

	@Override
	public void debug(Message message, Throwable throwable) {
		
		
	}

	@Override
	public void debug(MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void debug(MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void debug(CharSequence message) {
		
		
	}

	@Override
	public void debug(CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void debug(Object message, Throwable throwable) {
		
		
	}

	@Override
	public void debug(String message, Object... params) {
		
		
	}

	@Override
	public void debug(String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void debug(String message, Throwable throwable) {
		
		
	}

	@Override
	public void debug(Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void debug(String message, Object p0) {
		debug(log4jStringSubstitute(message, p0));
	}

	@Override
	public void debug(String message, Object p0, Object p1) {		
		debug(log4jStringSubstitute(message, p0, p1));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2) {
		debug(log4jStringSubstitute(message, p0, p1, p2));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3, p4));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8));
	}

	@Override
	public void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8, Object p9) {
		debug(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9));
	}

	@Override
	public void entry() {
		
		
	}

	@Override
	public void entry(Object... params) {
		
		
	}

	@Override
	public void error(Marker marker, Message message) {
		
		
	}

	@Override
	public void error(Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void error(Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void error(Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void error(Marker marker, CharSequence message) {
		
		
	}

	@Override
	public void error(Marker marker, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void error(Marker marker, Object message) {
		
		
	}

	@Override
	public void error(Marker marker, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void error(Marker marker, String message) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object... params) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Throwable throwable) {
		
		
	}

	@Override
	public void error(Marker marker, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void error(Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void error(Message message) {
		
		
	}

	@Override
	public void error(Message message, Throwable throwable) {
		
		
	}

	@Override
	public void error(MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void error(MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void error(CharSequence message) {
		
		
	}

	@Override
	public void error(CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void error(Object message, Throwable throwable) {
		
		
	}

	@Override
	public void error(String message, Object... params) {
		
		
	}

	@Override
	public void error(String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void error(String message, Throwable throwable) {
		
		
	}

	@Override
	public void error(Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void error(Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void error(String message, Object p0) {
		error(log4jStringSubstitute(message, p0));
	}

	@Override
	public void error(String message, Object p0, Object p1) {		
		error(log4jStringSubstitute(message, p0, p1));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2) {
		error(log4jStringSubstitute(message, p0, p1, p2));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3, p4));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8));
	}

	@Override
	public void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8, Object p9) {
		error(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9));
	}

	@Override
	public void exit() {
		
		
	}

	@Override
	public <R> R exit(R result) {
		
		return null;
	}

	@Override
	public void fatal(Marker marker, Message message) {
		
		
	}

	@Override
	public void fatal(Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void fatal(Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Marker marker, CharSequence message) {
		
		
	}

	@Override
	public void fatal(Marker marker, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Marker marker, Object message) {
		
		
	}

	@Override
	public void fatal(Marker marker, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object... params) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Marker marker, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void fatal(Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Message message) {
		
		
	}

	@Override
	public void fatal(Message message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void fatal(MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(CharSequence message) {
		
		
	}

	@Override
	public void fatal(CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Object message) {
		
		
	}

	@Override
	public void fatal(Object message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(String message) {
		
		
	}

	@Override
	public void fatal(String message, Object... params) {
		
		
	}

	@Override
	public void fatal(String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void fatal(String message, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void fatal(Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void fatal(String message, Object p0) {
		fatal(log4jStringSubstitute(message, p0));
	}

	@Override
	public void fatal(String message, Object p0, Object p1) {		
		fatal(log4jStringSubstitute(message, p0, p1));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2) {
		fatal(log4jStringSubstitute(message, p0, p1, p2));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3, p4));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8));
	}

	@Override
	public void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8, Object p9) {
		fatal(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9));
	}

	@Override
	public Level getLevel() {
		
		return null;
	}

	@Override
	public <MF extends MessageFactory> MF getMessageFactory() {
		
		return null;
	}

	@Override
	public String getName() {
		
		return null;
	}

	@Override
	public void info(Marker marker, Message message) {
		
		
	}

	@Override
	public void info(Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void info(Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void info(Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void info(Marker marker, CharSequence message) {
		
		
	}

	@Override
	public void info(Marker marker, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void info(Marker marker, Object message) {
		
		
	}

	@Override
	public void info(Marker marker, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void info(Marker marker, String message) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object... params) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Throwable throwable) {
		
		
	}

	@Override
	public void info(Marker marker, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void info(Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void info(Message message) {
		
		
	}

	@Override
	public void info(Message message, Throwable throwable) {
		
		
	}

	@Override
	public void info(MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void info(MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void info(CharSequence message) {
		
		
	}

	@Override
	public void info(CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void info(Object message, Throwable throwable) {
		
		
	}

	@Override
	public void info(String message, Object... params) {
		
		
	}

	@Override
	public void info(String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void info(String message, Throwable throwable) {
		
		
	}

	@Override
	public void info(Supplier<?> messageSupplier) {
		logEntries.add(new MyLogEntry((String) messageSupplier.get(), MyLogEntry.INFO));
	}

	@Override
	public void info(Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void info(String message, Object p0) {
		info(log4jStringSubstitute(message, p0));
	}

	@Override
	public void info(String message, Object p0, Object p1) {		
		info(log4jStringSubstitute(message, p0, p1));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2) {
		info(log4jStringSubstitute(message, p0, p1, p2));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3, p4));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8));
	}

	@Override
	public void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8, Object p9) {
		info(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9));
	}

	@Override
	public boolean isDebugEnabled() {
		
		return false;
	}

	@Override
	public boolean isDebugEnabled(Marker marker) {
		
		return false;
	}

	@Override
	public boolean isEnabled(Level level) {
		
		return false;
	}

	@Override
	public boolean isEnabled(Level level, Marker marker) {
		
		return false;
	}

	@Override
	public boolean isErrorEnabled() {
		
		return false;
	}

	@Override
	public boolean isErrorEnabled(Marker marker) {
		
		return false;
	}

	@Override
	public boolean isFatalEnabled() {
		
		return false;
	}

	@Override
	public boolean isFatalEnabled(Marker marker) {
		
		return false;
	}

	@Override
	public boolean isInfoEnabled() {
		
		return false;
	}

	@Override
	public boolean isInfoEnabled(Marker marker) {
		
		return false;
	}

	@Override
	public boolean isTraceEnabled() {
		
		return false;
	}

	@Override
	public boolean isTraceEnabled(Marker marker) {
		
		return false;
	}

	@Override
	public boolean isWarnEnabled() {
		
		return false;
	}

	@Override
	public boolean isWarnEnabled(Marker marker) {
		
		return false;
	}

	@Override
	public void log(Level level, Marker marker, Message message) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, CharSequence message) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, Object message) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object... params) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Message message) {
		
		
	}

	@Override
	public void log(Level level, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void log(Level level, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, CharSequence message) {
		
		
	}

	@Override
	public void log(Level level, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Object message) {
		
		
	}

	@Override
	public void log(Level level, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, String message) {
		
		
	}

	@Override
	public void log(Level level, String message, Object... params) {
		
		
	}

	@Override
	public void log(Level level, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void log(Level level, String message, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void log(Level level, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4,
			Object p5) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4,
			Object p5, Object p6) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4,
			Object p5, Object p6, Object p7) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4,
			Object p5, Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4,
			Object p5, Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void printf(Level level, Marker marker, String format, Object... params) {
		
		
	}

	@Override
	public void printf(Level level, String format, Object... params) {
		
		
	}

	@Override
	public <T extends Throwable> T throwing(Level level, T throwable) {
		
		return null;
	}

	@Override
	public <T extends Throwable> T throwing(T throwable) {
		
		return null;
	}

	@Override
	public void trace(Marker marker, Message message) {
		
		
	}

	@Override
	public void trace(Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void trace(Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Marker marker, CharSequence message) {
		
		
	}

	@Override
	public void trace(Marker marker, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Marker marker, Object message) {
		
		
	}

	@Override
	public void trace(Marker marker, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Marker marker, String message) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object... params) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Marker marker, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void trace(Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Message message) {
		
		
	}

	@Override
	public void trace(Message message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void trace(MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void trace(CharSequence message) {
		
		
	}

	@Override
	public void trace(CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Object message) {
		
		
	}

	@Override
	public void trace(Object message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(String message) {
		
		
	}

	@Override
	public void trace(String message, Object... params) {
		
		
	}

	@Override
	public void trace(String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void trace(String message, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void trace(Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void trace(String message, Object p0) {
		trace(log4jStringSubstitute(message, p0));
	}

	@Override
	public void trace(String message, Object p0, Object p1) {		
		trace(log4jStringSubstitute(message, p0, p1));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2) {
		trace(log4jStringSubstitute(message, p0, p1, p2));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3, p4));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8));
	}

	@Override
	public void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8, Object p9) {
		trace(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9));
	}

	@Override
	public EntryMessage traceEntry() {
		
		return null;
	}

	@Override
	public EntryMessage traceEntry(String format, Object... params) {
		
		return null;
	}

	@Override
	public EntryMessage traceEntry(Supplier<?>... paramSuppliers) {
		
		return null;
	}

	@Override
	public EntryMessage traceEntry(String format, Supplier<?>... paramSuppliers) {
		
		return null;
	}

	@Override
	public EntryMessage traceEntry(Message message) {
		
		return null;
	}

	@Override
	public void traceExit() {
		
		
	}

	@Override
	public <R> R traceExit(R result) {
		
		return null;
	}

	@Override
	public <R> R traceExit(String format, R result) {
		
		return null;
	}

	@Override
	public void traceExit(EntryMessage message) {
		
		
	}

	@Override
	public <R> R traceExit(EntryMessage message, R result) {
		
		return null;
	}

	@Override
	public <R> R traceExit(Message message, R result) {
		
		return null;
	}

	@Override
	public void warn(Marker marker, Message message) {
		
		
	}

	@Override
	public void warn(Marker marker, Message message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Marker marker, MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void warn(Marker marker, MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Marker marker, CharSequence message) {
		
		
	}

	@Override
	public void warn(Marker marker, CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Marker marker, Object message) {
		
		
	}

	@Override
	public void warn(Marker marker, Object message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Marker marker, String message) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object... params) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Marker marker, Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void warn(Marker marker, Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Message message) {
		
		
	}

	@Override
	public void warn(Message message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(MessageSupplier messageSupplier) {
		
		
	}

	@Override
	public void warn(MessageSupplier messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void warn(CharSequence message) {
		
		
	}

	@Override
	public void warn(CharSequence message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(String message, Object... params) {
		
		
	}

	@Override
	public void warn(String message, Supplier<?>... paramSuppliers) {
		
		
	}

	@Override
	public void warn(String message, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Supplier<?> messageSupplier) {
		
		
	}

	@Override
	public void warn(Supplier<?> messageSupplier, Throwable throwable) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8) {
		
		
	}

	@Override
	public void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5,
			Object p6, Object p7, Object p8, Object p9) {
		
		
	}

	@Override
	public void warn(String message, Object p0) {
		warn(log4jStringSubstitute(message, p0));
	}

	@Override
	public void warn(String message, Object p0, Object p1) {		
		warn(log4jStringSubstitute(message, p0, p1));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2) {
		warn(log4jStringSubstitute(message, p0, p1, p2));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3, p4));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8));
	}

	@Override
	public void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
			Object p7, Object p8, Object p9) {
		warn(log4jStringSubstitute(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9));
	}
	
	private final String log4jStringSubstitute(String message, Object... params) {
		return String.format(message.replaceAll("\\{\\}", "%s"), params);
	}

	@Override
	public FlowMessageFactory getFlowMessageFactory() {
		return null;
	}
}
