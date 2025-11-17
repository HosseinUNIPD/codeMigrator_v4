package org.example.application;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.entities.KernelTenantBase_;
import org.example.entities.KernelUser;
import org.example.entities.KernelUser_;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@ApplicationScoped
public class KernelUserLogic implements Serializable {

    @Serial
    private static final long serialVersionUID = 7795511084092709288L;

    public static final String HIBERNATE_BATCH_SIZE = "hibernate.jdbc.batch_size";

    private static final String DELETE_QUERY = "DELETE FROM ";
    private static final String DELETE_USER_QUERY = "kernel_user WHERE userloginid = :userloginid and ks_tid = :ksTid";

    public static final String CACHEABLE = "org.hibernate.cacheable";
    public static final String CACHE_REGION = "org.hibernate.cacheRegion";

    @Inject
    Logger logger;

    @Inject
    EntityManager entityManager;

    @Inject
    TenantContext tenantCtx;

    public KernelUser getUser(@Nonnull KernelUser user) {
        return entityManager.find(KernelUser.class, user.getUid());
    }

    public KernelUser getUser(@Nonnull String userLoginId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
        Root<KernelUser> root = cQuery.from(KernelUser.class);
        Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTId());
        cQuery.where(cb.and(cb.equal(root.get(KernelUser_.userLoginId), userLoginId), tenantPredicate));
        try {
            return entityManager.createQuery(cQuery)
                    .setHint(CACHEABLE, true)
                    .setHint(CACHE_REGION, KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID)
                    .getSingleResult();
        } catch (NoResultException | EntityNotFoundException e) {
            return null;
        }
    }

    @Transactional
    public boolean deleteUser(KernelUser user) {
        try {
            KernelUser theUser = entityManager.find(KernelUser.class, user.getUid());
            entityManager.remove(theUser);
            return true;
        } catch (EntityNotFoundException e) {
            return false;
        }
    }

    public boolean deleteUser(String userLoginId) {

        KernelUser user = getUser(userLoginId);
        if (user == null) {
            return false;
        }

        return deleteUser(user);
    }

    @Transactional
    public boolean addUser(KernelUser user) {

        if (entityManager.contains(user)) {
            entityManager.refresh(user);
            return true;
        }

        KernelUser existing = getUser(user.getUserLoginId());
        if (existing == null) {
            entityManager.persist(user);
            return true;
        } else {
            return !existing.getUid().equals(user.getUid());
        }
    }


    @Transactional
    protected void renameUser(@Nonnull KernelUser user, @Nonnull String newUserLoginId) {

//        validateUserId(userLoginId);

        KernelUser local = getUser(user);
        if (user.getUserLoginId().equals(newUserLoginId)) {
            return;
        }

        user.setUserLoginId(newUserLoginId);

    }

    public List<KernelUser> getUsers() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
        Root<KernelUser> root = cQuery.from(KernelUser.class);
        cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTId());
        TypedQuery<KernelUser> typedQuery = entityManager.createQuery(cQuery);

        return typedQuery.getResultList();
    }

    public boolean userExists(@Nonnull KernelUser user) {
        return entityManager.find(KernelUser.class, user.getUid()) != null;
    }

    public Builder builder() {
        return new Builder();
    }
    public class Builder {
        String userLoginId;

        public Builder userLoginId(String userLoginId) {
            this.userLoginId = userLoginId;
            return this;
        }

        public KernelUser build() {
            KernelUser result = new KernelUser();
            result.setUserLoginId(userLoginId);
            result.setKsTid(tenantCtx.getKsTId());
            return result;
        }
    }
}

