package com.kobil.ssms.kernel.logic.logic.tracing;

import java.time.Instant;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.Core;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;

import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Tracing;

@Plugin(name = "TraceAppender", category = Core.CATEGORY_NAME, elementType = Appender.ELEMENT_TYPE)
public class TraceAppender extends AbstractAppender {

	protected TraceAppender(String name, Filter filter) {
		super(name, filter, null);
	}

	@PluginFactory
	public static TraceAppender createAppender(@PluginAttribute("name") String name,
			@PluginElement("Filter") Filter filter) {
		return new TraceAppender(name, filter);
	}

	@Override
	public void append(LogEvent event) {
		Map<String, AttributeValue> attributes = new HashMap<>();
		attributes.put("original timestamp", AttributeValue.stringAttributeValue(
				Instant.ofEpochMilli(event.getTimeMillis()).atZone(ZoneId.systemDefault()).toString()));
		attributes.put("nodeType", AttributeValue.stringAttributeValue(
				Optional.ofNullable((String) event.getContextData().getValue("MDC_MGT")).orElse("n/a")));
		attributes.put("sessionId", AttributeValue.stringAttributeValue(
				Optional.ofNullable((String) event.getContextData().getValue("MDC_SESSIONID")).orElse("n/a")));
		Tracing.getTracer().getCurrentSpan().addAnnotation(event.getMessage().getFormattedMessage(), attributes);
	}
}
