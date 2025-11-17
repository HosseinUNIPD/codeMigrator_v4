package com.kobil.ssms.kernel.logic.logic.settings.config.module;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kobil.utils.ValidationUtils;

/**
 * 
 * @author Joachim Frank
 *
 */
@XmlType
@XmlRootElement(name = "moduleManifest")
public class ModuleManifest implements Serializable {

	private static final long serialVersionUID = 1L;

	private int fileFormatVersion = 0;
	private String svnVersion;
	private String moduleId;
	private String name;
	private String version;
	private String description;
	private List<Migration> migration = new ArrayList<Migration>();
	private List<Module> dependencies = new ArrayList<Module>();
	private List<Module> incompatibilities = new ArrayList<Module>();
	@XmlElement(name = "database")
	private List<Database> listDatabases = new ArrayList<Database>();

	public ModuleManifest() {
	}
	
	public ModuleManifest(ModuleManifest org) {
		setModuleId(org.getModuleId());
		setName(org.getName());
		setVersion(org.getVersion());
		setDescription(org.getDescription());
		setMigration(org.getMigration());
		setDependencies(org.getDependencies());
		setIncompatibilities(org.getIncompatibilities());
		setDatabase(org.getDatabases());
	}

	public ModuleManifest(String moduleId, String name, String version, String description, List<Migration> migration,
			List<Module> dependencies, List<Module> incompatibilities, List<Database> listDatabases) {
		setModuleId(moduleId);
		setName(name);
		setVersion(version);
		setDescription(description);
		setMigration(migration);
		setDependencies(dependencies);
		setIncompatibilities(incompatibilities);
		setDatabase(listDatabases);
	}
	
	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		ValidationUtils.validateNonEmptyString(version, "version must not be null or empty.");
		this.version = version;
	}

	public List<Module> getDependencies() {
		return dependencies;
	}

	public void setDependencies(List<Module> dependencies) {
		ValidationUtils.validateNotNull(dependencies, "dependencies must not be null");
		this.dependencies = dependencies;
	}

	public List<Module> getIncompatibilities() {
		return incompatibilities;
	}

	public void setIncompatibilities(List<Module> incompatiblilities) {
		ValidationUtils.validateNotNull(incompatiblilities, "incompatiblilities must not be null");
		this.incompatibilities = incompatiblilities;
	}
	
	public List<Migration> getMigration() {
		return migration;
	}

	public void setMigration(List<Migration> migration) {
		ValidationUtils.validateNotNull(migration, "migration must not be null");
		this.migration = migration;
	}

	public String getModuleId() {
		return moduleId;
	}

	public void setModuleId(String moduleId) {
		ValidationUtils.validateNonEmptyString(moduleId, "moduleId must not be null or empty.");
		this.moduleId = moduleId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<Database> getDatabases() {
		return listDatabases;
	}

	public void setDatabase(List<Database> listDatabases) {
		ValidationUtils.validateNotNull(listDatabases, "listDatabases must not be null");
		this.listDatabases = listDatabases;
	}

	public int getFileFormatVersion() {
		return fileFormatVersion;
	}

	public void setFileFormatVersion(int fileFormatVersion) {
		this.fileFormatVersion = fileFormatVersion;
	}

	public String getSvnVersion() {
		return svnVersion;
	}

	public void setSvnVersion(String svnVersion) {
		this.svnVersion = svnVersion;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("[fileFormatVersion=").append(fileFormatVersion).append(", svnVersion=")
				.append(svnVersion).append(", moduleId=").append(moduleId).append(", name=").append(name)
				.append(", version=").append(version).append("]");
		return builder.toString();
	}

}
