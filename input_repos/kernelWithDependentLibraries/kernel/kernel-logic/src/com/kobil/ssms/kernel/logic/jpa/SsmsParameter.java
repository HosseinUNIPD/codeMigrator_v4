package com.kobil.ssms.kernel.logic.jpa;

import javax.persistence.criteria.ParameterExpression;

/**
 * @author Tarana Desai
 *
 */

public interface SsmsParameter {
	
	public ParameterExpression<?> getParameterExpression();

	public Object getValue();
}