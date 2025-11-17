package com.kobil.ssms.kernel.presentation.rest.list;

import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ACCESSORS;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ERROR_INVALID_OPERATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ERROR_UNKNOWN_OPERATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.ERROR_INVALID_TENANT_ID;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.LIST_ID;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.MEMBERS;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.OPERATION;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.SENDERS;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.TENANT_ID;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.TRACING_REQUEST_ANNOTATION;

import java.util.List;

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
import com.kobil.ssms.kernel.logic.syncservice.list.ListAccessorsSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.ListMembersSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.ListSendersSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.presentation.rest.RestConstants;
import com.kobil.ssms.kernel.presentation.rest.RestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.RestTraceAttributesBuilder;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.kernel.logic.util.ServletUtils;

@ApplicationScoped
@Path(ServletUtils.REST_ABS_SYNC_SUBDIRECTORY + ServletUtils.REST_LISTS_SUBDIRECTORY)
@Api(value = ServletUtils.REST_LISTS_SUBDIRECTORY, description = "synchronizes list information to Address Book Server")
public class KernelListRestServices {

	private static final Logger LOGGER = LogManager.getLogger(KernelListRestServices.class);

	private static final String PUT_LIST = "Put List";
	private static final String DELETE_LIST = "Delete List";
	private static final String GET_LIST = "Get List";
	public static final String PUT_MEMBERS = "Put Members";
	public static final String POST_MEMBERS = "Post Members";
	public static final String DELETE_MEMBERS = "Delete Members";
	private static final String GET_MEMBERS = "Get Members";
	private static final String PUT_SENDERS = "Put Senders";
	private static final String POST_SENDERS = "Post Senders";
	private static final String DELETE_SENDERS = "Delete Senders";
	private static final String GET_SENDERS = "Get Senders";
	private static final String PUT_ACCESSORS = "Put Accessors";
	private static final String POST_ACCESSORS = "Post Accessors";
	private static final String DELETE_ACCESSORS = "Delete Accessors";
	private static final String GET_ACCESSORS = "Get Accessors";
	public static final String REMOVE_OPERATION = "remove";

	private static final String ERROR_INVALID_LIST_ID = "Invalid listId";
	private static final String ERROR_SENDERS_DATA_MISSING = "Senders data missing.";
	private static final String ERROR_LIST_DATA_MISSING = "List data missing.";
	private static final String ERROR_LIST_TYPE_MUST_BE_STATIC = "List type must be 'static'.";
	private static final String ERROR_LIST_CATEGORY_MUST_BE_CONTACT_CHAT_OR_BROADCAST =
			"List category must be 'contact', 'chat' or 'broadcast'.";
	private static final String ERROR_AT_LEAST_ONE_LIST_ATTRIBUTE_MUST_BE_SPECIFIED =
			"At least one List attribute must be specified.";
	private static final String ERROR_MEMBERS_DATA_MISSING = "Members data missing.";
	private static final String ERROR_ACCESSORS_DATA_MISSING = "Accessors data missing.";

	protected RestServicesHelper restServicesHelper;

	private TraceManager traceManager;

	public KernelListRestServices() {
		restServicesHelper = CDIUtils.getReference(RestServicesHelper.class);
		traceManager = CDIUtils.getReference(TraceManager.class);
	}

