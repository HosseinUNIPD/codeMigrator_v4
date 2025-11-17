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
 * This class represents the CertificateAuthorityReference (CAR) Object
 * as described in ISO 7816.
 *
 * @author Christian Valentin, FlexSecure GmbH
 */
public class CertificateAuthorityReference extends ASN1Object{

	/**
	 * Object Tag for CAR
	 */
	private final static int CERTIFICATE_AUTHORITY_REFERENCE = 2;
	
	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public final static ASN private_type = new ASN(CERTIFICATE_AUTHORITY_REFERENCE, "CertificateAuthorityReference",
			ASN.APPLICATION);
	
	/**
	 * registers the new ASN.1 Type, needed for the IAIK Decoder
	 */
	static {
//		ASN.register(private_type, CertificateAuthorityReference.class);
	}
	
	/**
	 * String value of the CAR object
	 */
	private String carValue;
	
	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CertificateAuthorityReference(){
		asnType = private_type;
		this.carValue = "";
	}
	
	/**
	 * Constructor with a parameter which is set as the CAR value
	 * @param val is set as CAR value
	 */
	public CertificateAuthorityReference(String val) {
		this();
		assert(val != null);
		this.setCARValue(val);
	}
	
	/**
	 * Constructor for decoding a DER coded CAR object.
	 * @param in 
	 *         contains the DER coded CAR object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CertificateAuthorityReference(InputStream in) throws IOException, CodingException{
		this();
		CertificateAuthorityReference tmp = (CertificateAuthorityReference)DerCoder.decode(in);
		
		this.setValue(tmp.getCARValue());
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {
		return this.asnType;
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
		carValue = new String(enc);
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	protected void encode(OutputStream os) throws IOException {
		if(this.carValue == null){
			throw new IOException("Structure not ready for encoding, value not set.");
		}
		os.write(this.carValue.getBytes());
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	public Object getValue() {
		return this.carValue;
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	public void setValue(Object value) {
		if(!(value instanceof String)){
			throw new IllegalArgumentException("Parameter must be a string.");
		}
		this.setCARValue((String)value);
	}
	
	/**
	 * sets the object value to @param val
	 * @param String val
	 */
	public void setCARValue(String val){
		this.carValue = val;
	}
	
	/**
	 * 
	 * @return String value of the CAR object
	 */
	public String getCARValue(){
		return this.carValue;
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CAR object
	 */
	public byte[] getEncoded(){
		return DerCoder.encode(this);
	}
	
	/**
	 * to String method
	 */
	public String toString(){
		return "CAR = '" + this.carValue+"'";
	}
}
