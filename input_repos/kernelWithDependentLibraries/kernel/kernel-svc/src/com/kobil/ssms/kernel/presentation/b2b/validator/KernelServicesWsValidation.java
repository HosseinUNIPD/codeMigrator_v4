package com.kobil.ssms.kernel.presentation.b2b.validator;

import java.text.ParseException;

import javax.persistence.EntityManager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Element;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.property.MiniPropertyOwner;
import com.kobil.ssms.kernel.logic.property.PropertyLogic;
import com.kobil.ssms.kernel.logic.property.PropertyType;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.KernelServicesWSFault;
import com.kobil.ssms.kernel.presentation.b2b.KrnProperty;
import com.kobil.utils.ConversionUtils;
import com.kobil.utils.ValidationUtils;

/**
 * @author Joachim Frank
 *
 */
public class KernelServicesWsValidation {
	public static final String DISPLAY_MESSAGE_FAILED = "DisplayMessage to client failed: ";
	public static final String START_TRANSACTION_FAILED = "StartTransaction failed: ";
	public static final String CANCEL_TRANSACTION_FAILED = "CancelTransaction failed: ";
	public static final String GET_TRANSACTION_RESULT_FAILED = "GetTransactionResult failed: ";
	private static final Logger logger = LogManager.getLogger(KernelServicesWsValidation.class);

	public static void validateNotNull(String parameter, String parameterName, EntityManager em) throws KernelServicesWSFault {
		// Validate the input data.
		if (ValidationUtils.checkNullOrEmpty(parameter)) {
			String message = "Error, the '" + parameterName + "' is null or empty.";
			logger.debug(message);
			throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
		}
	}

	public static void validateKey(final String key) throws KernelServicesWSFault {
		if (key == null || key.trim().isEmpty() || key.trim().length() > Constants.MAX_LENGTH_PROPERTY_KEY) {
			String message = "key is invalid: " + (key == null ? "null" : key);
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.KEY_INVALID, message);
		}
		