	/**
	 * Adds or replaces List.
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * @param listData The {@code ListData} object contains data related to List 
	 * 
	 * @return The {@link Response} object with HTTP Status code {@link Status#CREATED CREATED}, if List is added or overwritten successfully.
	 * 
	 * @throws WebApplicationException if List is not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - List data missing.
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - List type must be 'static'.
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - List category must be 'contact', 'chat' or 'broadcast'.
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - At least one List attribute must be specified.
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}")
	@ApiOperation(value = "Create/update list", notes = "This creates or updates the list referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 201, message = "List is successfully created/updated."), 
			@ApiResponse(code = 400, message = "Invalid input."), 
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = LIST_ID) String listId,
			@ApiParam(value = "The data related to the List", required = true) ListData listData) {

		LOGGER.debug("Start addOrOverwriteList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(LIST_ID, listId).add(listData).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		if (listData == null) {
			LOGGER.warn(ERROR_LIST_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_LIST_DATA_MISSING, null);
		}

		if(StringUtils.isEmpty(listData.getType())) {
			listData.setType(RestConstants.LIST_TYPE_STATIC);
		} else if (!RestConstants.LIST_TYPE_STATIC.equals(listData.getType())) {
			LOGGER.warn(ERROR_LIST_TYPE_MUST_BE_STATIC);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_LIST_TYPE_MUST_BE_STATIC, null);
		}

		if (StringUtils.isEmpty(listData.getCategory())
				|| (!RestConstants.LIST_CATEGORY_CONTACT.equals(listData.getCategory())
				&& !RestConstants.LIST_CATEGORY_CHAT.equals(listData.getCategory())
				&& !RestConstants.LIST_CATEGORY_BRAODCAST.equals(listData.getCategory()))) {
			LOGGER.warn(ERROR_LIST_CATEGORY_MUST_BE_CONTACT_CHAT_OR_BROADCAST);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_LIST_CATEGORY_MUST_BE_CONTACT_CHAT_OR_BROADCAST, null);
		}

		if (listData.getAttributes() == null || listData.getAttributes().isEmpty()) {
			LOGGER.warn(ERROR_AT_LEAST_ONE_LIST_ATTRIBUTE_MUST_BE_SPECIFIED);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_AT_LEAST_ONE_LIST_ATTRIBUTE_MUST_BE_SPECIFIED, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		com.kobil.ssms.kernel.logic.syncservice.list.dto.ListData listDataDto = new com.kobil.ssms.kernel.logic.syncservice.list.dto.ListData();
		listDataDto.setType(listData.getType());
		listDataDto.setCategory(listData.getCategory());
		listDataDto.setAttributes(listData.getAttributes());

		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, listId, listDataDto);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteList [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Deletes a list. 
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of user
	 * 
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if list is successfully deleted.
	 * 
	 * @throws WebApplicationException if list is not deleted successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested list not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - List [$listId] does not exist.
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
	@DELETE
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}")
	@ApiOperation(value = "Delete list", notes="This deletes list referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "List is successfully deleted."), 
			@ApiResponse(code = 400, message = "Invalid input."), 
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId) {

		LOGGER.debug("Start deleteList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		
		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}
		
		String taskId = SyncServiceUtils.getUniqueId();
		
		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, listId);
		
		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteList [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Adds or replaces list members.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of user
	 * @param members The {@link List<UserID>} object contains members of list that have two fields - tenantId and userId
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#CREATED CREATED}, if user attributes are added or overwritten successfully.
	 *
	 * @throws WebApplicationException if user attributes are not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Members data missing.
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
	@PUT
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.MEMBERS)
	@ApiOperation(value = "Create/update members of list", notes="Initially set or reset the all members of the list referenced by listId and tenantId.")
	@ApiResponses(value = {
			 @ApiResponse(code = 201, message = "Members where created/updated successfully"),
			 @ApiResponse(code = 400, message = "Invalid input."),
			 @ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			 @ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteMembersToList(
			@ApiParam(value = "The unique eco system identifier.", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the list.",
			required = true) @PathParam(value = RestConstants.LIST_ID) String listId,
			@ApiParam(value = "The members of the list.", required = true) List<UserID> members) {

		LOGGER.debug("Start addOrOverwriteMembersToList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(LIST_ID, listId).add(MEMBERS, members).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);

		} else if (CollectionUtils.isEmpty(members)) {
			LOGGER.warn(ERROR_MEMBERS_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_MEMBERS_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListMembersSyncTask task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, listId, members);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteMembersToList [tenantId=" + tenantId + "; listId=" + listId
				+ "] result status is " + response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Adds, Removes or Updates list members.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of user
	 * @param members The {@link List<UserID>} object contains members of list that have two fields - tenantId and userId
	 * @param op The operation like 'add' or 'remove'
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if list members are added, updated or removed successfully.
	 *
	 * @throws WebApplicationException if user attributes are not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Members data missing.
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.MEMBERS)
	@ApiOperation(value = "Create/update members of list", notes="Initially set or reset the all members of the list referenced by listId and tenantId.")
	@ApiResponses(value = {
			 @ApiResponse(code = 200, message = "Members where created/updated successfully"),
			 @ApiResponse(code = 400, message = "Invalid input."),
			 @ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			 @ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addRemoveOrUpdateMembersToList(
			@ApiParam(value = "The unique eco system identifier.", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the list.",
			required = true) @PathParam(value = RestConstants.LIST_ID) String listId,
			@ApiParam(value = "The members of the list.", required = true) List<UserID> members,
			@ApiParam(value = "The operation name of Members To List", required = false) @QueryParam(value = RestConstants.OPERATION) String operation) {

		LOGGER.debug("Start addRemoveOrUpdateMembersToList [tenantId=" + tenantId + "; listId=" + listId
				+ "; operation=" + operation + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(LIST_ID, listId).add(MEMBERS, members).add(OPERATION, operation).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);

		} else if (StringUtils.isBlank(operation)) {
			LOGGER.warn(ERROR_INVALID_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_OPERATION, null);

		} else if (RestConstants.OPERATION_KEYS.contains(operation) == false) {
			LOGGER.warn(ERROR_UNKNOWN_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_OPERATION, null);

		} else if (members == null || members.isEmpty()) {
			LOGGER.warn(ERROR_MEMBERS_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(POST_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_MEMBERS_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		SsmsDataSyncAction action  = REMOVE_OPERATION.equalsIgnoreCase(operation) ? 
				SsmsDataSyncAction.POST_REMOVE_RESOURCE_DATA :
				SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA;
		
		ListMembersSyncTask task = new ListMembersSyncTask(action, taskId, tenantId, listId, members);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addRemoveOrUpdateMembersToList [tenantId=" + tenantId + "; listId=" + listId
				+ "; operation=" + operation + "] result status is " + response.getStatus() + ".");

		return response;
	}

	/**
	 * Deletes a members from list.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if members of list is successfully deleted.
	 *
	 * @throws WebApplicationException if members of list is not deleted successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested list not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - List [$listId] does not exist.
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
	@DELETE
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.MEMBERS)
	@ApiOperation(value = "Delete members of list", notes="Delete all members from list referenced by listId and tenantId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Members of list is successfully deleted."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteMembersFromList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId)  {

		LOGGER.debug("Start deleteMembersFromList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListMembersSyncTask task = new ListMembersSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteMembersFromList [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}


	/**
	 * Adds or replaces Senders in List.
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * @param senders The {@code List<UserID>} object contains data related to Senders of List 
	 * 
	 * @return The {@link Response} object with HTTP Status code {@link Status#CREATED CREATED}, if Senders of List are added or overwritten successfully.
	 * 
	 * @throws WebApplicationException if Senders of List is not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Senders data missing.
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.SENDERS)
	@ApiOperation(value = "Create/update senders of list", notes = "This creates or updates the senders of list referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 201, message = "Senders of list is successfully created/updated."), 
			@ApiResponse(code = 400, message = "Invalid input."), 
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteSendersForList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = LIST_ID) String listId,
			@ApiParam(value = "The senders data", required = true) List<UserID> senders) {

		LOGGER.debug("Start addOrOverwriteSendersForList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(LIST_ID, listId).add(SENDERS, senders).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		if (CollectionUtils.isEmpty(senders)) {
			LOGGER.warn(ERROR_SENDERS_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_SENDERS_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListSendersSyncTask task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, listId, senders);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteSendersForList [tenantId=" + tenantId + "; listId=" + listId
				+ "] result status is " + response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Adds, Removes or Updates Senders in List.
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * @param senders The {@link List<UserID>} object contains data related to Senders of List
	 * @param op The operation like 'add' or 'remove' 
	 * 
	 * @return The {@link Response} object with HTTP Status code {@link Status#OK OK}, if Senders of List are added, updated or removed successfully.
	 * 
	 * @throws WebApplicationException if Senders of List is not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Senders data missing.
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.SENDERS)
	@ApiOperation(value = "Create/update senders of list", notes = "This creates or updates the senders of list referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Senders of list is successfully created/updated."), 
			@ApiResponse(code = 400, message = "Invalid input."), 
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addRemoveOrUpdateSendersForList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = LIST_ID) String listId,
			@ApiParam(value = "The senders data", required = true) List<UserID> senders,
			@ApiParam(value = "The operation name of Senders For List", required = false) @QueryParam(value = RestConstants.OPERATION) String operation) {

		LOGGER.debug("Start addRemoveOrUpdateSendersForList [tenantId=" + tenantId + "; listId=" + listId
				+ "; operation=" + operation + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(LIST_ID, listId).add(SENDERS, senders).add(OPERATION, operation).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);

		} else if (StringUtils.isBlank(operation)) {
			LOGGER.warn(ERROR_INVALID_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_OPERATION, null);

		} else if (RestConstants.OPERATION_KEYS.contains(operation) == false) {
			LOGGER.warn(ERROR_UNKNOWN_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_OPERATION, null);
		}

		if (senders == null || senders.isEmpty()) {
			LOGGER.warn(ERROR_SENDERS_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(POST_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_SENDERS_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();
		
		SsmsDataSyncAction action  = REMOVE_OPERATION.equalsIgnoreCase(operation) ? 
				SsmsDataSyncAction.POST_REMOVE_RESOURCE_DATA :
				SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA;

		ListSendersSyncTask task = new ListSendersSyncTask(action, taskId, tenantId, listId, senders);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addRemoveOrUpdateSendersForList [tenantId=" + tenantId + "; listId=" + listId
				+ "; operation=" + operation + "] result status is " + response.getStatus() + ".");

		return response;
	}	

	/**
	 * Deletes a senders from list.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if senders of list is successfully deleted.
	 *
	 * @throws WebApplicationException if senders of list is not deleted successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested list not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - List [$listId] does not exist.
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
	@DELETE
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.SENDERS)
	@ApiOperation(value = "Delete senders from list", notes="Delete all senders from list referenced by listId and tenantId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Senders removed successfully."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteSendersFromList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId)  {

		LOGGER.debug("Start deleteSendersFromList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListSendersSyncTask task = new ListSendersSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteSendersFromList [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Adds or replaces Accessors in List.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * @param accessors The {@code List<UserID>} object contains data related to Accessors of List
	 *
	 * @return The {@link Response} object with HTTP Status code {@link Status#CREATED CREATED}, if Senders of List are added or overwritten successfully.
	 *
	 * @throws WebApplicationException if Accessors of List is not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Accessors data missing.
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.ACCESSORS)
	@ApiOperation(value = "Create/update accessors of list", notes = "This creates or updates the accessors of list referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 201, message = "Accessors of list is successfully created/updated."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addOrOverwriteAccessorsForList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = LIST_ID) String listId,
			@ApiParam(value = "The accessors data", required = true) List<UserID> accessors) {

		LOGGER.debug("Start addOrOverwriteAccessorsForList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION, () -> new RestTraceAttributesBuilder()
				.add(TENANT_ID, tenantId).add(LIST_ID, listId).add(ACCESSORS, accessors).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		if (accessors == null || accessors.isEmpty()) {
			LOGGER.warn(ERROR_ACCESSORS_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(PUT_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_ACCESSORS_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListAccessorsSyncTask task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, tenantId, listId, accessors);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addOrOverwriteAccessorsForList [tenantId=" + tenantId + "; listId=" + listId
				+ "] result status is " + response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Adds, Removes or Updates Accessors in List.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * @param accessors The {@link List<UserID>} object contains data related to Accessors of List
	 * @param op The operation like 'add' or 'remove'
	 *
	 * @return The {@link Response} object with HTTP Status code {@link Status#OK OK}, if Accessors of List are added, updated or removed successfully.
	 *
	 * @throws WebApplicationException if Accessors of List is not added successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Unknown op/operation parameter
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Accessors data missing.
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.ACCESSORS)
	@ApiOperation(value = "Create/update accessors of list", notes = "This creates or updates the accessors of list referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Accessors of list is successfully created/updated."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response addRemoveOrUpdateAccessorsForList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = LIST_ID) String listId,
			@ApiParam(value = "The accessors data", required = true) List<UserID> accessors,
			@ApiParam(value = "The operation name of Accessors in List", required = false) @QueryParam(value = RestConstants.OPERATION) String operation) {

		LOGGER.debug("Start addRemoveOrUpdateAccessorsForList [tenantId=" + tenantId + "; listId=" + listId
				+ "; operation=" + operation + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId)
						.add(ACCESSORS, accessors).add(OPERATION, operation).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);

		} else if (operation == null || operation.trim().isEmpty()) {
			LOGGER.warn(ERROR_INVALID_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_OPERATION, null);


		} else if (RestConstants.OPERATION_KEYS.contains(operation) == false) {
			LOGGER.warn(ERROR_UNKNOWN_OPERATION);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_UNKNOWN_OPERATION, null);
		}

		if (accessors == null || accessors.isEmpty()) {
			LOGGER.warn(ERROR_ACCESSORS_DATA_MISSING);
			throw restServicesHelper.generateErrorMessageAndLog(POST_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_ACCESSORS_DATA_MISSING, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();
		
		SsmsDataSyncAction action  = REMOVE_OPERATION.equalsIgnoreCase(operation) ? 
				SsmsDataSyncAction.POST_REMOVE_RESOURCE_DATA :
				SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA;

		ListAccessorsSyncTask task = new ListAccessorsSyncTask(action, taskId, tenantId, listId, accessors);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("addRemoveOrUpdateAccessorsForList [tenantId=" + tenantId + "; listId=" + listId
				+ "; operation=" + operation + "] result status is " + response.getStatus() + ".");

		return response;
	}	

	/**
	 * Deletes a accessors from list.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK}, if accessors of list is successfully deleted.
	 *
	 * @throws WebApplicationException if accessors of list is not deleted successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * </ul>
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested list not found. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#NOT_FOUND NOT_FOUND} - List [$listId] does not exist.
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
	@DELETE
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.ACCESSORS)
	@ApiOperation(value = "Delete accessors from list", notes="Delete all accessors from list referenced by listId and tenantId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Accessors successfully removed."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response deleteAccessorsFromList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId)  {

		LOGGER.debug("Start deleteAccessorsFromList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);

		} else if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(DELETE_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListAccessorsSyncTask task = new ListAccessorsSyncTask(SsmsDataSyncAction.DELETE, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("deleteAccessorsFromList [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Gets a list from Address Book Server.
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * 
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK} and with a JSON body containing the list object, if list is fetched successfully.
	 * 
	 * @throws WebApplicationException If list couldn't be fetched successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
	 * </ul>
	 * <li>{@link Status#SERVICE_UNAVAILABLE }, if services not available due to heavy load. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#SERVICE_UNAVAILABLE SERVICE_UNAVAILABLE} - The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 * </ul>
	 * <li> {@link Status#INTERNAL_SERVER_ERROR }, if internal server error on synchronizing data or operation timeout. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#REQUEST_TIMEOUT REQUEST_TIMEOUT} - operation timeout, but it might be successfully processed at server.
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Address Book Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab."
	 * <li> {@link RestServicesErrorCode#GENERAL_ERROR GENERAL_ERROR} - Internal Server Error. Please try again after some time.
	 * </ul>
	 * </ul>
	 */
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}")
	@ApiOperation(value = "Get list", notes = "This gets the list referenced by tenantId and listId.")
	@ApiResponses(value = { 
			@ApiResponse(code = 200, message = "List was successfully fetched."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "List does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getList(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId) {

		LOGGER.debug("Start getList [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_LIST, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getList [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Gets all members of that Address Book Server list.
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * 
	 * @return The {@link Response} object with HTTP Status Code, e.g.
	 * <ul>
	 * <li>{@link Status#OK OK} and with a JSON body containing a list of member objects, if members are successfully fetched.
	 * <li>{@link Status#NOT_FOUND NOT_FOUND}, if requested user was not found.
	 * </ul>
	 * 
	 * @throws WebApplicationException If members couldn't be fetched successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.MEMBERS)
	@ApiOperation(value = "Get list of members", notes = "This gets a list of members referenced by tenantId and listId.")
	@ApiResponses(value = { 
			@ApiResponse(code = 200, message = "List of members got successfully."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 404, message = "User does not exist at Address Book Server."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getMembers(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId) {

		LOGGER.debug("Start getMembers [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_MEMBERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListMembersSyncTask task = new ListMembersSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getMembers [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}
	
	/**
	 * Gets all accessors of that Address Book Server list.
	 * 
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 * 
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK} and with a JSON body containing a list of accessor objects, if accessors are successfully fetched.
	 * 
	 * @throws WebApplicationException If accessors couldn't be fetched successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.ACCESSORS)
	@ApiOperation(value = "Get list of accessors", notes = "This gets  alist of accessors referenced by tenantId and listId.")
	@ApiResponses(value = { 
			@ApiResponse(code = 200, message = "List of accessors was successfully fetched."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getAccessors(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId) {

		LOGGER.debug("Start getAccessors [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_ACCESSORS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListAccessorsSyncTask task = new ListAccessorsSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getAccessors [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}

	/**
	 * Gets all senders of that Address Book Server list.
	 *
	 * @param tenantId The id of tenant
	 * @param listId The id of list
	 *
	 * @return The {@link Response} object with HTTP Status Code {@link Status#OK OK} and with a JSON body containing a list of sender objects, if senders are successfully fetched.
	 *
	 * @throws WebApplicationException If senders couldn't be fetched successfully. It contains {@link Response} object with following HTTP {@link Status} codes and response body.
	 * <ul>
	 * <li>{@link Status#BAD_REQUEST}, if invalid user input. The {@link Response} body contains error code - details as follows
	 * <ul>
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid tenantId
	 * <li> {@link RestServicesErrorCode#INVALID_DATA INVALID_DATA} - Invalid listId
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
	@Path("{" + RestConstants.TENANT_ID + "}/{" + RestConstants.LIST_ID + "}/" + RestConstants.SENDERS)
	@ApiOperation(value = "Get list of senders", notes = "This gets  a list of senders referenced by tenantId and listId.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "List of senders got successfully."),
			@ApiResponse(code = 400, message = "Invalid input."),
			@ApiResponse(code = 500, message = "Internal server error on synchronizing data, causes could be Address Book Synchronization is disabled, operation timeout, general error, etc."),
			@ApiResponse(code = 503, message = "The server is currently unable to handle the request due to a temporary overloading, please try again later.") })
	public Response getSenders(
			@ApiParam(value = "The unique identifier of the Tenant", required = true) @PathParam(value = RestConstants.TENANT_ID) String tenantId,
			@ApiParam(value = "The unique identifier of the List", required = true) @PathParam(value = RestConstants.LIST_ID) String listId) {

		LOGGER.debug("Start getSenders [tenantId=" + tenantId + "; listId=" + listId + "].");

		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new RestTraceAttributesBuilder().add(TENANT_ID, tenantId).add(LIST_ID, listId).build());

		if (StringUtils.isBlank(tenantId)) {
			LOGGER.warn(ERROR_INVALID_TENANT_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_TENANT_ID, null);
		}

		if (StringUtils.isBlank(listId)) {
			LOGGER.warn(ERROR_INVALID_LIST_ID);
			throw restServicesHelper.generateErrorMessageAndLog(GET_SENDERS, Status.BAD_REQUEST,
					RestServicesErrorCode.INVALID_DATA, ERROR_INVALID_LIST_ID, null);
		}

		String taskId = SyncServiceUtils.getUniqueId();

		ListSendersSyncTask task = new ListSendersSyncTask(SsmsDataSyncAction.GET, taskId, tenantId, listId);

		Response response = restServicesHelper.registerAndEnqueueTask(task);

		LOGGER.debug("getSenders [tenantId=" + tenantId + "; listId=" + listId + "] result status is "
				+ response.getStatus() + ".");

		return response;
	}
}