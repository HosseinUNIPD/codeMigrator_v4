package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import javax.security.auth.x500.X500Principal;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.X500;

/**
 * 
 * @author Simon Kulessa
 * @author DM KOBIL Systems GmbH 2014
 */
public class CertificateInfoObject implements Serializable {

	private static final long serialVersionUID = 4458797217094577897L;

	private BigInteger certSN;
    private X500Principal issuerDN;
    private X500Principal subjectDN;
    private Date notBefore;
    private Date notAfter;
    private CertificateProfiles profile;
    private CertificateStates state;
    private boolean blocked;
    private String name;
    private String email;
    private Integer roleId;
    private KernelRole role;
    private Date lastUsed;
	private short failedLogins;

    public BigInteger getCertSN() {
        return certSN;
    }

    public String getSubjectCN() {
        try {
            LdapName dn = new LdapName(subjectDN.getName());

            for (Rdn rdn : dn.getRdns()) {
                if ("CN".equals(rdn.getType())) {
                    return rdn.getValue().toString();
                }
            }
        } catch (InvalidNameException e) {
            // SHOULD NOT happen
        }
        return null;
    }

    public String getNormalizedCertSN() {
        return certSN.toString(16);
    }

    public String getEmail() {
        return email;
    }

    public X500Principal getIssuerDN() {
        return issuerDN;
    }

    public String getNormalizedIssuerDN() {
        if (this.issuerDN != null) {
            return issuerDN.getName(X500.DN_STRING_FORMAT);
        }
        return "";
    }

    public String getNormalizedSubjectDN() {
        if (this.subjectDN != null) {
            return subjectDN.getName(X500.DN_STRING_FORMAT);
        }
        return "";
    }

    public Date getNotAfter() {
        return notAfter;
    }

    public String getNotAfterAsString() {
        return notAfter.toString();
    }

    public Date getNotBefore() {
        return notBefore;
    }

    public String getNotBeforeAsString() {
        return notBefore.toString();
    }

    public CertificateProfiles getProfile() {
        return profile;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public CertificateStates getState() {
        return state;
    }
    
    
    /**
     * Returns the state of a certificate as a key for SSMSMessages.properties. If a certificate is blocked the normal
     *  state is overwritten.
     * 
     * @return SSMSMessages.properties/"cert.state."
     */
    public String getStateWithBlocked() {
    	if (blocked) {    		
    		return "cert.state.blocked";
    	} else {
    		return state.getKey();
    	}
    }    
    
    public boolean isBlocked() {
        return blocked;
    }    

    public X500Principal getSubjectDN() {
        return subjectDN;
    }

    public String getName() {
        return name;
    }

    public void setCertSN(final BigInteger certSN) {
        this.certSN = certSN;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setIssuerDN(final X500Principal issuerDN) {
        this.issuerDN = issuerDN;
    }

    public void setNotAfter(final Date notAfter) {
        this.notAfter = notAfter;
    }

    public void setNotBefore(final Date notBefore) {
        this.notBefore = notBefore;
    }

    public void setProfile(final CertificateProfiles profile) {
        this.profile = profile;
    }

    public void setRoleId(final Integer roleId) {
        this.roleId = roleId;
    }

    public void setState(final CertificateStates state) {
        this.state = state;
    }
    
    public void setBlocked(final boolean blocked) {
        this.blocked = blocked;
    }    

    public void setSubjectDN(final X500Principal subjectDN) {
        this.subjectDN = subjectDN;
    }

    public void setName(final String uid) {
        this.name = uid;
    }

    /**
	 * @return the role
	 */
	public KernelRole getRole() {
		return role;
	}

	/**
	 * @param role the role to set
	 */
	public void setRole(KernelRole role) {
		this.role = role;
	}
	
	public void setLastUsed(Date lastUsed) {
		this.lastUsed = lastUsed;
	}
	
	public Date getLastUsed() {
		return lastUsed;
	}

	public short getFailedLogins() {
		return failedLogins;
	}

	public void setFailedLogins(short failedLogins) {
		this.failedLogins = failedLogins;
	}

	public String toString() {

        StringBuilder builder = new StringBuilder();
        builder.append("[");

        if (certSN != null) {
            builder.append("certSN=" + certSN.toString());
            builder.append(",");
        }

        if (issuerDN != null) {
            builder.append("issuerDN=" + getNormalizedIssuerDN());
            builder.append(",");
        }
        if (subjectDN != null) {
            builder.append("subjectDN=" + getNormalizedSubjectDN());
            builder.append(",");
        }

        builder.append("notAfter=" + notAfter);
        builder.append(",");
        builder.append("notBefore=" + notBefore);
        builder.append(",");

        if (profile != null) {

            builder.append("profile=" + profile);
            builder.append(",");
        }

        builder.append("state=" + state);
        builder.append(",");
        builder.append("blocked=" + blocked);
        builder.append(",");        
        builder.append("uid=" + name);
        builder.append(",");
        builder.append("email=" + email);
        builder.append(",");
        builder.append("role=" + roleId);
		builder.append(",");
		builder.append("lastUsed=" + lastUsed);
		builder.append(",");
		builder.append("failedLogins=" + failedLogins);
        builder.append("]");

        return builder.toString();
    }

    public boolean isValid() {
        return (this.blocked == false
                && this.notAfter.compareTo(new Date()) > 0 && this.notBefore
                .compareTo(new Date()) < 0);
    }
}
