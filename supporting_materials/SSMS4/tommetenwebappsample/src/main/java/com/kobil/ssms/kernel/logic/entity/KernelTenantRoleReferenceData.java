package com.kobil.ssms.kernel.logic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name="mT_role_reference_data")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelTenantRoleReferenceData {
	
	private int id;

	private String role;

	private boolean active;

	private boolean systemRole;
	
	private boolean accessToAllUsers;

	private long jpaVersion;
	
	@Id
	@Column(name="ks_id")
	public int getId() {
		return this.id;
	}

	public void setId(int ksId) {
		this.id = ksId;
	}

	@Column(name = "ks_role")
	public String getRole() {
		return this.role;
	}

	public void setRole(String role) {
		this.role = role;
	}
	
	@Column(name = "ks_active")
	public boolean isActive() {
		return this.active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public boolean isSystemRole() {
		return this.systemRole;
	}

	public void setSystemRole(boolean systemRole) {
		this.systemRole = systemRole;
	}
	
	public boolean isAccessToAllUsers() {
		return this.accessToAllUsers;
	}

	public void setAccessToAllUsers(boolean accessToAllUsers) {
		this.accessToAllUsers = accessToAllUsers;
	}

	@Version
	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}

}