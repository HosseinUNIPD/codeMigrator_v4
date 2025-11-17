package com.kobil.ssms.kernel.logic.tenant;

import java.util.UUID;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = { "com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract", "com.kobil.ssms.kernel.logic.util.CDIUtils*" })
public class KernelTenantTest {
	
	@Spy
	DefaultTenant spyDefaultTenantBean = new DefaultTenant();
	
	@Mock
	KernelCommunicationLogic communicationLogic;// = new KernelCommunicationLogic();
	
	@Before
	public void setUp() {
		MockitoAnnotations.initMocks(this);
		
		PowerMockito.mockStatic(CDIUtils.class);
		Mockito.when(CDIUtils.getReference(DefaultTenant.class)).thenReturn(spyDefaultTenantBean);
		
		PowerMockito.mockStatic(KernelCommunicationLogicAbstract.class);
		Mockito.when(CDIUtils.getReference(KernelCommunicationInterface.class)).thenReturn(communicationLogic);
	}
	
	@Test
	public void modifyDefaultTenant_mustCleanLocalCache() throws LogicLayerException {
		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setId(UUID.randomUUID());
		kernelTenant.setDefaultTenant(true);
		
		Whitebox.setInternalState(spyDefaultTenantBean, "tenant", new KernelTenant());
		
		Mockito.verify(spyDefaultTenantBean, Mockito.never()).clearLocalCache();
		Mockito.verify(communicationLogic, Mockito.never()).triggerEvict2ndCache(KernelTenant.class,
				kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID, KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
		Mockito.verify(communicationLogic, Mockito.never()).triggerDefaultTenantRefresh();
		kernelTenant.update2ndLayerCache();
		Mockito.verify(spyDefaultTenantBean).clearLocalCache();
		Mockito.verify(communicationLogic).triggerEvict2ndCache(KernelTenant.class,
				kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID, KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
		Mockito.verify(communicationLogic).triggerDefaultTenantRefresh();
	}
	
	@Test
	public void modifyNonDefaultTenant_mustNotCleanLocalCache() throws LogicLayerException {
		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setId(UUID.randomUUID());
		kernelTenant.setDefaultTenant(false);
		
		KernelTenant currentDefaultKernelTenant = new KernelTenant();
		currentDefaultKernelTenant.setId(UUID.randomUUID());
		currentDefaultKernelTenant.setDefaultTenant(true);
		Whitebox.setInternalState(spyDefaultTenantBean, "tenant", currentDefaultKernelTenant);
		
		Mockito.verify(spyDefaultTenantBean, Mockito.never()).clearLocalCache();
		Mockito.verify(communicationLogic, Mockito.never()).triggerEvict2ndCache(KernelTenant.class,
				kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID, KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
		Mockito.verify(communicationLogic, Mockito.never()).triggerDefaultTenantRefresh();
		kernelTenant.update2ndLayerCache();
		Mockito.verify(spyDefaultTenantBean, Mockito.never()).clearLocalCache();
		Mockito.verify(communicationLogic).triggerEvict2ndCache(KernelTenant.class,
				kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID, KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
		Mockito.verify(communicationLogic, Mockito.never()).triggerDefaultTenantRefresh();
	}
	
	@Test
	public void modifyDefaultTenant_nowItIsNotDefault() throws LogicLayerException {
		UUID uuid = UUID.randomUUID();
		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setId(uuid);
		kernelTenant.setDefaultTenant(false);
		
		KernelTenant currentDefaultKernelTenant = new KernelTenant();
		currentDefaultKernelTenant.setDefaultTenant(true);
		currentDefaultKernelTenant.setId(uuid);
		Whitebox.setInternalState(spyDefaultTenantBean, "tenant", currentDefaultKernelTenant);
		
		Mockito.verify(spyDefaultTenantBean, Mockito.never()).clearLocalCache();
		Mockito.verify(communicationLogic, Mockito.never()).triggerEvict2ndCache(KernelTenant.class,
				kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID, KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
		Mockito.verify(communicationLogic, Mockito.never()).triggerDefaultTenantRefresh();
		kernelTenant.update2ndLayerCache();
		Mockito.verify(spyDefaultTenantBean).clearLocalCache();
		Mockito.verify(communicationLogic).triggerEvict2ndCache(KernelTenant.class,
				kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID, KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
		Mockito.verify(communicationLogic).triggerDefaultTenantRefresh();
	}
	
}
