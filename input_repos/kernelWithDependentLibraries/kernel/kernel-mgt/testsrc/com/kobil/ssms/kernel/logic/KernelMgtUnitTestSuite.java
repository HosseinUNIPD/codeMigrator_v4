package com.kobil.ssms.kernel.logic;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import com.kobil.ssms.codec.Base64Test;
import com.kobil.ssms.kernel.logic.activationdata.ActivationDataHelperTest;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingUtilsTest;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogicHSqlTest;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogicTest;
import com.kobil.ssms.kernel.logic.auditing.SsmsAuditUtilsTest;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicExceptionTest;
import com.kobil.ssms.kernel.logic.codec.tlv.SimpleTLVDataTest;
import com.kobil.ssms.kernel.logic.codec.tlv.SimpleTLVParserTest;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtilsTest;
import com.kobil.ssms.kernel.presentation.b2b.GroupManagementFunctionsWSHSQLTest;
import com.kobil.ssms.kernel.presentation.b2b.GroupManagementFunctionsWsTest;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWsHSQLTest;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWsTest;
import com.kobil.ssms.kernel.presentation.jsf.KernelGroupHelperHSqlTest;
import com.kobil.ssms.kernel.presentation.jsf.RoleCertificateCreatorBeanTest;
import com.kobil.ssms.kernel.presentation.jsf.dbtextresources.DbAddKeyBeanTest;
import com.kobil.ssms.kernel.presentation.jsf.dbtextresources.DbDeletionBeanTest;
import com.kobil.ssms.kernel.presentation.jsf.dbtextresources.DbTextLanguageBeanTest;
import com.kobil.ssms.kernel.presentation.jsf.licencing.SsmsCaManagementBeanTest;
import com.kobil.ssms.kernel.presentation.jsf.roles.EditOperatorBeanTest;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantStatisticHelperTest;
import com.kobil.ssms.kernel.realm.SsmsLoginFilterNoSoapHsqlTest;
import com.kobil.ssms.kernel.realm.SsmsLoginFilterSoapHsqlTest;
import com.kobil.ssms.kernel.realm.SsmsLoginFilterSoap_CorrectSoapResponseIsDisabledHsqlTest;
import com.kobil.ssms.kernel.realm.SsmsLoginFilterTest;

@RunWith(Suite.class)

@Suite.SuiteClasses({ KernelMgtAuditingLogicHSqlTest.class, KernelMgtAuditingLogicTest.class,
		MonitorLogicHsqlTest.class, MonitorLogicTest.class, GroupManagementFunctionsWSHSQLTest.class,
		GroupManagementFunctionsWsTest.class, KernelManagementWsHSQLTest.class, KernelManagementWsTest.class,
		KernelGroupHelperHSqlTest.class, SsmsCaManagementBeanTest.class, RoleCertificateCreatorBeanTest.class,
		EditOperatorBeanTest.class, KernelTenantStatisticHelperTest.class, SsmsLoginFilterNoSoapHsqlTest.class,
		SsmsLoginFilterSoapHsqlTest.class, SsmsLoginFilterSoap_CorrectSoapResponseIsDisabledHsqlTest.class,
		SsmsLoginFilterTest.class, ActivationDataHelperTest.class, CACreationLogicExceptionTest.class,
		SimpleTLVDataTest.class, SimpleTLVParserTest.class, KernelAuditingUtilsTest.class, SsmsAuditUtilsTest.class,
		Base64Test.class, DbAddKeyBeanTest.class, DbDeletionBeanTest.class, DbTextLanguageBeanTest.class,
		DiagnosticUtilsTest.class})

public class KernelMgtUnitTestSuite {

}
