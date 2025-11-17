package com.kobil.ssms.kernel.logic.logic.permission;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceManagementLogic;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.x509.X509CertificateLogic;

@ApplicationScoped
@Named("permissionEscape")
public class PermissionEscape {
	
	private static final Logger logger = LogManager.getLogger(PermissionEscape.class);

	private boolean testInstallation;

	private static Set<String> escapeSet;
	
	public static final String ESCAPE_FILE = "escapeFile.txt";
	
	@Inject
	EntityManagerProducer emp;

	@Inject
	LicenceLogic licenceLogic;

	@PostConstruct
	public void init() {

		testInstallation = false;
		synchronized (PermissionEscape.class) {
			escapeSet = null;

			EntityManager unmanagedEM = emp.getUnmanagedEntitymanager();
			try {
				testInstallation = licenceLogic.isTestInstallation(unmanagedEM);
			} finally {
				EntityManagerHelper.close(unmanagedEM);
			}

			if (testInstallation) {
				File escapeFile = new File(SettingsProducer.getSsmsHome(), ESCAPE_FILE);
				if (escapeFile.exists() == false) {
					return;
				}
				try {
					Scanner scanner = null;
					try {
						scanner = new Scanner(escapeFile, "UTF-8" );
						
						String text = scanner.useDelimiter("\\A").next();
						logger.info("TODO out POC-JGROUPS");
						if (text.equals(KernelCVCertificateLogic.getPart1()
								+ X509CertificateLogic.getPart2() + DatabaseEncryption.getPart3()
								+ LicenceManagementLogic.getPart4()) == false) {
							return;
						}
					} finally {
						if (scanner != null) {
							scanner.close();
						}
					}
				} catch (FileNotFoundException e) {
					return;
				}			

				String param = System.getProperty("SSMS_ESCAPE");
				if (param != null) {
					String[] params = param.split(",");
					escapeSet = new HashSet<>(params.length);
					for (String escape : params) {
						String trimedEscape = escape.trim();
						escapeSet.add(trimedEscape);
						logger.warn("Escape: " + trimedEscape);
					}
				}
			}
		}
	}

	public boolean isTestInstallation() {
		return testInstallation;
	}
	
	public static boolean isEscape (String escape) {
		if (escapeSet == null) {
			return false;
		}
		return escapeSet.contains(escape);
	}

	/**
	 *  empty method to force BeanManager to create the bean
	 */
	public void avoidLazyInitialization() {
		// empty method to force BeanManager to create the bean
		
	}

}
