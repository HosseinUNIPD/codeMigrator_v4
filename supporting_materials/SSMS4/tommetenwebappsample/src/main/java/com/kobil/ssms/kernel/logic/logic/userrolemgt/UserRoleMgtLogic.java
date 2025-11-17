package com.kobil.ssms.kernel.logic.logic.userrolemgt;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelUser;
import com.kobil.ssms.kernel.logic.entity.KernelUserRoleMgt;
import com.kobil.ssms.kernel.logic.entity.KernelUserRoleMgt_;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.logic.userrolemgt.UserRoleMgtLogicException.UserRoleMgtErrorCode;

/**
 * This class implements the logic for the role/user management.
 * 
 * @author Roman Trenda
 *
 */
@ApplicationScoped
public class UserRoleMgtLogic implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(UserRoleMgtLogic.class);

	// is always request scoped injected
	@Inject
	transient EntityManager entityManager;

	@Inject
	private transient KernelRoleLogic kernelRoleLogic;
	
	@Inject
	private transient UserManager userManager;
	
	@Inject
	transient UserSession userSession;
	
	@Inject
	transient SsmsAudit ssmsAudit;
	
	/**
	 * Give access authorization for user to a role. 
	 * 
	 * @param userId	The internal userId.
	 * @param roleId	The role id.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.ROLE_DOES_NOT_EXIST				if the role does not exist
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_ROLE				if verifying the role failed because of a database error
	 * 			UserRoleMgtErrorCode.USERID_INVALID						if user ID is null or empty
	 * 			UserRoleMgtErrorCode.USER_DOES_NOT_EXIST				if the user does not exist
	 * 			UserRoleMgtErrorCode.USER_ALREADY_HAS_NO_ACCESS_AUTH	if user already has no access authorization to any role
	 */
	@Transactional
	public void userRoleAccessAuthorization(final String userId, final int roleId) throws UserRoleMgtLogicException {
		userRoleAccessAuthorization(userId, new ArrayList<Integer>(Arrays.asList(roleId)));
	}


	/**
	 * Give access authorization for user to roles. 
	 * 
	 * @param userId	The internal userId.
	 * @param roleIds	The role ids.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.ROLE_DOES_NOT_EXIST				if the role does not exist
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_ROLE				if verifying the role failed because of a database error
	 * 			UserRoleMgtErrorCode.USERID_INVALID						if user ID is null or empty
	 * 			UserRoleMgtErrorCode.USER_DOES_NOT_EXIST				if the user does not exist
	 * 			UserRoleMgtErrorCode.USER_ALREADY_HAS_NO_ACCESS_AUTH	if user already has no access authorization to any role
	 */
	@Transactional
	public void userRoleAccessAuthorization(final String userId, List<Integer> roleIds)
			throws UserRoleMgtLogicException {
		if (userId == null || userId.trim().isEmpty()) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USERID_INVALID,
					"UserId must not be null or empty.");
		}
		if (!userManager.userExists(userId)) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USER_DOES_NOT_EXIST, "The userId [" + userId
					+ "] does not exist.");
		}

		List<KernelUserRoleMgt> kernelUserRoleMgts = getUserRoles(null, userId);

		if ((roleIds == null || roleIds.isEmpty()) && (kernelUserRoleMgts == null || kernelUserRoleMgts.isEmpty())) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USER_ALREADY_HAS_NO_ACCESS_AUTH, "The user [userId: "
					+ userId + "] already has no access authorization to any role.");
		}

		List<Integer> existingUserRoles = new ArrayList<Integer>();

		// for audit only
		List<String> auditRoleNames = new ArrayList<String>();
		StringBuilder kernelRoleNames = new StringBuilder();

		for (KernelUserRoleMgt kernelUserRoleMgt : kernelUserRoleMgts) {
			if (roleIds != null && roleIds.contains(kernelUserRoleMgt.getRoleId())) {
				existingUserRoles.add(kernelUserRoleMgt.getRoleId());
			} else {
				entityManager.remove(kernelUserRoleMgt);
				// prepare auditing
				auditRoleNames.add(kernelUserRoleMgt.getKernelRole().getRole());
			}
		}
		if (auditRoleNames.isEmpty() == false) {
			// do audit of removed roles
			Iterator<String> iterAuditRoles = auditRoleNames.iterator();
			while (iterAuditRoles.hasNext()) {
				kernelRoleNames.append(iterAuditRoles.next());
				if (iterAuditRoles.hasNext()) {
					kernelRoleNames.append(", ");
				}
			}

			ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSERROLE.getKey(), KernelAuditingAction.SSMSUNASSIGN.getKey(),
					KernelModuleControl.ID, userId, kernelRoleNames.toString());

			auditRoleNames.clear();
		}

		if (roleIds != null) {

			// for audit:
			for (Integer roleId : roleIds) {

				if (existingUserRoles.contains(roleId)) {
					continue;
				}

				KernelRole kernelRole = null;
				try {
					kernelRole = kernelRoleLogic.getKernelRoleById(roleId);

					if (kernelRole == null) {
						throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.ROLE_DOES_NOT_EXIST,
								"Role not found. roleId=" + roleId);
					}

					if (kernelRole.isAccessToAllUsers()) {
						logger.warn("The role ID [" + roleId + "] is accessible for all users.");
						continue;
					}
				} catch (RolePermissionLogicException e) {
					throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.FAILED_GETTING_ROLE,
							"Could not get role. roleId=" + roleId, e);
				}

				// Add user role access authorization
				KernelUserRoleMgt kernelRoleUserMgt = new KernelUserRoleMgt();
				kernelRoleUserMgt.setRoleId(roleId);
				kernelRoleUserMgt.setUid(userId);
				kernelRoleUserMgt.setKernelRole(kernelRole);

				entityManager.persist(kernelRoleUserMgt);
				auditRoleNames.add(kernelRole.getRole()); // for audit
			}
			// prepare auditing
			kernelRoleNames = new StringBuilder();
			Iterator<String> iterAuditRoles = auditRoleNames.iterator();
			while (iterAuditRoles.hasNext()) {
				kernelRoleNames.append(iterAuditRoles.next());
				if (iterAuditRoles.hasNext()) {
					kernelRoleNames.append(", ");
				}
			}

			ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSERROLE.getKey(), KernelAuditingAction.SSMSASSIGN.getKey(),
					KernelModuleControl.ID, userId, kernelRoleNames.toString());
		}
	}

	/**
	 * Checks if a role is assigned to a user. 
	 * 
	 * @param roleId	The role id
	 * @param userId	The internal user id
	 * 
	 * @return	True, if the role is assigned to the user, else false.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.ROLEID_INVALID				if role ID is null
	 * 			UserRoleMgtErrorCode.USERID_INVALID				if the given userId is null or empty
	 * 			UserRoleMgtErrorCode.USER_DOES_NOT_EXIST		if the given user does not exist
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES	if there was a database error when retrieving the entries
	 */
	public boolean isUserAccessibleViaRole(final Integer roleId, final String userId) throws UserRoleMgtLogicException {
		if (roleId == null) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.ROLEID_INVALID, "Role ID must not be null.");
		}
		
		if (userId == null || userId.trim().isEmpty()) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USERID_INVALID,
					"userId must not be null or empty.");
		}
		
		if (!userManager.userExists(userId)) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USER_DOES_NOT_EXIST, "The userId [" + userId
					+ "] does not exist.");
		}

		List<KernelUserRoleMgt> result = getUserRoles(roleId, userId);
		
		if (result == null || result.isEmpty()) {
			// check if role is accessible to all users
			KernelRole kernelRole;
			try {
				kernelRole = kernelRoleLogic.getKernelRoleById(roleId);
			} catch (RolePermissionLogicException e) {
				// we ignore any exceptions. if getting the role fails, we treat it as not assigned
				return false;
			} 
			
			if (kernelRole == null) {
				return false;
			}
			
			if (!kernelRole.isAccessToAllUsers()) {
				return false;				
			}
		}
		
		return true;
	}
	
	/**
	 * Checks if a role is assigned to a user. 
	 * 
	 * @param roleId	
	 * 			The role id.
	 * @param userLoginId	
	 * 			The user login id.
	 * 
	 * @return True, if the role is assigned to the user, else false.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.ROLEID_INVALID					if role ID is null.
	 * 			UserRoleMgtErrorCode.USERID_INVALID					if user ID is null or empty.
	 *          UserRoleMgtErrorCode.USER_DOES_NOT_EXIST			if the user does not exist.
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES		if there was a database error when retrieving the entries.
	 * 			UserRoleMgtErrorCode.GENERAL_ERROR					if an internal error occur.
	 */
	public boolean isUserLoginIdAccessibleViaRole(final Integer roleId, final String userLoginId)
			throws UserRoleMgtLogicException {

		if (roleId == null) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.ROLEID_INVALID, "Role ID must not be null.");
		}

		if (userLoginId == null || userLoginId.trim().isEmpty()) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USERID_INVALID,
					"userId must not be null or empty.");
		}

		KernelUser user = null;
		try {
			user = userManager.getUserByLoginId(userLoginId);
		} catch (KernelUserException e) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.GENERAL_ERROR, "Failed to receive user [userId="
					+ userLoginId + "] from database.", e);
		}

		if (user == null) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.USER_DOES_NOT_EXIST,
					"Failed to receive user [userId=" + userLoginId + "] from database.");
		}

		return isUserAccessibleViaRole(roleId, user.getUid());

	}
	

	/**
	 * Gets the database entries for the given user/role filter.
	 * 
	 * @param roleId	The role id. If null, this filter is not used.
	 * @param userId	The user id. If null, this filter is not used.
	 * 
	 * @return	A list of {@link KernelUserRoleMgt}
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES		if there was a database error when retreiving the entries
	 */
	private List<KernelUserRoleMgt> getUserRoles(final Integer roleId, final String userId) throws UserRoleMgtLogicException {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelUserRoleMgt> cQuery = cb.createQuery(KernelUserRoleMgt.class);
		Root<KernelUserRoleMgt> root = cQuery.from(KernelUserRoleMgt.class);

		cQuery.select(root);

		Predicate predicate = null;

		// set the filter
		if (roleId != null) {
			predicate = cb.equal(root.get(KernelUserRoleMgt_.roleId), roleId);
		}
		
		if (userId != null) {
			Predicate userPredicate = cb.equal(root.get(KernelUserRoleMgt_.uid), userId);
			if (predicate == null) {
				predicate = userPredicate;
			} else {
				predicate = cb.and(predicate, userPredicate);
			}
		}

		// set the where clause only if we have some filters set
		if (predicate != null) {
			cQuery.where(predicate);
		}
			
		List<KernelUserRoleMgt> result = null;
		try {
			result = entityManager.createQuery(cQuery).getResultList();
		} catch (PersistenceException e) {
			throw new UserRoleMgtLogicException(UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES, "Database error when retriving result for role ID [" + roleId + "] and userId [" + userId + "].", e);
		}
		
		return result;
	}
	
	/**
	 * Gets the authorized roleIds for given user.
	 * 
	 * @param userId	The user id
	 * 
	 * @return	A list of role ids.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES		if there was a database error when retrieving the entries
	 */
	public List<Integer> getAuthorizedRoleIds(final String userId) throws UserRoleMgtLogicException {
		// get all assigned roles from kernel_user_role_mgt
		List<KernelUserRoleMgt> result = getUserRoles(null, userId);
		
		// create list with all role ids which are assigned to the given userId
		List<Integer> roles = new ArrayList<Integer>();
		
		if (result != null) {
			for (KernelUserRoleMgt kernelUserRoleMgt : result) {
				roles.add(kernelUserRoleMgt.getRoleId());
			}
		}
		
		return roles;
	}
	
	/**
	 * Gets the all authorized roleIds for given user.
	 * 
	 * @param userId	The user id
	 * 
	 * @return	A list of role ids.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES		if there was a database error when retrieving the entries
	 */
	public List<Integer> getAllAuthorizedRoleIds(final String userId) throws UserRoleMgtLogicException {
		// get all assigned roles from kernel_user_role_mgt
		List<KernelUserRoleMgt> result = getUserRoles(null, userId);
		
		// get all automatic assigned roles
		List<KernelRole> accessToAllUsersRoles = kernelRoleLogic.getAccessToAllUsersKernelRoles();

		// create list with all role ids which are assigned to the given userId
		List<Integer> roles = new ArrayList<Integer>();
		
		if (result != null) {
			for (KernelUserRoleMgt kernelUserRoleMgt : result) {
				roles.add(kernelUserRoleMgt.getRoleId());
			}
		}
		
		if (accessToAllUsersRoles != null) {
			for (KernelRole kernelRole : accessToAllUsersRoles) {
				roles.add(kernelRole.getId());
			}
		}
		
		return roles;
	}

	/**
	 * Gets all user ids which are assigned to a role.
	 * 
	 * @param roleId	The role id
	 * 
	 * @return A list of user ids.
	 * 
	 * @throws UserRoleMgtLogicException
	 * 			UserRoleMgtErrorCode.FAILED_GETTING_USER_ROLES		if there was a database error when retrieving the entries
	 */
	public List<String> getAssignedUsers(final Integer roleId) throws UserRoleMgtLogicException {
		List<KernelUserRoleMgt> result = getUserRoles(roleId, null);

		List<String> userIds = new ArrayList<String>();
		
		if (result != null) {
			for (KernelUserRoleMgt kernelUserRoleMgt : result) {
				userIds.add(kernelUserRoleMgt.getUid());
			}
		}
		
		return userIds;
	}
}
