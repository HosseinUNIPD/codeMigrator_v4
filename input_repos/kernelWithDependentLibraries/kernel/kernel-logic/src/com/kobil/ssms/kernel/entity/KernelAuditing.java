package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToOne;
import javax.persistence.PostPersist;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Filter;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * The persistent class for the KERNEL_AUDITING database table.
 * 
 */
@Entity
@Table(name = "kernel_auditing")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelAuditing extends KernelTenantBase implements Serializable {

	private static final long serialVersionUID = 1L;

	private long id;

	private Integer auditAction;
	private String auditSubjectId;
	private String auditDetails;
	private String auditModuleId;
	private String auditOperatorName;
	private Integer auditOperatorRoleId;
	private Integer auditSubject;
	private Date auditTimestamp;
	private KernelRole auditOperatorRole;
	private String ipAddress;

	@PostPersist
	private void postPersist() {
		SpanInformationLogicKernel spanInfo = CDIUtils.getReference(SpanInformationLogicKernel.class);
		spanInfo.addAnnotation(this, SpanInformationLogicKernel.SSMS_AUDIT_ENTRY_WRITTEN_TO_DATABASE);
	}

	@Id
	@Column(name = "ks_id")
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "KERNELAUDTINGG1")
	@SequenceGenerator(name = "KERNELAUDTINGG1", sequenceName = "inc_kernel_audit_id")
	public long getId() {
		return this.id;
	}

	public void setId(long ksId) {
		this.id = ksId;
	}

	public Integer getAuditAction() {
		return this.auditAction;
	}

	public void setAuditAction(Integer auditaction) {
		this.auditAction = auditaction;
	}

	@Column(nullable = true)
	public String getAuditSubjectId() {
		return this.auditSubjectId;
	}

	public void setAuditSubjectId(String auditsubjectid) {
		this.auditSubjectId = auditsubjectid;
	}

	@Lob()
	@Column(nullable = true)
	public String getAuditDetails() {
		return this.auditDetails;
	}

	public void setAuditDetails(String auditdetails) {
		this.auditDetails = auditdetails;
	}

	public String getAuditModuleId() {
		return this.auditModuleId;
	}

	public void setAuditModuleId(String auditmoduleid) {
		this.auditModuleId = auditmoduleid;
	}

	public String getAuditOperatorName() {
		return this.auditOperatorName;
	}

	public void setAuditOperatorName(String auditoperatorname) {
		this.auditOperatorName = auditoperatorname;
	}

	public Integer getAuditSubject() {
		return this.auditSubject;
	}

	public void setAuditSubject(Integer auditsubject) {
		this.auditSubject = auditsubject;
	}

	@Column(name = "auditTimeStamp")
	@Temporal(TemporalType.TIMESTAMP)
	public Date getAuditTimestamp() {
		return this.auditTimestamp;
	}

	public void setAuditTimestamp(Date audittimestamp) {
		this.auditTimestamp = audittimestamp;
	}

	/**
	 * @return the auditOperatorRoleId
	 */
	public Integer getAuditOperatorRoleId() {
		return auditOperatorRoleId;
	}

	/**
	 * @param auditOperatorRoleId the auditOperatorRoleId to set
	 */
	public void setAuditOperatorRoleId(Integer auditOperatorRoleId) {
		this.auditOperatorRoleId = auditOperatorRoleId;
	}

	@OneToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "auditOperatorRoleId", referencedColumnName = "ks_id", nullable = true, insertable = false, updatable = false)
	public KernelRole getKernelRole() {
		return auditOperatorRole;
	}

	public void setKernelRole(KernelRole kernelRole) {
		this.auditOperatorRole = kernelRole;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	@Override
	public String toString() {
		return "KernelAuditing [id=" + id + ", auditTimeStamp=" + auditTimestamp + ", action=" + auditAction
				+ ", auditModuleId=" + auditModuleId + ", auditSubject=" + auditSubject + ", auditSubjectId="
				+ ((auditSubjectId != null) ? auditSubjectId : "null") + ", auditDetails=" + auditDetails
				+ ", auditOperatorName=" + auditOperatorName + ", auditOperatorRoleId="
				+ ((auditOperatorRole != null) ? auditOperatorRole.getId() : "null") + ", ipAddress="
				+ ((ipAddress != null) ? ipAddress : "null")
		        + ", tenantId: " + (getKsTid() != null ? getKsTid() : "<null>") + "]";
	}
}