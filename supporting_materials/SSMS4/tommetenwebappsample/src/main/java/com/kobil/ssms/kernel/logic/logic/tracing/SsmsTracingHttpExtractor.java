/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.tracing;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.kernel.logic.logic.util.ServletUtils;

import io.opencensus.contrib.http.HttpExtractor;

/**
 * @author Emil Seytveliev
 *
 */
public class SsmsTracingHttpExtractor extends HttpExtractor<HttpServletRequest, HttpServletResponse> {

	@Override
	public String getHost(HttpServletRequest request) {
		return request.getServerName();
	}

	@Override
	public String getMethod(HttpServletRequest request) {
		return request.getMethod();
	}

	@Override
	public String getPath(HttpServletRequest request) {
		return ServletUtils.getSsmsRequestURITemplate(request);
	}

	@Override
	public String getUserAgent(HttpServletRequest request) {
		return request.getHeader("User-Agent");
	}

	@Override
	public int getStatusCode(@Nullable HttpServletResponse response) {
		if (response != null) {
			return response.getStatus();
		}
		return 0;
	}

	@Override
	public String getUrl(HttpServletRequest request) {
		String queryString = StringUtils.isNotEmpty(request.getQueryString()) ? "?" + request.getQueryString() : StringUtils.EMPTY;
		return request.getRequestURL().toString() + queryString;
	}

	@Override
	public String getRoute(HttpServletRequest request) {
		return StringUtils.EMPTY;
	}

}
