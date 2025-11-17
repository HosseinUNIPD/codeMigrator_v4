package com.kobil.ssms.kernel.logic.logic.codec;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.kobil.ssms.kernel.logic.logic.util.StringUtils;

import static org.junit.jupiter.api.Assertions.fail;

public class Base64Test {

	@Test
	public void testEmpty() throws Exception {
		byte[] ba0 = { 0, 1, 2 };
		String ba0String = Base64.encode(ba0);
		Assertions.assertEquals(StringUtils.toHex(ba0),
				StringUtils.toHex(Base64.decode(ba0String)));
	}

	@Test
	public void decode_failed() {
		byte[] data = {0, 1, 2};
		try {
			Base64.decode(data);
			fail("CorruptedCodeException expected");
		} catch (CorruptedCodeException e) {
			Assertions.assertEquals("Cannot decode ByteArray", e.getMessage(), "wrong message");
		}
	}

	@Test()
	public void decode_succeed() throws Exception {
		byte[] originalData = { 0, 1, 2 };
		String originalMessage = Base64.encode(originalData);
		byte[] data = originalMessage.getBytes();
		byte[] decodeData = Base64.decode(data);
		Assertions.assertEquals(originalData.length, decodeData.length);
		Assertions.assertEquals(originalData[0], decodeData[0]);
	}
}
