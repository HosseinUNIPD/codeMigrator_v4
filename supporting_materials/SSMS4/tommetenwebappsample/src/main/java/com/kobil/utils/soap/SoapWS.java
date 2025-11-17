package com.kobil.utils.soap;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Map;
import java.util.Set;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.xml.namespace.QName;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.utils.soap.SoapWSException.ErrorCode;
//import com.sun.xml.ws.client.BindingProviderProperties;
//import com.sun.xml.ws.developer.JAXWSProperties;

/**
 * Generic soap WS.
 * 
 * To use this class, it has to be extended and in method init the following attributes have to be set:
 * 		soapServiceNamespace (e.g. "http://ws.pam.ssms.kobil.com/")
 *		soapServicesClassSvc (e.g. XYZServicesWS.class)
 *		soapServicesClassMgt = (e.g XYZManagementWS.class)
 *		soapServicesClassSvcService (e.g. PAMServicesWS_Service.class)
 *		soapServicesClassMgtService = (e.g. PAMManagementWS_Service.class)
 *  
 * @author Roman Trenda
 *
 * @param <T>		The Service WS. 
 * @param <V>		The Management WS.
 */
public class SoapWS<T, V> {

	protected String soapServiceNamespace = null;
	protected Class<T> soapServicesClassSvc = null;
	protected Class<V> soapServicesClassMgt = null;
	protected Class<?> soapServicesClassSvcService = null;
	protected Class<?> soapServicesClassMgtService = null;
	private static final String SSMS_SUPER_ADMIN_CERT = "/certs/SSMS_superadmin_certificate.p12";
	private static final String SSMS_TRUSTSTORE = "/certs/truststore.jks";

	private final static int CONNECT_TIMEOUT_MS = 20 * 1000; // 20 seconds
	private final static int REQUEST_TIMEOUT_MS = 15 * 1000; // 15 seconds

	private static TrustManager[] dummyTrustManagers = null;

	private static Logger logger = LogManager.getLogger(SoapWSUtils.class);

	static {
		String escape = System.getProperty("SSMS_ESCAPE");
		if (escape != null && escape.indexOf("TRUST_ALL") != -1) {
			try {
				dummyTrustManagers = new TrustManager[] { new DummyTrustManager() };
			} catch (Exception exp) {
				logger.warn("Dummy Truststore not succesful", exp);
			}
			logger.warn("***    USING DUMMY TRUSTSTORE   ***");
			javax.net.ssl.HttpsURLConnection.setDefaultHostnameVerifier(new javax.net.ssl.HostnameVerifier() {
				public boolean verify(String hostname, javax.net.ssl.SSLSession sslSession) {
					return true;
				}

			});
		}
	}

	public SoapWS(String moduleName, Class<T> soapServicesClassSvc, Class<V> soapServicesClassMgt,
			Class<?> soapServicesClassSvcService, Class<?> soapServicesClassMgtService) {
		this.soapServicesClassSvc = soapServicesClassSvc;
		this.soapServicesClassMgt = soapServicesClassMgt;
		this.soapServicesClassSvcService = soapServicesClassSvcService;
		this.soapServicesClassMgtService = soapServicesClassMgtService;
		this.soapServiceNamespace = "http://ws." + moduleName.toLowerCase() + ".ssms.kobil.com/";
	}

	/**
	 * Trusted certs will be read from /certs/truststore.jks
	 * 
	 * @param parentOfCerts Must have "certs" as sub-directory. Usually the folder SSMS_HOME.
	 * @param url
	 * @param truststorePassword
	 * 
	 * @return
	 * 
	 * @throws Exception
	 */
	public T getServicesWS(File parentOfCerts, String url, String truststorePassword, Map<String, Object> map) throws Exception {
		validateParentOfCerts(parentOfCerts);

		FileInputStream fisTruststore = null;
		try {
			fisTruststore = getTrustStore(parentOfCerts);
			return getServicesWS(url, fisTruststore, truststorePassword, map);
		} finally {
			if (fisTruststore != null) {
				fisTruststore.close();
			}
		}
	}

