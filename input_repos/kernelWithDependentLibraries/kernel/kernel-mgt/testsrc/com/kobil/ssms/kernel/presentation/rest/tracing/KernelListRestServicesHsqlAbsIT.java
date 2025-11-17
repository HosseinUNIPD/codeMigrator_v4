package com.kobil.ssms.kernel.presentation.rest.tracing;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.AfterClass;
import org.junit.BeforeClass;

/**
 * 
 * @author Tarana Desai / Joachim Frank
 *
 */
public class KernelListRestServicesHsqlAbsIT extends KernelListRestServicesAbstract {
	
	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap
				.create(JavaArchive.class, "test.jar")
				.addClasses(
						addDependencies(EntityManagerHSQLProducer.class))
				.addAsManifestResource(
						new ByteArrayAsset(
								("<beans><interceptors><class>"
										+ EntityTransactionInterceptor.class
												.getName()
										+ "</class></interceptors></beans>")
										.getBytes()),
						ArchivePaths.create("beans.xml"));
	}
	
	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	@AfterClass
	public static void cleanUp() {
		
		SsmsSyncServiceProviderInterface syncServiceProvider = CDIUtils.getReference(SsmsSyncServiceProviderInterface.class);
		
		syncServiceProvider.onModuleShutdown();
		
		UnitTestUtils.uninstallAllDatabaseTables(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}
}
