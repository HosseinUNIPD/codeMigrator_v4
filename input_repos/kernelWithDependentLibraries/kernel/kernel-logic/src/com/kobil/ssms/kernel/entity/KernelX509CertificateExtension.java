package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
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

	private static Logger logger = Logger.getLogger(KernelX509CertificateExtension.class);

	private static final long serialVersionUID = 1L;
	
	private KernelX509CertificatePK id;
	
	private Date lastUsed;
	
	private short failedLogins;

	@PostUpdate
    @PostRemove
    @PostPersist
    public void update2ndLayerCache() {
    	try {
    		KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
    		kernelCom.triggerEvict2ndCache(KernelX509CertificateExtension.class, getId());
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
