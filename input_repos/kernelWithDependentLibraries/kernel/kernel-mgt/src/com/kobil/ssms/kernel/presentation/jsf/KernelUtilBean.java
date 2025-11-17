package com.kobil.ssms.kernel.presentation.jsf;

import java.text.MessageFormat;
import java.util.Date;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantHelper;

/**
 * 
 * @author Simon Kulessa
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
@Named("kernelUtilBean")
@ApplicationScoped
public class KernelUtilBean {

	@Inject
	LocaleBean localeBean;
	
	@Inject
	TenantContext tenantContext;
	
	public String resolveArguments(String message, String[] args) {

		if (args != null && args.length != 0) {
			MessageFormat format = new MessageFormat(message, localeBean.getLocale());
			message = format.format(args, new StringBuffer(), null).toString();
		}

		return message;
	}

	public boolean contains(String message, String sequence) {

		if (message == null || sequence == null) {
			return false;
		}

		return message.contains(sequence);
	}

	public boolean isExpired(Date date) {

		if (date == null) {
			return false;
		}

		return new Date().after(date);
	}
	
	public String tenantIdGUI(KernelTenant kernelTenant) {
		return TenantHelper.getTenantLoginIdUI(kernelTenant);
	}
	
	public String getUserSessionTenantLoginId() {
		return TenantHelper.getTenantLoginIdUI(tenantContext.getTenantId(), tenantContext.isCurrentTenantMaster());
	}
}
