package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.Filter;


/**
 * The persistent class for the kernel_user_role_mgt database table.
 * 
 */
@Entity
@Table(name="kernel_user_role_mgt")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelUserRoleMgt extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;

	private int id;

	private long jpaVersion;

	private String uid;
	
	private int roleId;
	
	private KernelRole kernelRole;

	public KernelUserRoleMgt() {
	}

	@Id
	@Column(name="ks_id")
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "kernelUserRoleMgtG1")
	@SequenceGenerator(name = "kernelUserRoleMgtG1", sequenceName = "inc_kernel_user_role_mgt_id")
	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Version
	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}
	
	@Column(name="roleId")
	public int getRoleId() {
		return this.roleId;
	}

	public void setRoleId(int roleId) {
		this.roleId = roleId;
	}

	@Column(name="ks_uid")
	public String getUid() {
		return this.uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}
	
	@OneToOne
	@JoinColumn(name = "roleId", referencedColumnName = "ks_id", nullable = false, insertable = false, updatable = false)
	public KernelRole getKernelRole() {
		return kernelRole;
	}

	public void setKernelRole(KernelRole kernelRole) {
		this.kernelRole = kernelRole;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelUserRoleMgt [")
		.append("id=").append(String.valueOf(id)).append(", ")
		.append("jpaVersion=").append(String.valueOf(jpaVersion)).append(", ")
		.append("uid=").append(uid != null ? uid:"<null>").append(", ")
		.append("roleId=").append(String.valueOf(roleId)).append(", ")
		.append("kernelRole=").append(kernelRole != null ? "kernelRole exists":"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}