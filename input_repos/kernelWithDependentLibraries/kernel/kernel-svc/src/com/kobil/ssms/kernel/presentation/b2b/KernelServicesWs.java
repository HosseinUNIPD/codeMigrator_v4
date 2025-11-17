package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.annotation.PostConstruct;
import javax.jws.HandlerChain;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.ws.Holder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelGroupProperty;
import com.kobil.ssms.kernel.entity.KernelGroupProperty_;
import com.kobil.ssms.kernel.entity.KernelProperty;
import com.kobil.ssms.kernel.entity.KernelUserProperty;
import com.kobil.ssms.kernel.entity.KernelUserProperty_;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.errors.SSMSErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic;
import com.kobil.ssms.kernel.logic.property.MiniPropertyOwner;
import com.kobil.ssms.kernel.logic.property.PropertyLogic;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.presentation.b2b.validator.KernelServicesWsValidation;

/**
 * This web service provides the KERNEL services methods.
 * 
 * @author Markus Alberstadt / Joachim Frank
 *
 */
@WebService(serviceName = "KernelServicesWs", targetNamespace = "http://ws.kernel.ssms.kobil.com/")
@HandlerChain(file = "handler-chain.xml")
public class KernelServicesWs {

	private static final Logger logger = LogManager.getLogger(KernelServicesWs.class);

	static final String SVC_URL_PATTERN = "/soap/svc/kernel/KernelServicesWs?wsdl";

	static final String MGT_URL_PATTERN = "/soap/mgt/kernel/KernelManagementWs?wsdl";

	private static final String WEBPARAM_ID = "id";
	private static final String WEBPARAM_KEY = "key";
	private static final String WEBPARAM_EXPIRES_ON = "expiresOn";

	// Cannot be injected in WebServices !!!

	KernelCommunicationInterface kernelCommunicationInterface;
	
	KernelSvcPropertyLogic kernelSvcPropertyLogic;
	
	
	Map<String, JPAFilterColumnInfo> allowedUserPropertyColumns = new HashMap<>();
	Map<String, JPAFilterColumnInfo> allowedGroupPropertyColumns = new HashMap<>();

	/**
	 * Enum with all possible error codes listed.
	 */
	public static enum ErrorCodes {
		/**
		 * Internal error. See SSMS log files for details.
		 */
		UNKNOWN_OWNER_TYPE,
		/** 
		 * The given binary value is null, out of range (for type INTEGER) 
		 * or cannot be parsed (for type Date).
		 */  		
		BINARY_VALUE_INVALID,
		/**
		 * The given key is null, empty or out of range.
		 */
		KEY_INVALID,
		/**
		 * A given property parameter is null 
		 */
		PROPERTY_INVALID,
		/**
		 * A given parameter is null or invalid due to validation
		 */
		PARAMETER_INVALID,
		/**
		 * The given user ID does not exist.
		 */
		USER_DOES_NOT_EXIST,
		/**
		 * The given user can not be found.
		 */
		USER_NOT_FOUND,
		/**
		 * The given group does not exist. 
		 */
		GROUP_DOES_NOT_EXIST,
		/**
		 * The given group can not be found.
		 */
		GROUP_NOT_FOUND,
		/**
		 * Internal error. See SSMS log files for details.
		 */
		GENERAL_ERROR,
		/**
		 * The given flag is out of range.
		 */
		FLAG_INVALID,
		/**
		 * The requested property was not found.
		 */
		REQUESTED_PROPERTY_NOT_FOUND,
		/**
		 * The property key contains invalid characters. Only printable ASCII characters (code 32
	     * to 126) are allowed. 
		 */	
		INVALID_CHARACTERS,
		/** 
		 * The given property is READ_ONLY and cannot be modified.
		 */
		PROPERTY_READ_ONLY,
		/**
		 * The given type is out of range.
		 */
		TYPE_INVALID,
		/**
		 * @deprecated - not used
		 */
		@Deprecated
		PROPERTY_FLAG_MUST_NOT_CHANGE,
		/**
		 *  (not in use)
		 */
		STRING_VALUE_INVALID,
		/**
		 *  The portal has no access to this given property
		 */
		NO_ACCESS_TO_PROPERTY, 
		
		INVALID_RANGE, 
		
