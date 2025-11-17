package com.kobil.ssms.kernel.logic.logic.x509;

import java.util.ArrayList;
import java.util.List;

import com.kobil.ssms.kernel.logic.logic.util.StringUtils;

import iaik.asn1.DerCoder;
import iaik.x509.V3Extension;
import iaik.x509.X509ExtensionException;
import iaik.x509.extensions.AuthorityKeyIdentifier;
import iaik.x509.extensions.BasicConstraints;
import iaik.x509.extensions.KeyUsage;
import iaik.x509.extensions.SubjectKeyIdentifier;

/**
 * Class contains methods to receive
 * extension data like name, oid, value(s).
 * Four Extensions (SubjectKeyIdentifier, AuthorityKeyIdentifier, KeyUsage, BasicConstraints) are supported, so their
 * extension value is evaluated.
 * Unsupported extensions will consist of an oid, the name will set to "unknown", their value
 * consists of one pair <Value>,<binary extension value as hex string> 
 * 
 * @author Christian Valentin
 *
 */
public class X509V3ExtensionViewdata {
	
	enum ExtensionOIDs {
		
		EXTENSION_OID_KEYUSAGE("2.5.29.15"),
		EXTENSION_OID_BASICCONSTRAINTS("2.5.29.19"),
		EXTENSION_OID_AUTHORITYKEYIDENTIFIER("2.5.29.35"),
		EXTENSION_OID_SUBJECTKEYIDENTIFIER("2.5.29.14");
		
		private String oidValue;
		
		private ExtensionOIDs(String oid) {
			assert(oid != null);
			this.oidValue = oid;
		}
		
		public String getOIDValue() {
			return this.oidValue;
		}
		
	    public static ExtensionOIDs fromValue(String extensionOIDValue) {
	        for (ExtensionOIDs extensionOID : ExtensionOIDs.values()) {
	            if (extensionOID.getOIDValue().equals(extensionOIDValue)) {
	                return extensionOID;
	            }
	        }
	        return null;
	    }
	}
	
	public static class ExtensionValue{
		private String key;
		private String value;
		
		public ExtensionValue(String _key, String _value){
			this.key = _key;
			this.value = _value;
		}

		public String getKey() {
			return key;
		}

		public String getValue() {
			return value;
		}

	}
	
	private String extensionName;
	
	private String extensionOID;
	
	private boolean criticality;
	
	private List<ExtensionValue> extensionValues;
	
	public X509V3ExtensionViewdata(V3Extension extension) {
		
		if(extension == null) {
			throw new IllegalArgumentException("Argument for extension must not be null");
		}
		
		this.setExtensionCritical(extension.isCritical());
		
		ExtensionOIDs extensionOIDs =  ExtensionOIDs.fromValue(extension.getObjectID().getID());
		
		//If unknown extension
		if(extensionOIDs == null){
			setExtensionName("Extension");
			setExtensionOID(extension.getObjectID().getID());
			setUnknownExtensionValue(extension);
			return;
		}
		
		switch(extensionOIDs) {
		
		case EXTENSION_OID_KEYUSAGE:
			setExtensionName("Key usage");
			setExtensionOID(ExtensionOIDs.EXTENSION_OID_KEYUSAGE.oidValue);
			setKeyUsageValues((KeyUsage)extension);
			break;
		case EXTENSION_OID_AUTHORITYKEYIDENTIFIER:
			setExtensionName("Authority key identifier");
			setExtensionOID(ExtensionOIDs.EXTENSION_OID_AUTHORITYKEYIDENTIFIER.oidValue);
			setAKIEValues((AuthorityKeyIdentifier)extension);
			break;
		case EXTENSION_OID_BASICCONSTRAINTS:
			setExtensionName("Basic constraints");
			setExtensionOID(ExtensionOIDs.EXTENSION_OID_BASICCONSTRAINTS.oidValue);
			setBasicConstraintValues((BasicConstraints)extension);
			break;
		case EXTENSION_OID_SUBJECTKEYIDENTIFIER:
			setExtensionName("Subject key identifier");
			setExtensionOID(ExtensionOIDs.EXTENSION_OID_SUBJECTKEYIDENTIFIER.oidValue);
			setSKIEValues((SubjectKeyIdentifier)extension);
			break;
		default:
			setExtensionName("Extension");
			setExtensionOID(extension.getObjectID().getID());
			setUnknownExtensionValue(extension);
		}
	}

