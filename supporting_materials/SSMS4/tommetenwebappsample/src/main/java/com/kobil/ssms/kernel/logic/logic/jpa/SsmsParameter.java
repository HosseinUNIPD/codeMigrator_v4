package com.kobil.ssms.kernel.logic.logic.jpa;

import jakarta.persistence.criteria.ParameterExpression;

/**
 * @author Tarana Desai
 *
 */

public interface SsmsParameter {
	
	public ParameterExpression<?> getParameterExpression();

	public Object getValue();
}