package com.kobil.ssms.kernel.logic.logic.diagnostics;

import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlRootElement;

import com.kobil.ssms.kernel.logic.logic.modules.ModuleInformation;

/**
 * 
 * @author Roman Trenda
 *
 */
//@XmlType (propOrder = {"moduleId", "version", "data", "moduleInformation" })
@XmlRootElement (name ="module")
public class ModuleDiagnostics implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private String moduleId;
	private ModuleInformation moduleInformation;
	
	private ModuleData data;	

	/**
	 * @return the moduleId
	 */
	public String getModuleId() {
		return moduleId;
	}

	/**
	 * @param moduleId the moduleId to set
	 */
	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}

	/**
	 * @return the data
	 */
	public ModuleData getData() {
		return data;
	}

	/**
	 * @param data the data to set
	 */
	public void setData(ModuleData data) {
		this.data = data;
	}

	public void setModuleInformation(ModuleInformation moduleInformation) {
		this.moduleInformation = moduleInformation;
	}
	
	public ModuleInformation getModuleInformation() {
		return moduleInformation;
	}
}
