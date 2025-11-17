package com.kobil.ssms.kernel.logic.syncservice.list.dto;

import java.util.Map;

/**
 * 
 * @author Tarana Desai
 *
 */
public class ListData {
	
	private String type;
	
	private String category;
	
	private Map<String, String> attributes;

	public void setType(String type) {
		this.type = type;
	}
	
	public String getType() {
		return type;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public Map<String, String> getAttributes() {
		return attributes;
	}

	public void setAttributes(Map<String, String> attributes) {
		this.attributes = attributes;
	}
	
}
