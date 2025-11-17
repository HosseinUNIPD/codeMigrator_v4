package com.kobil.ssms.kernel.presentation.rest.user;

import static com.kobil.ssms.kernel.presentation.rest.RestConstants.AFFILIATIONS;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ATTRIBUTES;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ATTRIBUTE_TYPE;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ERROR_INVALID_OPERATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ERROR_UNKNOWN_OPERATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.LISTS;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.OPERATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.TENANT_ID;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.TRACING_REQUEST_ANNOTATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.USER_ID;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ERROR_INVALID_TENANT_ID;
import static com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices.REMOVE_OPERATION;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAffiliationsSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAttributesSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserDataSyncTask;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.presentation.rest.RestConstants;
import com.kobil.ssms.kernel.presentation.rest.RestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.RestTraceAttributesBuilder;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;
import com.kobil.ssms.kernel.logic.util.ServletUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang.StringUtils;

/**
 * This class is used to synchronize user data to Address book server by providing REST Services.
 *
 * @author Tarana Desai
 *
 */
@ApplicationScoped
@Path(ServletUtils.REST_ABS_SYNC_SUBDIRECTORY + ServletUtils.REST_USERS_SUBDIRECTORY)
@Api(value = ServletUtils.REST_USERS_SUBDIRECTORY, description = "synchronizes user data to Address Book Server")
public class KernelUserRestServices {

	private static final Logger LOGGER = LogManager.getLogger(KernelUserRestServices.class);

	private static final String PUT_USER = "Put User";
	private static final String DELETE_USER = "Delete User";
	private static final String GET_USER = "Get User";
	private static final String PUT_ATTRIBUTES = "Put Attributes";
	private static final String POST_ATTRIBUTES = "Post Attributes";
	private static final String GET_ATTRIBUTES = "Get Attributes";
	private static final String DELETE_ATTRIBUTES = "Delete Attributes";
	private static final String GET_AFFILIATIONS = "Get Affiliations";
	private static final String GET_LISTS = "Get Lists";
	private static final String PUT_AFFILIATIONS = "Put Affiliations";
	private static final String POST_AFFILIATIONS = "Post Affiliations";
	private static final String DELETE_AFFILIATIONS = "Delete Affiliations";

	private static final String ERROR_INVALID_USER_ID = "Invalid userId";
	private static final String ERROR_USER_DATA_MISSING = "User data missing.";
	private static final String ERROR_USER_TYPE_MISSING_IN_USER_DATA = "userType missing in User Data.";
	private static final String ERROR_INVALID_ATTRIBUTE_TYPE = "Invalid attributeType";
	private static final String ERROR_UNKNOWN_ATTRIBUTE_TYPE = "Unknown attributeType";
	private static final String ERROR_ATTRIBUTES_DATA_MISSING = "Attributes data missing.";
	private static final String ERROR_AFFILIATION_DATA_MISSING = "Affiliation data missing.";

	private RestServicesHelper restServicesHelper;

	private TraceManager traceManager;

	public KernelUserRestServices() {
		traceManager = CDIUtils.getReference(TraceManager.class);
		restServicesHelper = CDIUtils.getReference(RestServicesHelper.class);
	}

