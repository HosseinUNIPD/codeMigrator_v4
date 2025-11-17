package com.kobil.ssms.kernel.logic.rolecertificatemanagement;

import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;

public class RoleManagementInjects {
	public static final Class<?>[] INJECTIONS = { RoleCertificateManager.class, KernelRoleLogic.class,
			RolePermissionAssignment.class, RolePermissionLogic.class, UserRoleMgtLogic.class,
			KernelAuthorizationRequirements.class };

	private RoleManagementInjects() {
		// Avoid illegal creation
	}

}
