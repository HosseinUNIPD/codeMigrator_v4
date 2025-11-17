package com.kobil.ssms.kernel.presentation.jsf.licencing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.inject.Model;

import org.apache.myfaces.trinidad.context.RequestContext;

import com.kobil.ssms.kernel.logic.licencing.LicenceDifference;

/**
 * backing bean for license confirmation dialogue
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
@Model
public class LicenceConfirmationBean {

	private List<LicenceDifference> differences;
	private byte[] licenceBytes;
	
	public static final String P_DIFFERENCES = "differences";
	public static final String P_LICENCEBYTES = "licenceBytes"; // passthrough for storing in the return listener

	public static final String OK = "ok";
	public static final String CANCEL = "cancel";

	@SuppressWarnings("unchecked")
	@PostConstruct
	void init() {
		Map<String, Object> parameters = RequestContext.getCurrentInstance()
				.getPageFlowScope();
		differences = (List<LicenceDifference>) parameters.get(P_DIFFERENCES);
		licenceBytes = (byte[]) parameters.get(P_LICENCEBYTES);
	}

	/**
	 * Action called when ok is pressed.
	 * 
	 * @return {@link LicenceConfirmationBean#OK}
	 */
	public String ok() {
		Map<Object,Object> parameters = new HashMap<Object,Object>();
		parameters.put(P_LICENCEBYTES, licenceBytes);
		RequestContext.getCurrentInstance().returnFromDialog(OK, parameters);
		return OK;
	}

	public List<LicenceDifference> getDifferences() {
		return differences;
	}

	/**
	 * Action called when continue is pressed.
	 * 
	 * @return {@link LicenceConfirmationBean#YES_ALL}
	 */
	public String cancel() {
		RequestContext.getCurrentInstance().returnFromDialog(CANCEL, null);
		return CANCEL;
	}

}
