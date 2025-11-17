package com.kobil.ssms.kernel.logic.auditing;

import com.kobil.ssms.kernel.logic.util.ObjectUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest(ObjectUtils.class)
public class SsmsAuditUtilsTest {
    private static String EXPECTED_RESULT = "Error, providing details for modification.";

    @Test(expected = NullPointerException.class)
    public void getAuditByComparingObjContainsList_oldObject_failed() {
        String result = SsmsAuditUtils.getAuditByComparingObjContainsList(null, new Object());
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test(expected = NullPointerException.class)
    public void getAuditByComparingObjContainsList_newObject_failed() {
        String result = SsmsAuditUtils.getAuditByComparingObjContainsList(new Object(), null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test
    public void getAuditByComparingObjContainsList_succeed() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(ObjectUtils.class);
        when(ObjectUtils.compareObjectsContainsList(null, null)).thenReturn(EXPECTED_RESULT);
        String result = SsmsAuditUtils.getAuditByComparingObjContainsList(null, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test()
    public void getAuditByComparingObjContainsList_NoSuchFieldException() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(ObjectUtils.class);
        when(ObjectUtils.compareObjectsContainsList(Mockito.<Object>any(), Mockito.<Object>any())).thenThrow(new NoSuchFieldException());
        String result = SsmsAuditUtils.getAuditByComparingObjContainsList(null, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test()
    public void getAuditByComparingObjContainsList_IllegalAccessException() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(ObjectUtils.class);
        when(ObjectUtils.compareObjectsContainsList(null, null)).thenThrow(new IllegalAccessException());
        String result = SsmsAuditUtils.getAuditByComparingObjContainsList(null, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test(expected = NullPointerException.class)
    public void getAuditDetailsByComparingObj_oldObject_failed() {
        SsmsAuditUtils.getAuditDetailsByComparingObj(null, new Object());
    }

    @Test(expected = NullPointerException.class)
    public void getAuditDetailsByComparingObj_newObject_failed() {
        SsmsAuditUtils.getAuditDetailsByComparingObj(new Object(), null);
    }


    @Test
    public void getAuditDetailsByComparingObj_succeed() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(ObjectUtils.class);
        when(ObjectUtils.compareObjects(null, null)).thenReturn(EXPECTED_RESULT);
        String result = SsmsAuditUtils.getAuditDetailsByComparingObj(null, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test()
    public void getAuditDetailsByComparingObj_NoSuchFieldException() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(ObjectUtils.class);
        when(ObjectUtils.compareObjects(Mockito.any(), Mockito.any())).thenThrow(new NoSuchFieldException());
        String result = SsmsAuditUtils.getAuditDetailsByComparingObj(null, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }

    @Test()
    public void getAuditDetailsByComparingObj_IllegalAccessException() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(ObjectUtils.class);
        when(ObjectUtils.compareObjects(null, null)).thenThrow(IllegalAccessException.class);
        String result = SsmsAuditUtils.getAuditDetailsByComparingObj(null, null);
        Assert.assertNotNull(result);
        Assert.assertEquals(EXPECTED_RESULT, result);
    }
}
