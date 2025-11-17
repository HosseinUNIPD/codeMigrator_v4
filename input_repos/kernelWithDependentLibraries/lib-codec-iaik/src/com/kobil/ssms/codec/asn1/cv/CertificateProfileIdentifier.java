package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 * This class represents the CertificateProfileIdentifier (CPI) Object
 * as described in ISO 7816.
 *
 */
public class CertificateProfileIdentifier extends ASN1Object {

	/**
	 * Object Tag for CPI
	 */
	public static int CPI_TAG = 0x29;
	
	/**
	 * default value for the CPI. 
	 */
	public static final int DEFAULT_CPI = 0;
	
	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public final static ASN private_type = new ASN(0x29, "CertificateProfileIdentifier",
			ASN.APPLICATION);

	/**
	 * registers the new ASN.1 Type, needed for the IAIK Decoder
	 */
	static {
//		ASN.register(private_type, CertificateProfileIdentifier.class);
	}
	
	/**
	 * Integer value of the CPI object
	 */
	private byte cpiValue = -1;

	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CertificateProfileIdentifier() {
		asnType = private_type;
	}

	/**
	 * Constructor with a parameter which is set as the CPI value
	 * @param val is set as CPI value
	 */
	public CertificateProfileIdentifier(byte cpi){
		this();
		this.setCPIValue(cpi);
	}


	/**
	 * Constructor for decoding a DER coded CPI object.
	 * @param in contains the DER coded CPI object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CertificateProfileIdentifier(InputStream in) throws IOException, CodingException{
		this();
		CertificateProfileIdentifier tmp = (CertificateProfileIdentifier)DerCoder.decode(in);
		this.setValue(tmp.getCPIValue());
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
	protected void decode(int inLength, InputStream arg1) throws IOException,
			CodingException {
		
		cpiValue = (byte)arg1.read();
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	public Object getValue() {
		return cpiValue;
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	public void setValue(Object arg0) {

		if(!(arg0 instanceof Byte)){
			throw new IllegalArgumentException("Parameter must be a byte value.");
		}
		
		this.setCPIValue(((Byte)arg0).byteValue());
	}
	
	/**
	 * sets the object value to @param val
	 * @param val
	 */
	public void setCPIValue(byte cpi){
		this.cpiValue = cpi;
	}
	
	/**
	 * 
	 * @return byte value of the CPI object
	 */
	public byte getCPIValue(){
		return (byte) this.cpiValue;
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	protected void encode(OutputStream arg0) throws IOException {
		arg0.write(cpiValue);
		
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CPI object
	 */
	public byte[] getEncoded(){
		
		return DerCoder.encode(this);
	}
	
	/**
	 * to String method
	 */
	public String toString() {
		return "CPI = "+this.cpiValue;
	}
}
