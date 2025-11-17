package com.kobil.ssms.kernel.logic.logic.filter;


/**
 * Filter Object to support high level logical operations like:
 * ((X & Y) | (Z))
 * ((X | Z) & (A & B)) 
 *
 * The class contains to filter collections, one for the internal filter (backend) 
 * and another for filters from user input (frontend).
 *
 * Only used internally
 * 
 * @author Simon Kulessa
 */
public class CombinedFilter {

	/** logical operator */
	private LogicalOperators logicalConnector;

	/** first collection of filters */
	private FilterCollection<? extends InternalSearchFilter> internalFilter;
	
	/** second collection of filters */
	private FilterCollection<? extends InternalSearchFilter> userFilter;

	/**
	 *
	 * @param logicalConnector		logical operator
	 * @param internalFilters			filter collection a
	 * @param userFilters			filter collection b
	 */
	public CombinedFilter(
			final LogicalOperators logicalConnector, 
			final FilterCollection<? extends InternalSearchFilter> internalFilters, 
			final FilterCollection<? extends InternalSearchFilter> userFilters) {

		assert(logicalConnector != null);
		assert(internalFilters != null);
		assert(userFilters != null);

		this.logicalConnector = logicalConnector;
		this.internalFilter = internalFilters;
		this.userFilter = userFilters;
	}

	public LogicalOperators getLogicalConnector() {
		return logicalConnector;
	}

	public FilterCollection<? extends InternalSearchFilter> getInternalFilter() {
		return internalFilter;
	}

	public FilterCollection<? extends InternalSearchFilter> getUserFilter() {
		return userFilter;
	}
}
