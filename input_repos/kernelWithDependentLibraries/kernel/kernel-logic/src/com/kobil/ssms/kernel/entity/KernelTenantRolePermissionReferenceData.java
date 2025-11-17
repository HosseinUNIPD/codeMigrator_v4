package com.kobil.ssms.kernel.entity;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name="mT_role_perm_reference_data")
public class KernelTenantRolePermissionReferenceData {
	
	private KernelRolePermissionPK id;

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