package com.kobil.ssms.codec;

import com.kobil.ssms.kernel.logic.codec.CorruptedCodeException;
import org.junit.Assert;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.util.StringUtils;

public class Base64Test {
	@Test
	public void testEmpty() throws Exception {
		byte[] ba0 = { 0, 1, 2 };
		String ba0String = Base64.encode(ba0);
		Assert.assertEquals(StringUtils.toHex(ba0),
				StringUtils.toHex(Base64.decode(ba0String)));
	}

	@Test(expected = CorruptedCodeException.class)
	public void decode_failed() throws CorruptedCodeException {
		byte[] data = {0, 1, 2};
		byte[] decode = Base64.decode(data);
		Assert.assertEquals(data, decode);
	}

	@Test()
	public void decode_succeed() throws Exception {
		byte[] originalData = { 0, 1, 2 };
		String originalMessage = Base64.encode(originalData);
		byte[] data = originalMessage.getBytes();
		byte[] decodeData = Base64.decode(data);
		Assert.assertEquals(originalData.length, decodeData.length);
		Assert.assertEquals(originalData[0], decodeData[0]);
	}
}