	/**
	 * Trusted certs will be read from /certs/truststore.jks
	 *  <br>Keystore will be read from /certs/SSMS_superadmin_certificate.p12
	 *  
	 * @param parentOfCerts Must have "certs" as sub-directory. Usually the folder SSMS_HOME.
	 * @param url
	 * @param truststorePassword
	 * @param keystorePassword
	 * 
	 * @return
	 * 
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws IOException
	 * @throws KeyManagementException
	 * @throws UnrecoverableKeyException
	 * @throws SoapWSException
	 */
	public V getManagementWS(File parentOfCerts, String url, String truststorePassword, String keystorePassword,
			Map<String, Object> map) throws KeyStoreException, NoSuchAlgorithmException, CertificateException,
			IOException, KeyManagementException, UnrecoverableKeyException, SoapWSException {
		validateParentOfCerts(parentOfCerts);

		FileInputStream fisTruststore = null;
		FileInputStream fisKeystore = null;
		try {
			fisTruststore = getTrustStore(parentOfCerts);
			fisKeystore = getKeyStore(parentOfCerts);
			return getManagementWS(url, fisTruststore, truststorePassword, fisKeystore, keystorePassword, map);
		} finally {
			if (fisTruststore != null) {
				fisTruststore.close();
			}
			if (fisKeystore != null) {
				fisKeystore.close();
			}
		}
	}

	/**
	 * @param url
	 * @param trustStoreInput
	 * @param truststorePassword
	 * 
	 * @return
	 * 
	 * @throws SoapWSException
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws IOException
	 * @throws KeyManagementException
	 * @throws NoSuchMethodError 
	 * @throws UnrecoverableKeyException 
	 */
	public T getServicesWS(String url, InputStream trustStoreInput, String truststorePassword, Map<String, Object> map)
			throws KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException,
			KeyManagementException, NoSuchMethodError, SoapWSException, UnrecoverableKeyException {
		T serviceWSPort = getServicePort(soapServicesClassSvc, soapServicesClassSvcService, soapServiceNamespace);
		processBindingProvider(serviceWSPort, url, trustStoreInput, truststorePassword, null, null, map);

		return serviceWSPort;
	}

