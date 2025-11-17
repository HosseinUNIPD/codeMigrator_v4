package com.kobil.ssms.kernel.logic.logic.util;

import java.sql.SQLException;
import java.util.List;

import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.RollbackException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.ParameterExpression;

import org.hibernate.exception.LockAcquisitionException;

import com.kobil.ssms.kernel.logic.logic.jpa.SsmsEnumParameter;
import com.kobil.ssms.kernel.logic.logic.jpa.SsmsNumberListParameter;
import com.kobil.ssms.kernel.logic.logic.jpa.SsmsNumberParameter;
import com.kobil.ssms.kernel.logic.logic.jpa.SsmsParameter;

public class JPAUtils {
	
	private static final String PARAM_NAME = "ssms_param";
	
	/**
	 * This method creates {@link ParameterExpression} for given Number type object. 
	 * It is used to create parameterized Where Clause. By Default,
	 * Hibernate is not creating parameterized-Query for Numbers & Enums in Where Clause
	 * of Criteria-API. Therefore, we need to use {@link ParameterExpression}
	 * for parameterized where condition.
	 * 
	 * @param cb - instance of {@link CriteriaBuilder}
	 * @param ssmsParameters - list of {@link SsmsParameter}
	 * @param value - value of type {@link Number}
	 * @return {@link ParameterExpression}&lt;Number&gt;
	 */
	@SuppressWarnings("unchecked")
	public static <T extends Number> ParameterExpression<T> createParameterExpression(CriteriaBuilder cb,
			List<SsmsParameter> ssmsParameters, T value) {
		
		if(cb == null) {
			throw new IllegalArgumentException("criteriaBuilder must not be null.");
		}
		
		if(ssmsParameters == null) {
			throw new IllegalArgumentException("ssmsParameters must not be null.");
		}
		
		if(value == null) {
			throw new IllegalArgumentException("value must not be null.");
		}
		
		Class<T> parameterClass = (Class<T>) value.getClass();
		ParameterExpression<T> parameter = cb.parameter(parameterClass, PARAM_NAME + ssmsParameters.size());
		SsmsParameter ssmsNumberParameter = new SsmsNumberParameter<T>(parameter, value);
		
		ssmsParameters.add(ssmsNumberParameter);

		return parameter;
	}
	
	/**
	 * This method creates {@link ParameterExpression} for given List of Number type objects. 
	 * It is used to create parameterized Where Clause. By Default,
	 * Hibernate is not creating parameterized-Query for Numbers & Enums in Where Clause
	 * of Criteria-API. Therefore, we need to use {@link ParameterExpression}
	 * for parameterized where condition.
	 * 
	 * @param cb - instance of {@link CriteriaBuilder}
	 * @param ssmsParameters - list of {@link SsmsParameter}
	 * @param value - value of type list of {@link Number}
	 * @return {@link ParameterExpression<Number>}
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static <T extends Number> ParameterExpression<List> createParameterExpression(CriteriaBuilder cb,
			List<SsmsParameter> ssmsParameters, List<T> values) {
		
		if(cb == null) {
			throw new IllegalArgumentException("criteriaBuilder must not be null.");
		}
		
		if(ssmsParameters == null) {
			throw new IllegalArgumentException("ssmsParameters must not be null.");
		}
		
		if(values == null) {
			throw new IllegalArgumentException("value must not be null.");
		}
		
		ParameterExpression<List> parameter = cb.parameter(List.class, PARAM_NAME + ssmsParameters.size());
		SsmsParameter ssmsNumberParameter = new SsmsNumberListParameter(parameter, values);
		
		ssmsParameters.add(ssmsNumberParameter);

		return parameter;
	}
	
	/**
	 * This method creates {@link ParameterExpression} for given Enum type object. 
	 * It is used to create parameterized Where Clause. By Default,
	 * Hibernate is not creating parameterized-Query for Numbers & Enums in Where Clause
	 * of Criteria-API. Therefore, we need to use {@link ParameterExpression}
	 * for parameterized where condition.
	 * 
	 * @param cb - instance of {@link CriteriaBuilder}
	 * @param ssmsParameters - list of {@link SsmsParameter}
	 * @param value - value of type T 
	 * @return {@link ParameterExpression}&lt;T extends Enum&lt;T&gt;&gt;
	 */
	@SuppressWarnings("unchecked")
	public static <T extends Enum<T>> ParameterExpression<T> createParameterExpression(CriteriaBuilder cb,
			List<SsmsParameter> ssmsParameters, T value) {
		
		if(cb == null) {
			throw new IllegalArgumentException("criteriaBuilder must not be null.");
		}
		
		if(ssmsParameters == null) {
			throw new IllegalArgumentException("ssmsParameters must not be null.");
		}
		
		if(value == null) {
			throw new IllegalArgumentException("value must not be null.");
		}
		
		Class<T> parameterClass = (Class<T>) value.getClass();
		ParameterExpression<T> parameter = cb.parameter(parameterClass, PARAM_NAME + ssmsParameters.size());
		SsmsParameter ssmsEnumParameter = new SsmsEnumParameter<T>(parameter, value);
		
		ssmsParameters.add(ssmsEnumParameter);

		return parameter;
	}

	/**
	 * This method is used in conjunction with 
	 * {@link #createParameterExpression(CriteriaBuilder, List, Number)} and 
	 * {@link #createParameterExpression(CriteriaBuilder, List, Enum)}
	 * to set parameter to the generated {@link TypedQuery}.
	 * 
	 * @param typedQuery- instance of {@link TypedQuery}
	 * @param ssmsParameters - list of {@link SsmsParameter} 
	 */
	public static void setParameters(final TypedQuery<?> typedQuery,
			List<SsmsParameter> ssmsParameters) {
		
		if(typedQuery == null) {
			throw new IllegalArgumentException("typedQuery must not be null.");
		}
		
		if(ssmsParameters == null) {
			throw new IllegalArgumentException("ssmsParameters must not be null or empty.");
		}
		
		for (int itr = 0; itr < ssmsParameters.size(); itr++) {
			SsmsParameter ssmsParameter = ssmsParameters.get(itr);
			typedQuery.setParameter(ssmsParameter.getParameterExpression().getName(), ssmsParameter.getValue());			
		}
	}

	/*
     * This constant is used to re-try the transaction, if it is roll backed by Deadlock
     */
    private static final String LOCK_WAIT_TIMEOUT_STATE = "41000";

	public static boolean isOptimisticLockException(Exception e){
		
		return (e instanceof OptimisticLockException
				|| (e instanceof PersistenceException 
						&& e.getCause() != null 
						&& e.getCause() instanceof OptimisticLockException)  
				|| (e instanceof RollbackException 
						&& e.getCause() != null 
						&& e.getCause() instanceof OptimisticLockException));
	}
	
	
    public static boolean isLockWaitTimeoutException(Exception e) {
    	Exception e1 = (Exception) e.getCause();
    	if(e instanceof LockAcquisitionException) {
    		return true;
    	}
		while (e1 != null) {
			if(e1 instanceof SQLException){
				SQLException sqle = (SQLException) e1;
				if(LOCK_WAIT_TIMEOUT_STATE.equals(sqle.getSQLState())) {
					return true;
				}
				return false;
			} else {
				e1 = (Exception) e1.getCause();
			}
		}
		
		return false;
    }
	
}
