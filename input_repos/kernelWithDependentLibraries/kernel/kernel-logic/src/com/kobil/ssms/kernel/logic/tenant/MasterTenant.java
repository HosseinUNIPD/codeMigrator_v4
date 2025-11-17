package com.kobil.ssms.kernel.logic.tenant;

import java.io.Serializable;
import java.util.UUID;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException.ErrorCode;
import com.kobil.ssms.kernel.logic.util.HibernateUtils;

/**
 * Represents Master Tenant
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class MasterTenant implements Serializable {

	private static final long serialVersionUID = 8680079542993529583L;
	
	private static Logger logger = LogManager.getLogger(MasterTenant.class);

	private UUID ksTenantId;

	@Inject
	EntityManagerProducer emp;

	@PostConstruct
	public void init() {
		ksTenantId = getMasterTenant().getId();
	}
	
	public UUID getKsTenantId() {
		return ksTenantId;
	}
	
	public KernelTenant getMasterTenant() {
		EntityManager em = null;

		try {
			em = emp.getUnmanagedEntitymanagerWithoutFilter();
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<KernelTenant> cQuery = cb.createQuery(KernelTenant.class);
			Root<KernelTenant> root = cQuery.from(KernelTenant.class);
			cQuery.where(cb.equal(root.get(KernelTenant_.master), true));
			return em.createQuery(cQuery)
					.setHint(HibernateUtils.CACHEABLE, true)
					.setHint(HibernateUtils.CACHE_REGION, KernelTenant.QUERY_REGION_MASTER_TENANT)
					.getSingleResult();
		} catch (NoResultException | EntityNotFoundException e) {
			logger.error("Error determining master tenant!", e);
			throw new KernelTenantRuntimeException(ErrorCode.MASTER_TENANT_NOT_FOUND,
					"Master-Tenant not found. There must be exacly one Master-Tenant in the system.");
		} finally {
			EntityManagerHelper.close(em);
		}
	}
}
