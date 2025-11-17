package com.kobil.ssms.kernel.presentation.jsf.common;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import org.apache.myfaces.trinidad.context.RequestContext;

/**
 * 
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
@Named
@ApplicationScoped
public class ErrorDialog {

	public void ok() {
		RequestContext.getCurrentInstance().returnFromDialog(null, null);
	}
}
