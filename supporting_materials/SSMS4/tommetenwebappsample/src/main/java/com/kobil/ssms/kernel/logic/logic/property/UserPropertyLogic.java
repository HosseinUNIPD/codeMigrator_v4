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
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelUser;
import com.kobil.ssms.kernel.logic.entity.KernelUserProperty;
import com.kobil.ssms.kernel.logic.entity.KernelUserProperty_;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.property.PropertyLogicException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;

/**
 * User property logic to manage user property entity.
 * 
 * @author Roman Trenda
 *
 */
@ApplicationScoped
public class UserPropertyLogic extends PropertyLogic<KernelUserProperty, String, String> {
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Override
	protected KernelUserProperty getPropertyImpl(String uid, String key) throws PropertyLogicException {
		return getProperty(KernelUserProperty.class, KernelUserProperty_.uid, uid, KernelUserProperty_.key, key,
				KernelUserProperty.QUERY_REGION_GET_USER_PROPERTIES);
	}

	@Override
	protected KernelUserProperty getPropertyImpl_NoException(String uid, String key) throws PropertyLogicException {
		return getProperty_NoException(KernelUserProperty.class, KernelUserProperty_.uid, uid, KernelUserProperty_.key,
				key, KernelUserProperty.QUERY_REGION_GET_USER_PROPERTIES);
	}

	@Override
	public RangeResponse<KernelUserProperty> getProperties(String uid, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo) throws PropertyLogicException {
		return getProperties(KernelUserProperty.class, KernelUserProperty_.uid, uid,
				KernelUserProperty.QUERY_REGION_GET_USER_PROPERTIES, KernelUserProperty_.flags, rangeParams, orderColumnInfo);
	}

	@Override
	public boolean doesPropertyExists(String uk1, String key) throws PropertyLogicException {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Integer> cQuery = cb.createQuery(Integer.class);
		Root<KernelUserProperty> from = cQuery.from(KernelUserProperty.class);
		cQuery.select(from.get(KernelUserProperty_.id));
		Predicate predicate1 = cb.equal(from.get(KernelUserProperty_.uid), uk1);
		Predicate predicate2 = cb.equal(from.get(KernelUserProperty_.key), key);
		Predicate tenantPredicate = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		Predicate whereCond = cb.and(predicate1, predicate2, tenantPredicate);
		cQuery.where(whereCond);

		try {
			return entityManager.createQuery(cQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		}

	}

	/**
	 * Validates the user id.
	 * 
	 * @param uid
	 *            The user id to be checked.
	 * 
	 * @throws PropertyLogicException
	 *             PropertyLogicException.USER_DOES_NOT_EXIST if the user id
	 *             does not exist.
	 */
	private void validateUserId(final String uid) throws PropertyLogicException {
		if (entityManager.find(KernelUser.class, uid) == null) {
			throw new PropertyLogicException(ErrorCode.USER_DOES_NOT_EXIST,
					"User [userId: " + uid + "] does not exist");
		}
	}

	@Override
	protected void validateUniqueKeyImpl(final String uid, final String key) throws PropertyLogicException {
		validateUserId(uid);
		validateKey(key);
	}

	@Override
	protected KernelUserProperty createPropertyImpl(String uid, String key, Date expiresOn, int flags, short type,
			byte[] binaryValue, String strValue) {

		KernelUserProperty property = new KernelUserProperty();
		property.setUid(uid);
		property.setKey(key);
		property.setExpiresOn(expiresOn);
		property.setFlags(flags);

		// set the sync flag for user properties if the CACHE_POLICY is either
		// SYNC_FROM_SSMS or SYNC_FROM_SDK
		property.setSyncFlag(
				PropertyLogic.testSyncFlag(flags) || PropertyLogic.testCachePolicySyncFromSDK(property.getFlags()));

		property.setType(type);
		property.setBinaryValue(binaryValue);
		property.setStrValue(strValue);

		return property;
	}

	@Override
	protected void validatePropertyImpl(String uid, String key, int flags, short type, byte[] binaryValue)
			throws PropertyLogicException {
		validateUserId(uid);
		validateProperty(key, flags, type, binaryValue);
	}

	public List<KernelUserProperty> getPropertiesWithSyncFlag(String userId) {

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelUserProperty> cQuery = cb.createQuery(KernelUserProperty.class);
		Root<KernelUserProperty> from = cQuery.from(KernelUserProperty.class);

		cQuery.select(from);

		Predicate predicate1 = cb.equal(from.get(KernelUserProperty_.uid), userId);
		Predicate predicate2 = cb.equal(from.get(KernelUserProperty_.syncFlag), true);
		Predicate tenantPredicate = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(predicate1, predicate2, tenantPredicate));

		return entityManager.createQuery(cQuery).getResultList();
	}

	public RangeResponse<KernelUserProperty> getUserPropertyList(FilterCollection<? extends InternalSearchFilter> userFilter, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo)
			throws PropertyLogicException {

		if (userFilter == null) {
			throw new PropertyLogicException(ErrorCode.FILTER_INVALID, "userFilter must not be null");
		}
		
		Integer limit = null;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}
		
		RangeResponse<KernelUserProperty> result = new RangeResponse<KernelUserProperty>();
		
		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilter);

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelUserProperty> cQuery = cb.createQuery(KernelUserProperty.class);

		Root<KernelUserProperty> from = cQuery.from(KernelUserProperty.class);
		from.fetch(KernelUserProperty_.kernelUser, JoinType.LEFT);

		Predicate rolePredicate = null;

		cQuery.select(from);

		Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, from, cFilters);

		Predicate predicate = PropertyLogic.getPredicateForPropertyList(cb, rolePredicate, whereCond);
		Predicate predTenant = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(cb.and(predicate, predTenant));
		
		if(orderColumnInfo != null) {
			Expression<?> expression = null;
			expression = JPAFilterFactory.getExpression(from, orderColumnInfo);
			if(orderColumnInfo.isAscending()) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
		} 

		TypedQuery<KernelUserProperty> typedQuery = entityManager.createQuery(cQuery);

		typedQuery.setMaxResults(kernelSettings.getTableMaximumLength());
		
		if (rangeParams != null) {
			typedQuery.setFirstResult(rangeParams.getFrom());
			typedQuery.setMaxResults(limit + 1);
		}
		List<KernelUserProperty> list = typedQuery.getResultList();
		
		if (rangeParams != null && list != null && list.size() > limit) {
			result.setMoreExist(true);
			list.remove(limit.intValue());
		}
		result.setValues(list);
		
		return result;
	}
}
