package com.kobil.ssms.kernel.logic.util;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.ws.Holder;

import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.presentation.b2b.Pagination;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.b2b.RangeResult;
import org.apache.commons.lang.StringUtils;

import com.google.gson.Gson;
import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.syncservice.response.RestErrorResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;

/**
 *
 * @author Markus Alberstadt
 *
 */
public class ServletUtils {
	
	public static final String REST_SUBDIRECTORY = "/rest";
	public static final String REST_ABS_SYNC_SUBDIRECTORY = "/absSync";
	public static final String REST_USERS_SUBDIRECTORY = "/users";
	public static final String REST_LISTS_SUBDIRECTORY = "/lists";
	public static final String URL_ABS_SYNC_INDICATOR = REST_SUBDIRECTORY + REST_ABS_SYNC_SUBDIRECTORY;
	public static final String URL_ABS_SYNC_USERS_INDICATOR = REST_SUBDIRECTORY + REST_ABS_SYNC_SUBDIRECTORY + REST_USERS_SUBDIRECTORY;
	public static final String URL_ABS_SYNC_LISTS_INDICATOR = REST_SUBDIRECTORY + REST_ABS_SYNC_SUBDIRECTORY + REST_LISTS_SUBDIRECTORY;
	
	private static final String URL_TENANT_ID_PLACEHOLDER = "{tenantId}";
	private static final String URL_USER_ID_PLACEHOLDER = "{userId}";
	private static final String URL_LIST_ID_PLACEHOLDER = "{listId}";

	private ServletUtils() {

	}

	/**
	 * Check if the given {@link ServletRequest} was redirected by AJP.
	 *
	 * NOTE: If the request contains a SERVER_ADDR we expect that there was a redirect by AJP.
	 *
	 * @param request
	 * 		A {@link ServletRequest} object.
	 *
	 * @return <code>True</code> if the request was redirected by AJP.
	 *         <code>False</code> otherwise.
	 */
	public static boolean isAjpRequest(final ServletRequest request) {
		return request.getAttribute(Constants.SERVER_ADDR) != null;
	}
	
	public static boolean isAbsSyncRequest(HttpServletRequest httpServletRequest) {
		String requestUri = httpServletRequest.getRequestURI().substring(httpServletRequest.getContextPath().length());
		return requestUri.startsWith(URL_ABS_SYNC_INDICATOR);
	}

	public static void sendSoapFault(HttpServletResponse httpServletResponse, String message) throws IOException {
		// https://docs.oracle.com/cd/E24329_01/web.1211/e24965/faults.htm#WSADV624

		httpServletResponse.setStatus(HttpServletResponse.SC_OK);
		fillContentForSoapResponseMessage(httpServletResponse, message);
	}

	/**
	 * This method is for the basic authentication
	 */
	public static void sendAuthorizationRequest(HttpServletResponse httpServletResponse, String message) throws IOException {

		httpServletResponse.setHeader("WWW-Authenticate", "basic realm=\"SSMS SOAP Services\"");
		httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		fillContentForSoapResponseMessage(httpServletResponse, message);

	}

	private static String createResponseMessage (String errorCode,String message){
		return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
				"<S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
				"<S:Body>" +
				"<S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\">" +
				"<faultcode>" + errorCode + "</faultcode>" +
				"<faultstring>" + message + "</faultstring>" +
				"</S:Fault>" +
				"</S:Body>" +
				"</S:Envelope>";

	}

	private static void fillContentForSoapResponseMessage(HttpServletResponse httpServletResponse, String message) throws IOException {
		httpServletResponse.setContentType("text/xml;charset=utf-8");
		if (message.equals("Internal Server Error")) {
			httpServletResponse.getWriter().write(createResponseMessage("GENERAL_ERROR", message));
		} else {
			httpServletResponse.getWriter().write(createResponseMessage("S:Server", message));
		}
		httpServletResponse.getWriter().flush();
		httpServletResponse.getWriter().close();
	}

	public static void sendRestFailureResponse(HttpServletResponse httpServletResponse, RestServicesErrorCode errorCode,
			String message) throws IOException {
		httpServletResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
		httpServletResponse.setContentType("application/json");
		RestErrorResponse restErrorResponse = new RestErrorResponse(errorCode, message);
		httpServletResponse.getWriter().write(new Gson().toJson(restErrorResponse));
		httpServletResponse.getWriter().flush();
		httpServletResponse.getWriter().close();

	}

	public static void setMonitoringStartTime(ServletRequest request) {
		if (request.getAttribute(Constants.MONITORING_START_TIME) == null) {
			request.setAttribute(Constants.MONITORING_START_TIME, System.currentTimeMillis());
		}
	}
	
	public static String getSsmsRequestURITemplate(HttpServletRequest request) {
		if (request == null) {
			return null;
		}
		String requestUri = request.getRequestURI();
		if(ServletUtils.isAbsSyncRequest(request)) {
			/*
			 * Request Uri examples:
			 * /ssms-gui/rest/absSync/users/MasterTnt/id1234
			 * /ssms-gui/rest/absSync/lists/subTenant/abc7890/members
			 * 
			 * For better readability done using arrays but not regex replace
			 */
			List<String> parts = Arrays.asList(requestUri.substring(1).split("/"));
			
			parts.set(4, URL_TENANT_ID_PLACEHOLDER);
			if(requestUri.contains(ServletUtils.URL_ABS_SYNC_USERS_INDICATOR)) {
				parts.set(5, URL_USER_ID_PLACEHOLDER);
			} else if(requestUri.contains(ServletUtils.URL_ABS_SYNC_LISTS_INDICATOR)) {
				parts.set(5, URL_LIST_ID_PLACEHOLDER);
			}
			return StringUtils.join(parts, "/");
		}
		return requestUri;
	}

	public static void fillPaginationResult(Holder<Pagination> pagination, RangeParams rangeParams,
			OrderInput orderInput, RangeResponse<?> rangeResult) {
		if (pagination != null) {
			pagination.value = new Pagination();

			if (rangeParams != null) {
				pagination.value.setRange(new RangeResult(rangeParams.getFrom(), rangeParams.getLimit()));
			}

			if (rangeResult != null) {
				pagination.value.setMoreExist(rangeResult.isMoreExist());

				if (rangeResult.getOrder() != null) {
					pagination.value.setOrder(rangeResult.getOrder());
				} else if (orderInput != null) {
					pagination.value.setOrder(new OrderResult(orderInput));
				}
			}
		}
	}
}
