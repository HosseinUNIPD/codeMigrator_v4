package com.kobil.ssms.kernel.logic.presentation.b2b;

import com.kobil.ssms.kernel.logic.logic.pagination.OrderInput;

public class OrderResult extends OrderInput {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3638443808650778070L;


	public OrderResult(String field, boolean ascending) {
		super(field, ascending);
	}


	public OrderResult(OrderInput orderInput) {
		super(orderInput.getField(), orderInput.isAscending());
	}

}
