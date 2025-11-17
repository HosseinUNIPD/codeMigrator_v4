package org.example.application;


import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.entities.KernelTenant;
import org.example.entities.KernelTenant_;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@ApplicationScoped
public class KernelTenantLogic {

    public static final String CACHEABLE = "org.hibernate.cacheable";
    public static final String CACHE_REGION = "org.hibernate.cacheRegion";

    @Inject
    private Logger logger;

    @Inject
    EntityManager em;

    @Inject
    TenantContext tenantCtx;

    public KernelTenant getTenantOrDefault(@Nonnull UUID ksTenantId) {
        return Optional.ofNullable(getKernelTenant(ksTenantId)).orElseGet(() -> getDefaultKernelTenant());
    }

    public KernelTenant getTenantOrDefault(@Nonnull String tenantId) throws KernelTenantException {
        return Optional.ofNullable(getKernelTenant(tenantId)).orElseGet(() -> getDefaultKernelTenant());
    }

    public List<KernelTenant> getKernelTenants() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<KernelTenant> criteriaQuery = cb.createQuery(KernelTenant.class);

        Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);
        criteriaQuery.orderBy(cb.asc(root.get(KernelTenant_.createDate)));
        return em.createQuery(criteriaQuery).getResultList();
    }

    public KernelTenant getKernelTenant(@Nonnull String tenantId) throws KernelTenantException {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<KernelTenant> criteriaQuery = cb.createQuery(KernelTenant.class);
        Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);
        criteriaQuery.where(cb.equal(root.get(KernelTenant_.tenantId), tenantId));
        try {
            return em.createQuery(criteriaQuery)
                    .setHint(CACHEABLE, true)
                    .setHint(CACHE_REGION, KernelTenant.QUERY_REGION_DEFAULT_TENANT)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException | EntityNotFoundException e) {
            return null;
        }
    }

    public KernelTenant getKernelTenant(UUID ksTenantId) throws KernelTenantRuntimeException {
        if (ksTenantId == null) {
            return getDefaultKernelTenant();
        }
        KernelTenant tenant = em.find(KernelTenant.class, ksTenantId);
        if (tenant != null) {
            return tenant;
        }
        return getDefaultKernelTenant();
    }

    /**
     * Returns default tenant entity from DB, no other conditions (status, suspension state, etc.) are applied
     *
     * @return {@link KernelTenant}
     */
    @Transactional
    public KernelTenant getDefaultKernelTenant() {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<KernelTenant> criteriaQuery = cb.createQuery(KernelTenant.class);
        Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);
        criteriaQuery.where(cb.isTrue(root.get(KernelTenant_.defaultTenant)));

        try {
            return em.createQuery(criteriaQuery)
                    .setHint(CACHEABLE, true)
                    .setHint(CACHE_REGION, KernelTenant.QUERY_REGION_DEFAULT_TENANT)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException | EntityNotFoundException e) {
            // try taking first tenant that we found
            List<KernelTenant> kernelTenants = getKernelTenants();
            if (kernelTenants.isEmpty()) {
                return createFallbackTenant();
            } else {
                KernelTenant result = kernelTenants.get(0);
                result.setDefaultTenant(true);
                return result;
            }
        }
    }

    @Transactional
    public KernelTenant createFallbackTenant() {
        KernelTenant tenant = new KernelTenant();
        tenant.setDefaultTenant(true);
        tenant.setTenantId("DEFAULT");
        tenant.setCreateDate(Date.from(LocalDateTime.now().atZone(ZoneId.of("Etc/UTC")).toInstant()));
        tenant.setContactEmail("marcus.lippert@kobil.com");
        tenant.setContactPhone("+49 01234 56789");
        tenant.setShared(true);
        tenant.setFullName("Default Tenant");
        tenant.setSuspended(false);

        em.persist(tenant);
        return tenant;
    }
}