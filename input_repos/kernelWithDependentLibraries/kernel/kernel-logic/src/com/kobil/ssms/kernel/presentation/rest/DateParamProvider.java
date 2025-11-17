package com.kobil.ssms.kernel.presentation.rest;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Calendar;
import java.util.Date;

import javax.ws.rs.ext.ParamConverter;
import javax.ws.rs.ext.ParamConverterProvider;
import javax.xml.bind.DatatypeConverter;

/**
 * Allows to use Date as parameter in REST interface when using Jersey 2.x.
 *   
 * @author Roman Trenda
 *
 */
public class DateParamProvider implements ParamConverterProvider {

    @Override
    public <T> ParamConverter<T> getConverter(final Class<T> rawType, final Type genericType,
                                              final Annotation[] annotations) {
        if (rawType != Date.class) {
            return null;
        }

        return (ParamConverter<T>) new ParamConverter<Date>() {
            @Override
            public Date fromString(final String value) {
				if (value == null) {
					throw new IllegalArgumentException("Parsing a null value.");
				}

            	return DatatypeConverter.parseDate(value).getTime();
            }

            @Override
            public String toString(final Date value) {
				if (value == null) {
					throw new IllegalArgumentException("Printing a null value.");
				}

            	Calendar calendar = Calendar.getInstance();
            	calendar.setTime(value);
            	return DatatypeConverter.printDateTime(calendar);
            }
        };
    }
}