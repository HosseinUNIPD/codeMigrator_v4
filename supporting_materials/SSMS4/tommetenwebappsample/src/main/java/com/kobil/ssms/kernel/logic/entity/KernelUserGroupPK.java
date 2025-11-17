package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * The primary key class for the kernel_usergroup database table.
 * 
 */
@Embeddable
public class KernelUserGroupPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	private String uid;
	private int groupId;

	public KernelUserGroupPK() {
	}
	
	public KernelUserGroupPK(String uid, int groupId) {
		this.uid = uid;
		this.groupId = groupId;
	}
	
	@Column(name="ks_uid")
	public String getUid() {
		return this.uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	
	@Column
	public int getGroupId() {
		return this.groupId;
	}
	public void setGroupId(int groupId) {
		this.groupId = groupId;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof KernelUserGroupPK)) {
			return false;
		}
		KernelUserGroupPK castOther = (KernelUserGroupPK)other;
		return 
			this.uid.equals(castOther.uid)
			&& (this.groupId == castOther.groupId);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.uid.hashCode();
		hash = hash * prime + this.groupId;
		
		return hash;
	}
}