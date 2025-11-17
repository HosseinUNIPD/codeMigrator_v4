package com.kobil.ssms.kernel.logic.logic.jpa;

import jakarta.persistence.criteria.ParameterExpression;

/**
 * Represents SsmsParameter of type Enum.
 * It holds {@link ParameterExpression} of type Enum or it's sub-type and it's value.
 * 
 * @author Tarana Desai
 *
 * @param <T>
 */
public class SsmsEnumParameter<T extends Enum<T>> implements SsmsParameter {

	private ParameterExpression<T> param;

	private T value;

	public SsmsEnumParameter(ParameterExpression<T> param, T value) {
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
