package com.kobil.ssms.kernel.logic.rest;

import java.io.IOException;

import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Response;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.request.RequestType;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.ServletUtils;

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