package com.kobil.config;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


@XmlType
@XmlRootElement(name = "SsmsNodeConfig")
public class SsmsNodeConfig {
	
	private String internalUrl;

	private SsmsNodeType ssmsNodeType;
	
	public SsmsNodeConfig() {}

	public SsmsNodeConfig(String internalUrl, SsmsNodeType ssmsNodeType) {
		setInternalUrl(internalUrl);
		setSsmsNodeType(ssmsNodeType);
	}

	public String getInternalUrl() {
		return internalUrl;
	}

	public void setInternalUrl(String internalUrl) {
		this.internalUrl = internalUrl;
	}

	public SsmsNodeType getSsmsNodeType() {
		return ssmsNodeType;
	}

	public void setSsmsNodeType(SsmsNodeType ssmsNodeType) {
		this.ssmsNodeType = ssmsNodeType;
	}
}
