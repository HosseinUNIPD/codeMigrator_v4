/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.rolepermission;

import java.security.Permission;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.ParameterExpression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.common.collect.Lists;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelRole_;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate_;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.logic.userrolemgt.UserRoleMgtLogicException;
import com.kobil.ssms.kernel.logic.logic.util.ObjectUtils;
import com.kobil.ssms.kernel.logic.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;
import com.kobil.utils.ValidationUtils;

/**
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
@ApplicationScoped
public class KernelRoleLogic {

	private static final Logger logger = LogManager.getLogger(KernelRoleLogic.class);

	static final String MSG_ROLE_ID_MUST_NOT_BE_NULL = "roleId must not be null";

	static final String MSG_MISSING_PARAMTER_KERNEL_ROLE_ROLE_ID = "Missing paramter KernelRole/roleId.";

	static final String MSG_ERROR_FILTER_NULL = "Error, filter null.";

	static final String MSG_MISSING_PARAMETER_FILTER_MUST_NOT_BE_NULL = "Missing parameter filter. Must not be null.";

	static final String MSG_MISSING_OLD_ROLE_TO_RENAME = "Missing old role to rename.";

	static final String MSG_MISSING_ROLE_TO_REMOVE = "Missing role to remove.";

	@Inject
	EntityManager entityManager;

	@Inject
	RolePermissionLogic rolePermissionLogic;
	
	@Inject
	UserRoleMgtLogic userRoleMgtLogic;
	
	@Inject
	SsmsAudit ssmsAudit;
	
	@Inject
	TenantContext tenantCtx;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	/**
	 * add an active system role
	 * @param role
	 * @throws RolePermissionLogicException
	 */
	@Transactional
	public void addRoleAsSystemRole(String role) throws RolePermissionLogicException {
		addRole(role, true, true, true); // system roles are always accessible to all users
	}
	
	/**
	 * Adds a new role.  
	 * It adds it as an active role. Additionally it can be set the system role flag by parameter. 
	 *
	 * @param role				the new role.
	 * @param isActive  		if the role is active
	 * @param isSystemRole  	if the role is a system role
	 * @param accessToAllUsers	if the role is accessible to all users
	 * 
	 * @throws RolePermissionLogicException
	 * 						RolePermissionErrorCode.ROLE_EXISTS		If the role already exists.
	 */
	@Transactional
	public void addRole(String role, final boolean isActive, final boolean isSystemRole, final boolean accessToAllUsers)
			throws RolePermissionLogicException {
		if (ValidationUtils.checkNullOrEmpty(role)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_MISSING,
					"Role name must not be null or empty.");
		}
		role = role.trim();
		
		String pattern = "[a-zA-Z0-9\\_\\-]+";

		if(!role.matches(pattern)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_INVALIED,
					"Role name contains invalid characters: " + role);
		}
		
		if(role.length() < 3) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_TOO_SHORT,
					"Role name is too short: " + role);
		}
				
		if (role.length() > 128) { // note: database allows 128 characters, the GUI allows 64 characters
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_TOO_LONG,
					"Role name is too long: " + role);
		}

		List<String> existingRoles = getRoleNames();
		if (existingRoles.contains(role)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_EXISTS, "Role already exists: " + role);
		}

		try {
			KernelRole roleToAdd = new KernelRole();
			roleToAdd.setRole(role);
			roleToAdd.setActive(isActive);
			roleToAdd.setSystemRole(isSystemRole);
			roleToAdd.setAccessToAllUsers(accessToAllUsers);

			entityManager.persist(roleToAdd);
			
			ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLE.getKey(), KernelAuditingAction.SSMSADD.getKey(), 
					KernelModuleControl.ID, roleToAdd.getRole(), roleToAdd.toString());
			
		} catch (PersistenceException e) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ADDING_ROLE_FAILED, e.getMessage());
		}
	}

	/**
	 * delete a role. First identify if the role is assigned to an operator. If so, it is not allowed to remove it. 
	 * Trigger update of authorization cache after role remove
	 * @param role - KernelRole - role to delete
	 * @throws RolePermissionLogicException
	 * <br> IllegalArgumentException of the mandatory role object parameter is null
	 * <br> RolePermissionErrorCode.ROLE_ASSIGNED_CERTIFICATE  - if the role is assigned to an operator (assigned to a certificate)
	 * <br> RolePermissionErrorCode.ROLE_DOES_NOT_EXIST - if the role can not be found any longer
	 * <br> RolePermissionErrorCode.DELETE_SYSTEMROLE_FORBIDDEN - if role to delete is a system role
	 * <br> RolePermissionErrorCode.GENERAL_ERROR - if a PersistenceException has been catched
	 */
	public void removeRole(KernelRole role) throws RolePermissionLogicException {
		// NOT transactional because we are triggering the rolepermission cache update. Therefore the transaction must
		// be finalized
		ValidationUtils.validateNotNull(role, MSG_MISSING_ROLE_TO_REMOVE);

		if (isRoleAssigned(role.getId())) {
			// the role is assigned to at least one certificate
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_ASSIGNED,
					"Role is assigned to certificate(s).");
		}

		List<Permission> permissions = rolePermissionLogic.getAssignedPermissionsOfRole(role.getId());
		if (permissions.isEmpty() == false) {
			// removing a role with assigned permissions is not allowed
			logger.warn("Role " + role.getRole() + " cannot be removed. It is assigned to " + permissions.toString());
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_HAS_ASSIGNED_PERMISSIONS);
		}
		try {
			if(!userRoleMgtLogic.getAssignedUsers(role.getId()).isEmpty()){
				// removing a role is not possible because it has assigned users
				throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_HAS_ASSIGNED_USERS);
			}
		} catch (UserRoleMgtLogicException e1) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR,
					"Could not remove permissions.", e1);
		}
		try {
			entityManager.getTransaction().begin();

			KernelRole roleToDelete = entityManager.find(KernelRole.class, role.getId());
			if (roleToDelete == null) {
				throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_DOES_NOT_EXIST,
						"Role scheduled for deletion not found in data base: " + role.getId() + ", " + role.getRole());
			}
			if (roleToDelete.isSystemRole()) {
				throw new RolePermissionLogicException(RolePermissionErrorCode.DELETE_SYSTEMROLE_FORBIDDEN,
						"Role scheduled for deletion is a system role and is not allowed to delete: "
								+ roleToDelete.getId() + ", " + roleToDelete.getRole());
			}
			entityManager.remove(roleToDelete);
			
			ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLE.getKey(), KernelAuditingAction.SSMSREMOVE.getKey(), 
					KernelModuleControl.ID, role.getRole(), role.toString());

			entityManager.getTransaction().commit();
		} catch (PersistenceException e) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR,
					"Could not remove permissions.", e);
		} finally {
			// not closing the entityManager enables us to use it in more than one request (like in the ArquillianTest done)
			// otherwise the entity manager is closed and the arquillian test which might run several requests in one test run will fail because of closed em.
			EntityManagerHelper.rollbackActiveTransaction(entityManager);
		}
		// trigger the role permission update of authorization cache
		rolePermissionLogic.triggerRolePermissionUpdate(null);
	}

	/**
	 * Modify a role.
	 * 
	 * @param oldRole	- KernelRole - The old role
	 * @param newRoleName	- String - The new role name.
	 * @param isAccessToAllUsers = boolean - true, if role has access to all users, otherwise false. 
	 */
	public void modifyRole(final KernelRole oldRole, final String newRoleName, final boolean isAccessToAllUsers) throws RolePermissionLogicException {
		ValidationUtils.validateNotNull(oldRole, MSG_MISSING_OLD_ROLE_TO_RENAME);

		if (ValidationUtils.checkNullOrEmpty(newRoleName)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.NEW_ROLE_NAME_MISSING,
					"New role name missing.");
		}

		if (!oldRole.getRole().equals(newRoleName) && roleExists(newRoleName)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.NEW_ROLE_NAME_EXISTS,
					"A role with a name equal to new role name already exists.");
		}
		
		if (oldRole.isSystemRole() && !isAccessToAllUsers) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.SYSTEM_ROLE_MUST_HAVE_ACCESS_TO_ALL_USERS,
					"System role must have access to all users. It cannot be removed.");
		}
		
		String pattern = "[a-zA-Z0-9\\_\\-]+";	
		
		if(!newRoleName.matches(pattern)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_INVALIED,
					"Role name could not be specific character");
		}

		if(newRoleName.length() < 3) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_TOO_SHORT,
					"Role name is too short");
		}
		
		if (newRoleName.length() > 128) { // note: database allows 128 characters, the GUI allows 64 characters
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_NAME_TOO_LONG,
					"Role name is too long");
		}

		try {
			entityManager.getTransaction().begin();
			
			KernelRole backupRole = ObjectUtils.copy(oldRole);
			oldRole.setRole(newRoleName);
			oldRole.setAccessToAllUsers(isAccessToAllUsers);
			entityManager.merge(oldRole);
			// merge of certificates not needed because they are now id based
			
			ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLE.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
					KernelModuleControl.ID, backupRole.getRole(), ObjectUtils.compareObjects(backupRole, oldRole));

			entityManager.getTransaction().commit();
		} catch (Exception e) {
			logger.warn("Failed to modify the role " + oldRole);
			if (e instanceof PersistenceException) {
				throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR, "Could not modify/rename role.", e);
			}
		} finally {
			// not closing the entityManager enables us to use it in more than one request (like in the ArquillianTest done)
			// otherwise the entity manager is closed and the arquillian test which might run several requests in one
			// test run will fail because of closed em.
			EntityManagerHelper.rollbackActiveTransaction(entityManager);
		}

		rolePermissionLogic.triggerRolePermissionUpdate(Collections.singletonList(oldRole.getId()));
	}

	/**
	 * Get Number of users from database by applying filters.
	 * 
	 * @return long - Number of SvmUsercertificate objects in database.
	 * 
	 * @throws RolePermissionLogicException
	 */
	public long getRoleListCount(final FilterCollection<? extends InternalSearchFilter> roleFilter)
			throws RolePermissionLogicException {
		if (logger.isDebugEnabled())
			logger.debug("Get Kernel role list count.");

		ValidationUtils.validateNotNull(roleFilter, "Error, filter must not be null.");

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, roleFilter);

		return getRoleListCount(cFilters);
	}

	/**
	 * Gets all roles which match the given filter.
	 * 
	 * @param rolesFilter	-	The filter which is used to filter the entries.
	 * @param getAll		-	If true, all entries are filtered, else only a maximum number.
	 * @param rangeParams	-	object with information about range with "from" and "limit" values 
	 * @param orderColumnInfo - {@link JPASortingColumnInfo} object, containing order column info
	 * 
	 * @return	The filtered roles.
	 * 
	 * @throws RolePermissionLogicException 
	 * 				RolePermissionErrorCode.GENERAL_ERROR	if getting the users failed.
	 */
	public RangeResponse<KernelRole> getRoleList(final FilterCollection<? extends InternalSearchFilter> rolesFilter,
			final boolean getAll, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo) throws RolePermissionLogicException {
		ValidationUtils.validateNotNull(rolesFilter, MSG_ERROR_FILTER_NULL);

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, rolesFilter);

		return getRoleList(cFilters, getAll, rangeParams, orderColumnInfo);
	}

	/**
	 * Gets all roles which match the given filter.
	 * 
	 * @param cFilters			The filter which is used to filter the entries.
	 * @param getAll			If true, all entries are filtered, else only a maximum number.
	 * @param rangeParams 		object with information about range with "from" and "limit" values 
	 * @param orderColumnInfo = {@link JPASortingColumnInfo} object, containing order column info
	 * 
	 * @return	The filtered users.
	 * 
	 * @throws RolePermissionLogicException 
	 * 				PamLogicException.GENERAL_ERROR	if getting the users failed.
	 */
	public RangeResponse<KernelRole> getRoleList(final CombinedFilter cFilters, final boolean getAll,
			RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo)
			throws RolePermissionLogicException {
		ValidationUtils.validateNotNull(cFilters, MSG_ERROR_FILTER_NULL);

		RangeResponse<KernelRole> rangeResult = new RangeResponse<>();
		
		Integer limit = null;
		if (rangeParams != null) {
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}
		
		try {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<KernelRole> cQuery = cb.createQuery(KernelRole.class);
			Root<KernelRole> root = cQuery.from(KernelRole.class);
			
			cQuery.select(root);

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, root, cFilters);
			Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
			
			if (whereCond != null) {
				whereCond = cb.and(tenantPredicate, whereCond);
			}else {
				whereCond = tenantPredicate;
			}
			cQuery.where(whereCond);
			
			Expression<?> expression = null;

			boolean ascending = true;
			if (orderColumnInfo != null) {
				expression = JPAFilterFactory.getExpression(root, orderColumnInfo);
				ascending = orderColumnInfo.isAscending();
			} else {
				expression = root.get(KernelRole_.role);
				OrderResult order = new OrderResult("role", true);
				rangeResult.setOrder(order);
			}

			if (ascending) {
				cQuery.orderBy(cb.asc(expression));
			} else {
				cQuery.orderBy(cb.desc(expression));
			}
			
			TypedQuery<KernelRole> typedQuery = entityManager.createQuery(cQuery);
			if (!getAll) {
				typedQuery.setMaxResults(kernelSettings.getTableMaximumLength());
			}

			if (rangeParams != null) {
				typedQuery.setFirstResult(rangeParams.getFrom());
				typedQuery.setMaxResults(limit + 1);
			}

			List<KernelRole> result = typedQuery.getResultList();
			if (rangeParams != null && result != null && result.size() > limit) {
				rangeResult.setMoreExist(true);
				result.remove(limit.intValue());
			}

			rangeResult.setValues(result);
			
			return rangeResult;
		} catch (PersistenceException e) {
			if (logger.isDebugEnabled())
				logger.debug("Get Kernel role list failed.");

			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR, "Failed to select roles.", e);
		}
	}
	
	public List<KernelRole> getAllRoles(boolean accessToAllUsers)
			throws RolePermissionLogicException {
		try {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<KernelRole> cQuery = cb.createQuery(KernelRole.class);
			Root<KernelRole> root = cQuery.from(KernelRole.class);

			cQuery.select(root);
			Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
			Predicate whereCond = cb.equal(root.get(KernelRole_.accessToAllUsers), accessToAllUsers);
			cQuery.where(cb.and(whereCond, tenantPredicate));

			return entityManager.createQuery(cQuery).getResultList();
		} catch (PersistenceException e) {
			if (logger.isDebugEnabled())
				logger.debug("Get Kernel role list failed.");

			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR, "Failed to get all roles.", e);
		}
	}

	/**
	 * Get Number of roles from database by applying filters.
	 * 
	 * @return long - Number of SvmUsercertificate objects in database.
	 * 
	 */
	public long getRoleListCount(final CombinedFilter cFilters) throws RolePermissionLogicException {
		if (logger.isDebugEnabled())
			logger.debug("Get kernel role list count.");

		ValidationUtils.validateNotNull(cFilters, MSG_MISSING_PARAMETER_FILTER_MUST_NOT_BE_NULL);

		try {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);

			Root<KernelRole> from = cQuery.from(KernelRole.class);

			cQuery.select(cb.count(from));
			Predicate tenantPredicate = cb.equal(from.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
			Predicate whereCondition = JPAFilterFactory.getFilterPredicates(cb, from, cFilters);
			if (whereCondition != null) {
				whereCondition = cb.and(whereCondition, tenantPredicate);
			}else {
				whereCondition = tenantPredicate;
			}
			cQuery.where(whereCondition);

			return entityManager.createQuery(cQuery).getSingleResult();
		} catch (PersistenceException e) {
			if (logger.isDebugEnabled())
				logger.debug("Get Kernel role list count failed.");

			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR, "Failed to select roles.", e);
		}
	}

	/**
	 * activate role
	 * @param kernelRole - {@link KernelRole} - may be null - KernelRole object to toggle its active state property
	 * @param triggerRolePermissionUpd - boolean - trigger the update of role permission cache
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.ROLE_DOES_NOT_EXIST
	 * <br> RolePermissionErrorCode.ROLE_ALREADY_ACTIVE
	 */
	public void activateRole(final KernelRole kernelRole, final boolean triggerRolePermissionUpd)
			throws RolePermissionLogicException {
		toggleIsActiveOfRole(true, kernelRole, null, triggerRolePermissionUpd);
	}

	/**
	 * activate role
	 * @param roleId - Integer - may be null - role ID whose kernelRole object isActive property to toggle
	 * @param triggerRolePermissionUpd - boolean - trigger the update of role permission cache
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.ROLE_DOES_NOT_EXIST
	 * <br> RolePermissionErrorCode.ROLE_ALREADY_ACTIVE
	 * <br> RolePermissionErrorCode.ACTIVATE_ROLE_FAILED
	 */
	public void activateRole(final Integer roleId, final boolean triggerRolePermissionUpd)
			throws RolePermissionLogicException {
		toggleIsActiveOfRole(true, null, roleId, triggerRolePermissionUpd);
	}

	/**
	 * deactivate role
	 * @param kernelRole - {@link KernelRole} - may be null - KernelRole object to toggle its active state property
	 * @param triggerRolePermissionUpd - boolean - trigger the update of role permission cache
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.ROLE_DOES_NOT_EXIST
	 * <br> RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE
	 */
	public void deactivateRole(final KernelRole kernelRole, final boolean triggerRolePermissionUpd)
			throws RolePermissionLogicException {
		toggleIsActiveOfRole(false, kernelRole, null, triggerRolePermissionUpd);
	}

	/**
	 * deactivate role
	 * @param roleId - Integer - may be null - role ID whose kernelRole object isActive property to toggle
	 * @param triggerRolePermissionUpd - boolean - trigger the update of role permission cache
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.ROLE_DOES_NOT_EXIST
	 * <br> RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE
	 * <br> RolePermissionErrorCode.DEACTIVATE_ROLE_FAILED
	 */
	public void deactivateRole(final Integer roleId, final boolean triggerRolePermissionUpd)
			throws RolePermissionLogicException {
		toggleIsActiveOfRole(false, null, roleId, triggerRolePermissionUpd);
	}

	/**
	 * toggle active state of role
	 * @param activate - boolean - flag to decide if the role shall be activated (true) or deactivated (false)
	 * @param kernelRole - {@link KernelRole} - may be null - KernelRole object to toggle its active state property
	 * @param roleId - Integer - may be null - role ID whose kernelRole object isActive property to toggle
	 * @param triggerRolePermissionUpd - boolean - trigger the update of role permission cache
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.ROLE_DOES_NOT_EXIST
	 * <br> RolePermissionErrorCode.ROLE_ALREADY_ACTIVE
	 * <br> RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE
	 * <br> RolePermissionErrorCode.ROLE_ASSIGNED
	 * @throws IllegalArgumentException - if kernelRole and roleId parameter are null
	 */
	private void toggleIsActiveOfRole(final boolean activate, final KernelRole kernelRole, final Integer roleId,
			final boolean triggerRolePermissionUpd) throws RolePermissionLogicException {
		KernelRole foundRole = null;
		if (kernelRole == null && roleId == null) {
			logger.warn(MSG_MISSING_PARAMTER_KERNEL_ROLE_ROLE_ID);
			throw new IllegalArgumentException(MSG_MISSING_PARAMTER_KERNEL_ROLE_ROLE_ID);
		}
		if (kernelRole != null) {
			foundRole = entityManager.find(KernelRole.class, kernelRole.getId());
		} else if (roleId > 0) {
			foundRole = entityManager.find(KernelRole.class, roleId);
		}
		if (foundRole == null) {
			String msg = "Role does not exist: " + (kernelRole != null ? kernelRole.getRole() : "roleId=" + roleId.toString());
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_DOES_NOT_EXIST, msg);
		}
		if (activate == true && foundRole.isActive() == true) {
			String msg = "Role is already active: " + foundRole.getRole();
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_ALREADY_ACTIVE, msg);
		} else if (activate == false && foundRole.isActive() == false) {
			String msg = "Role is already deactivated: " + foundRole.getRole();
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE, msg);
		}
		if (!activate && isRoleAssigned(foundRole.getId())) {
			// the role is assigned to at least one certificate, forbidden to deactivate
			String msg = "Role is assigned to certificate(s): " + foundRole.getRole();
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_ASSIGNED, msg);
		}

		try {
			entityManager.getTransaction().begin();

			int keyAction = KernelAuditingAction.SSMSACTIVATE.getKey();
			String stringAction = "Role activated";
			if (activate) {
				foundRole.setActive(true);
			} else {
				foundRole.setActive(false);
				keyAction = KernelAuditingAction.SSMSDEACTIVATE.getKey();
				stringAction = "Role deactivated";
			}
			entityManager.merge(foundRole);

			ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLE.getKey(), keyAction, KernelModuleControl.ID, foundRole.getRole(),
					stringAction);
					
			entityManager.getTransaction().commit();
		} catch (Exception e) {
			if (e instanceof PersistenceException) {
				logger.error("Failed to activate/deactivate role: " + foundRole.toString());
				if (activate) {
					throw new RolePermissionLogicException(RolePermissionErrorCode.ACTIVATE_ROLE_FAILED,
							"Could not activate role" + foundRole.getId() + ", " + foundRole.getRole(), e);
				}
				throw new RolePermissionLogicException(RolePermissionErrorCode.DEACTIVATE_ROLE_FAILED,
						"Could not deactivate role" + foundRole.getId() + ", " + foundRole.getRole(), e);
			}
			logger.error("Failed to create audit for activating/deactivating the role " + foundRole.toString());
		} finally {
			// not closing the entityManager enables as to use it in more than one requests (like in the ArquillianTest
			// done)
			// otherwise the entity manager is closed and the arquillian test which might run several requests in one
			// test run will fail because of closed em.
			EntityManagerHelper.rollbackActiveTransaction(entityManager);
		}
		// trigger the role permission update of authorization cache
		if (triggerRolePermissionUpd) {
			rolePermissionLogic.triggerRolePermissionUpdate(Collections.singletonList(foundRole.getId()));
		}
	}

	/**
	 * returns the {@link KernelRole} object fetched by Id
	 * @param roleId
	 * @return {@link KernelRole} or null if not found
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.NON_UNIQUE_RESULT if more than one kernel role was found
	 */
	public KernelRole getKernelRoleById(int roleId) throws RolePermissionLogicException {
		List<KernelRole> resRoles = getKernelRoles(roleId, null, null, null, null);
		if (resRoles == null || resRoles.isEmpty()) {
			logger.debug("No role for id " + roleId + " found");
			return null;
		}
		if (resRoles.size() > 1) {
			logger.error("More than one Kernel role found for id " + roleId + ". Unique violation.");
			throw new RolePermissionLogicException(RolePermissionErrorCode.NON_UNIQUE_RESULT,
					"More than one kernel role found id " + roleId);
		}
		return resRoles.get(0);
	}

	/**
	 * get a list of KernelRole by role name
	 * @param roleName - String - name of role(s) to be found
	 * @return List<{@link KernelRole}> - empty if not found; if roleName was null, all roles will be returned
	 */
	public List<KernelRole> getKernelRolesByName(final String roleName) {
		List<KernelRole> resRoles = getKernelRoles(null, roleName, null, null, null);
		if (resRoles == null || resRoles.isEmpty()) {
			logger.info("No roles found for roleName=" + roleName);
			return (Collections.<KernelRole> emptyList());
		}
		return resRoles;
	}

	/**
	 * gets the role id by roleName
	 * @param roleName
	 * @param isActive
	 * @param isSystemRole
	 * @return one single ID of a role, -1 if the search by name was not unique or it has not been found 
	 */
	public int getRoleIDByName(final String roleName, final Boolean isActive, final Boolean isSystemRole) {
		List<KernelRole> resList = getKernelRoles(roleName, isActive, isSystemRole);
		if (resList.isEmpty() || resList.size() > 1) {
			// not found or not unique
			logger.error("Role ID of role " + roleName + (resList.isEmpty() ? " not found." : " is not unique."));
			return -1;
		}
		return resList.get(0).getId();
	}

	/**
	 * get a list of KernelRole by role name
	 * @param roleName - String - name of role(s) to be found
	 * @param isActive - Boolean - active flag, may be null, if null it is not filtered for isActive
	 * @param isSystemRole - Boolean - system role flag, may be null, if null it is not filtered for isSystemRole
	 * @return List<{@link KernelRole}> - empty if not found
	 */
	public List<KernelRole> getKernelRoles(final String roleName, final Boolean isActive, final Boolean isSystemRole) {
		List<KernelRole> resRoles = getKernelRoles(null, roleName, isActive, isSystemRole, null);
		if (CollectionUtils.isEmpty(resRoles)) {
			logger.debug("No roles for role name '" + (roleName == null ? "null" : roleName) + ", isActive is "
					+ (isActive != null ? (isActive ? "true" : "false") : "null") + ", isSystemRole is "
					+ (isSystemRole != null ? (isSystemRole ? "true" : "false") : "null") + " found.");
			return (Collections.<KernelRole> emptyList());
		}
		return resRoles;
	}

	/**
	 * get a list of system KernelRole by role name
	 * 
	 * @return List<{@link KernelRole}> - empty if not found
	 */
	public List<KernelRole> getSystemKernelRoles() {
		List<KernelRole> resRoles = getKernelRoles(null, null, null, true, null);
		if (resRoles == null || resRoles.isEmpty()) {
			logger.debug("No system roles found");
			return (Collections.<KernelRole> emptyList());
		}
		return resRoles;
	}

	/**
	 * fetches all roles in table filtered by tenant id
	 * @return
	 */
	public List<KernelRole> getKernelRoles() {
		List<KernelRole> resRoles = getKernelRoles(null, null, null, null, null);
		if (resRoles == null || resRoles.isEmpty()) {
			logger.debug("No roles found");
			return (Collections.<KernelRole> emptyList());
		}
		return resRoles;
	}
	
	
	/**
	 * fetches all roles in table without filter by tenant id
	 * @return
	 */
	public List<KernelRole> getKernelRolesWithoutFilteredByTenantId() {
		
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelRole> cQuery = cb.createQuery(KernelRole.class);
		Root<KernelRole> root = cQuery.from(KernelRole.class);

		cQuery.select(root);
		TypedQuery<KernelRole> typedQuery = entityManager.createQuery(cQuery);
		
		try {
			return typedQuery.getResultList();
		} catch (PersistenceException e) {
			logger.error("Failed to create query to retrieve the kernel roles", e);
			return Lists.newArrayList();
		}
	}

	/**
	 * fetches all active roles in table
	 * @return
	 */
	public List<KernelRole> getActiveKernelRoles() {
		List<KernelRole> resRoles = getKernelRoles(null, null, true, null, null);
		if (resRoles == null || resRoles.isEmpty()) {
			logger.debug("No active roles found");
			return (Collections.<KernelRole> emptyList());
		}
		return resRoles;
	}
	
	/**
	 * fetches all active roles in table filtered by tenant
	 * @return
	 */
	
	public List<KernelRole> getActiveKernelRolesFilterByTenantId() {
		List<KernelRole> resRoles = getActiveKernelRoles();
		if (resRoles == null || resRoles.isEmpty()) {
			logger.debug("No active roles found");
			return (Collections.<KernelRole> emptyList());
		}
		return resRoles.stream()
				.filter(role -> role.getKsTid().equals(tenantCtx.getKsTenantId()))
				.collect(Collectors.toList());
	}

	/**
	 * fetches all roles which have the accessToAllUsers flag set
	 * @return
	 */
	public List<KernelRole> getAccessToAllUsersKernelRoles() {
		List<KernelRole> resRoles = getKernelRoles(null, null, null, null, true);
		if (resRoles == null || resRoles.isEmpty()) {
			logger.debug("No roles found");
			return (Collections.<KernelRole> emptyList());
		}
		
		return resRoles;
	}
