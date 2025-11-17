package com.kobil.ssms.kernel.logic.internalpki.x509;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.Security;
import java.util.Date;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.util.RandomUtils;

import iaik.pkcs.pkcs10.CertificateRequest;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.security.provider.IAIK;
import iaik.x509.X509Certificate;

/**
 * 
 * @author Christian Valentin
 *
 */
public class CreateTestCAAndCVCertificateFromRequest {

	private String issuerPkcs12FileName;
	
	private String issuerPkcs12PassPhrase;
	
	private String p10FileName;
	
	private String rootCVCAFileName;
	
	private PKCS12 issuerP12;
	
	private PrivateKey issuerKey;
	
	private X509Certificate issuerCertificate;
	
	private CertificateRequest p10Request;
	
	private String outputDirectoryName;
	
	
	public CreateTestCAAndCVCertificateFromRequest(String args[]){
		
		Security.insertProviderAt(new IAIK(), 2);
		
		this.init(args);
		
		FileInputStream fis = null;
		
		try {
			fis = new FileInputStream(args[0]);
			this.issuerP12 = new PKCS12(fis);
			fis.close();
		} catch (Exception e) {
			printErrorAndExit("Error loading the issuer p12", e);
		} 
		
		try {
			issuerKey = PKIUtils.extractPrivateKeyFromP12(issuerP12, issuerPkcs12PassPhrase);
		} catch (Exception e) {
			printErrorAndExit("Could not extract private key from issuer p12", e);
		} 
		
		try {
			issuerCertificate = PKIUtils.loadCertificateFromPKCS12File(new File(issuerPkcs12FileName), issuerPkcs12PassPhrase.toCharArray());
		} catch (Exception e) {
			printErrorAndExit("Could not extract certificate from issuer p12", e);
		} 
		
		try {
			fis = new FileInputStream(p10FileName);
			p10Request = new CertificateRequest(fis);
			fis.close();
		} catch (Exception e) {
			printErrorAndExit("Could not create pkc10 request", e);
		}
		
		try {
			fis = new FileInputStream(this.rootCVCAFileName);
			new CVCertificate(fis);
			fis.close();
		} catch(Exception e){
			printErrorAndExit("Could not load root cv certificate", e);
		}
	}
	
	private void init(String [] args) {
		
		this.issuerPkcs12FileName = args[0];
		this.issuerPkcs12PassPhrase = args[1];
		this.p10FileName = args[2];
		this.rootCVCAFileName = args[3];
		this.outputDirectoryName = args[4];
		
		if(this.outputDirectoryName.endsWith("/")){
			this.outputDirectoryName = this.outputDirectoryName + "/";
		}
	}
	
	public X509Certificate createCACertificate(){
		
		try {
			return X509CertificateCreator.createCACertificate(p10Request.getSubject(), issuerCertificate, new BigInteger(RandomUtils.generateRandomNumberString(5), 10), this.p10Request.getPublicKey(), p10Request.getSignatureAlgorithmID(), this.issuerKey);
		} catch (Exception e) {
			printErrorAndExit("Error creating ca certificate", e);                          
		} 
		return null;
	}
	
//	public CVCertificate createCVCACertificate(){
//		
//		try {
//			return InternalCVCA.createCVCertificate(rootCVCertificate.getCHRValue(), Utils.generateSerialNumberFromTimeStampAndRandom().toString(), CVCertificateProfiles.CV_CA, this.issuerKey, this.p10Request.getPublicKey());
//		} catch (Exception e) {
//			this.printErrorAndExit("Cold not create cv ca certificate", e);
//		}
//		return null;
//	}
	
	public void exportCVCertificate(CVCertificate cvc){
		
		Date now = new Date();
		
		String fileName = this.outputDirectoryName+cvc.getCHRValue()+"_"+now.getTime()+".cvc.crt";
		try {
			this.exportDataToDisc(fileName, cvc.getEncoded());
		} catch (Exception e) {
			this.printErrorAndExit("Could not write cv certificate to disc", e);
		}
	}
	
	public void exportX509Certificate(X509Certificate cert){
		
		Date now = new Date();
		
		String fileName = this.outputDirectoryName+cert.getSerialNumber()+"_"+now.getTime()+".crt";
		try {
			this.exportDataToDisc(fileName, cert.getEncoded());
		} catch (Exception e) {
			this.printErrorAndExit("Could not write certificate to disc", e);
		}
	}
	
	private void exportDataToDisc(String fileName, byte[] data) throws IOException{
		
		FileOutputStream fos = new FileOutputStream(fileName);
		fos.write(data);
		fos.flush();
		fos.close();
	}
	
	
//	public static void main(String args[]){
//		
//		if(args == null || args.length != 5){
//			CreateTestCAAndCVCertificateFromRequest.printHelpString();
//			System.exit(0);
//		}
//		
//		CreateTestCAAndCVCertificateFromRequest c = new CreateTestCAAndCVCertificateFromRequest(args);
//		X509Certificate caCert = c.createCACertificate();
//		CVCertificate cvCaCert = c.createCVCACertificate();
//		
//		c.exportX509Certificate(caCert);
//		c.exportCVCertificate(cvCaCert);
//		
//		c.printInfoMessage("Certificate creation process successfully finished.");
//	}
	
//	private static void printHelpString(){
//		
//		System.out.println("Parameters: <fully qualified p12 file name> <p12 pass phrase> <p10 request file> fully qualified root cvca file name> <fully qualified path to the output directory>");
//	}
	
	private void printErrorAndExit(String message, Throwable t) {
		System.out.println(message+": "+t);
		System.exit(-1);
	}
	
//	private void printInfoMessage(String message){
//		System.out.println(message);
//	}
}
