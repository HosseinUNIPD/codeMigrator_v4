package com.kobil.ssms.kernel.logic.exception;

import java.util.Set;

import javax.validation.ConstraintViolation;

import com.kobil.ssms.kernel.logic.util.StringUtils;


/**
 * @author Lucas Satabin
 * 
 */
public class SettingsException extends Exception {

	private String message = "";
	
	/**
     * @param <E>
	 * @param message
     */
    public <E> SettingsException(Set<ConstraintViolation<E>> errorSet) {
    	super("");
    	StringBuffer sb = new StringBuffer();
		for (ConstraintViolation<E> violation : errorSet) {
			sb.append(StringUtils.convertKeyToName(violation.getPropertyPath().toString()));
			sb.append(" - ");
			sb.append(violation.getMessage());
			sb.append(". ");
		}
    	message = sb.toString();       
    }
	
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /**
     * @param message
     */
    public SettingsException(String message) {
        super(message);
    }

    /**
     * @param message
     * @param inner
     */
    public SettingsException(String message, Throwable inner) {
        super(message, inner);
    }

    public void setMessage(String m){
    	this.message = m;
    }
    
    @Override
    public String getMessage() {
    	return this.message+super.getMessage();
    }

}
