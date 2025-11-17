package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.*;

import org.hibernate.annotations.Filter;


/**
 * The persistent class for the kernel_cvcertificates database table.
 * 
 */
@Entity
@Table(name="kernel_cvcertificates")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelCvcertificate  extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;

	private String chr;

	private byte blocked;

	private String car;

	private Date ced;

	private byte[] cert;

	private byte[] privateKey;

	private String privateKeyType;

	private short profile;

	@Id
	@Column(name="chr", unique = true, nullable = false)
	public String getChr() {
		return this.chr;
	}

	public void setChr(String chr) {
		this.chr = chr;
	}

	public byte getBlocked() {
		return this.blocked;
	}

	public void setBlocked(byte blocked) {
		this.blocked = blocked;
	}

	public String getCar() {
		return this.car;
	}

	public void setCar(String car) {
		this.car = car;
	}
    @Temporal( TemporalType.TIMESTAMP)
	public Date getCed() {
		return this.ced == null ? null : (Date) ced.clone();
	}

	public void setCed(Date ced) {
		this.ced = ced == null ? null : (Date) ced.clone();
	}
    
	public byte[] getCert() {
		return this.cert == null ? null : cert.clone();
	}

	public void setCert(byte[] cert) {
		this.cert = cert == null ? null : cert.clone();
	}
     
	public byte[] getPrivateKey() {
		return this.privateKey==null ? null : privateKey.clone();
	}

	public void setPrivateKey(byte[] privateKey) {
		this.privateKey = privateKey == null ? null : privateKey.clone();
	}
    
	public String getPrivateKeyType() {
		return this.privateKeyType;
	}

	public void setPrivateKeyType(String privateKeyType) {
		this.privateKeyType = privateKeyType;
	}

	@Column(name="ks_profile")
	public short getProfile() {
		return this.profile;
	}

	public void setProfile(short profile) {
		this.profile = profile;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelCvcertificate [")
		.append("chr=").append(chr != null ? "chr exists":"<null>").append(", ")
		.append("blocked=").append(Byte.toString(blocked)).append(", ")
		.append("car=").append(car != null ? "car exists":"<null>").append(", ")
		.append("ced=").append(ced != null ? ced.toString():"<null>").append(", ")
		.append("cert=").append(cert != null ? "cert exists":"<null>").append(", ")
		.append("privateKey=").append(privateKey != null ? "privateKey exists":"<null>").append(", ")
		.append("privateKeyType=").append(privateKeyType != null ? "privateKeyType exists":"<null>").append(", ")
		.append("profile=").append(Short.toString(profile)).append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}