package com.kobil.ssms.kernel.realm;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.EntityManagerPostgreSqlProducer;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public class SsmsLoginFilterSoapSubtenantIsDefaultPostgreSqlIT extends SsmsLoginFilterSoapSubtenantIsDefaultAbstract {
	
	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap
				.create(JavaArchive.class, "test.jar")
				.addClasses(addDependencies(EntityManagerPostgreSqlProducer.class))
				.addAsManifestResource(
						new ByteArrayAsset(
								("<beans><interceptors><class>"
										+ EntityTransactionInterceptor.class
												.getName() + "</class></interceptors></beans>")
										.getBytes()),
						ArchivePaths.create("beans.xml"));
	}
	
	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.POSTGRESQL, KernelModuleControl.ID);
	}

	/* Necessary, because we need a special behaviour for Oracle
	 * (non-Javadoc)
	 * @see com.kobil.ssms.asm.logic.management.SsmsLoginFilterSoapAbstract#getDataBaseType()
	 */
	@Override
	public DatabaseTypes getDataBaseType() {
		return DatabaseTypes.POSTGRESQL;
	}
}
