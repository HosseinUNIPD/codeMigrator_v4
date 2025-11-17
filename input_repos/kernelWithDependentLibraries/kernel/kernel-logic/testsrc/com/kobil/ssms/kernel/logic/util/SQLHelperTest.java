package com.kobil.ssms.kernel.logic.util;

import org.junit.Test;

import junit.framework.TestCase;

public class SQLHelperTest extends TestCase {

	@Test
	public void test_addToLongUniqueKey() throws Exception {

		assertEquals("<>", SQLHelper.calculateUniqueKey(""));
		assertEquals("<|>", SQLHelper.calculateUniqueKey("", ""));
		assertEquals("<||>", SQLHelper.calculateUniqueKey(null, null, null));
		assertEquals("<1|2|>", SQLHelper.calculateUniqueKey("1", "2", null));
		
		assertEquals("<2147483647|9223372036854775807|ABCDEFGHIJKLMNOPQRSTUVWXYZ>",
				SQLHelper.calculateUniqueKey(
						Integer.toString(Integer.MAX_VALUE),
						Long.toString(Long.MAX_VALUE),
						"ABCDEFGHIJKLMNOPQRSTUVWXYZ"));

		assertEquals("f79e34ff83ad6159591f4a9d2ea7671bc5c9045db6adeb1bccc76d152c8768b0",
				SQLHelper.calculateUniqueKey(
						Integer.toString(Integer.MAX_VALUE),
						Long.toString(Long.MAX_VALUE),
						"ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ"));
	}

}