	/**
	 * Adds or replaces a user. 
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param userData The {@link UserData} object contains data related to user  
	 *
	 * @return The {@link Response} object with HTTP Status Code, e.g. {@link Status#CREATED CREATED}, if user is added or overwritten successfully.
	 *
	 * @throws WebApplicationException If user could not be added. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - User data missing.
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - UserType missing in UserData.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@PUT
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}")
	@ApiOperation(value = "Create/update user", notes = "This creates or updates the user referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 201, message = "User is successfully created/updated."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteUser(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The data related to the User", required = true) UserData userData) {

		LOGGER.debug("Start addOrOverwriteUser [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(USER_ID, userId).add(userData).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		} else if (userData == null) {
			LOGGER.warn(ERROR_USER_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_USER_DATA_MISSING, null);

		} else if (StringUtils.isEmpty(userData.getUserType())) {
			LOGGER.warn(ERROR_USER_TYPE_MISSING_IN_USER_DATA); // TODO remove ?
			throw restServicesHelper.generateErrorMessageAndLog(PUT_USER, Status.BAD_REQUEST, // TODO replace PUT_USER with "addOrOverwriteUser" ??
					RestServicesErrorCode.INVALID_DATA, ERROR_USER_TYPE_MISSING_IN_USER_DATA, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData userDataDto = new com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData(userData.getUserType(), userData.getStaticAttributes());

		UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, userId, userDataDto);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteUser [tenantId=" + tenantId + "; userId=" + userId + "]  result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Gets a user from Address Book Server.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 *
	 * @return The {@link Response} object with HTTP Status Code, e.g.
	 * <ul>
	 * {@link Status#OK OK} and a JSON body containing the user's staticAttributes, if user is successfully fetched.
	 * {@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 *  
	 * @throws WebApplicationException If user couldn't be fetched. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}")
	@ApiOperation(value = "Get user", notes = "This gets the user referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "User successfully fetched."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getUser(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId) {

		LOGGER.debug("Start getUser [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, userId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getUser [tenantId=" + tenantId + "; userId=" + userId + "]  result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Deletes a user. 
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 *
	 * @return The {@link Response} object with HTTP Status Code, e.g. {@link Status#OK OK} if user was successfully deleted.
	 *
	 * @throws WebApplicationException if user could not be deleted. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@DELETE
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}")
	@ApiOperation(value = "Delete user", notes="This deletes user referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "User was successfully deleted or did not exist."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteUser(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId) {

		LOGGER.debug("Start deleteUser [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_USER, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, userId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteUser [tenantId=" + tenantId + "; userId=" + userId + "]  result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Adds or replaces user attributes.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param attributeType The type of attribute like 'static'
	 * @param attributes The {@link Map} object contains user attributes like "firstName" as a key and "Bob" as a value 
	 *
	 * @return The {@link Response} object with HTTP Status Code, e.g. 
	 * <ul>
	 * <li>{@link Status#CREATED CREATED}, if user attributes are successfully added/overwritten 
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 *
	 * @throws WebApplicationException if user attributes could not be added. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid attributeType
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown attributeType
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Attributes data missing.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@PUT
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + ATTRIBUTES)
	@ApiOperation(value = "Create/update user attributes", notes = "This creates or updates the static or personal attributes of user referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 201, message = "User attributes is successfully created/updated."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteUserAttributes(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The data related to user 'static' attributes", required = true) @QueryParam(value = ATTRIBUTE_TYPE) String attributeType, Map<String, String> attributes) {

		LOGGER.debug("Start addOrOverwriteUserAttributes [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId)
						.add(ATTRIBUTE_TYPE, attributeType).add(ATTRIBUTES, attributes).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		} else if (StringUtils.isBlank(attributeType)) {
			LOGGER.warn(ERROR_INVALID_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_ATTRIBUTE_TYPE, null);

		} else if (RestConstants.USER_ATTRIBUTES_KEYS.contains(attributeType) == false) {
			LOGGER.warn(ERROR_UNKNOWN_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_ATTRIBUTE_TYPE, null);

		} else if (attributes == null || attributes.isEmpty()) {
			LOGGER.warn(ERROR_ATTRIBUTES_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_ATTRIBUTES_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, userId, attributeType, attributes);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteUserAttributes [tenantId=" + tenantId + "; userId=" + userId + "]  result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Adds, Removes or Updates user attributes.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param attributeType The type of attribute like 'static'
	 * @param attributes The {@link Map} object contains user attributes like "firstName" as a key and "Bob" as a value
	 * @param op The operation like 'add' or 'remove'
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if user attributes are successfully added, updated or removed.
	 *
	 * @throws WebApplicationException if user attributes could not be added. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid attributeType
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown attributeType
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Attributes data missing.
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - User [$userId] does not exist.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + ATTRIBUTES)
	@ApiOperation(value = "Create/update/remove user attributes", notes = "This creates, updates or removes the static or personal attributes of user referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "User attributes is successfully created/updated/removed."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addRemoveOrUpdateUserAttributes(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The data related to user 'static' attributes", required = true) @QueryParam(value = ATTRIBUTE_TYPE) String attributeType, Map<String, String> attributes,
			@ApiParam(value = "The operation name of User Attributes", required = false) @QueryParam(value = OPERATION) String operation) {

		LOGGER.debug("Start addRemoveOrUpdateUserAttributes [tenantId=" + tenantId + "; userId=" + userId
				+ "; operation=" + operation + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId)
						.add(ATTRIBUTE_TYPE, attributeType).add(ATTRIBUTES, attributes).add(OPERATION, operation)
						.build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		} else if (StringUtils.isBlank(attributeType)) {
			LOGGER.warn(ERROR_INVALID_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_ATTRIBUTE_TYPE, null);

		} else if (RestConstants.USER_ATTRIBUTES_KEYS.contains(attributeType) == false) {
			LOGGER.warn(ERROR_UNKNOWN_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_ATTRIBUTE_TYPE, null);

		} else if (StringUtils.isBlank(operation)) {
			LOGGER.warn(ERROR_INVALID_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_OPERATION, null);

		} else if (RestConstants.OPERATION_KEYS.contains(operation) == false) {
			LOGGER.warn(ERROR_UNKNOWN_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_OPERATION, null);

		} else if (attributes == null || attributes.isEmpty()) {
			LOGGER.warn(ERROR_ATTRIBUTES_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_ATTRIBUTES_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		SsmsDataSyncAction action  = REMOVE_OPERATION.equalsIgnoreCase(operation) ?
				SsmsDataSyncAction.POST_REMOVE_RESOURCE_DATA :
				SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA;

		UserAttributesSyncTask task = new UserAttributesSyncTask(action, taskId, tenantId, userId, attributeType, attributes);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addRemoveOrUpdateUserAttributes [tenantId=" + tenantId + "; userId=" + userId
				+ "; operation=" + operation + "] result status is " + response.getStatus() + ".");

		return response;
	}

	/**
	 * Deletes a user attributes.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param attributeType The type of attribute like 'static'
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if user attributes are successfully deleted.
	 *
	 * @throws WebApplicationException if user attributes could not be deleted. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid attributeType
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown attributeType
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - User [$userId] does not exist.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@DELETE
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + ATTRIBUTES)
	@ApiOperation(value = "Delete user attributes", notes = "This deletes user attributes referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "User attributes is successfully deleted."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteUserAttributes(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The data related to user 'static' attributes", required = true) @QueryParam(value = ATTRIBUTE_TYPE) String attributeType) {

		LOGGER.debug("Start deleteUserAttributes [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(USER_ID, userId).add(ATTRIBUTE_TYPE, attributeType).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		} else if (StringUtils.isBlank(attributeType)) {
			LOGGER.warn(ERROR_INVALID_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_ATTRIBUTE_TYPE, null);

		} else if (RestConstants.USER_ATTRIBUTES_KEYS.contains(attributeType) == false) {
			LOGGER.warn(ERROR_UNKNOWN_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_ATTRIBUTE_TYPE, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, userId, attributeType);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteUserAttributes [tenantId=" + tenantId + "; userId=" + userId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Gets a list of user attributes.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param attributeType The type of the attribute
	 *
	 * @return The {@link Response} object with HTTP Status Code, e.g. 
	 * <ul>
	 * <li>{@link Status#OK OK} and a JSON body containing a list of user attributes, if user attributes are successfully fetched.
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user or requested attributes were not found.
	 * </ul>
	 * 
	 * @throws WebApplicationException If user attributes couldn't be fetched. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid attributeType
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown attributeType
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@GET
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + ATTRIBUTES)
	@ApiOperation(value = "Get list of user attributes", notes = "This gets a list of user attributes referenced by tenantId and userid.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "List of user attributes was successfully fetched."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "Either the user or the attributes could not be found at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getUserAttributes(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The data related to user 'static' attributes", required = true) @QueryParam(value = ATTRIBUTE_TYPE) String attributeType) {

		LOGGER.debug("Start getUserAttributes [tenantId=" + tenantId + "; userId=" + userId + "]."); // TODO attributeType ??   see other methods, too

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(USER_ID, userId).add(ATTRIBUTE_TYPE, attributeType).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);
		}

		if (StringUtils.isBlank(attributeType)) {
			LOGGER.warn(ERROR_INVALID_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(GET_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_ATTRIBUTE_TYPE, null);
		}

		if (RestConstants.USER_ATTRIBUTES_KEYS.contains(attributeType) == false) {
			LOGGER.warn(ERROR_UNKNOWN_ATTRIBUTE_TYPE);
			throw restServicesHelper.generateErrorMessageAndLog(GET_ATTRIBUTES, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_ATTRIBUTE_TYPE, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, userId,
				attributeType);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getUserAttributes [for tenantId=" + tenantId + "; userId=" + userId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Adds or replaces user affiliations.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param userAffiliations The {@link UserAffiliations} object contains user relation to lists 
	 *
	 * @return The {@link Response} object with HTTP Status code, e.g.
	 * <ul>
	 * <li>{@link Status#CREATED CREATED}, if user affiliations are successfully added or overwritten.
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 *
	 * @throws WebApplicationException if user affiliations could not be added/replaced. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Affiliation data missing.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 *
	 */
	@PUT
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + AFFILIATIONS)
	@ApiOperation(value = "Create/update user affiliations list", notes = "This creates or updates the static list affiliations of user referenced by tenantId and userId. Lists are auto created in case they do not exist. The tenantId, listId, and category can be derived from the request body.")
	@ApiResponses(value = {
			@ApiResponse(code = 201, message = "User affiliations list is successfully created/updated."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteUserAffiliations(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The list of user affiliations", required = true) UserAffiliations userAffiliations) {

		LOGGER.debug("Start addOrOverwriteUserAffiliations [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(USER_ID, userId).add(userAffiliations).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		} else if (isUserAffiliationEmpty(userAffiliations)) {
			LOGGER.warn(ERROR_AFFILIATION_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_AFFILIATION_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations userAffiliationsDto = new com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations();

		userAffiliationsDto
				.setBroadcastListsMember(convertMemberListToInternal(userAffiliations.getBroadcastListsMember()));

		userAffiliationsDto
				.setBroadcastListsSender(convertMemberListToInternal(userAffiliations.getBroadcastListsSender()));

		userAffiliationsDto.setChatGroupsMember(convertMemberListToInternal(userAffiliations.getChatGroupsMember()));

		userAffiliationsDto
				.setContactListsAccessor(convertMemberListToInternal(userAffiliations.getContactListsAccessor()));

		userAffiliationsDto
				.setContactListsMember(convertMemberListToInternal(userAffiliations.getContactListsMember()));

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, userId, userAffiliationsDto);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteUserAffiliations [tenantId=" + tenantId + "; userId=" + userId
				+ "] result status is " + response.getStatus() + ".");

		return response;
	}

	List<com.kobil.ssms.kernel.logic.syncservice.list.dto.ListID> convertMemberListToInternal(
			List<ListID> externalMemberList) {

		if (externalMemberList == null || externalMemberList.isEmpty()) {
			return null;
		}

		List<com.kobil.ssms.kernel.logic.syncservice.list.dto.ListID> internalMemberList = new ArrayList<>(
				externalMemberList.size());

		for (ListID listID : externalMemberList) {
			internalMemberList.add(
					new com.kobil.ssms.kernel.logic.syncservice.list.dto.ListID(listID.getEcoId(), listID.getListId()));
		}

		return internalMemberList;
	}

	/**
	 * Adds, Removes or Updates user affiliations.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 * @param userAffiliations The {@link UserAffiliations} object contains user relation to lists
	 * @param op The operation like 'add' or 'remove'  
	 *
	 * @return The {@link Response} object with HTTP Status code, e.g.
	 * <ul>
	 * <li>{@link Status#OK OK}, if user affiliations are successfully added, updated or removed.
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 *
	 * @throws WebApplicationException if user affiliations could not be added, updated or removed. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Affiliation data missing.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 *
	 */
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + AFFILIATIONS)
	@ApiOperation(value = "Create/update user affiliations list", notes = "This creates or updates the static list affiliations of user referenced by tenantId and userId. Lists are auto created in case they do not exist. The tenantId, listId, and category can be derived from the request body.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "User affiliations list is successfully created/updated."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addRemoveOrUpdateUserAffiliations(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId,
			@ApiParam(value = "The list of user affiliations", required = true) UserAffiliations userAffiliations,
			@ApiParam(value = "The operation name of User Affiliations", required = false) @QueryParam(value = OPERATION) String operation) {

		LOGGER.debug("Start addRemoveOrUpdateUserAffiliations [tenantId=" + tenantId + "; userId=" + userId
				+ "; operation=" + operation + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(USER_ID, userId).add(userAffiliations).add(OPERATION, operation).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);

		} else if (StringUtils.isBlank(operation)) {
			LOGGER.warn(ERROR_INVALID_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_OPERATION, null);

		} else if (RestConstants.OPERATION_KEYS.contains(operation) == false) {
			LOGGER.warn(ERROR_UNKNOWN_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_OPERATION, null);

		} else if (isUserAffiliationEmpty(userAffiliations)) {
			LOGGER.warn(ERROR_AFFILIATION_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(POST_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_AFFILIATION_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations userAffiliationsDto = new com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations();

		userAffiliationsDto
				.setBroadcastListsMember(convertMemberListToInternal(userAffiliations.getBroadcastListsMember()));

		userAffiliationsDto
				.setBroadcastListsSender(convertMemberListToInternal(userAffiliations.getBroadcastListsSender()));

		userAffiliationsDto.setChatGroupsMember(convertMemberListToInternal(userAffiliations.getChatGroupsMember()));

		userAffiliationsDto
				.setContactListsAccessor(convertMemberListToInternal(userAffiliations.getContactListsAccessor()));

		userAffiliationsDto
				.setContactListsMember(convertMemberListToInternal(userAffiliations.getContactListsMember()));


		SsmsDataSyncAction action  = REMOVE_OPERATION.equalsIgnoreCase(operation) ?
				SsmsDataSyncAction.POST_REMOVE_RESOURCE_DATA :
				SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA;

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(action, taskId, tenantId, userId, userAffiliationsDto);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addRemoveOrUpdateUserAffiliations [tenantId=" + tenantId + "; userId=" + userId
				+ "; operation=" + operation + "] result status is " + response.getStatus() + ".");

		return response;
	}

	/**
	 * Gets a list of user affiliations.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 *
	 * @return The {@link Response} object with HTTP Status code, e.g
	 * <ul>
	 * <li>{@link Status#OK OK}, if user affiliations are successfully fetched.
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 *
	 * @throws WebApplicationException if user affiliations could not be fetched. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 *
	 */
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + AFFILIATIONS)
	@ApiOperation(value = "Get list of user affiliations", notes = "This gets a list of user affiliations referenced by tenantId and userid.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "List of user affiliations successfully fetched."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getUserAffiliations(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId) {

		LOGGER.debug("Start getUserAffiliations [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, userId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getUserAffiliations [tenantId=" + tenantId + "; userId=" + userId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Get all lists of the user referenced by userId and tenantId.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 *
	 * @return The {@link Response} object with HTTP Status code, e.g.
	 * <ul>
	 * <li>{@link Status#OK OK} and a JSON body containing a list of user attributes, if lists are successfully fetched.
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 *
	 * @throws WebApplicationException if lists could not be fetched. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 *
	 */
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + LISTS)
	@ApiOperation(value = "Get all lists of the user", notes = "This gets all lists of user referenced by tenantId and userid.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Lists of user got successfully."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getUserLists(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId) {

		LOGGER.debug("Start getUserLists [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_LISTS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_LISTS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, userId);
		task.setUserNamespace(true);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getUserLists [tenantId=" + tenantId + "; userId=" + userId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Deletes a user affiliations.
	 *
	 * @param tenantId The id of tenant
	 * @param userId The id of user
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if user affiliations are successfully deleted.
	 *
	 * @throws WebApplicationException if user affiliations could not be deleted. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid userId
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - User [$userId] does not exist.
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - Operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
 	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@DELETE
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + TENANT_ID + "}/{" + USER_ID + "}/" + AFFILIATIONS)
	@ApiOperation(value = "Delete user affiliations", notes = "This deletes user affiliations referenced by tenantId and userId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "User affiliations is successfully deleted."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteUserAffiliations(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the User", required = true) @PathParam(value = USER_ID) String userId) {

		LOGGER.debug("Start deleteUserAffiliations [tenantId=" + tenantId + "; userId=" + userId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(USER_ID, userId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(userId)) {
			LOGGER.warn(ERROR_INVALID_USER_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_AFFILIATIONS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_USER_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, userId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteUserAffiliations [tenantId=" + tenantId + "; userId=" + userId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	private boolean isUserAffiliationEmpty(UserAffiliations userAffiliations) {
		return (userAffiliations == null || (userAffiliations.getContactListsMember() == null
				&& userAffiliations.getContactListsAccessor() == null
				&& userAffiliations.getChatGroupsMember() == null
				&& userAffiliations.getBroadcastListsMember() == null
				&& userAffiliations.getBroadcastListsSender() == null));
	}

	/** TODO : Address Book team has planned this for 2nd version release
	*
	// LDAP should not send PUT Request for encryption certificate, when SSMS create this certificate, it will sync it to ABS.
	@GET
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{tenantId}/{userId}/encryptionCertificate")
	public Response getUserCert(@PathParam(value = TENANT_ID) String tenantId, @PathParam(value = USER_ID) String userId) {

		return null;
	}
	**/
}