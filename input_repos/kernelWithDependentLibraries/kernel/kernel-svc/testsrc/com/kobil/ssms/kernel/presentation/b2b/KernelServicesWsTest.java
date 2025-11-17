package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.jws.WebMethod;
import javax.persistence.PersistenceException;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic;
import com.kobil.ssms.kernel.logic.property.MiniPropertyOwner;
import com.kobil.ssms.kernel.logic.property.PropertyFlags;
import com.kobil.ssms.kernel.logic.property.PropertyLogic;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException.ErrorCode;
import com.kobil.ssms.kernel.logic.property.PropertyType;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.KernelServicesWSFault;
import com.kobil.ssms.kernel.presentation.b2b.validator.KernelServicesWsValidation;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link KernelServicesWs}.
 * 
 * @author Markus Alberstadt / Joachim Frank
 *
 */
public class KernelServicesWsTest {

	@Test
	public void getProperty_ParameterFailures() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		//----------------------
		// case: PropertyParam is null
		try {
			kernelServicesWs.getProperty(null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is null
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setKey(null);
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is empty (after trimming)
		propertyParam.setKey("   ");
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is too long (more than com.kobil.ssms.kernel.Constants.MAX_LENGTH_PROPERTY_KEY = 32)
		propertyParam.setKey("012345678901234567890123456789123");
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key contains invalid character
		propertyParam.setKey("key\ntest");
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.INVALID_CHARACTERS, e.getErrorCode());
		}