/**
	public void createTenantInitialRoleAndPermissions(String newTenantId) {
		String tempTenant = tenantCtx.getCurrentTenantID();
		tenantCtx.setCurrentTenant(newTenantId);
		createTenantInitialRoles();
		tenantCtx.setCurrentTenant(tempTenant);
	}	
	
	public void createTenantInitialRoles() {
		List<KernelTenantRoleReferenceData> tenantRoleReferanceData = getKernelTenantRolesReferenceData();
		tenantRoleReferanceData.forEach(tenantRoleReferance -> {
			action_addRole(tenantRoleReferance.getRole(),tenantRoleReferance.getId());
		});
	}

	private List<KernelTenantRoleReferenceData> getKernelTenantRolesReferenceData() {
		CriteriaQuery<KernelTenantRoleReferenceData> cQuery = entityManager.getCriteriaBuilder()
				.createQuery(KernelTenantRoleReferenceData.class);
		Root<KernelTenantRoleReferenceData> root = cQuery.from(KernelTenantRoleReferenceData.class);
		cQuery.select(root);
		return entityManager.createQuery(cQuery).getResultList();
	}	
	
	public void action_addRole(String newRoleName,int roleId) {

		try {
			addRole(newRoleName, true, true, false); // add a system role
			logger.info("New role [" + newRoleName + "] added.");
			if (roleId > 0) {
				logger.debug("Try to add rolepermission of role id:" + roleId);
				// update role permissions according to selected role to copy the rolepermission assignments of
				List<KernelRole> newRoleList = getKernelRoles(newRoleName, true, true);
				KernelRole newRole = newRoleList.get(0);
				List<Permission> permsOfRoleToCopyFrom = getAssignedPermissionsOfRole(roleId);
				if (permsOfRoleToCopyFrom == null || permsOfRoleToCopyFrom.isEmpty()) {
					logger.error("Failed to add role permissions of role with id" + roleId
							+ " to new role " + newRole.getRole() + ", id " + newRole.getId());
				}
				List<KernelRolePermissionPK> newRolePermissions = new ArrayList<>();
				for (Permission copyPerm : permsOfRoleToCopyFrom) {
					newRolePermissions.add(new KernelRolePermissionPK(newRole.getId(), copyPerm.getName()));
				}
				try {
					rolePermissionLogic.addRolePermissions(newRolePermissions, true);
				} catch (RolePermissionLogicException re) {
					logger.error("Failed to add role permissions of role with id"
							+ roleId + " to new role " + newRole.getRole() + ", id "
							+ newRole.getId() + ". Error: " + re.getMessage());
				}
				logger.info("And add role permission assignements of role id "
						+ roleId + " to new role [" + newRoleName + "] successful.");
				
			}
		} catch (RolePermissionLogicException e) {
			logger.error("Adding new role [" + newRoleName + "] failed:", e);
		}
	}	
	
	public synchronized List<Permission> getAssignedPermissionsOfRole(int roleId) {
		List<Permission> result = new ArrayList<>();
		
		List<KernelTenantRolePermissionReferenceData> list = getKernelTenantRolePermissionReferenceData();
		
		List<KernelTenantRolePermissionReferenceData> listFilteredByRoleId  = list.stream().filter(e -> e.getId().getRoleID() == roleId ).collect(Collectors.toList());
		
		for(KernelTenantRolePermissionReferenceData data : listFilteredByRoleId) {
			result.add(new SimplePermission(data.getId().getPermission()));
		}
		
		return Collections.unmodifiableList(result);
	}		
	
	private List<KernelTenantRolePermissionReferenceData> getKernelTenantRolePermissionReferenceData() {
		CriteriaQuery<KernelTenantRolePermissionReferenceData> cQuery = entityManager.getCriteriaBuilder()
				.createQuery(KernelTenantRolePermissionReferenceData.class);
		Root<KernelTenantRolePermissionReferenceData> root = cQuery.from(KernelTenantRolePermissionReferenceData.class);
		cQuery.select(root);
		return entityManager.createQuery(cQuery).getResultList();
	}	
*/
	/**
	 * get a filtered list of KernelRole
	 * @param rolesId - Integer - id of role to be found, may be null
	 * @param role - String - name of role(s) to be found, may be null
	 * @param isActive - Boolean - active flag, may be null, if null it is not filtered for isActive
	 * @param isSystemRole - Boolean - system role flag, may be null, if null it is not filtered for isSystemRole
	 * @param accessToAllUsers - Boolean - role flag, may be null, if null it is not filtered for accessToAllUsers
	 */
	private List<KernelRole> getKernelRoles(final Integer rolesId, final String role, final Boolean isActive,
			final Boolean isSystemRole, final Boolean accessToAllUsers) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelRole> cQuery = cb.createQuery(KernelRole.class);
		Root<KernelRole> root = cQuery.from(KernelRole.class);

		cQuery.select(root);

		Predicate predicate = null;

		ParameterExpression<Integer> rolesIdParam = null;
		
		// set the filter
		if (rolesId != null) {
			rolesIdParam = cb.parameter(Integer.class);
			predicate = cb.equal(root.get(KernelRole_.id), rolesIdParam);
		} else {
			if (role != null) {
				predicate = cb.equal(root.get(KernelRole_.role), role);
			}
		}
		if (isActive != null) {
			Predicate isActivePre = cb.equal(root.get(KernelRole_.active), isActive.booleanValue());
			if (predicate == null) {
				predicate = isActivePre;
			} else {
				predicate = cb.and(predicate, isActivePre);
			}
		}
		if (isSystemRole != null) {
			Predicate isSystemRolePre = cb.equal(root.get(KernelRole_.systemRole), isSystemRole.booleanValue());
			if (predicate == null) {
				predicate = isSystemRolePre;
			} else {
				predicate = cb.and(predicate, isSystemRolePre);
			}
		}
		if (accessToAllUsers != null) {
			Predicate isAccessToAllUsersPre = cb.equal(root.get(KernelRole_.accessToAllUsers), accessToAllUsers.booleanValue());
			if (predicate == null) {
				predicate = isAccessToAllUsersPre;
			} else {
				predicate = cb.and(predicate, isAccessToAllUsersPre);
			}
		}

		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		if (predicate != null) {
			predicate = cb.and(predicate, tenantPredicate);
		}else {
			predicate = tenantPredicate;
		}
		cQuery.where(predicate);
		
		TypedQuery<KernelRole> typedQuery = entityManager.createQuery(cQuery);
		
		if(rolesIdParam != null) {
			typedQuery.setParameter(rolesIdParam, rolesId);
		}	

		try {
			return typedQuery.getResultList();
		} catch (PersistenceException e) {
			logger.error("Failed to create query to retrieve the kernel roles", e);
			return null;
		}
	}

	/**
	 * Checks if a role is assigned (to an operator).
	 * 
	 * @param roleId	The roleId
	 * 
	 * @return	True, if role is assigned, else false.
	 */
	public boolean isRoleAssigned(final int roleId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Integer> cQuery = cb.createQuery(Integer.class);

		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);
		
		cQuery.select(root.get(KernelX509Certificate_.roleId));
		
		ParameterExpression<Integer> roleIdParam = cb.parameter(Integer.class);

		Predicate predicate = cb.equal(root.get(KernelX509Certificate_.roleId), roleIdParam);
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(cb.and(predicate, tenantPredicate));
		
		TypedQuery<Integer> typedQuery = entityManager.createQuery(cQuery).setFirstResult(0).setMaxResults(1);
		
		typedQuery.setParameter(roleIdParam, roleId);

		try {
			return typedQuery.getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		}
	}

	/**
	 * Return all role names which exist in kernel_roles. 
	 * 
	 * @return	A list of the role names.
	 */
	public List<String> getRoleNames() {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);
		Root<KernelRole> root = cQuery.from(KernelRole.class);

		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(tenantPredicate);

		cQuery.select(root.get(KernelRole_.role));
		try {
			return entityManager.createQuery(cQuery).getResultList();
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * Checks whether a role exists in the DB.
	 * 
	 * @param role	The role name.
	 * 
	 * @return	True, if the role  was found, else false.
	 */
	private boolean roleExists(final String role) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);
		Root<KernelRole> root = cQuery.from(KernelRole.class);

		cQuery.select(root.get(KernelRole_.role));
		Predicate whereCond = cb.equal(root.get(KernelRole_.role), role);
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(cb.and(whereCond, tenantPredicate));

		try {
			return entityManager.createQuery(cQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		}
	}

	/**
	 * if only the ID is available, check if the kernel role entity is active
	 * @param kernelRoleId
	 * @return
	 */
	public boolean isKernelRoleActive(final Integer kernelRoleId) {
		ValidationUtils.validateNotNull(kernelRoleId, MSG_ROLE_ID_MUST_NOT_BE_NULL);

		try {
			KernelRole role = getKernelRoleById(kernelRoleId);
			return (role == null ? false : role.isActive());
		} catch (RolePermissionLogicException e) {
			return false;
		}
	}
}