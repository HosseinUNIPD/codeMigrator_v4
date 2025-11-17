package com.kobil.ssms.kernel.logic.cvcert;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.kernel.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.entity.KernelCvcertificate_;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantHelper;

@ApplicationScoped
public class KernelCVCertificateLogic {
	
	/**
	 * This is a part of the encryption key, used by {@link com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption}.
	 * This key is distributed and hidden in some non related classes for security reasons. 
	 */
	private static final String CODE_KEY_PART1 = "74A7365F5A556921";

	public static String getPart1() {
		return CODE_KEY_PART1;
	}


	@Inject
	EntityManager em;

	@Inject
	TenantContext tenantCtx;
	
	@Inject
	MasterTenant masterTenant;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	
	/**
	 * loads a single cv certificate for the given profile from the database.
	 * 
	 * @param profile to search for
	 * @return the cv certificate entity or {@code null}
	 * 
	 */
	public KernelCvcertificate findCVCertificates(CVCertificateProfiles profile) {
		boolean tenantChanged = false;
		if (tenantCtx.isCurrentTenantMaster() == false && TenantHelper.isROOTorCA(profile)) {
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelCvcertificate> certificate = cb.createQuery(KernelCvcertificate.class);
		Root<KernelCvcertificate> from = certificate.from(KernelCvcertificate.class);
		Predicate profilePre = cb.equal(from.get(KernelCvcertificate_.profile), profile.getValue());
		
		certificate.where(profilePre);

		try {
			return em.createQuery(certificate).getSingleResult();
		} catch (NoResultException e) {
			return null;
		}finally {
			if (tenantChanged) {
				tenantCtx.switchBackToCurrentTenant();
			}
		}
	}

	/**
	 * loads a single cv certificate for the given profile from the database.
	 * 
	 * @param profile
	 */
	public KernelCvcertificate findCVCertificates(CVCertificateProfiles profile, String car) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelCvcertificate> certificate = cb.createQuery(KernelCvcertificate.class);

		Root<KernelCvcertificate> from = certificate.from(KernelCvcertificate.class);
		certificate.where(cb.and(
				cb.equal(from.get(KernelCvcertificate_.profile), profile.getValue()),
				cb.equal(from.get(KernelCvcertificate_.car), car)));
		return em.createQuery(certificate).getSingleResult();
	}

	public byte[] findCVCertificateByCHR(final CVCertificateProfiles profile, final String chr) {

		if (profile == null) {
			throw new IllegalArgumentException("The input parameter profile must be set.");
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelCvcertificate> cQuery = cb.createQuery(KernelCvcertificate.class);
		Root<KernelCvcertificate> from = cQuery.from(KernelCvcertificate.class);
		cQuery.select(from);

		Predicate profileCondition = cb.equal(from.get(KernelCvcertificate_.profile),
				Short.valueOf((short) profile.getValue()));
		if (chr == null) {
			cQuery.where(profileCondition);
		} else {
			Predicate chrCondition = cb.equal(from.get(KernelCvcertificate_.chr), chr);
			cQuery.where(cb.and(profileCondition, chrCondition));
		}
		cQuery.orderBy(cb.desc(from.get(KernelCvcertificate_.ced)));

		TypedQuery<KernelCvcertificate> typedQuery = null;
		typedQuery = em.createQuery(cQuery);
		List<KernelCvcertificate> list = typedQuery.getResultList();
		if (list.size() == 0) {
			return null;
		}

		KernelCvcertificate kernelCvcertificate = list.get(0);
		return kernelCvcertificate.getCert();
	}

	private List<KernelCvcertificate> getKernelCvcertificateList(CombinedFilter cFilters, boolean getAll) {
		assert cFilters != null;

			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<KernelCvcertificate> cQuery = cb.createQuery(KernelCvcertificate.class);

			Root<KernelCvcertificate> from = cQuery.from(KernelCvcertificate.class);
			cQuery.select(from);

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, from, cFilters);
			if (whereCond != null) {
				cQuery.where(whereCond);
			}

			TypedQuery<KernelCvcertificate> typedQuery = em.createQuery(cQuery);
			if (!getAll) {
				typedQuery.setMaxResults(kernelSettings.getTableMaximumLength());
			}

			return typedQuery.getResultList();

	}

	public List<KernelCvcertificate> getKernelCvcertificateList(
			FilterCollection<? extends InternalSearchFilter> userFilter, boolean getAll) {
		if (userFilter == null) {
			throw new IllegalArgumentException("Filter must not be null");
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilter);

		return getKernelCvcertificateList(cFilters, getAll);
	}
	
	@Transactional
	public int deleteAllCVCertificates() {
		Query query=em.createQuery("DELETE FROM KernelCvcertificate");
		return query.executeUpdate();
	}
	
	/**
	 * returns 
	 * 		the cv certificate referenced by @param chr, 
	 * 		null, if no such cv certificate was found in data base
	 * @param chr
	 * @return KernelCvcertificate
	 */
	public KernelCvcertificate getCVCertificate(String chr) {
		return em.find(KernelCvcertificate.class, chr);
	}
}
