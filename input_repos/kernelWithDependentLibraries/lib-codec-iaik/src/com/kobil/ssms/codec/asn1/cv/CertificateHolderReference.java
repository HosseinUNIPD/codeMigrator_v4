package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 * This class represents the CertificateHolderReference (CHR) Object
 * as described in ISO 7816.
 *
 */
public class CertificateHolderReference extends ASN1Object {

	/**
	 * Object Tag for CHR
	 */
	private final static int CERTIFICATE_HOLDER_REFERENCE_TAG = 32;

	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public final static ASN private_type = new ASN(CERTIFICATE_HOLDER_REFERENCE_TAG,
			"CertificateHolderReference", ASN.APPLICATION);

	/**
	 * registers the new ASN.1 Type, needed for the IAIK Decoder
	 */
	static {
//		ASN.register(private_type, CertificateHolderReference.class);
	}

	/**
	 * String value of the CHR object
	 */
	private String chrValue;

	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CertificateHolderReference() {
		asnType = private_type;
		this.chrValue = "";
	}
	
	/**
	 * Constructor with a parameter which is set as the CHR value
	 * @param val  is set as CHR value
	 */
	public CertificateHolderReference(String val){
		this();
		this.setCHRValue(val);
	}
	
	/**
	 * Constructor for decoding a DER coded CHR object.
	 * @param in contains the DER coded CHR object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CertificateHolderReference(InputStream in) throws IOException, CodingException{
		this();
		
		CertificateHolderReference tmp = (CertificateHolderReference)DerCoder.decode(in);
		
		this.setValue(tmp.getValue());
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	protected void decode(int len, InputStream is) throws IOException,
			CodingException {
		
		byte[] enc = new byte[len];

		DataInputStream dis = null;
		dis = new DataInputStream(is);
		dis.readFully(enc);
		
		this.chrValue = new String(enc);
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	protected void encode(OutputStream os) throws IOException {
		if (this.chrValue == null) {
			throw new IOException(
					"Structure not ready for encoding, value not set.");
		}
		os.write(this.chrValue.getBytes());
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	public Object getValue() {
		return this.getCHRValue();
	}

	@Override
	public void setValue(Object value) {
		if (!(value instanceof String)) {
			throw new IllegalArgumentException("Parameter must be a string.");
		}
		this.setCHRValue((String) value);
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {
		return this.asnType;
	}
	
	/**
	 * sets the object value to @param val
	 * @param val
	 */
	public void setCHRValue(String val){
		this.chrValue = val;
	}
	
	/**
	 * 
	 * @return String value of the CHR object
	 */
	public String getCHRValue(){
		return this.chrValue;
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CHR object
	 */
	public byte[] getEncoded(){
		return DerCoder.encode(this);
	}

	/**
	 * to String method
	 */
	public String toString(){
		
		return "CHR = "+"'"+this.chrValue+"'";
	}
}
