package com.kobil.ssms.kernel.logic.tenant;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.util.HibernateUtils;

/**
 * Represent default tenant in the system.  
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class DefaultTenant {
	
	private static final Logger logger = Logger.getLogger(DefaultTenant.class);

	static final String MSG_DEFAULT_TENANT_NOT_FOUND = "Default-Tenant not found. There should be at least one Default-Tenant available in the system.";

	private volatile KernelTenant tenant;

	@Inject
	EntityManagerProducer emp;
	
	@PostConstruct
	public void init() {
		try {
			tenant = getDefaultTenant();
		} catch(KernelTenantRuntimeException e) {
			logger.warn(MSG_DEFAULT_TENANT_NOT_FOUND);
			tenant = null;
		}
	}

	/**
	 * Returns the Default-Tenant from local cache, if it is exist, otherwise from Database.
	 * 
	 * @return {@code KernelTenant} object
	 * 
	 * @throws KernelTenantRuntimeException if Default-Tenant does not exist in Database.
	 */
	public KernelTenant get() {
		if (tenant == null) {
			synchronized (DefaultTenant.class) {
				if (tenant == null) {
					tenant = getDefaultTenant();
				}
			}
		}

		return tenant;
	}

	/**
	 * clears the default tenant from cache
	 * 
	 */
	public void clearLocalCache() {
		synchronized (DefaultTenant.class) {
			tenant = null;
		}
	}

	/**
	 * Returns the Default-Tenant from Database.
	 * 
	 * @return {@code KernelTenant} object
	 * 
	 * @throws KernelTenantRuntimeException if Default-Tenant does not exist in Database.
	 */
	private KernelTenant getDefaultTenant() {
		EntityManager entityManager = null;

		try {
			entityManager = emp.getUnmanagedEntitymanagerWithoutFilter();

			CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

			CriteriaQuery<KernelTenant> criteriaQuery = criteriaBuilder.createQuery(KernelTenant.class);

			Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);

			Predicate predicateDefaultTenant = criteriaBuilder.isTrue(root.get(KernelTenant_.defaultTenant));

			Predicate predicateStatus = criteriaBuilder.equal(root.get(KernelTenant_.status), TenantStatus.ACTIVE);

			criteriaQuery.where(criteriaBuilder.and(predicateDefaultTenant, predicateStatus));

			return entityManager.createQuery(criteriaQuery)
					.setHint(HibernateUtils.CACHEABLE, true)
					.setHint(HibernateUtils.CACHE_REGION, KernelTenant.QUERY_REGION_DEFAULT_TENANT)
					.setMaxResults(1)
					.getSingleResult();
			
		} catch (NoResultException | EntityNotFoundException e) {
			throw new KernelTenantRuntimeException(KernelTenantRuntimeException.ErrorCode.DEFAULT_TENANT_NOT_FOUND,
					MSG_DEFAULT_TENANT_NOT_FOUND);
		} finally {
			EntityManagerHelper.close(entityManager);
		}
	}
}
