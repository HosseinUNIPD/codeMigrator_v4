package com.kobil.ssms.kernel.realm;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)

@Suite.SuiteClasses({ SsmsLoginFilterAbsSyncHsqlTest.class, SsmsLoginFilterNoSoapIamEnabledHSqlTest.class,
                            SsmsLoginFilterNoSoapIamEnabledPart2HSqlTest.class, SsmsLoginFilterSoap_CorrectSoapResponseIsDisabledHsqlTest.class,
                            SsmsLoginFilterSoapIamEnabledHSqlTest.class, SsmsLoginFilterTest.class })
public class SsmsLoginFilterUnitTestSuite {
}
