/**
 * 
 */
package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;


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
	
	private static Logger logger = LogManager.getLogger(KernelRole.class);
	
	private int id;

	private String role;

	private boolean active;

	private boolean systemRole;
	
	private boolean accessToAllUsers;

	private long jpaVersion;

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
