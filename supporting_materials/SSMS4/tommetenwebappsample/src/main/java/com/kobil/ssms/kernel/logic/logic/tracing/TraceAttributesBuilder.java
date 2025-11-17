package com.kobil.ssms.kernel.logic.logic.tracing;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.kernel.logic.Constants;

import io.opencensus.trace.AttributeValue;

/**
 * Builder for tracing attributes
 */
public class TraceAttributesBuilder {

	protected Map<String, AttributeValue> attributes;

	protected AttributeValue defaultValue;

	protected String prefix;

	public TraceAttributesBuilder() {
		attributes = new HashMap<>();
		defaultValue =  AttributeValue.stringAttributeValue(Constants.TRACING_N_A);
		prefix = "";
	}

	public TraceAttributesBuilder add(String key, String value) {
		if (StringUtils.isNotBlank(key)) {
			attributes.put(prefix + key, defaultIfEmpty(value));
		}
		return this;
	}

	public TraceAttributesBuilder add(String key, Long value) {
		if (StringUtils.isNotBlank(key)) {
			attributes.put(prefix + key, defaultIfEmpty(value));
		}
		return this;
	}

	public TraceAttributesBuilder add(String key, Integer value) {
		add(key, value == null ? null : value.longValue());
		return this;
	}

	public TraceAttributesBuilder add(String key, Short value) {
		add(key, value == null ? null : value.longValue());
		return this;
	}

	public TraceAttributesBuilder withPrefix(String prefix) {
		this.prefix = prefix;
		return this;
	}

	public TraceAttributesBuilder withoutPrefix() {
		this.prefix = "";
		return this;
	}

	public TraceAttributesBuilder withDefaultValue(String defaultValue) {
		this.defaultValue = AttributeValue.stringAttributeValue(defaultValue);
		return this;
	}
	
	public Map<String, AttributeValue> build() {
		return attributes;
	}

	protected AttributeValue defaultIfEmpty(String value) {
		return StringUtils.isEmpty(value) ? defaultValue : AttributeValue.stringAttributeValue(value);
	}

	protected AttributeValue defaultIfEmpty(Long value) {
		return value == null ? defaultValue : AttributeValue.longAttributeValue(value);
	}
}
