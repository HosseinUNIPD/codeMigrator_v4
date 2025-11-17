package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class JCEUtilsTest {

	@Test
	public void testCheckForUnlimitedPolicy() {
		assertTrue("unlimited JCE policy files seem not to be installed",JCEUtils.isUnlimitedPolicy());
	}

}
