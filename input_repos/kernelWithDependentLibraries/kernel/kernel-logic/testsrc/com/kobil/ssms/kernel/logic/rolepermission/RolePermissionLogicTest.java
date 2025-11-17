package com.kobil.ssms.kernel.logic.rolepermission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

/**
 * This test class contains test cases for {@link RolePermissionLogic}. 
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class RolePermissionLogicTest {

	private RolePermissionLogic rolePermissionLogic;

	@Before
	public void setUp() {
		rolePermissionLogic = new RolePermissionLogic();
	}

	@Test
	public void removePermissions_permissionsNull() throws RolePermissionLogicException {
		try {
			rolePermissionLogic.removePermissions(null, false);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertNotNull(e);
			assertEquals(RolePermissionLogic.LIST_OF_KERNEL_ROLE_PERMISSION_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

}
