package com.kobil.ssms.kernel.logic.ca;

import org.junit.Assert;
import org.junit.Test;

public class CACreationLogicExceptionTest {
    @Test
    public void CACreationLogicException_getErrorCode() {
        CACreationLogicException.CACreationLogicErrorCode initialErrorCode = CACreationLogicException.CACreationLogicErrorCode.OK;
        CACreationLogicException caCreationLogicException = new CACreationLogicException(initialErrorCode);
        Assert.assertEquals(initialErrorCode, caCreationLogicException.getErrorCode());
    }

    @Test
    public void CACreationLogicException_getMesage() {
        CACreationLogicException.CACreationLogicErrorCode initialErrorCode = CACreationLogicException.CACreationLogicErrorCode.OK;
        String initalMessage = "IM_1";
        CACreationLogicException caCreationLogicException = new CACreationLogicException(initialErrorCode, initalMessage);
        Assert.assertEquals(initialErrorCode, caCreationLogicException.getErrorCode());
        Assert.assertEquals(initalMessage, caCreationLogicException.getMessage());
    }

    @Test
    public void CACreationLogicException_getId() {
        CACreationLogicException.CACreationLogicErrorCode initialErrorCode = CACreationLogicException.CACreationLogicErrorCode.OK;
        String initalMessage = "IM_1";
        CACreationLogicException caCreationLogicException = new CACreationLogicException(initialErrorCode, initalMessage);
        Assert.assertEquals(initialErrorCode, caCreationLogicException.getErrorCode());
        Assert.assertEquals(initialErrorCode.getID(), caCreationLogicException.getErrorCode().getID());
        Assert.assertEquals(initalMessage, caCreationLogicException.getMessage());
    }

    @Test
    public void CACreationLogicException_Throwable_null() {
        CACreationLogicException.CACreationLogicErrorCode initialErrorCode = CACreationLogicException.CACreationLogicErrorCode.OK;
        String initalMessage = "IM_1";
        Throwable cause = null;
        CACreationLogicException caCreationLogicException = new CACreationLogicException(initialErrorCode, initalMessage, cause);
        Assert.assertEquals(initialErrorCode, caCreationLogicException.getErrorCode());
        Assert.assertEquals(initalMessage, caCreationLogicException.getMessage());
        Assert.assertNull(caCreationLogicException.getCause());
    }

    @Test
    public void CACreationLogicException_Throwable_not_null() {
        CACreationLogicException.CACreationLogicErrorCode initialErrorCode = CACreationLogicException.CACreationLogicErrorCode.OK;
        String initalMessage = "IM_1";
        String initialMessageThrowable = "IMC_1";
        Throwable cause = new Throwable(initialMessageThrowable);
        CACreationLogicException caCreationLogicException = new CACreationLogicException(initialErrorCode, initalMessage, cause);
        Assert.assertEquals(initialErrorCode, caCreationLogicException.getErrorCode());
        Assert.assertEquals(initalMessage, caCreationLogicException.getMessage());
        Assert.assertNotNull(caCreationLogicException.getCause());
        Assert.assertEquals(initialMessageThrowable, caCreationLogicException.getCause().getMessage());
    }
}
