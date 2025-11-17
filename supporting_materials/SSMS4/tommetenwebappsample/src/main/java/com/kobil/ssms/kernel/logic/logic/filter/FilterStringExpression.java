package com.kobil.ssms.kernel.logic.logic.filter;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterHelper;

/**
 * this class deals with a string bases expression, that describes a filter.
 * currently accepting "(..=..) [[and|or] (..=..)]*"
 * 
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class FilterStringExpression {

	private final static Logger logger = LogManager.getLogger(FilterStringExpression.class);
	
	private static Map<String, FilterConditionType> filterConditionOpMap = new HashMap<String, FilterConditionType>();

	static {
		filterConditionOpMap.put("=", FilterConditionType.EQUALS);
		filterConditionOpMap.put(">", FilterConditionType.GREATER);
		filterConditionOpMap.put("<", FilterConditionType.LESSER);
		filterConditionOpMap.put("!=", FilterConditionType.NEQUALS);
	}

	/**
	 * currently accepting "(..=..) [[and|or] (..=..)]*"
	 * 
	 * @param filterExpressionString
	 * @return
	 * @throws IOException
	 */
	public static FilterCollection<InternalSearchFilter> parseString(
			Map<String, JPAFilterColumnInfo> allowedFilters,
			String filterExpressionString) {
		FilterCollection<InternalSearchFilter> result = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);
		Scanner scanner = new Scanner(filterExpressionString.trim());
		scanner.useDelimiter("");
		try {
			int nextfilterID=0;
			result.addFilter(readBracketExpression(scanner, allowedFilters,nextfilterID++));
			while (scanner.hasNext()) {
				String op = getTokenOrThrowException(scanner, "\\s*and||or\\s*");
				if (op.endsWith("or")) {
					result.setConnector(LogicalOperators.OR);
				}
				result.addFilter(readBracketExpression(scanner, allowedFilters,nextfilterID++));
			}
		} catch (IOException e) {
			logger.info("could not parse [" + filterExpressionString + "]: " + e.getMessage(), e);
			return null;
		} finally {
			try { scanner.close(); } catch (Exception e) { /* do nothing */}
		}
		return result;
	}

	private static InternalSearchFilter readBracketExpression(Scanner scanner,
			Map<String, JPAFilterColumnInfo> allowedFilters,int id) throws IOException {

		// opening bracket
		getTokenOrThrowException(scanner, "[ ]*\\([ ]*");
		String key = getTokenOrThrowException(scanner, "[a-zA-Z0-9]+");
		// operator
		String op = getTokenOrThrowException(scanner, "[ ]*[!]?[=<>][ ]*?").trim();
		String value;
		// is an escaped sequence?
		if (scanner.hasNext("\\\"")) {
			scanner.skip("\\\"");
			// read all until "
			value = getTokenOrThrowException(scanner, "[^\\\"]*");
			// skip the "
			scanner.skip("\\\"");
		} else {
			// read all until )
			value = getTokenOrThrowException(scanner, "[^\\)]+");
		}
		// closing bracket
		getTokenOrThrowException(scanner, ("[ ]*\\)[ ]*"));

		// get jpa column reference
		JPAFilterColumnInfo jpaFilterColumnInfo = allowedFilters.get(key);
		if (jpaFilterColumnInfo == null) {
			throw new IOException("filter id [" + key
					+ "] is not allowed");
		}
		// map operator to filter condition
		FilterConditionType filterConditionType = filterConditionOpMap.get(op);
		if (filterConditionType == null) {
			throw new IOException("illegal operator [" + op + "]");
		}
		switch (jpaFilterColumnInfo.getFilterType()) {
		case FilterType.BOOLEAN:
			return JPAFilterHelper.createBooleanInternalSearchFilter(id,
					jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					Boolean.parseBoolean(value));
		case FilterType.DATE:
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			try {
				return JPAFilterHelper.createDateInternalSearchFilter(id,
						jpaFilterColumnInfo.getJPAReference(), filterConditionType,
						simpleDateFormat.parse(value));
			} catch (ParseException e) {
				throw new IOException(e);
			} 
		case FilterType.DATE_TIME:
			SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			try {
				return JPAFilterHelper.createDateTimeInternalSearchFilter(id, jpaFilterColumnInfo.getJPAReference(),
						filterConditionType, df.parse(value));
			} catch (ParseException e) {
				throw new IOException(e);
			}
		case FilterType.NUMERIC:
			return JPAFilterHelper.createNumericInternalSearchFilter(id,
					jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					Long.parseLong(value));
		case FilterType.STRING:
			return JPAFilterHelper.createStringInternalSearchFilter(id,
					jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					value);
		case FilterType.HEXSTRING:
			return JPAFilterHelper.createHexStringInternalSearchFilter(id,
					jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					value);
		case FilterType.PRESENT:
			return JPAFilterHelper.createPresentInternalSearchFilter(id,
					jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					Boolean.parseBoolean(value));
		case FilterType.ENUM:
			return JPAFilterHelper.createEnumInternalSearchFilter(id, jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					value);		
		case FilterType.UUID:
			return JPAFilterHelper.createUUIDInternalSearchFilter(id, jpaFilterColumnInfo.getJPAReference(), filterConditionType,
					value);			
		default:
			throw new IOException("unknown filter type: "+jpaFilterColumnInfo.getFilterType());
		}
	}

	private static String getTokenOrThrowException(Scanner scanner,
			String pattern) throws IOException {
		String result = scanner.findInLine(pattern);
		if (result == null) {
			throw new IOException(
					"did not find match for pattern [" + pattern + "]");
		}
		return result;
	}

}
