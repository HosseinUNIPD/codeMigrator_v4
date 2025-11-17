package com.kobil.ssms.kernel.presentation;

import static org.junit.extensions.cpsuite.SuiteType.RUN_WITH_CLASSES;
import static org.junit.extensions.cpsuite.SuiteType.TEST_CLASSES;

import org.junit.extensions.cpsuite.ClasspathSuite;
import org.junit.extensions.cpsuite.ClasspathSuite.ClassnameFilters;
import org.junit.extensions.cpsuite.ClasspathSuite.SuiteTypes;
import org.junit.runner.RunWith;

@RunWith(ClasspathSuite.class)
@ClassnameFilters({"com.kobil.ssms.kernel.presentation.*.*Test"})
@SuiteTypes({RUN_WITH_CLASSES, TEST_CLASSES})
public class KernelManagementUnitTestSuite {

}
