package com.kobil.ssms.kernel.logic.property;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PropertyLogicTest {

	@Test
	public void test_testPropertyFlagWithMask() {
		assertFalse(PropertyLogic.testPropertyFlagWithMask(768, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.NONE));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(512, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.NONE));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(256, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.NONE));
		assertTrue(PropertyLogic.testPropertyFlagWithMask(0, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.NONE));
		assertTrue(PropertyLogic.testPropertyFlagWithMask(0x400, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.NONE));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0x700,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.NONE));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0xFFF,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.NONE));

		assertFalse(PropertyLogic.testPropertyFlagWithMask(768, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SDK_CACHE_ONLY));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(512, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SDK_CACHE_ONLY));
		assertTrue(PropertyLogic.testPropertyFlagWithMask(256, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SDK_CACHE_ONLY));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SDK_CACHE_ONLY));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0x400,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SDK_CACHE_ONLY));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0x700,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SDK_CACHE_ONLY));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0xFFF,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SDK_CACHE_ONLY));

		assertFalse(PropertyLogic.testPropertyFlagWithMask(768, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SDK));
		assertTrue(PropertyLogic.testPropertyFlagWithMask(512, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SDK));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(256, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SDK));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SDK));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0x400,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SYNCHRONIZE_FROM_SDK));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0x700,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SYNCHRONIZE_FROM_SDK));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0xFFF,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SYNCHRONIZE_FROM_SDK));

		assertTrue(PropertyLogic.testPropertyFlagWithMask(768, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SSMS));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(512, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SSMS));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(256, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SSMS));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SSMS));
		assertFalse(PropertyLogic.testPropertyFlagWithMask(0x400,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SYNCHRONIZE_FROM_SSMS));
		assertTrue(PropertyLogic.testPropertyFlagWithMask(0x700, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SSMS));
		assertTrue(PropertyLogic.testPropertyFlagWithMask(0xFFF, PropertyFlagMask.CACHE_POLICY_CACHE.getKey(),
				PropertyFlags.SYNCHRONIZE_FROM_SSMS));
	}

	@Test
	public void testPortalHasAccess() {
		assertEquals("192", false, PropertyLogic.testPortalHasAccess(192)); // ACCESS_NO_APP | ACCESS_NO_PORTAL
		assertEquals("128", true, PropertyLogic.testPortalHasAccess(128)); // ACCESS_NO_APP
		assertEquals("64", false, PropertyLogic.testPortalHasAccess(64)); // ACCESS_NO_PORTAL
		assertEquals("8", true, PropertyLogic.testPortalHasAccess(8)); // UNIQUE_TO_USER
		assertEquals("0", true, PropertyLogic.testPortalHasAccess(0));
	}
}
