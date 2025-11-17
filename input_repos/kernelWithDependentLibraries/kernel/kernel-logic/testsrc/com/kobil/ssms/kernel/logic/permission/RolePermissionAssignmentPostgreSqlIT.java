package com.kobil.ssms.kernel.logic.permission;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.Before;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.EntityManagerPostgreSqlProducer;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author DM KOBIL Systems GmbH
 * 
 */
public class RolePermissionAssignmentPostgreSqlIT extends RolePermissionAssignmentAbstract {

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap
				.create(JavaArchive.class, "test.jar")
				.addClasses(
						addDependencies(EntityManagerPostgreSqlProducer.class))
				.addAsManifestResource(
						new ByteArrayAsset(
								("<beans><interceptors><class>"
										+ EntityTransactionInterceptor.class
												.getName()
										+ "</class></interceptors></beans>")
										.getBytes()),
						ArchivePaths.create("beans.xml"));
	}
	
	@Override
	@Before
	public void setUp() throws Exception {
		databaseType = DatabaseTypes.POSTGRESQL;
		super.setUp();
	}
	
	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.POSTGRESQL, KernelModuleControl.ID);
	}

}
