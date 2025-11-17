package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Filter;

/**
 * The persistent class for the kernel_group database table.
 * 
 */

@Entity
@Table(name="kernel_group")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelGroup extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;

	private int groupId;
	private boolean autoGroup;
	private String groupName;
	private List<KernelUserGroup> kernelUserGroups;
	private long jpaVersion; 

	public KernelGroup() {
	}

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO, generator = "KERNELGROUPG1")
	@SequenceGenerator(name = "KERNELGROUPG1", sequenceName = "inc_kernel_group_id")
	public int getGroupId() {
		return this.groupId;
	}

	public void setGroupId(int groupId) {
		this.groupId = groupId;
	}

	public boolean isAutoGroup() {
		return this.autoGroup;
	}

	public void setAutoGroup(boolean autoGroup) {
		this.autoGroup = autoGroup;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}


	@OneToMany
	@JoinColumns({
		@JoinColumn(name = "ks_tid", referencedColumnName = "ks_tid", updatable = false, insertable = false),
		@JoinColumn(name = "groupId", referencedColumnName = "groupId", nullable = true, insertable = false, updatable = false)
	})
	public List<KernelUserGroup> getKernelUserGroups() {
		return kernelUserGroups;
	}

	public void setKernelUserGroups(List<KernelUserGroup> kernelUserGroups) {
		this.kernelUserGroups = kernelUserGroups;
	}
	
	public long getJpaVersion() {
		return jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}
	
	public String toString(){
		return "Group id: " + String.valueOf(this.getGroupId())
				+ ", Group name: " + this.getGroupName() 
				+ ", Auto grouping: " + (this.isAutoGroup()?"true":"false")
				+ ", tenantId: " + (getKsTid() != null ? getKsTid() : "<null>");
	}
}