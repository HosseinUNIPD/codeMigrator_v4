package com.kobil.ssms.kernel.logic.logic.settings.config.module;

import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kobil.utils.ValidationUtils;

@XmlType
@XmlRootElement(name = "module")
public class Module implements Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	String moduleId;
	String version; // Format: major.minor.build
	ModuleState state;

	public Module() {}
	
	public Module(String moduleId, String version) {
		setModuleId(moduleId);
		setVersion(version);
	}

	public Module(String moduleId, String version, ModuleState state) {
		setModuleId(moduleId);
		setVersion(version);
		setState(state);
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
	
	public String toString() {
		return "[moduleId=" + moduleId + "; version=" + version + "; state=" + state + "]";
	}

	public String getModuleId() {
		return moduleId;
	}

	public void setModuleId(String moduleId) {
		ValidationUtils.validateNonEmptyString(moduleId, "moduleId must not be null or empty.");
		this.moduleId = moduleId;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public ModuleState getState() {
		return state;
	}

	public void setState(ModuleState state) {
		this.state = state;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((moduleId == null) ? 0 : moduleId.hashCode());
		result = prime * result + ((version == null) ? 0 : version.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Module other = (Module) obj;
		if (moduleId == null) {
			if (other.moduleId != null)
				return false;
		} else if (!moduleId.equals(other.moduleId))
			return false;
		if (version == null) {
			if (other.version != null)
				return false;
		} else if (!version.equals(other.version))
			return false;
		return true;
	}
}
