package com.kobil.ssms.kernel.logic.logic.activationdata;

import java.util.Date;
import java.util.Set;

import com.kobil.ssms.kernel.logic.entity.KernelActivationdata;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class ActivationDataHelper {

	/**
	 * 
	 * @param acDatas
	 * @param activationPWD
	 * @return if suitable activationPasswordObject is found, this object is returned, else null
	 */
	public static KernelActivationdata checkForValidActivationData(
			Set<KernelActivationdata> acDatas, String activationPWD) {
		Date now = new Date();
		for (KernelActivationdata activationData : acDatas) {
			// is activation data still valid?
			if (activationData.getActivationPWDNotAfter().before(now)) {
				continue;
			}
			if (activationData.getActivationPWD().equals(activationPWD)) {
				return activationData;
			}
		}
		return null;
	}
}
