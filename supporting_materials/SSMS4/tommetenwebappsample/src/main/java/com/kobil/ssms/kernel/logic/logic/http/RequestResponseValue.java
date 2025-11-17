package com.kobil.ssms.kernel.logic.logic.http;

import com.kobil.ssms.kernel.logic.logic.util.StringUtils;

/**
 * 
 * @author Jens Zoerkler
 *
 */
public abstract class RequestResponseValue {

	public enum ValueTypes {
	    STRING, BYTEARRAY, INTEGER, FILE
	}	
		
	private String keyName;
	private ValueTypes valueType;	
	
	private String stringValue;
	private byte[] byteArrayValue;
	private Integer intValue;	
	
	public RequestResponseValue(String keyName, String stringValue) {
		this.keyName = keyName;
		this.stringValue = stringValue;
		valueType = ValueTypes.STRING;
	}

	public RequestResponseValue(String keyName, byte[] byteArrayValue) {
		this.keyName = keyName;
		this.byteArrayValue = byteArrayValue == null ? null : byteArrayValue
				.clone();
		valueType = ValueTypes.BYTEARRAY;
	}
	
	public RequestResponseValue(String keyName, int intValue) {
		this.keyName = keyName;		
		this.intValue = intValue;
		valueType = ValueTypes.INTEGER;		
	}		
	
	public ValueTypes getValueType() {
		return valueType;
	}
	
	
	public String getString() {
		if (valueType == ValueTypes.STRING) {
			return stringValue;
		} else {
			throw new RuntimeException (keyName+" is a "+valueType+" value, getString() not allowed.");
		}
	}
	
	public String getStringWithoutException() {
		if (valueType == ValueTypes.STRING) {
			return getString();
		} else if (valueType == ValueTypes.BYTEARRAY) {
			return "0x"+StringUtils.toHex(getByteArray());			
		} else {
			return intValue.toString();
		}		
	}
	
	public byte[] getByteArray() {
		if (valueType == ValueTypes.BYTEARRAY) {
			return byteArrayValue == null ? null : byteArrayValue.clone();
		} else {
			throw new RuntimeException (keyName+" is a "+valueType+" value, getByteArray() not allowed.");
		}
	}	
	
	public int getInt() {
		if (valueType == ValueTypes.INTEGER) {
			return intValue;
		} else {
			throw new RuntimeException (keyName+" is a "+valueType+" value, getInt() not allowed.");
		}
	}	
	
	public String toString() {		
		return "(name="+keyName+", valueType="+valueType+", value="+getStringWithoutException()+")";
	}
}
