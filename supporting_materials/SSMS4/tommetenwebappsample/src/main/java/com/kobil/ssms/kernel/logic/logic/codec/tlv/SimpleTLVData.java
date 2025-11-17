package com.kobil.ssms.kernel.logic.logic.codec.tlv;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * 
 * @author Christian Valentin / FlexSecure GmbH
 * 
 */
public class SimpleTLVData {

	private HashMap<Integer, byte[]> tagValueMapping = new HashMap<Integer, byte[]>();

	public void put(byte[] tag, byte[] value) {
		tagValueMapping.put(new BigInteger(1,tag).intValue(), value);
	}

	public String toString() {
		return tagValueMapping.toString();
	}

	@SuppressWarnings("unchecked")
	public Map<Integer, byte[]> getMappings() {
		return (Map<Integer, byte[]>) tagValueMapping.clone();
	}

}
