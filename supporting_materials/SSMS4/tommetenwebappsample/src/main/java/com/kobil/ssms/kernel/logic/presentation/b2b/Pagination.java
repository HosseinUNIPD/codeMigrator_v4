package com.kobil.ssms.kernel.logic.presentation.b2b;

/**
 * @author yuriy.lebedyev
 *
 */
public class Pagination {
	
	private RangeResult range;
	private OrderResult order;
	
	public Pagination() {
		range = new RangeResult(0, null);
		order = new OrderResult(null, true);
	}
	
	public Pagination(OrderResult order) {
		this.order = order;
	}

	public RangeResult getRange() {
		return range;
	}
	public void setRange(RangeResult range) {
		this.range = range;
	}
	public OrderResult getOrder() {
		return order;
	}
	public void setOrder(OrderResult order) {
		this.order = order;
	}
	
	public void setMoreExist(Boolean isMoreExist) {
		if(range != null) {
			range.setMoreExist(isMoreExist);
		}
	}

	@Override
	public String toString() {
		return "Pagination [range=" + (range == null ? "<not set>" : range.toString()) + ", order=" + (order == null ? "<not set>" : order.toString()) + "]";
	}
}
