package com.kobil.ssms.kernel.logic.dbresources;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.test.EntityManagerPostgreSqlProducer;
import com.kobil.ssms.test.UnitTestUtils;

public class DbTextResourcesPostgreSqlIT extends DbTextResourcesAbstract {
	static final DatabaseTypes databaseType = DatabaseTypes.POSTGRESQL;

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
		UnitTestUtils.createDatabaseTable(databaseType, MODULE_ID);
	}
}
