package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;

import com.kobil.ssms.kernel.logic.auditing.KernelAuditingDTO;


/**
 * The persistent class for the KERNEL_AUDITING database table.
 * @author DM KOBIL Systems GmbH
 */
public class KernelAuditingInfoItem implements Serializable {
	
	private static final long serialVersionUID = 1906886356159377324L;

	private long id;
	private Integer auditAction;
	private String auditSubjectId;
	private String auditDetails;
	private String auditModuleId;
	private String auditOperatorName;
	private Integer auditSubject;
	private Date auditTimestamp;
	private String auditOperatorRoleName;

	public KernelAuditingInfoItem() {
	}
	
	public KernelAuditingInfoItem(KernelAuditingDTO kDto) {
		this.id = kDto.getId();
		this.auditAction = kDto.getAuditAction();
		this.auditDetails = kDto.getAuditDetails();
		this.auditModuleId = kDto.getAuditModuleId();
		this.auditOperatorName = kDto.getAuditOperatorName();
		this.auditOperatorRoleName = kDto.getAuditOperatorRole();
		this.auditSubject = kDto.getAuditSubject();
		this.auditSubjectId = kDto.getAuditSubjectId();
		this.auditTimestamp = kDto.getAuditTimestamp();
	}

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

	public String getAuditSubjectId() {
		return this.auditSubjectId;
	}

	public void setAuditSubjectId(String auditsubjectid) {
		this.auditSubjectId = auditsubjectid;
	}
	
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

	public Date getAuditTimestamp() {
		return this.auditTimestamp;
	}

	public void setAuditTimestamp(Date audittimestamp) {
		this.auditTimestamp = audittimestamp;
	}

	/**
	 * @return the auditOperatorRole
	 */
	public String getAuditOperatorRole() {
		return auditOperatorRoleName;
	}

	/**
	 * @param auditOperatorRole the auditOperatorRole name to set
	 */
	public void setAuditOperatorRole(String auditOperatorRole) {
		this.auditOperatorRoleName = auditOperatorRole;
	}
}