		INVALID_ORDER;
	}

	/**
	 *  Own exception class for the KernelServicesWs soap interface. 
	 */
	public static class KernelServicesWSFault extends Exception implements Serializable {

		private static final long serialVersionUID = 1L;

		private ErrorCodes errorCode;

		public KernelServicesWSFault(ErrorCodes errorCode, String message) {
			super(message);
			this.errorCode = errorCode;
		}

		public ErrorCodes getErrorCode() {
			return errorCode;
		}

	}

	@PostConstruct
	void init() {

		if (kernelCommunicationInterface == null) {
			kernelCommunicationInterface = CDIUtils.getReference(KernelCommunicationInterface.class);
		}
		if (kernelSvcPropertyLogic == null) {
			kernelSvcPropertyLogic = CDIUtils.getReference(KernelSvcPropertyLogic.class);
		}
		
		allowedUserPropertyColumns.put(WEBPARAM_ID, new JPAFilterColumnInfo(KernelUserProperty_.id,  FilterType.NUMERIC));
		allowedUserPropertyColumns.put(WEBPARAM_KEY, new JPAFilterColumnInfo(KernelUserProperty_.key, FilterType.STRING));
		allowedUserPropertyColumns.put(WEBPARAM_EXPIRES_ON, new JPAFilterColumnInfo(KernelUserProperty_.expiresOn,  FilterType.DATE));
		
		allowedGroupPropertyColumns.put(WEBPARAM_ID, new JPAFilterColumnInfo(KernelGroupProperty_.id,  FilterType.NUMERIC));
		allowedGroupPropertyColumns.put(WEBPARAM_KEY, new JPAFilterColumnInfo(KernelGroupProperty_.key, FilterType.STRING));
		allowedGroupPropertyColumns.put(WEBPARAM_EXPIRES_ON, new JPAFilterColumnInfo(KernelGroupProperty_.expiresOn,  FilterType.DATE));
		
	}

	/**
	 * Retrieve information about all SSMS nodes.
	 * 
	 * @return A list of {@link SsmsNode} objects.
	 * 
	 * @throws KernelServicesWSFault
	 * <br>{@link ErrorCodes#GENERAL_ERROR} if an internal error occurred
	 */
	@WebMethod
	public List<SsmsNode> getNodes() throws KernelServicesWSFault {

		logger.debug("getNodes called");

		try {
			List<SsmsNode> nodes = new ArrayList<>(kernelCommunicationInterface.getNodes());
			List<SsmsNode> result = addUrlSuffix(nodes);
			logger.debug(LoggerUtils.createListForLog(result, "getNodes returned", 20));
			return result;
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot retrieve node list. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot retrieve node list. ", e, ErrorCodes.GENERAL_ERROR);
		}

	}

