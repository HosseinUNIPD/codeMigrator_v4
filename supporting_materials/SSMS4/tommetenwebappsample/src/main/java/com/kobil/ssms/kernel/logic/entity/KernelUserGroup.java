package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Filter;


/**
 * The persistent class for the kernel_usergroup database table.
 * 
 */
@Entity
@Table(name="kernel_usergroup")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelUserGroup extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private KernelUserGroupPK id;
	private long jpaVersion;
	private KernelGroup kernelGroup;
	private KernelUser kernelUser;
	
	public KernelUserGroup() {
	}
	
	public KernelUserGroup(KernelUserGroupPK id) {
		this.setId(id);
	}
	
	@EmbeddedId
	public KernelUserGroupPK getId() {
		return id;
	}

	public void setId(KernelUserGroupPK id) {
		this.id = id;
	}
	
	//bi-directional one-to-one association to KernelGroup
	@ManyToOne
	@JoinColumn(name="groupId", referencedColumnName="groupId", nullable=false, insertable=false, updatable=false)
	public KernelGroup getKernelGroup() {
		return this.kernelGroup;
	}

	public void setKernelGroup(KernelGroup kernelGroup) {
		this.kernelGroup = kernelGroup;
	}
	
	@ManyToOne
	@JoinColumn(name="ks_uid", referencedColumnName="ks_uid", nullable=false, insertable=false, updatable=false)
	public KernelUser getKernelUser() {
		return kernelUser;
	}

	public void setKernelUser(KernelUser kernelUser) {
		this.kernelUser = kernelUser;
	}

	public long getJpaVersion() {
		return jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}

		if (obj == null) {
			return false;
		}

		if (getClass() != obj.getClass()) {
			return false;
		}
		
		KernelUserGroup other = (KernelUserGroup) obj;

		return this.getId().equals(other.getId());
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelUserGroup [")
		.append("id=").append(id != null ? "id exists":"<null>").append(", ")
		.append("jpaVersion=").append(String.valueOf(jpaVersion)).append(", ")
		.append("kernelGroup=").append(kernelGroup != null ? "kernelGroup exists":"<null>").append(", ")
		.append("kernelUser=").append(kernelUser != null ? "kernelUser exists":"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}