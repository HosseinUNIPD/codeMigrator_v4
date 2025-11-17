package com.kobil.ssms.kernel.entity;

import java.io.Serializable;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;
import javax.persistence.Version;

@MappedSuperclass
@Access(AccessType.PROPERTY)
public abstract class KernelUserBase extends KernelTenantBase implements Serializable {

	private static final long serialVersionUID = 1L;

	private String ksUid;
	private String userLoginId;
	private long jpaVersion;

	@Id
	@Column(name = "ks_uid")
	public String getUid() {
		return this.ksUid;
	}

	public void setUid(String ksUid) {
		this.ksUid = ksUid;
	}

	public String getUserLoginId() {
		return userLoginId;
	}

	public void setUserLoginId(String userLoginId) {
		this.userLoginId = userLoginId;
	}

	@Version
	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}
}
