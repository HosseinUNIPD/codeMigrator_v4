package com.kobil.ssms.kernel.logic.logic.http;


public class RequestValue extends RequestResponseValue {
	
	public RequestValue(String keyName, String stringValue) {
		super(keyName, stringValue);
	}
	
	public RequestValue(String keyName, byte[] byteArrayValue) {
		super(keyName, byteArrayValue);		
	}		
	
}
