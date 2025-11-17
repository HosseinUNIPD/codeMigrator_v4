package com.kobil.ssms.kernel.presentation.b2b;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlAccessType;

/**
 * Container-object, which holds the information of a portal service:<br><br>
 *  
 * portalId = The id of the portal service.<br>
 * sharedSecret = The shared secret of the portal service. Note: The secret is given as empty string, when the operator does not have the permission SSMS_PORTAL_SERVICES_MANAGE.<br>
 * comments = A comment to the portal service.<br>
 */
@XmlType
@XmlRootElement(name = "PortalServiceParam")
@XmlAccessorType(XmlAccessType.FIELD)
public class PortalServiceParam {
	@XmlElement(required=true)
	private String portalId;

	@XmlElement(required=true)
	private String sharedSecret;

	private String comments;

	public PortalServiceParam() {
		
	}

	public PortalServiceParam(String portalId, String sharedSecret, String comments) {
		this.portalId = portalId;
		this.sharedSecret = sharedSecret;
		this.comments = comments;
	}

	public String getPortalId() {
		return portalId;
	}

	public void setPortalId(String portalId) {
		this.portalId = portalId;
	}

	public String getSharedSecret() {
		return sharedSecret;
	}

	public void setSharedSecret(String sharedSecret) {
		this.sharedSecret = sharedSecret;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}
}