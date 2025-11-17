package com.kobil.ssms.kernel.logic.logic.filter;

public enum LogicalOperators {	
    /**
     * The AND logical connector.
     */
	AND("dialog.advancedSearch.radio.and"),
	
    /**
     * The OR logical connector.
     */
	OR("dialog.advancedSearch.radio.or");
	
	private String key;
	
	private LogicalOperators(final String key) {
		this.key = key;
	}

	public String getKey() {
		return this.key;
	}
	
}
