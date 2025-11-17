package com.kobil.ssms.kernel.presentation.jsf;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamException;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;

/**
 * this bean provides the module list for the ssms navigation 
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 */
@Named("moduleNavigationBean")
@ApplicationScoped
public class ModuleNavigationBean {
	private final static Logger logger = LogManager.getLogger(ModuleNavigationBean.class);

	static final String USER_MANUAL = "application.moduleUserManual.";

	@Inject
	@Any
	Instance<JSFModule> allModules;

	@Inject
	SettingsProducer settingsProducer;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	KernelSettingsProducer kernelSettingsProducer;

	@Inject
	LocaleBean localeBean;

	@Inject
	UserSession userSession;

	@Inject
	RolePermissionAssignment rolePermissionAssignment;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	IamConfigHolder iamConfigHolder;

	@Inject
	TenantContext tenantContext;

	/**
	 * put the core module on first place, order the rest alphabetically
	 * 
	 * @author Manuel Hartl / FlexSecure GmbH
	 * 
	 */
	private static class ModuleComparator implements Comparator<JSFModule>, Serializable {

		private static final long serialVersionUID = 1L;

		@Override
		public int compare(JSFModule o1, JSFModule o2) {
			return o1.getPosition() - o2.getPosition();
		}
	}

	public JSFModule[] getList() {
		Iterator<JSFModule> it = allModules.iterator();

		SortedSet<JSFModule> modules = new TreeSet<JSFModule>(new ModuleComparator());
		while (it.hasNext()) {
			JSFModule module = it.next();
			modules.add(module);
		}

		/*
		 * EG: This is only for testing purposes. so that you can switch the Roles dynamically
		 * 
		 */
		if (PermissionEscape.isEscape(KnownEscape.ESCAPE_SUPER_ADMIN_CERT)) {
			Map<String, String> requestMap = FacesContext.getCurrentInstance().getExternalContext()
					.getRequestParameterMap();
			String newRole = null;

			newRole = requestMap.get("SetRole");
			if (newRole != null && !newRole.isEmpty()) {
				List<KernelRole> kernelroles = kernelRoleLogic.getKernelRoles(newRole, true, null);
				if (kernelroles.isEmpty() == false) {
					KernelRole role = kernelroles.get(0); // there can only be one
					if (role != null && rolePermissionAssignment.isValidRole(role.getId())) {
						userSession.setRole(role);
					}
				}
			}

			if (userSession.getRole() == null) {
				KernelRole trole = kernelRoleLogic.getKernelRoles(KernelRoles.SUPER_ADMIN, true, true).get(0); 
				// for dev only, should be present
				userSession.setRole(trole);
			}
		}

		return modules.toArray(new JSFModule[0]);
	}

	public String getBannerText() {
		return kernelSettings.getBannerText();
	}

	public String getBannerColor() {
		return kernelSettings.getBannerColor();
	}
	
	/**
	 * @return advanced setting clientinactivitytimeout in <b>milliseconds</b>
	 */
	public int getClientInactivityTimeout(){
		Validator validator = Validation.buildDefaultValidatorFactory().getValidator(); 
		Set<ConstraintViolation<KernelSettings>> conVios = validator.validateValue(KernelSettings.class, "clientInactivityTimeout", kernelSettings.getClientInactivityTimeout());
		if (conVios.size() > 0) {
			/* the kernelSettings instance has been changed by the GUI and may contain incorrect values accordingly to the validator (DecimalMin/Max)
			 * While this timeout is used in client site script and the timeout is handled over every re-rendering of the page, it will happen, that the invalid
			 * actual value is just handled over to the client script independently of validation result. 
			 * Re-reading the original config for fix is now minor feasible because it overwrites other changed settings. 
			 */
			if (logger.isDebugEnabled()){
				logger.debug(conVios.iterator().next().getMessage()+
						" Re Read the kernel settings from db to handle over the original stored and valid value used by client script.");
			}
			try {
				kernelSettingsProducer.readConfig();
			} catch (SettingsException e) {
				logger.warn("Failed to re-read the kernel settings from database: "+ e.getMessage()+". Reset clientInactivityTimeout to default 900.");
				kernelSettings.setClientInactivityTimeout(900);
			}
		}
		return kernelSettings.getClientInactivityTimeout() * 1000;
	}

