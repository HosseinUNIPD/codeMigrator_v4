package com.kobil.ssms.codec.asn1.profiles;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CON_SPEC;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.INTEGER;
import iaik.asn1.SEQUENCE;
import iaik.security.rsa.RSAPublicKey;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;

import com.kobil.ssms.codec.asn1.CodecHelper;
import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;

/**
 * This class represents the SignedObject TLV as described
 * in mID daten safe wiki.
 * It contains either a KeyRecoveryResponse or
 * a ProfileTLV as tbs data and the referring siganture.
 *  
 * @author Christian Valentin, Kobil Group
 *
 */
public class SignedObjectTLV extends SEQUENCE{
	
	/**
	 * Object Tag for SignedObjectTLV
	 */
	private static final int SIGNED_OBJECT_TLV_TAG = 0x25;
	
	/**
	 * defines the ASN.1 Type with its its type so the tag mask is defined.
	 */
	private static final ASN private_type = new ASN(SIGNED_OBJECT_TLV_TAG,
			"SignedObjectTLV", ASN.APPLICATION);
	
	/**
	 * registers the new ASN.1 Type, needed for the IAIK Decoder
	 */
//	static {
//		ASN.register(private_type, SignedObjectTLV.class);
//	}
	
	private static final int VERSION_TLV_TAG = 0x20;

	private static final int DEFAULT_VERSION = 0;
	
	private INTEGER version;
	
	
	/**
	 * tagged carrier structure for the version TLV
	 */
	private CON_SPEC taggedVersion;
	
	private ASN1Object data; 
	
	private PrivateKey signerPrivateKey;		
	
	private CVCertificateChain signerChain;
	
	private CVSignature signature;
	
	private String signatureAlgorithm;
	
	private Signature sigEng;
	
	public static final  String DEFAULT_SIG_ALG = "SHA256WithRSA";
	
	private boolean doSign;
	
	/**
	 * the empty constructor is needed
	 */
	public SignedObjectTLV() {
		
		super();
		asnType = private_type;
		
		this.version = new INTEGER(DEFAULT_VERSION);
		this.taggedVersion = new CON_SPEC(VERSION_TLV_TAG, this.version,true);
		this.addComponent(this.taggedVersion);
		
		this.data = new SEQUENCE();
		this.addComponent(this.data);
		
		this.signature = new CVSignature();
		this.addComponent(this.signature);
		
		this.signerChain = new CVCertificateChain();
		this.addComponent(this.signerChain);
		
		this.signatureAlgorithm = DEFAULT_SIG_ALG;
	}

	/**
	 * 
	 * @param signerPrivateKey
	 * @param signerChain
	 * @param sigAlg
	 * @throws InvalidKeyException
	 * @throws NoSuchAlgorithmException
	 */
	public SignedObjectTLV(PrivateKey signerPrivateKey, CVCertificateChain signerChain, String sigAlg) throws InvalidKeyException, NoSuchAlgorithmException{
		this(DEFAULT_VERSION, signerPrivateKey, signerChain, sigAlg);
	}

	public SignedObjectTLV(InputStream is) throws IOException, CodingException {
		
		this();
		
		SignedObjectTLV tmp = (SignedObjectTLV) DerCoder.decode(is);
		
		this.setVersion(tmp.getVersion());
		
		this.data = tmp.getData();
		this.setData(this.data);
		this.doSign = tmp.isDoSign();
		
		this.setSignature(tmp.getSignature());
		this.setCVSignerChain(tmp.getCVSignerChain());
	}
	
	/**
	 * Creates a SignedObjectTLV based on 
	 * 
	 * @param version
	 * @param signerPrivateKey
	 * @param signerChain
	 * @param sigAlg
	 * @throws NoSuchAlgorithmException 
	 * 
	 * @throws InvalidKeyException if the provided key does not match requirements
	 * @throws NoSuchAlgorithmException if the provided signature algorithm identifier cannot be resolved  
	 */
	public SignedObjectTLV(int version, PrivateKey signerPrivateKey, CVCertificateChain signerChain, String sigAlg) throws NoSuchAlgorithmException, InvalidKeyException{
		
		this();
		
		this.setVersion(new INTEGER(version));
		
		this.signerPrivateKey = signerPrivateKey;
		
		this.setCVSignerChain(signerChain);
		
		this.signatureAlgorithm = sigAlg;
	
		sigEng = Signature.getInstance(this.signatureAlgorithm);
		
		sigEng.initSign(this.signerPrivateKey);
	}	
	
	
	/**
	 * 
	 * @param data
	 * @return
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws SignatureException
	 * @throws CodingException 
	 * @throws IllegalArgumentException 
	 */
	public void sign(SEQUENCE data) throws SignatureException, CodingException {  
		
		if(this.signerPrivateKey != null){
			byte[] tbsData = CodecHelper.concatByteArray(DerCoder.encode(taggedVersion), DerCoder.encode(data));

			sigEng.update(tbsData);

			this.data = data;
			this.setComponent(1, this.data);
			this.doSign = true;			
			
			byte[] b = sigEng.sign();
			this.setSignature(b);
		} else {
			throw new SignatureException("No PrivateKey set, use signNot method for unsigned data.");
		}
	}
	
