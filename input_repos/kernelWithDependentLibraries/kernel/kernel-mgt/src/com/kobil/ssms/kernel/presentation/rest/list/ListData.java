package com.kobil.ssms.kernel.presentation.rest.list;

import java.util.Map;

import javax.xml.bind.annotation.XmlRootElement;

import io.swagger.annotations.ApiModelProperty;

/**
 * 
 * @author Tarana Desai
 *
 */
@XmlRootElement
public class ListData {
	
	private String type;
	
	private String category;

	private Map<String, String> attributes;

	/**
	 * Sets type of List
	 * @param type - type of List
	 */
	public void setType(String type) {
		this.type = type;
	}
	
	/**
	 * Gets type of List
	 * @return type of List
	 */
	@ApiModelProperty(example= "static", required = true)
	public String getType() {
		return type;
	}

	/**
	 * Gets category of List
	 * @return category of List
	 */
	@ApiModelProperty(example = "'contact', 'chat' or 'broadcast'", required = true)
	public String getCategory() {
		return category;
	}

	/**
	 * Sets category of List
	 * @param category - category of List
	 */
	public void setCategory(String category) {
		this.category = category;
	}

	/**
	 * Gets attributes of List
	 * 
	 * @return attributes of List
	 */
	@ApiModelProperty(required = true)
	public Map<String, String> getAttributes() {
		return attributes;
	}

	/**
	 * Sets attributes of List
	 * 
	 * @param attributes - attributes of List
	 */
	public void setAttributes(Map<String, String> attributes) {
		this.attributes = attributes;
	}
}
