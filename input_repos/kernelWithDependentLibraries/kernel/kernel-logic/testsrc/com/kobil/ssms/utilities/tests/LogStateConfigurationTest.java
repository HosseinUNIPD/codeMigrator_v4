/**
 * 
 */
package com.kobil.ssms.utilities.tests;

import java.util.Arrays;

import com.kobil.ssms.kernel.logic.reporting.LogStateConfiguration;
import com.kobil.ssms.kernel.logic.reporting.LogStates;

import junit.framework.TestCase;

/**
 * @author Lucas Satabin
 * 
 */
public class LogStateConfigurationTest extends TestCase {

    private static final String S_OK = LogStates.S_OK.name();
    private static final String S_FAILED = LogStates.S_FAILED.name();
    private static final String C_OK = "C_OK";
    private static final String C_FAILED = LogStates.C_FAILED.name();
    private static final String C_CANCELED = "C_CANCELED";
    private static final String C_NOT_NEEDED = "C_NOT_NEEDED";

    private LogStateConfiguration logStateConfig;
    /*
     * (non-Javadoc)
     * 
     * @see junit.framework.TestCase#setUp()
     */
	protected void setUp() throws Exception {
		// Properties config = PropertiesUtils.loadProp(new File("testdata/logStates.properties"));
		logStateConfig = new LogStateConfiguration("C_OK,C_FAILED,C_CANCELED,C_NOT_NEEDED",
				"C_CANCELED,C_NOT_NEEDED,S_OK");
	}

    /**
     * Test method for
     * {@link com.kobil.ssms.kernel.logic.reporting.LogStateConfiguration#isToLog(java.lang.String)}
     * .
     */
    public void testIsToLog() {

        assertTrue(logStateConfig.isToLog(C_OK));
        assertTrue(logStateConfig.isToLog(C_FAILED));
        assertTrue(logStateConfig.isToLog(S_FAILED));
        assertFalse(logStateConfig.isToLog(S_OK));
        assertFalse(logStateConfig.isToLog(C_CANCELED));
        assertFalse(logStateConfig.isToLog(C_NOT_NEEDED));

    }

    /**
     * Test method for
     * {@link com.kobil.ssms.kernel.logic.reporting.LogStateConfiguration#getClientAll()}
     * .
     */
    public void testGetUpdateAll() {

        String[] updateAll = logStateConfig.getClientAll();
        String[] expectedUpdate = new String[] { C_CANCELED, C_FAILED,
                C_NOT_NEEDED, C_OK };

        Arrays.sort(updateAll);
        assertTrue(Arrays.equals(expectedUpdate, updateAll));

    }

//    /**
//     * Test method for
//     * {@link com.kobil.ssms.kernel.logic.reporting.LogStateConfiguration#getClientSuccessful()}
//     * .
//     */
//    public void testGetUpdateSuccessful() {
//        String[] updateSuccessful = logStateConfig.getClientSuccessful();
//        String[] expectedSuccessful = new String[] { C_OK };
//
//        Arrays.sort(updateSuccessful);
//        assertTrue(Arrays.equals(expectedSuccessful, updateSuccessful));
//    }
//
//    /**
//     * Test method for
//     * {@link com.kobil.ssms.kernel.logic.reporting.LogStateConfiguration#getClientFailed()}
//     * .
//     */
//    public void testGetUpdateFailed() {
//        String[] updateFailed = logStateConfig.getClientFailed();
//        String[] expectedFailed = new String[] { C_FAILED };
//
//        Arrays.sort(updateFailed);
//        assertTrue(Arrays.equals(expectedFailed, updateFailed));
//    }
//
//    /**
//     * Test method for
//     * {@link com.kobil.ssms.kernel.logic.reporting.LogStateConfiguration#getClientCanceled()}
//     * .
//     */
//    public void testGetUpdateCanceled() {
//        String[] updateCanceled = logStateConfig.getClientCanceled();
//        String[] expectedCanceled = new String[] { C_CANCELED };
//
//        Arrays.sort(updateCanceled);
//        assertTrue(Arrays.equals(expectedCanceled, updateCanceled));
//    }
}
