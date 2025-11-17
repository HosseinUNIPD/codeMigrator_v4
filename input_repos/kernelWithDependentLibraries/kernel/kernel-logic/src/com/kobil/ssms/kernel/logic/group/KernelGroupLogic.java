package com.kobil.ssms.kernel.logic.group;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceException;
import javax.persistence.Tuple;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.entity.KernelUserGroup;
import com.kobil.ssms.kernel.entity.KernelUserGroupPK;
import com.kobil.ssms.kernel.entity.KernelUserGroupPK_;
import com.kobil.ssms.kernel.entity.KernelUserGroup_;
import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.auditing.SsmsAuditUtils;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterStringExpression;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcScope;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.util.ObjectUtils;
import com.kobil.ssms.kernel.logic.veto.VetoActionElement;
import com.kobil.ssms.kernel.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.veto.VetoState;
import com.kobil.ssms.kernel.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 * This class contains all management function for kernel groups.
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class KernelGroupLogic {
	public static final String AUTO_GROUP_INCREMENTAL_COUNTER = "autogroup_incremental_counter";

	public static final String HIBERNATE_BATCH_SIZE = "hibernate.jdbc.batch_size";

	public static final String AUTO_GROUP = "AUTO_GROUP";
	
	private static final Logger logger = Logger.getLogger(KernelGroupLogic.class);	

	@Inject
	EntityManager em;

	@Inject
	@Any
	Instance<GroupDeletionVeto> groupDeletionVetos;

	@Inject
	KernelConfigLogic kernelConfigLogic;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	KernelCommunicationInterface kernelCommunicationLogic;
	
	@Inject
	CommunicationManager communicationManager;

	@Inject
	transient SsmsAudit ssmsAudit;
	
	@Inject
	transient KernelUserGroupLogic kernelUserGroupLogic;
	
	@Inject
	transient UserManager userManager;
	
	@Inject
	TenantContext tenantCtx;
	
	Set<UUID> tenantsMakingAutoGrouping = Collections.synchronizedSet(new HashSet<UUID>());
	

	private void validateGroupName(String groupName) throws LogicLayerException {

		if (groupName == null || groupName.trim().isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NAME_INVALID, "Group name must not be null or empty.");
		}

		if (groupName.startsWith(AUTO_GROUP)) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NAME_NOT_START_WITH_AUTO_GROUP, "Group name["
					+ groupName + "] must not start with " + AUTO_GROUP);
		}

	}

	public KernelGroup getGroup(String groupName) throws LogicLayerException {

		if (groupName == null || groupName.trim().isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NAME_INVALID, "Group name must not be null or empty.");
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelGroup> cQuery = cb.createQuery(KernelGroup.class);
		Root<KernelGroup> root = cQuery.from(KernelGroup.class);
		cQuery.where(cb.equal(root.get(KernelGroup_.groupName), groupName));
		try {
			return em.createQuery(cQuery).getSingleResult();
		} catch (NoResultException | EntityNotFoundException e) {
			return null;
		}
	}
	

	public KernelGroup getGroup(int groupID) {
		return em.find(KernelGroup.class, groupID);
	}

	@Transactional
	public int addGroup(String groupName) throws LogicLayerException {

		validateGroupName(groupName);

		if (getGroup(groupName) != null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_ALREADY_EXIST, "Group[" + groupName
					+ "] already exists in database.");
		}

		KernelGroup group = new KernelGroup();
		group.setGroupName(groupName);
		group.setAutoGroup(false);
		em.persist(group);
		em.flush();

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSGROUP.getKey(), KernelAuditingAction.SSMSADD.getKey(),
				KernelModuleControl.ID, groupName, group.toString());

		return group.getGroupId();
	}

	private KernelGroup addAutoGroup(String autoGroupName) throws LogicLayerException {

		if (getGroup(autoGroupName) != null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_ALREADY_EXIST, "Group[" + autoGroupName
					+ "] already exists in database.");
		}

		KernelGroup group = new KernelGroup();
		group.setGroupName(autoGroupName);
		group.setAutoGroup(true);
		em.persist(group);

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSGROUP.getKey(), KernelAuditingAction.SSMSADD.getKey(),
				KernelModuleControl.ID, autoGroupName, group.toString());

		return group;
	}

	@Transactional
	public void updateGroup(String oldGroupName, String newGroupName, boolean removeAutoGroup)
			throws LogicLayerException {
		
		if (oldGroupName == null || oldGroupName.trim().isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NAME_INVALID, "Group name must not be null or empty.");
		}

		if (!oldGroupName.equals(newGroupName)) {
			validateGroupName(newGroupName);
		}

		KernelGroup groupFromDB = getGroup(oldGroupName);
		if (groupFromDB == null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NOT_FOUND, "Group[" + oldGroupName
					+ "] does not exist in database.");
		}

		if (!oldGroupName.equals(newGroupName) && getGroup(newGroupName) != null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_ALREADY_EXIST, "Group[" + newGroupName
					+ "] already exists in database.");
		}

		// backup for audit
		KernelGroup groupFromDBBup = ObjectUtils.copy(groupFromDB);

		groupFromDB.setGroupName(newGroupName);

		if (removeAutoGroup) {
			groupFromDB.setAutoGroup(false);
		}

		em.merge(groupFromDB);

		// do audit

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSGROUP.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, oldGroupName,
				SsmsAuditUtils.getAuditDetailsByComparingObj(groupFromDBBup, groupFromDB));

	}

	public VetoActionElement<KernelGroup, VetoState> askForDeletion(KernelGroup group) {

		Iterator<GroupDeletionVeto> it = groupDeletionVetos.iterator();

		VetoActionElement<KernelGroup, VetoState> userDeletionComments = new VetoActionElement<>(group);

		while (it.hasNext()) {
			GroupDeletionVeto groupDeletionVeto = it.next();
			userDeletionComments.addRequirement(groupDeletionVeto.askForDeletion(group));
		}

		return userDeletionComments;
	}

	@Transactional
	public void removeGroup(String groupName) throws LogicLayerException {

		KernelGroup group = getGroup(groupName);

		if (group == null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NOT_FOUND, "Group[" + groupName
					+ "] does not exist in database.");
		}

		Iterator<GroupDeletionVeto> it = groupDeletionVetos.iterator();

		while (it.hasNext()) {
			GroupDeletionVeto groupDeletionVeto = it.next();

			VetoRequirement<VetoState> delReq = groupDeletionVeto.askForDeletion(group);

			if (delReq.getType().equals(VetoState.PROHIBITED)) {
				throw new LogicLayerException(KernelErrorCodes.GROUP_DELETION_PROHIBITED, "Error, cannot remove group["
						+ groupName + "]. Deletion is prohibited." + delReq.getMessage());
			}
		}

		em.remove(group);

		// do audit

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSGROUP.getKey(), KernelAuditingAction.SSMSREMOVE.getKey(),
				KernelModuleControl.ID, groupName, null);

	}

	/**
	 * Get number of groups from database by applying filters.
	 * 
	 * @return long - Number of groups in database.
	 * @throws LogicLayerException
	 */
	@Transactional
	public long getGroupListCount(CombinedFilter cFilters) throws LogicLayerException {
		if (cFilters == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Filter must not be null");
		}

		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);

			Root<KernelGroup> root = cQuery.from(KernelGroup.class);
			cQuery.select(cb.count(root.get(KernelGroup_.groupId)));

			Predicate whereCondition = JPAFilterFactory.getFilterPredicates(cb, root, cFilters);
			if (whereCondition != null) {
				cQuery.where(whereCondition);
			}

			return em.createQuery(cQuery).getSingleResult();

		} catch (PersistenceException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
					"Cannot get total number of groups from database.", e);
		}
	}

	/**
	 * Get KernelGroup objects from database by providing filters.
	 * 
	 * @param allowedFilters
	 * 			a Map holding the allowed filters
	 * @param filter
	 * 			the filter
	 * @return List of KernelGroup objects that are matching to the filter
	 * @throws AsmLogicException
	 * 			if there are no allowed filters defined
	 * 			if the filter is null or empty
	 * 			if there is a syntax error in the filter
	 */
	public RangeResponse<KernelGroup> getGroupList(Map<String, JPAFilterColumnInfo> allowedFilters, String filter, RangeParams rangeParams, OrderInput orderInput)
			throws LogicLayerException {

		if (allowedFilters == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "There are no allowed filters defined");
		}

		if (filter == null || filter.trim().isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Error, the filter is null or empty.");
		}

		FilterCollection<InternalSearchFilter> userFilter = FilterStringExpression.parseString(allowedFilters, filter);

		if (userFilter == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Syntax error in " + filter + ".");
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilter);
		
		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if(orderInput !=null) { 
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedFilters.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw new LogicLayerException(KernelErrorCodes.ORDER_FIELD_INVALID, "sorting field [" + orderInput.getField() + "] is not allowed");
			}
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());			
		}

		RangeResponse<KernelGroup> groupsRange = getGroupList(cFilters, true, rangeParams, jpaSortingColumnInfo);
		 
		//Add Order info into response if RangeParams or OrderParams was requested
		if( (rangeParams!=null || orderInput !=null) && groupsRange.getOrder() == null)  {
			groupsRange.setOrder(new OrderResult(orderInput));
		}
		return groupsRange;
	}
	
	
	public List<KernelGroup> getGroupList(CombinedFilter cFilters, boolean getAll ) throws LogicLayerException {
		return getGroupList(cFilters, getAll, null, null).getValues();
	}

	/**
	 * Get groups from database by applying filters.
	 * 
	 * @param cFilters
	 * @param getAll if getAll is true then we returns only parent entity objects
	 * @return
	 * @throws LogicLayerException
	 */
	public RangeResponse<KernelGroup> getGroupList(CombinedFilter cFilters, boolean getAll, RangeParams rangeParams, JPASortingColumnInfo sortingInfo )
			throws LogicLayerException {

		if (cFilters == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Filter must not be null");
		}
		
		Integer limit = null;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}
		
		RangeResponse<KernelGroup> rangeResult = new RangeResponse<>();
		
		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<KernelGroup> cQuery = cb.createQuery(KernelGroup.class);
			Root<KernelGroup> root = cQuery.from(KernelGroup.class);

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, root, cFilters);
			if (whereCond != null) {
				cQuery.where(whereCond);
			}
		
			Expression<?> expression = null;
			boolean ascesing = true;
			
			if(sortingInfo != null) {
				expression = JPAFilterFactory.getExpression(root, sortingInfo);
				ascesing = sortingInfo.isAscending();
			} else {				
				expression = root.get(KernelGroup_.groupName);
				OrderResult order = new OrderResult("groupName", true);
				rangeResult.setOrder( order );
			}
	
			if(ascesing) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}

			TypedQuery<KernelGroup> typedQuery = em.createQuery(cQuery);
			if (!getAll) {
				typedQuery.setMaxResults(kernelSettings.getTableMaximumLength());
			}
			
			if( rangeParams !=null) {
				typedQuery.setFirstResult(rangeParams.getFrom());
				typedQuery.setMaxResults(limit + 1);
			}
			
			List<KernelGroup> result = typedQuery.getResultList();
			
			if( rangeParams !=null && result != null && result.size() > limit) {
				rangeResult.setMoreExist(true);
				result.remove(limit.intValue());
			}
			
			rangeResult.setValues(result);
			
			return rangeResult;
		} catch (PersistenceException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
					"Cannot retrieve groups from database.", e);
		}
	}
	
	
	/**
	 * Get groups from database by applying filters.
	 * 
	 * @param cFilters
	 * @param getAll if getAll is true then we returns only parent entity objects
	 * @return KernelGroupDto Dto contains 
	 * @throws LogicLayerException
	 */
	public RangeResponse<KernelGroupDto> getGroupListWithUserCount(CombinedFilter cFilters, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo) throws LogicLayerException {

		if (cFilters == null) {
			throw new LogicLayerException(KernelErrorCodes.FILTER_INVALID, "Filter must not be null");
		}

		Integer limit;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		} else {
			limit = kernelSettings.getTableMaximumLength();
		}
		
		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<Tuple> cQuery = cb.createQuery(Tuple.class);
			Root<KernelGroup> root = cQuery.from(KernelGroup.class);

			Join<KernelGroup, KernelUserGroup> userGroupsJoin = root.join(KernelGroup_.kernelUserGroups, JoinType.LEFT);

			cQuery.multiselect(root, cb.count(userGroupsJoin.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid)));

			cQuery.groupBy(root.get(KernelGroup_.groupId), root.get(KernelGroup_.groupName), root.get(KernelGroup_.autoGroup), root.get(KernelGroup_.jpaVersion), root.get(KernelTenantBase_.ksTid));

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, root, cFilters);
			if (whereCond != null) {
				cQuery.where(whereCond);
			}
			
			if(orderColumnInfo != null) {
				Expression<?> expression;
				expression = JPAFilterFactory.getExpression(root, orderColumnInfo);
				if(orderColumnInfo.isAscending()) {
					cQuery.orderBy(cb.asc(expression));
				} else { 
					cQuery.orderBy(cb.desc(expression));
				}
			} 

			TypedQuery<Tuple> typedQuery = em.createQuery(cQuery);
			
			if( limit != null) {
				if(rangeParams!=null) {
					typedQuery.setFirstResult(rangeParams.getFrom());
				}
				typedQuery.setMaxResults(limit + 1);
			}

			List<Tuple> resultList = typedQuery.getResultList();
			
			List<KernelGroupDto> dtoList = new ArrayList<>();
			RangeResponse<KernelGroupDto> resultRange = new RangeResponse<>();
			
			if( limit != null && resultList != null && resultList.size() > limit) {
				resultRange.setMoreExist(true);
				resultList.remove(limit.intValue());
			} else {
				resultRange.setMoreExist(false);
			}

			for (Tuple result : resultList) {
				KernelGroupDto dto = new KernelGroupDto((KernelGroup) result.get(0), (Long) result.get(1));
				dtoList.add(dto);
			}
			resultRange.setValues(dtoList);
			
			return resultRange;
		} catch (PersistenceException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
					"Cannot retrieve groups from database.", e);
		}
	}

	private int getAutoGroupIncrementalCounter() throws LogicLayerException {

		KernelConfig config = kernelConfigLogic.getKernelConfig(KernelModuleControl.ID, AUTO_GROUP_INCREMENTAL_COUNTER);

		try {
			if (config == null) {
				return 0;
			}

			return Integer.parseInt(config.getValue());
		} catch (NumberFormatException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
					"Value in Database table 'kernel_config', is not configured properly.");
		}
	}

	private void setAutoGroupIncrementalCounter(int autoGroupIncrementalCounter) throws LogicLayerException {
		try {

			KernelConfig kernelConfig = kernelConfigLogic.getKernelConfig(KernelModuleControl.ID,
					AUTO_GROUP_INCREMENTAL_COUNTER);

			if (kernelConfig == null) {
				KernelConfig config = new KernelConfig();
				config.setModuleID(KernelModuleControl.ID);
				config.setKey(AUTO_GROUP_INCREMENTAL_COUNTER);
				config.setValue(String.valueOf(autoGroupIncrementalCounter));
				em.persist(config);
			} else {
				kernelConfig.setValue(String.valueOf(autoGroupIncrementalCounter));
				em.merge(kernelConfig);
			}

		} catch (PersistenceException e) {
			throw new LogicLayerException(KernelErrorCodes.SET_AUTO_GROUP_INCREMENTAL_COUNTER,
					"Cannot set Auto Group incremental counter in kernel configuration.", e);
		}
	}

	public List<String> getUsersNotAssignedToAnyGroup() {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);
		Root<KernelUser> root = cQuery.from(KernelUser.class);

		cQuery.select(root.get(KernelUser_.uid));

		Subquery<String> subquery = cQuery.subquery(String.class);
		Root<KernelUserGroup> userGroupRoot = subquery.from(KernelUserGroup.class);
		
		subquery.select(userGroupRoot.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid));
		subquery.distinct(true);

		subquery.where(cb.equal(userGroupRoot.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid), root.get(KernelUser_.uid)));
		Predicate whereCond = cb.not(cb.exists(subquery));
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(whereCond, tenantPredicate));

		try {
			return em.createQuery(cQuery).getResultList();
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * @param groupId
	 * @return
	 */
	public List<String> getUserOfGroup(final Integer groupId) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);

		cQuery.select(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid));

		cQuery.where(cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.groupId), groupId));
		
		try {
			return em.createQuery(cQuery).getResultList();
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * It add new auto group with name AUTO_GROUP_<autoGroupIncrementalCounter>, and returns 
	 * newly added groupID.
	 * 
	 * @param autoGroupIncrementalCounter
	 * @return
	 * @throws LogicLayerException 
	 */
	private KernelGroup addAutoGroup(int autoGroupIncrementalCounter) throws LogicLayerException {

		String autoGroupName = KernelGroupLogic.AUTO_GROUP + "_" + autoGroupIncrementalCounter;

		KernelGroup group = addAutoGroup(autoGroupName);

		em.flush();

		return group;
	}
	
	
	/**
	 * The method supports auto grouping feature for users with no group(s). <br>
	 * The method runs only on MASTER MGT node. <br>
	 * If the method was called on non-MGT node or on MGT non-MASTER node: JGroups
	 * call will be sent to initiate auto grouping on master MGT node.<br>
	 * 
	 * 
	 * @throws LogicLayerException
	 */
	public AutoGroupingState autoGrouping() throws LogicLayerException {

		if (!kernelCommunicationLogic.isMaster() || SettingsProducer.getNodeType() != SsmsNodeType.MGT) {
			/// jgroups call
			return callAutoGroupingOnMgtMasterNode();
		}

		// the thread is running on MASTER MGT 
		return runAutoGroupingProcessOnThisNode();
	}

	public AutoGroupingState runAutoGroupingProcessOnThisNode() throws LogicLayerException {
		if (!kernelCommunicationLogic.isMaster() || SettingsProducer.getNodeType() != SsmsNodeType.MGT) {
			return AutoGroupingState.NOT_SUPPORTED_BY_NODE;
		}
		
		if (tenantsMakingAutoGrouping.add(tenantCtx.getKsTenantId())) {
			
			try {
				long startAutoGrouping = System.currentTimeMillis();

				List<String> notAssignedUsers = getUsersNotAssignedToAnyGroup();

				if (CollectionUtils.isEmpty(notAssignedUsers)) {
					return AutoGroupingState.USER_ALREADY_ASSIGNED_TO_GROUP;
				}

				autoGroupUsers(notAssignedUsers);

				if (logger.isDebugEnabled()) {
					long executionTimeInsec = (System.currentTimeMillis() - startAutoGrouping) / 1000;
					logger.debug("Successfully completed Auto-Grouping. Total execution time (seconds) : "
							+ executionTimeInsec);
				}
				
				return AutoGroupingState.SUCCESSFULLY_PROCESSED;

			} catch (PersistenceException e) {
				if (em.getTransaction().isActive()) {
					em.getTransaction().rollback();
				}
				throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "Auto grouping failed.", e);
			} finally {
				tenantsMakingAutoGrouping.remove(tenantCtx.getKsTenantId());
			}
		} else {
			return AutoGroupingState.ALREADY_RUNNING;
		}
	}

	private void autoGroupUsers(List<String> notAssignedUsers) throws LogicLayerException {
		int hibernateBatchSize = determineHibernateBatchSize();

		if (!em.getTransaction().isActive()) {
			em.getTransaction().begin();
		}

		int autoGroupIncrementalCounter = getAutoGroupIncrementalCounter();
		
		int assignedUser = 0;
		int counter = 0;

		while (assignedUser < notAssignedUsers.size()) {

			autoGroupIncrementalCounter++;

			KernelGroup group = addAutoGroup(autoGroupIncrementalCounter);

			while ((counter == 0 || (counter % kernelSettings.getMaximumUsersInAutoGroup()) != 0)
					&& assignedUser < notAssignedUsers.size()) {

				KernelUserGroupPK pk = new KernelUserGroupPK();
				pk.setUid(notAssignedUsers.get(assignedUser));
				pk.setGroupId(group.getGroupId());
				KernelUserGroup kernelUserGroup = new KernelUserGroup(pk);

				em.persist(kernelUserGroup);

				assignedUser++;
				counter++;

				// For Batch Insert
				if ((counter % hibernateBatchSize) == 0) {
					/*
					 * flush a batch of inserts and release memory: If we don't release memory here,
					 * it grows until we finish batch processing loop.
					 */
					em.flush();
					em.clear();
				}
			}

			// reset counter for next iteration.
			counter = 0;
		}

		setAutoGroupIncrementalCounter(autoGroupIncrementalCounter);

		em.getTransaction().commit();
	}

	private int determineHibernateBatchSize() {
		Map<String, Object> emProperties = em.getEntityManagerFactory().getProperties();

		return Integer.parseInt((emProperties.get(HIBERNATE_BATCH_SIZE) == null) ? "10"
				: (String) emProperties.get(HIBERNATE_BATCH_SIZE));
	}
	
	private AutoGroupingState callAutoGroupingOnMgtMasterNode() throws LogicLayerException {
		logger.info("Calling: callAutoGroupingOnMgtMasterNode");
		
		SsmsNode masterMgtNode = communicationManager.determineMasterNode(SsmsNodeType.MGT);
		if(masterMgtNode != null) {
			String nodeId = masterMgtNode.getNodeID();
			SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC,
					KernelRemoteLogic.AUTO_GROUPING);
			
			return kernelCommunicationLogic.triggerUnicast(methodCall, CommunicationManager.constructMemberName(nodeId, SsmsNodeType.MGT), null);
		} else {
			return AutoGroupingState.NOT_SUPPORTED_BY_NODE;
		}
		
	}
	
	
	
	/**
	 * Executes group import (mass user to group assignment).
	 * 
	 * @param groupUsers
	 * @param importGroupName
	 * @return
	 * @throws LogicLayerException
	 */
	public void importGroups(Map<String, KernelUserGroupAssignment> groupUsers, String importGroupName,
			GroupImportStatus groupImportStatus, GroupImportEventListener groupImportEventListener, String operatorName, int roleId, String ip) throws LogicLayerException {
		if (groupUsers == null) {
			throw new LogicLayerException(KernelErrorCodes.MISSING_GROUP_IMPORT_DATA, "Group import data missing.");
		}
		
		if (importGroupName == null || importGroupName.isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NAME_INVALID, "Group name must not be empty.");
		}
		
		int addedUsers = 0;
		int removedUsers = 0;
		int movedUsers = 0;
		
		if (logger.isDebugEnabled()) {
			logger.debug("Started updating user group assignments for import data.");
		}
		
		Map<String, Object> emProperties = em.getEntityManagerFactory().getProperties();
		int hibernateBatchSize = Integer.parseInt((emProperties.get(HIBERNATE_BATCH_SIZE) == null) ? "10"
				: (String) emProperties.get(HIBERNATE_BATCH_SIZE));
		
		try {
		
			if (!em.getTransaction().isActive()) {
				em.getTransaction().begin();
			}
					
			int counter=0;
			groupImportStatus.setMaxValue(groupUsers.size());
			
			for (Entry<String, KernelUserGroupAssignment> userGroup : groupUsers.entrySet()) {
				counter++;
				
				groupImportStatus.updateStatus(GroupImportStatus.Status.ASSIGNING, counter);
				groupImportEventListener.updateProgress(groupImportStatus);
				
				KernelUserGroupAssignment userGroupAssignment = userGroup.getValue();
	
				// skip users with errors
				if (userGroupAssignment.getError() != null) {
					logger.warn("Skipped user with internal [" + userGroupAssignment.getUserLoginId() + "]:"
							+ userGroupAssignment.getError());
					continue;
				}
	
				boolean removedFromOtherGroup = false;
	
				if (userGroupAssignment.getRemoveFromGroup() != null && userGroupAssignment.getAddToGroup() != null) {
					try {
						//kernelUserGroupLogic.unassignGroupFromUserNoCheckNoAudit(userGroupAssignment.getInternalUserId());
						kernelUserGroupLogic.updateGroupUserNoCheckNoAudit(userGroupAssignment.getInternalUserId(),
								userGroupAssignment.getAddToGroupId());
	
						// removed from target group
						if (userGroupAssignment.getRemoveFromGroup().equals(importGroupName)) {
							removedUsers++;
						}
						// removed from other group
						else {
							removedFromOtherGroup = true;
						}
						
						addedUsers++;
						if (removedFromOtherGroup) {
							movedUsers++;
						}
					} catch (LogicLayerException e) {
						logger.warn("Moving of user [" + userGroup.getKey() + " from group ["
								+ userGroupAssignment.getRemoveFromGroup() + " failed.", e);
					}
				} else
				
				// first remove user from previous group
				if (userGroupAssignment.getRemoveFromGroup() != null) {
					try {
						kernelUserGroupLogic.unassignGroupFromUserNoCheckNoAudit(userGroupAssignment.getInternalUserId());
	
						// removed from target group
						if (userGroupAssignment.getRemoveFromGroup().equals(importGroupName)) {
							removedUsers++;
						}
						// removed from other group
						else {
							removedFromOtherGroup = true;
						}
					} catch (LogicLayerException e) {
						logger.warn("Removing of user [" + userGroup.getKey() + " from group ["
								+ userGroupAssignment.getRemoveFromGroup() + " failed.", e);
					}
				} else
	
				// then add user to new group
				if (userGroupAssignment.getAddToGroup() != null) {
					// ADD
					try {
						kernelUserGroupLogic.assignGroupToUserNoCheckNoAudit(userGroupAssignment.getInternalUserId(),
								userGroupAssignment.getAddToGroupId());
	
						addedUsers++;
						if (removedFromOtherGroup) {
							movedUsers++;
						}
					} catch (LogicLayerException e) {
						logger.warn("Assigning of user [" + userGroup.getKey() + " to group ["
								+ userGroupAssignment.getAddToGroup() + " failed.", e);
					}
				}
				
				// For Batch Insert
				if ((counter % hibernateBatchSize) == 0) {
					 /*
					  * flush a batch of inserts and release memory: If we don't release memory here, 
					  * it grows until we finish batch processing loop. 
					  */
					em.flush();
					em.clear();
				}
			}
			
			groupImportStatus.updateStatus(GroupImportStatus.Status.ASSIGNING_DONE, counter);
			groupImportStatus.setImportGroupResult(new ImportGroupResult(addedUsers, removedUsers, movedUsers));
			groupImportEventListener.updateProgress(groupImportStatus);
			
			if (logger.isDebugEnabled()) {
				logger.debug("Finished updating user group assignments for import data.");
			}
	
			// message for audit and log
			String auditMessage = "Added " + addedUsers + " users to group [" + importGroupName
					+ "] and removed " + removedUsers + " users from group. " + movedUsers
					+ " of the added users were moved from other groups.";
	
			// logging
			logger.info(auditMessage);
	
			if (operatorName == null) {
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSGROUP.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
						KernelModuleControl.ID, importGroupName, auditMessage);
			} else {
				ssmsAudit.doAudit(em, KernelAuditingSubject.SSMSGROUP.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
						KernelModuleControl.ID, importGroupName, auditMessage, operatorName,
						roleId, ip);
			}
			
			em.getTransaction().commit();
		} catch (PersistenceException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "Assigning users to group failed.", e);
		}
	}
	
	/**
	 * Prepares group import data. (Validates given data and retrieves all additional data from DB)
	 * 
	 * @param uploadedUsers
	 * @param importToGroup
	 * @param removeFromGroup
	 * @throws LogicLayerException
	 */
	public void prepareImportGroupAssignment(Map<String, KernelUserGroupAssignment> uploadedUsers, String importToGroup,
			boolean removeFromGroup, GroupImportStatus groupImportStatus, GroupImportEventListener groupImportEventListener) throws LogicLayerException {
		if (logger.isDebugEnabled()) {
			logger.debug("Started analysing group import data.");
		}
		
		int selectedGroupId = 0;
		
		KernelGroup selectedGroup = getGroup(importToGroup);
		if (selectedGroup == null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NOT_FOUND, "Group [" + importToGroup + "] not found.");
		}
		selectedGroupId = selectedGroup.getGroupId();
		
		groupImportStatus.setMaxValue(uploadedUsers.size());
		
		int counter = 0;
		
		for (Entry<String, KernelUserGroupAssignment> userGroup : uploadedUsers.entrySet()) {
			counter++;
			
			groupImportStatus.updateStatus(GroupImportStatus.Status.ANALYSING_ASSIGN, counter);
			groupImportEventListener.updateProgress(groupImportStatus);

			KernelUserGroupAssignment userGroupAssignment = userGroup.getValue();

			// user exists ?
			KernelUser kernelUser = null;;
			try {
				kernelUser = userManager.getUserByLoginId(userGroup.getKey());
			} catch (KernelUserException e) {
				// user does not exist, no assignment possible
				userGroupAssignment.setError(e.getMessage() + " | " + e.getErrorCode().name());
				continue;
			}
			if (kernelUser == null) {
				// user does not exist, no assignment possible
				userGroupAssignment.setError("Unknown user.");
				continue;				
			}
			
			// set internal user ID, we will need it later
			userGroup.getValue().setInternalUserId(kernelUser.getUid());

			// user already in group ?
			try {
				KernelGroup currentGroup = kernelUserGroupLogic.getUserGroupByLoginId(userGroup.getKey());

				if (currentGroup == null) {
					// not assigned to a group, no further check needed, just set the group id for next steps
					userGroupAssignment.setAddToGroupId(selectedGroupId);
					continue;
				}

				if (currentGroup.getGroupName().equals(importToGroup)) {
					// already assigned, we can skip adding it again
					userGroupAssignment.setAddToGroup(null);
					continue;
				}

				// before adding to a new group, we have to remove the user from
				// its previous group
				userGroupAssignment.setRemoveFromGroup(currentGroup.getGroupName());
				userGroupAssignment.setRemoveFromGroupId(currentGroup.getGroupId());
				userGroupAssignment.setAddToGroupId(selectedGroupId);
			} catch (LogicLayerException e) {
				userGroupAssignment.setError(e.getMessage() + " | " + e.getErrorCode().name());
				continue;
			}
		}

		// if remove users enabled: which users to remove from group ?
		if (removeFromGroup) {
				KernelGroup kernelGroup = getGroup(importToGroup);
	
				if (kernelGroup != null) {
					groupImportStatus.setMaxValue(kernelGroup.getKernelUserGroups().size());
					counter = 0;
					for (KernelUserGroup kernelUserGroup : kernelGroup.getKernelUserGroups()) {
						counter++;
						
						if (kernelUserGroup.getKernelUser() == null) {
							continue;
						}
						
						if (uploadedUsers.containsKey(kernelUserGroup.getKernelUser().getUserLoginId()) == false) {
							uploadedUsers.put(kernelUserGroup.getKernelUser().getUserLoginId(), new KernelUserGroupAssignment(-1,
									kernelUserGroup.getKernelUser().getUserLoginId(), kernelUserGroup.getKernelUser().getUid(), null, importToGroup));
						}
						
						groupImportStatus.updateStatus(GroupImportStatus.Status.ANALYSING_REMOVE, counter);
						groupImportEventListener.updateProgress(groupImportStatus);
					}
				}
		}
		
		groupImportStatus.updateStatus(GroupImportStatus.Status.ANALYSIS_DONE, counter);
		groupImportEventListener.updateProgress(groupImportStatus);
		
		if (logger.isDebugEnabled()) {
			logger.debug("Finished analysing group import data.");
		}
	}
}
