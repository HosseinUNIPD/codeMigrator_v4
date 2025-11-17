package com.kobil.ssms.kernel.logic.logic.diagnostics;

import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * 
 * @author Roman Trenda
 *
 */
@XmlType (propOrder = {"schema", "version" })
@XmlRootElement (name ="schemaVersion")
public class SchemaVersion implements Serializable{
	
	private static final long serialVersionUID = 1L;

	private String schema;
	private String version;
	
	/**
	 * @return the schema
	 */
	public String getSchema() {
		return schema;
	}
	
	/**
	 * @param schema the schema to set
	 */
	public void setSchema(String schema) {
		this.schema = schema;
	}

	/**
	 * @return the version
	 */
	public String getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(String version) {
		this.version = version;
	}
}
