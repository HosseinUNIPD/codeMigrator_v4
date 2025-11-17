package com.kobil.ssms.kernel.logic.logic.filter;

import java.io.Serializable;

public class FilterItem implements Serializable {

	private static final long serialVersionUID = -3535638809607042049L;
	private String label;
	private String value;

	public FilterItem(String value, String label) {
		this.value = value;
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