	private <X> X getServicePort(Class<X> clazz, Class<?> serviceClazz, String namespace) throws NoSuchMethodError,
			SoapWSException {
		if (clazz == null) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port. Class of " + namespace
					+ " does not exist.", null);
		}

		if (serviceClazz == null) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port. Service class of " + namespace
					+ " does not exist.", null);
		}

		QName qName = new QName(namespace, clazz.getSimpleName());
		URL wsdlLocation = serviceClazz.getResource("/" + clazz.getSimpleName() + ".wsdl");

		X serviceWSPort = null;
		try {
			QName qNamePort = new QName(namespace, clazz.getSimpleName() + "Port");
			serviceWSPort = ((Service) serviceClazz.getDeclaredConstructor(URL.class, QName.class).newInstance(
					wsdlLocation, qName)).getPort(qNamePort, clazz);
		} catch (InstantiationException e) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port.", e);
		} catch (IllegalAccessException e) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port.", e);
		} catch (IllegalArgumentException e) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port.", e);
		} catch (InvocationTargetException e) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port.", e);
		} catch (SecurityException e) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port.", e);
		} catch (NoSuchMethodException e) {
			throw new SoapWSException(ErrorCode.GENERAL, "Could not get service port.", e);
		} catch (NoSuchMethodError e) {
			processAndThrowException(e);
		}

		return serviceWSPort;
	}

	/**
	 * @param url
	 * @param trustManagerFactory
	 * 
	 * @return
	 * 
	 * @throws SoapWSException
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws IOException
	 * @throws KeyManagementException
	 * @throws NoSuchMethodError 
	 */
	public T getServicesWS(String url, TrustManager[] trustManagers, Map<String, Object> map) throws KeyStoreException,
			NoSuchAlgorithmException, CertificateException, IOException, KeyManagementException, NoSuchMethodError,
			SoapWSException {
		T servicesWSPort = (T) getServicePort(soapServicesClassSvc, soapServicesClassSvcService, soapServiceNamespace);

		if (dummyTrustManagers != null) {
			processBindingProvider(servicesWSPort, url, dummyTrustManagers, null, map);
		} else {
			processBindingProvider(servicesWSPort, url, trustManagers, null, map);
		}

		return servicesWSPort;
	}

	private static void processAndThrowException(NoSuchMethodError e) throws SoapWSException, NoSuchMethodError {
		String javaVersion = System.getProperty("java.version");
		if (javaVersion.startsWith("1.6")) {
			throw new SoapWSException(ErrorCode.UNSUPPORTED_JAVA_VERSION,
					"To run with Java version 1.6, you have to download the jaxws-api.jar and jaxb-api.jar 2.2 and copy these jars to: "
							+ System.getProperty("java.endorsed.dirs"), e);
		}
		if (javaVersion.startsWith("1.5")) {
			throw new SoapWSException(ErrorCode.UNSUPPORTED_JAVA_VERSION,
					"This library does not support java version 1.5", e);
		}
		throw e;
	}

	/**
	 * @param url
	 * @param trustStoreInput
	 * @param truststorePassword
	 * @param keyStoreInput
	 * @param keystorePassword
	 * 
	 * @return
	 * 
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws UnrecoverableKeyException
	 * @throws KeyManagementException
	 * @throws NoSuchMethodError 
	 * @throws SoapWSException
	 */
	public V getManagementWS(String url, InputStream trustStoreInput, String truststorePassword,
			InputStream keyStoreInput, String keystorePassword, Map<String, Object> map) throws KeyStoreException,
			NoSuchAlgorithmException, CertificateException, FileNotFoundException, IOException,
			UnrecoverableKeyException, KeyManagementException, NoSuchMethodError, SoapWSException {
		V managementWS = (V) getServicePort(soapServicesClassMgt, soapServicesClassMgtService, soapServiceNamespace);
		processBindingProvider(managementWS, url, trustStoreInput, truststorePassword, keyStoreInput, keystorePassword,
				map);

		return managementWS;
	}

	/**
	 * @param ws
	 * @param url
	 * @param trustStoreInput
	 * @param truststorePassword
	 * @param keyStoreInput
	 * @param keystorePassword
	 * @return
	 * @throws UnrecoverableKeyException
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws IOException
	 * @throws KeyManagementException
	 */
	private <X> X processBindingProvider(X ws, String url, InputStream trustStoreInput, String truststorePassword,
			InputStream keyStoreInput, String keystorePassword, Map<String, Object> map)
			throws UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, CertificateException,
			IOException, KeyManagementException {
		KeyManager[] keyManager = null;
		if (keyStoreInput != null && keystorePassword != null) {
			KeyManagerFactory kmf = SoapWSUtils.initKeystore(keyStoreInput, keystorePassword);
			keyManager = kmf.getKeyManagers();
		}

		TrustManagerFactory trustManagerFactory = SoapWSUtils.initTruststore(trustStoreInput, truststorePassword);
		SSLContext sslContext = SSLContext.getInstance("TLS");
		if (dummyTrustManagers != null) {
			sslContext.init(keyManager, dummyTrustManagers, null);
		} else {
			sslContext.init(keyManager, trustManagerFactory.getTrustManagers(), null);
		}
		processBindingProvider((BindingProvider) ws, (SSLSocketFactory) sslContext.getSocketFactory(), url, map);

		return ws;
	}

	/**
	 * @param url
	 * @param trustManagerFactory
	 * @param keyManagerFactory
	 * 
	 * @return
	 * 
	 * @throws KeyStoreException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws UnrecoverableKeyException
	 * @throws KeyManagementException
	 * @throws NoSuchMethodError 
	 * @throws SoapWSException
	 */
	private <X> X processBindingProvider(X ws, String url, TrustManager[] trustManagers,
			KeyManagerFactory keyManagerFactory, Map<String, Object> map) throws NoSuchAlgorithmException,
			KeyManagementException {
		KeyManager[] keyManager = null;
		if (keyManagerFactory != null) {
			keyManager = keyManagerFactory.getKeyManagers();
		}

		SSLContext sslContext = SSLContext.getInstance("TLS");
		if (dummyTrustManagers != null) {
			sslContext.init(keyManager, dummyTrustManagers, null);
		} else {
			sslContext.init(keyManager, trustManagers, null);

		}
		processBindingProvider((BindingProvider) ws, (SSLSocketFactory) sslContext.getSocketFactory(), url, map);

		return ws;
	}

	public V getManagementWS(String url, TrustManager[] trustManagers, KeyManagerFactory keyManagerFactory,
			Map<String, Object> map) throws KeyStoreException, NoSuchAlgorithmException, CertificateException,
			FileNotFoundException, IOException, UnrecoverableKeyException, KeyManagementException, NoSuchMethodError,
			SoapWSException {
		V managementWS = (V) getServicePort(soapServicesClassMgt, soapServicesClassMgtService, soapServiceNamespace);
		processBindingProvider(managementWS, url, trustManagers, keyManagerFactory, map);

		return managementWS;
	}

	private static void processBindingProvider(BindingProvider bp, SSLSocketFactory factory, String url,
			Map<String, Object> map) {
		// Ensure that we send back HTTP-cookie to SSMS
		Map<String, Object> requestContext = bp.getRequestContext();
		requestContext.put(BindingProvider.SESSION_MAINTAIN_PROPERTY, true);

		if (factory != null) {
			requestContext.put("com.sun.xml.ws.transport.https.client.SSLSocketFactory", factory); // JAXWSProperties.SSL_SOCKET_FACTORY
		}
		requestContext.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, url);
		requestContext.put("com.sun.xml.ws.connect.timeout", CONNECT_TIMEOUT_MS);
		requestContext.put("com.sun.xml.ws.request.timeout", REQUEST_TIMEOUT_MS);
		if (map != null) {
			Set<String> keySet = map.keySet();
			for (String key : keySet) {
				requestContext.put(key, map.get(key));
			}
		}

	}

	// public void setBindingProviderProperties (BindingProvider bp, Map<String, Object> map) {
	// // Set HTTP Basic Authentication
	// Map<String, Object> requestContext = bp.getRequestContext();
	// Set<String> keySet = map.keySet();
	// for (String key: keySet) {
	// requestContext.put(key, map.get(key));
	// }
	// }

	

	private static void validateParentOfCerts(File parentOfCerts) throws IOException {
		if ((parentOfCerts == null) || (!parentOfCerts.exists()) || (!parentOfCerts.isDirectory())) {
			throw new IOException("Invalid directory: "
					+ (parentOfCerts == null ? "<null>" : parentOfCerts.getAbsolutePath()));
		}
	}

	private static FileInputStream getTrustStore(File ssmsHomeDir) throws IOException {
		File truststoreFile = new File(ssmsHomeDir, SSMS_TRUSTSTORE);
		if (!truststoreFile.exists() || !truststoreFile.isFile()) {
			throw new IOException("Truststore not found: " + truststoreFile.getAbsolutePath());
		}

		return new FileInputStream(truststoreFile);
	}

	private static FileInputStream getKeyStore(File ssmsHomeDir) throws IOException {
		File keystoreFile = new File(ssmsHomeDir, SSMS_SUPER_ADMIN_CERT);
		if (!keystoreFile.exists() || !keystoreFile.isFile()) {
			throw new IOException("Keystore not found: " + keystoreFile.getAbsolutePath());
		}

		return new FileInputStream(keystoreFile);
	}

	public String getSoapServicesName() {
		if (soapServicesClassSvc != null) {
			return soapServicesClassSvc.getSimpleName();
		} else {
			return null;
		}
	}

	public String getSoapManagementName() {
		if (soapServicesClassMgt != null) {
			return soapServicesClassMgt.getSimpleName();
		} else {
			return null;
		}
	}
}
