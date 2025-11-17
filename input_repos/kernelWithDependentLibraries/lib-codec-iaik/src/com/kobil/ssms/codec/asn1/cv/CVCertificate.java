package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.SEQUENCE;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 
 * @author Christian Valentin
 * 
 * This class represents CVCertificates as described in ISO 7816.
 * 
 * The CVCertificate object contains
 * 
 * 	CVCertificate
 * 		CVCertificateBody
 * 		CVSignature
 *
 */
public class CVCertificate extends SEQUENCE {

	/**
	 * the CVCertificate body object, represents the TBS part of the CVCertificate
	 */
	private CertificateBody cvertificateBody;
	
	/**
	 * the CVSignature object, contains the Signature of the TBS data (CVCertificate body)
	 */
	private CVSignature signature;
	
	/**
	 * Object Tag for CVCertificate
	 */
	public final static int CVC_TAG = 0x21;
	

	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public static final ASN private_type = new ASN(CVC_TAG, "CVCertificate",
			ASN.APPLICATION);

	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CVCertificate() {

		super();
		asnType = private_type;
		this.init();
	}
	
	/**
	 * Constructor for decoding a DER coded CVCertificate object.
	 * @param in contains the DER coded CVCertificate object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CVCertificate(InputStream in) throws IOException, CodingException{
		
		this();
		CVCertificate tmp = (CVCertificate) DerCoder.decode(in);
		
		this.setCertificateBody(tmp.getCertificateBody());
		this.setSignature(tmp.getSignature());
	}
	
	/**
	 * an empty structure is created by adding all its attributes (empty as well) to the
	 * main structure.
	 * This allows an encoding at any time and is needed in certain decoding processes.
	 */
	private void init(){
		
		this.cvertificateBody = new CertificateBody();
		this.addComponent(new CertificateProfileIdentifier());
		this.signature = new CVSignature();
		this.addComponent(this.signature);
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {

		return new ASN(CVC_TAG, "CertificateProfileIdentifier", ASN.APPLICATION);
	}
	
	/**
	 * 
	 * @return CertificateBody cvertificateBody
	 */
	public CertificateBody getCertificateBody(){
		return this.cvertificateBody;
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CVCertificateBody that represents the
	 * TBS data for the CVCertificate (means the input for a sign call)
	 * @throws CodingException
	 */
	public byte[] getTBSData() throws CodingException {
		
		if(this.cvertificateBody == null){
			throw new CodingException("No TBS data set.");
		}
		
		return DerCoder.encode(this.cvertificateBody);
	}
	
	public CVSignature getSignature(){
		return this.signature;
	}
	
	/**
	 * 
	 * @param  sig
	 */
	public void setSignature(CVSignature sig){
		this.signature = sig;
		this.setComponent(1, this.signature);
	}
	
	/**
	 * 
	 * @param  body
	 */
	public void setCertificateBody(CertificateBody body){
		this.cvertificateBody = body;
		this.setComponent(0, this.cvertificateBody);
	}
	
	/**
	 * sets the raw signature value to the CVCertificate
	 * a CVSignature object containing the raw value is created.
	 * @param rawSignature
	 * @throws CodingException 
	 * @throws IllegalArgumentException 
	 */
	public void setSignatureValue(byte[] rawSignature) throws IllegalArgumentException, CodingException{
		
		if(rawSignature == null || rawSignature.length <= 0){
			throw new IllegalArgumentException("Empty signature value is not allowed.");
		}
		this.setSignature(new CVSignature(rawSignature));
	}
	
	@Override
	protected void decode(int length, InputStream arg1) throws IOException,
			CodingException {
		
		this.setCertificateBody((CertificateBody)DerCoder.decode(arg1));
		this.setSignature((CVSignature)DerCoder.decode(arg1));
	}
	
	@Override
	protected void encode(OutputStream arg0) throws IOException {
		arg0.write(DerCoder.encode(this.signature));
		arg0.write(DerCoder.encode(this.cvertificateBody));
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CAR object
	 */
	public byte[] getEncoded(){
		return DerCoder.encode(this);
	}
	
	/**
	 * returns the CAR String Value of the CVCertificate
	 * @return String cvertificateBody.getCARValue
	 */
	public String getCARValue(){
		return this.cvertificateBody.getCertificateAuthorityReference().getCARValue();
	}
	
	/**
	 * returns the CHR String Value of the CVCertificate
	 * @return String cvertificateBody.getCHRValue
	 */
	public String getCHRValue(){
		return this.cvertificateBody.getCertificateHolderReference().getCHRValue();
	}
	
	/**
	 * returns the CPI byte Value of the CVCertificate
	 * @return byte cvertificateBody.getCPIValue
	 */
	public byte getCPIValue(){
		return this.cvertificateBody.getCertificateProfileIdentifier().getCPIValue();
	}
	
	@Override
	public String toString(){
		return String.format("CVCertificate: [%s::%s]", getCertificateBody().toString(), getSignature().toString());
	}
}