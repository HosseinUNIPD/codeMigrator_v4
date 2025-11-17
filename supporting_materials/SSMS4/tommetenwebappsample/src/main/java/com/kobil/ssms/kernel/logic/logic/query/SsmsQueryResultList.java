package com.kobil.ssms.kernel.logic.logic.query;

import java.util.List;

import com.kobil.ssms.kernel.logic.presentation.b2b.OrderResult;

/**
 * @author Tarana Desai
 *
 */
public class SsmsQueryResultList<T> {
	
	private List<T> resultList;
	
	private boolean tooLargeTableData = false;
	
	
	/**
	 * the object that contains info about order of item in the resultList. 
	 */
	private OrderResult orderResult;

	public List<T> getResultList() {
		return resultList;
	}

	public void setResultList(List<T> resultList) {
		this.resultList = resultList;
	}

	public boolean isTooLargeTableData() {
		return tooLargeTableData;
	}

	public void setTooLargeTableData(boolean tooLargeTableData) {
		this.tooLargeTableData = tooLargeTableData;
	}

	/**
	 * @return the object that contains info about order of item in the resultList.
	 */
	public OrderResult getOrderResult() {
		return orderResult;
	}

	/**
	 * @param orderResult
	 */
	public void setOrderResult(OrderResult orderResult) {
		this.orderResult = orderResult;
	}
	
}
