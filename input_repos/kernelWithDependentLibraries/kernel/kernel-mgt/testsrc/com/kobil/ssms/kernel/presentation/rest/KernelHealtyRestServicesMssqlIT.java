package com.kobil.ssms.kernel.presentation.rest;

import com.kobil.ssms.test.EntityManagerMsSqlProducer;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.test.EntityManagerMySqlProducer;
import com.kobil.ssms.test.UnitTestUtils;

public class KernelHealtyRestServicesMssqlIT extends KernelHealtyRestServicesAbstract {
	
	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap
				.create(JavaArchive.class, "test.jar")
				.addClasses(
						addDependencies(EntityManagerMsSqlProducer.class))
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
		EntityManagerProducer emp = CDIUtils.getReference(EntityManagerProducer.class);
		emp.setDbtype(DatabaseTypes.MSSQL);
		UnitTestUtils.createDatabaseTable(DatabaseTypes.MSSQL, KernelModuleControl.ID);
	}

}

