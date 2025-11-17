package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.CON_SPEC;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.INTEGER;
import iaik.asn1.SEQUENCE;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


/**
 * 
 * @author Christian Valentin
 *
 */
public class CVCertificateChain extends SEQUENCE{

	private INTEGER cvcVersion;
	
	private CON_SPEC tagged_Version;
	
	public static final int DEFAULT_VERSION = 1;
	
	private CVCertificate eeCertificate;
	
	private CVCertificate caCertificate;
	
	public final static ASN private_type = new ASN(0x22, "CVCertificateChain", ASN.APPLICATION);
	
	private final static int CVCERTIFICATE_CHAIN_TAG = 34;

	static {
//		ASN.register(private_type, CVCertificateChain.class);
	}
	
	/**
	 * has to be public for the DERCoder class from IAIK
	 */
	public CVCertificateChain(){
		
		super();
		asnType = private_type;
		this.init();
	}
	
	
	/**
	 * 
	 * @param caCert
	 * @param eeCert
	 */
	public CVCertificateChain(CVCertificate caCert, CVCertificate eeCert){
		this(new INTEGER(DEFAULT_VERSION), caCert,  eeCert);
	}
	
	/**
	 * 
	 * @param cvcVer
	 * @param caCert
	 * @param eeCert
	 */
	public CVCertificateChain(INTEGER cvcVer, CVCertificate caCert, CVCertificate eeCert){
		this();
		this.setCVCVersion(cvcVer);
		this.tagged_Version = new CON_SPEC(0x20, this.cvcVersion, true);
		this.setCACertificate(caCert);
		this.setEECertificate(eeCert);
	}
	

	/**
	 * 
	 * @param in
	 * @throws IOException
	 * @throws CodingException
	 */
	public CVCertificateChain(InputStream in) throws IOException, CodingException {
		this();
		
		CVCertificateChain tmp = (CVCertificateChain)DerCoder.decode(in);
		this.setCVCVersion(tmp.getCVCVersion());
		this.setCACertificate(tmp.getCACertificate());
		this.setEECertificate(tmp.getEECertificate());
	}
	
	/**
	 * 
	 */
	private void init() {
		this.cvcVersion = new INTEGER(20);
		this.tagged_Version = new CON_SPEC(0x20, this.cvcVersion, true);
		this.addComponent(this.tagged_Version);
		this.caCertificate = new CVCertificate();
		this.addComponent(caCertificate);
		this.eeCertificate = new CVCertificate();
		this.addComponent(eeCertificate);
	}
	
	/**
	 * 
	 * @return
	 */
	public ASN getASNType() {
		return new ASN(CVCERTIFICATE_CHAIN_TAG, "CVCertificateChain", ASN.APPLICATION);
	}
	
	private void setEECertificate(CVCertificate eeCert) {
		this.eeCertificate = eeCert;
		this.setComponent(2, this.eeCertificate);
	}
	
	public CVCertificate getEECertificate(){
		return this.eeCertificate;
	}
	
	private void setCACertificate(CVCertificate caCert){
		this.caCertificate = caCert;
		this.setComponent(1, this.caCertificate);
	}
	
	public CVCertificate getCACertificate(){
		return this.caCertificate;
	}
	
	private void setCVCVersion(INTEGER cvcVer) {
		this.cvcVersion = cvcVer;
		this.tagged_Version = new CON_SPEC(0x20, this.cvcVersion, true);
		this.setComponent(0, this.tagged_Version);
		
	}

	public INTEGER getCVCVersion(){
		return this.cvcVersion;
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
	 */
	protected void encode(OutputStream arg0) throws IOException {
		arg0.write(DerCoder.encode(this.getComponentAt(2)));
		arg0.write(DerCoder.encode(this.getComponentAt(1)));
		arg0.write(DerCoder.encode(this.getComponentAt(0)));
	}
	
	/**
	 * 
	 */
	protected void decode(int length, InputStream in) throws IOException, CodingException {
		
		DerCoder.decode(in);
		
		this.setCVCVersion(new INTEGER(0));
		this.setCACertificate((CVCertificate)DerCoder.decode(in));
		this.setEECertificate((CVCertificate)DerCoder.decode(in));
	}
	
	
	public String toString() {
		return "CA: "+caCertificate+", EE: "+eeCertificate;
	}
}
