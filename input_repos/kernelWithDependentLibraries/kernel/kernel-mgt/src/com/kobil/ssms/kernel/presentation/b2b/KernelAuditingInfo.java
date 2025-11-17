/**
 * 
 */
package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.List;

/**
 * @author DM KOBIL Systems GmbH
 *
 */
public class KernelAuditingInfo implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -1918050424965058930L;

	private KernelAuditingFilter auditingFilterUsed;
	private boolean moreResultsAvailable;
	private List<KernelAuditingInfoItem> auditingInfoItems;

	/**
	 * @return the auditingFilterUsed
	 */
	public KernelAuditingFilter getAuditingFilterUsed() {
		return auditingFilterUsed;
	}

	/**
	 * @param reportingFilterUsed the auditingFilterUsed to set
	 */
	public void setAuditingFilterUsed(KernelAuditingFilter reportingFilterUsed) {
		this.auditingFilterUsed = reportingFilterUsed;
	}

	/**
	 * @return the moreResultsAvailable
	 */
	public boolean isMoreResultsAvailable() {
		return moreResultsAvailable;
	}

	/**
	 * @param moreResultsAvailable the moreResultsAvailable to set
	 */
	public void setMoreResultsAvailable(boolean moreResultsAvailable) {
		this.moreResultsAvailable = moreResultsAvailable;
	}

	/**
	 * @return the auditingInfoItems
	 */
	public List<KernelAuditingInfoItem> getAuditingInfoItems() {
		return auditingInfoItems;
	}

	/**
	 * @param auditingInfoItems the auditingInfoItems to set
	 */
	public void setAuditingInfoItems(List<KernelAuditingInfoItem> auditingInfoItems) {
		this.auditingInfoItems = auditingInfoItems;
	}

}
