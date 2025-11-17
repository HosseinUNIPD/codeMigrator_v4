package com.kobil.utils;

import java.io.IOException;
import java.security.Provider;
import java.security.Security;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import com.kobil.utils.SystemUtils.CipherValidationResult.CipherValidationResultCode;

public class SystemUtils {

	private SystemUtils() {
	}

	private final static String SOLARIS = "Solaris";
	private final static String SUNOS = "SunOS";

	private final static String LINUX_1 = "Linux";
	private final static String LINUX_2 = "LINUX";

	private final static String WINDOWS = "Windows";

	/**
	 * Checks whether the os name starts with 'Solaris', 'SunOS', 'Linux' or 'LINUX'.
	 * It might be better to rely on !isWindows() instead.
	 *
	 * @return	TRUE | FALSE
	 */
	public static boolean isUnix() {

		String osName = System.getProperty("os.name");
		return (osName.startsWith(SOLARIS) || osName.startsWith(SUNOS) || osName.startsWith(LINUX_1) || osName.startsWith(LINUX_2));
	}
	
	/**
	 * Checks whether the os name starts with 'Windows'.
	 *
	 * @return	TRUE | FALSE
	 */
	public static boolean isWindows() {

		String osName = System.getProperty("os.name");
		return osName.startsWith(WINDOWS);
	}
	
	public static class CipherValidationResult {
	
		public static enum CipherValidationResultCode {
			
			OK,
			NOT_SET,
			NOT_SUPPORTED	
		}

		private CipherValidationResultCode resultCode;
		private String details;

		public CipherValidationResult(CipherValidationResultCode resultCode) {
			setResultCode(resultCode);
		}
		
		public CipherValidationResult(CipherValidationResultCode resultCode, String details) {
			setResultCode(resultCode);
			setDetails(details);
		}

		public CipherValidationResultCode getResultCode() {
			return resultCode;
		}
		
		public void setResultCode(CipherValidationResultCode resultCode) {
			this.resultCode = resultCode;
		}

		public String getDetails() {
			return details;
		}

		public void setDetails(String details) {
			this.details = details;
		}
	}
	
	public static CipherValidationResult validateCiphers(String ciphers) throws IOException {

		if (ciphers == null || ciphers.isEmpty()) {
			return new CipherValidationResult(CipherValidationResultCode.NOT_SET);
		}

		SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
		SSLServerSocket socket = (SSLServerSocket) factory.createServerSocket();
		
		Set<String> enabledCiphers = new HashSet<String>(Arrays.asList(socket.getEnabledCipherSuites()));

		String[] cipherArray = ciphers.split(",");
		StringBuilder cipherMessage = new StringBuilder();

		for (String cipher : cipherArray) {

			if (!enabledCiphers.contains(cipher.trim())) {
				if (cipherMessage.length() > 0) {
					cipherMessage.append(", ");
				}
				cipherMessage.append(cipher.trim());
			}
		}

		if (cipherMessage.length() > 0) {
			return new CipherValidationResult(CipherValidationResultCode.NOT_SUPPORTED, cipherMessage.toString());
		}

		return new CipherValidationResult(CipherValidationResultCode.OK);
	}

	/**
	 * Prints a list of the now security providers and their properties to the system.out
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void printSecurityProviders() {
		
		Provider[] providers = Security.getProviders();

		for (int i = 0; i < providers.length; i++) {
			Provider p = providers[i];
			System.out.println("Provider: " + p);
			System.out.println("===============================");
			System.out.println("provider properties:");
			
			ArrayList keys = new ArrayList(p.keySet());
			Collections.sort(keys);

			String key;
			Iterator j = keys.iterator();
			while (j.hasNext()) {
				key = (String) j.next();
				System.out.println(key + "=" + p.get(key));
			}

			System.out.println("-------------------------------");
		}
		
	}
	
}
