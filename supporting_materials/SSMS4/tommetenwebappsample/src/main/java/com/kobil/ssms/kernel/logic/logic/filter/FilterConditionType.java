package com.kobil.ssms.kernel.logic.logic.filter;

/**
 * 
 * This enumeration contains all the allowed filter types.
 * 
 * @author Lucas Satabin
 * @author Simon Kulessa
 * 
 */
public enum FilterConditionType {

    /**
     * Equal filter
     */
    EQUALS("dialog.advancedSearch.table.type.equals"),
    /**
     * Not equal filter
     */
    NEQUALS("dialog.advancedSearch.table.type.notEquals"),
    
    /**
     * Greater than filter
     */
    GREATER("dialog.advancedSearch.table.type.greater"),
    
    /**
     * Greater or equals than filter
     * NOTICE: no resource key value, because it will not be explictly selectable by the user
     */
    GREATER_EQUALS("dialog.advancedSearch.table.type.greaterequals"),
    
    /**
     * Lesser than filter
     */
    LESSER("dialog.advancedSearch.table.type.lesser"),

    /**
     * Exact value
     */
    IS("dialog.advancedSearch.table.type.is"),
    
    /**
     * Value is null
     * NOTICE: no resource key value, because it will not be explictly selectable by the user
     */
    ISNULL("dialog.advancedSearch.table.type.isnull"),

    /**
     * Value is not null
     * NOTICE: no resource key value, because it will not be explictly selectable by the user
     */
    ISNOTNULL("dialog.advancedSearch.table.type.isnotnull");

    private String key;

    /**
     * Creates a new filter type.
     * 
     * @param key
     *            filter name
     */
    FilterConditionType(final String key) {
        this.key = key;
    }

    /**
     * @return the name
     */
    public String getKey() {
        return key;
    }

    /*
     * (non-Javadoc)
     * 
     * @see java.lang.Enum#toString()
     */
    @Override
    public String toString() {
        return key;
    }

	/**
     * Converts the name to the matching FilterType
     * 
     * @param key		name
     * @return			matching FilterType
     *
     * @throws IllegalArgumentException		if the name does not match a existing filter type.
     */
    public static FilterConditionType getFilterTypeFromName(final String key) 
    		throws IllegalArgumentException {

    	assert key != null : "key == null";
    	
    	// We do not know, if this case is expected to work - if not we can remove it
        if (key == null || key.isEmpty()) {
            return EQUALS;
        }

        if (EQUALS.getKey().equals(key)) {
            return EQUALS;
        }
        if (NEQUALS.getKey().equals(key)) {
            return NEQUALS;
        }
        if (GREATER.getKey().equals(key)) {
            return GREATER;
        }
        if (GREATER_EQUALS.getKey().equals(key)) {
            return GREATER_EQUALS;
        }
        if (LESSER.getKey().equals(key)) {
            return LESSER;
        }
        if (IS.getKey().equals(key)) {
            return IS;
        }
        if (ISNULL.getKey().equals(key)) {
            return ISNULL;
        }
        if (ISNOTNULL.getKey().equals(key)) {
            return ISNOTNULL;
        }

        throw new IllegalArgumentException("Unknown filter type");
    }

	public static String resolveFilterType(final FilterConditionType condition) 
			throws IllegalArgumentException {

		String result;

        switch (condition) {
	    	case IS:
	    		result = "=";
	    		break;
        	case ISNULL:
        		result = "IS NULL";
        		break;
        	case ISNOTNULL:
        		result = "IS NOT NULL";
        		break;
        	case EQUALS:
                result = "LIKE";
                break;
        	case GREATER_EQUALS:
        		result = ">=";
        		break;
            case NEQUALS:
                result = "NOT LIKE";
                break;
            case GREATER:
                result = ">";
                break;
            case LESSER:
                result = "<";
                break;
			default:
				throw new IllegalArgumentException("No such condition : " + condition);
        }

        return result;
	}

	public static FilterConditionType[] usableFilters() {
		return new FilterConditionType[]{
				FilterConditionType.EQUALS,
				FilterConditionType.NEQUALS,
				FilterConditionType.GREATER,
				FilterConditionType.LESSER
		};
	}
}
