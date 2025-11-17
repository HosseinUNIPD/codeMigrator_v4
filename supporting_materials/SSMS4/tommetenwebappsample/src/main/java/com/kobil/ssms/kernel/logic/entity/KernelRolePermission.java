package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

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