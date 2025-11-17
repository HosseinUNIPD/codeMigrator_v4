package com.kobil.ssms.kernel.logic.logic.permission;

import java.security.Permission;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Subclasses of this class represent a module's demand for roles and their (per default) assigned permissions. 
 * Each subclass shall register their roles and associated permissions in {@link #defaultRolePermissionMap}.
 * 
 * These announcements are collected by the bean {@link RolePermissionAssignment}, which basically calculates
 * and provides the joined set over all modules.
 * 
 * The methods {@link #announcePermissions()}, {@link #getDefaultPermissionsFor(String), and {@link #requireRoles()}
 * must not be overridden in implementations of this class. Anyhow, these methods cannot be declared final in order
 * to allow CDI to "proxying" the implementations.
 *  
 * The assignment of permissions to roles is viewed as being a default. This is a preparation for a further improvement, 
 * in which permissions can be dynamically assigned to roles.   
 * 
 * 03-2014
 * according to the new concept of providing the role permission by install script all concerning logic has been removed.
 * Now only the module specific permissions can be fetched using this renamed announcer
 *
 * @author Marcus Lippert
 * @author DM KOBIL Systems GmbH
 */
public abstract class AuthorizationRequirementsAnnouncer {

	/**
	 * This method when implemented returns the ID of the module to state to which module the propagated permissions belong
	 * @return
	 */
    public abstract String getModuleID();

	/**
	 * This method has to be implemented in each module using the rolepermission assignment and validation concept of SSMS
	 * @return all permissions propagated through the module specific Permissions class
	 */
	public abstract Set<Permission> getDefaultPermissionsOfModule();

	/** *************************************************************** ** 
	 *  THE FOLLOWING METHODS ARE ONLY USED FOR RECOVERY FUNCTION IN CU 
	 *  *************************************************************** */
	
	/** (default) map from permissions to roles */
	protected final Map<String, Set<Permission>> defaultRolePermissionMap = new HashMap<String, Set<Permission>>(); 

	/**
	 * provides the module's default permissions for a given role. 
	 * 
	 * @param role
	 * @return associated permissions, for an unknown role an empty list is returned
	 */
	public Set<Permission> getDefaultPermissionsFor(String role) {
		if (defaultRolePermissionMap.containsKey(role)) {
			return defaultRolePermissionMap.get(role);
		} else {
			return Collections.emptySet();
		}
	}

	/**
	 * this utility method shall / can be used in the constructor to define roles and permissions for
	 * a module. 
	 * @param role
	 * @param permissionsForRole
	 */
	protected void setUpPermissionsForRole(String role, Permission[] permissionsForRole) {
		Set<Permission> temp = new HashSet<Permission>(permissionsForRole.length);
		temp.addAll(Arrays.asList(permissionsForRole));
		defaultRolePermissionMap.put(role, Collections.unmodifiableSet(temp));
	}
}
