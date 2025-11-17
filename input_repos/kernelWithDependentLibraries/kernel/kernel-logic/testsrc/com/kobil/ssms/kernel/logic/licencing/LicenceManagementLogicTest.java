package com.kobil.ssms.kernel.logic.licencing;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.persistence.EntityManager;

import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.UserSession;

/**
 * 
 * @author Christian Valentin / FlexSecure GmbH
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class LicenceManagementLogicTest {
	
	@Test
	public void testMe() {
		KernelConfig mockedKC = mock(KernelConfig.class);

		KernelConfigLogic kernelConfigLogic = mock(KernelConfigLogic.class);
		when(kernelConfigLogic.getKernelConfig(
				KernelModuleControl.ID, LicenceManagementLogic.CONFIG_ACTIVELICENCE_FILE)
				).thenReturn(mockedKC);

		EntityManager mockedEM = mock(EntityManager.class);

		LicenceManagementLogic b = new LicenceManagementLogic();
		b.em = mockedEM;
		b.kernelConfigLogic = kernelConfigLogic;
		b.userSession = mock(UserSession.class);

		b.writeLicenceToDB("lala");
		verify(mockedKC, times(1)).setValue("lala");
	}
	
}
