package com.kobil.ssms.kernel.presentation.rest;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 
 * @author Tarana Desai
 *
 */
public class RestConstants {
	
	public static final String TENANT_ID = "tenantId";
	public static final String USER_ID = "userId";
	public static final String LIST_ID = "listId";
	public static final String USER_DATA = "userData";
	public static final String LIST_DATA = "listData";
	public static final String ATTRIBUTES = "attributes";
	public static final String ATTRIBUTE_TYPE = "attributeType";
	public static final String OPERATION = "op";
	public static final String AFFILIATIONS = "affiliations";
	public static final String LISTS = "lists";
	public static final String MEMBERS = "members";
	public static final String SENDERS = "senders";
	public static final String ACCESSORS = "accessors";
	public static final String USER_AFFILIATIONS = "userAffiliations";
	public static final String ERROR_INVALID_OPERATION = "Invalid op/operation parameter";
	public static final String ERROR_UNKNOWN_OPERATION = "Unknown op/operation parameter";
	public static final String ERROR_INVALID_TENANT_ID = "Invalid tenantId";

	public static final String LIST_TYPE_STATIC = "static";
	public static final String LIST_CATEGORY_CONTACT = "contact";
	public static final String LIST_CATEGORY_CHAT = "chat";
	public static final String LIST_CATEGORY_BRAODCAST = "broadcast";

	public static final String TRACING_RESPONSE_ANNOTATION = "REST-Service response";
	public static final String TRACING_REQUEST_ANNOTATION = "REST-Service request";

	public static final String TRACING_INPUT_PREFIX = "ssms.rest.input.";
	public static final String TRACING_RESPONSE_PREFIX = "ssms.response.";

	// allowed keys for attributes
	public static final List<String> USER_ATTRIBUTES_KEYS = Collections.singletonList(LIST_TYPE_STATIC);
	
	public static final List<String> OPERATION_KEYS = Arrays.asList("add", "remove");
	
	public static final String MESSAGE = ", message=";
	
	public static final String GENERAL_ERROR_MSG = "Internal Server Error. Please try again after some time.";
	
	public static final String WAIT_INTRRUPTED_ERROR_MSG = "Internal Server Error. Please try again after some time.";
	
	public static final String OPERATION_TIMEOUT_ERROR_MSG = "Operation timeout, but it might processed successfully at server.";
	
	public static final String SERVICE_UNAVAILABLE_ERROR_MSG = "The server is currently unable to handle the request due to a temporary overloading, please try again later.";
}
