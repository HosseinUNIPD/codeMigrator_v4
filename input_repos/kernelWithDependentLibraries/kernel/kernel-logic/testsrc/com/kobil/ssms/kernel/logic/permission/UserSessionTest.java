package com.kobil.ssms.kernel.logic.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.Permission;
import java.util.UUID;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.utils.ReflectionUtils;

public class UserSessionTest {
	
	UserSession userSession;
	
	@Before
	public void setUp() {
		userSession = new UserSession();
		RolePermissionAssignment rolePermissionAssignment = mock(RolePermissionAssignment.class);
		when(rolePermissionAssignment.isUserInRole(anyInt(), any(Permission.class))).thenReturn(true);
		ReflectionUtils.setPrivateField(userSession, "rolePermissionAssignment", rolePermissionAssignment);
		KernelRole kernelRole = mock(KernelRole.class);
		when(kernelRole.getId()).thenReturn(0);
		userSession.setRole(kernelRole);
	}
	
	@Test
	public void isTenantsViewPermission() {
		boolean isTenantsViewPermission = userSession.isTenantsViewPermission();
		assertTrue(isTenantsViewPermission);
	}
	
	@Test
	public void isTenantsDeleteViewPermission() {
		boolean isTenantsDeleteViewPermission = userSession.isTenantsDeleteViewPermission();
		assertTrue(isTenantsDeleteViewPermission);
	}
	
	@Test
	public void isTenantsDeleteManagePermission() {
		boolean isTenantsDeleteManagePermission = userSession.isTenantsDeleteManagePermission();
		assertTrue(isTenantsDeleteManagePermission);
	}
	
	@Test
	public void isTenantManagePermission() {
		boolean isTenantManagePermission = userSession.isTenantManagePermission();
		assertTrue(isTenantManagePermission);
	}
	
	@Test
	public void getTenantId() {
		UUID uuid = UUID.randomUUID();
		userSession.setTenantId(uuid);
		UUID tenantId = userSession.getTenantId();
		assertEquals(tenantId, uuid);
	}

	@Test
	public void isEventRequestViewPermission() {
		boolean isTenantManagePermission = userSession.isEventRequestViewPermission();
		assertTrue(isTenantManagePermission);
	}

	@Test
	public void isEventRequestManagePermission() {
		boolean isTenantManagePermission = userSession.isEventRequestManagePermission();
		assertTrue(isTenantManagePermission);
	}
}