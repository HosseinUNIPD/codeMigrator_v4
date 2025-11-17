package com.kobil.ssms.kernel.logic.tenant;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

import java.util.UUID;

import javax.validation.constraints.NotNull;

import org.mockito.Mockito;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;

public class TenantContextUTMock extends TenantContext {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private KernelTenant currentKernelTenant;

	private KernelTenant backupKernelTenant;

	public TenantContextUTMock(UUID masterUUID) {
		masterTenant = new MasterTenantMock(masterUUID);
		this.kernelTenantLogic = mock(KernelTenantLogic.class);
		try {
			Mockito.when(this.kernelTenantLogic.validateAndGetTenant(any(UUID.class)))
					.thenAnswer(i -> fakeTenant(i.getArgumentAt(0, UUID.class)));
		} catch (KernelTenantException e) {
			fail("Caught exception: " + e.getMessage());
		}

	}

	@Override
	public UUID getKsTenantId() {
		return ksTenantId;
	}

	@Override
	public String getTenantId() {
		if (ksTenantId == null) {
			return null;
		}

		if (currentKernelTenant == null) {
			currentKernelTenant = fakeTenant(ksTenantId);
		}

		return currentKernelTenant.getTenantId();
	}

	@Override
	public void initTenantByKsTenantId(UUID ksTenantId) throws KernelTenantException {
		this.ksTenantId = ksTenantId;
		if (ksTenantId != null) {
			currentKernelTenant = fakeTenant(ksTenantId);
			this.tenantId = currentKernelTenant.getTenantId();
		}
	}

	@Override
	public void switchToMasterTenant() {
		backupKernelTenant = currentKernelTenant;
		currentKernelTenant = ((MasterTenantMock) masterTenant).getKernelTenant();
		ksTenantId = currentKernelTenant.getId();
		tenantId = currentKernelTenant.getTenantId();
	}

	@Override
	public void switchTenant(UUID ksTenantId) {
		backupKernelTenant = currentKernelTenant;
		currentKernelTenant = fakeTenant(ksTenantId);
		this.ksTenantId = currentKernelTenant.getId();
		this.tenantId = currentKernelTenant.getTenantId();
	}

	@Override
	public void switchBackToCurrentTenant() {
		currentKernelTenant = backupKernelTenant;
		ksTenantId = backupKernelTenant == null ? null : backupKernelTenant.getId();
		tenantId = backupKernelTenant == null ? null : backupKernelTenant.getTenantId();

		backupKernelTenant = null;
	}

	@Override
	public boolean isCurrentTenantMaster() {
		return masterTenant.getKsTenantId().equals(currentKernelTenant.getId());
	}

	public static KernelTenant fakeTenant(@NotNull UUID ksTenantId) {
		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setContactEmail(ksTenantId + "@kobil.com");
		kernelTenant.setContactPhone("0624130041");
		kernelTenant.setId(ksTenantId);
		kernelTenant.setTenantId(ksTenantId.toString());
		kernelTenant.setMaster(true);
		kernelTenant.setDefaultTenant(true);
		kernelTenant.setFullName(ksTenantId.toString());
		return kernelTenant;
	}

	public static class MasterTenantMock extends MasterTenant {
		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		private KernelTenant kernelTenant;

		private KernelTenant getKernelTenant() {
			return kernelTenant;
		}

		public MasterTenantMock(@NotNull UUID ksTenantId) {
			this.kernelTenant = fakeTenant(ksTenantId);
		}

		@Override
		public UUID getKsTenantId() {
			return kernelTenant.getId();
		}

		@Override
		public KernelTenant getMasterTenant() {
			return kernelTenant;
		}
	}
}
