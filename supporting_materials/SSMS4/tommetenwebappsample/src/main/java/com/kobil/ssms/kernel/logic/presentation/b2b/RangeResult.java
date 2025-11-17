package com.kobil.ssms.kernel.logic.presentation.b2b;

/**
 * Class for range(pagination) result data
 */
public class RangeResult extends RangeInput{
	private Boolean moreExist = false;

	public RangeResult(RangeInput rangeInput) {
		super(rangeInput.getFrom(), rangeInput.getLimit());
	}

	public RangeResult(Integer from, Integer limit) {
		super(from, limit);
	}

	public Boolean isMoreExist() {
		return moreExist;
	}

	public void setMoreExist(Boolean moreExist) {
		this.moreExist = moreExist;
	}

	@Override
	public String toString() {
		return "RangeInput[from=" + (getFrom() == null ? "<null>" : getFrom()) + ", limit=" + (getLimit() == null ?
				"<null>" : getLimit()) + ", moreExists=" + (moreExist == null ? "<null>" : moreExist) + ']';
	}
}
