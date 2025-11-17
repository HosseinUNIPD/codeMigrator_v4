package com.kobil.ssms.kernel.realm;

import static org.junit.Assert.assertEquals;

import java.io.FileInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import javax.servlet.http.HttpServletRequest;

import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link SsmsLoginFilter}.
 * 
 * @author Joachim Frank
 *
 */
public class SsmsLoginFilterTest {	
	private static X509Certificate rootCertificate = null;

	@BeforeClass
	public static void setup() throws Exception {
		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		rootCertificate = (X509Certificate) cf
				.generateCertificate(new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.crt"));
	}
	
	@Test
	public void areLoginDataAvailable_NoClientAuth_NoCredentials_NoBasicAuth_Soap() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_NoClientAuth_NoCredentials_NoBasicAuth_NoSoap() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_CertChainIsNull_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_CertChainIsNull_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_CertChainIsEmpty_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.X509Certificate", new X509Certificate[0]);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_CertChainIsEmpty_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.X509Certificate", new X509Certificate[0]);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_success_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] certChain = { rootCertificate };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", true, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_success_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] certChain = { rootCertificate };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", true, out);
	}

	@Test
	public void areLoginDataAvailable_Credentials_OperatorNotSet_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setParameter("password", "MyPassword");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_Credentials_OperatorNotSet_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setParameter("password", "MyPassword");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_Credentials_PasswordNotSet_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setParameter("operatorName", "MyOperatorName");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_Credentials_PasswordNotSet_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setParameter("operatorName", "MyOperatorName");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_Credentials_success_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setParameter("operatorName", "MyOperatorName");
		request.setParameter("password", "MyPassword");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_Credentials_success_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setParameter("operatorName", "MyOperatorName");
		request.setParameter("password", "MyPassword");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", true, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_HeaderMissing_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_HeaderMissing_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_tooShort_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setHeader("Authorization", "abcdef");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_tooShort_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setHeader("Authorization", "abcdef");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_wrongPrefix_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setHeader("Authorization", "Basix ");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_wrongPrefix_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setHeader("Authorization", "Basix ");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_noBase64_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setHeader("Authorization", "Basic  x");
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_noBase64_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setHeader("Authorization", "Basic x");
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_credsTooShort_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String b64Creds = Base64.encode("aa".getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_credsTooShort_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String b64Creds = Base64.encode("aa".getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_NoSeperator_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String b64Creds = Base64.encode("aaa".getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_NoSeperator_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String b64Creds = Base64.encode("aaa".getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_UsernameIsEmpty_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String operatorName = "";
		String password = "bb";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_UsernameIsEmpty_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String operatorName = "";
		String password = "bb";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}
	
	@Test
	public void areLoginDataAvailable_BasicAuth_PasswordIsEmpty_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String operatorName = "aa";
		String password = "";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_PasswordIsEmpty_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String operatorName = "aa";
		String password = "";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_success_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String operatorName = "a@t";
		String password = "b";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", true, out);
	}

	@Test
	public void areLoginDataAvailable_BasicAuth_success_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String operatorName = "a";
		String password = "b";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", false, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_And_Credentials_And_BasicAuth_SOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] certChain = { rootCertificate };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);
		
		String operatorName = "a";
		String password = "b";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, true);
		assertEquals("wrong return value", true, out);
	}

	@Test
	public void areLoginDataAvailable_ClientAuth_And_Credentials_And_BasicAuth_NoSOAP() throws Exception {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] certChain = { rootCertificate };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);
		
		String operatorName = "a";
		String password = "b";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		
		boolean out = callMethod_areLoginDataAvailable(request, false);
		assertEquals("wrong return value", true, out);
	}
	
	private boolean callMethod_areLoginDataAvailable(MyHttpServletRequest request, boolean isSoapRequest) throws Exception {
		Class[] parameterTypes = new Class[] {HttpServletRequest.class, boolean.class};		
		SsmsLoginFilter ssmsLoginFilter1 = new SsmsLoginFilter();
		Object[] objs = new Object[] {request, isSoapRequest};
		Boolean out = (Boolean) 	ReflectionUtils.invokeMethod(ssmsLoginFilter1, "areLoginDataAvailable", objs, parameterTypes);
		return out.booleanValue();
	}

}
