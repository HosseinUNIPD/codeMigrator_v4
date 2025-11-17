package com.kobil.ssms.kernel.presentation.rest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.RestErrorResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.user.UserDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSyncTaskHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;
import com.kobil.ssms.kernel.presentation.rest.user.UserAffiliations;
import com.kobil.ssms.kernel.presentation.rest.user.UserData;

public class KernelRestServicesHelper {

	public static final String TENANT_ID = "MASTER";

	public static final String TELEPHONE = "telephone";
	public static final String EMAIL = "email";
	public static final String LAST_NAME = "lastName";
	public static final String FIRST_NAME = "firstName";

	public static final String ASSERT_INCORRECT_STATUS = "Incorrect response status";
	public static final String ASSERT_INCORRECT_CODE = "Incorrect response code";
	public static final String ASSERT_INCORRECT_MESSAGE = "Incorrect response detailed message";
	public static final String ASSERT_WRONG_TENANT_LOGIN_ID = "Wrong tenantId";
	public static final String ASSERT_WRONG_USERID = "Wrong userId";
	public static final String ASSERT_WRONG_USERTYPE = "Wrong userType";

	public static final String LIST_ID = "listKernelListRest1";

	private static final String PERSON = "person";

	private KernelRestServicesHelper() {
	}

	public static Map<String, String> setupAttributes(String key, String value) {
		Map<String, String> attributes = new HashMap<>();
		if (key != null && value != null) {
			attributes.put(key, value);
		}
		return attributes;
	}

	public static Map<String, String> setupAttributes(String firstName, String lastName, String email, String telephone) {
		Map<String, String> attributes = new HashMap<>();
		if (firstName != null) {
			attributes.put(FIRST_NAME, firstName);
		}
		if (lastName != null) {
			attributes.put(LAST_NAME, lastName);
		}
		if (email != null) {
			attributes.put(EMAIL, email);
		}
	    if (telephone != null) {
	    	attributes.put(TELEPHONE, telephone);
	    }
		return attributes;
	}

	public static UserData setupUserData() {
		UserData userData = new UserData();
	    userData.setUserType(PERSON);
		return userData;
	}

	public static UserData setupUserDataWithAttributes(Map<String, String> attributes) {
		UserData userData = setupUserData();
		userData.setStaticAttributes(attributes);
		return userData;
	}

	public static UserAffiliations setupUserAffiliationsWithContactListsMembersAndContactListsAccessors(String ecoId, String listId) {
		UserAffiliations affiliations = new UserAffiliations();
	
		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID(ecoId, listId);
		members.add(contactListsMember);
		affiliations.setContactListsMember(members);
	
		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID(ecoId, listId);
		accessors.add(contactListsAccessor);
		affiliations.setContactListsAccessor(accessors);
		return affiliations;
	}

	public static void validateErrorResponse(Response response, Status expectedStatus, RestServicesErrorCode expectedRestServicesErrorCode, String expectedMessage) {
		assertEquals(ASSERT_INCORRECT_STATUS, expectedStatus.getStatusCode(), response.getStatus());
		RestErrorResponse errorResponce = (RestErrorResponse) response.getEntity();
		assertEquals(ASSERT_INCORRECT_CODE, expectedRestServicesErrorCode, errorResponce.getCode());
		assertEquals(ASSERT_INCORRECT_MESSAGE, expectedMessage, errorResponce.getDetail());
	}

	public static void validateUserExistsInSsmsAndABS(String userLoginId, Map<String, String> attributes, UserSyncTaskHandler userSyncTaskHandler, UserManager userManager) throws Exception {
		// SSMS
	    KernelUser user = userManager.getUserByLoginId(userLoginId);
	    assertNotNull("User must exist in SSMS: " + userLoginId, user);
	
	    // ABS
	    UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.GET, SyncServiceUtils.getUniqueId(), TENANT_ID, userLoginId);
	    AddressBookResponse response = userSyncTaskHandler.getFromABS(userTask);
	    assertNotNull("Response is null", response);
	    assertEquals("User must exist in ABS: " + userLoginId, HttpServletResponse.SC_OK, response.getResponseStatus());
	    UserResponse checkingResult = new ObjectMapper().readValue(response.getMessage(), UserResponse.class);
	    assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, checkingResult.getUser().getEcoId());
	    assertEquals(ASSERT_WRONG_USERID, userLoginId, checkingResult.getUser().getUserId());
	    assertEquals(ASSERT_WRONG_USERTYPE, PERSON, checkingResult.getUserType());
	    if (attributes != null) {
	        assertEquals("Wrong static attributes", attributes, checkingResult.getStaticAttributes());
	    } else {
	    	assertNull("no attributes should exist", checkingResult.getStaticAttributes());
	    }
	}

	public static void validateUserDoesNotExistInSsmsAndABS(String userLoginId, UserSyncTaskHandler userSyncTaskHandler, UserManager userManager) throws Exception {
		// SSMS
		assertNull("User must not exist", userManager.getUserByLoginId(userLoginId));
	
	    // ABS
	    UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.GET, SyncServiceUtils.getUniqueId(), TENANT_ID, userLoginId);
	    AddressBookResponse response = userSyncTaskHandler.getFromABS(userTask);
	    assertNotNull("Response is null", response);
	    assertEquals("User must not exist in ABS: " + userLoginId, HttpServletResponse.SC_NOT_FOUND, response.getResponseStatus());
	}

	public static void createUserInSsmsAndAbs(String tenantId, String userLoginId, Map<String, String> attributes, KernelUserRestServices kernelUserRestServices,
			UserSyncTaskHandler userSyncTaskHandler, UserManager userManager) throws Exception {
		UserData userData = setupUserData();
	    if (attributes != null) {
	        userData.setStaticAttributes(attributes);
	    }
	    Response response = kernelUserRestServices.addOrOverwriteUser(tenantId, userLoginId, userData);
	    assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
	    assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
	    validateUserExistsInSsmsAndABS(userLoginId, attributes, userSyncTaskHandler, userManager);
	}

	public static void cleanUpSsmsAndABS(String userLoginId, EntityManager em, UserSyncTaskHandler userSyncTaskHandler, UserManager userManager) throws Exception {
    	// SSMS
        KernelUser user = userManager.getUserByLoginId(userLoginId);
        if (user != null) {
	        em.getTransaction().begin();
	        em.remove(user);
	        em.getTransaction().commit();
        }

        // ABS
        AddressBookResponse response = userSyncTaskHandler.getFromABS(new UserDataSyncTask(SsmsDataSyncAction.GET, SyncServiceUtils.getUniqueId(), TENANT_ID, userLoginId));
        if (response != null && response.getResponseStatus() == HttpServletResponse.SC_OK) {
	        UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.DELETE, SyncServiceUtils.getUniqueId(), TENANT_ID, userLoginId);
	        response = userSyncTaskHandler.deleteFromABS(userTask);
	        assertNotNull("Response is null", response);
	        assertTrue("User cleanup failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
	                || response.getResponseStatus() == HttpServletResponse.SC_CREATED
	                || response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
        }
    }
}
