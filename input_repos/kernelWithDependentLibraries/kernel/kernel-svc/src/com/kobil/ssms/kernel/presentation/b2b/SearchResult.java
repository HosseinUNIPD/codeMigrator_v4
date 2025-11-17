package com.kobil.ssms.kernel.presentation.b2b;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;

import com.kobil.ssms.kernel.presentation.b2b.PropertySearchResultcode.PropertySearchResultCode;


/**
 * Provides a result code and a list of users, who own a matching property.
 * <br><b>List<String> kernelUserList</b> All kernel users, which own matching properties.
 * <br><b>PropertySearchResultCode resultcode</b>Resultcode is used to explain the search result.
 */
public class SearchResult {

	/**
	 * All kernel users, which own matching properties.
	 */
	private List<String> list;

	/**
	 * Result code is used to explain the search User property result.
	 */

	private PropertySearchResultCode resultcode;

	@XmlElement(name = "kernelUserList")
	public List<String> getList() {
		return list;
	}

	public void setList(List<String> resultList) {
		this.list = resultList;
	}

	public PropertySearchResultCode getResultcode() {
		return resultcode;
	}

	public void setResultcode(PropertySearchResultCode resultcode) {
		this.resultcode = resultcode;
	}

}
