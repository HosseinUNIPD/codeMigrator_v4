package com.kobil.ssms.kernel.logic.logic.filter.jpa;

public class JPASortingColumnInfo extends JPAFilterColumnInfo {
	
	private boolean ascending = false; 


	public JPASortingColumnInfo(JPAFilterColumnInfo jpaFilterColumnInfo, boolean ascending) {
		super(jpaFilterColumnInfo.getRootJPAReference(), jpaFilterColumnInfo.getJPAReference(), jpaFilterColumnInfo.getFilterType(), jpaFilterColumnInfo.getJoinReference());
		this.ascending = ascending;
	}
	
	
	public boolean isAscending() {
		return ascending;
	}

	public void setAscending(boolean ascending) {
		this.ascending = ascending;
	}

}