	/**
	 * Checks, which of the 3 optional extension values are set.
	 * In case an optional value is not set, the corresponding key is set with a value of null,
	 * otherwise the corresponding value is set.
	 * In case of the authority serial number the value is transformed into the hex value.
	 * @param akie AuthorityKeyIdentifier extension
	 */
	void setAKIEValues(AuthorityKeyIdentifier akie) {
		
		assert(akie != null);
		
		List<ExtensionValue> akieValues = new ArrayList<ExtensionValue>();

		
		byte[] keyID = akie.getKeyIdentifier();
		String keyIDHexString = null;
		
		if(keyID != null) {
			keyIDHexString = StringUtils.toHex(akie.getKeyIdentifier());
			akieValues.add(new ExtensionValue("keyIdentifier", keyIDHexString));
		}
		
		String issuerDN = null;
		if(akie.getAuthorityCertIssuer() != null) {
			issuerDN = akie.getAuthorityCertIssuer().toString();
			akieValues.add(new ExtensionValue("authorityCertIssuer", issuerDN));
		}
		
		String authoritySerial = null;
		
		if(akie.getAuthorityCertSerialNumber() != null) {
			//using hex here to avoid tooo long decimals, bad for a view
			authoritySerial = akie.getAuthorityCertSerialNumber().toString(16);
			akieValues.add(new ExtensionValue("authorityCertSerialNumber", authoritySerial));
		}
		
		setExtensionsValues(akieValues);
	}
	
	/**
	 * Sets the subject key id as extension value.
	 * @param skie
	 */
	void setSKIEValues(SubjectKeyIdentifier skie) {
		
		assert(skie != null);
		
		byte[] keyID = skie.get();
		String keyIDHexString = null;
		
		List<ExtensionValue> skieValue = new ArrayList<ExtensionValue>();
		
		if(keyID != null) {
			keyIDHexString = StringUtils.toHex(skie.get());
			skieValue.add(new ExtensionValue("keyIdentifier", keyIDHexString));			
		}
		
		this.setExtensionsValues(skieValue);
	}
	
	/**
	 * Sets the basic constraints extension values.
	 * In case an optional value is not set, the corresponding key
	 * will be set with a value of null.
	 * @param bc
	 */
	void setBasicConstraintValues(BasicConstraints bc) {

		assert(bc != null);

		int pathLength = bc.getPathLenConstraint();

		List<ExtensionValue> bcValues = new ArrayList<ExtensionValue>();
		
		if(bc.ca()) {
			bcValues.add(new ExtensionValue("isCA", String.valueOf(bc.ca())));

			switch (bc.getPathLenConstraint()) {
			case -1 :
				bcValues.add(new ExtensionValue("path length", "No limit to the allowed length of the certification path."));
				break;
			default :
				bcValues.add(new ExtensionValue("path length", String.valueOf(pathLength)));
			}
		}
		
		this.setExtensionsValues(bcValues);
	}
	
	/**
	 * Sets the key usage as extension value, transforming the
	 * set bits to strings (names of the flags), comma separated. 
	 * @param skie
	 */
	void setKeyUsageValues(KeyUsage keyUsage) {
		
		assert(keyUsage != null);
		
		boolean setSeparator = false;
		
		StringBuilder usageString = new StringBuilder();
		
		if(keyUsage.isSet(KeyUsage.digitalSignature)) {
			usageString.append("digital signature");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.nonRepudiation)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("non repudiation");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.keyEncipherment)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("key encipherment");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.dataEncipherment)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("data encipherment");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.keyAgreement)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("key agreement");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.keyCertSign)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("key cert sign");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.cRLSign)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("crl sign");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.encipherOnly)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("encipher only");
			setSeparator = true;
		}
		
		if(keyUsage.isSet(KeyUsage.decipherOnly)) {
			if(setSeparator) {
				usageString.append(',');
			}
			usageString.append("decipher only");
		}
		
		List<ExtensionValue> keyUsageValue = new ArrayList<ExtensionValue>();
		keyUsageValue.add(new ExtensionValue("key usage", usageString.toString()));
		setExtensionsValues(keyUsageValue);
	}
	
	void setUnknownExtensionValue(V3Extension unknownExtension) {

		//Since the amount of time to add the real value for no big use
		//we just show the complete extension here
		List<ExtensionValue> unknownExtValue = new ArrayList<ExtensionValue>();
		
		try {
			unknownExtValue.add(new ExtensionValue("value", StringUtils.toHex(DerCoder.encode(unknownExtension.toASN1Object()))));
		} catch (X509ExtensionException e) {
			unknownExtValue.add(new ExtensionValue("value", unknownExtension.toString()));
		}
		
		setExtensionsValues(unknownExtValue);
	}
	
	void setExtensionOID(String oid) {
		assert(oid != null);
		this.extensionOID = oid;
	}
	
	void setExtensionName(String name) {
		assert(name != null);
		this.extensionName = name;
	}
	
	void setExtensionCritical(boolean critical) {
		this.criticality = critical;
	}
	
	void setExtensionsValues(List<ExtensionValue> values) {
		this.extensionValues = values;
	}
	
	public String getExtensionName() {
		return this.extensionName;
	}
	
	public String getExtensionOID() {
		return this.extensionOID;
	}
	
	public boolean isCritical() {
		return this.criticality;
	}
	
	public List<ExtensionValue> getExtensionValues() {
		return this.extensionValues;
	}
}
