package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.Serializable;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement (name ="configuration")
public class LocalConfig implements Cloneable, Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private int fileFormatVersion = 0;
	
	@DecimalMin(value = "1")
	@DecimalMax(value = "10")
	private int scalabilityFactor = 4;

	private int minimumMemoryJvm = 0;
	
	private int maximumMemoryJvm = 0;

	DatabaseConfig database = new DatabaseConfig();
	SetupConfig setup = new SetupConfig();
	NodeConfig node = new NodeConfig();
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		LocalConfig localConfigClone = (LocalConfig) super.clone();
		localConfigClone.database = (DatabaseConfig) localConfigClone.getDatabase().clone();
		localConfigClone.setup = (SetupConfig) localConfigClone.getSetup().clone();
		localConfigClone.node = (NodeConfig) localConfigClone.getNode().clone();
		return localConfigClone;
	}

	public DatabaseConfig getDatabase() {
		return database;
	}

	public void setDatabase(DatabaseConfig database) {
		this.database = database;
	}

	public SetupConfig getSetup() {
		return setup;
	}

	public void setSetup(SetupConfig setup) {
		this.setup = setup;
	}

	public NodeConfig getNode() {
		return node;
	}

	public void setNode(NodeConfig node) {
		this.node = node;
	}

	public int getFileFormatVersion() {
		return fileFormatVersion;
	}

	public void setFileFormatVersion(int fileFormatVersion) {
		this.fileFormatVersion = fileFormatVersion;
	}

	public int getScalabilityFactor() {
		return scalabilityFactor;
	}

	public void setScalabilityFactor(int scalabilityFactor) {
		this.scalabilityFactor = scalabilityFactor;
	}

	public int getMinimumMemoryJvm() {
		return minimumMemoryJvm;
	}

	public void setMinimumMemoryJvm(int minimumMemoryJvm) {
		this.minimumMemoryJvm = minimumMemoryJvm;
	}
	
	public int getMaximumMemoryJvm() {
		return maximumMemoryJvm;
	}

	public void setMaximumMemoryJvm(int maximumMemoryJvm) {
		this.maximumMemoryJvm = maximumMemoryJvm;
	}
}
