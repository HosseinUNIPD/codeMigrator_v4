package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;

import com.kobil.ssms.codec.asn1.CodecHelper;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 * This class represents the CertificateAuthorityReference (CAR) Object
 * as described in ISO 7816.
 *
 */
public class CVSignature extends ASN1Object {

	/**
	 * Object Tag for CVSignature
	 */
	private static final int CV_SIGNATURE_TAG = 0x37; 
	
	/**
	 * bit length of an RSA signature that does not contain any sign bit as MSB 
	 */
	private static final int RSA2048BIT_SIGNATURE_LENGTH = 256;
	
	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public static final ASN private_type = new ASN(CV_SIGNATURE_TAG, "CVSignature",
			ASN.APPLICATION);
	
	/**
	 * byte array value of the CVSignature object, contains the signature value
	 * as unsigned integer (octet strings).
	 */
	private byte[] signatureValue;

	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CVSignature() {
		super();
		asnType = private_type;
		this.signatureValue = new byte[0];
	}
	
	/**
	 * Constructor with a parameter which is set as the CVSignature value
	 * @param byte array val, is set as CVSignature value
	 * @throws CodingException if the value is not a valid formed RSA signature (wrong length etc.)
	 * @throws IllegalArgumentException if the argument is null 
	 */
	public CVSignature(byte[] val) throws CodingException{
		
		this();
		
		if(val == null){
			throw new IllegalArgumentException("Parameter val must not be null.");
		}
		
		this.setSignatureValue(val);
	}
	
	/**
	 * Constructor for decoding a DER coded CVSignature object.
	 * @param in contains the DER coded CVSignature object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CVSignature(InputStream in) throws IOException, CodingException{
		this();
		CVSignature tmp = (CVSignature)DerCoder.decode(in);
		this.setSignatureValue(tmp.getSignatureValue());
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {

		return new ASN(55, "CertificateProfileIdentifier", ASN.APPLICATION);
	}

	@Override
	/*
	* (non-Javadoc)
	* 
	* @see iaik.asn1.ASN1Object
	*/
	protected void decode(int len, InputStream is) throws IOException,
			CodingException {
		
		byte[] bytes = new byte[len];
		DataInputStream dis = new DataInputStream(is);
		dis.readFully(bytes);
		
		this.setSignatureValue(bytes);
	}

	@Override
	protected void encode(OutputStream arg0) throws IOException {
		
		//if the signature is not exactly 256 bit long or has leading zeros as sign pattern
		if(this.signatureValue[0] == 0x00 && this.signatureValue.length > RSA2048BIT_SIGNATURE_LENGTH){
			arg0.write(Arrays.copyOfRange(this.signatureValue, 1, this.signatureValue.length));
		} else {
			arg0.write(this.signatureValue);
		}
	}

	@Override
	public Object getValue() {
		return this.signatureValue;
	}

	@Override
	public void setValue(Object value) {
		
		if(!(value instanceof byte[])){
			throw new IllegalArgumentException("Parameter for setValue must be an instance of byte array.");
		}
		this.signatureValue = (byte[])value;
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CVSignature object
	 */
	public byte[] getEncoded(){
		return DerCoder.encode(this);
	}
	
	/**
	 * 
	 * @return byte[] value of the CVSignature object
	 */
	public byte[] getSignatureValue(){
		return this.signatureValue;
	}
	
	/**
	 * sets the signature value as a raw byte array, the signature has to have the 
	 * exact byte length of the signers key size. In case it is to short, it will be padded
	 * with leading 0x00 bytes until the correct length is reached.
	 * @param byte[] val, the raw signature value without leading 0x00 unsigned pattern
	 * @throws CodingException
	 * @throws IllegalArgumentException if the @param val is null
	 */
	public void setSignatureValue(byte[] val) throws CodingException {
		
		if(val == null){
			throw new IllegalArgumentException("Parameter value must not be null.");
		}
		if(val.length > RSA2048BIT_SIGNATURE_LENGTH){
			throw new CodingException("Signature value to long, expected "+RSA2048BIT_SIGNATURE_LENGTH);
		}
		
		this.signatureValue = Arrays.copyOf(val, val.length);
		
		//if a leading zero padding is needed cause the signature byte length is to small
		if(signatureValue.length < RSA2048BIT_SIGNATURE_LENGTH){
			byte[] padding = new byte[RSA2048BIT_SIGNATURE_LENGTH - signatureValue.length];
			Arrays.fill(padding, (byte)0x00);
			CodecHelper.concatByteArray(this.signatureValue, padding);
		}
	}
	
	/**
	 * sets the raw signature value extracted from @param sig
	 * @param CVSignature sig, CVSignature object containing the raw signature value.
	 * @throws IllegalArgumentException
	 * @throws CodingException
	 */
	public void setSignature(CVSignature sig) throws CodingException{
		this.setSignatureValue(sig.getSignatureValue());
	}
	
	/**
	 * toString method
	 */
	public String toString(){
		
		StringBuilder result = new StringBuilder(20+signatureValue.length*2);
		result.append("CVSignature: ");
		
		for(int i = 0; i < signatureValue.length; i++){
			result = result.append((int)(0xFF & signatureValue[i]));
		}
		
		return result.toString();
	}

}
