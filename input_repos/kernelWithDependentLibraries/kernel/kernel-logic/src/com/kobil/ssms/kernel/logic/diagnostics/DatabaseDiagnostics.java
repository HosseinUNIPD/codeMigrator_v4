package com.kobil.ssms.kernel.logic.diagnostics;

import java.io.Serializable;
import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * 
 * @author Roman Trenda
 *
 */
@XmlType (propOrder = {"databaseType", "schemaVersions" })
@XmlRootElement (name ="databaseDiagnostics")
public class DatabaseDiagnostics implements Serializable{
	
	private static final long serialVersionUID = 1L;

	private String databaseType;
	private List<SchemaVersion> schemaVersions;
	
	/**
	 * @return the databaseType
	 */
	public String getDatabaseType() {
		return databaseType;
	}
	
	/**
	 * @param databaseType the databaseType to set
	 */
	public void setDatabaseType(String databaseType) {
		this.databaseType = databaseType;
	}
	
	/**
	 * @return the schemaVersions
	 */
	@XmlElementWrapper (name = "schemaVersions")
	@XmlElement (name = "schemaVersion")
	public List<SchemaVersion> getSchemaVersions() {
		return schemaVersions;
	}

	/**
	 * @param schemaVersions the schemaVersions to set
	 */
	public void setSchemaVersions(List<SchemaVersion> schemaVersions) {
		this.schemaVersions = schemaVersions;
	}
	
}
