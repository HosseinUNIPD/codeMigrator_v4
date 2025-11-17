package com.kobil.ssms.kernel.presentation.b2b;

import java.util.List;

/**
 * Class representing the data container holding the monitoring data that are transferred to external services.
 * 
 * <br>See a description of all parameters in the respective getter methods of the parameters, e.g.
 * {@link #getMotoringDTOs()}
 *
 */
public class MonitoringResult {

	boolean moreDateAvailable;

	List<MonitoringDto> motoringDTOs;

	/**
	 * @return <code>true</code> if the returned amount of results exceeds the given
	 * maximum parameter by {@link MonitoringParam#setRowLimit(int)}. In this case you must invoke the method
	 * again and set the {@link MonitoringParam#setOffset(int)} to {@link MonitoringParam#setRowLimit(int)}.
	 */
	public boolean isMoreDateAvailable() {
		return moreDateAvailable;
	}

	public void setMoreDateAvailable(boolean moreDateAvailable) {
		this.moreDateAvailable = moreDateAvailable;
	}

	/**
	 * @return  A list of {@link MonitoringDto} objects representing the data container (data transfer object) 
	 * holding the monitoring data.
	 */
	public List<MonitoringDto> getMotoringDTOs() {
		return motoringDTOs;
	}

	public void setMotoringDTOs(List<MonitoringDto> motoringDTOs) {
		this.motoringDTOs = motoringDTOs;
	}

}
