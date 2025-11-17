package com.kobil.ssms.kernel.presentation.b2b;

import java.util.Date;

import com.kobil.ssms.kernel.logic.property.MiniPropertyOwner;

/**
 * This class encapsulates the elements to be used to handle actions on properties.
 *<br><br><b>MiniPropertyOwner owner</b> Owner of the property (OWNER_USER or OWNER_GROUP)
 *<br><b>String id</b> username in case of OWNER_USER or groupName for OWNER_GROUP
 *<br><b>String key</b> name of the property
 *<br><b>Date expiresOn</b> can be null; otherwise the date, when this property expires
 *<br><b>int flags</b> defines feature flags of the property. Value must be a decimal integer.
	 * <li>bit mask --- description
	 * <li>0000 0000 0001 --- reserved
	 * <li>0000 0000 0010 --- if set value is saved encrypted in database; if not set, value is saved in clear text
	 * <li>0000 0000 0100 --- if set the property's value will not be displayed in the SSMS admin GUI; if not set, the value will be displayed in the SSMS admin GUI 
	 * <li>0000 0000 1000 --- (relevant only for properties of ASM devices) if set, the value of this property must be unique to all devices belonging to same user.
	 * <li>0000 0001 0000 --- reserved
	 * <li>0000 0010 0000 --- if set, SOAP methods can only read this property.
	 * <li>0000 1100 0000 --- these 2 bits regulate access control
	 * <ul>0x11 only SSMS and SDK may access this property
	 * <br>0x10 only SOAP, SSMS and SDK may access this property
	 * <br>0x01 only SSMS, SDK and App may access this property
	 * <br>0x00 (all) SOAP, SSMS, SDK and App may access this property</ul>
	 * <li>0011 0000 0000 --- these 2 bits regulate how/whether the property is propagated
	 * <ul>0x11 SSMS will propagate this property to the SDK (SYNCHRONIZE_FROM_SSMS)
	 * <br>0x10 SDK keeps a local copy AND propagates the property to SSMS (SYNCHRONIZE_FROM_SDK)
	 * <br>0x01 SDK stores this property locally and never sends it to SSMS (SDK_CACHE_ONLY)
	 * <br>0x00 The property will not be stored in the app(NO_CACHING)</ul>
     * <li>other bits: reserved
     * <br>Example: flags=902 (0011 1000 0110) means: property shall be stored encrypted, its value not displayed in SSMS GUI, propagated to SDK and be accessible by SOAP/SSMS/SDK 
 *<br><b>short type</b> defines the type of the data of the binaryValue:
	 * <li> 0: byte array <code>byte[]</code> - binary value
	 * <li> 1: integer <code>byte[4]</code> - The format is in big endian.
	 * For example if the value is 0x0138A4 then: byte 0 = 0, byte 1 = 01, byte 2 = 38 and byte 3 = A4.
	 * <li> 2: boolean <code>byte[1]</code> - byte = 0 means <code>false</code>; byte = 1 means <code>true</code>;  
	 * <li> 3: String <code>byte[]</code> - UTF Unicode encoding String
	 * <li> 4: Date <code>byte[]</code> - The date has the following format: YYYY-MM-DD HH:MM:SS (2001-07-04 12:08:56)<br>
	 * The date and time are always in Time-Zone GTM. The time is optional.
 *<br><b>byte[] binaryValue</b> value of the property, see type
 *<br><b>String reportingDetails</b> (field is not used)
 *
 * @author Joachim Frank
 */
public class KrnProperty {
	
	/**
	 * Owner of the property: OWNER_USER or OWNER_GROUP
	 */
	private MiniPropertyOwner owner;

	private String id;

	private String key;

	private Date expiresOn;
	
	private int flags;

	private short type;

	private byte[] binaryValue;

	private String reportingDetails;

	public KrnProperty() {
	}

	
	public MiniPropertyOwner getOwner() {
		return owner;
	}

	public void setOwner(MiniPropertyOwner owner) {
		this.owner = owner;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public Date getExpiresOn() {
		return expiresOn;
	}

	public void setExpiresOn(Date expiresOn) {
		this.expiresOn = expiresOn;
	}

	public int getFlags() {
		return flags;
	}

	public void setFlags(int flags) {
		this.flags = flags;
	}

	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	public byte[] getBinaryValue() {
		return binaryValue;
	}

	public void setBinaryValue(byte[] binaryValue) {
		this.binaryValue = binaryValue;
	}

	public String getReportingDetails() {
		return reportingDetails;
	}

	public void setReportingDetails(String reportingDetails) {
		this.reportingDetails = reportingDetails;
	}

	
	public KrnProperty(MiniPropertyOwner owner, String id, String key, Date expiresOn, int flags, short type,
			byte[] binaryValue, String reportingDetails) {
		this.owner = owner;
		this.id = id;
		this.key = key;
		this.expiresOn = expiresOn;
		this.flags = flags;
		this.type = type;
		this.binaryValue = binaryValue;
		this.reportingDetails = reportingDetails;
	}


	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(100);

		sb.append("KrnProperty [owner=").append(owner).append(", id=").append(id).append(", key=").append(key)
				.append(", expiresOn=").append(expiresOn).append(", flags=").append(flags).append(", type=")
				.append(type).append("]");

		return sb.toString();
	}

}