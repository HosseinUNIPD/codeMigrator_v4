package com.kobil.ssms.kernel.logic.logic.settings.config.module;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "migration")
public class Migration {
	public Migration(String version, MigrationState state) {
		super();
		this.version = version;
		this.state = state;
	}
	

	public Migration() {
		
	}

	
	String version; // Format Major.Minor.build
	
	MigrationState state;  // let it null. If not yet it won't be written in xml file

	public String getVersion() {
		return version;
	}


	public void setVersion(String version) {
		this.version = version;
	}


	public MigrationState getState() {
		return state;
	}


	public void setState(MigrationState state) {
		this.state = state;
	}

	
	
}