	/**
	 * Gets a {@link KrnProperty} for a user's property or a group's property.
	 * 
	 * @param propertyParam
	 *            The {@link PropertyParam} parameters which define the property
	 *            to be searched. The fields PropertyParam.owner,
	 *            PropertyParam.id, and PropertyParam.key are required. Other
	 *            fields of PropertyParam will be ignored by this method.
	 * 
	 * @return A {@link KrnProperty} if a property was found.
	 * @throws KernelServicesWSFault<br>
	 *             {@link ErrorCodes#PROPERTY_INVALID} propertyParam is null. <br>
	 *             {@link ErrorCodes#KEY_INVALID} the passed key is null, empty or out
	 *             of range.<br>
	 *             {@link ErrorCodes#UNKNOWN_OWNER_TYPE} the owner type is null.<br>
	 *             {@link ErrorCodes#INVALID_CHARACTERS} the property key contains
	 *             invalid characters. Only printable ASCII characters (code 32
	 *             to 126) are allowed. <br>
	 *             {@link ErrorCodes#PARAMETER_INVALID} the id is null, empty or does not match owner type. <br>
	 *             {@link ErrorCodes#GROUP_DOES_NOT_EXIST} the group, for which property
	 *             is requested, does not exist. <br>
	 *             {@link ErrorCodes#USER_DOES_NOT_EXIST} the user, for whom property is
	 *             requested, does not exist. <br>
	 *             {@link ErrorCodes#REQUESTED_PROPERTY_NOT_FOUND} the requested
	 *             property was not found. <br>
	 *             {@link ErrorCodes#NO_ACCESS_TO_PROPERTY} portal has no access to this property.<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} internal error occurred. <br>
	 */
	@WebMethod
	public KrnProperty getProperty(
			@WebParam(name = "propertyParam") @XmlElement(required = true) PropertyParam propertyParam)
			throws KernelServicesWSFault {

		if (propertyParam == null) {
			throw generateErrorMessageAndLog("getProperty: propertyParam must not be null.", null, ErrorCodes.PROPERTY_INVALID);
		}

		logger.debug("getProperty: propertyParam:" + propertyParam.toString());

		String key = propertyParam.getKey();
		KernelServicesWsValidation.validateKey(key);

		MiniPropertyOwner owner = propertyParam.getOwner();
		KernelServicesWsValidation.checkOwner(owner);
		
		String checkedId = KernelServicesWsValidation.checkAndGetId(propertyParam.getId());
		propertyParam.setId(checkedId);

		try {
			KernelProperty kernelProperty = kernelSvcPropertyLogic.getKernelProperty(checkedId, key, owner);
			KrnProperty externalProperty = new KrnProperty(owner, checkedId, key, kernelProperty.getExpiresOn(),
					kernelProperty.getFlags(), kernelProperty.getType(), kernelProperty.getDecryptedBinaryValue(),
					null);

			logger.debug("getProperty: Found property: " + externalProperty.toString());

			return externalProperty;
		} catch (Exception e) {
			String message = kernelSvcPropertyLogic.setupMessage(key, owner, checkedId, e);
			throw generateErrorMessageAndLog(message, e, getError(e));
		}
	}

