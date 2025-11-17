package com.kobil.ssms.kernel.logic.logic.settings.config.module;

import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kobil.utils.ValidationUtils;

@XmlType
@XmlRootElement(name = "database")
public class Database implements Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	String type;
	String version;

	public Database() {}
	
	public Database(String type, String version) {
		setType(type);
		setVersion(version);
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
	
	public String toString() {
		return "[type=" + type + "; version=" + version + "]";
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		ValidationUtils.validateNonEmptyString(type, "type must not be null or empty.");
		this.type = type;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((type == null) ? 0 : type.hashCode());
		result = prime * result + ((version == null) ? 0 : version.hashCode());
		return result;
	}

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
		Database other = (Database) obj;
		if (type == null) {
			if (other.type != null) {
				return false;
			}
		} else if (!type.equals(other.type)) {
			return false;
		}
		if (version == null) {
			if (other.version != null) {
				return false;
			}
		} else if (!version.equals(other.version)) {
			return false;
		}
		return true;
	}
}
