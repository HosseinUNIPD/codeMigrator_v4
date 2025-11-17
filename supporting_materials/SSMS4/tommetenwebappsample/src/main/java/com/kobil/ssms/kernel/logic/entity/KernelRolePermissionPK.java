package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * The primary key class for the asm_activationcode database table.
 * @author tdesai
 */
@Embeddable
public class KernelRolePermissionPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;
	
	private int roleID;

	private String permission;

    public KernelRolePermissionPK() {
    }

    public KernelRolePermissionPK(int roleId, String permission) {
    	this.roleID = roleId;
    	this.permission = permission;
    }

    @Column(name = "role_id", nullable = false)
    public int getRoleID() {
		return this.roleID;
	}

	public void setRoleID(int roleId) {
		this.roleID = roleId;
	}

	@Column(nullable = false)
	public String getPermission() {
		return this.permission;
	}

	public void setPermission(String permission) {
		this.permission = permission;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof KernelRolePermissionPK)) {
			return false;
		}
		KernelRolePermissionPK castOther = (KernelRolePermissionPK)other;
		return 
			(this.roleID == castOther.roleID)
			&& this.permission.equals(castOther.permission);

    }
    
	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.roleID;
		hash = hash * prime + this.permission.hashCode();
		
		return hash;
    }
}