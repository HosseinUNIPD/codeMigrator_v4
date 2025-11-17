package com.kobil.ssms.kernel.logic.logic.jpa;

import jakarta.persistence.criteria.ParameterExpression;

/**
 * Represents SsmsParameter of type Number.
 * It holds {@link ParameterExpression} of type Number or it's sub-type and it's value.
 *  
 * @author Tarana Desai
 *
 * @param <T>
 */
public class SsmsNumberParameter<T extends Number> implements SsmsParameter {

	private ParameterExpression<T> param;

	private T value;

	public SsmsNumberParameter(ParameterExpression<T> param, T value) {
		this.param = param;
		this.value = value;
	}

	@Override
	public ParameterExpression<T> getParameterExpression() {
		return param;
	}

	@Override
	public T getValue() {
		return value;
	}
}
