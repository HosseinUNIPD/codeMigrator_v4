package com.kobil.ssms.kernel.logic.logic.group;

import java.io.Serializable;

import com.kobil.ssms.kernel.logic.entity.KernelGroup;

public class KernelGroupDto implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private KernelGroup group;
	
	private long noOfUsersInGroup;
	
	public KernelGroupDto(KernelGroup group, long noOfUsersInGroup) {
		super();
		this.group = group;
		this.noOfUsersInGroup = noOfUsersInGroup;
	}

	public KernelGroup getGroup() {
		return group;
	}


	public void setGroup(KernelGroup group) {
		this.group = group;
	}


	public long getNoOfUsersInGroup() {
		return noOfUsersInGroup;
	}

	public void setNoOfUsersInGroup(long noOfUsersInGroup ) {
		this.noOfUsersInGroup = noOfUsersInGroup;
	}
	
}
