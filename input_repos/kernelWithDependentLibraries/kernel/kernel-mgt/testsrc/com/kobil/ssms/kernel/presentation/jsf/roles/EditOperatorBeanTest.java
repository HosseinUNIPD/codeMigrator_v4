package com.kobil.ssms.kernel.presentation.jsf.roles;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;

@RunWith(MockitoJUnitRunner.class)
public class EditOperatorBeanTest {

	@InjectMocks
	private EditOperatorBean operatorBean;

	@Mock
	private RoleCertificateManager roleCertificateManager;

	@Mock
	private KernelSettings kernelSettings;

	@Mock
	private KernelConfigLogic kernelConfigLogic;

	@Mock
	TenantContext tenantCtx;

	@Mock
	private UserSession userSession;

	@Mock
	private JSFKernelBean jsfKernelBean;

	@Before
	public void init() {
		String emailPattern = "[a-zA-Z0-9.\\-!#$%&'*+/=?^_`{|}~]+@[a-zA-Z0-9.\\-!#$%&'*+/=?^_`{|}~]+\\.[a-zA-Z]{2,4}";

		UUID currentTenantId = UUID.randomUUID();

		tenantCtx = mock(TenantContext.class);
		when(tenantCtx.getKsTenantId()).thenReturn(currentTenantId);

		when(tenantCtx.getKsTenantId()).thenReturn(currentTenantId);
		when(kernelSettings.getRolesEmailAddressPattern()).thenReturn(emailPattern);
	}

	@Test
	public void should_add_current_tenant_name_at_CN() {
		String name = "kobil";
		mockOperatorBean("kobil");
		when(kernelConfigLogic.getSsmsCaPassPhrase()).thenReturn(null);
		operatorBean.action_changeOperator();

		ArgumentCaptor<CertificateDataObject> argument = ArgumentCaptor.forClass(CertificateDataObject.class);
		try {
			verify(roleCertificateManager).addCertificate(argument.capture());
			assertEquals(name, argument.getValue().getCn());
			assertFalse("CN must not contains tenantUUID",
					argument.getValue().getCn().contains(tenantCtx.getKsTenantId().toString()));
		} catch (RoleCertificateLogicException e) {
			fail();
		}

	}

	@Test
	public void should_add_current_tenant_name_at_CN_WithstoredCA() {
		String name = "kobil";
		mockOperatorBean(null);
		when(kernelConfigLogic.getSsmsCaPassPhrase()).thenReturn("kobil");
		operatorBean.action_changeOperator();

		ArgumentCaptor<CertificateDataObject> argument = ArgumentCaptor.forClass(CertificateDataObject.class);
		try {
			verify(roleCertificateManager).addCertificate(argument.capture());
			assertEquals(name, argument.getValue().getCn());
			//TODO:It should be rechecked.
			assertFalse("CN must not contains tenantUUID",
					argument.getValue().getCn().contains(tenantCtx.getKsTenantId().toString()));
		} catch (RoleCertificateLogicException e) {
			fail();
		}

	}

	// this mock helps to pass EditOperatorBean#checkInputs() method
 	private void mockOperatorBean(String SssmsCA) {
		operatorBean.setEditMode(Boolean.FALSE);
		operatorBean.setName("kobil");
		operatorBean.setEmail("kobil@mail.com");
		operatorBean.setSelectedRoleId(1);
		operatorBean.setPassPhrase("kobil");
		operatorBean.setCaPassPhrase(SssmsCA);
		operatorBean.setShowClientPassword(true);
	}
}
