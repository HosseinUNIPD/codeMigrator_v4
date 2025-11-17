package com.kobil.ssms.kernel.logic.logic.property;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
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
import jakarta.persistence.metamodel.SingularAttribute;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelProperty;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelUserProperty;
import com.kobil.ssms.kernel.logic.entity.KernelUserProperty_;
import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.property.PropertyLogicException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;
import com.kobil.utils.ValidationUtils;

/**
 * Common property logic to manage property entities. 
 * 
 * @author Roman Trenda

 * @param <T>	The entity class used by the implementation.
 * @param <Y>	The type of the individual unique key of the implementation. 
 * @param <Z>	The key. (Currently always String.)
 *
 */
@ApplicationScoped
public abstract class PropertyLogic<T extends KernelProperty, Y, Z> {
	
	
	public static final String SQL_FUNCTION_IS_PORTAL_HAS_ACCESS = "is_portal_has_access";
	public static final String MSSQL_FUNCTION_IS_PORTAL_HAS_ACCESS = "dbo." + SQL_FUNCTION_IS_PORTAL_HAS_ACCESS;

	/**
	 * Contains crypted data. Used as result when data is encrypted or decrypted.
	 */
	public class CryptedData {

		String encryptedString;
		byte[] encryptedBinary;

		/**
		 * @param encryptedString
		 * @param encryptedBinary
		 */
		public CryptedData(String encryptedString, byte[] encryptedBinary) {
			super();
			this.encryptedString = encryptedString;
			this.encryptedBinary = encryptedBinary;
		}

		/**
		 * @return the encryptedString
		 */
		public String getCryptedString() {
			return encryptedString;
		}

		/**
		 * @param encryptedString the encryptedString to set
		 */
		public void setEncryptedString(String encryptedString) {
			this.encryptedString = encryptedString;
		}

		/**
		 * @return the encryptedBinary
		 */
		public byte[] getCryptedBinary() {
			return encryptedBinary;
		}

		/**
		 * @param encryptedBinary the encryptedBinary to set
		 */
		public void setEncryptedBinary(byte[] encryptedBinary) {
			this.encryptedBinary = encryptedBinary;
		}
	};

	private static final Logger LOGGER = LogManager.getLogger(PropertyLogic.class);

	public static final int MAX_LENGTH_PROPERTY_KEY = 32;

	public static final int MAX_LENGTH_PROPERTY_VALUE_HARDWARE = 1980;

	public static final int MAX_LENGTH_PROPERTY_VALUE_SOFTWARE = 64000;


	/**
	 * This constant exist also in ConversionUtils
	 */
	public static final int MIN_VALUE_PROPERTY_TYPE = 0;

	/**
	 * This constant exist also in ConversionUtils
	 */
	public static final int MAX_VALUE_PROPERTY_TYPE = 4;

	public static final int MIN_VALUE_PROPERTY_FLAGS = 0;

	// public static final int MAX_VALUE_PROPERTY_FLAGS = 46;
	public static final int MAX_VALUE_PROPERTY_FLAGS = 4095;

	@Inject
	EntityManager entityManager;

	@Inject
	UserSession userSession;
	
	@Inject
	TenantContext tenantCtx;
	
	@Inject
	EntityManagerProducer emp;
	
	@Inject
	LocalConfigProvider localConfigProvider;
	
	private String schema = null; 
	
	@PostConstruct
	protected void init() {
		LocalConfig localConfig = localConfigProvider.getLocalConfig();
		DatabaseConfig databaseConfig = localConfig.getDatabase();
		DatabaseTypes dbType = DatabaseTypes.valueOf(databaseConfig.getDatabaseType());
		if (dbType == DatabaseTypes.ORACLE) {
			schema = databaseConfig.getAdminName();
			
			if (schema == null || schema.length() < 1 || schema.length() > 30 ||
			schema.indexOf(' ') != -1) { throw new
			RuntimeException("rejected schema name: " + schema); }
		} else if (dbType == DatabaseTypes.MYSQL) {
			schema = databaseConfig.getDatabaseName();
		}
	}
	
