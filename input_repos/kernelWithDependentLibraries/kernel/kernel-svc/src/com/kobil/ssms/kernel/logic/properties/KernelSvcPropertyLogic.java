package com.kobil.ssms.kernel.logic.properties;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.PersistenceException;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroupProperty;
import com.kobil.ssms.kernel.entity.KernelProperty;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.entity.KernelUserProperty;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.property.GroupPropertyLogic;
import com.kobil.ssms.kernel.logic.property.MiniPropertyOwner;
import com.kobil.ssms.kernel.logic.property.PropertyFlags;
import com.kobil.ssms.kernel.logic.property.PropertyLogic;
import com.kobil.ssms.kernel.logic.property.PropertyLogic.CryptedData;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException.ErrorCode;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.presentation.b2b.KrnProperty;
import com.kobil.ssms.kernel.presentation.b2b.PropertySearchResultcode.PropertySearchResultCode;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.b2b.SearchResult;
import com.kobil.utils.ConversionUtils;
import com.kobil.utils.string.StringUtils;

@ApplicationScoped
public class KernelSvcPropertyLogic {
	private static final Logger logger = Logger.getLogger(KernelSvcPropertyLogic.class);

	@Inject
	KernelGroupLogic kernelGroupLogic;

	@Inject
	GroupPropertyLogic groupPropertyLogic;

	@Inject
	UserManager userManager;

	@Inject
	UserPropertyLogic userPropertyLogic;

	/**
	 * Gets a property for a user or group.
	 * 
	 * @param id
	 *            userLoginId (when user property is requested) or groupname
	 *            (when group property is requested)
	 * @param key
	 *            name of the property
	 * @param owner
	 *            OWNER_USER or OWNER_GROUP
	 * @return 
	 * 			  the property or {@code null}
	 * @throws PropertyLogicException<br>
	 *             ErrorCode.GENERAL_ERROR internal error occurred<br>
	 *             ErrorCode.USER_DOES_NOT_EXIST user, for whom property is
	 *             searched, does not exist<br>
	 *             ErrorCode.GROUP_DOES_NOT_EXIST group, for which property is
	 *             searched, does not exist<br>
	 *             ErrorCode.REQUESTED_PROPERTY_NOT_FOUND the searched property
	 *             was not found.<br>
	 *             ErrorCode.NO_ACCESS_TO_PROPERTY portal has no access to this property
	 */
	public KernelProperty getKernelProperty(String id, String key, MiniPropertyOwner owner)
			throws PropertyLogicException {

		KernelProperty kernelProperty = null;

		switch (owner) {
		case OWNER_USER:
			String userLoginId = id;
			KernelUser kernelUser = getKernelUser(userLoginId);

			kernelProperty = userPropertyLogic.getProperty(kernelUser.getUid(), key);
			break;
		case OWNER_GROUP:
			String groupName = id;
			KernelGroup group = getKernelGroup(groupName);

			kernelProperty = groupPropertyLogic.getProperty(group.getGroupId(), key);
			break;
		default:
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, "Unsupported property owner: " + owner.name());
		}

		checkAccessFlag(kernelProperty.getFlags(), key);

