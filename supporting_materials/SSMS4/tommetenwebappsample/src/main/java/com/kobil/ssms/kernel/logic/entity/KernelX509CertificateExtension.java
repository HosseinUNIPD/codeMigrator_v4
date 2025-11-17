package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
/**
 * Contains additional information about certificates
 * 
 * @author erdinckocaman
 *
 */
@Entity
@Table(name="kernel_x509certificates_ext")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelX509CertificateExtension implements Serializable {

	private static Logger logger = LogManager.getLogger(KernelX509CertificateExtension.class);

	private static final long serialVersionUID = 1L;
	
	private KernelX509CertificatePK id;
	
	private Date lastUsed;
	
	private short failedLogins;

	@EmbeddedId
	public KernelX509CertificatePK getId() {
		return id;
	}

	public void setId(KernelX509CertificatePK id) {
		this.id = id;
	}

	public void setLastUsed(Date lastUsed) {
		this.lastUsed = lastUsed;
	}
	
	@Column(name="last_used")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getLastUsed() {
		return lastUsed;
	}

	public short getFailedLogins() {
		return failedLogins;
	}

	public void setFailedLogins(short failedLogins) {
		this.failedLogins = failedLogins;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelX509CertificateExtension [")
		.append("id=").append(id != null ? "id exists":"<null>").append(", ")
		.append("lastUsed=").append(lastUsed != null ? lastUsed.toString():"<null>").append(", ")
		.append("failedLogins=").append(Short.toString(failedLogins)).append("]");

		return sb.toString();
	}
}
