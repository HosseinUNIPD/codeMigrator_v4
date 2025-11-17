package com.kobil.ssms.kernel.logic.presentation.b2b;

import java.util.List;

/**
 * Java super class for range/pageable responses:
 * 
 * Main purpose - to provide {@link RangeResponse#moreExist} flag that
 * will indicate whether additional data is available after current range
 * 
 * @author Konstantin Shchenyatskiy
 *
 */
public class RangeResponse<T> {

	public RangeResponse() {
	}

	public RangeResponse(List<T> values, boolean moreExist) {
		this.values = values;
		this.moreExist = moreExist;
	}

	private List<T> values;

	private Boolean moreExist;
	
	private OrderResult order;

	/**
	 * Returns list of entities
	 *
	 * @return {@link List} of {@link T} entities
	 */
	public List<T> getValues() {
		return values;
	}

	public void setValues(List<T> values) {
		this.values = values;
	}


	/**
	 * Whether more results exists or not according to current range.
	 *
	 * @return {@link boolean} - false, if next value does not exist after this range,
	 *         otherwise - true.
	 * 
	 */
	public Boolean isMoreExist() {
		return moreExist;
	}

	public void setMoreExist(boolean moreExist) {
		this.moreExist = moreExist;
	}

	/**
	 * @return the object that contains info about order of item in the resultList.
	 */
	public OrderResult getOrder() {
		return order;
	}

	/**
	 * @param order - the object that contains info about order of item in the resultList.
	 */
	public void setOrder(OrderResult order) {
		this.order = order;
	}
	
	
}