	/**
	 * Destroy the session
	 * 
	 * @return logout faces navigation rule (part of webapp-mgt faces-config)
	 */
	public String logout() {
		ExternalContext extCon = FacesContext.getCurrentInstance().getExternalContext();
		HttpSession session = (HttpSession) extCon.getSession(true);

		if(userSession.isIamLogin()) {
			HttpServletRequest request = (HttpServletRequest) extCon.getRequest();
			request.setAttribute("ks_tenantId", tenantContext.getTenantId());
			try {
				request.setAttribute("redirectURL", setupRedirectUrl());
				request.setAttribute("logoutRedirectParameterName", getLogoutRedirectParameterName());
			} catch (IamException e) {
				logger.warn("Iam logout failed.", e);
			}
		}
		// close the session
		session.invalidate();
		logger.info("logout");
		return "logout";
	}

	public String restart() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		sessionMap.remove("selectedModule");

		logger.info("restart - login");
		return "login";
	}

	private String setupRedirectUrl() throws IamException {
		String redirectURL = "";
		String logoutEndpoint = getLogoutEndpoint();
		if (logoutEndpoint.startsWith("/")) {
			String iamUrl = getIAMUrl();
			redirectURL = iamUrl + logoutEndpoint;
		} else {
			redirectURL = logoutEndpoint;
		}
		logger.info(String.format("redirectURL is created: %s", redirectURL));
		return redirectURL;
	}

	/**
	 * Change ${tenantId} with Current tenant
	 *
	 * @return	Full IAM Url after change it.
	 * @throws IamException 
	 */
	private String getIAMUrl() throws IamException {
		if (userSession.isIamLogin()) {
			final String iamURL = iamConfigHolder.getIamUrl(tenantContext.getTenantId()).toString()
					.replace("${tenantId}", tenantContext.getTenantId());
			logger.info(() -> String.format("iamURL is created: %s", iamURL));

			return iamURL;
		}
		return "";
	}

	private String getLogoutEndpoint() throws IamException {
		if (userSession.isIamLogin()) {
			final String logoutEndpoint = iamConfigHolder.getLogoutEndpoint(tenantContext.getTenantId())
					.replace("${tenantId}", tenantContext.getTenantId());
			logger.info(() -> String.format("logoutEndpoint is created: %s", logoutEndpoint));
			return logoutEndpoint;
		}
		return "";
	}

	private String getLogoutRedirectParameterName() throws IamException {
		if (userSession.isIamLogin()) {
			final String logoutRedirectParameterName = iamConfigHolder
					.getLogoutRedirectParameterName(tenantContext.getTenantId());
			logger.info(() -> String.format("logoutRedirectParameterName is created: %s", logoutRedirectParameterName));
			return logoutRedirectParameterName;
		}
		return "";
	}

	/**
	 * #49685 - in case the client has exceeded theclientinactivitytimeout the session will be destroyed
	 * and a user logout will be done. It redirects to expirebyinactivity navigation rule, part of webapp-mgt 
	 * faces config. This referneces to expiredbyinactivity.jsp, part of kernel..noauth resources
	 * @return expiredbyinactivity faces navigation rule (part of webapp-mgt faces-config)
	 */
	public String expiredbyinactivity() {
		// the external context
		ExternalContext extCon = FacesContext.getCurrentInstance().getExternalContext();
		HttpSession session = (HttpSession) extCon.getSession(true);

		if (iamConfigHolder.isEnableIAM(tenantContext.getTenantId())){
			HttpServletRequest request = (HttpServletRequest) extCon.getRequest();
			request.setAttribute("ks_tenantId", tenantContext.getTenantId());
			try {
				request.setAttribute("redirectURL", setupRedirectUrl());
				request.setAttribute("logoutRedirectParameterName", getLogoutRedirectParameterName());
			} catch (IamException e) {
				logger.warn("Iam expiry logout failed.", e);
			}
		}

		// close the session
		session.invalidate();
		logger.info("Session was invalidated due to inactivity");
		return "expiredbyinactivity";
	}

	public String getClusterName() {
		return kernelSettings.getClusterName();
	}

}
