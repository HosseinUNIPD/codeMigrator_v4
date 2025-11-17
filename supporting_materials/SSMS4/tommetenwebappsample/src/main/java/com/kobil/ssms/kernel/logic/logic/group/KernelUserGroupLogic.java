package com.kobil.ssms.kernel.logic.logic.group;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelGroup;
import com.kobil.ssms.kernel.logic.entity.KernelUser;
import com.kobil.ssms.kernel.logic.entity.KernelUserGroup;
import com.kobil.ssms.kernel.logic.entity.KernelUserGroupPK;
import com.kobil.ssms.kernel.logic.entity.KernelUserGroupPK_;
import com.kobil.ssms.kernel.logic.entity.KernelUserGroup_;
import com.kobil.ssms.kernel.logic.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.logic.user.UserManager;

/**
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class KernelUserGroupLogic {
	private static final Logger logger = LogManager.getLogger(KernelUserGroupLogic.class);
	
	private static final String UPDATE_QUERY = "UPDATE ";
	private static final String UPDATE_USER_GROUP_QUERY = "kernel_usergroup SET groupid = :groupid WHERE ks_uid = :uid";

	@Inject
	EntityManager em;
	
	@Inject
	KernelGroupLogic kernelGroupLogic;
	
	@Inject
	UserManager userManager;
	
	@Inject
	transient SsmsAudit ssmsAudit;
	
	@Inject
	transient LocalConfigProvider localConfigProvider;
	
	public boolean isGroupAssignedToUser(int groupID) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Integer> cQuery = cb.createQuery(Integer.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);
		cQuery.select(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.groupId));
		cQuery.where(cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.groupId), groupID));

		try {
			return (em.createQuery(cQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null);
		} catch (NoResultException e) {
			return false;
		}

	}

	private boolean isGroupAlreadyAssignedToUser(String userID) {

		assert (userID != null && !userID.isEmpty()) : "UserID must not be null or empty.";

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);
		cQuery.select(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid));
		cQuery.where(cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid), userID));

		try {
			return (em.createQuery(cQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null);
		} catch (NoResultException e) {
			return false;
		}

	}
	
	private void assignGroupToUserInternal(String userID, int groupID) throws LogicLayerException {
		if (isGroupAlreadyAssignedToUser(userID)) {
			throw new LogicLayerException(KernelErrorCodes.USER_ALREADY_ASSIGNED_TO_GROUP, "User [" + userID
					+ "] is already assigned to Group(s).");
		}

		KernelUserGroupPK pk = new KernelUserGroupPK();
		pk.setUid(userID);
		pk.setGroupId(groupID);
		KernelUserGroup userGroup = new KernelUserGroup(pk);
		
		em.persist(userGroup);
		
		//do audit
		try {
			KernelUser kuser = userManager.getUser(userID);
			KernelGroup kgroup = kernelGroupLogic.getGroup(groupID);
			if (kuser != null && kgroup != null) {
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSERGROUP.getKey(),
						KernelAuditingAction.SSMSASSIGN.getKey(), KernelModuleControl.ID, kgroup.getGroupName(),
						"Assigned user: " + kuser.getUserLoginId());
			}
		} catch (Exception e1) {
			logger.error("Failed to create audit for assigning a group to user [userId: " + userID + "].", e1);
		}
	}
	
	@Transactional
	public void assignGroupToUser(String userID, int groupID) throws LogicLayerException {

		try {
			if(userManager.getUser(userID) == null) {
				throw new LogicLayerException(KernelErrorCodes.USER_NOT_FOUND, "User [userId: " + userID
						+ "] is not found in database.");
			}
		} catch (KernelUserException e) {
			throw new LogicLayerException(KernelErrorCodes.USERID_INVALID, "UserId must not be null or empty.");
		}
		
		KernelGroup group = kernelGroupLogic.getGroup(groupID);
		
		if(group == null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NOT_FOUND, "GroupID[" + groupID
					+ "] does not exist in database.");
		}
		
		assignGroupToUserInternal(userID, groupID);
		
	}

	/**
	 * Assigns a user to a group.
	 * !!! Does not do any checks or auditing, this method is meant to be used by mass group import, which verified all
	 * data already and writes a summary to auditing at the end by itself !!! 
	 * 
	 * @param userId
	 * @param groupId
	 * @throws LogicLayerException
	 */
	public void assignGroupToUserNoCheckNoAudit(String userId, int groupId) throws LogicLayerException {
		KernelUserGroupPK pk = new KernelUserGroupPK();
		pk.setUid(userId);
		pk.setGroupId(groupId);
		KernelUserGroup userGroup = new KernelUserGroup(pk);

		em.persist(userGroup);
	}

	/**
	 * Unassigns a user from a group.
	 * !!! Does not do any checks or auditing, this method is meant to be used by mass group import, which verified all
	 * data already and writes a summary to auditing at the end by itself !!!
	 *  
	 * @param userId
	 * @throws LogicLayerException
	 */
	public void unassignGroupFromUserNoCheckNoAudit(String userId) throws LogicLayerException {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelUserGroup> cQuery = cb.createQuery(KernelUserGroup.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);

		cQuery.where(cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid), userId));

		List<KernelUserGroup> userGroups = em.createQuery(cQuery).getResultList();

		if (userGroups.size() <= 0) {
			// ignore not existing assignments
			return;
		}

		for (KernelUserGroup userGroup : userGroups) {
			em.remove(userGroup);
		}
	}

	/**
	 * Changes assignment of a user to a group.
	 * !!! Does not do any checks or auditing, this method is meant to be used by mass group import, which verified all
	 * data already and writes a summary to auditing at the end by itself !!! 

	 * @param userId
	 * @param groupId
	 * @throws LogicLayerException
	 */
	public void updateGroupUserNoCheckNoAudit(String userId, int groupId) throws LogicLayerException {
		DatabaseConfig dbConfig = localConfigProvider.getLocalConfig().getDatabase();
		DatabaseTypes dbType = DatabaseTypes.valueOf(dbConfig.getDatabaseType());

		StringBuilder query = new StringBuilder();
		query.append(UPDATE_QUERY);
			
		if (dbType == DatabaseTypes.ORACLE) {

			String userName = dbConfig.getSvcUserName();
			assert (userName != null);

			if (!userName.equalsIgnoreCase(dbConfig.getAdminName())) {
				query.append(dbConfig.getAdminName());
				query.append('.');
			}
		}
		
		query.append(UPDATE_USER_GROUP_QUERY);

		try {
			em.createNativeQuery(query.toString()).setParameter("groupid", groupId).setParameter("uid", userId).executeUpdate();
		} catch (RuntimeException e) {
			logger.warn("Could not update user group assignment for userId [" + userId + "]", e);
		}
	}
	
	@Transactional
	public void assignGroupToUser(String groupName, String userLoginId) throws LogicLayerException {
		
		if (groupName == null || groupName.isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NAME_INVALID, "Group name must not be null or empty.");
		}
		
		KernelUser kernelUser = null;
		try {
			kernelUser = userManager.getUserByLoginId(userLoginId);
			if(kernelUser == null) {
				throw new LogicLayerException(KernelErrorCodes.USER_NOT_FOUND, "User [userId: " + userLoginId
						+ "] is not found in database.");
			}
		} catch (KernelUserException e) {
			throw new LogicLayerException(KernelErrorCodes.USERID_INVALID, "UserId must not be null or empty.");
		}
		
		KernelGroup group = kernelGroupLogic.getGroup(groupName);
		if (group == null) {
			throw new LogicLayerException(KernelErrorCodes.GROUP_NOT_FOUND, "Group [" + groupName
					+ "] does not exist in database.");
		}
		
		assignGroupToUserInternal(kernelUser.getUid(), group.getGroupId());
	}

	@Transactional
	public void unassignGroupFromUser(String userLoginId) throws LogicLayerException {

		KernelUser kernelUser = null;
		try {
			kernelUser = userManager.getUserByLoginId(userLoginId);
			
			if(kernelUser == null) {
				throw new LogicLayerException(KernelErrorCodes.USER_NOT_FOUND, "User [userId: " + userLoginId
						+ "] is not found in database.");
			}
		} catch (KernelUserException e) {
			throw new LogicLayerException(KernelErrorCodes.USERID_INVALID, "UserId must not be null or empty.");
		}
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelUserGroup> cQuery = cb.createQuery(KernelUserGroup.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);
		
		Predicate userPredicate = cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid), kernelUser.getUid());
		cQuery.where(userPredicate);
		
		List<KernelUserGroup> userGroups = em.createQuery(cQuery).getResultList();
		
		if (userGroups.size() <= 0) {
			throw new LogicLayerException(KernelErrorCodes.USER_ALREADY_UNASSIGNED_FROM_GROUP, "UserId [" + userLoginId
					+ "] is already unassigned from Group(s).");
		}

		for (KernelUserGroup userGroup : userGroups) {
			em.remove(userGroup);
	
			// do audit
			try {
				ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSERGROUP.getKey(), KernelAuditingAction.SSMSUNASSIGN
						.getKey(), KernelModuleControl.ID, userGroup.getKernelGroup().getGroupName(),
						"Unassigned userId: " + userLoginId);
			} catch (Exception e1) {
				logger.error("Failed to create audit for unassigning a group of user [userId: " + userLoginId + "].", e1);
			}
		}
	}

	public KernelGroup getUserGroup(String userID) throws LogicLayerException {

		if (userID == null || userID.trim().isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.USERID_INVALID, "userId must not be null or empty.");
		}

		if (userManager.userExists(userID) == false) {
			throw new LogicLayerException(KernelErrorCodes.USER_NOT_FOUND, "User [userId: " + userID
					+ "] is not found in database.");
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelGroup> cQuery = cb.createQuery(KernelGroup.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);
		root.join(KernelUserGroup_.kernelGroup, JoinType.LEFT);
		
		cQuery.select(root.get(KernelUserGroup_.kernelGroup));
		
		cQuery.distinct(true);
		
		cQuery.where(cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid), userID));

		try {
			// Note : currently User and Group has one-to-one mapping.
			return em.createQuery(cQuery).getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public KernelGroup getUserGroupByLoginId(String userLoginId) throws LogicLayerException {

		try {
			if(userManager.getUserByLoginId(userLoginId) == null) {
				throw new LogicLayerException(KernelErrorCodes.USER_NOT_FOUND, "User [userId: " + userLoginId
						+ "] is not found in database.");
			}
		} catch (KernelUserException e) {
			throw new LogicLayerException(KernelErrorCodes.USERID_INVALID, "UserId must not be null or empty.");
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelGroup> cQuery = cb.createQuery(KernelGroup.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);
		Join<KernelUserGroup, KernelUser> groupUser = root.join(KernelUserGroup_.kernelUser, JoinType.LEFT);
		
		cQuery.select(root.get(KernelUserGroup_.kernelGroup));
		
		cQuery.distinct(true);
		
		cQuery.where(cb.equal(groupUser.get(KernelUser_.userLoginId), userLoginId));

		try {
			// Note : currently User and Group has one-to-one mapping.
			return em.createQuery(cQuery).getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
}
