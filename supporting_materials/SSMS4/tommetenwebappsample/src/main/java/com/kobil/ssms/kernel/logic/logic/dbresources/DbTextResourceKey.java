package com.kobil.ssms.kernel.logic.logic.dbresources;

import java.io.Serializable;

/**
 * This is the key for the DbTextResource cache. 
 * 
 * @author Roman Trenda
 *
 */
public class DbTextResourceKey implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private final String moduleId;
	private final String language;
	private final String country;
//	private final String variant;
	
	DbTextResourceKey(final String moduleId, final String language, final String country) {
		this.moduleId = moduleId;
		this.language = language;
		this.country = country;
	}
	
	public String getModuleId() {
		return moduleId;
	}
	public String getLanguage() {
		return language;
	}
	public String getCountry() {
		return country;
	}
//	public String getVariant() {
//		return variant;
//	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((country == null) ? 0 : country.hashCode());
		result = prime * result + ((language == null) ? 0 : language.hashCode());
		result = prime * result + ((moduleId == null) ? 0 : moduleId.hashCode());
//		result = prime * result + ((variant == null) ? 0 : variant.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DbTextResourceKey other = (DbTextResourceKey) obj;
		if (country == null) {
			if (other.country != null)
				return false;
		} else if (!country.equals(other.country))
			return false;
		if (language == null) {
			if (other.language != null)
				return false;
		} else if (!language.equals(other.language))
			return false;
		if (moduleId == null) {
			if (other.moduleId != null)
				return false;
		} else if (!moduleId.equals(other.moduleId))
			return false;
//		if (variant == null) {
//			if (other.variant != null)
//				return false;
//		} else if (!variant.equals(other.variant))
//			return false;
		return true;
	}

	@Override
	public String toString() {
		return "DbTextResourceKey [moduleId=" + moduleId + ", language=" + language + ", country=" + country;
	}
	
}
