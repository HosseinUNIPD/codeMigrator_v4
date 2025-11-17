package com.kobil.ssms.kernel.logic.logic.auditing;

import java.util.Date;


/**
 * Data transfer object for KernelAuditing 
 * 
 */
public class KernelAuditingDTO {

	private long id;
	private Integer auditAction;
	private String auditSubjectId;
	private String auditDetails;
	private String auditModuleId;
	private String auditOperatorName;
	private Integer auditSubject;
	private Date auditTimestamp;
	private String auditOperatorRole;
	private String ipAddress;

	public KernelAuditingDTO(long id, Integer auditaction, String auditsubjectid, String auditdetails, 
			String auditmoduleid, String auditoperatorname, String auditoperatorrole, Integer auditsubject,
			Date audittimestamp, String ipAddress) {
		this.id = id;
		this.auditAction = auditaction;
		this.auditSubjectId = auditsubjectid;
		this.auditDetails = auditdetails;
		this.auditModuleId = auditmoduleid;
		this.auditOperatorName = auditoperatorname;
		this.auditOperatorRole = auditoperatorrole;
		this.auditSubject = auditsubject;
		this.auditTimestamp = audittimestamp;
		this.ipAddress = ipAddress;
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
	 * @return the auditOperatorRole name
	 */
	public String getAuditOperatorRole() {
		return auditOperatorRole;
	}

	/**
	 * @param kernelRole the auditOperatorRolename  to set
	 */
	public void setAuditOperatorRole(String kernelRole) {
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
		return "KernelAuditingDTO [id=" + id + ", auditTimeStamp=" + auditTimestamp + ", action=" + auditAction + ", auditModuleId=" + auditModuleId 
				+ ", auditSubject=" + auditSubject + ", auditSubjectId=" + ((auditSubjectId != null) ? auditSubjectId : "null")
				+ ", auditDetails=" + auditDetails + ", auditOperatorName=" + auditOperatorName
				+ ", auditOperatorRoleId=" + (auditOperatorRole != null? auditOperatorRole : "null") + ", ipAddress=" + ipAddress + "]";
	}

}