package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;

import iaik.pkcs.pkcs12.PKCS12;


/**
 * 
 * @author Simon Kulessa
 */
public class KeySubjectInfo {

	private PKCS12 key;
	private KeyContainerTypes keyType;
	
	private String subjectDN;
	private String country;
	private String org;
	
	public KeySubjectInfo() {
	}

	/** Returns the country.
	 * 
	 * @return		country
	 */
	public String getCountry() {
		return country;
	}

	public PKCS12 getKey() {
		return key;
	}

	public KeyContainerTypes getKeyType() {
		return keyType;
	}

	/** Returns the org.
	 *
	 * @return		org
	 */
	public String getOrg() {
		return org;
	}

	public String getSubjectDN() {
		return subjectDN;
	}

	public void setKey(final PKCS12 key) {
		this.key = key;
	}

	public void setKeyType(KeyContainerTypes keyType) {
		this.keyType = keyType;
	}

	/** Sets and parses the subjectDN.
	  * 
	  * @param subjectDN		subjectDN
	  */
	public void setSubjectDN(final String subjectDN) throws InvalidNameException {

		this.subjectDN = subjectDN;
		LdapName name = new LdapName(this.subjectDN);

		Rdn rdn;
		int size = name.size();
		for (int i = 0; i < size; i++) {

			rdn = name.getRdn(i);
			if (rdn.getType().equals("O")) {
				this.org = rdn.getValue().toString();
			} else if (rdn.getType().equals("C")) {
				this.country = rdn.getValue().toString();
			}
		}

		if (org == null || country == null) {
			throw new InvalidNameException(
					"org(o) and country(c) could not be parsed from the subject dn");
		}
	}

	/** Returns the content of this object as string representation.
	  *
	  * @return [subjectDN <country, org>, key available]
	  */
	public String toString() {
		
		StringBuilder builder = new StringBuilder();
		builder.append("[");
		builder.append(this.subjectDN);
		builder.append(" <c=");
		builder.append(this.country);
		builder.append(", o=");
		builder.append(this.org);
		builder.append(">,");
		builder.append("key ?");
		builder.append(this.key != null);
		builder.append(",");
		builder.append("keyType=");
		builder.append(this.keyType.toString());
		builder.append("]");

		return builder.toString();
	}
}
