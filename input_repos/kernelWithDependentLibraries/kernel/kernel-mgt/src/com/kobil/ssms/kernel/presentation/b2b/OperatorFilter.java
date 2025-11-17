package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;

import com.kobil.ssms.kernel.Constants;

/**
 * This class serves as a filter for the Kernel Management SOAP method {@link KernelManagementWs#getOperators(OperatorFilter)}.<br>
 * 
 * <br>See a description of all parameters in the respective setter methods
 * <ul>
 * <li>{@link #setLastLoginBefore(Date)}
 * <li>{@link #setFetchLimit(int)}
 * </ul> 
 * 
 * @author erdinckocaman
 *
 */
public class OperatorFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	private Date lastLoginBefore;
	private int fetchLimit;
	private int offset;

	public OperatorFilter() {
		fetchLimit = Constants.MAX_LIMIT_FOR_RANGE_REQUESTS;
	}

	/**
	 * @param lastLoginBefore
	 * <br>Only operators whose last successful login was before the provided date will be retrieved.
	 * <br>This parameter is optional.
	 */
	public void setLastLoginBefore(Date lastLoginBefore) {
		this.lastLoginBefore = lastLoginBefore;
	}

	public Date getLastLoginBefore() {
		return lastLoginBefore;
	}

	/**
	 * @param fetchLimit
	 * <br>This parameter allows to limit the maximum number of returned operator items.
	 * <br>This parameter is optional.
	 * <br>If not set, Constants.MAX_LIMIT_FOR_RANGE_REQUESTS (10000) is used.
	 * <br>If set, the minimum value of the given value and the value for the SSMS Kernel advanced setting 'Table Maximum Length' is used.
	 * <br>Any value which is less than or equal to zero is ignored.
	 */
	public void setFetchLimit(int fetchLimit) {
		if ( fetchLimit > 0 ) {
			this.fetchLimit = fetchLimit;
		}
	}

	public int getFetchLimit() {
		return fetchLimit;
	}

	public int getOffset() {
		return offset;
	}

	/**The number of pages after which the requested range of operator items starts.
	 * @param offset
	 */
	public void setOffset(int offset) {
		this.offset = offset;
	}

	@Override
	public String toString() {
		return "OperatorFilter [lastLoginBefore=" + lastLoginBefore + ", fetchLimit=" + fetchLimit + ", offset="
				+ offset + "]";
	}

}