		checkAllowedASCII(key);
	}

	public static void validateKeyWithoutNullEmpty(final String key) throws KernelServicesWSFault {
		if (key.trim().length() > Constants.MAX_LENGTH_PROPERTY_KEY) {
			String message = "key is invalid: " + key;
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.KEY_INVALID, message);
		}

		checkAllowedASCII(key);
	}

	/**
	 * Ensures, that a string only contains allowed ASCII characters.
	 * 
	 * @param value
	 *            The string to be checked. If null, nothing will be done.
	 * 
	 * @throws KernelServicesWSFault
	 *             ErrorCodes.INVALID_CHARACTERS if the string contains invalid characters.
	 */

	private static void checkAllowedASCII(final String value) throws KernelServicesWSFault {
		for (byte valueByte : value.getBytes()) {
			if (valueByte < 32 || valueByte > 126) {
				String message = "Property key contains invalid characters: " + value;
				logger.info(message);
				throw new KernelServicesWSFault(ErrorCodes.INVALID_CHARACTERS, message);
			}
		}
	}

	public static void validateBinaryValue(byte[] binaryValue) throws KernelServicesWSFault {
		
		// #34659: When properties are set, we should check, that the length does not exceed the database's
		// restrictions. These restrictions are uncertain and are ignored here.

		if (binaryValue == null || binaryValue.length < 1) {
			String message = "binary value is invalid.";
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.BINARY_VALUE_INVALID, message);
		}
	}
	
	public static void validateStringValue(String stringValue) throws KernelServicesWSFault {

		if (stringValue == null || stringValue.isEmpty()) {
			String message = "string value is invalid.";
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.BINARY_VALUE_INVALID, message); // TODO JF: BINARY_VALUE_INVALID is not a good errorCode here, but we are not allowed to change the SOAP-interface ??
		}
	}

	/**
	 * Checks if id of the property is correctly set.
	 *
	 * @param id
	 *            The passed id must not be null and must be of class String or org.w3c.dom.Element. The string must not be empty.
	 * 
	 * @throws KernelServicesWSFault
	 *             ErrorCodes.PARAMETER_INVALID if something is wrong with a passed parameter<br>
	 *             ErrorCodes.GENERAL_ERROR if an internal error occurs. <br>
	 */
	@SuppressWarnings("restriction")
	public static String checkAndGetId(final Object id) throws KernelServicesWSFault {
		if (id == null) {
			logger.info("PropertyId is null");
			throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, "PropertyId is null");
		}

		String stringId;
		if (id instanceof String) {
			stringId = (String)id;
		} else if (id instanceof Element) {
			if (((Element) id).getFirstChild() == null) {
				String message = "PropertyId (String) is empty";
				logger.info(message);
				throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
			}

			stringId = ((Element) id).getFirstChild().getNodeValue();
		} else {
			String message = "Id type does not match owner. Expected String but got " + id.getClass().getName();
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
		}

		if (stringId == null || stringId.trim().isEmpty()) {
			String message = "PropertyId (String) is empty";
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
		}

		return stringId;
	}

	/**
	 * Checks if propertyOwner is correctly set.
	 *
	 * @param owner
	 *            The {@link MiniPropertyOwner} of a property.
	 * @throws KernelServicesWSFault
	 *             ErrorCodes.UNKNOWN_OWNER_TYPE if the owner type is null<br>
	 */
	public static void checkOwner(MiniPropertyOwner owner) throws KernelServicesWSFault {
		if (owner == null) {
			logger.info("PropertyOwner must not be null");
			throw new KernelServicesWSFault(ErrorCodes.UNKNOWN_OWNER_TYPE, "PropertyOwner must not be null");
		}

		switch (owner) {
		case OWNER_GROUP:
		case OWNER_USER:
			return;
		default:
			String message = "Property owner cannot be resolved: " + owner.name();
			logger.error(message);
			throw new KernelServicesWSFault(ErrorCodes.GENERAL_ERROR, message);
		}
	}

	public static void validatePropertyParams(int flags, short type, byte[] binaryValue) throws KernelServicesWSFault {

		if (flags < PropertyLogic.MIN_VALUE_PROPERTY_FLAGS || flags > PropertyLogic.MAX_VALUE_PROPERTY_FLAGS) {
			String message = "flag is invalid: " + flags;
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.FLAG_INVALID, message);
		}

		if (type < PropertyLogic.MIN_VALUE_PROPERTY_TYPE || type > PropertyLogic.MAX_VALUE_PROPERTY_TYPE) {
			String message = "type is invalid: " + type;
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.TYPE_INVALID, message);
		}

		validateBinaryValue(binaryValue);

		/**
		 * Integer
		 */
		if (type == PropertyType.INTEGER.getKey() && binaryValue.length != 4) {
			String message = "binary value is invalid.";
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.BINARY_VALUE_INVALID, message);
		}

		/**
		 * Date
		 */
		if (type == PropertyType.DATE.getKey()) {
			try {
				ConversionUtils.calculateStringValue(type, binaryValue);
//			} catch (UnsupportedEncodingException e) {
//				String message = "internal error";
//				logger.warn(message, e);
//				throw new KernelServicesWSFault(ErrorCodes.GENERAL_ERROR, message);
			} catch (ParseException e) {
				String message = "binary value is invalid";
				logger.info(message);
				throw new KernelServicesWSFault(ErrorCodes.BINARY_VALUE_INVALID, message);
			}
		}
	}

	/**
	 * Check and refuse invalid property flag combinations
	 * <br>code was copied from MS7++-AsmServicesWs.validatePropertyFlags(AstProperty)
	 * @param krnProperty
	 * @throws KernelServicesWSFault
	 */
	public static void validatePropertyFlags(KrnProperty krnProperty) throws KernelServicesWSFault {

		int flags = krnProperty.getFlags();
		boolean readOnly = PropertyLogic.testPropertyReadOnly(flags);
		boolean cachePolicySyncFromSdk = PropertyLogic.testCachePolicySyncFromSDK(flags);
		boolean cachePolicySdkCacheOnly = PropertyLogic.testCachePolicySDKCacheOnly(flags);
		boolean cachePolicyNoCaching = PropertyLogic.testCachePolicyNoCaching(flags);
		boolean isUniqueToUser = PropertyLogic.isUniqueToUser(flags);

		if (readOnly) {
			if (cachePolicySyncFromSdk) {
				String message = "A read-only property must not have the CACHE_POLICY of value 'SYNCHRONIZE_FROM_SDK'";
				logger.info(message);
				throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
			}

			if (cachePolicySdkCacheOnly) {
				String message = "A read-only property must not have the CACHE_POLICY of value 'SDK_CACHE_ONLY'";
				logger.info(message);
				throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
			}
		}

		if (cachePolicySdkCacheOnly) {
			String id = (krnProperty.getOwner() == MiniPropertyOwner.OWNER_USER ? "user" : "group");
			String message = "A " + id + " property must not have a CACHE_POLICY of value 'SDK_CACHE_ONLY'";
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
		}

		if (cachePolicyNoCaching && PropertyLogic.testPropertyInKeystorage(flags)) {
			String message = "A combination of the CACHE_POLICY value 'NO_CACHING' and the IN_KEYSTORAGE flag is invalid";
			logger.info(message);
			throw new KernelServicesWSFault(ErrorCodes.PARAMETER_INVALID, message);
		}

		if (isUniqueToUser) {
			logger.info("The flag UNIQUE_TO_USER is not applicable to user/group properties. It will be ignored.");
		}
	}
}
