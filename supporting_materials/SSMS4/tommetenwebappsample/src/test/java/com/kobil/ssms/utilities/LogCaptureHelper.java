package com.kobil.ssms.utilities;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.*;
import org.apache.logging.log4j.core.appender.AbstractAppender;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Deque;

public class LogCaptureHelper {

    private TestLogAppender testLogAppender;

    static LogCaptureHelper initializeWith(final Class<?> clazz) {
        return new LogCaptureHelper(clazz, Level.INFO);
    }

    public static LogCaptureHelper initializeWith(final Class<?> clazz, Level logLevel) {
        return new LogCaptureHelper(clazz, logLevel);
    }

    public LogCaptureHelper(final Class<?> clazz, Level level) {

        Logger logger = (Logger) LogManager.getLogger(clazz);
        testLogAppender = new TestLogAppender(clazz.getName(), null, null);
        logger.addAppender(testLogAppender);
        logger.setLevel(level);
    }

    public Deque<String> logsAsString() {
        return testLogAppender.getMessages();
    }

    public boolean containsLog(String expected) {
        return testLogAppender.getMessages().contains(expected);
    }

    public int logSize() {
        return testLogAppender.getMessages().size();
    }

}


class TestLogAppender extends AbstractAppender {

    Deque<String> messages = new ArrayDeque<>();

    protected TestLogAppender(String name, Filter filter, Layout<? extends Serializable> layout) {
        super(name, filter, layout);
    }

    @Override
    public void append(LogEvent event) {
        messages.push(event.getMessage().getFormattedMessage());
    }

    public Deque<String> getMessages() {
        return messages;
    }
}
