package com.kobil.ssms.kernel.logic.logic.pagination;

import java.io.Serializable;

public class OrderInput implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 3555974329191608427L;
	
	private String field;   
	private boolean ascending = false;
	
	
	public OrderInput() {
		super();
	}
	public OrderInput(String field, boolean ascending) {
		super();
		this.field = field;
		this.ascending = ascending;
	}
	public OrderInput(String orderfield) {
		super();
		this.field = orderfield;
	}
	

	public String getField() {
		return field;
	}
	public void setField(String sortField) {
		this.field = sortField;
	}
	public boolean isAscending() {
		return ascending;
	}
	public void setAscending(boolean ascending) {
		this.ascending = ascending;
	}
	@Override
	public String toString() {
		return "OrderInput [field=" + field + ", ascending=" + ascending + "]";
	}

}
