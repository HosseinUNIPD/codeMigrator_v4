package com.kobil.ssms.kernel.logic.logic.user;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.*;
import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAuditUtils;
import com.kobil.ssms.kernel.logic.logic.event.Deleted;
import com.kobil.ssms.kernel.logic.logic.event.SsmsUser;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.logic.filter.FilterStringExpression;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.query.SsmsQueryResultList;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.user.KernelUserException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.logic.userrolemgt.UserRoleMgtLogicException;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.logic.util.HibernateUtils;
import com.kobil.ssms.kernel.logic.logic.util.ObjectUtils;
import com.kobil.ssms.kernel.logic.logic.util.RandomUtils;
import com.kobil.ssms.kernel.logic.logic.util.SsmsLogicUtils;
import com.kobil.ssms.kernel.logic.logic.veto.VetoActionElement;
import com.kobil.ssms.kernel.logic.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.logic.veto.VetoState;
import com.kobil.ssms.kernel.logic.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;
import com.kobil.utils.ValidationUtils;

/**
 * Class contains functions to modify a kernel user.
 * 
 * Deletion:
 * Before a deletion is executed, all instances of UserDeletionVeto that are
 * found via injection are asked if the deletion is permitted or prohibited (veto).
 * In case at least one veto is received, the deletion is not executed.
 * In any case the results of all asked instances are collected and returned back
 * for further evaluation.
 * 
 * @author Christian Valentin / Roman Trenda
 *
 */
@ApplicationScoped
public class UserManager implements Serializable {

	private static final Logger logger = LogManager.getLogger(UserManager.class);

	private static final long serialVersionUID = 7795511084092709288L;
	
	public static final String HIBERNATE_BATCH_SIZE = "hibernate.jdbc.batch_size";
	
	private static final String DELETE_QUERY = "DELETE FROM ";
	private static final String DELETE_USER_QUERY = "kernel_user WHERE userloginid = :userloginid and ks_tid = :ksTid";
	private static final String ANONYMOUS_USERID_PREFIX = "ANONY_";

	@Inject
	@Any
	Instance<UserDeletionVeto> userDeletionVetos;

	@Inject
	@Any
	Instance<UserRenameCallback> userRenameCallbacks;
	
	@Inject
	EntityManager entityManager;
	
	@Inject
	UserSession userSession;
	
	@Inject
	UserRoleMgtLogic userRoleMgtLogic;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	SsmsAudit ssmsAudit;
	
	@Inject
	LocalConfigProvider localConfigProvider;
	
	@Inject @Deleted
	Event<SsmsUser> deletedUserEvent;

	@Inject
	TenantContext tenantCtx;
	
	@Inject
	KernelTenantLogic kernelTenantLogic;

