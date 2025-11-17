/**
 * 
 */
package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;

/**
 * This class provides all information to SSMS for selecting auditing entries from Kernel Auditing.
 * 
 * <li> Wildcards with asterisk are possible for moduleId, subjectId, operatorName, details.
 * <li> Either date 'from' or date 'to' must be set.
 * <li> The date 'from' must be chronologically <b>before</b> the date 'to'. Accuracy of these dates is days.
 * <br>
 * <br>See a description of all parameters in the respective setter methods
 * <ul>
 * <li>{@link #setFrom(Date)}
 * <li>{@link #setTo(Date)}
 * <li>{@link #setModuleId(String)}
 * <li>{@link #setSubjectId(String)}
 * <li>{@link #setAuditAction(Integer)}
 * <li>{@link #setAuditSubject(Integer)}
 * <li>{@link #setDetails(String)}
 * <li>{@link #setOperatorName(String)}
 * <li>{@link #setOperatorRoleId(Integer)}
 * <li>{@link #setOffset(Integer)}
 * <li>{@link #setLimit(Integer)}
 * </ul>
 * @author DM KOBIL Systems GmbH
 */
public class KernelAuditingFilter implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6346018538567406286L;

	private Date from;
	private Date to;
	private String moduleId;
	private String subjectId;
	private Integer auditAction;
	private Integer auditSubject;
	private String details;
	private String operatorName;
	private Integer operatorRoleId;
	private Integer limit;
	private Integer offset;

	public KernelAuditingFilter() {
		
	}
	
	/**
	 * 
	 * @param from - to the second - mandatory
	 * @param to - to the second - mandatory
	 * @param moduleId - id of a module to filter
	 * @param subjectId - a subject id filter, may contain wildcard(s) as asterisk
	 * @param auditAction - AuditingAction to filter for
	 * @param auditSubject - AuditingSubject to filter for
	 * @param details - audit details text filter, may contain wildcard(s) as asterisk. Note: It is not possible to search for details under Oracle !
	 * @param operatorName - name of the operator
	 * @param operatorRoleId - id of operator role
	 * @param limit - the desired limit. In case it is higher than the limit in Kernel settings, it will be reduced.
	 * @param offset - the offset from where to return the results.
	 */
	public KernelAuditingFilter(final Date from, final Date to, final String moduleId, final String subjectId,
			final Integer auditAction, final Integer auditSubject, final String details, final String operatorName,
			final Integer operatorRoleId, final Integer limit, final Integer offset) {
		this.from = from;
		this.to = to;
		this.moduleId = moduleId;
		this.subjectId = subjectId;
		this.auditAction = auditAction;
		this.auditSubject = auditSubject;
		this.details = details;
		this.operatorName = operatorName;
		this.operatorRoleId = operatorRoleId;
		this.limit = limit;
		this.offset = offset;
	}

	/**
	 * @return the from
	 */
	public Date getFrom() {
		return from;
	}

	/**
	 * @param from  Auditing items, which were created after this date, will be retrieved.
	 * <p>
	 * Note: Accuracy of this date is days.<br>
	 * Note: Either date from or date to must be set.
	 */
	public void setFrom(Date from) {
		this.from = from;
	}

	/**
	 * @return the to
	 */
	public Date getTo() {
		return to;
	}

	/**
	 * @param to  Auditing items, which were created before this date, will be retrieved.
	 * <p>
	 * Note: Accuracy of this date is days.<br>
	 * Note: Either date from or date to must be set.
	 */
	public void setTo(Date to) {
		this.to = to;
	}

	/**
	 * @return the moduleId
	 */
	public String getModuleId() {
		return moduleId;
	}

	/**
	 * @param moduleId  Auditing items with this moduleId will be retrieved.
	 * <p>
	 * Examples: asm, kernel
	 * Note: asterisk can be used for wildcard; example: kern*
	 */
	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}

	/**
	 * @return the subjectId
	 */
	public String getSubjectId() {
		return subjectId;
	}

	/**
	 * @param subjectId  Auditing items with this subjectId will be retrieved.
	 * <p>
	 * Note: asterisk can be used for wildcard
	 */
	public void setSubjectId(String subjectId) {
		this.subjectId = subjectId;
	}

	/**
	 * @return the auditAction
	 */
	public Integer getAuditAction() {
		return auditAction;
	}

	/**
	 * @param auditAction  Auditing items with this auditAction will be retrieved.
	 */
	public void setAuditAction(Integer auditAction) {
		this.auditAction = auditAction;
	}

	/**
	 * @return the auditSubject
	 */
	public Integer getAuditSubject() {
		return auditSubject;
	}

	/**
	 * @param auditSubject  Auditing items with this auditSubject will be retrieved.
	 */
	public void setAuditSubject(Integer auditSubject) {
		this.auditSubject = auditSubject;
	}

	/**
	 * @return the details
	 */
	public String getDetails() {
		return details;
	}

	/**
	 * @param details  Auditing items with this details will be retrieved.
	 * <p>
	 * Note: asterisk can be used for wildcard<br>
	 * Note: It is not possible to search for details under Oracle !
	 */
	public void setDetails(String details) {
		this.details = details;
	}

	/**
	 * @return the operatorName
	 */
	public String getOperatorName() {
		return operatorName;
	}

	/**
	 * @param operatorName  Auditing items with this operatorName will be retrieved.
	 * <p>
	 * Note: asterisk can be used for wildcard
	 */
	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName;
	}

	public Integer getOperatorRoleId() {
		return operatorRoleId;
	}

	/**
	 * @param operatorRoleId  Auditing items with this operatorRoleId will be retrieved.
	 */
	public void setOperatorRoleId(Integer operatorRoleId) {
		this.operatorRoleId = operatorRoleId;
	}

	/**
	 * @return the offset
	 */
	public Integer getOffset() {
		return offset;
	}

	/**
	 * @param offset  Position within the complete result list, from where on the results shall be delivered.<br>
	 * If the list of available auditing results exceeds the size limit set by {@link #setLimit(Integer)}
	 * (indicated by {@link KernelAuditingInfo#isMoreResultsAvailable()}), the method getAuditingItems(KernelAuditingFilter)
	 * must be invoked again with an offset, to get the next chunk of auditoring data.<br>
	 * On the first invocation of the method getAuditingItems(KernelAuditingFilter), this parameter should be set to 0.
	 */
	public void setOffset(Integer offset) {
		this.offset = offset;
	}

	/**
	 * @return the limit
	 */
	public Integer getLimit() {
		return limit;
	}

	/**Specifies the maximum size of the returned list of auditing data.<br>
	 * If this value is greater than the value of tableMaximumLength in the "Advanced Settings"
	 * of the Administration view of the SSMS GUI, the returned size is limited to tableMaximumLength.
	 */
	public void setLimit(Integer limit) {
		this.limit = limit;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(300);

		sb.append("KernelAuditingFilter [from=").append(from).append(", to=").append(to).append(", moduleId=")
				.append(moduleId).append(", subjectId=").append(subjectId).append(", auditAction=").append(auditAction)
				.append(", auditSubject=").append(auditSubject).append(", details=").append(details)
				.append(", operatorName=").append(operatorName).append(", operatorRoleId=").append(operatorRoleId)
				.append(", limit=").append(limit).append(", offset=").append(offset).append("]");

		return sb.toString();
	}

}
