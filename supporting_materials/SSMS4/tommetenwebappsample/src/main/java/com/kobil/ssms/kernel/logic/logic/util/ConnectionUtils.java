package com.kobil.ssms.kernel.logic.logic.util;

import java.io.IOException;
import java.net.InetAddress;
import java.net.PasswordAuthentication;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;

import jakarta.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.exception.LoginException;
import com.kobil.utils.ValidationUtils;


/**
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public class ConnectionUtils {
	
	private static final Logger logger = LogManager.getLogger(ConnectionUtils.class);

	private ConnectionUtils() {
		// util class
	}

	public static boolean isPortInUse(final InetAddress remote, final int port) {

		ValidationUtils.validateNotNull(remote, "Error, remote must not be null.");
		ValidationUtils.validateRange(port, 1, 65535, "Error, port number is out of range.");

		Socket s = null;
		try {
			s = new Socket(remote, port);
			return true;
		} catch (IOException ex) {
			// The remote host is not listening on this port
			return false;
		} finally {
			if (s != null) {
				try {
					s.close();
				} catch (IOException e) {
					// nothing to do
				}
			}
		}
	}

	/**
	 * @param request
	 * @return
	 * @throws Exception
	 */
	
	//TODO: is this method used anywhere??? No usage in kernel, svm, asm... maybe other modules?
	public static PasswordAuthentication verifyHttpBasicAuthentication(HttpServletRequest request) throws Exception {

		// it seems, this method (verifyHttpBasicAuthentication) is no longer in use. added 1 HOUR delay
		Thread.sleep(3600000);

		String credentials = request.getHeader("Authorization");
		if (credentials == null) {
			throw new Exception("No Authorization in header");
		} else if (credentials.length() < 7 || !credentials.substring(0, 6).equalsIgnoreCase("Basic ")) {
			throw new Exception("Unsupported AuthenticationType: " + credentials);
		} else {
			String basicAuthEncoded = credentials.substring(6);
			String basicAuthClearText = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
			if (basicAuthClearText.length() < 3) {
				throw new Exception("Authentication credentials are too short.");
			}
			int idxSeparator = basicAuthClearText.indexOf(':');
			if (idxSeparator == -1) {
				throw new Exception("UserId separator not found.");
			}
			return new PasswordAuthentication(basicAuthClearText.substring(0, idxSeparator), basicAuthClearText
					.substring(idxSeparator + 1).toCharArray());
		}
	}
	
	/**
	 * @param request
	 * @return null if the http basic authentication header is missing 
	 * @throws LoginException 
	 * @throws Exception
	 */
	public static LoginOperator getHttpBasicAuthentication(HttpServletRequest request) throws LoginException {

		String credentials = request.getHeader("Authorization");
		if (credentials == null) {
			throw new LoginException("Authentication credentials are not populated");
		}
		if (credentials.length() < 7 || credentials.substring(0, 6).equalsIgnoreCase("Basic ") == false) {
			throw new LoginException("Unsupported AuthenticationType: " + credentials);
		}
		String basicAuthEncoded = credentials.substring(6);
		String basicAuthClearText;
		try {
			basicAuthClearText = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
		} catch (CorruptedCodeException e) {
			throw new LoginException("Failed to decode BASIC auth credentials");
		}
		if (basicAuthClearText.length() < 3) {
			throw new LoginException("Authentication credentials are too short.");
		}
		int idxSeparator = basicAuthClearText.indexOf(':');
		if (idxSeparator == -1) {
			throw new LoginException("UserId separator not found.");
		}

		LoginOperator operator = new LoginOperator();
		operator.operatorName = basicAuthClearText.substring(0, idxSeparator);
		int tenantSeparator = operator.operatorName.indexOf('@');
		if (tenantSeparator > -1) {
			//extract operator name and tenantID (separated by '@')
			operator.tenantName = operator.operatorName.substring(tenantSeparator + 1);
			operator.operatorName = operator.operatorName.substring(0, tenantSeparator);
		}
		operator.passPhrase = basicAuthClearText.substring(idxSeparator + 1).getBytes(StandardCharsets.UTF_8);

		return operator;
	}
	
	public static X509Certificate extractUserCert(HttpServletRequest httpServletRequest) {
		X509Certificate userCertificate = null;
		String cipherSuite = (String) httpServletRequest.getAttribute("jakarta.servlet.request.cipher_suite");
		if (cipherSuite != null) {
			X509Certificate[] certChain = (X509Certificate[]) httpServletRequest
					.getAttribute("jakarta.servlet.request.X509Certificate");
			if (certChain != null && certChain.length > 0) {
				userCertificate = certChain[0];
			} else {
				logger.info("certChain is null or empty for cipherSuite=" + cipherSuite);
			}
		} else {
			logger.info("cipherSuite is missing in request");
		}
		return userCertificate;
	}

}
