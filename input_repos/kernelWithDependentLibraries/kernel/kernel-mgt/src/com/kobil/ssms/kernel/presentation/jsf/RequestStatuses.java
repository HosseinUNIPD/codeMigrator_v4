/**
 * 
 */
package com.kobil.ssms.kernel.presentation.jsf;

import java.util.Map;

import javax.faces.context.FacesContext;

/**
 * @author emil
 *
 */
public class RequestStatuses {
	
	private static final String SSMS_PREVENT_RELOAD = "SSMS_PREVENT_RELOAD";
	
	private RequestStatuses() {
		
	}
	
	
	/**
	 *  Put a flag parameter to request that will indicate that this request does NOT need data to be refreshed on page.
	 *  </br></br>
	 *  Please use {@link #isDataReloadPrevented()} to check the flag
	 */
	public static void preventDataReload() {
		Map<String, Object> requestMap = FacesContext.getCurrentInstance().getExternalContext().getRequestMap();
        requestMap.put(SSMS_PREVENT_RELOAD, Boolean.TRUE);
	}
	
	/**
	 *  Reads a flag parameter that indicates whether the page data should be reloaded.
	 *  </br></br>
	 *  Please use {@link #preventDataReload()} to set the flag
	 */
	public static boolean isDataReloadPrevented() {
		Map<String, Object> requestMap = FacesContext.getCurrentInstance().getExternalContext().getRequestMap();
        return requestMap.get(SSMS_PREVENT_RELOAD) != null && (Boolean) requestMap.get(SSMS_PREVENT_RELOAD);
	}
}