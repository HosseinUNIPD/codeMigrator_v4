package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.CON_SPEC;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.OCTET_STRING;
import iaik.asn1.ObjectID;
import iaik.asn1.SEQUENCE;
import iaik.security.rsa.RSAPublicKey;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.PublicKey;
import java.util.Arrays;

/**
 * 
 * @author Christian Valentin
 * 
 * This class represents an RSA public key object as defined in ISO 7816.
 * 
 *  The RSA public key object is defined as
 *  
 *  CVRSAPublicKey
 *  	RSA Key OID
 *  	[1]PublicModulus
 *  	[2]PublicExponent
 * 
 * Important: Modulus and Exponent are unsigned, this means there are no
 * leading 0x00 bytes in case the MSB is 1.
 * The numbers for exponent and modulus are directly encoded as octet strings, there
 * is no further data type like integer encoded.
 */
public class CVRSAPublicKey extends SEQUENCE {

	/**
	 * Object Tag for public key object
	 */
	private static final int PUBLIC_KEY_TAG = 0x49;
	
	/**
	 * OID for 2048 bit RSA key.
	 */
	private static final ObjectID RSA_2048_PUBLIC_KEY_OID = new ObjectID("1.2.840.113549.1.1.11"); 

	/**
	 * Octet String containing the raw modulus
	 */
	private OCTET_STRING modulus;
	
	/**
	 * Octet String containing the raw public exponent.
	 */
	private OCTET_STRING publicExponent;
	
	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public static final ASN private_type = new ASN(PUBLIC_KEY_TAG,
			"CVRSAPublicKey", ASN.APPLICATION);

	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CVRSAPublicKey(){
		
		super();
		asnType = private_type;
		this.init();
	}
	
	/**
	 * Constructor with a Java.security.PublicKey as parameter.
	 * The values for public exponent and modulus are extracted 
	 * from the parameter. 
	 * Thats why it is essential, that @param pubKey is an RSAPublicKey
	 * implementation. 
	 * @param pubKey
	 * @throws InvalidKeyException In case public key is not of expected type (RSA)
	 */
	public CVRSAPublicKey(PublicKey pubKey) throws InvalidKeyException{
		
		this();
		
		RSAPublicKey rsaPubKey = null;
		if (pubKey instanceof RSAPublicKey) {
		rsaPubKey = (RSAPublicKey)pubKey;
		} else {
			rsaPubKey = new RSAPublicKey(pubKey.getEncoded());
		}
		this.setModulus(rsaPubKey.getModulus());
		this.setPublicExponent(rsaPubKey.getPublicExponent());
	}
	
	/**
	 * Constructor for decoding a DER coded CVRSAPublicKey object.
	 * @param in contains the DER coded CVRSAPublicKey object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CVRSAPublicKey(InputStream in) throws IOException, CodingException{
		
		this();
		
		CVRSAPublicKey tmp = (CVRSAPublicKey)DerCoder.decode(in);
		this.setPublicExponent(tmp.getPublicExponent());
		this.setModulus(tmp.getModulus());
	}
	
	/**
	 * creates an empty structure containing all attributes as empty objects.
	 * this allows an encoding at any time and is needed for decoding issues. 
	 */
	private void init(){
		
		this.addComponent(RSA_2048_PUBLIC_KEY_OID);
		
		this.modulus = new OCTET_STRING();
		this.addComponent(new CON_SPEC(1, this.modulus, true));
		
		this.publicExponent = new OCTET_STRING();
		this.addComponent(new CON_SPEC(2, this.publicExponent, true));
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {
		return new ASN(PUBLIC_KEY_TAG, "CVRSAPublicKey", ASN.APPLICATION);
	}
	
	/**
	 * 
	 * @return BigInteger, the modulus calculated from the raw encoded modulus value.
	 * the used constructor enforces the creation of positive big integers only.
	 */
	public BigInteger getModulus() {
		return new BigInteger(1,(byte[])modulus.getValue());
	}

	/**
	 * sets the raw value of @param mod to the octet string value.
	 * leading 0x00 bytes are removed.
	 * @param mod
	 */
	public void setModulus(BigInteger mod) {
		
		this.modulus = new OCTET_STRING();
		
		byte[] b = mod.toByteArray();
		if(b[0] == 0x00){
			this.modulus.setValue(Arrays.copyOfRange(b, 1, b.length));
		} else {
			this.modulus.setValue(b);
		}
		
		this.setComponent(1, new CON_SPEC(1, this.modulus, true));
	}
	
	/**
	 * the used constructor enforces the creation of positive big integers only.
	 * 
	 * @return BigInteger the public exponent calculated from the raw encoded exponent value.
	 * 
	 */
	public BigInteger getPublicExponent() {
		return new BigInteger(1, (byte[])publicExponent.getValue());
	}

	/**
	 * sets the raw value of @param mod to the octet string value.
	 * leading 0x00 bytes are removed.
	 * @param publicExponent 
	 */
	public void setPublicExponent(BigInteger publicExponent) {
		
		byte[] b = publicExponent.toByteArray();
		if(b[0] == 0x00){
			this.publicExponent.setValue(Arrays.copyOfRange(b, 1, b.length));
		} else {
			this.publicExponent.setValue(b);
		}
		
		this.setComponent(2, new CON_SPEC(2,this.publicExponent, true));
	}

	public static int getPUBLIC_KEY_TAG() {
		return PUBLIC_KEY_TAG;
	}

	/**
	 * 
	 * @return ObjectID the RSA 2040 bit key OID
	 */
	public static ObjectID getRSA_2048_PUBLIC_KEY() {
		return RSA_2048_PUBLIC_KEY_OID;
	}
	
	@Override
	protected void encode(OutputStream arg0) throws IOException {
				
		arg0.write(DerCoder.encode(new CON_SPEC(2,this.publicExponent, true)));
		arg0.write(DerCoder.encode(new CON_SPEC(1,this.modulus, true)));
		arg0.write(DerCoder.encode(RSA_2048_PUBLIC_KEY_OID));
	}

	@Override
	protected void decode(int arg0, InputStream arg1) throws IOException,
			CodingException {
		
		ObjectID oid = (ObjectID)DerCoder.decode(arg1);
		if(!oid.equals(RSA_2048_PUBLIC_KEY_OID)){
			throw new CodingException("Wrong OID. Expected "+RSA_2048_PUBLIC_KEY_OID+" found "+oid);
		}
		
		CON_SPEC mod = (CON_SPEC)DerCoder.decode(arg1);
		
		mod.forceImplicitlyTagged(ASN.OCTET_STRING);
		this.modulus = (OCTET_STRING)mod.getValue();
		
		CON_SPEC exp = (CON_SPEC)DerCoder.decode(arg1);
		exp.forceImplicitlyTagged(ASN.OCTET_STRING);
		
		this.publicExponent = (OCTET_STRING)exp.getValue();
	}
	
	
	/**
	 * 
	 * @return byte[] the DER encoded CVRSA public key object
	 */
	public byte[] getEncoded(){
		return DerCoder.encode(this);
	}
	
	@Override
	public String toString() {
		return String.format("rsaPk[%s::%s]", getModulus().toString(16), getPublicExponent().toString(16));
	}
}
