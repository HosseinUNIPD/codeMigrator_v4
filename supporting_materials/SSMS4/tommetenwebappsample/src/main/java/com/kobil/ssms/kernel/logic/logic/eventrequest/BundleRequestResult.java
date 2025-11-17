package com.kobil.ssms.kernel.logic.logic.eventrequest;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name ="bundleResult")
public class BundleRequestResult implements EventRequestResult{
	/**
	 * 
	 */
	private static final long serialVersionUID = 6570495360512182959L;
	
	private byte[] bundle;

	public byte[] getBundle() {
		return bundle;
	}

	public void setBundle(byte[] bundle) {
		this.bundle = bundle;
	}
}