	/**
	 * validate user ID.
	 * 
	 * @param userId
	 * @throws KernelUserException
	 */
	private void validateUserId(String userId) throws KernelUserException {
		
		if (userId == null) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, "userId null");
		}
		
		userId = userId.trim();
		if (userId.isEmpty()) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, "userId empty");
		}
	}
	
	/**	
	 *
	 * validate user login ID.
	 * 
	 * @param userIdText KernelUserException
	 */
	public static void validateUserLoginId(String userLoginId, String userIdText) throws KernelUserException {
		
		if (userLoginId == null) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, userIdText + " null");
		}
		
		userLoginId = userLoginId.trim();
		if (userLoginId.isEmpty()) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, userIdText + " empty");
		}

		if (userLoginId.length() > 64) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, userIdText + " exceeds maximum limit of 64 characters");
		}

		for (char c : userLoginId.toCharArray()) {
			if (Character.isISOControl(c)) {
				throw new KernelUserException(ErrorCode.USERID_INVALID, userIdText + " contains illegal characters");
			}
		}
	}
	
	/**
	 * Returns {@link KernelUser} Object for given userId from Database, if it is exist.
	 *   
	 * @param userId
	 * @return KernelUser Object
	 * @throws KernelUserException
	 */
	public KernelUser getUser(String userId) throws KernelUserException {
		validateUserId(userId);
		return entityManager.find(KernelUser.class, userId);
	}
	
	/**
	 * 
	 * @param userLoginId
	 * @return
	 * @throws KernelUserException
	 */
	public KernelUser getUserByLoginId(String userLoginId) throws KernelUserException {
		
		if (StringUtils.isBlank(userLoginId)) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, "UserId must not be null or empty.");
		}
		
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
		Root<KernelUser> root = cQuery.from(KernelUser.class);
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(cb.and(cb.equal(root.get(KernelUserBase_.userLoginId), userLoginId), tenantPredicate));
		try {
			return entityManager.createQuery(cQuery)
					 			.setHint(HibernateUtils.CACHEABLE, true)
					 			.setHint(HibernateUtils.CACHE_REGION, KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID)
					 			.getSingleResult();
		} catch (NoResultException | EntityNotFoundException e) {
			return null;
		}
	}

	
	public boolean removeUserByLoginId(String userLoginId) throws KernelUserException {
		return removeUserByLoginId(userLoginId, true);
	}

	/**
	 * This method tries to delete the user identified by the given userLoginId.
	 *
	 * @return		true, if the user was deleted
	 * 				false, if the user does not exist
	 *
	 * @throws KernelUserException
	 *         GENERAL_ERROR				if an unexpected error occurs
	 *         USERID_INVALID				if the userLoginId is invalid
	 *         DELETING_USER_FAILED			if the deletion user failed
	 *         USER_DELETION_PROHIBITED		if the user deletion was prohibited
	 *
	 */
	public boolean removeUserByLoginId(String userLoginId, boolean isFireUserDeletedEvent) throws KernelUserException {

		try {
			KernelUser user = getUserByLoginId(userLoginId);
			if (user == null) {
				return false;
			}

			List<VetoRequirement<VetoState>> vetos = deleteUser(user.getUid(), isFireUserDeletedEvent);

			for (VetoRequirement<VetoState> veto : vetos) {
				if (veto.getType().equals(VetoState.PROHIBITED)) {
					throw new KernelUserException(ErrorCode.USER_DELETION_PROHIBITED,
							"Error, cannot remove user with userId=" + userLoginId + ". Deletion is prohibited. " + veto.getMessage());
				}
			}

			return true;

		} catch (KernelUserException e) {

			if (e.getErrorCode() == KernelUserException.ErrorCode.USER_NOT_FOUND) {
				return false;
			}

			throw e;
		}
	}
	
	public List<VetoRequirement<VetoState>> deleteUser(String userId) throws KernelUserException {
		return deleteUser(userId, true);
	}
	
	/**
	 * This method tries to delete the user identified by the given userId.
	 * Note that this method can not be used directly in SOAP since you must retrieve the userId from the db first.
	 *
	 * Also note that if the method returns without throwing an exception does not indicate that the user was deleted.
	 * In case the deletion of the user is prohibited the return value of this method will indicate this.
	 * There is no exception in case the deletion is prohibited.
	 *
	 * If you only have the userLoginId you might want to use {@link #removeUserByLoginId(String)}
	 *
	 * @param userId 					String, identifies the user requested for deletion.
	 * @return 							List<DeletionRequirement>, contains a list of {@link VetoRequirement} objects, for each
	 *         							instance asked for deletion exists one entry in the result list.
	 *
	 * @throws KernelUserException, 	thrown if the @param userID is null or 
	 *         							if the user referenced by @param userID cannot be found in the data base.
	 *         
	 *         GENERAL_ERROR			if the userId is null
	 *         USER_NOT_FOUND			if the user does not exist
	 *         DELETING_USER_FAILED		if the deletion user failed
	 *
	 */
	public List<VetoRequirement<VetoState>> deleteUser(String userId, boolean isFireUserDeletedEvent) throws KernelUserException {
		
		if(userId == null) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, "UserId for deletion must not be null");
		}
		
		LinkedHashSet<String> userIds = new LinkedHashSet<>();
		
		userIds.add(userId);
		
		List<UserDeletionResult> userDeletionResults = deleteUsers(userIds, isFireUserDeletedEvent);
		
		if(userDeletionResults == null || userDeletionResults.isEmpty()) {
			throw new KernelUserException(ErrorCode.DELETING_USER_FAILED, "Cannot delete user [userId: " + userId +"]");
		}
		
		if(userDeletionResults.get(0).getUserDeletionException() != null) {
			throw userDeletionResults.get(0).getUserDeletionException();
		}
		
		return userDeletionResults.get(0).getDeletionComments();
	}
	
	/**
	 * deletes given (unique) set of users. 
	 * 
	 * As deletion involves querying all modules via DeletionVetoPattern, deletion is done one by one. Please
	 * make sure that provided set does not grow unlimitedly (also to not exceed available memory). 
	 * 
	 * @param userIds set of userIds (internal) to be deleted
	 * @return list of deletion results for given userIds. Returns immutable empty list, if nothing is to be deleted.
	 */
	public List<UserDeletionResult> deleteUsers(Set<String> userIds) {
		return deleteUsers(userIds, true);
	}
	
	/**
	 * deletes given (unique) set of users. 
	 * 
	 * As deletion involves querying all modules via DeletionVetoPattern, deletion is done one by one. Please
	 * make sure that provided set does not grow unlimitedly (also to not exceed available memory). 
	 * 
	 * @param userIds set of userIds (internal) to be deleted
	 * @param isFireUserDeletedEvent boolean indicates whether to synchronize this request to ABS or not.
	 * @return list of deletion results for given userIds. Returns immutable empty list, if nothing is to be deleted.
	 */
	public List<UserDeletionResult> deleteUsers(Set<String> userIds, boolean isFireUserDeletedEvent) {
	
		if(userIds == null || userIds.isEmpty()) {
			return Collections.emptyList();
		}
		
		List<UserDeletionResult> userDeletionResults = new ArrayList<>(userIds.size());
		
		List<KernelUser> kernelUsersToDelete = new ArrayList<>(userIds.size());
		
		UserDeletionResult userDeletionResult = null;
		
		Iterator<UserDeletionVeto> userDeletionVetoIterator = null;
		
		int itr = 0;
		
		int hibernateBatchSize = determineBatchSetting();
		
		try {
			
			for(String userId : userIds) {
				
				if (userId == null) {
					continue;
				}
				
				userDeletionResult = new UserDeletionResult(userId);
				userDeletionResults.add(userDeletionResult);
				
				if(entityManager.getTransaction() != null && !entityManager.getTransaction().isActive()) {
					entityManager.getTransaction().begin();
				}
		
				boolean userDeletionProhibited = false;
				List<VetoRequirement<VetoState>> deletionComments = new ArrayList<VetoRequirement<VetoState>>();
		
				assert userDeletionVetos != null;
				userDeletionVetoIterator = userDeletionVetos.iterator();
		
				while (userDeletionVetoIterator.hasNext()) {
		
					UserDeletionVeto userDeletionVetoInstance = userDeletionVetoIterator.next();
		
					VetoRequirement<VetoState> delReq = userDeletionVetoInstance.askForDeletion(userId);
					if (delReq.getType().equals(VetoState.PROHIBITED)) {
						userDeletionProhibited = true;
					}
					deletionComments.add(delReq);
				}
				
				userDeletionResult.setDeletionComments(deletionComments);
		
				if (userDeletionProhibited == false) {
					
					KernelUser userToDelete = entityManager.find(KernelUser.class, userId);
					
					if (userToDelete == null) {
						
						KernelUserException userDeletionException = new KernelUserException(ErrorCode.USER_NOT_FOUND,
								"User scheduled for deletion not found in database: " + userId);
						
						userDeletionResult.setUserDeletionException(userDeletionException);
						
						continue;
					}
	
					entityManager.remove(userToDelete);

					ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSER.getKey(), KernelAuditingAction.SSMSREMOVE.getKey(),
							KernelModuleControl.ID, userToDelete.getUserLoginId(), userToDelete.getUserLoginId());
	
					userDeletionVetoIterator = userDeletionVetos.iterator();
					while (userDeletionVetoIterator.hasNext()) {
						UserDeletionVeto userDeletionVetoInstance = userDeletionVetoIterator.next();
						userDeletionVetoInstance.duringDeletion(userToDelete);
					}
					
					kernelUsersToDelete.add(userToDelete);
					
					++itr;
					
					if((itr % hibernateBatchSize) == 0) {
						entityManager.flush();
						entityManager.clear();
					}	
				}
			}
			
			committingTransaction(kernelUsersToDelete, userDeletionResult, isFireUserDeletedEvent);
		
		} catch (PersistenceException e) {
			KernelUserException userDeletionException = new KernelUserException(ErrorCode.DELETING_USER_FAILED, e.getMessage(), e);
			userDeletionResult.setUserDeletionException(userDeletionException);
		} catch (KernelTenantException exception) {
			KernelUserException userException = new KernelUserException(ErrorCode.GENERAL_ERROR, exception.getMessage(), exception);
			userDeletionResult.setUserDeletionException(userException);
		} finally {
			EntityManagerHelper.rollbackActiveTransaction(entityManager);
		}
		
		return userDeletionResults;
	}

	private int determineBatchSetting() {
		Map<String, Object> emProperties = entityManager.getEntityManagerFactory().getProperties();

		return Integer.parseInt((emProperties.get(HIBERNATE_BATCH_SIZE) == null) ? "10"
				: (String) emProperties.get(HIBERNATE_BATCH_SIZE));
	}
	
	public void committingTransaction(List<KernelUser> kernelUsersToDelete, UserDeletionResult userDeletionResult, boolean isFireUserDeletedEvent) throws KernelTenantException {
		
		if(!kernelUsersToDelete.isEmpty()) {
			
			entityManager.getTransaction().commit();
			
			Iterator<UserDeletionVeto> userDeletionVetoIterator = null;
			
			for(KernelUser kernelUserToDelete : kernelUsersToDelete) {
				
				if (isFireUserDeletedEvent == true) {
					deletedUserEvent.fire(new SsmsUser(kernelTenantLogic.getTenantLoginIdByTenantId(kernelUserToDelete.getKsTid()), kernelUserToDelete.getUid(),
							kernelUserToDelete.getUserLoginId()));
				}
				
				userDeletionVetoIterator = userDeletionVetos.iterator();
				try {
					while (userDeletionVetoIterator.hasNext()) {
						UserDeletionVeto userDeletionVetoInstance = userDeletionVetoIterator.next();
						userDeletionVetoInstance.wasDeleted(kernelUserToDelete);
					}
				} catch (KernelUserException e) {
					userDeletionResult.setUserDeletionException(e);
					continue;
				}
			}
			
			kernelUsersToDelete.clear();
		}
		
	}

	public VetoActionElement<KernelUserBase, VetoState> askForDeletion(KernelUserBase user) {

		if (user == null) {
			throw new NullPointerException("User for deletion must not be null");
		}

		assert (user.getUid() != null && user.getUserLoginId() != null);

		Iterator<UserDeletionVeto> it = userDeletionVetos.iterator();

		VetoActionElement<KernelUserBase, VetoState> userDeletionComments = new VetoActionElement<>(user);

		while(it.hasNext()) {
			UserDeletionVeto userDeletionVetoInstance = it.next();
			userDeletionComments.addRequirement(userDeletionVetoInstance.askForDeletion(user.getUid()));
		}

		return userDeletionComments;
	}

	/**
	 * Adds a user.
	 * 
	 * @param userLoginId				The new user login id.
	 * 
	 * @return userId  generated unique Id of the user or null, if the user already exists
	 * @throws KernelUserException
	 * 				KernelUserException.USER_INVALID					if the user id is invalid.
	 * 				KernelUserException.ADDING_USER_FAILED				if the adding of the user failed.
	 */
	@Transactional
	public String addUser(String userLoginId) throws KernelUserException {
		return addUserWithoutDBTransaction(userLoginId);
	}

	
	public String addUserWithoutDBTransaction(String userLoginId) throws KernelUserException {
		
		validateUserLoginId(userLoginId, "userLoginId");
		
		userLoginId = userLoginId.trim();
		
		KernelUser userToAdd = null;
		try {
			// check if user exists already
			userToAdd = getUserByLoginId(userLoginId);
			if (userToAdd != null) {
				// user exists in database
				return null;
			}

			userToAdd = new KernelUser();
			userToAdd.setUid(generateUserId());
			userToAdd.setUserLoginId(userLoginId);

			entityManager.persist(userToAdd);
			entityManager.flush();
			
			// do audit
			ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSER.getKey(), KernelAuditingAction.SSMSADD.getKey(),
					KernelModuleControl.ID, userToAdd.getUserLoginId(), userToAdd.getUserLoginId());
			
			if (SsmsLogicUtils.isNoAccessToAllUsers(userSession)) {
				userRoleMgtLogic.userRoleAccessAuthorization(userToAdd.getUid(), userSession.getRole().getId());
			}

		} catch (PersistenceException e) {
			logger.error("adding user failed", e);
			throw new KernelUserException(ErrorCode.ADDING_USER_FAILED, e.getMessage());
		} catch (UserRoleMgtLogicException e) {
			logger.error("adding user role access authorization failed", e);
			throw new KernelUserException(ErrorCode.ADDING_USER_FAILED, e.getMessage());
		}
		
		return userToAdd.getUid();
	}
	
	private String generateUserId() throws KernelUserException {
		
		StringBuilder userId = new StringBuilder();
		userId.append(RandomUtils.generateRandomAlphaNumericString(6));

		while(getUser(userId.toString()) != null) {					
			userId.append(RandomUtils.generateRandomAlphaNumericString(1));
			if (userId.length() > 64) {
				throw new KernelUserException(ErrorCode.GENERAL_ERROR, "could not generate unqiue userId");
			}				
		}

		return userId.toString();
	}
	
	/**
	 * Rename a user.
	 * 
	 * @param userLoginId		The user login id. 
	 * @param newUserLoginId	The new user login id.
	 * 
	 * @return userId - String uniquely generated Id of the user 
	 * 
	 * @throws KernelUserException
	 * 				KernelUserException.USER_INVALID					if the user id is invalid.
	 * 				KernelUserException.ADDING_USER_FAILED				if the adding of the user failed.
	 */
	@Transactional
	protected void renameUser(String userLoginId, String newUserLoginId) throws KernelUserException {

		validateUserId(userLoginId);

		validateUserLoginId(newUserLoginId, "New userLoginId");

		if (!kernelSettings.isAllowToChangeUserID()) {
			throw new KernelUserException(ErrorCode.USERID_CHANGE_NOT_ALLOWED, "userId is not allowed to change.");
		}

		// check if user exists
		KernelUser user = getUserByLoginId(userLoginId);

		if (user == null) {
			throw new KernelUserException(ErrorCode.USER_NOT_FOUND, "User [userId: " + userLoginId + "] not found in database.");
		}

		if (getUserByLoginId(newUserLoginId) != null) {
			throw new KernelUserException(ErrorCode.USER_ALREADY_EXISTS, "New User [userId: " + userLoginId + "] already exists.");
		}
		// copy for audit
		KernelUser audituser = ObjectUtils.copy(user);
		user.setUserLoginId(newUserLoginId);

		entityManager.merge(user);
		
		notifyRenameCallbacks(user);
		// do audit
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSER.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, user.getUserLoginId(), SsmsAuditUtils.getAuditDetailsByComparingObj(audituser, user));
	}
	
	private void notifyRenameCallbacks(KernelUser user) {
		if (userRenameCallbacks != null) {
			for (UserRenameCallback callback: userRenameCallbacks) {
				callback.afterRenaming(user);
			}
				
		} else {
			logger.debug("No userRenameCallbacks registerd.");
		}
	}
	
	/**
	 * Retrieves list of {@link KernelUser} entities from DB without mapped entities, based on applied filters. </br>
	 * <strong>Note:</strong> {@link KernelUser} entities will NOT have any {@link OneToMany} fields pre-populated. </br>
	 * Be careful of hibernate n+1 queries issue, when you try to access {@link KernelUser}'s LAZY references
	 * 
	 * @param cFilters - combined filters to apply
	 * @return {@link RangeResponse} containing <code>resultList</code> (list of {@link KernelUser}s)
	 * @throws KernelUserException
	 */
	public List<KernelUser> getUserList(CombinedFilter cFilters) throws KernelUserException {
		return getUserList(cFilters, null, null).getValues();
	}

	/**
	 * Retrieves list of {@link KernelUser} entities from DB without mapped entities, based on applied filters. </br>
	 * <strong>Note:</strong> {@link KernelUser} entities will NOT have any {@link OneToMany} fields pre-populated. </br>
	 * Be careful of hibernate n+1 queries issue, when you try to access {@link KernelUser}'s LAZY references
	 * 
	 * @param cFilters - combined filters to apply
	 * @param rangeParams - {@link RangeParams} object, containing parameters of pagination
	 * @param sortingInfo = {@link JPASortingColumnInfo} object, containing sorting column info
	 * @return {@link RangeResponse} containing <code>resultList</code> (list of {@link KernelUser}s)
	 * @throws KernelUserException
	 */
	public RangeResponse<KernelUser> getUserList(CombinedFilter cFilters, RangeParams rangeParams, JPASortingColumnInfo sortingInfo) throws KernelUserException {
		
		ValidationUtils.validateNotNull(cFilters, "Error, filter null.");
		
		Integer limit = null;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}		
	
		try {
			RangeResponse<KernelUser> rangeResult = new RangeResponse<>();
			
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
			Root<KernelUser> root = cQuery.from(KernelUser.class);
			root.join(KernelUser_.kernelUserGroups, JoinType.LEFT).join(KernelUserGroup_.kernelGroup, JoinType.LEFT);
	
			Predicate rolePredicate = null;
			Join<KernelUser, KernelUserRoleMgt> userRolesJoin = root.join(KernelUser_.userRoles, JoinType.LEFT);
			userRolesJoin.join(KernelUserRoleMgt_.kernelRole, JoinType.LEFT);
			if(SsmsLogicUtils.isNoAccessToAllUsers(userSession)) {
				rolePredicate = cb.equal(userRolesJoin.get(KernelUserRoleMgt_.roleId), userSession.getRole().getId());
			}
	
			cQuery.distinct(true);
			
			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, root, cFilters);
			if (whereCond != null && rolePredicate != null) {
				whereCond = cb.and(rolePredicate, whereCond);
			} else if(rolePredicate != null){
				whereCond = rolePredicate;
			}
			Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
			whereCond = whereCond != null ? cb.and(whereCond, tenantPredicate) : tenantPredicate;
			cQuery.where(whereCond);

			
			Expression<?> expression = null;
			boolean ascesing = true;
			
			if(sortingInfo != null) {
				expression = JPAFilterFactory.getExpression(root, sortingInfo);
				ascesing = sortingInfo.isAscending();
			} else {				
				expression = root.get(KernelUser_.userLoginId);
			}
	
			if(ascesing) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
			
			TypedQuery<KernelUser> typedQuery = entityManager.createQuery(cQuery);
			
			if( rangeParams !=null) {
				typedQuery.setFirstResult(rangeParams.getFrom());
				typedQuery.setMaxResults(limit + 1);
			}
			
			List<KernelUser> result = typedQuery.getResultList();
			
			if( rangeParams !=null && result != null && result.size() > limit) {
				rangeResult.setMoreExist(true);
				result.remove(limit.intValue());
			}
			
			rangeResult.setValues(result);
			
			return rangeResult;
		} catch (PersistenceException e) {
			throw new KernelUserException(ErrorCode.GENERAL_ERROR, "Failed to select users.", e);
		}
	}
	
	
	/**
	 * This method returns {@link SsmsQueryResultList} object containing list of
	 * {@link KernelUser} entities with eagerly loaded
	 * kernelUser.userRoles.kernelRole.</br>
	 * Method is useful for sending data to UI, to avoid hibernate n+1 issue for
	 * getting users' roles during table render.
	 * 
	 * @param cFilters - combined filters to apply
	 * @param rangeParams - {@link RangeParams} object, containing parameters of pagination
	 * @param orderParams - {@link OrderInput} object, containing parameters of sorting
	 * 
	 * @return {@link SsmsQueryResultList} object containing list of
	 *         {@link KernelUser} entities
	 */
	public RangeResponse<KernelUser> getKernelUsersWithRoles(CombinedFilter cFilters, RangeParams rangeParams, JPASortingColumnInfo sortingInfo) throws KernelUserException {
		
		ValidationUtils.validateNotNull(cFilters, "Error, filter null.");
		
		if(rangeParams != null) { 
			rangeParams.validate();
		}
		RangeResponse<KernelUser> ssmsListQueryResult = getUserList(cFilters, rangeParams, sortingInfo);
		
		List<KernelUser> kernelUsers = ssmsListQueryResult.getValues();
		
		if(CollectionUtils.isEmpty(kernelUsers)) {
			return ssmsListQueryResult;
		}
		
		List<KernelUser> users = new ArrayList<>();
		
		List<String> ids = kernelUsers.stream().map(KernelUser::getUid).collect(Collectors.toList());
		
		final AtomicInteger counter = new AtomicInteger();

		final Collection<List<String>> idsPartitioned = ids.stream()
		    .collect(Collectors.groupingBy(it -> counter.getAndIncrement() / Constants.MAX_NUM_OF_EXPRESSIONS_IN_CLAUSE))
		    .values();
		
		for (List<String> idsBatch: idsPartitioned) {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
			Root<KernelUser> root = cQuery.from(KernelUser.class);
			root.join(KernelUser_.kernelUserGroups, JoinType.LEFT).join(KernelUserGroup_.kernelGroup, JoinType.LEFT);

			Fetch<KernelUser, KernelUserRoleMgt> userRolesFetch = root.fetch(KernelUser_.userRoles, JoinType.LEFT);
			userRolesFetch.fetch(KernelUserRoleMgt_.kernelRole, JoinType.LEFT);
			
			cQuery.where(root.get(KernelUserBase_.uid).in(idsBatch));
			
			Expression<?> expression = null;
			boolean ascesing = true;
			
			if(sortingInfo != null) {
				expression = JPAFilterFactory.getExpression(root, sortingInfo);
				ascesing = sortingInfo.isAscending();
			} else {				
				expression = root.get(KernelUser_.userLoginId);
				OrderResult order = new OrderResult("userID", ascesing);
				ssmsListQueryResult.setOrder(order);
			}
	
			if(ascesing) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
			
			cQuery.distinct(true);

			TypedQuery<KernelUser> typedQuery = entityManager.createQuery(cQuery);
			
			users.addAll(typedQuery.getResultList());
		}
		
		ssmsListQueryResult.setValues(users);
		
		return ssmsListQueryResult;
	}

	/**
	 * Get KernelUser objects from database by providing filters. Supports pagination.
	 * 
	 * @param allowedFilters
	 * 			a Map holding the allowed filters
	 * @param filter
	 * 			the filter
	 * @param rangeParams
	 * 			object with information about range with "from" and "limit" values. <br>
	 * 			from - offset of requested range. <br>
	 * 			limit - number of requested values. <br>
	 * 			(if null - pagination will not be applied) <br>
	 * @param orderInput
	 * 			object with information about sorting field name and direction. <br>
	 * 			field - field name by which the result will be sorted. <br>
	 * 					If it is not specified and rangeParams is pointed the default value is "userID" (with ascending=true). <br>
	 * 					If rangeParams and orderInput are not specified the result list will not be sorted. <br>
	 *          ascending - boolean telling to sort the records in ascending order. <br>
	 *
	 * @return {@link RangeResponse} that represent users' userLoginIds list and flag if more data available in DB
	 * 
	 * @throws KernelUserException
	 * 			if there are no allowed filters defined
	 * 			if the filter is null or empty
	 * 			if there is a syntax error in the filter
	 */
	public RangeResponse<String> getUserLoginIdsList(Map<String, JPAFilterColumnInfo> allowedFilters, String filter, RangeParams rangeParams, OrderInput orderInput)
			throws KernelUserException {

		if (allowedFilters == null) {
			throw new KernelUserException(ErrorCode.FILTER_INVALID, "There are no allowed filters defined");
		}

		if (StringUtils.isBlank(filter)) {
			throw new KernelUserException(ErrorCode.FILTER_INVALID, "Error, the filter is null or empty.");
		}

		FilterCollection<InternalSearchFilter> userFilter = FilterStringExpression.parseString(allowedFilters, filter);

		if (userFilter == null) {
			throw new KernelUserException(ErrorCode.FILTER_INVALID, "Syntax error in " + filter + ".");
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(
				LogicalOperators.OR);

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilter);

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if (orderInput != null) { 
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedFilters.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw new KernelUserException(ErrorCode.ORDER_FIELD_INVALID, "sorting field [" + orderInput.getField() + "] is not allowed");
			}
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		RangeResponse<KernelUser> kernelUsers = getKernelUsersWithRoles(cFilters, rangeParams, jpaSortingColumnInfo);

		RangeResponse<String> result = new RangeResponse<String>();
		result.setMoreExist(false);
		if (CollectionUtils.isNotEmpty(kernelUsers.getValues())) {
			List<String> values =  kernelUsers.getValues().stream().map(KernelUser::getUserLoginId).collect(Collectors.toList());
			result.setValues(values);
			if (kernelUsers.isMoreExist() != null && kernelUsers.isMoreExist()) {
				result.setMoreExist(true);
			}
		} else {
			result.setValues(Collections.<String>emptyList());
		}
		//Add Order info into response if RangeParams or OrderParams was requested
		if (rangeParams != null || orderInput != null) {
			if (kernelUsers.getOrder() != null) {
				result.setOrder(kernelUsers.getOrder());
			} else if (orderInput != null) {
				result.setOrder(new OrderResult(orderInput));
			}
		}

		return result;
	}

	@Deprecated //(getKernelUsersWithRoles should be used)
	public RangeResponse<String> getUserLoginIdsList(CombinedFilter cFilters, Integer from, Integer limit, JPASortingColumnInfo sortingInfo)
			throws KernelUserException {
		
		ValidationUtils.validateNotNull(cFilters, "Error, filter null.");
		
		if ((from == null ^ limit == null) || (from != null && from < 0) || (
				limit != null && limit < 1)) {

			throw new IllegalArgumentException(
					"'from' & 'limit' can only be [both null] or [both not null, 'limit' greater than 0, 'from' equals or greater than 0]");
		}

		try {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<String> cQuery = cb.createQuery(String.class);
			Root<KernelUser> root = cQuery.from(KernelUser.class);
			root.join(KernelUser_.kernelUserGroups, JoinType.LEFT).join(KernelUserGroup_.kernelGroup, JoinType.LEFT);

			Predicate rolePredicate = null;
			Join<KernelUser, KernelUserRoleMgt> userRolesJoin = root.join(KernelUser_.userRoles, JoinType.LEFT);
			userRolesJoin.join(KernelUserRoleMgt_.kernelRole, JoinType.LEFT);
			if (SsmsLogicUtils.isNoAccessToAllUsers(userSession)) {
				rolePredicate = cb.equal(userRolesJoin.get(KernelUserRoleMgt_.roleId), userSession.getRole().getId());
			}

			cQuery.distinct(true);
			cQuery.select(root.get(KernelUserBase_.userLoginId));

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, root, cFilters);
			if (whereCond != null && rolePredicate != null) {
				whereCond = cb.and(rolePredicate, whereCond);
			} else if (rolePredicate != null) {
				whereCond = rolePredicate;
			}
			Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

			if (whereCond != null) {
				whereCond = cb.and(whereCond, tenantPredicate);
			} else {
				whereCond = tenantPredicate;
			}
			cQuery.where(whereCond);
			
			Expression<?> expression = null;
			boolean ascesing = true;
			
			if(sortingInfo != null) {
				expression = JPAFilterFactory.getExpression(root, sortingInfo);
				ascesing = sortingInfo.isAscending();
			} 
	
			if(ascesing) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
			
			TypedQuery<String> typedQuery = entityManager.createQuery(cQuery);
			if(from != null) {
				typedQuery.setFirstResult(from);
				typedQuery.setMaxResults(limit + 1);
			}
			
			// default
			List<String> userLoginIds = typedQuery.getResultList();
			boolean moreExist = false;

			if (from != null) {
				moreExist = userLoginIds.size() > limit;
				userLoginIds = userLoginIds.subList(0, Math.min(limit, userLoginIds.size()));
			}
			
			return new RangeResponse<>(userLoginIds, moreExist);
		} catch (PersistenceException e) {
			throw new KernelUserException(ErrorCode.GENERAL_ERROR, "Failed to select users.", e);
		}
	}	
	


	public boolean userExists(final String userId) {
		return entityManager.find(KernelUser.class, userId) != null;
	}
	
	/**
	 * Deletes an anonymous user by using native query (#53883) 
	 * 
	 * @param userLoginId	The user login id of the user to be deleted.
	 * 
	 * @throws KernelUserException
	 * ErrorCode.USERID_INVALID
	 * ErrorCode.USER_NOT_FOUND
	 * ErrorCode.DELETING_USER_FAILED
	 */
	@Transactional
	public KernelUser deleteAnonymousUser(String userLoginId) throws KernelUserException {
		if (userLoginId == null) {
			throw new KernelUserException(ErrorCode.USERID_INVALID, "UserID for deletion must not be null");
		}

		if (!userLoginId.startsWith(ANONYMOUS_USERID_PREFIX)) {
			throw new KernelUserException(ErrorCode.USERID_INVALID,
					"UserID for deletion of anonymous user must start with prefix " + ANONYMOUS_USERID_PREFIX);
		}
		
		// check if user exists
		KernelUser kernelUser = getUserByLoginId(userLoginId);
		if (kernelUser == null) {
			throw new KernelUserException(ErrorCode.USER_NOT_FOUND,
					"User does not exist [ userId:" + userLoginId + "].");
		}
		
		DatabaseConfig dbConfig = localConfigProvider.getLocalConfig().getDatabase();
		DatabaseTypes dbType = DatabaseTypes.valueOf(dbConfig.getDatabaseType());

		// delete user
		StringBuilder query = new StringBuilder();
		query.append(DELETE_QUERY);
			
		if (dbType == DatabaseTypes.ORACLE) {

			String userName = dbConfig.getSvcUserName();
			assert (userName != null);

			if (!userName.equalsIgnoreCase(dbConfig.getAdminName())) {
				query.append(dbConfig.getAdminName());
				query.append('.');
			}
		}
		
		query.append(DELETE_USER_QUERY);

		try {
			entityManager.createNativeQuery(query.toString())
					.setParameter("userloginid", userLoginId)
					.setParameter("ksTid", tenantCtx.getKsTenantId())
					.executeUpdate();
		} catch (RuntimeException e) {
			logger.warn("Could not delete anonymous User [userId: " + userLoginId + "]", e);

			throw new KernelUserException(ErrorCode.DELETING_USER_FAILED, e.getMessage(), e);
		}
		
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSUSER.getKey(), KernelAuditingAction.SSMSREMOVE.getKey(),
				KernelModuleControl.ID, kernelUser.getUserLoginId(), kernelUser.getUserLoginId());
		
		
		// preparing veto
		Iterator<UserDeletionVeto> userDeletionVetoIterator = null;

		userDeletionVetoIterator = userDeletionVetos.iterator();
		while (userDeletionVetoIterator.hasNext()) {
			UserDeletionVeto userDeletionVetoInstance = userDeletionVetoIterator.next();
			userDeletionVetoInstance.duringDeletion(kernelUser);
		}
		
		return kernelUser;
	}

}
