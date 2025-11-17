package com.kobil.ssms.kernel.logic.logic.exception;


/**
 * @author Lucas Satabin
 * 
 */
public class ConfigurationException extends Exception {

	private String message = "";
	
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /**
     * @param message
     */
    public ConfigurationException(String message) {
        super(message);
    }

    /**
     * @param message
     * @param inner
     */
    public ConfigurationException(String message, Throwable inner) {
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
