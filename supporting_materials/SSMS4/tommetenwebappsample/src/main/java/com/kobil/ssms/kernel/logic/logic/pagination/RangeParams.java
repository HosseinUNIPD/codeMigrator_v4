/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.pagination;

import com.kobil.ssms.kernel.logic.Constants;

/**
 * @author emil
 *
 */
public class RangeParams {
	
	private Integer from;
	private Integer limit;
	
	private final String INVALID_PARAMS_MESSAGE = "RangeParams: 'from' & 'limit' can only be both not null, 'limit' greater than 0, 'from' equals or greater than 0"; 
	private final String INVALID_LIMIT_MESSAGE = "Error, the limit range value is more than [%s].";

	public RangeParams(Integer from, Integer limit) {
		this.from = from;
		this.limit = limit;
	}
	
	public Integer getFrom() {
		return from;
	}
	public void setFrom(Integer from) {
		this.from = from;
	}
	public Integer getLimit() {
		return limit;
	}
	public void setLimit(Integer limit) {
		this.limit = limit;
	}
	
	
	public void validate() {
		if (from == null || limit == null || from < 0 || limit < 1) {
			throw new IllegalArgumentException(INVALID_PARAMS_MESSAGE);
		}
		if (limit > Constants.MAX_LIMIT_FOR_RANGE_REQUESTS) {
			throw new IllegalArgumentException(
					String.format(INVALID_LIMIT_MESSAGE, Constants.MAX_LIMIT_FOR_RANGE_REQUESTS));
		}
	}

	@Override
	public String toString() {
		return "RangeParams [from=" + from + ", limit=" + limit + "]";
	}
	
	
}
