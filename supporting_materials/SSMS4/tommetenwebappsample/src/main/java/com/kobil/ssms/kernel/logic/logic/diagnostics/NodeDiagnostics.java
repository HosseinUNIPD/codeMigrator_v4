package com.kobil.ssms.kernel.logic.logic.diagnostics;

import java.io.Serializable;
import java.util.List;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * 
 * @author Roman Trenda
 *
 */
//@XmlType(propOrder = { "nodeId", "nodeType", "online", "state", "internalUrl", "externalUrl", "databaseDiagnostics",
//		"systemProperties", "moduleDiagnostics" })
@XmlRootElement(name = "nodeDiagnostics")
public class NodeDiagnostics implements Serializable {

	private static final long serialVersionUID = 1L;

	private String nodeId;
	private String nodeType;
	private String internalUrl;
	private String externalUrl;
	private boolean online;
	private String state;

	private DatabaseDiagnostics databaseDiagnostics;

    private List<ModuleDiagnostics> moduleDiagnostics;

	/**
	 * @return the nodeId
	 */
	public String getNodeId() {
		return nodeId;
	}

	/**
	 * @param nodeId the nodeId to set
	 */
	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}

	/**
	 * @return the moduleDiagnostics	 */
	@XmlElementWrapper(name = "installedModules")
	@XmlElement(name = "module")
	public List<ModuleDiagnostics> getModuleDiagnostics() {
		return moduleDiagnostics;
	}

	/**
	 * @param moduleDiagnostics the moduleDiagnostics to set
	 */
	public void setModuleDiagnostics(List<ModuleDiagnostics> moduleDiagnostics) {
		this.moduleDiagnostics = moduleDiagnostics;
	}

	/**
	 * @return the nodeType
	 */
	public String getNodeType() {
		return nodeType;
	}

	/**
	 * @param nodeType the nodeType to set
	 */
	public void setNodeType(String nodeType) {
		this.nodeType = nodeType;
	}

	/**
	 * @return the databaseDiagnostics
	 */
	public DatabaseDiagnostics getDatabaseDiagnostics() {
		return databaseDiagnostics;
	}

	/**
	 * @param databaseDiagnostics the databaseDiagnostics to set
	 */
	public void setDatabaseDiagnostics(DatabaseDiagnostics databaseDiagnostics) {
		this.databaseDiagnostics = databaseDiagnostics;
	}

	
	/**
	 * @return the internalUrl
	 */
	public String getInternalUrl() {
		return internalUrl;
	}

	/**
	 * @param internalUrl the internalUrl to set
	 */
	public void setInternalUrl(String internalUrl) {
		this.internalUrl = internalUrl;
	}

	/**
	 * @return the externalUrl
	 */
	public String getExternalUrl() {
		return externalUrl;
	}

	/**
	 * @param externalUrl the externalUrl to set
	 */
	public void setExternalUrl(String externalUrl) {
		this.externalUrl = externalUrl;
	}

	/**
	 * @return the online
	 */
	public boolean isOnline() {
		return online;
	}

	/**
	 * @param online the online to set
	 */
	public void setOnline(boolean online) {
		this.online = online;
	}

	/**
	 * @return the state
	 */
	public String getState() {
		return state;
	}

	/**
	 * @param state the state to set
	 */
	public void setState(String state) {
		this.state = state;
	}
}
