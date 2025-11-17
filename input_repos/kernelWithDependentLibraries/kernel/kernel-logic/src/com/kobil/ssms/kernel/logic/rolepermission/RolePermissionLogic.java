package com.kobil.ssms.kernel.logic.rolepermission;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.security.Permission;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;
import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK_;
import com.kobil.ssms.kernel.entity.KernelRolePermission_;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.AuthorizationRequirementsAnnouncer;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.SimplePermission;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.utils.ValidationUtils;

/**
 * This class implements the logic for the role and permission management.
 * 
 * @author Roman Trenda
 *
 */
@ApplicationScoped
public class RolePermissionLogic {
	private static final Logger logger = Logger.getLogger(RolePermissionLogic.class);

	public static final String HIBERNATE_BATCH_SIZE = "hibernate.jdbc.batch_size";
	private static final String S_ASM_ADVANCED_SETTINGS = "ASM_ADVANCED_SETTINGS_VIEW";
	private static final String S_PAM_ADVANCED_SETTINGS = "PAM_ADVANCED_SETTINGS_VIEW";
	private static final String S_SECOVID_ADVANCED_SETTINGS = "SECOVID_ADVANCED_SETTINGS_VIEW";
	private static final String S_SOM_ADVANCED_SETTINGS = "SOM_ADVANCED_SETTINGS_VIEW";

	static final String LIST_OF_KERNEL_ROLE_PERMISSION_MUST_NOT_BE_NULL = "List of KernelRolePermission must not be null.";

	@Inject
	protected transient KernelCommunicationInterface kernelCommunication;

	// is always request scoped injected
	@Inject
	transient EntityManager entityManager;

	@Inject
	RolePermissionAssignment rolePermissionAssignment;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	@Any
	Instance<AuthorizationRequirementsAnnouncer> authorizationRequirementsAnnouncer;

	@Inject
	transient SsmsAudit ssmsAudit;

	@Inject
	TenantContext tenantCtx;

	private int getHibernateBatchSize() {
		Map<String, Object> emProperties = entityManager.getEntityManagerFactory().getProperties();

		return emProperties.get(HIBERNATE_BATCH_SIZE) == null ? 10 : Integer.parseInt((String) emProperties.get(HIBERNATE_BATCH_SIZE));
	}

	/**
	 * get currently cached role permission assignments
	 * @param roleID
	 * @return
	 */
	public List<Permission> getAssignedPermissionsOfRole(final Integer roleID) {
		return rolePermissionAssignment.getAssignedPermissionsOfRole(roleID);
	}

