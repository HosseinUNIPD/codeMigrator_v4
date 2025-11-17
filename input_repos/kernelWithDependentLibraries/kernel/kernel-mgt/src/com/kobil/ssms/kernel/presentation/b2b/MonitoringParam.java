package com.kobil.ssms.kernel.presentation.b2b;

import java.util.Date;

/**
 * Class representing the data container (data transfer object) holding the monitoring parameter data
 * that are transferred to external services.
 * 
 * <br>See a description of all parameters in the respective setter methods
 * <ul>
 * <li>{@link #setRowLimit(int)}
 * <li>{@link #setOffset(int)}
 * <li>{@link #setFromDate(Date)}
 * <li>{@link #setToDate(Date)}
 * </ul>
 */
public class MonitoringParam {

	int rowLimit;
	int offset;
	Date fromDate;
	Date toDate;

	public int getRowLimit() {
		return rowLimit;
	}

	/**
	 * @param rowLimit  Specifies the maximum size of the returned list of monitoring data.<br>
	 * If this value is 0 or greater than the value of tableMaximumLength in the "Advanced Settings"
	 * of the Administration view of the SSMS GUI, the returned size is limited to tableMaximumLength.
	 */
	public void setRowLimit(int rowLimit) {
		this.rowLimit = rowLimit;
	}

	public int getOffset() {
		return offset;
	}

	/**
	 * @param offset  Position within the complete result list, from where on the results shall be delivered.<br>
	 * If the list of available monitoring results exceeds the size limit set by {@link #setRowLimit(int)}
	 * (indicated by {@link MonitoringResult#isMoreDateAvailable()}), the method getMonitoring(MonitoringParam)
	 * must be invoked again with an offset, to get the next chunk of monitoring data.<br>
	 * On the first invocation of the method getMonitoring(MonitoringParam), this parameter should be set to 0.
	 */
	public void setOffset(int offset) {
		this.offset = offset;
	}

	public Date getFromDate() {
		return fromDate;
	}

	/**
	 * @param fromDate Sets the start date and time for the period of the monitoring data to be returned.
	 */
	public void setFromDate(Date fromDate) {
		this.fromDate = fromDate;
	}

	public Date getToDate() {
		return toDate;
	}

	/**
	 * @param toDate Sets the end date and time for the period of the monitoring data to be returned.
	 */
	public void setToDate(Date toDate) {
		this.toDate = toDate;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(200);

		sb.append("MonitoringParam [rowLimit=").append(rowLimit).append(", offset=").append(offset)
				.append(", fromDate=").append(fromDate).append(", toDate=").append(toDate).append("]");

		return sb.toString();
	}

}
