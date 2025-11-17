package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * The persistent class for the kernel_versions database table.
 * 
 */
@Entity
@Table(name="kernel_versions")
public class KernelVersion implements Serializable {
	private static final long serialVersionUID = 1L;

	private String key;


	private String version;

    public KernelVersion() {
    }
	@Id
	@Column(name="ks_key")
	public String getKey() {
		return this.key;
	}

	public void setKey(String key) {
		this.key = key;
	}
	
	@Column(name="ks_version")
	public String getVersion() {
		return this.version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelVersion [")
		.append("key=").append(key != null ? key:"<null>").append(", ")
		.append("version=").append(version != null ? version:"<null>").append("]");
		return sb.toString();
	}
}