package com.kobil.ssms.kernel.presentation.b2b;

import java.util.Date;

import javax.xml.bind.annotation.XmlElement;

import org.w3c.dom.Element;

import com.kobil.ssms.kernel.logic.property.MiniPropertyOwner;

/**This class encapsulates the elements to be used to get properties.
 *<br><br><b>MiniPropertyOwner owner</b> Owner of the property (OWNER_USER or OWNER_GROUP)
 *<br><b>String id</b> username in case of OWNER_USER or groupName for OWNER_GROUP
 *<br><b>String key</b> name of the property (optional for method getProperties)
 *<br><b>Date expiresOn</b> can be null; otherwise the date, when this property expires (field is ignored in SSMS-2.8)
 *
 * @author Joachim Frank
 */
public class PropertyParam {
	private MiniPropertyOwner owner;

	private Object id;

	private String key;

	private Date expiresOn;

	public PropertyParam() {

	}

	/**
	 * Sets the data property parameter data.
	 * 
	 * @param owner			An {@link MiniPropertyOwner} defines which SSMS object holds this property.
	 * @param id			in case of {@link MiniPropertyOwner#OWNER_USER} and {@link MiniPropertyOwner#OWNER_GROUP} it is a {@link String},
	 * that is equal to the name of the user or group
	 * @param key			name of the property
	 * @param expiresOn		is the expiration date of a property; can be null
	 */
	public PropertyParam(MiniPropertyOwner owner, Object id, String key, Date expiresOn) {
		this.owner = owner;
		this.id = id;
		this.key = key;
		this.expiresOn = expiresOn;
	}

	/**
	 * @return An {@link MiniPropertyOwner} which defines which SSMS object holds this property.
	 */
	@XmlElement(required = true)
	public MiniPropertyOwner getOwner() {
		return owner;
	}

	/**
	 * @return an {@link Object}:
	 * in case of {@link MiniPropertyOwner#OWNER_USER} and {@link MiniPropertyOwner#OWNER_GROUP} it is a {@link String},
	 * that is equal to the name of the user or group
	 */
	@XmlElement(required = true)
	public Object getId() {
		try {
			return ((Element) id).getFirstChild().getNodeValue();
		} catch (Exception ex) {
			return id;
		}
	}

	/**
	 * @return name of the property
	 */
	@XmlElement(required = true)
	public String getKey() {
		return key;
	}

	/**
	 * @return the (optional) expiration date of the property.
	 */
	public Date getExpiresOn() {
		return expiresOn;
	}

	public void setOwner(MiniPropertyOwner owner) {
		this.owner = owner;
	}

	public void setId(Object id) {
		this.id = id;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public void setExpiresOn(Date expiresOn) {
		this.expiresOn = expiresOn;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(200);

		String id;
		if (getId() == null) {
			id = "null";
		} else if (getId() instanceof String) {
			id = (String) getId();
		} else if (getId() instanceof Element) {
			if (((Element) getId()).getFirstChild() == null) {
				id = "empty";
			} else {
				id = ((Element) getId()).getFirstChild().getNodeValue();
			}
		} else {
			id = "unknown type";
		}

		sb.append("PropertyParam [owner=").append(getOwner()).append(", id=").append(id).append(", key=")
				.append(getKey()).append(", expiresOn=").append(getExpiresOn()).append("]");

		return sb.toString();
	}
}
