package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;


import org.hibernate.annotations.Filter;


/**
 * The persistent class for the kernel_activationdata database table.
 * Attention: For now, this class is only be used by JUnit tests.
 * 
 */
@Entity
@Table(name="kernel_activationdata")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelActivationdata extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;

	private int id;
	
	private String activationPWD;
	
	private Date activationPWDNotAfter;
	
	private KernelUser kernelUser;
    
	public KernelActivationdata() {
    }

	
	@Id
	@Column(name="ks_id")
	@GeneratedValue(strategy=GenerationType.AUTO, generator = "kernelActivationDataG1")
	@SequenceGenerator(name = "kernelActivationDataG1", sequenceName = "inc_kernel_activationdata_id")
	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getActivationPWD() {
		return this.activationPWD;
	}

	public void setActivationPWD(String activationPWD) {
		this.activationPWD = activationPWD;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getActivationPWDNotAfter() {
		return this.activationPWDNotAfter;
	}

	public void setActivationPWDNotAfter(Date activationPWDNotAfter) {
		this.activationPWDNotAfter = activationPWDNotAfter;
	}

	//bi-directional many-to-one association to KernelUser
    @ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="ks_uid", referencedColumnName="ks_uid")
	public KernelUser getKernelUser() {
		return this.kernelUser;
	}

	public void setKernelUser(KernelUser kernelUser) {
		this.kernelUser = kernelUser;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelActivationdata [")
		.append("id=").append(String.valueOf(id)).append(", ")
		.append("activationPWD=").append(activationPWD != null ? activationPWD:"<null>").append(", ")
		.append("activationPWDNotAfter=").append(activationPWDNotAfter != null ? activationPWDNotAfter.toString():"<null>").append(", ")
		.append("kernelUser=").append(kernelUser != null ? "kernelUser exists":"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}