		//----------------------
		// case: owner is null
		propertyParam.setKey("correctPropertykey");
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.UNKNOWN_OWNER_TYPE, e.getErrorCode());
		}

		//----------------------
		// case: id is null
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: id is empty String
		propertyParam.setId("");
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		// I was not able to create tests with an object com.sun.org.apache.xerces.internal.dom.ElementNSImpl.
	}

	@Test
	public void getProperty_kernelSvcPropertyLogic_throws_Exception() throws Exception {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setKey("correctPropertykey");
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		propertyParam.setId("userName");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(new PersistenceException("test")).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelProperty(any(String.class), any(String.class), any(MiniPropertyOwner.class));
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void getProperty_kernelSvcPropertyLogic_throws_PropertyLogicExceptionWithErrorCodeNotFromB2B() throws Exception {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setKey("correctPropertykey");
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		propertyParam.setId("userName");
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
		.getKernelProperty(any(String.class), any(String.class), any(MiniPropertyOwner.class));
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void getProperty_kernelSvcPropertyLogic_throws_PropertyLogicException() throws Exception {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setKey("correctPropertykey");
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		propertyParam.setId("userName");
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
		.getKernelProperty(any(String.class), any(String.class), any(MiniPropertyOwner.class));
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void getProperties_ParameterFailures() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		//----------------------
		// case: PropertyParam is null
		try {
			kernelServicesWs.getProperties(null, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		PropertyParam propertyParam = new PropertyParam();
		//----------------------
		// case: owner is null
		propertyParam.setOwner(null);
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.UNKNOWN_OWNER_TYPE, e.getErrorCode());
		}

		//----------------------
		// case: id is null
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: id is empty String
		propertyParam.setId("");
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		propertyParam.setId("userName");
		// when key is set, it will get validated
		//----------------------
		// case: key is too long (more than com.kobil.ssms.kernel.Constants.MAX_LENGTH_PROPERTY_KEY = 32)
		propertyParam.setKey("012345678901234567890123456789123");
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key contains invalid character
		propertyParam.setKey("key\ntest");
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.INVALID_CHARACTERS, e.getErrorCode());
		}
	}

	@Test
	public void getProperties_kernelSvcPropertyLogic_throws_Exception() throws Exception {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		propertyParam.setId("userName");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(new PersistenceException("test")).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperties(any(String.class), any(String.class), any(RangeParams.class), any());
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void getProperties_kernelSvcPropertyLogic_throws_PropertyLogicExceptionWithErrorCodeNotFromB2B() throws Exception {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		propertyParam.setId("userName");
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperties(any(String.class), any(String.class), any(RangeParams.class), any());
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void getProperties_kernelSvcPropertyLogic_throws_PropertyLogicException() throws Exception {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setOwner(MiniPropertyOwner.OWNER_USER);
		propertyParam.setId("userName");
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperties(any(String.class), any(String.class), any(RangeParams.class), any());
		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_ParameterFailures_Key_Owner_Id() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		//----------------------
		// case: KrnProperty is null
		try {
			kernelServicesWs.setProperty(null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is null
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey(null);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is empty (after trimming)
		krnProperty.setKey("   ");
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is too long (more than com.kobil.ssms.kernel.Constants.MAX_LENGTH_PROPERTY_KEY = 32)
		krnProperty.setKey("012345678901234567890123456789123");
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key contains invalid character
		krnProperty.setKey("key\ntest");
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.INVALID_CHARACTERS, e.getErrorCode());
		}

		//----------------------
		// case: owner is null
		krnProperty.setKey("correctPropertykey");
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.UNKNOWN_OWNER_TYPE, e.getErrorCode());
		}

		//----------------------
		// case: id is null
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: id is empty String
		krnProperty.setId("");
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_ParameterFailures_Flags_Type_BinaryValue() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");

		//----------------------
		// case: flags smaller than minimum
		krnProperty.setFlags(PropertyLogic.MIN_VALUE_PROPERTY_FLAGS - 1);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.FLAG_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: flags exceeds maximum
		krnProperty.setFlags(PropertyLogic.MAX_VALUE_PROPERTY_FLAGS + 1);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.FLAG_INVALID, e.getErrorCode());
		}

		krnProperty.setFlags(PropertyFlags.CONFIDENTIAL.getKey());
		//----------------------
		// case: type smaller than minimum
		krnProperty.setType((short) (PropertyLogic.MIN_VALUE_PROPERTY_TYPE - 1));
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.TYPE_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: type exceeds maximum
		krnProperty.setType((short) (PropertyLogic.MAX_VALUE_PROPERTY_TYPE + 1));
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.TYPE_INVALID, e.getErrorCode());
		}

		krnProperty.setType((short) PropertyType.INTEGER.getKey());
		//----------------------
		// case: binary is null
		krnProperty.setBinaryValue(null);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: binary is empty
		krnProperty.setBinaryValue(new byte[] {});
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_ParameterFailures_InvalidInteger() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		krnProperty.setFlags(PropertyFlags.NONE.getKey());
		krnProperty.setType((short) PropertyType.INTEGER.getKey());

		//----------------------
		// case: binary has invalid length of 3
		byte[] binaryValueInt = new byte[] { 1, 2, 3 };
		krnProperty.setBinaryValue(binaryValueInt);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
		
		// TODO it must be discussed with ML, whether this should be treated as an error
		//----------------------
		// case: binary has invalid length of 5
		binaryValueInt = new byte[] { 1, 2, 3, 4, 5 };
		krnProperty.setBinaryValue(binaryValueInt);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_ParameterFailures_InvalidDate() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		krnProperty.setFlags(PropertyFlags.NONE.getKey());
		krnProperty.setType((short) PropertyType.DATE.getKey());

		// ----------------------
		// case: binary has invalid length of 3
		byte[] binaryValueDate = new byte[] { 1, 2, 3 };
		krnProperty.setBinaryValue(binaryValueDate);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_ParameterFailures_PropertyFlagsCombinations() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		krnProperty.setType((short) PropertyType.INTEGER.getKey());
		krnProperty.setBinaryValue(new byte[] { 1, 2, 3, 4 });

		// ----------------------
		// case: read-only property must not have the CACHE_POLICY of value 'SYNCHRONIZE_FROM_SDK'
		krnProperty.setFlags(PropertyFlags.READ_ONLY.getKey() | PropertyFlags.SYNCHRONIZE_FROM_SDK.getKey());
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}
		
		// ----------------------
		// case: read-only property must not have the CACHE_POLICY of value 'SDK_CACHE_ONLY'
		krnProperty.setFlags(PropertyFlags.READ_ONLY.getKey() | PropertyFlags.SDK_CACHE_ONLY.getKey());
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		// ----------------------
		// case: A user/group property must not have a CACHE_POLICY of value 'SDK_CACHE_ONLY'
		krnProperty.setFlags(PropertyFlags.SDK_CACHE_ONLY.getKey());
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		// ----------------------
		// case: A combination of the CACHE_POLICY value 'NO_CACHING' and the IN_KEYSTORAGE flag is invalid
		krnProperty.setFlags(PropertyFlags.IN_KEYSTORAGE.getKey());
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_kernelSvcPropertyLogic_throws_Exception() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		krnProperty.setType((short) PropertyType.INTEGER.getKey());
		krnProperty.setBinaryValue(new byte[] { 1, 2, 3, 4 });
		krnProperty.setFlags(PropertyFlags.NONE.getKey());

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(new PersistenceException("test")).when(kernelServicesWs.kernelSvcPropertyLogic)
				.setProperty(any(KrnProperty.class));
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_kernelSvcPropertyLogic_throws_PropertyLogicExceptionWithErrorCodeNotFromB2B() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		krnProperty.setType((short) PropertyType.INTEGER.getKey());
		krnProperty.setBinaryValue(new byte[] { 1, 2, 3, 4 });
		krnProperty.setFlags(PropertyFlags.NONE.getKey());
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.setProperty(any(KrnProperty.class));
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void setProperty_kernelSvcPropertyLogic_throws_PropertyLogicException() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		krnProperty.setType((short) PropertyType.INTEGER.getKey());
		krnProperty.setBinaryValue(new byte[] { 1, 2, 3, 4 });
		krnProperty.setFlags(PropertyFlags.NONE.getKey());
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.setProperty(any(KrnProperty.class));
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void removeProperty_ParameterFailures() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		//----------------------
		// case: PropertyParam is null
		try {
			kernelServicesWs.removeProperty(null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is null
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey(null);
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is empty (after trimming)
		krnProperty.setKey("   ");
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is too long (more than com.kobil.ssms.kernel.Constants.MAX_LENGTH_PROPERTY_KEY = 32)
		krnProperty.setKey("012345678901234567890123456789123");
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key contains invalid character
		krnProperty.setKey("key\ntest");
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.INVALID_CHARACTERS, e.getErrorCode());
		}

		//----------------------
		// case: owner is null
		krnProperty.setKey("correctPropertykey");
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.UNKNOWN_OWNER_TYPE, e.getErrorCode());
		}

		//----------------------
		// case: id is null
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: id is empty String
		krnProperty.setId("");
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
		}

		// I was not able to create tests with an object com.sun.org.apache.xerces.internal.dom.ElementNSImpl.
	}

	@Test
	public void removeProperty_kernelSvcPropertyLogic_throws_Exception() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(new PersistenceException("test")).when(kernelServicesWs.kernelSvcPropertyLogic)
				.removeProperty(any(String.class), any(String.class), any(MiniPropertyOwner.class));
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void removeProperty_kernelSvcPropertyLogic_throws_PropertyLogicExceptionWithErrorCodeNotFromB2B() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.removeProperty(any(String.class), any(String.class), any(MiniPropertyOwner.class));
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void removeProperty_kernelSvcPropertyLogic_throws_PropertyLogicException() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setKey("correctPropertykey");
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("userName");
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.removeProperty(any(String.class), any(String.class), any(MiniPropertyOwner.class));
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyValues_ParameterFailures() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		
		//----------------------
		// case: key is null
		String key = null;
		byte[] binaryValue = null;
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is empty (after trimming)
		key = "   ";
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is too long (more than com.kobil.ssms.kernel.Constants.MAX_LENGTH_PROPERTY_KEY = 32)
		key = "012345678901234567890123456789123";
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key contains invalid character
		key = "key\ntest";
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.INVALID_CHARACTERS, e.getErrorCode());
		}
		
		//----------------------
		// case: binary is null
		key = "correctKey";
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: binary is empty
		binaryValue = new byte[] {};
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyValues_kernelSvcPropertyLogic_throws_Exception() throws Exception {
		String key = "correctKey";;
		byte[] binaryValue = new byte[] { 0x01};

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(new PersistenceException("test")).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperty_Binary(any(String.class), any(byte[].class));
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyValues_kernelSvcPropertyLogic_throws_PropertyLogicExceptionWithErrorCodeNotFromB2B() throws Exception {
		String key = "correctKey";;
		byte[] binaryValue = new byte[] { 0x01};	
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
		.getKernelUserProperty_Binary(any(String.class), any(byte[].class));
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyValues_kernelSvcPropertyLogic_throws_PropertyLogicException() throws Exception {
		String key = "correctKey";;
		byte[] binaryValue = new byte[] { 0x01};
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
		.getKernelUserProperty_Binary(any(String.class), any(byte[].class));
		try {
			kernelServicesWs.searchUserPropertyValues(key, binaryValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyStringValues_ParameterFailures() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		
		//----------------------
		// case: key is null
		String key = null;
		String stringValue = null;
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is empty (after trimming)
		key = "   ";
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key is too long (more than com.kobil.ssms.kernel.Constants.MAX_LENGTH_PROPERTY_KEY = 32)
		key = "012345678901234567890123456789123";
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.KEY_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: key contains invalid character
		key = "key\ntest";
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.INVALID_CHARACTERS, e.getErrorCode());
		}
		
		//----------------------
		// case: String is null
		key = "correctKey";
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}

		//----------------------
		// case: String is empty
		stringValue = "";
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyStringValues_kernelSvcPropertyLogic_throws_Exception() throws Exception {
		String key = "correctKey";
		String stringValue = "MyStringValue";

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(new PersistenceException("test")).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperty_String(any(String.class), any(String.class));
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyStringValues_kernelSvcPropertyLogic_throws_PropertyLogicExceptionWithErrorCodeNotFromB2B() throws Exception {
		String key = "correctKey";;
		String stringValue = "MyStringValue";
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.PROPERTY_ALREADY_EXIST, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperty_String(any(String.class), any(String.class));
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void searchUserPropertyStringValues_kernelSvcPropertyLogic_throws_PropertyLogicException() throws Exception {
		String key = "correctKey";;
		String stringValue = "MyStringValue";
		
		PropertyLogicException propertyLogicException = new PropertyLogicException(ErrorCode.BINARY_VALUE_INVALID, "test");

		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = mock(KernelSvcPropertyLogic.class);
		doThrow(propertyLogicException).when(kernelServicesWs.kernelSvcPropertyLogic)
				.getKernelUserProperty_String(any(String.class), any(String.class));
		try {
			kernelServicesWs.searchUserPropertyStringValues(key, stringValue);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void getNodes_unsuccessfully() throws LogicLayerException {

		KernelServicesWs kernelServicesWs = prepareKernelServicesWs();

		/**
		 * error, COMMUNICATOR_IS_NOT_ACTIVE
		 */
		when(kernelServicesWs.kernelCommunicationInterface.getNodes()).thenThrow(
				new LogicLayerException(CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE, "unimportant"));

		try {
			kernelServicesWs.getNodes();
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}

		/**
		 * error, runtime error
		 */
		doThrow(new RuntimeException("unimportant")).when(kernelServicesWs.kernelCommunicationInterface).getNodes();

		try {
			kernelServicesWs.getNodes();
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}

	}

	@Test
	public void getNodes_successfully() throws MalformedURLException, LogicLayerException, KernelServicesWSFault {

		String nodeID = "1";
		URL internalUrl = new URL("https://internal.localhost:8444/webapp-svc");
		URL externalUrl = new URL("https://external.localhost:8444/webapp-svc");
		SsmsNodeState nodeState = SsmsNodeState.ENABLED;
		SsmsNodeType nodeType = SsmsNodeType.SVC;

		Set<SsmsNode> internalNodes = new HashSet<SsmsNode>();
		SsmsNode internalNode = createSsmsNode(nodeID, internalUrl, externalUrl, nodeState, nodeType, false);
		internalNodes.add(internalNode);

		KernelServicesWs kernelServicesWs = prepareKernelServicesWs();

		when(kernelServicesWs.kernelCommunicationInterface.getNodes()).thenReturn(internalNodes);

		/**
		 * success
		 */
		List<SsmsNode> result = kernelServicesWs.getNodes();
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(internalUrl + KernelServicesWs.SVC_URL_PATTERN, result.get(0).getInternalUrl().toString());
		assertEquals(externalUrl + KernelServicesWs.SVC_URL_PATTERN, result.get(0).getExternalUrl().toString());
		assertEquals(false, result.get(0).isOnline());
		assertEquals(SsmsNodeType.SVC, result.get(0).getNodeType());

	}

	@Test
	public void addUrlSuffix_successfully() throws MalformedURLException, KernelServicesWSFault {

		String nodeID = "1";
		URL internalUrl = new URL("https://internal.localhost:8444/webapp-svc");
		URL externalUrl = new URL("https://external.localhost:8444/webapp-svc");
		SsmsNodeState nodeState = SsmsNodeState.ENABLED;
		SsmsNodeType nodeType = SsmsNodeType.SVC;

		List<SsmsNode> internalNodes = new ArrayList<SsmsNode>();
		SsmsNode internalNode = createSsmsNode(nodeID, internalUrl, externalUrl, nodeState, nodeType, false);
		internalNodes.add(internalNode);

		List<SsmsNode> result = KernelServicesWs.addUrlSuffix(internalNodes);
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(nodeID, result.get(0).getNodeID());
		assertEquals(internalUrl + KernelServicesWs.SVC_URL_PATTERN, result.get(0).getInternalUrl().toString());
		assertEquals(externalUrl + KernelServicesWs.SVC_URL_PATTERN, result.get(0).getExternalUrl().toString());
		assertEquals(false, result.get(0).isOnline());
		assertEquals(SsmsNodeType.SVC, result.get(0).getNodeType());

	}

	@Test
	public void kernelServicesWsValidation_validateNotNull_wrong()  {
		try {
			KernelServicesWsValidation.validateNotNull(null, null, null);
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, the 'null' is null or empty.", e.getMessage());
		}
	}

	@Test
	public void kernelServicesWsValidation_validateNotNull_correct()  {
		try {
			KernelServicesWsValidation.validateNotNull("Pv", "PN", null);
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, the 'null' is null or empty.", e.getMessage());
		}
	}
	

	@Test
	public void webService_Validation() throws Exception {
		List<Method> allPublicMethods = ReflectionUtils.getNotStaticPublicMethods(KernelServicesWs.class);
		assertNotNull(allPublicMethods);
		List<Method> annotatedPublicMethods = ReflectionUtils.getNotStaticPublicMethodsAnnotated(KernelServicesWs.class, WebMethod.class);
		assertNotNull(annotatedPublicMethods);
		
		List<Method> differences = new ArrayList<>(allPublicMethods);
		differences.removeAll(annotatedPublicMethods);
		List<String> diffMethodNames = new ArrayList<String>(); 
		if(differences.size() > 0) {
			diffMethodNames = differences.stream().map(Method::getName).collect(Collectors.toList());
			assertTrue("Method(s) is/are not annotated as WebWethod: " + String.join(",", diffMethodNames), differences.size() == 0);	
		}

		assertEquals("WebService has public methods not Annotatted as @WebMethod. Annottate it or change to private.", annotatedPublicMethods.size(),  allPublicMethods.size());
		
	}

	private static KernelServicesWs prepareKernelServicesWs() {

		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		kernelServicesWs.kernelCommunicationInterface = mock(KernelCommunicationInterface.class);

		return kernelServicesWs;

	}

	private static SsmsNode createSsmsNode(final String nodeID, final URL internalUrl, final URL externalUrl,
			final SsmsNodeState nodeState, final SsmsNodeType nodeType, final boolean online) {

		SsmsNode node = new SsmsNode();
		node.setNodeID(nodeID);
		node.setInternalUrl(internalUrl);
		node.setExternalUrl(externalUrl);
		node.setNodeState(nodeState);
		node.setNodeType(nodeType);
		node.setOnline(online);

		return node;

	}

}
