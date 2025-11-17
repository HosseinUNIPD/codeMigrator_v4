package com.kobil.ssms.kernel.logic.presentation.b2b;

/**
 * Class for range(pagination) input parameters
 */
public class RangeInput {
	private Integer from;
	private Integer limit;

	public RangeInput() {
	}

	public RangeInput(Integer from, Integer limit) {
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

	@Override
	public String toString() {
		return "RangeInput[" + "from=" + (from == null ? "<null>" : from) + ", limit=" + (limit == null ?
				"<null>" :
				limit) + ']';
	}
}
