package com.kobil.ssms.kernel.logic.logic.filter;

/**
 * extracted from {@link InternalSearchFilter}. Please ask the author of that class if you want to know what {@link #PRESENT} is about.
 * 
 * @author Marcus Lippert
 *
 * TODO:
 * Can't we use an ENUM for this?
 */
public class FilterType {
	
	public static final int STRING = 0;
	public static final int DATE = 1;
	public static final int NUMERIC = 2;
	public static final int BOOLEAN = 3;
	/**
	 * The data type of the value is a present (not null)
	 */
	public static final int PRESENT = 4;
	
	public static final int ENUM = 5;
	
	public static final int HEXSTRING = 6;

	public static final int DATE_TIME = 7;

	public static final int UUID = 8;

	private FilterType() {
		// do not instantiate
	}
	
	public static String getStringForValue(int value) {
		switch (value) {
			case STRING:
				return "STRING";
			case DATE:
				return "DATE";
			case NUMERIC:
				return "NUMERIC";
			case BOOLEAN:
				return "BOOLEAN";
			case PRESENT:
				return "PRESENT";
			case ENUM:
				return "ENUM";
			case HEXSTRING:
				return "HEXSTRING";
			case DATE_TIME:
				return "DATE_TIME";
			case UUID:
				return "UUID";
		}

		throw new IllegalArgumentException("Unknown value: " + value);
	}
}
