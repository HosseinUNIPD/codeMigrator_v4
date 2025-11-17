package com.kobil.ssms.kernel.logic.x509;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.ArquillianTestUtils;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Joachim Frank
 *
 */
public class X509CertificateLogicOracleIT extends X509CertificateLogicAbstract {

	@Deployment
	public static JavaArchive createTestArchive() {
		return addGenericDependencies(ArquillianTestUtils.createOracleArchive());
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.ORACLE, KernelModuleControl.ID);
	}
}
