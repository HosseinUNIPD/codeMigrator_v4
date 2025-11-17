package com.kobil.ssms.kernel.presentation.jsf.permissions;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.security.AccessControlException;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.interceptor.AroundInvoke;
import javax.interceptor.Interceptor;
import javax.interceptor.InvocationContext;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.SimplePermission;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;


@Interceptor @CheckPermission("")
public class PermissionCheckInterceptor implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5810439332493021314L;
	
    @Inject
	protected transient JSFKernelBean jsfKernelBean;
    
    @Inject
	protected transient UserSession userSession;

	@Inject
	protected LocaleBean localeBean;    

	@AroundInvoke
	public Object checkPermission(InvocationContext ctx) throws Exception {

		Method m = ctx.getMethod();
		CheckPermission cp = m.getAnnotation(CheckPermission.class);
		FacesContext fc = FacesContext.getCurrentInstance();
		
		if (userSession.isUserinRole(new SimplePermission(cp.value()))) {
			return ctx.proceed();
		} 
		Logger logger = Logger.getLogger(m.getDeclaringClass());

		logger.warn("Operator '"+fc.getExternalContext().getUserPrincipal()+"' has not the required permission '" + cp.value() + "' (call: " + m+")");

		switch (cp.messageFaces()) {
			case FACES_MESSAGE:
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, SSMSMessages.MESSAGE_NO_PERMISSION);
				break;
			case EXCEPTION: 
				throw new AccessControlException(SSMSMessages.getMessage(SSMSMessages.MESSAGE_NO_PERMISSION, localeBean.getLocale()), new SimplePermission(cp.value()));
			
			default:
				break;
		}
		return null;
	}
}
