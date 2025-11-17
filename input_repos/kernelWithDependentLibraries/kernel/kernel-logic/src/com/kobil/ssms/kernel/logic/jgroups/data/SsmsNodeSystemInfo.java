package com.kobil.ssms.kernel.logic.jgroups.data;

import java.io.Serializable;
import java.util.Collection;

import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;

/**
 *
 * @author Simon Kulessa
 */
public class SsmsNodeSystemInfo implements Serializable {

	private static final long serialVersionUID = 1800140714247992285L;

	private SsmsNode ssmsNode;

	String ssmsVersion;

	private Collection<ModuleInformation> modulesInformation;

	
	public SsmsNode getSsmsNode() {
		return ssmsNode;
	}

	public void setSsmsNode(SsmsNode ssmsNode) {
		this.ssmsNode = ssmsNode;
	}

	
	public void setModulesInformation(Collection<ModuleInformation> modulesInformation) {
		this.modulesInformation = modulesInformation;
	}

	
	public Collection<ModuleInformation> getModulesInformation() {
		return modulesInformation;
	}
	
	public String getSsmsVersion() {
		return ssmsVersion;
	}

	public void setSsmsVersion(String ssmsVersion) {
		this.ssmsVersion = ssmsVersion;
	}
	
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("SsmsNodeSystemInfo [ssmsNode=").append(ssmsNode).append(", ssmsVersion=").append(ssmsVersion)
				.append(", modulesInformation=").append(modulesInformation).append("]");
		return builder.toString();
	}
}