	@Override
	protected void encode(OutputStream arg0) throws IOException {

		if(this.isDoSign()){
			for(int i = this.countComponents() -1; i >= 0; i--){
				arg0.write(DerCoder.encode(this.getComponentAt(i)));
			}
		} else {
			arg0.write(DerCoder.encode(this.data));
			arg0.write(DerCoder.encode(this.taggedVersion));
		}
	}
	
	protected boolean isDoSign() {
		return this.doSign;
	}
	
	@Override
	protected void decode(int length, InputStream in) throws IOException,
			CodingException {
		
		CON_SPEC cs = (CON_SPEC)DerCoder.decode(in);
		byte[] b = (byte[])cs.getValue();
		
		this.setVersion(new INTEGER(new BigInteger(b)));
		
		this.data = DerCoder.decode(in);
		
		//TODO work with a copy of the stream with length bytes
		if(in.available() > 0) {	
			this.doSign = true;			
			
			CVSignature sig = new CVSignature(in);
		
			this.setSignature(sig);
		
			CVCertificateChain chain = new CVCertificateChain(in);
		
			this.setCVSignerChain(chain);
		} else {
			this.doSign = false;
		}
	}
	
	/**
	 * 
	 * @return the ASN1 Object containing all needed information for encoding and decoding.
	 */
	public ASN getASNType() {
		return this.asnType;
	}

	/**
	 * 	
	 * @return
	 */
	public byte[] getEncoded(){
		return DerCoder.encode(this);
	}
	
	/**
	 * 
	 * @param sig
	 * @throws IllegalArgumentException
	 * @throws CodingException
	 */
	protected void setSignature(byte[] sig) throws CodingException{
		this.setSignature(new CVSignature(sig));
	}
	
	/**
	 * 
	 * @param sig
	 */
	protected void setSignature(CVSignature sig){
		this.signature = sig;
		this.setComponent(2, this.signature);
	}
	
	public CVSignature getSignature() {
		return this.signature;
	}
	
	/**
	 * Set the data without signing it. If you want to sign, call sign method instead
	 * @param dat
	 */
	public void setData(ASN1Object dat){
		this.data = dat;
		this.setComponent(1, dat);
		this.doSign = false;
	}
	
	public void setData(SEQUENCE dat){
		this.data = dat;
		this.setComponent(1, this.data);
		this.doSign = false;
	}
		
	public ASN1Object getData() {
		return this.data;
	}
	
	protected void setVersion(int ver){
		this.setVersion(new INTEGER(ver));
	}
	
	protected void setVersion(INTEGER ver){
		this.version = ver;
		this.taggedVersion = new CON_SPEC(0x20, this.version,true);
		
		if(this.content_count <= 0) {
			this.addComponent(taggedVersion);
		} else {
			this.setComponent(0, taggedVersion);
		}
	}
	
	public int getVersion() {
		return ((BigInteger)this.version.getValue()).intValue();
	}
	
	protected void setCVSignerChain(CVCertificateChain chain) {
		this.signerChain = chain;
		this.setComponent(3, this.signerChain);
	}
	
	public CVCertificateChain getCVSignerChain(){
		return this.signerChain;
	}
	
	public boolean verify() throws NoSuchAlgorithmException, InvalidKeyException, InvalidKeySpecException, SignatureException {
		
		CVCertificate signerCert = this.signerChain.getEECertificate();
		
		byte[] signatureValue = this.signature.getSignatureValue();
		
		Signature verEng = Signature.getInstance(DEFAULT_SIG_ALG);
		
		CVRSAPublicKey cvPublicKeyKey = signerCert.getCertificateBody().getPublicKey();		
		RSAPublicKeySpec keySpec = new RSAPublicKeySpec(cvPublicKeyKey.getModulus(), cvPublicKeyKey.getPublicExponent());
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		
		verEng.initVerify((RSAPublicKey)keyFactory.generatePublic(keySpec));
		
		verEng.update(DerCoder.encode(data));
		
		try {
			verEng.verify(signatureValue);
		} catch (SignatureException e) {
			return false;
		}
		
		return true;
	}
}