	/**
	 * Encrypts property data. 
	 * 
	 * @param string	The String to be encrypted.
	 * @param binary	The binary data to be encrypted.
	 * 
	 * @return	{@link CryptedData} with the encrypted data.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.GENERAL_ERROR if the data could not be encrypted.  
	 */
	protected CryptedData encryptProperty(final String string, final byte[] binary) throws PropertyLogicException {
		byte[] encryptedBinaryValue;
		String encryptedStringValue = null;

		try {
			encryptedBinaryValue = DatabaseEncryption.encryptDbData(binary);
			// For PROPERTY_TYPE OCTETSTRING (0x00) the strValue is null
			if (string != null) {
				encryptedStringValue = Base64.encode(DatabaseEncryption.encryptDbData(string.getBytes(StandardCharsets.UTF_8)));
			}
		} catch (DatabaseDecryptionException e) {
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, "cannot encrypt device property", e);
		}

		return new CryptedData(encryptedStringValue, encryptedBinaryValue);
	}

	/**
	 * Decrypts property data. 
	 * 
	 * @param stringValue	The String to be decrypted.
	 * @param binaryValue	The binary data to be decrypted.
	 * 
	 * @return	{@link CryptedData} with the decrypted data.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.GENERAL_ERROR if the data could not be decrypted.  
	 */
	public CryptedData decryptProperty(final String stringValue, final byte[] binaryValue)
			throws PropertyLogicException {
		byte[] decryptedBinaryValue;
		String decryptedStringValue = null;

		try {
			decryptedBinaryValue = DatabaseEncryption.decryptDbData(binaryValue);
			// For PROPERTY_TYPE OCTETSTRING (0x00) the strValue is null
			if (stringValue != null) {
				decryptedStringValue = new String(DatabaseEncryption.decryptDbData(Base64.decode(stringValue)), "UTF-8");
			}
		} catch (UnsupportedEncodingException e) {
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, "property", e);
		} catch (DatabaseDecryptionException e) {
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, "property", e);
		} catch (CorruptedCodeException e) {
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR, "property", e);
		}

		return new CryptedData(decryptedStringValue, decryptedBinaryValue);
	}

	/**
	 * Checks whether the encrypt flag is set. 
	 * 
	 * @param flags	The flags to be checked.
	 * 
	 * @return	True, if the encrypt flag is set, else false.
	 */
	public static boolean isEncryptPropertyValue(final int flags) {
		BigInteger flagsBi = BigInteger.valueOf(flags);
		byte[] flagsByte = flagsBi.toByteArray();
		if ((flagsByte[flagsByte.length - 1] & PropertyFlags.VALUE_ENCRYPTED.getKey()) == PropertyFlags.VALUE_ENCRYPTED
				.getKey()) {
			return true;
		}

		return false;
	}

	/**
	 * Checks whether the unique to user flag is set. 
	 * 
	 * @param flags	The flags to be checked.
	 * 
	 * @return	True, if the unique to user flag is set, else false.
	 */
	public static boolean isUniqueToUser(final int flags) {
		BigInteger ksFlagsBi = BigInteger.valueOf(flags);
		byte[] ksFlagsBa = ksFlagsBi.toByteArray();
		if ((ksFlagsBa[ksFlagsBa.length - 1] & PropertyFlags.UNIQUE_TO_USER.getKey()) == PropertyFlags.UNIQUE_TO_USER
				.getKey()) {
			return true;
		}

		return false;
	}

	/**
	 * Checks whether the readonly flag is set. 
	 * 
	 * @param flags	The flags to be checked.
	 * 
	 * @return	True, if the readonly flag is set, else false.
	 */
	public static boolean isReadOnly(final int flags) {
		BigInteger ksFlagsBi = BigInteger.valueOf(flags);
		byte[] ksFlagsBa = ksFlagsBi.toByteArray();
		if ((ksFlagsBa[ksFlagsBa.length - 1] & PropertyFlags.READ_ONLY.getKey()) == PropertyFlags.READ_ONLY.getKey()) {
			return true;
		}

		return false;
	}

	public static boolean testPropertyFlag(final int flags, PropertyFlags propertyFlags) {
		int key = (propertyFlags.getKey());
		return (flags & key) == key;
	}

	public static boolean testPropertyFlagWithMask(final int flags, int mask, PropertyFlags propertyFlags) {
		int key = (propertyFlags.getKey());
		int cutOut = flags & mask;
		return (cutOut == key);
	}

	public static boolean testSyncFlag(final int flags) {
		return testPropertyFlagWithMask(flags,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SYNCHRONIZE_FROM_SSMS);
	}

	public static boolean testCachePolicySyncFromSDK(final int flags) {
		return testPropertyFlagWithMask(flags,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SYNCHRONIZE_FROM_SDK);
	}

	public static boolean testCachePolicySDKCacheOnly(final int flags) {
		return testPropertyFlagWithMask(flags,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.SDK_CACHE_ONLY);
	}

	public static boolean testCachePolicyNoCaching(final int flags) {
		return testPropertyFlagWithMask(flags,
				PropertyFlagMask.CACHE_POLICY_CACHE.getKey(), PropertyFlags.NONE);
	}
	
	public static boolean testPropertyInKeystorage(final int flags) {
		return testPropertyFlag(flags, PropertyFlags.IN_KEYSTORAGE);
	}
	
	public static boolean testPropertyReadOnly(final int flags) {
		return testPropertyFlag(flags, PropertyFlags.READ_ONLY);
	}
	
	public static boolean testConfidentialFlag(final int flags) {
		return testPropertyFlagWithMask(flags,
				PropertyFlagMask.CONFIDENTIAL.getKey(), PropertyFlags.CONFIDENTIAL);
	}

	public static boolean testPortalHasAccess(final int flags) {
		if (testPropertyFlagWithMask(flags,	PropertyFlagMask.APP_PORTAL_ACCESS.getKey(), PropertyFlags.ACCESS_ALL) == true) {
			return true;
		}
		if (testPropertyFlagWithMask(flags,	PropertyFlagMask.APP_PORTAL_ACCESS.getKey(), PropertyFlags.ACCESS_NO_APP) == true) {
			return true;
		}
		return false;
	}

	/**
	 * Validates the key. 
	 * 
	 * @param key	The key to be checked.
	 * 
	 * @throws PropertyLogicException
	 * 				 PropertyLogicException.KEY_INVALID	if the key is invalid.
	 */
	protected static void validateKey(final String key) throws PropertyLogicException {
		try {
			ValidationUtils.validateNonEmptyString(key, "key must not be null or empty");
		} catch (IllegalArgumentException e) {
			throw new PropertyLogicException(ErrorCode.KEY_INVALID, "invalid key");
		}

		if (key.trim().length() > MAX_LENGTH_PROPERTY_KEY) {
			throw new PropertyLogicException(ErrorCode.KEY_INVALID, "key length (" + key.trim().length()
					+ ") exceeds: " + MAX_LENGTH_PROPERTY_KEY);
		}
	}

	/**
	 * Validates the flags. 
	 * 
	 * @param flags	The flags to be checked.
	 * 
	 * @throws PropertyLogicException 
	 * 				 PropertyLogicException.FLAGS_INVALID	if the flags are invalid.
	 */
	protected static void validateFlags(final int flags) throws PropertyLogicException {
		try {
			ValidationUtils.validateRange(flags, MIN_VALUE_PROPERTY_FLAGS, MAX_VALUE_PROPERTY_FLAGS,
					"flags is out of range");
		} catch (IllegalArgumentException e) {
			throw new PropertyLogicException(ErrorCode.FLAGS_INVALID, "invalid flags. out of range.");
		}
	}

	/**
	 * Validates the type. 
	 * 
	 * @param type	The type to be checked.
	 * 
	 * @throws PropertyLogicException 
	 * 				 PropertyLogicException.TYPE_INVALID	if the type is invalid.
	 */

	protected static void validateType(final short type) throws PropertyLogicException {
		try {
			ValidationUtils.validateRange(type, MIN_VALUE_PROPERTY_TYPE, MAX_VALUE_PROPERTY_TYPE,
					"type is out of range");
		} catch (IllegalArgumentException e) {
			throw new PropertyLogicException(ErrorCode.TYPE_INVALID, "invalid type. out of range.");
		}
	}

	/**
	 * Validates the binary value. 
	 * 
	 * @param binaryValue	The binary value to be checked.
	 * 
	 * @throws PropertyLogicException 
	 * 				 PropertyLogicException.BINARY_VALUE_INVALID	if the binary is invalid.
	 */
	protected static void validateBinaryValue(final byte[] binaryValue) throws PropertyLogicException {
		try {
			ValidationUtils.validateNotNull(binaryValue, "binaryValue must not be null");
		} catch (IllegalArgumentException e) {
			throw new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "invalid binary. must not be null.");
		}
	}

	/**
	 * Validates the property data.
	 *  
	 * @param key			The key to be checked.
	 * @param flags			The flags to be checked.
	 * @param type			The type to be checked.
	 * @param binaryValue 	The binary value to be checked.
	 * 
	 * @throws PropertyLogicException 
	 * 				 PropertyLogicException.KEY_INVALID				if the key is invalid.
	 * 				 PropertyLogicException.FLAGS_INVALID			if the flags are invalid.
	 * 				 PropertyLogicException.TYPE_INVALID			if the type is invalid.
	 * 				 PropertyLogicException.BINARY_VALUE_INVALID	if the binary is invalid.
	 */
	protected static void validateProperty(final String key, final int flags, final short type, final byte[] binaryValue)
			throws PropertyLogicException {

		validateKey(key);

		validateFlags(flags);

		validateType(type);

		validateBinaryValue(binaryValue);
	}

	public static Predicate getPredicateForPropertyList(CriteriaBuilder cb, Predicate rolePredicate, Predicate whereCond) {
		Predicate predicate = null;
		
		if (whereCond != null) {
			if (rolePredicate != null) {
				predicate = cb.and(rolePredicate, whereCond);
			}
			else {
				predicate = whereCond;
			}
		}
		else {
			if (rolePredicate != null) {
				predicate = rolePredicate;
			}
		}
		return predicate;
	}

	/**
	 * Gets the property for the given unique keys. 
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * 
	 * @return	The property.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.REQUESTED_PROPERTY_NOT_FOUND	if the property was not found.
	 */
	public T getProperty(final Y uk1, final Z key) throws PropertyLogicException {
		return getPropertyImpl(uk1, key);
	}

	public T getProperty_NoException(final Y uk1, final Z key) throws PropertyLogicException {
		return getPropertyImpl_NoException(uk1, key);
	}

	@SuppressWarnings("unchecked")
	protected T getProperty_NoException(final Class<T> clazz, final SingularAttribute<? super T, Y> attributeUK1, final Y uk1,
										final SingularAttribute<? super T, Z> attributekey, final Z key, final String queryRegion)
					throws PropertyLogicException {

		validateUniqueKeyImpl(uk1, key);

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<T> cQuery = cb.createQuery(clazz);
		Root<T> root = cQuery.from(clazz);

		cQuery.select(root);
		
		Class<Y> parameterClass = (Class<Y>) uk1.getClass();
		ParameterExpression<Y> parameterUK1 = cb.parameter(parameterClass);
		Predicate predicate1 = cb.equal(root.get(attributeUK1), parameterUK1);
		Predicate predicate2 = cb.equal(root.get(attributekey), key);
		Predicate predicate3 = cb.equal(root.get((SingularAttribute<? super T, Y>) KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(predicate1, predicate2, predicate3));

		T property = null;
		
		TypedQuery<T> typedQuery = entityManager.createQuery(cQuery);
		
		typedQuery.setParameter(parameterUK1, uk1);
		
		try {
			// get the data
			property = typedQuery.setHint("org.hibernate.cacheable", true)
					.setHint("org.hibernate.cacheRegion", queryRegion).getSingleResult();

		} catch (NoResultException e) {
		}

		return property;
	}

	protected T getProperty(final Class<T> clazz, final SingularAttribute<? super T, Y> attributeUK1, final Y uk1,
			final SingularAttribute<? super T, Z> attributekey, final Z key, final String queryRegion)
			throws PropertyLogicException {

		T property = getProperty_NoException(clazz, attributeUK1, uk1, attributekey, key, queryRegion);

		if (property == null) {
			throw new PropertyLogicException(ErrorCode.REQUESTED_PROPERTY_NOT_FOUND, "requested property not found");
		}

		if (isEncryptPropertyValue(property.getFlags()) && !property.isDecrypted()) {
			CryptedData decryptedData = decryptProperty(property.getStrValue(), property.getBinaryValue());
			property.setDecryptedValuesAndAnswer(decryptedData.getCryptedBinary());
		}
		return property;
	}

	@SuppressWarnings("unchecked")
	protected RangeResponse<T> getProperties(final Class<T> clazz, final SingularAttribute<? super T, Y> attributeUK1,
			final Y uk1, final String queryRegion, final SingularAttribute<? super T, Integer> attributeFlags, 
			RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo) throws PropertyLogicException {
		
		Integer limit = null;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}
		
		RangeResponse<T> rangeResult = new RangeResponse<>();
		
		List<Predicate> predicates = new ArrayList<>();
		
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<T> cQuery = cb.createQuery(clazz);
		Root<T> root = cQuery.from(clazz);

		cQuery.select(root);
		
		Class<Y> parameterClass = (Class<Y>) uk1.getClass();
		ParameterExpression<Y> parameterUK1 = cb.parameter(parameterClass);		
		predicates.add(cb.equal(root.get(attributeUK1), parameterUK1));
		
		// call the database function "is_portal_has_access"
		String portalAccessFuncName = (schema != null ? schema+"." : "") + SQL_FUNCTION_IS_PORTAL_HAS_ACCESS;
		if (DatabaseTypes.MSSQL == emp.getDBMSType()) {
			portalAccessFuncName = MSSQL_FUNCTION_IS_PORTAL_HAS_ACCESS;
		}

		predicates.add(cb.isTrue( cb.function(portalAccessFuncName, Boolean.class, root.get(attributeFlags))) );

		cQuery.where(cb.and(predicates.toArray(new Predicate[0])));
		
		if(orderColumnInfo != null) {
			Expression<?>  expression = JPAFilterFactory.getExpression(root, orderColumnInfo);
			if (orderColumnInfo.isAscending()) {
				cQuery.orderBy(cb.asc(expression));
			} else {
				cQuery.orderBy(cb.desc(expression));
			}
		} 
		
		TypedQuery<T> typedQuery = entityManager.createQuery(cQuery);
		
		typedQuery.setParameter(parameterUK1, uk1);
		if( rangeParams !=null) {
			typedQuery.setFirstResult(rangeParams.getFrom());
			typedQuery.setMaxResults(limit + 1);
		}		

		try {
			// get the data
			List<T> properties = typedQuery
					.setHint("org.hibernate.cacheable", true)
					.setHint("org.hibernate.cacheRegion", queryRegion)
					.getResultList();			
			
			if( rangeParams !=null && properties != null && properties.size() > limit) {
				rangeResult.setMoreExist(true);
				properties.remove(limit.intValue());
			}

			for (T property : properties) {
				if (isEncryptPropertyValue(property.getFlags()) && !property.isDecrypted()) {
					CryptedData decryptedData = decryptProperty(property.getStrValue(), property.getBinaryValue());
					property.setDecryptedValuesAndAnswer(decryptedData.getCryptedBinary());
				}
			}

			rangeResult.setValues(properties);
		} catch (NoResultException e) {

		}
		return rangeResult;
	}

	/**
	 * Removes a property
	 *  
	 * @param uk1	The first unique key.
	 * @param key	The second unique key.
	 *  
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.REQUESTED_PROPERTY_NOT_FOUND	if the property was not found.
	 */
	@Transactional
	public void removeProperty(final Y uk1, final Z key) throws PropertyLogicException {

		T property = getPropertyImpl(uk1, key);

		if (property == null) {
			throw new PropertyLogicException(ErrorCode.REQUESTED_PROPERTY_NOT_FOUND, "requested property not found");
		}

		entityManager.remove(property);
	}

	/**
	 * Stores or updates a property.
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * @param expiresOn		The expiration date.
	 * @param flags			The flags.
	 * @param type			The type.
	 * @param binaryValue	The binary value.
	 * @param strValue		The string value.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.PROPERTY_IS_READONLY	if the property to be updated is read only.
	 */
	@Transactional
	public T storeOrUpdateProperty(final Y uk1, final Z key, final Date expiresOn, final int flags, final short type,
			final byte[] binaryValue, final String strValue) throws PropertyLogicException {
		try {
			if (propertyExists(uk1, key)) {
				return updateProperty(uk1, key, expiresOn, flags, type, binaryValue, strValue);
			}
			return storeProperty(uk1, key, expiresOn, flags, type, binaryValue, strValue);
		} catch (PersistenceException e) {
			if (e.getCause() != null && e.getCause().getMessage().contains("Duplicate entry")) {
				return updateProperty(uk1, key, expiresOn, flags, type, binaryValue, strValue);
			}
			throw new PropertyLogicException(ErrorCode.GENERAL_ERROR,
					"Storing of property[" + uk1 + "] with value[" + strValue + "] was not successfull.", e);
		}
	}

	/**
	 * Stores a property.
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * @param expiresOn		The expiration date.
	 * @param flags			The flags.
	 * @param type			The type.
	 * @param binaryValue	The binary value.
	 * @param strValue		The string value.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.PROPERTY_ALREADY_EXIST	if the property exists already.
	 */
	@Transactional
	public T storeProperty(final Y uk1, final Z key, final Date expiresOn, final int flags, final short type,
			final byte[] binaryValue, final String strValue) throws PropertyLogicException {

		validatePropertyImpl(uk1, key, flags, type, binaryValue);

		if (propertyExists(uk1, key)) {
			throw new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "property with key [" + uk1 + "," + key
					+ "] already exist.");
		}

		T property = createPropertyImpl(uk1, key, expiresOn, flags, type, binaryValue, strValue);

		if (isEncryptPropertyValue(flags)) {
			CryptedData encryptedData = encryptProperty(null, property.getBinaryValue());
			property.setStrValue(null);
			property.setBinaryValue(encryptedData.getCryptedBinary());
		}

		entityManager.persist(property);
		return property;
	}

	/**
	 * Updates a property.
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * @param expiresOn		The expiration date.
	 * @param flags			The flags.
	 * @param type			The type.
	 * @param binaryValue	The binary value.
	 * @param strValue		The string value.
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.REQUESTED_PROPERTY_NOT_FOUND	if the property does not exist.
	 * 					PropertyLogicException.PROPERTY_IS_READONLY	if the property to be updated is read only.
	 */
	@Transactional
	public T updateProperty(final Y uk1, final Z key, final Date expiresOn, final int flags, final short type,
			final byte[] binaryValue, final String strValue) throws PropertyLogicException {

		validatePropertyImpl(uk1, key, flags, type, binaryValue);

		T property = getProperty(uk1, key);

		if (property == null) {
			throw new PropertyLogicException(ErrorCode.REQUESTED_PROPERTY_NOT_FOUND, "property with key [" + uk1 + ","
					+ key + "] does not exist.");
		}

		if (isReadOnly(property.getFlags())) {
			throw new PropertyLogicException(ErrorCode.PROPERTY_READ_ONLY, "property with key [" + uk1 + "," + key
					+ "] is read only.");
		}

		property.setType(type);
		property.setExpiresOn(expiresOn);

		if (isEncryptPropertyValue(property.getFlags())) {
			CryptedData encryptedData = encryptProperty(strValue, binaryValue);
			property.setStrValue(null); // encrypted value must store null to strValue
			property.setBinaryValue(encryptedData.getCryptedBinary());
		} else {
			property.setStrValue(strValue);
			property.setBinaryValue(binaryValue);
		}

		return property;
	}

	public List<KernelUserProperty> getKernelUserPropertyByKey(final String key) {

		// Annotation: The code was copied and slightly improved from MS8 (com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic.getKernelUserProperty(String, String)).
		// It was agreed not to change too much, even the code is bad.
		
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<KernelUserProperty> cq = cb.createQuery(KernelUserProperty.class);
		Root<KernelUserProperty> root = cq.from(KernelUserProperty.class);
		cq.select(root);

		Predicate predKey = cb.equal(root.get(KernelUserProperty_.key), key);
		Predicate predTenant = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cq.where(cb.and(predKey, predTenant));

		/*
		 * SELECT with comparing binary values (BLOB) is not supported by ORACLE.
		 * Therefore we only search the key!
		 */
		TypedQuery<KernelUserProperty> typedQuery = entityManager.createQuery(cq);
		return typedQuery.getResultList();
	}

	/**
	 * Checks if a property exists.
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * 
	 * @return	true, if the property was found, else false.
	 */
	public boolean propertyExists(final Y uk1, final Z key) {
		try {
			return doesPropertyExists(uk1, key);
		} catch (PropertyLogicException e) {
			LOGGER.error("An error occurred when trying to get the property for key[" + key + "]");
		}
		return false;
	}

	/**
	 * Has to call the getProperty method of this class and set the correct parameters for the implementing class. 
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * 
	 * @return
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.REQUESTED_PROPERTY_NOT_FOUND	if the property was not found.
	 */
	protected abstract T getPropertyImpl(final Y uk1, final Z key) throws PropertyLogicException;

	
	protected abstract T getPropertyImpl_NoException(final Y uk1, final Z key) throws PropertyLogicException;

	/**
	 * Retrieves all properties for the given Id (groupId or userId).
	 * 
	 * @param Id of respective property type (groupId or userId)
	 * @return list of property entities.
	 * @throws PropertyLogicException
	 */
	public abstract RangeResponse<T> getProperties(Y uid, RangeParams rangeParams, JPASortingColumnInfo orderColumnInfo) throws PropertyLogicException;

	/**
	 * Checks with a select count if the property is in the database. 
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * 
	 * @return
	 * 
	 * @throws PropertyLogicException
	 * 					PropertyLogicException.REQUESTED_PROPERTY_NOT_FOUND	if the property was not found.
	 */
	protected abstract boolean doesPropertyExists(final Y uk1, final Z key) throws PropertyLogicException;

	/**
	 * Creates a property which belongs to the implementing class.
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * @param expiresOn		The expiration date.
	 * @param flags			The flags.
	 * @param type			The type.
	 * @param binaryValue	The binary value.
	 * @param strValue		The string value.
	 * 
	 * @return	The created property.
	 */
	protected abstract T createPropertyImpl(final Y groupId, final Z key, final Date expiresOn, final int flags,
			final short type, final byte[] binaryValue, final String strValue);

	/**
	 * Validates the unique key of the implementing class. 
	 * 
	 * @param uk1			The first unique key.
	 * @param key			The second unique key.
	 * 
	 * @throws PropertyLogicException
	 */
	protected abstract void validateUniqueKeyImpl(final Y uk1, final Z key) throws PropertyLogicException;

	/**
	 * Validates the property data of the implementing class.
	 * 
	 * @param uk1			The first unique key (individual per implementation).
	 * @param key			The second unique key (property key).
	 * @param flags			The flags.
	 * @param type			The type.
	 * @param binaryValue	The binary value.
	 * 
	 * @throws PropertyLogicException
	 */
	protected abstract void validatePropertyImpl(final Y uk1, final Z key, final int flags, final short type,
			byte[] binaryValue) throws PropertyLogicException;
}
