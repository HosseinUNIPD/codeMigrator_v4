package com.kobil.ssms.kernel.logic.logic.modules;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.info.KsEntry;
import com.kobil.ssms.kernel.logic.logic.settings.config.module.ModuleManifest;

@XmlRootElement (name ="moduleInformation")
public class ModuleInformation implements Serializable  {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5314005196389157874L;
	
	String id;
	
	public ModuleInformation() {
	}


	public ModuleInformation(ModuleManifest moduleManifest, boolean started) {
		super();
		this.moduleManifest = moduleManifest;
		this.started = started;
		if (moduleManifest != null) {
			id = moduleManifest.getModuleId();
		}
	}
	
	ModuleManifest moduleManifest;
	boolean started;
	
	List<KsEntry> moduleProperties = new ArrayList<KsEntry> ();
	

	public void addProperty(String key, String value) {
		moduleProperties.add (new KsEntry (key, value));
	}

	public void addPropertyKb(String key, long value) {
		DecimalFormat formatter = new DecimalFormat("#,###");
		String formattedValue = formatter.format(value / 1024);
		moduleProperties.add (new KsEntry(key, formattedValue + " KBytes"));
	}

	public void addPropertyInt(String key, int value) {
		DecimalFormat formatter = new DecimalFormat("#,###");
		String formattedValue = formatter.format(value);
		moduleProperties.add (new KsEntry(key, formattedValue));
	}

	public void addPropertyLong(String key, long value) {
		DecimalFormat formatter = new DecimalFormat("#,###");
		String formattedValue = formatter.format(value);
		moduleProperties.add (new KsEntry(key, formattedValue));
	}

	@XmlElement (name="prop")
	public List<KsEntry> getModuleProperties() {
		return moduleProperties;
	}
	public void setModuleProperties(List<KsEntry> moduleProperties) {
		this.moduleProperties = moduleProperties;
	}
	
	@XmlAttribute
	public boolean isStarted() {
		return started;
	}
	public void setStarted(boolean started) {
		this.started = started;
	}
	public ModuleManifest getModuleManifest() {
		return moduleManifest;
	}
	public void setModuleManifest(ModuleManifest moduleManifest) {
		this.moduleManifest = moduleManifest;
	}

	@XmlAttribute
	public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}
	
	@XmlTransient
	public List<KsEntry> getModulePropertiesText() {
		int ind;
		String keyName;
		for (KsEntry ksEntry : moduleProperties) {
			keyName = ksEntry.getName();
			ind = keyName.indexOf(Constants.MONITORING_SEPERATOR);
			if (ind > 0) {
				ksEntry.setName(keyName.substring(0, ind));
			}
		}
		return moduleProperties;
	}

	@XmlTransient
	public List<KsEntry> getModulePropertiesTextExcludeDeployedModuleVersion() {
		List<KsEntry> originalList = getModulePropertiesText();
		List<KsEntry> modulePropertiesWithoutDeployedVersion = new ArrayList<KsEntry>();

		for (KsEntry ksEntry : originalList) {
			if (ModuleControl.DEPLOYED_VERSION.equals(ksEntry.getName()) == false) {
				modulePropertiesWithoutDeployedVersion.add(ksEntry);
			}
		}
		return modulePropertiesWithoutDeployedVersion;
	}

	@XmlTransient
	public String getDeployedModuleVersion() {
		for (KsEntry ksEntry : moduleProperties) {
			if (ModuleControl.DEPLOYED_VERSION.equals(ksEntry.getName())) {
				return ksEntry.getValue();
			}
		}
		return "";
	}

	/**
	 * ATTENTION: Only the module ID is used to create the hash code.
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	/**
	 * ATTENTION: Only the module ID is used for comparing.
	 */
	@Override
	public boolean equals(Object obj) {

		if (this == obj) {
			return true;
		}

		if (obj == null) {
			return false;
		}

		if (getClass() != obj.getClass()) {
			return false;
		}

		ModuleInformation other = (ModuleInformation) obj;
		if (id == null) {
			if (other.id != null) {
				return false;
			}
		} else if (!id.equals(other.id)) {
			return false;
		}

		return true;

	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ModuleInformation [id=").append(id).append(", moduleManifest=").append(moduleManifest)
				.append(", started=").append(started).append(", deployedVersion=").append(getDeployedModuleVersion())
				.append("]");
		return builder.toString();
	}
	
}