	/**
	 * Gets a list of {@link KrnProperty} for a user or group. The list contains
	 * all properties, which exist for this user/group. <br>
	 * The fields PropertyParam.owner and PropertyParam.id are required.<br>
	 * If PropertyParam.key is specified, only this property will be returned.<br>
	 * Other fields of PropertyParam will be ignored by this method.<br>
	 * If property-flags signal, that a property must not be accessed by
	 * portal, this property will not be contained in the list.<br>
	 * 
	 * @param propertyParam
	 *            The {@link PropertyParam} parameters which define the property
	 *            to be searched. Note: propertyParam.key is optional
	 * 
	 * @param rangeInput - RangeInput object with information about range with "from" and "limit" values <br>
	 *           from - offset of requested range. Starts with 0. Accepted values: null, empty, 0 or more <br>
	 *           limit - number of requested values. Accepted values: null, empty, 1 or more <br>
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *           field - field name by which the result will be sorted. If it does not specified and 
	 *           		rangeInput is pointed the default value is "certificateSerialNumber". List of available fields:
	 *                  	"id", "key", "expiresOn" 
	 *                  If rangeInput and orderInput are not specified the result list will not be sorted. <br>
	 *                  ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from rangeInput "from" value <br>
	 *                   limit - number of requested values. Copied from rangeInput "limit" value <br>
	 *                   moreExist - flag, true - if more data available in DB after current range <br>
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 *  
	 * @return A list of {@link KrnProperty}. If no property was found, the list
	 *         is empty.
	 * @throws KernelServicesWSFault <br>
	 *             {@link ErrorCodes#PARAMETER_INVALID} propertyParam is null. Or the id is null, empty or does not match owner type. <br>
	 *             {@link ErrorCodes#UNKNOWN_OWNER_TYPE} the owner type is null.<br>
	 *             {@link ErrorCodes#GROUP_DOES_NOT_EXIST} the group, for which property
	 *             is requested, does not exist. <br>
	 *             {@link ErrorCodes#USER_DOES_NOT_EXIST} the user, for whom property is
	 *             requested, does not exist. <br>
	 *             {@link ErrorCodes#KEY_INVALID} the passed key is out of range.<br>
	 *             {@link ErrorCodes#INVALID_CHARACTERS} the passed key contains invalid
	 *             characters. Only printable ASCII characters (code 32 to 126)
	 *             are allowed. <br>
	 *             {@link ErrorCodes#REQUESTED_PROPERTY_NOT_FOUND} If PropertyParam.key is specified, and according property does not exist.
	 *             {@link ErrorCodes#GENERAL_ERROR} internal error occurred. <br>
	 */
	@WebMethod
	public List<KrnProperty> getProperties(
			@WebParam(name = "propertyParam") @XmlElement(required = true) PropertyParam propertyParam,
			@WebParam(name = "range") RangeInput rangeInput,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination ) throws KernelServicesWSFault {

		if (propertyParam == null) {
			// ErrorCode differs from getProperty(), because the interface must
			// not be changed during merging from SSMS-2.7 to SSMS-2.8
			throw generateErrorMessageAndLog("getProperties: propertyParam must not be null.", null, ErrorCodes.PARAMETER_INVALID);
		}

		logger.debug("getProperties: propertyParam:{}, range:{} and order:{}", propertyParam, rangeInput, orderInput);

		RangeParams rangeParams = createRangeParams(rangeInput);
			
		MiniPropertyOwner owner = propertyParam.getOwner();
		KernelServicesWsValidation.checkOwner(owner);

		String checkedId = KernelServicesWsValidation.checkAndGetId(propertyParam.getId());
		propertyParam.setId(checkedId);

		String key = propertyParam.getKey();
		if (key != null) {
			if (key.trim().isEmpty() == true) {
				key = null; // we assume, the key as 'not set'
			} else {
				KernelServicesWsValidation.validateKeyWithoutNullEmpty(key);
			}
		}
		
		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if(MiniPropertyOwner.OWNER_USER.equals(owner) ) {
			validateOrderInput(orderInput, allowedUserPropertyColumns);
			jpaSortingColumnInfo = getSortColumnInfo(allowedUserPropertyColumns, orderInput);
		} else {
			validateOrderInput(orderInput, allowedGroupPropertyColumns);
			jpaSortingColumnInfo = getSortColumnInfo(allowedGroupPropertyColumns, orderInput);
		}
		
		List<KrnProperty> out = new ArrayList<>();
		try {
			if (MiniPropertyOwner.OWNER_GROUP == owner) {
				RangeResponse<KernelGroupProperty> gRangeResult = kernelSvcPropertyLogic.getKernelGroupProperties(checkedId, key, rangeParams, jpaSortingColumnInfo);

				for (KernelGroupProperty kernelGroupProperty : gRangeResult.getValues()) {
					int flags = kernelGroupProperty.getFlags();
					if (PropertyLogic.testPortalHasAccess(flags) == false) {
						logger.info(() -> String.format("Portal has no access to property %s of group %s",
								kernelGroupProperty.getKey(), checkedId));
						continue;
					}
					
					out.add(new KrnProperty(owner, checkedId, kernelGroupProperty.getKey(),
							kernelGroupProperty.getExpiresOn(), flags,
							kernelGroupProperty.getType(), kernelGroupProperty.getDecryptedBinaryValue(), null));
				}

				logger.debug("getProperties: Found {} properties matching to propertyParam: {}", out.size(),
						propertyParam);

				ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, gRangeResult);

				return out;
			}

			// MiniPropertyOwner.OWNER_USER
			RangeResponse<KernelUserProperty> uRangeResult = kernelSvcPropertyLogic.getKernelUserProperties(checkedId, key, rangeParams, jpaSortingColumnInfo);

			for (KernelUserProperty kernelUserProperty : uRangeResult.getValues()) {
				int flags = kernelUserProperty.getFlags();
				if (PropertyLogic.testPortalHasAccess(flags) == false) {
					logger.info(() -> String.format("Portal has no access to property %s of user %s", kernelUserProperty.getKey(), checkedId));
					continue;
				}
				out.add(new KrnProperty(owner, checkedId, kernelUserProperty.getKey(),
						kernelUserProperty.getExpiresOn(), kernelUserProperty.getFlags(),
						kernelUserProperty.getType(), kernelUserProperty.getDecryptedBinaryValue(), null));
			}

			logger.debug("getProperties: Found {} properties matching to propertyParam: {}", out.size(), propertyParam);

			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, uRangeResult);
			return out;
		} catch (Exception e) {
			String message = kernelSvcPropertyLogic.setupMessage(key, owner, checkedId, e);
			throw generateErrorMessageAndLog(message, e, getError(e));
		}
	}

	/**
	 * Sets a property to a user or to a group.<br>
	 * Note that the flags of a property can not be changed after the property
	 * has been added.
	 * 
	 * @param property
	 *            The {@link KrnProperty} parameters which define the property.
	 * @throws KernelServicesWSFault<br>
	 *             {@link ErrorCodes#PROPERTY_INVALID} propertyParam is null. <br>
	 *             {@link ErrorCodes#KEY_INVALID} the passed key is null, empty or out
	 *             of range.<br>
	 *             {@link ErrorCodes#UNKNOWN_OWNER_TYPE} the owner type is null. <br>
	 *             {@link ErrorCodes#INVALID_CHARACTERS} the property key contains
	 *             invalid characters. Only printable ASCII characters (code 32
	 *             to 126) are allowed. <br>
	 *             {@link ErrorCodes#FLAG_INVALID} the flag is out of range.<br>
	 *             {@link ErrorCodes#TYPE_INVALID} the type is out of range.<br>
	 *             {@link ErrorCodes#BINARY_VALUE_INVALID} the binary value is null, out
	 *             of range (for type INTEGER) or cannot be parsed (for type
	 *             Date) <br>
	 *             {@link ErrorCodes#PARAMETER_INVALID} invalid flags combination. Or the id is null, empty or does not match owner type. <br>
	 *             {@link ErrorCodes#GROUP_DOES_NOT_EXIST} the group, for which property
	 *             is requested, does not exist. <br>
	 *             {@link ErrorCodes#USER_DOES_NOT_EXIST} the user, for whom property is
	 *             requested, does not exist. <br>
	 *             {@link ErrorCodes#REQUESTED_PROPERTY_NOT_FOUND} the requested
	 *             property was not found. <br>
	 *             {@link ErrorCodes#NO_ACCESS_TO_PROPERTY} portal has no access to this
	 *             property (only in case of changing an existing property)<br>
	 *             {@link ErrorCodes#PROPERTY_READ_ONLY} Property is READ_ONLY and
	 *             cannot be modified (only in case of changing an existing
	 *             property)<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} internal error occurred. <br>
	 */
	@WebMethod
	public void setProperty(
			@WebParam(name = "property") @XmlElement(required = true) KrnProperty property)
			throws KernelServicesWSFault {

		if (property == null) {
			throw generateErrorMessageAndLog("setProperty: property must not be null.", null, ErrorCodes.PROPERTY_INVALID);
		}

		logger.debug("setProperty: property:" + property.toString());

		String key = property.getKey();
		KernelServicesWsValidation.validateKey(key);

		MiniPropertyOwner owner = property.getOwner();
		KernelServicesWsValidation.checkOwner(owner);

		String checkedId = KernelServicesWsValidation.checkAndGetId(property.getId());
		property.setId(checkedId);
		
		KernelServicesWsValidation.validatePropertyParams(property.getFlags(), property.getType(),
				property.getBinaryValue());
	
		// Check and refuse invalid property flag combinations
		KernelServicesWsValidation.validatePropertyFlags(property);

		try {
			kernelSvcPropertyLogic.setProperty(property);
			logger.debug("setProperty: Property [" + property.toString() + "] was successfully stored.");
		} catch (Exception e) {
			String message = kernelSvcPropertyLogic.setupMessage(key, owner, checkedId, e);
			throw generateErrorMessageAndLog(message, e, getError(e));
		}
	}

	/**
	 * Removes a property of a user or a group.
	 * 
	 * @param property
	 *            the fields KrnProperty.owner, KrnProperty.id and
	 *            KrnProperty.key are required. Other fields of KrnProperty will
	 *            be ignored by this method.
	 * @throws KernelServicesWSFault<br>
	 *             {@link ErrorCodes#PROPERTY_INVALID} krnProperty is null. <br>
	 *             {@link ErrorCodes#KEY_INVALID} the passed key is null, empty or out
	 *             of range.<br>
	 *             {@link ErrorCodes#INVALID_CHARACTERS} the property key contains
	 *             invalid characters. Only printable ASCII characters (code 32
	 *             to 126) are allowed. <br>
	 *             {@link ErrorCodes#UNKNOWN_OWNER_TYPE} the owner type is null. <br>
	 *             {@link ErrorCodes#PARAMETER_INVALID} the id is null, empty or does not match owner type. <br>
	 *             {@link ErrorCodes#GROUP_DOES_NOT_EXIST} the group, for which property
	 *             is requested, does not exist. <br>
	 *             {@link ErrorCodes#USER_DOES_NOT_EXIST} the user, for whom property is
	 *             requested, does not exist. <br>
	 *             {@link ErrorCodes#REQUESTED_PROPERTY_NOT_FOUND} the requested
	 *             property was not found. <br>
	 *             {@link ErrorCodes#PROPERTY_READ_ONLY Property} is READ_ONLY and
	 *             cannot be modified<br>
	 *             {@link ErrorCodes#NO_ACCESS_TO_PROPERTY} portal has no access to this
	 *             property.<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} internal error occurred. <br>
	 */
	@WebMethod
	public void removeProperty(
			@WebParam(name = "property") @XmlElement(required = true) KrnProperty property)
			throws KernelServicesWSFault {

		if (property == null) {
			throw generateErrorMessageAndLog("removeProperty: property must not be null.", null, ErrorCodes.PROPERTY_INVALID);
		}

		logger.debug("removeProperty: property:" + property.toString());

		String key = property.getKey();
		KernelServicesWsValidation.validateKey(key);

		MiniPropertyOwner owner = property.getOwner();
		KernelServicesWsValidation.checkOwner(owner);

		String checkedId = KernelServicesWsValidation.checkAndGetId(property.getId());
		property.setId(checkedId);

		try {
			kernelSvcPropertyLogic.removeProperty(checkedId, key, owner);
			logger.debug("removeProperty: Property [" + property.toString() + "] was successfully removed.");
		} catch (Exception e) {
			String message = kernelSvcPropertyLogic.setupMessage(key, owner, checkedId, e);
			throw generateErrorMessageAndLog(message, e, getError(e));
		}
	}

	/**
	 * Search for users, which own a property with the given key and binary
	 * value.<br>
	 * If flags of a matching property signal, that this property must not be
	 * accessed by portal, this property will be skipped.
	 * 
	 * @param key
	 *            name of the property
	 * @param value
	 *            binary value of the property
	 * 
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
	 * 
	 * @throws KernelServicesWSFault<br>
	 *             {@link ErrorCodes#KEY_INVALID} if the key is null, empty or out of
	 *             range.<br>
	 *             {@link ErrorCodes#INVALID_CHARACTERS} the property key contains
	 *             invalid characters. Only printable ASCII characters (code 32
	 *             to 126) are allowed. <br>
	 *             {@link ErrorCodes#BINARY_VALUE_INVALID} if the binary value is null
	 *             or empty.<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} internal error occurred. <br>
	 */
	@WebMethod
	public SearchResult searchUserPropertyValues(
			@WebParam(name = "key") @XmlElement(required = true) String key,
			@WebParam(name = "value") @XmlElement(required = true) byte[] value)
			throws KernelServicesWSFault {

		logger.debug("searchUserPropertyValues: key=" + key);

		KernelServicesWsValidation.validateKey(key);
		KernelServicesWsValidation.validateBinaryValue(value);

		try {
			SearchResult searchResult = kernelSvcPropertyLogic.getKernelUserProperty_Binary(key, value);
			logger.debug("searchUserPropertyValues: PropertySearchResultCode=" + searchResult.getResultcode().name());
			return searchResult;
		} catch (Exception e) {
			String message = "Searching for user properties with key=" + key + " and binary value failed.";
			throw generateErrorMessageAndLog(message, e, getError(e));
		}
	}

	/**
	 * Search for users, which own a property with the given key and string
	 * value. <br>
	 * If flags of a matching property signal, that this property must not be
	 * accessed by portal, this property will be skipped.
	 * 
	 * @param key
	 *            name of the property
	 * @param value
	 *            string value of the property
	 * 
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
	 * 
	 * @throws KernelServicesWSFault
	 *             <br>
	 *            {@link ErrorCodes#KEY_INVALID} if the key is null, empty or out of
	 *             range.<br>
	 *            {@link ErrorCodes#INVALID_CHARACTERS} the property key contains
	 *             invalid characters. Only printable ASCII characters (code 32
	 *             to 126) are allowed. <br>
	 *            {@link ErrorCodes#BINARY_VALUE_INVALID} if the value is null
	 *             or empty.<br>
	 *            {@link ErrorCodes#GENERAL_ERROR} internal error occurred. <br>
	 */
	@WebMethod
	public SearchResult searchUserPropertyStringValues(
			@WebParam(name = "key") @XmlElement(required = true) String key,
			@WebParam(name = "value") @XmlElement(required = true) String value)
			throws KernelServicesWSFault {

		logger.debug("searchUserPropertyStringValues: key=" + key);

		KernelServicesWsValidation.validateKey(key);
		KernelServicesWsValidation.validateStringValue(value);

		try {
			SearchResult searchResult = kernelSvcPropertyLogic.getKernelUserProperty_String(key, value);
			logger.debug(
					"searchUserPropertyStringValues: PropertySearchResultCode=" + searchResult.getResultcode().name());
			return searchResult;
		} catch (Exception e) {
			String message = "Searching for user properties with key=" + key + " failed.";
			throw generateErrorMessageAndLog(message, e, getError(e));
		}
	}

	/**
	 * Clone all nodes inside the node list and add an url suffix for internalUrl and externalUrl. 
	 * 
	 * @param nodes
	 * 			A list of {@link SsmsNode} objects.
	 * 
	 * @return A cloned list of {@link SsmsNode} objects, that have a suffix for internalUrl and externalUrl.
	 * 
	 * @throws KernelServicesWSFault
	 * <br>		{@link ErrorCodes#GENERAL_ERROR}
	 * 				if an internal error occur.
	 */
	static List<SsmsNode> addUrlSuffix(List<SsmsNode> nodes) throws KernelServicesWSFault {

		assert (nodes != null) : "nodes must not be null";

		/**
		 * Clone all nodes inside the node list
		 */
		List<SsmsNode> clonedNodes = new ArrayList<SsmsNode>();
		for (SsmsNode node : nodes) {
			try {
				SsmsNode clonedNode = (SsmsNode) node.clone();
				clonedNodes.add(clonedNode);
			} catch (CloneNotSupportedException e) {
				throw generateErrorMessageAndLog("Error, cannot add url suffix,", e, ErrorCodes.GENERAL_ERROR);
			}
		}

		/**
		 * Add url suffix
		 */
		for (SsmsNode clonedNode : clonedNodes) {
			String urlSuffix = null;
			switch (clonedNode.getNodeType()) {
			case MGT:
				urlSuffix = MGT_URL_PATTERN;
				break;
			case SVC:
				urlSuffix = SVC_URL_PATTERN;
				break;
			default:
				throw new RuntimeException("invalid node type: " + clonedNode.getNodeType());
			}

			String internalUrl = clonedNode.getInternalUrl().toString() + urlSuffix;
			String externalUrl = clonedNode.getExternalUrl().toString() + urlSuffix;

			try {
				MembershipLogic.validateUrl(internalUrl);
				MembershipLogic.validateUrl(externalUrl);
				clonedNode.setInternalUrl(new URL(internalUrl));
				clonedNode.setExternalUrl(new URL(externalUrl));
			} catch (MalformedURLException e) {
				throw generateErrorMessageAndLog("Error, no valid url.,", e, ErrorCodes.GENERAL_ERROR);
			} catch (URISyntaxException e) {
				throw generateErrorMessageAndLog("Error, no valid url.,", e, ErrorCodes.GENERAL_ERROR);
			}
		}

		return clonedNodes;

	}

	/**
	 * Transforms logic errors to web service errors.
	 * 
	 * @param t 
	 * 			Logic error.
	 * 
	 * @return	Web service error.
	 */
	private static ErrorCodes getError(Throwable t) {

		if (t instanceof LogicLayerException) {
			LogicLayerException logicLayerException = (LogicLayerException) t;
			SSMSErrorCodes errorCode = logicLayerException.getErrorCode();
			if (errorCode instanceof KernelErrorCodes) {
				try {
					return ErrorCodes.valueOf(errorCode.name());
				} catch (IllegalArgumentException e) {
					logger.info("Could not resolve errorCode: " + errorCode.name());
					return ErrorCodes.GENERAL_ERROR;
				}
			}
		}

		if (t instanceof PropertyLogicException) {
			PropertyLogicException propertyLogicException = (PropertyLogicException) t;
			PropertyLogicException.ErrorCode errorCode = propertyLogicException.getErrorCode();
			if (errorCode instanceof PropertyLogicException.ErrorCode) {
				try {
					return ErrorCodes.valueOf(errorCode.name());
				} catch (IllegalArgumentException e) {
					logger.info("Could not resolve errorCode: " + errorCode.name());
					return ErrorCodes.GENERAL_ERROR;
				}
			}
		}

		return ErrorCodes.GENERAL_ERROR;

	}

	/**
	 * Logs the error message and return the web service exception with the specific error code.  
	 * 
	 * @param errorDescription
	 * 			Description of the occurred error.
	 * @param exception
	 * 			Occurred exception.
	 * @param errorCode
	 * 			The specific web service error.
	 * 
	 * @return The web service exception with the specific error code.
	 */
	private static KernelServicesWSFault generateErrorMessageAndLog(String errorDescription, Exception exception,
			ErrorCodes errorCode) {

		if (exception != null) {
			if (ErrorCodes.GENERAL_ERROR == errorCode) {
				logger.error(errorDescription, exception);
			} else {
				logger.info(errorDescription + "; Error code: " + errorCode);
			}
		} else {
			logger.info(errorDescription + "; Error code: " + errorCode);
		}

		return new KernelServicesWSFault(errorCode, errorDescription);

	}

	private RangeParams createRangeParams(RangeInput rangeInput) throws KernelServicesWSFault {
		RangeParams rangeParams = null;
		if (rangeInput != null) {
			Integer from;
			Integer limit;
			validateRangeInput(rangeInput);
			from = Optional.ofNullable(rangeInput.getFrom()).orElse(Constants.DEFAULT_FROM_FOR_RANGE_REQUESTS);
			limit = Optional.ofNullable(rangeInput.getLimit()).orElse(Constants.DEFAULT_LIMIT_FOR_RANGE_REQUESTS);
			rangeParams = new RangeParams(from, limit);
		}
		return rangeParams;
	}
	
	private static void validateRangeInput(RangeInput rangeInput) throws KernelServicesWSFault {
		if (rangeInput != null) {
			if (rangeInput.getFrom() != null && rangeInput.getFrom() < 0) {
				throw new KernelServicesWSFault(ErrorCodes.INVALID_RANGE, "Error, the from range value is less than 0.");
			} 
			if (rangeInput.getLimit() !=null && rangeInput.getLimit() < 1) {
				throw new KernelServicesWSFault(ErrorCodes.INVALID_RANGE, "Error, the limit range value is less than 1.");
			}			
			if(rangeInput.getLimit()!=null && rangeInput.getLimit() > Constants.MAX_LIMIT_FOR_RANGE_REQUESTS) {
				throw new KernelServicesWSFault(ErrorCodes.INVALID_RANGE, String.format("Error, the limit range value is more than [%s].",  Constants.MAX_LIMIT_FOR_RANGE_REQUESTS) );	
			}
		}
	}
	
	private JPASortingColumnInfo getSortColumnInfo(Map<String, JPAFilterColumnInfo> allowedUserPropColumns,
			OrderInput orderInput) throws KernelServicesWSFault {
		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if(allowedUserPropColumns!=null && orderInput!=null) { 
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedUserPropColumns.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw new KernelServicesWSFault(ErrorCodes.INVALID_ORDER, "sorting field [" + orderInput.getField() + "] is not allowed");
			}
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());			
		}
		return jpaSortingColumnInfo;
	}
	
	private void validateOrderInput(OrderInput orderInput, Map<String, JPAFilterColumnInfo> allowedFilters) throws KernelServicesWSFault {
		if (orderInput != null) {
			if(org.apache.commons.lang.StringUtils.isBlank(orderInput.getField())) {
				throw new KernelServicesWSFault(ErrorCodes.INVALID_ORDER, "Error, the value of order.field is empty");
			}
			if( "?".equals(orderInput.getField().trim()) || allowedFilters.get(orderInput.getField()) == null ) {
				throw new KernelServicesWSFault(ErrorCodes.INVALID_ORDER, "Error, the value of order.field is invalid");
			}
		}
	}
}