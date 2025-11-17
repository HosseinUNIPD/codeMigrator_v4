package com.kobil.ssms.kernel.logic.logic.http;

/**
 * 
 * @author Jens Zoerkler
 *
 */
public class ResponseValue extends RequestResponseValue {

	public ResponseValue(String stringValue) {
		super("Response", stringValue);	
	}	

	public ResponseValue(byte[] byteArrayValue) {	
		super("Response", byteArrayValue);		
	}	
	
	public ResponseValue(int intValue) {	
		super("Response", intValue);		
	}		
}
