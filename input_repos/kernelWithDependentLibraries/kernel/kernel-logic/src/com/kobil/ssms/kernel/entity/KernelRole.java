/**
 * 
 */
package com.kobil.ssms.kernel.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract;
import com.kobil.ssms.kernel.logic.util.CDIUtils;


/**
 * The persistent class for the kernel_roles database table.
 * 
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
@Entity
@Table(name="kernel_role")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelRole extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private static Logger logger = Logger.getLogger(KernelRole.class);
	
	private int id;

	private String role;

	private boolean active;

	private boolean systemRole;
	
	private boolean accessToAllUsers;

	private long jpaVersion;
	
	
	@PostUpdate
    @PostRemove
    @PostPersist
    public void update2ndLayerCache() {
    	try {
    		KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
			if (kernelCom != null) {
				kernelCom.triggerEvict2ndCache(KernelRole.class, getId());
			} else {
				logger.warn("Evicting caches on other nodes failed - no communication possible");				
			}
		} catch (LogicLayerException | RuntimeException e) {
 			logger.warn("Evicting caches on other nodes failed.", e);
		}
    }

	public KernelRole() {
	}
	
	@Id
	@Column(name="ks_id")
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "kernelRoleG1")
	@SequenceGenerator(name = "kernelRoleG1", sequenceName = "inc_kernel_role_id")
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
	
	public String toString(){
		return "role name: "+this.getRole()+", access to all users:"+(this.isAccessToAllUsers()?"true":"false")
				+ ", system role: "+(this.isSystemRole()?"true":"false")+ ", active: "+(this.isActive()?"true":"false")
				+ ", tenantId: " + (getKsTid() != null ? getKsTid() : "<null>");
	}
}
