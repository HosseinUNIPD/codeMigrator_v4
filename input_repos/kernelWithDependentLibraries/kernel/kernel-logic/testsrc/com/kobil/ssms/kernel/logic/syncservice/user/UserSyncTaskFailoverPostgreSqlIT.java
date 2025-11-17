package com.kobil.ssms.kernel.logic.syncservice.user;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.EntityManagerPostgreSqlProducer;
import com.kobil.ssms.test.UnitTestUtils;

public class UserSyncTaskFailoverPostgreSqlIT extends UserSyncTaskFailoverAbstract {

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
    public void setup() throws Exception {
        super.setup();
    }

    protected void createDatabaseTable() throws Exception {
        UnitTestUtils.createDatabaseTable(DatabaseTypes.POSTGRESQL, KernelModuleControl.ID);
    }

    @After
    public void cleanUp() {
        UnitTestUtils.uninstallAllDatabaseTables(DatabaseTypes.POSTGRESQL, KernelModuleControl.ID);
    }
}

