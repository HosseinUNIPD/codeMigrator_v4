package com.kobil.ssms.kernel.logic.logic.filter.jpa;

import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.ListAttribute;

import com.kobil.ssms.kernel.logic.logic.filter.FilterColumnInfo;

/**
 * JPA implementation for a filter column reference
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class JPAFilterColumnInfo implements FilterColumnInfo {

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + filterType;
		result = prime * result + ((joinAttribute == null) ? 0 : joinAttribute.hashCode());
		result = prime * result + ((jpaAttribute == null) ? 0 : jpaAttribute.hashCode());
		result = prime * result + ((rootJpaAttribute == null) ? 0 : rootJpaAttribute.hashCode());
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
		JPAFilterColumnInfo other = (JPAFilterColumnInfo) obj;
		if (filterType != other.filterType)
			return false;
		if (joinAttribute == null) {
			if (other.joinAttribute != null)
				return false;
		} else if (!joinAttribute.equals(other.joinAttribute))
			return false;
		if (jpaAttribute == null) {
			if (other.jpaAttribute != null)
				return false;
		} else if (!jpaAttribute.equals(other.jpaAttribute))
			return false;
		if (rootJpaAttribute == null) {
			if (other.rootJpaAttribute != null)
				return false;
		} else if (!rootJpaAttribute.equals(other.rootJpaAttribute))
			return false;
		return true;
	}

	
	
	private Attribute<?, ?> jpaAttribute;
	private int filterType;
	private Attribute<?, ?> joinAttribute;
	private Attribute<?, ?> rootJpaAttribute;

	/**
	 * 
	 * @param jpaAttribute
	 * @param filterType
	 */
	public JPAFilterColumnInfo(Attribute<?, ?> jpaAttribute, int filterType) {
		assert jpaAttribute != null : "jpaAttribute == null";
		
		this.jpaAttribute = jpaAttribute;
		this.filterType = filterType;
	}
	
	public JPAFilterColumnInfo(ListAttribute<?, ?> jpaAttribute, int filterType) {
		assert jpaAttribute != null : "jpaAttribute == null";
		
		this.jpaAttribute = jpaAttribute;
		this.filterType = filterType;
	}
	
	public JPAFilterColumnInfo(Attribute<?, ?> jpaAttribute, int filterType, Attribute<?, ?> joinAttribute) {
		assert jpaAttribute != null : "jpaAttribute == null";
		
		this.jpaAttribute = jpaAttribute;
		this.filterType = filterType;
		this.joinAttribute = joinAttribute;
	}

	/**
	 * @param rootJpaAttribute - root JPAAttribute for complex entity field with embedded class
	 * @param embeddedJpaAttribute - embedded JPAAttribute in the rootJpaAttribute
	 * @param filterType - type of embeddedJpaAttribute
	 */
	public JPAFilterColumnInfo(Attribute<?, ?> rootJpaAttribute, Attribute<?, ?> embeddedJpaAttribute, int filterType) {
		assert embeddedJpaAttribute != null : "embeddedJpaAttribute == null";
		
		this.rootJpaAttribute = rootJpaAttribute;
		this.jpaAttribute = embeddedJpaAttribute;
		this.filterType = filterType;
	}

	public JPAFilterColumnInfo(Attribute<?, ?> rootJpaAttribute, Attribute<?, ?> embeddedJpaAttribute, int filterType, Attribute<?, ?> joinAttribute) {
		assert embeddedJpaAttribute != null : "embeddedJpaAttribute == null";
		
		this.rootJpaAttribute = rootJpaAttribute;
		this.jpaAttribute = embeddedJpaAttribute;
		this.filterType = filterType;
		this.joinAttribute = joinAttribute;
	}
	@Override
	public String getId() {
		assert jpaAttribute != null : "jpaAttribute == null";
		
		return JPAFilterHelper.retrieveUnqiueID(jpaAttribute, filterType, joinAttribute);
	}

	@Override
	public int getFilterType() {
		return filterType;
	}

	public Attribute<?, ?> getJPAReference() {
		return jpaAttribute;
	}
	

	public Attribute<?, ?> getJoinReference() {
		return joinAttribute;
	}

	public Attribute<?, ?> getRootJPAReference() {
		return rootJpaAttribute;
	}

	@Override
	public String toString() {
		return "JPAFilterColumnInfo [jpaAttribute=" + jpaAttribute
				+ ", filterType=" + filterType + "]";
	}
	
}
