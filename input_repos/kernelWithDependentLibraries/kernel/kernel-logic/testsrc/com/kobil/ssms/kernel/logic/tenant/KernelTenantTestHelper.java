package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;

import static org.junit.Assert.fail;

import java.util.UUID;

import javax.persistence.EntityManager;

import org.apache.commons.lang.RandomStringUtils;

public final class KernelTenantTestHelper {


	private KernelTenantTestHelper() { }

	public static KernelTenant createMasterTenant() {
		return TenantBuilder.newTenant()
				.master(true)
				.defaultTenant(false)
				.build();
	}

	public static KernelTenant createSubTenant() {
		return TenantBuilder.newTenant()
				.master(false)
				.build();
	}

	public static KernelTenant createSubTenant(TenantStatus status) {
		return TenantBuilder.newTenant()
				.master(false)
				.status(status)
				.build();
	}

	public static KernelTenant createDefaultTenant() {
		return TenantBuilder.newTenant()
				.master(false)
				.defaultTenant(true)
				.build();
	}


	public static class TenantBuilder {

		String tenantId = RandomStringUtils.random(10, true, false);
		String fullName = RandomStringUtils.random(10, true, false);
		boolean isShared = true;
		boolean master = false;
		boolean defaultTenant = false;
		boolean suspended = false;
		TenantStatus status = TenantStatus.ACTIVE;

		public static TenantBuilder newTenant() {
			return new TenantBuilder();
		}

		private TenantBuilder() {}

		public KernelTenant build() {
			KernelTenant tenant = new KernelTenant();
			tenant.setTenantId(tenantId);
			tenant.setFullName(fullName);
			tenant.setShared(isShared);
			tenant.setMaster(master);
			tenant.setDefaultTenant(defaultTenant);
			tenant.setStatus(status);
			tenant.setSuspended(suspended);
			return tenant;
		}

		public TenantBuilder tenantId(String tenantId) {
			this.tenantId = tenantId;
			return this;
		}

		public TenantBuilder fullName(String fullName) {
			this.fullName = fullName;
			return this;
		}

		public TenantBuilder isShared(boolean isShared) {
			this.isShared = isShared;
			return this;
		}

		public TenantBuilder master(boolean master) {
			this.master = master;
			return this;
		}

		public TenantBuilder defaultTenant(boolean defaultTenant) {
			this.defaultTenant = defaultTenant;
			return this;
		}

		public TenantBuilder status(TenantStatus status) {
			this.status = status;
			return this;
		}

		public TenantBuilder suspended(boolean suspended) {
			this.suspended = suspended;
			return this;
		}
	}

	public static KernelTenant createSubtenantInDb(EntityManager em) {
		KernelTenant subTenant = createSubTenant();
		em.getTransaction().begin();
		em.persist(subTenant);
		em.flush();
		em.getTransaction().commit();
		return subTenant;
	}

	public static KernelTenant createSubtenantInDb(EntityManager em, TenantStatus status) {
		KernelTenant subTenant = createSubTenant(status);
		em.getTransaction().begin();
		em.persist(subTenant);
		em.flush();
		em.getTransaction().commit();
		return subTenant;
	}

	public static void setDefaultTenant(KernelTenantLogic kernelTenantLogic, EntityManager em, UUID uuid, boolean isDefault) throws KernelTenantException {
		KernelTenant tenantEntity = null;
		try {
			tenantEntity = kernelTenantLogic.getKernelTenantByKsTenantId(uuid);
		} catch (KernelTenantException e) {
			fail("Fail retrieving masterTenant");
		}

		try {
			em.getTransaction().begin();
			tenantEntity.setDefaultTenant(isDefault);
			em.merge(tenantEntity);
			em.flush();
			em.getTransaction().commit();
		} catch (Exception e) {
			fail("Fail setDefaultTenant to " + isDefault);
		}
	}
}
