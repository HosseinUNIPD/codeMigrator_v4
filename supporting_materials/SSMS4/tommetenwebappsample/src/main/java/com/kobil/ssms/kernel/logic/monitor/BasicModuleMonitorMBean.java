/**
 * 
 */
package com.kobil.ssms.kernel.logic.monitor;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

/**
 * @author emil
 *
 */
public interface BasicModuleMonitorMBean {
	
	@DescriptionJmx("The module's implementation version")
	public String getDeployedVersion();
	@DescriptionJmx("The module's SCM revision number")
	public String getScmVersion();
	@DescriptionJmx("Date the module was built on")
	public String getBuiltOn();
	
}
