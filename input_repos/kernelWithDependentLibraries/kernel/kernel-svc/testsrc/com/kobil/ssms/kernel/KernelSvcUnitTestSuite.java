package com.kobil.ssms.kernel;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWsHsqlTest;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWsTest;
import com.kobil.ssms.kernel.presentation.b2b.SoapFilterTest;

@RunWith(Suite.class)

@Suite.SuiteClasses({ KernelServicesWsHsqlTest.class, KernelServicesWsTest.class, SoapFilterTest.class, })

public class KernelSvcUnitTestSuite {
}
