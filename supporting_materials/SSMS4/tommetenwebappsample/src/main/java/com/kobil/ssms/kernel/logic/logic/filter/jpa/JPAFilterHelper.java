package com.kobil.ssms.kernel.logic.logic.filter.jpa;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.metamodel.Attribute;

import com.kobil.ssms.kernel.logic.logic.exception.SearchFilterConversionException;
import com.kobil.ssms.kernel.logic.logic.filter.FilterColumnInfo;
import com.kobil.ssms.kernel.logic.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.logic.filter.FilterRegistry;
import com.kobil.ssms.kernel.logic.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.presentation.jsf.ViewConstants;

public class JPAFilterHelper {

	/**
	 * Utility class
	 */
	private JPAFilterHelper() {
	}

	/**
	 * Creates a SearchFilter of the FilterType NUMERIC.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return
	 */
	public static InternalSearchFilter createNumericInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, int value) {

		return createNumericInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createNumericInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, int value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.NUMERIC,
				joinAttribute), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType NUMERIC.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return
	 */
	public static InternalSearchFilter createNumericInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, long value) {

		return createNumericInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createNumericInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, long value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.NUMERIC,
				joinAttribute), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType STRING.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return
	 */
	public static InternalSearchFilter createStringInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, String value) {

		return createStringInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createStringInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, String value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.STRING,
				joinAttribute), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType HEXSTRING.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return
	 * @throws NumberFormatException
	 * 			if the given value is not hex string 
	 */
	public static InternalSearchFilter createHexStringInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, String value) throws NumberFormatException {

		return createHexStringInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createHexStringInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, String value) throws NumberFormatException {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.HEXSTRING,
				joinAttribute), Long.parseLong(value, 16));
	}

	/**
	 * Creates a SearchFilter of the FilterType DATE.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return
	 */
	public static InternalSearchFilter createDateInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, Date value) {

		return createDateInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createDateInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, Date value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.DATE,
				joinAttribute), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType DATE_TIME.
	 * 
	 * @param id				id of the filter (unique)
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * 
	 * @return {@link InternalSearchFilter}
	 */
	public static InternalSearchFilter createDateTimeInternalSearchFilter(final int id,
			final Attribute<?, ?> jpaAttribute, final FilterConditionType condition, final Date value) {

		return createDateTimeInternalSearchFilter(id, jpaAttribute, null, condition, value);

	}

	public static InternalSearchFilter createDateTimeInternalSearchFilter(final int id,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute,
			final FilterConditionType condition, final Date value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.DATE_TIME,
				joinAttribute), value);

	}

	/**
	 * Creates a SearchFilter of the FilterType BOOLEAN.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return {@link InternalSearchFilter}
	 */
	public static InternalSearchFilter createBooleanInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, boolean value) {

		return createBooleanInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createBooleanInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, boolean value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.BOOLEAN,
				joinAttribute), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType PRESENT.
	 * 
	 * @param id
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * @return {@link InternalSearchFilter}
	 */
	public static InternalSearchFilter createPresentInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			FilterConditionType condition, boolean value) {

		return createPresentInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}

	public static InternalSearchFilter createPresentInternalSearchFilter(int id, Attribute<?, ?> jpaAttribute,
			Attribute<?, ?> joinAttribute, FilterConditionType condition, boolean value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.PRESENT,
				joinAttribute), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType NUMERIC.
	 * 
	 * @param id				id of the filter (unique)
	 * @param view				view
	 * @param jpaAttribute		jpa attribute
	 * @param condition			condition
	 * @param value 			value
	 *
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             if no matching filter information has been registered
	 */
	public static UsableSearchFilter createNumericUsableSearchFilter(int id, final ViewConstants view,
			Attribute<?, ?> jpaAttribute, FilterConditionType condition, int value) {

		return createNumericUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createNumericUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
			int value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.NUMERIC, joinAttribute);
		return new UsableSearchFilter(view, id, condition, info, Integer.toString(value), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType NUMERIC.
	 * 
	 * @param id				id of the filter (unique)
	 * @param view				view
	 * @param jpaAttribute		jpa attribute
	 * @param condition			condition
	 * @param value				value
	 * 
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             if no matching filter information has been registered
	 */
	public static UsableSearchFilter createNumericUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, FilterConditionType condition, long value) {

		return createNumericUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createNumericUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
			long value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.NUMERIC, joinAttribute);
		return new UsableSearchFilter(view, id, condition, info, Long.toString(value), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType STRING.
	 * 
	 * @param id				id of the filter (unique)
	 * @param view				view
	 * @param jpaAttribute		jpa attribute
	 * @param condition			condition
	 * @param value				value
	 *
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             if no matching filter information has been registered
	 */
	public static UsableSearchFilter createStringUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, FilterConditionType condition, String value) {

		return createStringUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createStringUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
			String value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.STRING, joinAttribute);
		return new UsableSearchFilter(view, id, condition, info, value, value);
	}

	/**
	 * Creates a SearchFilter of the FilterType HEXSTRING.
	 * 
	 * @param id				id of the filter (unique)
	 * @param view				view
	 * @param jpaAttribute		jpa attribute
	 * @param condition			condition
	 * @param value				value
	 *
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             	if no matching filter information has been registered
	 * @throws NumberFormatException
	 * 				if the given value is not hex string
	 */
	public static UsableSearchFilter createHexStringUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, FilterConditionType condition, String value) throws SearchFilterConversionException {

		return createHexStringUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createHexStringUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
			String value) throws SearchFilterConversionException {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.HEXSTRING, joinAttribute);

		long convertedValue;
		try {
			convertedValue = Long.parseLong(value, 16);
		} catch (NumberFormatException e) {
			throw new SearchFilterConversionException("The given value (" + value + ") is not a valid hex value.", e);
		}

		return new UsableSearchFilter(view, id, condition, info, value, convertedValue);
	}

	/**
	 * Creates a SearchFilter of the FilterType DATE.
	 * 
	 * @param id				id of the filter (unique)
	 * @param view				view
	 * @param locale			locale
	 * @param jpaAttribute		jpa attribute
	 * @param condition			condition
	 * @param value				value
	 * 
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             if no matching filter information has been registered
	 */
	public static UsableSearchFilter createDateUsableSearchFilter(int id, final ViewConstants view,
			final Locale locale, final Attribute<?, ?> jpaAttribute, FilterConditionType condition, Date value) {

		return createDateUsableSearchFilter(id, view, locale, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createDateUsableSearchFilter(int id, final ViewConstants view,
			final Locale locale, final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute,
			FilterConditionType condition, Date value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.DATE, joinAttribute);

		DateFormat df = UsableSearchFilter.getDateFormatter(locale);
		return new UsableSearchFilter(view, id, condition, info, df.format(value), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType DATE_TIME.
	 * 
	 * @param id
	 * @param view
	 * @param locale
	 * @param jpaAttribute
	 * @param condition
	 * @param value
	 * 
	 * @return {@link UsableSearchFilter}
	 */
	public static UsableSearchFilter createDateTimeUsableSearchFilter(final int id, final ViewConstants view,
			final Locale locale, final Attribute<?, ?> jpaAttribute, final FilterConditionType condition,
			final Date value) {

		return createDateTimeUsableSearchFilter(id, view, locale, jpaAttribute, null, condition, value);

	}

	public static UsableSearchFilter createDateTimeUsableSearchFilter(final int id, final ViewConstants view,
			final Locale locale, final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute,
			final FilterConditionType condition, final Date value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.DATE_TIME, joinAttribute);

		DateFormat df = UsableSearchFilter.getDateTimeFormatter(locale);
		return new UsableSearchFilter(view, id, condition, info, df.format(value), value);

	}

	/**
	 * Creates a SearchFilter of the FilterType BOOLEAN.
	 * 
	 * @param id				id of the filter (unique)
	 * @param view				view
	 * @param jpaAttribute		jpa attribute
	 * @param condition			condition
	 * @param value				value
	 * 
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             if no matching filter information has been registered
	 */
	public static UsableSearchFilter createBooleanUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, FilterConditionType condition, boolean value) {

		return createBooleanUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createBooleanUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
			boolean value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.BOOLEAN, joinAttribute);

		return new UsableSearchFilter(view, id, condition, info, Boolean.toString(value), value);
	}

	/**
	 * Creates a SearchFilter of the FilterType PRESENT.
	 * 
	 * @param id			id of the filter (unique)
	 * @param view			view
	 * @param table			filter information
	 * @param column		filter information
	 * @param condition		condition
	 * @param value			value
	 *
	 * @return {@link UsableSearchFilter}
	 * 
	 * @throws IllegalArgumentException
	 *             if no matching filter information has been registered
	 */
	public static UsableSearchFilter createPresentUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, FilterConditionType condition, boolean value) {
		return createPresentUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createPresentUsableSearchFilter(int id, final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
			boolean value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.PRESENT, joinAttribute);

		return new UsableSearchFilter(view, id, condition, info, Boolean.toString(value), value);
	}

	private static FilterColumnInfo determineFilterColumnInfo(final ViewConstants view,
			final Attribute<?, ?> jpaAttribute, int filterType, final Attribute<?, ?> joinAttribute) {

		FilterColumnInfo info = getSpecificFilter(view, jpaAttribute, filterType, joinAttribute);

		if (info == null) {
			// This is adjusted to the new id consisting of attribute and filterType.
			//
			// In case an old filter is used, the information in the exception text is
			// not entirely correct.
			throw new IllegalArgumentException("No such column information found - view: " + view + " FCI ("
					+ retrieveUnqiueID(jpaAttribute, filterType, joinAttribute) + ", " + filterType);
		}

		return info;
	}

	/**
	 * Returns the FilterColumnInfo for a specific filter.
	 * 
	 * @param view				view constant
	 * @param jpaAttribute		jpa attribute
	 * @param filterType		filter type constant
	 * 
	 * @return Returns the FilterColumnInfo object or null if no such filter
	 *         exists
	 */
	public static FilterColumnInfo getSpecificFilter(final ViewConstants view, final Attribute<?, ?> jpaAttribute,
			final int filterType, final Attribute<?, ?> joinAttribute) {
		assert jpaAttribute != null : "jpaAttribute == null";

		List<FilterColumnInfo> list = FilterRegistry.getInstance().getFiltersForView(view);
		String columnId = retrieveUnqiueID(jpaAttribute, filterType, joinAttribute);

		if (list != null) {
			for (FilterColumnInfo info : list) {
				if (info instanceof JPAFilterColumnInfo) {
					if (info.getId().equals(columnId)) {
						if (info.getFilterType() == filterType) {
							return info;
						}
					}
				}
			}
		}

		return null;
	}

	/**
	 * Retrieves a unique id for the jpa attribute
	 */
	public static String retrieveUnqiueID(final Attribute<?, ?> jpaAttribute, final int filterType,
			final Attribute<?, ?> joinAttribute) {

		StringBuilder builder = new StringBuilder();
		builder.append(jpaAttribute.getDeclaringType().getJavaType().getName());
		builder.append('.');
		builder.append(jpaAttribute.getName());
		builder.append('.');
		builder.append(FilterType.getStringForValue(filterType));

		if (joinAttribute != null) {
			// TODO : this does not work with same Join Entity name in different package.
			builder.append('.');
			builder.append(joinAttribute.getDeclaringType().getJavaType().getSimpleName());
			builder.append('.');
			builder.append(joinAttribute.getName());
		}

		return builder.toString();
	}
	
	public static boolean hasFilterForJpaClass(FilterColumnInfo filterColumnInfo, Class<?>jpaClass) {
		return filterColumnInfo.getId().contains(jpaClass.getSimpleName());
	}

	public static UsableSearchFilter createUUIDUsableSearchFilter(int id, final ViewConstants view,
																	 final Attribute<?, ?> jpaAttribute, FilterConditionType condition, UUID value) {

		return createUUIDUsableSearchFilter(id, view, jpaAttribute, null, condition, value);
	}

	public static UsableSearchFilter createUUIDUsableSearchFilter(int id, final ViewConstants view,
																	 final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute, FilterConditionType condition,
																  UUID value) {

		FilterColumnInfo info = determineFilterColumnInfo(view, jpaAttribute, FilterType.UUID, joinAttribute);
		return new UsableSearchFilter(view, id, condition, info, value.toString(), value);
	}

	public static InternalSearchFilter createEnumInternalSearchFilter(int id, final Attribute<?, ?> jpaAttribute, 
			FilterConditionType condition, Object value) {

		return createEnumInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}
	
	public static InternalSearchFilter createEnumInternalSearchFilter(int id, final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute,
			FilterConditionType condition, Object value) {

		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.ENUM, joinAttribute), value);
	}

	public static InternalSearchFilter createUUIDInternalSearchFilter(int id, final Attribute<?, ?> jpaAttribute, 
			FilterConditionType condition, Object value) {

		return createUUIDInternalSearchFilter(id, jpaAttribute, null, condition, value);
	}
	
	public static InternalSearchFilter createUUIDInternalSearchFilter(int id, final Attribute<?, ?> jpaAttribute, final Attribute<?, ?> joinAttribute,
			FilterConditionType condition, Object value) {
		return new InternalSearchFilter(id, condition, new JPAFilterColumnInfo(jpaAttribute, FilterType.UUID, joinAttribute), value);
	}

}
