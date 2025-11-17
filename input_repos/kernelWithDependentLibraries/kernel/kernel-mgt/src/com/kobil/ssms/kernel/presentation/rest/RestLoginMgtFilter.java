package com.kobil.ssms.kernel.presentation.rest;

import java.io.IOException;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.rest.AbstractRestFilter;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;

/**
 * @author galea.FUERTH
 * 
 */
@WebFilter(filterName = "RestLoginMgtFilter", urlPatterns = "/rest/*", asyncSupported = true)
public class RestLoginMgtFilter extends AbstractRestFilter {

	private static final Logger logger = Logger.getLogger(RestLoginMgtFilter.class);
	
	@Inject
	EntityManagerProducer emp;

	@Inject
	KernelConfigLogic configLogic;

	@Inject
	LocalConfigProvider localConfigProvider;
	
	private int ssmsMgtWebAppPort = 0;
	private boolean checkSecurePort = true;
	

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		WeldRequestContext requestContext = WeldContextUtils.activateRequestContext();
		EntityManager emlocal = null;
		
		try {
			
			tenantCtx.initTenantLight(masterTenant.getKsTenantId());
			
			if (PermissionEscape.isEscape(KnownEscape.ALLOW_REST_LOGIN_NOSSL)) {
				checkSecurePort = false;
				logger.warn("RestLoginFilter is not restricted to a certain (SSL-)port.");
				return;
			} 
		
			emlocal = emp.getUnmanagedEntitymanager();
		
			ConnectionConfig config = configLogic.retrieveConnectionConfig(emlocal, localConfigProvider.getLocalNodeID());
			ssmsMgtWebAppPort = config.getMgtWebAppPort();
		} catch (LogicLayerException | PersistenceException e) {
			ssmsMgtWebAppPort = 8443;
			logger.warn("can't retrieve port configuration", e);
		} catch (KernelTenantException e) {
			logger.error(String.format("can't initilize Master-tenant[%s]", masterTenant.getKsTenantId()), e);
		} finally {
			EntityManagerHelper.close(emlocal);
			WeldContextUtils.deactivateRequestContext(requestContext);
		}
		
	}
	
	@Override
	protected void process(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;

		String sessionId = httpServletRequest.getSession().getId();
		String sessionIdForLog = "[" + sessionId + "]";
		
		int localPort = request.getLocalPort();
		if (checkSecurePort && localPort != ssmsMgtWebAppPort) {
			logger.info(sessionIdForLog + " Rest not supported on this port:" + localPort);
			if (ServletUtils.isAbsSyncRequest(httpServletRequest)) {
				ServletUtils.sendRestFailureResponse(httpServletResponse, RestServicesErrorCode.GENERAL_ERROR,
						"Wrong port: " + localPort);
			} else {
				httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			}
			return;
		}

		chain.doFilter(request, response);
		
	}

}	
