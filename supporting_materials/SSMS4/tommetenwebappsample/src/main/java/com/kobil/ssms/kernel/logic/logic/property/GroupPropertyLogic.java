package com.kobil.ssms.kernel.logic.logic.property;

import java.util.Date;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.ParameterExpression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.entity.KernelGroupProperty;
import com.kobil.ssms.kernel.logic.entity.KernelGroupProperty_;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.property.PropertyLogicException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;

/**
 * Group property logic to manage group property entity.
 * 
 * @author Roman Trenda
 *
 */
@ApplicationScoped
public class GroupPropertyLogic extends PropertyLogic<KernelGroupProperty, Integer, String> {

	@Inject
	private KernelGroupLogic kernelGroupLogic;
	
	@Inject
	private TenantContext tenantCtx;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;


	@Override
	protected KernelGroupProperty getPropertyImpl(Integer groupId, String key) throws PropertyLogicException {
		return getProperty(KernelGroupProperty.class, KernelGroupProperty_.groupId, groupId, KernelGroupProperty_.key,
				key, KernelGroupProperty.QUERY_REGION_GET_GROUP_PROPERTIES);
	}
	
	@Override
	protected KernelGroupProperty getPropertyImpl_NoException(Integer groupId, String key) throws PropertyLogicException {
		return getProperty_NoException(KernelGroupProperty.class, KernelGroupProperty_.groupId, groupId, 
				KernelGroupProperty_.key, key, KernelGroupProperty.QUERY_REGION_GET_GROUP_PROPERTIES);
	}

	@Override
	protected boolean doesPropertyExists(Integer groupId, String key) throws PropertyLogicException {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Integer> cQuery = cb.createQuery(Integer.class);
		Root<KernelGroupProperty> from = cQuery.from(KernelGroupProperty.class);
		cQuery.select(from.get(KernelGroupProperty_.id));
		ParameterExpression<Integer> groupIdParam = cb.parameter(Integer.class);
		Predicate predicate1 = cb.equal(from.get(KernelGroupProperty_.groupId), groupIdParam);
		Predicate predicate2 = cb.equal(from.get(KernelGroupProperty_.key), key);
		Predicate predicate3 = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(predicate1, predicate2, predicate3));

		TypedQuery<Integer> typedQuery = entityManager.createQuery(cQuery);

		typedQuery.setParameter(groupIdParam, groupId);

		try {
			return typedQuery.setFirstResult(0).setMaxResults(1).getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		}

	}

	/**
	 * Validates the group id.
	 * 
	 * @param groupId	The group id to be checked.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.GROUP_DOES_NOT_EXIST	if the group id does not exist.
	 */
	private void validateGroupId(final int groupId) throws PropertyLogicException {
		if (kernelGroupLogic.getGroup(groupId) == null) {
			throw new PropertyLogicException(ErrorCode.GROUP_DOES_NOT_EXIST, "group with id [" + groupId
					+ "] does not exist");
		}
	}

	@Override
	protected void validateUniqueKeyImpl(final Integer groupId, final String key) throws PropertyLogicException {
		validateGroupId(groupId);
		validateKey(key);
	}

	@Override
	protected KernelGroupProperty createPropertyImpl(Integer groupId, String key, Date expiresOn, int flags,
			short type, byte[] binaryValue, String strValue) {

		KernelGroupProperty property = new KernelGroupProperty();
		property.setGroupId(groupId);
		property.setKey(key);
		property.setExpiresOn(expiresOn);
		property.setFlags(flags);
		property.setSyncFlag(PropertyLogic.testSyncFlag(flags));
		property.setType(type);
		property.setBinaryValue(binaryValue);
		property.setStrValue(strValue);

		return property;
	}

	@Override
	protected void validatePropertyImpl(Integer groupId, String key, int flags, short type, byte[] binaryValue)
			throws PropertyLogicException {
		validateGroupId(groupId);
		validateProperty(key, flags, type, binaryValue);
	}

	@Override
	public RangeResponse<KernelGroupProperty> getProperties(Integer groupId, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo) throws PropertyLogicException {
		return getProperties(KernelGroupProperty.class, KernelGroupProperty_.groupId, groupId,
				KernelGroupProperty.QUERY_REGION_GET_GROUP_PROPERTIES, KernelGroupProperty_.flags, rangeParams, orderColumnInfo);
	}

	public List<KernelGroupProperty> getPropertiesWithSyncFlag(int groupId) {

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelGroupProperty> cQuery = cb.createQuery(KernelGroupProperty.class);
		Root<KernelGroupProperty> from = cQuery.from(KernelGroupProperty.class);

		cQuery.select(from);
		
		ParameterExpression<Integer> groupIdParam = cb.parameter(Integer.class);
		Predicate predicate1 = cb.equal(from.get(KernelGroupProperty_.groupId), groupIdParam);
		Predicate predicate2 = cb.equal(from.get(KernelGroupProperty_.syncFlag), true);
		Predicate predicate3 = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(predicate1, predicate2, predicate3));
		
		TypedQuery<KernelGroupProperty> typedQuery = entityManager.createQuery(cQuery);
		
		typedQuery.setParameter(groupIdParam, groupId);

		return typedQuery.getResultList();
	}
	
	public RangeResponse<KernelGroupProperty> getGroupPropertyList(FilterCollection<? extends InternalSearchFilter> groupFilter, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo)
			throws PropertyLogicException {

		if (groupFilter == null) {
			throw new PropertyLogicException(ErrorCode.FILTER_INVALID, "groupFilter must not be null");
		}
		
		Integer limit = null;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}
		
		RangeResponse<KernelGroupProperty> result = new RangeResponse<KernelGroupProperty>();

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, groupFilter);

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelGroupProperty> cQuery = cb.createQuery(KernelGroupProperty.class);

		Root<KernelGroupProperty> from = cQuery.from(KernelGroupProperty.class);
		from.join(KernelGroupProperty_.kernelGroup, JoinType.LEFT);

		cQuery.select(from);

		Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, from, cFilters);

		Predicate predicate = PropertyLogic.getPredicateForPropertyList(cb, null, whereCond);
		Predicate tenantIdPredicate = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		if (predicate != null) {
			cQuery.where(cb.and(predicate, tenantIdPredicate));
		}else {
			cQuery.where(tenantIdPredicate);
		}
		
		if(orderColumnInfo != null) {
			Expression<?> expression = null;
			expression = JPAFilterFactory.getExpression(from, orderColumnInfo);
			if(orderColumnInfo.isAscending()) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
		} 

		TypedQuery<KernelGroupProperty> typedQuery = entityManager.createQuery(cQuery);

		typedQuery.setMaxResults(kernelSettings.getTableMaximumLength());
		
		if (rangeParams != null) {
			typedQuery.setFirstResult(rangeParams.getFrom());
			typedQuery.setMaxResults(limit + 1);
		}
		
		List<KernelGroupProperty> list = typedQuery.getResultList();
		
		if (rangeParams != null && list != null && list.size() > limit) {
			result.setMoreExist(true);
			list.remove(limit.intValue());
		}
		result.setValues(list);
		
		return result;
	}
}