	/**
	 * get a specific KernelRolePermission by roleid and permission (PK)
	 * @param roleId - integer - id of role
	 * @param permission - String - permission name
	 * @return - the entity found or null
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.MISSING_PARAMETER - if permission name is not given
	 * @throws IllegalArgumentException - if role ID is not given
	 */
	public KernelRolePermission getKernelRolePermission(final Integer roleId, final String permission)
			throws RolePermissionLogicException {
		ValidationUtils.validateNotNull(roleId, "RoleID must not be null.");
		if (ValidationUtils.checkNullOrEmpty(permission)) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.MISSING_PARAMETER,
					"Permission must not be null or empty.");
		}
		return entityManager.find(KernelRolePermission.class, new KernelRolePermissionPK(roleId, permission));
	}

	/**
	 * Gets all role permissions.
	 * 
	 * @return A list of {@link KernelRolePermission}.
	 */
	public List<KernelRolePermission> getKernelRolePermissions() {
		return getKernelRolePermissions(null);
	}

	/**
	 * Gets role permissions for given roles.
	 * if rolesIds is null or empty method return permissions for all roles
	 *
	 * @param rolesIds Collection of roles ids
	 *
	 * @return A list of {@link KernelRolePermission}.
	 */
	public List<KernelRolePermission> getKernelRolePermissions(Collection<Integer> rolesIds) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelRolePermission> cQuery = cb.createQuery(KernelRolePermission.class);
		Root<KernelRolePermission> root = cQuery.from(KernelRolePermission.class);

		if (CollectionUtils.isNotEmpty(rolesIds)) {
			cQuery.where(root.get(KernelRolePermission_.id).get(KernelRolePermissionPK_.roleID).in(rolesIds));
		}

		cQuery.orderBy(cb.asc(root.get(KernelRolePermission_.id).get(KernelRolePermissionPK_.roleID)),
				cb.asc(root.get(KernelRolePermission_.id).get(KernelRolePermissionPK_.permission)));
		return entityManager.createQuery(cQuery).getResultList();
	}


	/**
	 * Gets all set permissions for given roles if they are active.
	 * if rolesIds is null method return all permissions for all active roles.
	 *
	 * @param rolesId - collection of roles ids
	 * @return	A map of active roles and its permission sets.
	 */
	public Map<Integer, Set<Permission>> getAssignedKernelRolePermissionsMap(Collection<Integer> rolesId) {

		Map<Integer, Set<Permission>> roleMap = new HashMap<>();
		List<KernelRolePermission> rolePermissions = getKernelRolePermissions(rolesId);

		if (CollectionUtils.isNotEmpty(rolesId)) {
			rolesId.forEach(id -> roleMap.put(id, new HashSet<>()));
		}

		if (CollectionUtils.isEmpty(rolePermissions)) {
			return roleMap;
		}

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesWithoutFilteredByTenantId();

		for (KernelRolePermission rolePermission : rolePermissions) {
			KernelRole role = null;
			for (KernelRole kernelRole : kernelRoles) {
				if (kernelRole.getId() == rolePermission.getId().getRoleID()) {
					role = kernelRole;
					break;
				}
			}

			if (role == null || role.isActive() == false) {
				logger.debug("Role for id " + rolePermission.getId().getRoleID()
						+ " not found or is not active. So ignore it.");
				continue;
			}
			roleMap.computeIfAbsent(role.getId(), id -> new HashSet<>())
					.add(new SimplePermission(rolePermission.getId().getPermission()));
		}

		return roleMap;
	}

	/**
	 * adds a list of new KernelRolePermission assignments. In case of Exceptions it will be rollback and nothing was add
	 * @param newKernelRolePermissionPKs - list|{@link KernelRolePermissionPK} - contains new assignments of form {Integer roleId, String permission}
	 * @throws IllegalArgumentException - if parameter is null
	 * @throws RolePermissionLogicException
	 * <br> RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED, message RolePermissionErrorCode.ROLE_PERMISSION_ALREADY_EXIST
	 * <br> RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED, message RolePermissionErrorCode.ROLE_IS_NOTACTIVE
	 * <br> RolePermissionErrorCode.GENERAL_ERROR, message RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED in case of PersistenceError
	 * @return set of roles Ids for which permissions was added. It need for triggerRolePermissionUpdate
	 */
	@Transactional
	public Set<Integer> addRolePermissions(final List<KernelRolePermissionPK> newKernelRolePermissionPKs) throws RolePermissionLogicException {
		ValidationUtils.validateNotNull(newKernelRolePermissionPKs, "List of KernelRolePermissionPK must not be null.");
		if (newKernelRolePermissionPKs.isEmpty()) {
			return null;
		}

		Map<Integer, List<KernelRolePermissionPK>> rolePermissionsMap = newKernelRolePermissionPKs.stream().collect(Collectors.groupingBy(KernelRolePermissionPK::getRoleID));

		int counter = 0;
		int hibernateBatchSize = getHibernateBatchSize();

		List<KernelRolePermissionPK> existedPermissions = getKernelRolePermissions(rolePermissionsMap.keySet()).stream().map(KernelRolePermission::getId).collect(Collectors.toList());

		try {
			for (Map.Entry<Integer, List<KernelRolePermissionPK>> rolePermissions : rolePermissionsMap.entrySet()) {
				Integer roleId = rolePermissions.getKey();
				// check whether the role is any longer active
				KernelRole role = entityManager.find(KernelRole.class, roleId);

				if (role == null || !role.isActive()) {
					logger.error(String.format("Kernel role of role id %d is not active. Not allowed to be used for a new kernel role permission assignment.", roleId));
					// throw exception and rollback
					throw new RolePermissionLogicException(RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
							RolePermissionErrorCode.ROLE_IS_NOTACTIVE.name());
				}

				StringJoiner listAddPermNames = new StringJoiner(", ");

				for (KernelRolePermissionPK permissionPK : rolePermissions.getValue()) {
					// check if the role permission assignment already exists
					if (existedPermissions.contains(permissionPK)) {
						logger.error(String.format("Kernel role permission for role id %d and permission '%s' already exists.", roleId, permissionPK.getPermission()));
						// throw exception and rollback
						throw new RolePermissionLogicException(RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
								RolePermissionErrorCode.ROLE_PERMISSION_ALREADY_EXIST.name());
					}

					entityManager.persist(new KernelRolePermission(permissionPK));

					// add to audit list for successful add
					listAddPermNames.add(permissionPK.getPermission());

					counter++;
					// For Batch Insert
					if ((counter % hibernateBatchSize) == 0) {
						entityManager.flush();
					}
				}

				ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLEPERMISSION.getKey(),
						KernelAuditingAction.SSMSADD.getKey(), KernelModuleControl.ID, role.getRole(),
						listAddPermNames.toString());
			}

			return new HashSet<>(rolePermissionsMap.keySet()); //It work around for JDK-6750650

		} catch (PersistenceException e) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR,
					RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED.name(), e);
		}
	}

	/**
	 * used to check whether a role is already contained in a list or KernelRolePermissionPK
	 * @param listToTest - List of KernelRolePermissionPK to check in 
	 * @param krpPkToTest - KernelRolePermissionPK to check to be in the given list
	 * @return false if not contained or list is empty, else true	 * 
	 */
	private boolean isKernelRolePermissionRoleIdContained(List<KernelRolePermissionPK> listToTest, KernelRolePermissionPK krpPkToTest) {
		if (!listToTest.isEmpty()) {
			for (KernelRolePermissionPK pkToTest : listToTest) {
				if (pkToTest.getRoleID() == krpPkToTest.getRoleID()) {
					return true;
				}
			}
		}
		return false;
	}
	
	
	/**
	 * Removes all specified kernel_role_permission entries from role permission table.
	 *  
	 * @param permissions		List<{@link KernelRolePermission}> which have to be deleted.
	 * 
	 * @throws RolePermissionLogicException  - GENERAL_ERROR on persistence exception
	 */
	public void removePermissions(final List<KernelRolePermission> permissions) throws RolePermissionLogicException {
		removePermissions(permissions, true);
	}

	/**
	 * Removes all specified kernel_role_permission entries from role permission table.
	 * If the list of permissions to delete is empty it simply returns.
	 * 
	 * @param permissions		List<{@link KernelRolePermission}> which have to be deleted.
	 * @param triggerDBUpdate	If true, the trigger for DB update is called, else not.
	 * 
	 * @throws IllegalArgumentException - if the parameter <i>permissions</i> is null
	 * @throws RolePermissionLogicException - GENERAL_ERROR on persistence exception
	 */
	public void removePermissions(final List<KernelRolePermission> permissions, final boolean triggerDBUpdate)
			throws RolePermissionLogicException {
		ValidationUtils.validateNotNull(permissions, LIST_OF_KERNEL_ROLE_PERMISSION_MUST_NOT_BE_NULL);
		if (permissions.isEmpty()) {
			return;
		}
		permissions.sort(Comparator.comparingInt(o -> o.getId().getRoleID()));

		int counter = 0;
		int hibernateBatchSize = getHibernateBatchSize();

		try {
			entityManager.getTransaction().begin();
			StringBuilder listRemPermNames = new StringBuilder();
			List<KernelRolePermission> rem_successful = new ArrayList<>(); // list for auditing of successful removed rolepermissions
			Iterator<KernelRolePermission> iterRemPermission = permissions.iterator();
			while(iterRemPermission.hasNext()) {
				KernelRolePermission permission = iterRemPermission.next(); 
				// permission is detached.. get it first to remove it
				KernelRolePermission rpToRemove = entityManager.find(KernelRolePermission.class, permission.getId());
				if (rpToRemove != null) {
					entityManager.remove(rpToRemove);

					// add to audit list for successful removed
					String auditerrmsg = "Failed to create audit for role permission changes for role with id "+permission.getId().getRoleID();
					if (!rem_successful.isEmpty() && !isKernelRolePermissionRoleIdContained(rem_successful, permission)) {
						// in case the removed permission belongs to another role, then the existing list of removed permissions of the role before must be audit
						// first audit the existing list and then add the new removed permission
						KernelRole roleChanged = entityManager.find(KernelRole.class,
								rem_successful.get(0).getId().getRoleID());
						if (roleChanged != null) {
							ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLEPERMISSION.getKey(),
									KernelAuditingAction.SSMSREMOVE.getKey(), KernelModuleControl.ID,
									roleChanged.getRole(), listRemPermNames.toString());
						} else {
							logger.error(auditerrmsg + ". Role is missing.");
						}
						
						listRemPermNames = new StringBuilder();
						rem_successful.clear();
					}
					rem_successful.add(permission);
					if(listRemPermNames.length() > 0) {
						listRemPermNames.append(", ");
					}
					listRemPermNames.append(permission.getId().getPermission());					
					if (!iterRemPermission.hasNext()){
						// if the list of permission to be removed does not contain any more permission to remove then do audit anyway
						KernelRole roleChanged = entityManager.find(KernelRole.class, permission.getId().getRoleID());
						if (roleChanged != null) {
							ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLEPERMISSION.getKey(),
									KernelAuditingAction.SSMSREMOVE.getKey(), KernelModuleControl.ID,
									roleChanged.getRole(), listRemPermNames.toString());
						} else {
							logger.error(auditerrmsg + ". Role is missing.");
						}
					}

					counter++;

					// For Batch Insert
					if ((counter % hibernateBatchSize) == 0) {
						entityManager.flush();
					}
				}
			}

			entityManager.getTransaction().commit();
			if (triggerDBUpdate) {
				triggerRolePermissionUpdate(null);
			}
		} catch (PersistenceException e) {
			throw new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR,
					"Could not remove permissions.", e);
		} finally {
			// not closing the entityManager enables us to use it in more than one request (like in the ArquillianTest
			// done)
			// otherwise the entity manager is closed and the arquillian test which might run several requests in one
			// test run will fail because of closed em.
			EntityManagerHelper.rollbackActiveTransaction(entityManager);
		}
	}
	
	/**
	 * used to check whether a role is already contained in a list or kernelrolepermissions
	 * @param listToTest
	 * @param krpToTest
	 * @return false if not contained or list is empty, else true
	 */
	private boolean isKernelRolePermissionRoleIdContained(List<KernelRolePermission> listToTest, KernelRolePermission krpToTest) {
		if (!listToTest.isEmpty()) {
			for (KernelRolePermission pToTest : listToTest) {
				if (pToTest.getId().getRoleID() == krpToTest.getId().getRoleID()) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Triggers the update of the role permission cache for mgt nodes which are online.
	 *
	 * @return	True, if the trigger was successful.
	 */
	public boolean triggerRolePermissionUpdate(Collection<Integer> rolesIds) {
		try {
			logger.debug("Triggering update of role permissions cache on online mgt nodes.");

			List<NodeResponse<Boolean>> responseList = kernelCommunication.triggerClusterEventToMgtNodes(KernelModuleControl.ID,
					ClusterEvent.ROLE_PERMISSION_UPDATE, rolesIds, true, false);

			String msg = KernelCommunicationLogic.getUpdatedMessage(responseList, Locale.ENGLISH);
			if (msg.length() > 0) {
				logger.debug(msg);
			}

		} catch (LogicLayerException e) {
			logger.debug("Got exception while triggering update of role permissions to mgt nodes.", e);
			return false;
		}

		logger.debug("Triggered change of role permissions.");

		return true;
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

		cQuery.select(root.get(KernelRole_.role));
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(tenantPredicate);
		try {
			return entityManager.createQuery(cQuery).getResultList();
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * Returns a list of all permission names for a specific module id or all modules, if no module id is set. 
	 * 
	 * @param moduleId	String - The module id to get the permissions for. If null, permissions of all announced modules are returned. 
	 * 
	 * @return	A list of the permission names.
	 */
	public List<String> getPermissionNames(final String moduleId) {
		List<String> permissionList = new ArrayList<String>();

		for (AuthorizationRequirementsAnnouncer ara : authorizationRequirementsAnnouncer) {
			if (moduleId != null && !moduleId.equals(ara.getModuleID())) {
				continue;
			}
			Set<Permission> permissions = ara.getDefaultPermissionsOfModule();
			for (Permission permission : permissions) {
				permissionList.add(permission.getName());
			}

			if (moduleId != null && moduleId.equals(ara.getModuleID())) {
				// permissions of requested moduleId found. Stop iteration
				break;
			}
		}

		return permissionList;
	}

	/**
	 * Gets all modules
	 * 
	 * @return	A list of module names.
	 */
	public List<String> getModules() {
		List<String> moduleList = new ArrayList<>();

		for (AuthorizationRequirementsAnnouncer ara : authorizationRequirementsAnnouncer) {
			moduleList.add(ara.getModuleID());
		}

		return moduleList;
	}

	/**
	 * @returns a HashMap of deployed/started modules and all of its permissions
	 */
	public HashMap<Permission, String> getModulePermissionMap() {
		HashMap<Permission, String> retMap = new HashMap<Permission, String>();
		for (AuthorizationRequirementsAnnouncer ara : authorizationRequirementsAnnouncer) {
			Set<Permission> permissions = ara.getDefaultPermissionsOfModule();
			for (Permission permission : permissions) {
				retMap.put(permission, ara.getModuleID());
			}
		}
		return retMap;
	}

	/**
	 * Gets information about assigned and unassigned role permissions.
	 * 
	 * @return
	 */
	private RolePermissionsXml getPermissionInfoXml() {
		Map<String, Map<String, Boolean>> rolePermissions = new HashMap<>();
		
		// because reading the data from kernel_role_permissions would just return the assigned permissions, but not the 
		// unassigned, we initialize the result data by creating all role/permission combinations as unassigned first
		// and replace the set data in a second step
		
		// first step: initialize information by creating all role/permission combinations and set the permission as not assigned
		List<String> permissionNames = getPermissionNames(null);
		List<KernelRole> roles = kernelRoleLogic.getKernelRoles();
		
		for (String permission : permissionNames) {
			RolePermissionAssignmentXml rolePermissionAssignment = new RolePermissionAssignmentXml();
			rolePermissionAssignment.setPermission(permission);
			
			Map<String, Boolean> roleMap = new HashMap<>();
			for (KernelRole role : roles) {				
				roleMap.put(role.getRole(), false);
			}
			
			rolePermissions.put(permission, roleMap);
		}

		// second step: get assigned permissions from kernel_role_permission and replace all these entries in the
		// information set
		for (KernelRole role : roles) {
			List<Permission> assignedPermissionsOfRole = getAssignedPermissionsOfRole(role.getId());
			if (assignedPermissionsOfRole.isEmpty()) {
				continue;
			}
			
			for (Permission assignedPermissionOfRole : assignedPermissionsOfRole) {
				// skip entries from database with invalid permission names
				Map<String, Boolean> roleMap = rolePermissions.get(assignedPermissionOfRole.getName());
				if (roleMap == null) {
					continue;
				}
				
				// skip entries from database with invalid role names
				Boolean roleAssignment = roleMap.get(role.getRole());
				if (roleAssignment == null) {
					continue;
				}
				
				roleMap.put(role.getRole(), true);
			}
		}
		
		// create xml object from the retrieved data
		List<RolePermissionAssignmentXml> rolePermissionAssignmentXmlList = new ArrayList<RolePermissionAssignmentXml>();
		for (Entry<String, Map<String, Boolean>> rolePermissionAssignment : rolePermissions.entrySet()) {
			RolePermissionAssignmentXml rolePermissionAssignmentXml = new RolePermissionAssignmentXml();
			rolePermissionAssignmentXml.setPermission(rolePermissionAssignment.getKey());

			List<RoleAssignmentXml> roleAssignmentXmlList = new ArrayList<RoleAssignmentXml>();			
			for (Entry<String, Boolean> roleAssignment : rolePermissionAssignment.getValue().entrySet()) {
				RoleAssignmentXml roleAssignmentXml = new RoleAssignmentXml();
				roleAssignmentXml.setRole(roleAssignment.getKey());
				roleAssignmentXml.setAssigned(roleAssignment.getValue());
				
				roleAssignmentXmlList.add(roleAssignmentXml);
			}
			rolePermissionAssignmentXml.setRole(roleAssignmentXmlList);
			
			rolePermissionAssignmentXmlList.add(rolePermissionAssignmentXml);
		}
		
		RolePermissionsXml rolePermissionsXml = new RolePermissionsXml();
		rolePermissionsXml.setRolePermission(rolePermissionAssignmentXmlList);
		
		return rolePermissionsXml;
	}
	
	/**
	 * Creates XML string with information about the current role permission settings. 
	 * 
	 * @return XML string, containing information about the current role permission settings.
	 * 
	 * @throws RolePermissionLogicException
	 */
	public String createExportData() throws RolePermissionLogicException {
		RolePermissionsXml rolePermissionsXml = getPermissionInfoXml();
		
	    // create JAXB context and instantiate marshaller
	    JAXBContext context;
		try {
			context = JAXBContext.newInstance(RolePermissionsXml.class);
		    Marshaller m = context.createMarshaller();
		    m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
	
		    // Write to System.out
		    StringWriter xmlStringWriter = new StringWriter();
		    m.marshal(rolePermissionsXml, xmlStringWriter);
		    return xmlStringWriter.toString();
		} catch (JAXBException e) {
			String message = "Can't create role permission export data: " + e.getMessage();
			logger.error(message, e);
			throw new RolePermissionLogicException(RolePermissionErrorCode.FAILED_CREATING_EXPORT_DATA, message);
		}
	}
	
	/**
	 * Imports a file with role permission settings. Reads the permission settings from input stream.
	 * 
	 * @param permissionInfos	The already parsed role permission data.
	 * 
	 * @throws RolePermissionLogicException
	 */
	public void importRolePermissions(PermissionInfos permissionInfos) throws RolePermissionLogicException {
		if (permissionInfos == null) {
			String message = "Could not import role permissions. Missing data.";
			logger.error(message);
			throw new RolePermissionLogicException(RolePermissionErrorCode.MISSING_PARAMETER, message);
		}
		
		try {
			Set<Integer> rolesIds = new HashSet<>();
			entityManager.getTransaction().begin();

			for (RolePermissionAssignmentXml rolePermissionAssignmentxml : permissionInfos.getRolePermissionsXml().getRolePermission()) {
				List<KernelRolePermissionPK> kernelRolePermissionPKs = new ArrayList<>();
				String permission = rolePermissionAssignmentxml.getPermission();

				List<RoleAssignmentXml> roleAssignmentXmas = rolePermissionAssignmentxml.getRole();
				List<String> AdvanceSettingsPermissions = Arrays.asList(KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
						S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS, S_SOM_ADVANCED_SETTINGS);

				for (RoleAssignmentXml roleAssignmentXml : roleAssignmentXmas)
					if (roleAssignmentXml.isAssigned() == false) {
						// remove permission
						if (roleAssignmentXml.getRoleId() == null) {
							logger.warn("Trying to import permission for invalid role [" + roleAssignmentXml.getRole() + "]. Ignoring.");
							continue;
						}
						// remove new permissions if SSMS_ADVANCED_SETTINGS_VIEW or SSMS_USER_VIEW permission is assigned as false
						if (permission.equals(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW)) {
							for (String changedPermission : AdvanceSettingsPermissions) {
								KernelRolePermission kernelRolePermission = getKernelRolePermission(roleAssignmentXml.getRoleId(), changedPermission);
								entityManager.remove(kernelRolePermission);
							}
						} else {
							if (permission.equals(KernelPermissions.S_SSMS_USER_VIEW)) {
								permission = KernelPermissions.S_KERNEL_USER_VIEW;
							}
							KernelRolePermission kernelRolePermission = getKernelRolePermission(roleAssignmentXml.getRoleId(), permission);
							entityManager.remove(kernelRolePermission);
						}
						rolesIds.add(roleAssignmentXml.getRoleId());
					} else {

						rolesIds.add(roleAssignmentXml.getRoleId());
						// add new permissions if SSMS_ADVANCED_SETTINGS_VIEW or SSMS_USER_VIEW permission is assigned as true
						if (permission.equals(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW)) {
							for (String changedPermission : AdvanceSettingsPermissions) {
								kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleAssignmentXml.getRoleId(), changedPermission));
							}
						} else if (permission.equals(KernelPermissions.S_SSMS_USER_VIEW)) {
							kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleAssignmentXml.getRoleId(), KernelPermissions.S_KERNEL_USER_VIEW));
						} else {
							kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleAssignmentXml.getRoleId(), permission));
						}
						for (KernelRolePermissionPK pk : kernelRolePermissionPKs) {
							entityManager.persist(new KernelRolePermission(pk));
						}
						kernelRolePermissionPKs.clear();
					}
			}

			String auditMessage = "Imported "
					+ (permissionInfos.getNumberTotalRolePermissions() - permissionInfos.getNumberUnchangedPermissions()
							- permissionInfos.getNumberInvalidRoles())
					+ " role permissions. Ignored " + permissionInfos.getNumberUnchangedPermissions()
					+ " unchanged permissions, " + permissionInfos.getNumberUnknownPermissions()
					+ " unknown permissions and " + permissionInfos.getNumberInvalidRoles() + " invalid roles.";

			ssmsAudit.doAudit(KernelAuditingSubject.SSMSROLEPERMISSION.getKey(), KernelAuditingAction.SSMSIMPORT.getKey(),
					KernelModuleControl.ID, null, auditMessage);
			
			entityManager.getTransaction().commit();
			triggerRolePermissionUpdate(rolesIds);
	        logger.info(auditMessage);
		} catch (PersistenceException e) {
			String message = "Import of role permission data failed.";
			logger.error(message, e);
			throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_PERMISSION_IMPORT_FAILED, message);
		} finally {
			EntityManagerHelper.rollbackActiveTransaction(entityManager);
		}
	}
	
	/**
	 * Imports a file with role permission settings.
	 * 
	 * @param rolePermissionXmlData				Byte array, containing the permission data in XML format. 
	 * 
	 * @throws RolePermissionLogicException
	 */
	public void importRolePermissions(byte[] rolePermissionXmlData) throws RolePermissionLogicException {
		importRolePermissions(getChangedPermissions(rolePermissionXmlData));
	}
	
	/**
	 * Reads permission information from input stream in XML format.
	 * 
	 * @param is	The input stream to read.
	 * 
	 * @return	The parsed permission information.
	 * 
	 * @throws RolePermissionLogicException
	 */
	private RolePermissionsXml readPermissionXml(InputStream is) throws RolePermissionLogicException {
		if (is == null) {
			String message = "Could not import role permissions. Missing file content.";
			logger.error(message);
			throw new RolePermissionLogicException(RolePermissionErrorCode.MISSING_PARAMETER, message);
		}
		
		RolePermissionsXml rolePermissionsXml;
		
		try {
			JAXBContext jc = JAXBContext.newInstance(RolePermissionsXml.class);
			
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			rolePermissionsXml = (RolePermissionsXml) unmarshaller.unmarshal(is);
		} catch (JAXBException e) {
			String message = "Invalid XML data.";
			logger.error(message, e);
			throw new RolePermissionLogicException(RolePermissionErrorCode.FAILED_LOADING_FILE, message);
		}		

		return rolePermissionsXml;
	}
	
	/**
	 * Checks which permissions from input stream or already parsed permissionInfos are different in database and therefore
	 * have to be changed.
	 * 
	 * @param is				InputStream, containing the permission data in XML format. 
	 * 
	 * @return	Information about the permissions that are different in file and database. 
	 * 
	 * @throws RolePermissionLogicException
	 */
	public PermissionInfos getChangedPermissions(InputStream is) throws RolePermissionLogicException {
		RolePermissionsXml rolePermissionsXml = readPermissionXml(is);

		int numberUnknownPermissions = 0;
		int totalRolePermissions = 0;
		int invalidRoles = 0;
		int unchangedRoles = 0;

		List<String> allExistingPermissionNames = getPermissionNames(null);

		// put role name and id into a map for easier and faster finding in import progress
        Map<String, Integer> roleNameIdMapping = new HashMap<String, Integer>();
        List<KernelRole> roles = kernelRoleLogic.getKernelRoles();
        for (KernelRole role : roles) {
        	roleNameIdMapping.put(role.getRole(), role.getId());
        }

		ListIterator<RolePermissionAssignmentXml> rolePermissionAssignmentIterator = rolePermissionsXml
				.getRolePermission().listIterator();
		while (rolePermissionAssignmentIterator.hasNext()) {
			RolePermissionAssignmentXml rolePermissionXml = rolePermissionAssignmentIterator.next();

			String permission = rolePermissionXml.getPermission();

			if (ValidationUtils.checkNullOrEmpty(permission)) {
				throw new RolePermissionLogicException(RolePermissionErrorCode.MISSING_PARAMETER,
						"Permission must not be null or empty.");
			}

			if (allExistingPermissionNames.contains(permission) == false
					&& KernelPermissions.S_SSMS_USER_VIEW.equals(permission) == false
					&& KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW.equals(permission) == false) {
				// unknown permission
				// do not skip deprecated permissions
				logger.info("Could not import permission " + permission + " because permission is unknown.");
				numberUnknownPermissions++;
				rolePermissionAssignmentIterator.remove();
				continue;
			}

        	ListIterator<RoleAssignmentXml> iterator = rolePermissionXml.getRole().listIterator();
        	while (iterator.hasNext()) {
        		totalRolePermissions++;
        		
        		RoleAssignmentXml roleAssignmentXml = iterator.next();
        		
        		Integer roleId = roleNameIdMapping.get(roleAssignmentXml.getRole());
            	if (roleId == null) {
            		// invalid role
					logger.info("Could not import permission " + permission + " for role " + roleAssignmentXml.getRole()
							+ " because role is invalid.");
            		invalidRoles++;
            		iterator.remove();
            		continue;
            	}
            	
            	roleAssignmentXml.setRoleId(roleId);
				List<String> AdvanceSettingsPermissions = Arrays.asList(KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
						S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS, S_SOM_ADVANCED_SETTINGS);
				KernelRolePermission kernelRolePermission = null;
				// Also be consider new permissions  while checking SSMS_ADVANCED_SETTINGS_VIEW and SSMS_USER_VIEW permissions.
				// Otherwise ssms consider permission is unchanged because kernelRolePermission is null.
				if (KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW.equals(permission)) {
					for (String changedPermission : AdvanceSettingsPermissions) {
						kernelRolePermission = getKernelRolePermission(roleId, changedPermission);
					}
				} else if (KernelPermissions.S_SSMS_USER_VIEW.equals(permission)) {
					kernelRolePermission = getKernelRolePermission(roleId, KernelPermissions.S_KERNEL_USER_VIEW);
				} else {
					kernelRolePermission = getKernelRolePermission(roleId, permission);
				}
            	// remove unchanged role permission from list
            	if ((roleAssignmentXml.isAssigned() == false && kernelRolePermission == null) ||
            			(roleAssignmentXml.isAssigned() == true && kernelRolePermission != null)) {
            		iterator.remove();
            		unchangedRoles++;
            	}
        	}
        }
        
		return new PermissionInfos(rolePermissionsXml, totalRolePermissions, unchangedRoles, numberUnknownPermissions,
				invalidRoles);
	}
	
	/**
	 * Checks which permissions from input stream or already parsed permissionInfos are different in database and therefore
	 * have to be changed.
	 * 
	 * @param rolePermissionXmlData				Byte array, containing the permission data in XML format. 
	 * 
	 * @return	Information about the permissions that are different in file and database. 
	 * 
	 * @throws RolePermissionLogicException
	 */
	public PermissionInfos getChangedPermissions(byte[] rolePermissionXmlData) throws RolePermissionLogicException {
		ByteArrayInputStream rolePermissionXmlIs = new ByteArrayInputStream(rolePermissionXmlData);
		
		return getChangedPermissions(rolePermissionXmlIs);
	}
}
