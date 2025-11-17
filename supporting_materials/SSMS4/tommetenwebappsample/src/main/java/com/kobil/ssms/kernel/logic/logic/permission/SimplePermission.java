package com.kobil.ssms.kernel.logic.logic.permission;

import java.security.Permission;

/**
* Simple implementation of {@link Permission}. It is currently not used together with JAAS, but
* enables type safeness when handling permissions in SSMS
* 
* @author Marcus Lippert
*/
public class SimplePermission extends Permission {
	private static final long serialVersionUID = 8030012732867719097L;
	
	/**
	 * constructs a SimplePermission for the given name. 
	 * Simple permissions differ only in their name, actions are not supported.
	 * 
	 * @param name The name of the permission
	 */
	public SimplePermission(String name) {
		super(name);
	}

	/**
	 * @return <code>true</code>, if the the <code>obj</code> is of type {@link SimplePermission} and
	 * if the permissions' names are equal, otherwise <code>false</code>
	 */
	@Override
	public boolean equals(Object obj) {
		if (obj == null || !(obj instanceof SimplePermission)) {
			return false;
		}
		SimplePermission other = (SimplePermission)obj;
		
		return getName().equals(other.getName());
	}

	/**
	 * actions are not used by this implementation.
	 * @return "" - the empty string.
	 */
	@Override
	public String getActions() {
		return "";
	}

	@Override
	public int hashCode() {
		// TODO reconsider
		return getName().hashCode();
	}

	/**
	 * @return <code>true</code>, if both permissions are equal 
	 */
	@Override
	public boolean implies(Permission permission) {
		return this.equals(permission);
	}
}
