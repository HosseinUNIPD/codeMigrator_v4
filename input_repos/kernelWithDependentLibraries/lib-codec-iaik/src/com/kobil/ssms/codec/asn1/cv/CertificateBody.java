package com.kobil.ssms.codec.asn1.cv;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CON_SPEC;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.INTEGER;
import iaik.asn1.SEQUENCE;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 * This class represents the CVCertificateBody as described in ISO 7816.
 * 
 * The encoded CVCertificateBody is the input for a CVCertificates signature.
 * 
 * This special instance of CVCertificateBody is defined as:
 * 
 * CVCertificateBody
 * 	CPI
 * 	CAR
 * 	CVRSAPublicKey (2048 bit)
 * 	CHR
 * 
 * Note that there are no validity period attributes set as usually defined for certificates.
 */
public class CertificateBody extends SEQUENCE {

	/**
	 * Object Tag for CertificateBody
	 */
	public static final int CERTIFICATE_BODY_TAG = 0x4E;

	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	public final static ASN private_type = new ASN(CERTIFICATE_BODY_TAG,
			"CertificateBody", ASN.APPLICATION);
	
	/**
	 * defines the number of attributes the CVCertificateBody contains.
	 * If there are attributes added or taken away, this value has to be adjusted.
	 */
	private static final int NUMBER_OF_ATTRIBUTES = 5;

	/**
	 * registers the new ASN.1 Type, needed for the IAIK Decoder
	 */
	static {
//		ASN.register(private_type, CertificateBody.class);
	}

	/**
	 * version of the cv body
	 */
	private INTEGER ver;
	
	/**
	 * certificate profile identifier
	 */
	private CertificateProfileIdentifier cpi;

	/**
	 * certificate authority reference
	 */
	private CertificateAuthorityReference car;

	/**
	 * certificates public key
	 */
	private CVRSAPublicKey publicKey;
	
	/**
	 * certificate holder reference
	 */
	private CertificateHolderReference chr;
	
	private CON_SPEC tagged_Version;
	
	/**
	 * empty constructor, sets the private type (for decoding issues). 
	 * Without the empty constructor this object cannot be decoded by the ICAK DERCoder.
	 */
	public CertificateBody() {
		super();
		asnType = private_type;
		this.init();
	}
	
	/**
	 * Constructor for decoding a DER coded CertificateBody object.
	 * @param in contains the DER coded CertificateBody object (from a file or a byte array etc.)
	 * @throws IOException
	 * @throws CodingException
	 */
	public CertificateBody(InputStream in) throws IOException, CodingException{
		this();
		
		CertificateBody tmp = (CertificateBody)DerCoder.decode(in);
		
		this.setCertificateVersion(tmp.getCertificateVersion());
		this.setCertificateProfileIdentifier(tmp.getCertificateProfileIdentifier());
		this.setCertificateAuthorityReference(tmp.getCertificateAuthorityReference());
		this.setPublicKey(tmp.getPublicKey());
		this.setCHR(tmp.getCertificateHolderReference());
	}

