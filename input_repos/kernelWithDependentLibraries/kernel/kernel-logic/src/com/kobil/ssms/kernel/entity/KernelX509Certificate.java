package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * The persistent class for the kernel_x509certificates database table.
 * 
 * @author Alberstadt
 * 
 */
@Entity
@Table(name = "kernel_x509certificates")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelX509Certificate extends KernelTenantBase implements Serializable {

	private static Logger logger = Logger.getLogger(KernelX509Certificate.class);

	private static final long serialVersionUID = 1L;
	
	public static final String QUERY_REGION_OPERATOR_CERT = "query.KernelX509Certificate.getOperatorCert";

	private KernelX509CertificatePK id;

	private String subjectDN;

	private Date notBefore;

	private Date notAfter;

	private String profile;

	private String state;

	private boolean blocked;

	private byte[] cert;

	private byte[] privateKey;

	private String privateKeyType;

	private String name;

	private String email;

	private Integer roleId;

	private KernelRole role;

	private byte[] password;

	private KernelX509CertificateExtension certificateExtension;

	@PostUpdate
	@PostRemove
	@PostPersist
	public void update2ndLayerCache() {

		try {
			KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
			if (kernelCom != null) {
				kernelCom.triggerEvict2ndCache(KernelX509Certificate.class, getId(), QUERY_REGION_OPERATOR_CERT);
			} else {
				logger.warn("Evicting caches on other nodes failed - no communication possible");
			}
		} catch (LogicLayerException | RuntimeException e) {
			logger.warn("Evicting caches on other nodes failed.", e);
		}
	}

	@EmbeddedId
	public KernelX509CertificatePK getId() {
		return id;
	}

	public void setId(KernelX509CertificatePK id) {
		this.id = id;
	}

	@NotNull
	@Size(max = 255)
	public String getSubjectDN() {
		return subjectDN;
	}

	public void setSubjectDN(String subjectDN) {
		this.subjectDN = subjectDN;
	}

	@NotNull
	public Date getNotBefore() {
		return notBefore;
	}

	public void setNotBefore(Date notBefore) {
		this.notBefore = notBefore;
	}

	@NotNull
	public Date getNotAfter() {
		return notAfter;
	}

	public void setNotAfter(Date notAfter) {
		this.notAfter = notAfter;
	}

	@NotNull
	@Size(max = 64)
	@Column(name = "ks_profile")
	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}

	@NotNull
	@Size(max = 10)
	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public boolean getBlocked() {
		return blocked;
	}

	public void setBlocked(boolean blocked) {
		this.blocked = blocked;
	}

	@NotNull
	public byte[] getCert() {
		return cert == null ? null : cert.clone();
	}

	public void setCert(byte[] cert) {
		this.cert = cert == null ? null : cert.clone();
	}

	public byte[] getPrivateKey() {
		return privateKey == null ? null : privateKey.clone();
	}

	public void setPrivateKey(byte[] privateKey) {
		this.privateKey = privateKey == null ? null : privateKey.clone();
	}

	@Size(max = 64)
	public String getPrivateKeyType() {
		return privateKeyType;
	}

	public void setPrivateKeyType(String privateKeyType) {
		this.privateKeyType = privateKeyType;
	}

	@Size(max = 64)
	@Column(name = "ks_name")
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Size(max = 128)
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	/**
	 * @return the roleId
	 */
	@Column(name = "ks_roleid")
	public Integer getRoleId() {
		return roleId;
	}

	/**
	 * @param roleId
	 *            the roleId to set
	 */
	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	@Column(name = "ks_password")
	public byte[] getPassword() {
		return this.password;
	}

	public void setPassword(byte[] password) {
		this.password = password;
	}

	/**
	 * role references the ks_id of kernel_role
	 * 
	 * @return KernelRole
	 */
	@OneToOne
	@JoinColumn(name = "ks_roleid", referencedColumnName = "ks_id", nullable = true, insertable = false, updatable = false)
	public KernelRole getRole() {
		return role;
	}

	public void setRole(KernelRole role) {
		this.role = role;
	}

	public void setCertificateExtension(KernelX509CertificateExtension certificateExtension) {
		this.certificateExtension = certificateExtension;
	}

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "issuerDN", referencedColumnName = "issuerDN", updatable = false, insertable = false)
	@JoinColumn(name = "certSN", referencedColumnName = "certSN", updatable = false, insertable = false)
	public KernelX509CertificateExtension getCertificateExtension() {
		return certificateExtension;
	}

	@Transient
	public Date getLastUsed() {
		KernelX509CertificateExtension extension = getCertificateExtension();

		if (extension != null) {
			return extension.getLastUsed();
		} else {
			return null;
		}
	}

	@Transient
	public short getFailedLogins() {
		KernelX509CertificateExtension extension = getCertificateExtension();

		if (extension != null) {
			return extension.getFailedLogins();
		} else {
			return 0;
		}
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelX509Certificate [")
		.append("id=").append(id != null ? "id exists":"<null>").append(", ")
		.append("subjectDN=").append(subjectDN != null ? "subjectDN exists":"<null>").append(", ")
		.append("notBefore=").append(notBefore != null ? notBefore.toString():"<null>").append(", ")
		.append("notAfter=").append(notAfter != null ? notAfter.toString():"<null>").append(", ")
		.append("profile=").append(profile != null ? "profile exists":"<null>").append(", ")
		.append("state=").append(state != null ? "state exists":"<null>").append(", ")
		.append("blocked=").append(blocked == true ? "true" : "false").append(", ")
		.append("cert=").append(cert != null ? "cert exists":"<null>").append(", ")
		.append("privateKey=").append(privateKey != null ? "privateKey exists":"<null>").append(", ")
		.append("privateKeyType=").append(privateKeyType != null ? "privateKeyType exists":"<null>").append(", ")
		.append("name=").append(name != null ? "name exists":"<null>").append(", ")
		.append("email=").append(email != null ? "email exists":"<null>").append(", ")
		.append("roleId=").append(String.valueOf(roleId)).append(", ")
		.append("role=").append(role != null ? "role exists":"<null>").append(", ")
		.append("password=").append(password != null ? "password exists":"<null>").append(", ")
		.append("certificateExtension=").append(certificateExtension != null ? "certificateExtension exists":"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}
