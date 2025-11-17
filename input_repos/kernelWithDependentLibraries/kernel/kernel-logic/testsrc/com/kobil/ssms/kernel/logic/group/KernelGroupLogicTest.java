package com.kobil.ssms.kernel.logic.group;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;


/**
 * @author Joachim Frank
 *
 */
public class KernelGroupLogicTest {
	
	KernelGroupLogic kernelGroupLogic = new KernelGroupLogic();

	@Test
	public void addGroup_wrongUsage() throws Exception {

		/**
		 * Group Name is null.
		 */
		try {
			kernelGroupLogic.addGroup(null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * Group Name is empty.
		 */
		try {
			kernelGroupLogic.addGroup("");
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * Group Name starts with AUTO_GROUP
		 */
		String wrongGroupName = KernelGroupLogic.AUTO_GROUP + "Hello";
		try {
			kernelGroupLogic.addGroup(wrongGroupName);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_NOT_START_WITH_AUTO_GROUP, e.getErrorCode());
			assertEquals("wrong message", "Group name["	+ wrongGroupName + "] must not start with " + KernelGroupLogic.AUTO_GROUP, e.getMessage());
		}
	}
	
	@Test
	public void getGroup_wrongUsage() throws Exception {
		
		/**
		 * Group Name is null.
		 */
		try {
			kernelGroupLogic.getGroup(null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * Group Name is empty.
		 */
		try {
			kernelGroupLogic.getGroup("");
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}
	}
	
	@Test
	public void removeGroup_wrongUsage() throws Exception {
		
		/**
		 * case : Group name is null
		 */
		try {
			kernelGroupLogic.removeGroup(null); 
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}
		
		/**
		 * case : Group name is empty
		 */
		try {
			kernelGroupLogic.removeGroup(""); 
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void getGroupListCount_wrongUsage() throws Exception {
		try {
			kernelGroupLogic.getGroupListCount(null);
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Filter must not be null", e.getMessage());
		}
	}

	@Test
	public void getGroupList_wrongUsage() throws Exception {
		try {
			kernelGroupLogic.getGroupList(null, true);
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Filter must not be null", e.getMessage());
		}
	}

	@Test
	public void getGroupListWithUserCount_wrongUsage() throws Exception {
		try {
			kernelGroupLogic.getGroupListWithUserCount(null, null, null);
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Filter must not be null", e.getMessage());
		}
	}
	
	@Test
	public void updateGroup_wrongUsage() throws Exception {

		/**
		 * Old Group Name is null.
		 */
		try {
			kernelGroupLogic.updateGroup(null, "testGroup10", false);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * Old Group Name is empty.
		 */
		try {
			kernelGroupLogic.updateGroup("", "testGroup10", false);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * New Group Name is null.
		 */
		try {
			kernelGroupLogic.updateGroup("oldGroup", null, false);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * New Group Name is empty.
		 */
		try {
			kernelGroupLogic.updateGroup("oldGroup", "", false);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}
	}
}
