package com.kobil.ssms.kernel.logic.logic.rest;

import java.io.IOException;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.request.RequestType;
import com.kobil.ssms.kernel.logic.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.ServletUtils;

public abstract class AbstractRestFilter implements Filter {

	@Inject
	protected TenantContext tenantCtx;

	@Inject
	protected MasterTenant masterTenant;

	@Inject
	protected TraceManager traceManager;

	@Inject
	private RequestsStatisticsManager requestsStatisticsManager;

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		ServletUtils.setMonitoringStartTime(request);
		try {
			process(request, response, chain);
			incJmxStatistics(request, ((HttpServletResponse) response)
					.getStatus() == Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
		} catch (Exception e) {
			incJmxStatistics(request, true);
			throw e;
		}
	}

	private void incJmxStatistics(ServletRequest request, boolean isFailed) {
		if (request instanceof HttpServletRequest && requestsStatisticsManager.isEnabledREST()) {
			HttpServletRequest httpServletRequest = (HttpServletRequest) request;
			if (httpServletRequest.getAttribute(Constants.MONITORING_START_TIME) != null) {
				requestsStatisticsManager.writeStatistics(RequestType.REST,
						ServletUtils.getSsmsRequestURITemplate(httpServletRequest),
						(long) httpServletRequest.getAttribute(Constants.MONITORING_START_TIME), isFailed);
			}
		}
	}

	protected abstract void process(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException;

	@Override
	public void destroy() {
		// nothing to do
	}

}