		return kernelProperty;
	}

	@Transactional
	public void setProperty(KrnProperty krnProperty) throws PropertyLogicException, PersistenceException {

		assert (krnProperty != null);
		assert (krnProperty.getId() != null);
		assert (krnProperty.getId() instanceof String);
		assert (krnProperty.getKey() != null);

		switch (krnProperty.getOwner()) {

		case OWNER_USER:
			String userLoginId = krnProperty.getId();
			KernelUser kernelUser = getKernelUser(userLoginId);

			String uid = kernelUser.getUid(); 
			editUserProperty(krnProperty, uid);
			break;

		case OWNER_GROUP:
			String groupName = krnProperty.getId();
			KernelGroup group = getKernelGroup(groupName);

			editGroupProperty(krnProperty, group);
			break;
		default:
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR,
					"Unknown property owner: " + krnProperty.getOwner());
		}

		// TODO we must find another solution (e.g. event-based)
		// If the removed property had a sync flag, add entries to the waiting list
		// waitingListPropertyLogic.processModifiedProperty(property);
		if (PropertyLogic.testSyncFlag(krnProperty.getFlags())) {
			logger.warn("Property will not be forwarded to AST-client: id=" + krnProperty.getId() + "; key=" + krnProperty.getKey());
		}
	}

	public void removeProperty(String id, String key, MiniPropertyOwner owner) throws PropertyLogicException {

		switch (owner) {
		case OWNER_USER:
			String userLoginId = id;
			KernelUser kernelUser = getKernelUser(userLoginId);

			String uid = kernelUser.getUid();
			KernelUserProperty kernelUserProperty = userPropertyLogic.getProperty(uid, key);
			checkAccessFlag(kernelUserProperty.getFlags(), key);
			checkReadOnlyFlag(kernelUserProperty.getFlags(), key);

			userPropertyLogic.removeProperty(uid, key);
			break;
		case OWNER_GROUP:
			String groupName = id;
			KernelGroup group = getKernelGroup(groupName);
			int groupId = group.getGroupId();

			KernelGroupProperty kernelGroupProperty = groupPropertyLogic.getProperty(groupId, key);
			checkAccessFlag(kernelGroupProperty.getFlags(), key);
			checkReadOnlyFlag(kernelGroupProperty.getFlags(), key);

			groupPropertyLogic.removeProperty(groupId, key);
			break;
		default:
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, "Unsupported property owner: " + owner.name());
		}
	}
	
	// KernelProperty does not have a key, but we must return it to client!
	// So we return KernelUserProperty
	public RangeResponse<KernelUserProperty> getKernelUserProperties(String userLoginId, String key, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo)
			throws PropertyLogicException {
		RangeResponse<KernelUserProperty> ragneResult = new RangeResponse<KernelUserProperty>();
		KernelUser kernelUser = getKernelUser(userLoginId);
		String uid = kernelUser.getUid();

		if (key != null) {
			KernelUserProperty kernelUserProperty = userPropertyLogic.getProperty(uid, key);
			List<KernelUserProperty> list = new ArrayList<KernelUserProperty>();
			list.add(kernelUserProperty);
			ragneResult.setValues(list);
			return ragneResult;
		}
		return userPropertyLogic.getProperties(uid, rangeParams, orderColumnInfo);
	}

	// KernelProperty does not have a key, but we must return it to client!
	// So we return KernelGroupProperty.
	public RangeResponse<KernelGroupProperty> getKernelGroupProperties(String groupName, String key, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo)
			throws PropertyLogicException {

		RangeResponse<KernelGroupProperty> ragneResult = new RangeResponse<KernelGroupProperty>();
		
		KernelGroup group = getKernelGroup(groupName);
		Integer groupId = Integer.valueOf(group.getGroupId());

		if (key != null) {
			KernelGroupProperty kernelGroupProperty = groupPropertyLogic.getProperty(groupId, key);
			List<KernelGroupProperty> list = new ArrayList<KernelGroupProperty>();
			list.add(kernelGroupProperty);
			ragneResult.setValues(list);
			return ragneResult;
		}
		return groupPropertyLogic.getProperties(groupId, rangeParams, orderColumnInfo);
	}

	/**
	 * Search user properties, which match the passed key/stringValue, and then
	 * retrieve the according KernelUser(s).
	 *
	 * @param key
	 *            name of the property
	 * @param stringValue
	 *            string value of the property
	 * @return {@link SearchResult} container class, which contains a result
	 *         code and a list of users<br>
	 * 
	 *         Result codes:<br>
	 *         PropertySearchResultCode.OK one user owned a matching property.
	 *         He is the only item in the returned list.<br>
	 *         PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND multiple users
	 *         found, who owned a matching property. All users are contained in
	 *         the returned list<br>
	 *         PropertySearchResultCode.NO_USERS_FOUND no user owned a matching
	 *         property
	 * @throws PersistenceException
	 * @throws PropertyLogicException
	 *             if problems arise during decryption of encrypted property
	 *             values
	 */
	public SearchResult getKernelUserProperty_String(final String key,
			final String stringValue) throws PersistenceException, PropertyLogicException {
		
		// Annotation: The code was copied and slightly improved from MS8 (com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic.getKernelUserProperty(String, String)).
		// It was agreed not to change too much, even the code is bad. 
		
		List<KernelUserProperty> list = userPropertyLogic.getKernelUserPropertyByKey(key);

		// SELECT with comparing CLOB-values is not supported by ORACLE.
		// Therefore we search by ourselves!

		List<String> resultList = new ArrayList<String>();
		for (KernelUserProperty kernelUserProperty : list) {
			if (isStringPropertyMatching(kernelUserProperty, stringValue) == false) {
				continue;
			}

			String userLoginId = resolveUserLoginId(kernelUserProperty);
			if (userLoginId == null) {
				continue;
			}

			if (PropertyLogic.testPortalHasAccess(kernelUserProperty.getFlags()) == false) {
				logger.info(String.format("Portal has no access to property %s of user [userId: %s]", kernelUserProperty.getKey(), userLoginId));
				continue;
			}

			resultList.add(userLoginId);
		}

		SearchResult searchResult = setupSearchResult(resultList);
		return searchResult;
	}

	/**
	 * Search user properties, which match the passed key/binaryValue, and then
	 * retrieve the according KernelUser(s).
	 * 
	 * @param key
	 *            name of the property
	 * @param binaryValue
	 *            binary value of the property
	 * @return {@link SearchResult} container class which contains a result code
	 *         and a list of users<br>
	 * 
	 *         Result codes:<br>
	 *         PropertySearchResultCode.OK one user owned a matching property.
	 *         He is the only item in the returned list.<br>
	 *         PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND multiple users
	 *         found, who owned a matching property. All users are contained in
	 *         the returned list<br>
	 *         PropertySearchResultCode.NO_USERS_FOUND no user owned a matching
	 *         property
	 * @throws PropertyLogicException
	 *             if problems arise during decryption of encrypted property
	 *             values
	 */
	public SearchResult getKernelUserProperty_Binary(String key, byte[] binaryValue) throws PropertyLogicException {

		// Annotation: The code was copied and slightly improved from MS8 (com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic.getKernelUserProperty(String, String)).
		// It was agreed not to change too much, even the code is bad.

		List<KernelUserProperty> list = userPropertyLogic.getKernelUserPropertyByKey(key);
		
		// SELECT with comparing binary values (BLOB) is not supported by ORACLE.
		// Therefore we search by ourselves!
		List<String> resultList = new ArrayList<String>();
		for (KernelUserProperty kernelUserProperty : list) {
			if (logger.isDebugEnabled()) {
				logger.debug(String.format("Comparing SOAP value(hex) [%s] and DB value(hex) [%s] as binaries.", StringUtils.toHex(binaryValue), StringUtils.toHex(kernelUserProperty.getBinaryValue())));
			}
			
			if (isBinaryPropertyMatching(kernelUserProperty, binaryValue) == false) {
				continue;
			}

			String userLoginId = resolveUserLoginId(kernelUserProperty);
			if (userLoginId == null) {
				continue;
			}

			if (PropertyLogic.testPortalHasAccess(kernelUserProperty.getFlags()) == false) {
				logger.info(String.format("Portal has no access to property %s of user [userId: %s]", kernelUserProperty.getKey(), userLoginId));
				continue;
			}

			resultList.add(userLoginId);
		}

		SearchResult searchResult = setupSearchResult(resultList);
		return searchResult;
	}

	private KernelUser getKernelUser(String userLoginId) throws PropertyLogicException {
		KernelUser kernelUser;
		try {
			kernelUser = userManager.getUserByLoginId(userLoginId);
		} catch (KernelUserException e) {
			String message = "User is invalid: [userId: " + userLoginId +"]";
			logger.warn(message, e);
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, message);
		}
		if (kernelUser == null) {
			String message = "User does not exist [userId: " + userLoginId +"]";
			logger.warn(message);
			throw new PropertyLogicException(ErrorCode.USER_DOES_NOT_EXIST, message);
		}
		return kernelUser;
	}

	private KernelGroup getKernelGroup(String groupName) throws PropertyLogicException {
		KernelGroup group;
		try {
			group = kernelGroupLogic.getGroup(groupName);
		} catch (LogicLayerException e) {
			String message = "Group name is invalid: " + groupName;
			logger.warn(message, e);
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, message);
		}
		if (group == null) {
			String message = "Group does not exist: " + groupName;
			logger.warn(message);
			throw new PropertyLogicException(ErrorCode.GROUP_DOES_NOT_EXIST, message);
		}
		return group;
	}

	public String setupMessage(String key, MiniPropertyOwner owner, String checkedId, Exception e) {
		String idName = (owner == MiniPropertyOwner.OWNER_GROUP ? "group" : "user");
		if (e instanceof PropertyLogicException) {
			PropertyLogicException.ErrorCode errorCode = ((PropertyLogicException)e).getErrorCode();
			String msgNotExist = setupMessageNotExist(errorCode, checkedId);
			if (msgNotExist != null) {
				return msgNotExist;
			}
			if (PropertyLogicException.ErrorCode.REQUESTED_PROPERTY_NOT_FOUND == errorCode) {
				return String.format("Property '%s' for %s '%s' does not exist.", key, idName, checkedId);
			}
		}
		return String.format("Cannot achieve property '%s' for %s '%s'", key, idName, checkedId);
	}

	private String setupMessageNotExist(ErrorCode errorCode, String checkedId) {
		if (PropertyLogicException.ErrorCode.USER_DOES_NOT_EXIST == errorCode) {
			return String.format("User '%s' does not exist.", checkedId);
		}
		if (PropertyLogicException.ErrorCode.GROUP_DOES_NOT_EXIST == errorCode) {
			return String.format("Group '%s' does not exist.", checkedId);
		}
		return null;
	}

	private static void checkReadOnlyFlag(final int flags, final String key) throws PropertyLogicException {
		if (PropertyLogic.testPropertyFlag(flags, PropertyFlags.READ_ONLY)) {
			throw new PropertyLogicException(ErrorCode.PROPERTY_READ_ONLY, "Property is READ_ONLY and cannot be modified: " + key);
		}
	}

	private static void checkAccessFlag(final int flags, final String key) throws PropertyLogicException {
		if (PropertyLogic.testPortalHasAccess(flags) == false) {
			throw new PropertyLogicException(ErrorCode.NO_ACCESS_TO_PROPERTY, "No access to property " + key);
		}
	}

	private KernelUserProperty editUserProperty(KrnProperty krnProperty, String uid)
			throws PropertyLogicException, PersistenceException {

		String key = krnProperty.getKey();
		String propId = "(" + krnProperty.getId() + ", " + key + ")";
		if (logger.isDebugEnabled()) {
			logger.debug("Processing user property " + propId);
		}

		KernelUserProperty userProperty = userPropertyLogic.getProperty_NoException(uid, key);

		String calculatedStringValue = calculateStringValue(krnProperty, propId);

		// Create property in database
		if (userProperty == null) {
			return userPropertyLogic.storeProperty(uid, key, krnProperty.getExpiresOn(),
					krnProperty.getFlags(), krnProperty.getType(), krnProperty.getBinaryValue(), calculatedStringValue);
		}

		// ---------------
		// property already exists in database

		// flags cannot be changed
		int flags = krnProperty.getFlags();
		if (userProperty.getFlags() != flags) {
			logger.info("Adjusting the flag of a property is not supported: propId=" + propId + "; flags=" + flags + "/" + userProperty.getFlags());
		}

		checkAccessFlag(userProperty.getFlags(), key);
		checkReadOnlyFlag(userProperty.getFlags(), key);

		return userPropertyLogic.updateProperty(userProperty.getUid(), userProperty.getKey(), krnProperty.getExpiresOn(),
				userProperty.getFlags(), krnProperty.getType(), krnProperty.getBinaryValue(), calculatedStringValue);
	}

	private KernelGroupProperty editGroupProperty(KrnProperty krnProperty, KernelGroup group)
			throws PropertyLogicException, PersistenceException {

		String key = krnProperty.getKey();
		String propId = "(" + group.getGroupId() + ", " + key + ")";
		if (logger.isDebugEnabled()) {
			logger.debug("Processing user property " + propId);
		}

		KernelGroupProperty groupProperty = groupPropertyLogic.getProperty_NoException(group.getGroupId(), key);

		String calculatedStringValue = calculateStringValue(krnProperty, propId);

		// Create property in database
		if (groupProperty == null) {
			return groupPropertyLogic.storeProperty(group.getGroupId(), key,
					krnProperty.getExpiresOn(), krnProperty.getFlags(), krnProperty.getType(),
					krnProperty.getBinaryValue(), calculatedStringValue);

		}

		// ---------------
		// property already exists in database

		// flags cannot be changed
		int flags = krnProperty.getFlags();
		if (groupProperty.getFlags() != flags) {
			logger.info("Adjusting the flag of a property is not supported: propId=" + propId + "; flags=" + flags + "/" + groupProperty.getFlags());
		}

		checkAccessFlag(groupProperty.getFlags(), key);
		checkReadOnlyFlag(groupProperty.getFlags(), key);

		return groupPropertyLogic.updateProperty(groupProperty.getGroupId(), groupProperty.getKey(), krnProperty.getExpiresOn(),
				groupProperty.getFlags(), krnProperty.getType(), krnProperty.getBinaryValue(), calculatedStringValue);
	}

	private String calculateStringValue(KrnProperty krnProperty, String propId) throws PropertyLogicException {
		try {
			return ConversionUtils.calculateStringValue(krnProperty.getType(), krnProperty.getBinaryValue());
		} catch (ParseException e) {
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR,
					"Unable to convert binary value from property " + propId, e);
		}
	}

	private String resolveUserLoginId(KernelUserProperty kernelUserProperty) {
		try {
			KernelUser user = userManager.getUser(kernelUserProperty.getUid());
			return user.getUserLoginId();
		} catch (KernelUserException e) {
			logger.warn("Could not retrieve userId for uid=" + kernelUserProperty.getUid(), e);
			return null;
		}
	}

	private SearchResult setupSearchResult(List<String> resultList) {
		SearchResult searchResult = new SearchResult();
		if (resultList == null || resultList.isEmpty()) {
			searchResult.setResultcode(PropertySearchResultCode.NO_USERS_FOUND);
			return searchResult;
		}

		searchResult.setList(resultList);
		if (resultList.size() == 1) {
			searchResult.setResultcode(PropertySearchResultCode.OK);
		} else if (resultList.size() > 1) {
			searchResult.setResultcode(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND);
		}
		return searchResult;
	}

	private boolean isStringPropertyMatching(KernelUserProperty kernelUserProperty, String stringToSearch) throws PropertyLogicException {
		if (PropertyLogic.isEncryptPropertyValue(kernelUserProperty.getFlags())) {
			byte[] bytes = stringToSearch.getBytes(StandardCharsets.UTF_8);
			CryptedData data = userPropertyLogic.decryptProperty(null, kernelUserProperty.getBinaryValue());
			if (Arrays.equals(bytes, data.getCryptedBinary())) {
				return true;
			}
		}
		else {
			if (stringToSearch.equals(kernelUserProperty.getStrValue())) {
				return true;
			}
		}
		return false;
	}

	private boolean isBinaryPropertyMatching(KernelUserProperty kernelUserProperty, byte[] binaryToSearch) throws PropertyLogicException {
		if (PropertyLogic.isEncryptPropertyValue(kernelUserProperty.getFlags())) {
			CryptedData data = userPropertyLogic.decryptProperty(null, kernelUserProperty.getBinaryValue());
			if (Arrays.equals(binaryToSearch, data.getCryptedBinary())) {
				return true;
			}
		}
		else {
			if (Arrays.equals(binaryToSearch, kernelUserProperty.getBinaryValue())) {
				return true;
			}
		}
		return false;
	}
}
