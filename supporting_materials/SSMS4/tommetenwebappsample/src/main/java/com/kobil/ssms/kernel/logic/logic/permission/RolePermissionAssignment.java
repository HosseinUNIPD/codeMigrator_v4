package com.kobil.ssms.kernel.logic.logic.permission;

import java.security.Permission;
import java.util.*;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.permission.RolePermissionAssignmentException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.rolepermission.RolePermissionLogic;

/**
 * this bean represents all roles (and their assigned permissions) that were
 * announced by installed modules.
 *
 * @author Marcus Lippert
 *
 */
@Named("rolePermissionAssignment")
@ApplicationScoped
public class RolePermissionAssignment {

	private static final Logger logger = LogManager.getLogger(RolePermissionAssignment.class);

	@Inject
	RolePermissionLogic rolePermissionLogic;

	/**
	 * caches the union of all roles and their permissions
	 */
	Map<Integer, Set<Permission>> unifiedRolePermissionMap = new HashMap<>();

	/**
	 * this method fetches all roles and their permissions that are
	 * assigned from table kernel_role_permission to provide the role-permission assignment for verification.
	 *
	 * The method is executed once upon bean creation. It can be successively
	 * called to update the information.
	 * To update the map it must be triggered by the CLusterEvent ROLE_PERMISSION_UPDATE to
	 * fetch the latest role permission assignments after they are edit by the GUI or an installation.
	 *
	 * @throws RolePermissionAssignmentException
	 */
	@PostConstruct
	public synchronized void updateRolePermissionCache() {
		updateRolePermissionCache(null);
	}

	public synchronized void updateRolePermissionCache(Collection<Integer> rolesId) {
		try {
			if (CollectionUtils.isEmpty(rolesId)) {
				unifiedRolePermissionMap = rolePermissionLogic.getAssignedKernelRolePermissionsMap(null);
			} else {
 				unifiedRolePermissionMap.putAll(rolePermissionLogic.getAssignedKernelRolePermissionsMap(rolesId));
			}

		} catch (Exception e) {
			logger.error(e);
			throw new RuntimeException(new RolePermissionAssignmentException(ErrorCode.GENERAL_ERROR, "Unexpected error during update of Role permission cache", e));
		}
		if (unifiedRolePermissionMap == null) {
			logger.error("Roles and its permissions might not be null or empty for the cache.");
			throw new RuntimeException(new RolePermissionAssignmentException(ErrorCode.MISSING_ROLE_PERMISSIONS,"Roles and its permissions might not be null or empty for the cache."));
		}
	}

	/**
	 * verifies if the roleid is contained in the cache map unifiedRolePermissionMap
	 * @param roleId - int - role id to be tested to be contained in map
	 * @return true if the role is contained in the cache
	 */
	public boolean isValidRole (int roleId) {
		return unifiedRolePermissionMap.containsKey(roleId);
	}


	/**
	 * returns a list of available role IDs
	 *
	 * @return
	 */
	public synchronized List<Integer> getAvailableRoleIDs() {
		ArrayList<Integer> result = new ArrayList<>(unifiedRolePermissionMap.keySet());
		Collections.sort(result);

		return Collections.unmodifiableList(result);
	}



	/**
	 * returns a list of assigned permission to a role
	 *
	 * @return - List<{@link java.security.Permission} or null if key roleID is not contained in the list
	 */
	public synchronized List<Permission> getAssignedPermissionsOfRole(Integer roleID) {
		List<Permission> result = new ArrayList<Permission>();
		if(unifiedRolePermissionMap.containsKey(roleID)) {
			result.addAll(unifiedRolePermissionMap.get(roleID));
		}
		return Collections.unmodifiableList(result);
	}

	/**
	 * validation of a permission assigned to a role
	 * @param roleID - Integer - id of role
	 * @param permission - {@link java.security.Permission} - the permission to check
	 * @return true if permission is assigned to that role, otherwise false.
	 *         additionally it returns false if the parameter are null
	 */
	public boolean isUserInRole (Integer roleID, Permission permission) {

		if (roleID == null) {
			logger.error("Role id is null.");
			return false;
		}

		if (permission == null) {
			logger.error("Permission is null.");
			return false;
		}

		Set<Permission> permissions = unifiedRolePermissionMap.get(roleID);

		if (permissions == null) {
			logger.error("No permissions found for role id " + String.valueOf(roleID));
			return false;
		}

		return (permissions.contains(permission));
	}


	/**
	 * @return the unifiedRolePermissionMap - Map of roles and their set of permission which have currently permissions assigned
	 */
	public Map<Integer, Set<Permission>> getUnifiedRolePermissionMap() {
		return unifiedRolePermissionMap;
	}
}
