package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.Table;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * The persistent class for the kernel_user database table.
 * 
 */
@Entity
@Table(name="kernel_user")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private static Logger logger = Logger.getLogger(KernelUser.class);

	public static final String QUERY_REGION_GET_KERNEL_USER_BY_LOGINID = "query.KernelUser.GetUserByLoginId";

	private List<KernelUserRoleMgt> userRoles;
	private List<KernelUserGroup> kernelUserGroups;
	
	@PostUpdate
    @PostRemove
    @PostPersist
    public void update2ndLayerCache() {
    	try {
    		KernelCommunicationInterface communicationImpl = CDIUtils.getReference(KernelCommunicationInterface.class);
    		if (communicationImpl != null) {
    			communicationImpl.triggerEvict2ndCache(KernelUser.class, getUid(), QUERY_REGION_GET_KERNEL_USER_BY_LOGINID);
    		} else {
    			logger.warn("Evicting caches on other nodes failed - no communication possible");
    		}
		} catch (LogicLayerException | RuntimeException e) {
 			logger.warn("Evicting caches on other nodes failed.", e);
		}
    }

	public KernelUser() {
		super();
    }
    
	@OneToMany
	@JoinColumn(name = "ks_uid", referencedColumnName = "ks_uid", nullable = true, insertable = false, updatable = false)
	public List<KernelUserRoleMgt> getUserRoles() {
		return userRoles;
	}

	public void setUserRoles(List<KernelUserRoleMgt> userRoles) {
		this.userRoles = userRoles;
	}
	
	@OneToMany
	@JoinColumn(name="ks_uid", referencedColumnName="ks_uid", nullable=true, insertable=false, updatable=false)
	public List<KernelUserGroup> getKernelUserGroups() {
		return kernelUserGroups;
	}

	public void setKernelUserGroups(List<KernelUserGroup> kernelUserGroups) {
		this.kernelUserGroups = kernelUserGroups;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelUser [")
		.append("ksUid=").append(this.getUid() != null ? this.getUid():"<null>").append(", ")
		.append("userLoginId=").append(this.getUserLoginId() != null ? this.getUserLoginId():"<null>").append(", ")
		.append("jpaVersion=").append(String.valueOf(this.getJpaVersion())).append(", ")
		.append("userRoles=").append(userRoles != null ? "userRoles exists":"<null>").append(", ")
		.append("kernelUserGroups=").append(kernelUserGroups != null ? "kernelUserGroups exists":"<null>").append(", ")
    	.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}