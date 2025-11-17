/**
 * 
 */
package com.kobil.ssms.utilities.tests;

import java.util.Arrays;

import com.kobil.ssms.kernel.logic.logic.reporting.LogStateConfiguration;
import com.kobil.ssms.kernel.logic.logic.reporting.LogStates;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Lucas Satabin / Joachim Frank
 * 
 */
public class LogStateConfigurationTest {

    private static final String S_OK = LogStates.S_OK.name();
    private static final String S_FAILED = LogStates.S_FAILED.name();
    private static final String C_OK = "C_OK";
    private static final String C_FAILED = LogStates.C_FAILED.name();
    private static final String C_CANCELED = "C_CANCELED";
    private static final String C_NOT_NEEDED = "C_NOT_NEEDED";

    private static LogStateConfiguration logStateConfig;

    @BeforeAll
	protected static void setUp() throws Exception {
		logStateConfig = new LogStateConfiguration("C_OK,C_FAILED,C_CANCELED,C_NOT_NEEDED",
				"C_CANCELED,C_NOT_NEEDED,S_OK");
	}

    @Test
    public void isToLog() {
        assertTrue(logStateConfig.isToLog(C_OK));
        assertTrue(logStateConfig.isToLog(C_FAILED));
        assertTrue(logStateConfig.isToLog(S_FAILED));
        assertFalse(logStateConfig.isToLog(S_OK));
        assertFalse(logStateConfig.isToLog(C_CANCELED));
        assertFalse(logStateConfig.isToLog(C_NOT_NEEDED));
    }

    @Test
    public void getUpdateAll() {
        String[] updateAll = logStateConfig.getClientAll();
        String[] expectedUpdate = new String[] { C_CANCELED, C_FAILED,
                C_NOT_NEEDED, C_OK };

        Arrays.sort(updateAll);
        assertArrayEquals(expectedUpdate, updateAll);
    }
}
