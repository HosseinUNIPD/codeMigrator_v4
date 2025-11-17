package com.kobil.ssms.kernel.logic.logic.jpa;

import java.util.List;

import jakarta.persistence.criteria.ParameterExpression;

/**
 * Represents SsmsParameter of type List of Numbers.
 * It holds {@link ParameterExpression} of type List of Numbers or it's sub-type and it's value.
 *  
 * @author Tarana Desai
 *
 * @param <T>
 */
public class SsmsNumberListParameter <T extends Number> implements SsmsParameter {
	
	private ParameterExpression<List<T>> param;

	private List<T> values;

	public SsmsNumberListParameter(ParameterExpression<List<T>> param, List<T> values) {
		this.param = param;
		this.values = values;
	}

	@Override
	public ParameterExpression<List<T>> getParameterExpression() {
		return param;
	}

	@Override
	public List<T> getValue() {
		return values;
	}	

}
