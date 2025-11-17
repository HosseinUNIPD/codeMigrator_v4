package com.kobil.ssms.kernel.logic.logic.util;

import io.opencensus.trace.AttributeValue;
import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.kernel.logic.Constants;

public class TracingUtils {
	/**
	 * Creates AttributeValue for String value.
	 * If the value is null or empty, the value "n/a" will be used.
	 *
	 * @param value
	 * @return AttributeValue of incoming value
	 */
	public static AttributeValue getStringAttributeValue(String value)
	{
		return AttributeValue.stringAttributeValue(StringUtils.isNotEmpty(value) ? value : Constants.TRACING_N_A);
	}
}
