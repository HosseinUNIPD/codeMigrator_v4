package com.kobil.ssms.kernel.logic.activationdata;

import com.kobil.ssms.kernel.entity.KernelActivationdata;
import org.apache.commons.lang.time.DateUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ActivationDataHelper.class})
public class ActivationDataHelperTest {
    private String activationPWD;

    @Before
    public void setup() {
        activationPWD = "ACTIVATION_PWD";
    }

    @After
    public void tearDown() {
        activationPWD = null;
    }

    @Test
    public void checkForValidActivationDataTest_null() {
        Set<KernelActivationdata> acDatas = new HashSet<>();
        KernelActivationdata kernelActivationdataMock = mock(KernelActivationdata.class);
        Mockito.when(kernelActivationdataMock.getActivationPWDNotAfter()).thenReturn(DateUtils.addHours(new Date(), -1));
        Mockito.when(kernelActivationdataMock.getActivationPWD()).thenReturn(activationPWD);
        acDatas.add(kernelActivationdataMock);
        KernelActivationdata entity = ActivationDataHelper.checkForValidActivationData(acDatas, activationPWD);
        assertNull(entity);
    }

    @Test
    public void checkForValidActivationDataTest_empty_list_null() {
        Set<KernelActivationdata> acDatas = new HashSet<>();
        String activationPWD = "APWS_1";
        KernelActivationdata entity = ActivationDataHelper.checkForValidActivationData(acDatas, activationPWD);
        assertNull(entity);
    }

    @Test
    public void checkForValidActivationDataTest_success() {
        Set<KernelActivationdata> acDatas = new HashSet<>();
        String activationPWD = "APWS_1";
        KernelActivationdata kernelActivationdataMock = mock(KernelActivationdata.class);
        Mockito.when(kernelActivationdataMock.getActivationPWDNotAfter()).thenReturn(DateUtils.addHours(new Date(), 1));
        Mockito.when(kernelActivationdataMock.getActivationPWD()).thenReturn(activationPWD);
        acDatas.add(kernelActivationdataMock);
        KernelActivationdata entity = ActivationDataHelper.checkForValidActivationData(acDatas, activationPWD);
        assertNotNull(entity);
        assertEquals(entity.hashCode(), kernelActivationdataMock.hashCode());
    }
}
