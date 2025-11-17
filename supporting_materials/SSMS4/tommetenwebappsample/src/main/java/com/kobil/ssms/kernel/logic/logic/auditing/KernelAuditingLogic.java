package com.kobil.ssms.kernel.logic.logic.auditing;

import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.entity.KernelAuditing_;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelRole_;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.query.SsmsQueryResultList;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;

/**
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
@ApplicationScoped
public class KernelAuditingLogic {

	@Inject
	EntityManager entityManager;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	TenantContext tenantCtx;	
	
	@Inject
	EntityManagerProducer emp;

	/**
	 * 
	 * @param userFilter to apply
	 * @param rowLimit to cut at 
	 * @param offset to start from 
	 * @param sortInfo 
	 * @return list of kernel auditing entries
	 * @throws LogicLayerException
	 */
	public SsmsQueryResultList<KernelAuditingDTO> getKernelAuditingList(
			FilterCollection<? extends InternalSearchFilter> userFilter, Integer rowLimit, Integer offset, JPASortingColumnInfo sortInfo)
			throws LogicLayerException {

		if (userFilter == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Filter must not be null");
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilter);

		return getKernelAuditingList(cFilters, rowLimit, offset, sortInfo);
	}


	/**
	 *
	 * @param cFilters combined filters to apply
	 * @return list of kernel auditing entries
	 * @throws LogicLayerException
	 */
	public SsmsQueryResultList<KernelAuditingDTO> getKernelAuditingList(CombinedFilter cFilters) throws LogicLayerException {
		return getKernelAuditingList(cFilters, null, null, null);
	}


	/**
	 * @param cFilters
	 * @param rangeParams
	 * @param sortingInfo
	 * @return
	 * @throws LogicLayerException
	 */
	public RangeResponse<KernelAuditingDTO> getKernelAuditingList(CombinedFilter cFilters, RangeParams rangeParams, JPASortingColumnInfo sortingInfo) throws LogicLayerException {
		RangeResponse<KernelAuditingDTO> rangeResponse = new RangeResponse<KernelAuditingDTO>();
		rangeParams.validate();
		Integer limit = rangeParams.getLimit();
		SsmsQueryResultList<KernelAuditingDTO> resultList = getKernelAuditingList(cFilters, limit + 1, rangeParams.getFrom(), sortingInfo);
		if(limit !=null && resultList!=null && limit < resultList.getResultList().size()) {
			resultList.getResultList().remove(resultList.getResultList().size() - 1);
			rangeResponse.setMoreExist(true);
		}
		rangeResponse.setValues(resultList.getResultList());
		return rangeResponse;
	}
	

	/**
	 * 
	 * @param cFilters combined filters to apply
	 * @param rowLimit to cut at 
	 * @param offset to start from 
	 * @return list of kernel auditing entries
	 * @throws LogicLayerException
	 */
	public SsmsQueryResultList<KernelAuditingDTO> getKernelAuditingList(CombinedFilter cFilters, Integer rowLimit,
			Integer offset, JPASortingColumnInfo sortColumnInfo) throws LogicLayerException {

		if (cFilters == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Filter must not be null");
		}
		try {
			SsmsQueryResultList<KernelAuditingDTO> kernelListQueryResult = new SsmsQueryResultList<KernelAuditingDTO>();

			CriteriaBuilder cb = entityManager.getCriteriaBuilder();

			CriteriaQuery<KernelAuditingDTO> criteriaQuery = cb.createQuery(KernelAuditingDTO.class);

			Root<KernelAuditing> kernelAuditingRoot = criteriaQuery.from(KernelAuditing.class);
			Join<KernelAuditing, KernelRole> kernelRoleJoin =  kernelAuditingRoot.join(KernelAuditing_.kernelRole, JoinType.LEFT);	

			criteriaQuery.select(cb.construct(KernelAuditingDTO.class, kernelAuditingRoot.get(KernelAuditing_.id),
					kernelAuditingRoot.get(KernelAuditing_.auditAction), kernelAuditingRoot.get(KernelAuditing_.auditSubjectId),
					kernelAuditingRoot.get(KernelAuditing_.auditDetails), kernelAuditingRoot.get(KernelAuditing_.auditModuleId),
					kernelAuditingRoot.get(KernelAuditing_.auditOperatorName), kernelRoleJoin.get(KernelRole_.role),
					kernelAuditingRoot.get(KernelAuditing_.auditSubject), kernelAuditingRoot.get(KernelAuditing_.auditTimestamp),
					kernelAuditingRoot.get(KernelAuditing_.ipAddress)));

			criteriaQuery.orderBy(cb.desc(kernelAuditingRoot.get(KernelAuditing_.id)));			
			
			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, kernelAuditingRoot, cFilters);		
			
			Predicate tenantPredicate = cb.equal(kernelAuditingRoot.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
			
			if(whereCond != null) {
				criteriaQuery.where(cb.and(whereCond, tenantPredicate));
			} else {
				criteriaQuery.where(tenantPredicate);
			}

			Expression<?> expression = null;
			boolean ascesing = true;
			
			if(sortColumnInfo != null) {
				if (DatabaseTypes.ORACLE == emp.getDBMSType() 
						&& "com.kobil.ssms.kernel.entity.KernelAuditing.auditDetails.STRING".equals(sortColumnInfo.getId()) ) {					
					expression = cb.function("CAST_TO_VARCHAR2", String.class, kernelAuditingRoot.get(KernelAuditing_.auditDetails));
				} else {
					expression = JPAFilterFactory.getExpression(kernelAuditingRoot, sortColumnInfo);
				}
				ascesing = sortColumnInfo.isAscending();
			} else {				
				expression = kernelAuditingRoot.get(KernelAuditing_.id);
			}
			
			
			if(ascesing) {
				criteriaQuery.orderBy(cb.asc(expression));
			} else { 
				criteriaQuery.orderBy(cb.desc(expression));
			}
			
			TypedQuery<KernelAuditingDTO> typedQuery = entityManager.createQuery(criteriaQuery);

			if (rowLimit == null) {
				typedQuery.setMaxResults(kernelSettings.getTableMaximumLength() + 1);
			} else {
				typedQuery.setMaxResults(rowLimit);
			}

			if (offset != null) {
				typedQuery.setFirstResult(offset);
			}

			List<KernelAuditingDTO> result = typedQuery.getResultList();

			if (rowLimit == null && result != null && result.size() > kernelSettings.getTableMaximumLength()) {
				kernelListQueryResult.setTooLargeTableData(true);
				result.remove(kernelSettings.getTableMaximumLength());
			}

			kernelListQueryResult.setResultList(result);

			return kernelListQueryResult;			
		} catch (PersistenceException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "Failed to select auditing entries from database.", e);
		}			
	}
	
	/**
	 * Get {@link KernelAuditing} entries which are older than the given amount of years.
	 *
	 * @param amountOfYears
	 * 			Get entries which are older than this amount of years.
	 * @param rowLimit
	 * 			Maximum number of results to retrieve.
	 *
	 * @return {@link KernelAuditing} entries which are older than the given amount of years.
	 */
	public List<KernelAuditing> getKernelAuditingList(final int amountOfYears, final int rowLimit) {
		if (amountOfYears < 1 || rowLimit < 1) {
			return Collections.emptyList();
		}

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> from = criteriaQuery.from(KernelAuditing.class);
		criteriaQuery.select(from);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.YEAR, -amountOfYears);

		Predicate predicateAuditTimestamp = cb.lessThan(from.get(KernelAuditing_.auditTimestamp), calendar.getTime());
		criteriaQuery.where(predicateAuditTimestamp);

		TypedQuery<KernelAuditing> typedQuery = entityManager.createQuery(criteriaQuery);
		typedQuery.setMaxResults(rowLimit);

		return typedQuery.getResultList();
	}
	
	/**
	 * Get the number of {@link KernelAuditing} entries which are older than the given amount of years.
	 *
	 * @param amountOfYears
	 * 			Get the number of entries which are older than this amount of years.
	 *
	 * @return The number of {@link KernelAuditing} entries which are older than the given amount of years.
	 */
	public long getNumberOfKernelAudits(final int amountOfYears) {
		if (amountOfYears < 1) {
			return 0;
		}

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> criteriaQuery = cb.createQuery(Long.class);

		Root<KernelAuditing> from = criteriaQuery.from(KernelAuditing.class);
		criteriaQuery.select(cb.count(from));

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.YEAR, -amountOfYears);

		Predicate predicateAuditTimestamp = cb.lessThan(from.get(KernelAuditing_.auditTimestamp), calendar.getTime());
		criteriaQuery.where(predicateAuditTimestamp);

		return entityManager.createQuery(criteriaQuery).getSingleResult();
	}
}
