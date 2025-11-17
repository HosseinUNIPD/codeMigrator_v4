package com.kobil.ssms.kernel.logic.logic.filter.jpa;


import jakarta.persistence.criteria.Expression;

public class SortExpression<T> {

	private Expression<T> exression;
	private boolean ascesing;
	
	
	public SortExpression(Expression<T> exression, boolean ascesing) {
		super();
		this.exression = exression;
		this.ascesing = ascesing;
	}
	
	
	public Expression<T> getExression() {
		return exression;
	}
	public void setExression(Expression<T> exression) {
		this.exression = exression;
	}
	public boolean isAscesing() {
		return ascesing;
	}
	public void setAscesing(boolean ascesing) {
		this.ascesing = ascesing;
	}
	
	
}