	/**
	 * an empty structure is created by adding all its attributes (empty as well) to the
	 * main structure.
	 * This allows an encoding at any time and is needed in certain decoding processes.
	 */
	private void init() {

		this.ver = new INTEGER(0);
		this.tagged_Version = new CON_SPEC(0x20, this.ver,true);
		this.addComponent(tagged_Version);

		this.cpi = new CertificateProfileIdentifier();
		this.addComponent(cpi);

		this.car = new CertificateAuthorityReference();
		this.addComponent(this.car);

		this.publicKey = new CVRSAPublicKey();
		this.addComponent(this.publicKey);
		
		this.chr = new CertificateHolderReference();
		this.addComponent(this.chr);
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {
		return this.asnType;
	}

	@Override
	protected void decode(int len, InputStream inputStream) throws IOException,
			CodingException {
		
		DerCoder.decode(inputStream); // decode and throw away
		
		this.setCertificateVersion(0);

		this.setCertificateProfileIdentifier((CertificateProfileIdentifier)DerCoder.decode(inputStream));
		
		this.setCertificateAuthorityReference((CertificateAuthorityReference)DerCoder.decode(inputStream));
		
		this.setPublicKey((CVRSAPublicKey)DerCoder.decode(inputStream));
		
		this.setCHR((CertificateHolderReference)DerCoder.decode(inputStream));
	}

	@Override
	protected void encode(OutputStream arg0) throws IOException {
		
		for (int i = this.countComponents() - 1; i >= 0; i--) {
			arg0.write(DerCoder.encode((this.getComponentAt(i))));
		}
	}

	@Override
	public Object getValue() {
		return this;
	}

	@Override
	/**
	 * Only complete value sets are allowed, since all attributes
	 * are mandatory;
	 * @param Object arg0 has to be an array of ASN1Objects containing all attributes in the correct order.
	 */
	public void setValue(Object arg0) {

		if (!(arg0 instanceof ASN1Object[])) {
			throw new IllegalArgumentException(
					"Parameter for setValue must be an array of ASN1Object.");
		}

		ASN1Object[] values = (ASN1Object[]) arg0;
		if (values == null || values.length <= 0) {
			throw new IllegalArgumentException(
					"Parameter for setValue must not be null/empty.");
		}
		
		if(values.length != NUMBER_OF_ATTRIBUTES){
			throw new IllegalArgumentException("Number of attributes does not match the expected number "
					+NUMBER_OF_ATTRIBUTES);
		}

		int i = 0;
		this.ver = (INTEGER) values[i];
		this.tagged_Version = new CON_SPEC(0x20, this.ver,true);
		this.setComponent(i++, this.tagged_Version);

		this.cpi = (CertificateProfileIdentifier) values[i];
		this.setComponent(i++, this.cpi);

		this.car = (CertificateAuthorityReference) values[i];
		this.setComponent(i++, this.car);
		
		this.publicKey = (CVRSAPublicKey) values[i];
		this.setComponent(i++, this.publicKey);
		
		this.chr = (CertificateHolderReference) values[i];
		this.setComponent(i++, this.chr);
	}
	
	/**
	 * 
	 * @return byte[] the DER encoded CAR object
	 */
	public byte[] getEncoded(){
		
		return DerCoder.encode(this);
	}
	
	/**
	 * @param _chr
	 */
	public void setCHR(CertificateHolderReference _chr){
		this.chr = _chr;
		this.setComponent(4, this.chr);
	}
	
	/**
	 * creates a new CHR object with the value @param sChr
	 * @param sChr
	 */
	public void setCHR(String sChr){
		this.setCHR(new CertificateHolderReference(sChr));
	}
	
	/**
	 * 
	 * @param _cpi
	 */
	public void setCertificateProfileIdentifier(CertificateProfileIdentifier _cpi){
		this.cpi = _cpi;
		this.setComponent(1, this.cpi);
	}
	

	/**
	 * creates a new CPI object with the value @param bCpi
	 * @param bCpi
	 */
	public void setCertificateProfileIdentifier(byte bCpi){
		this.setCertificateProfileIdentifier(new CertificateProfileIdentifier(bCpi));
	}
	
	/**
	 * 
	 * @param pubKey
	 */
	public void setPublicKey(CVRSAPublicKey pubKey){
		this.publicKey = pubKey;
		this.setComponent(3, this.publicKey);
	}
		
	/**
	 * 
	 * @param _car
	 */
	public void setCertificateAuthorityReference(CertificateAuthorityReference _car){
		this.car = _car;
		this.setComponent(2, this.car);
	}
	
	/**
	 * creates a new CertificateAuthorityReference object with the value @param sCar
	 * @param sCar
	 */
	public void setCertificateAuthorityReference(String sCar){
		this.setCertificateAuthorityReference(new CertificateAuthorityReference(sCar));
	}
	
	public void setCertificateVersion(INTEGER ver_) {
		this.ver = ver_;
		this.setComponent(0, new CON_SPEC(0x20, this.ver, true));
	}
	
	public void setCertificateVersion(int ver){
		this.setCertificateVersion(new INTEGER(ver));
	}

	public INTEGER getCertificateVersion() {
		return this.ver;		
	}
	
	/**
	 * 
	 * @return CertificateProfileIdentifier cpi
	 */
	public CertificateProfileIdentifier getCertificateProfileIdentifier(){
		return this.cpi;
	}
	
	/**
	 * 
	 * @return CertificateHolderReference chr
	 */
	public CertificateHolderReference getCertificateHolderReference(){
		return this.chr;
	}
	
	/**
	 * 
	 * @return CVRSAPublicKey publicKey
	 */
	public CVRSAPublicKey getPublicKey(){
		return this.publicKey;
	}
	
	/**
	 * 
	 * @return CertificateAuthorityReference car
	 */
	public CertificateAuthorityReference getCertificateAuthorityReference(){
		return this.car;
	}
	
	@Override
	public String toString() {

		StringBuilder builder = new StringBuilder(200);
		builder.append("CertificateBody: \n");

		for (int i = 0; i < this.countComponents(); i++) {
			builder.append("    ").append(getComponentAt(i)).append('\n');
		}
		return builder.toString();
	}
}
