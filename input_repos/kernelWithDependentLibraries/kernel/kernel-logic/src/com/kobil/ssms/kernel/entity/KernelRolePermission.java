package com.kobil.ssms.kernel.entity;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * The persistent class for the KERNEL_ROLE_PERMISSION database table.
 * 
 */
@Entity
@Table(name="kernel_role_permission")
public class KernelRolePermission implements Serializable {

	private static final long serialVersionUID = 1L;

	private KernelRolePermissionPK id;

	public KernelRolePermission(KernelRolePermissionPK id) {
		this.id = id;
	}

	public KernelRolePermission() {
	}

	/**
	 * @return the id
	 */
	@EmbeddedId
	public KernelRolePermissionPK getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(KernelRolePermissionPK id) {
		this.id = id;
	}

}