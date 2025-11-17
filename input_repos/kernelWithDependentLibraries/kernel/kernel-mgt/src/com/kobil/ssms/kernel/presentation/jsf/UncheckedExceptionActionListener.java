package com.kobil.ssms.kernel.presentation.jsf;

import java.security.AccessControlException;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

import javax.el.MethodExpression;
import javax.faces.FacesException;
import javax.faces.application.Application;
import javax.faces.application.NavigationHandler;
import javax.faces.application.ViewHandler;
import javax.faces.component.ActionSource;
import javax.faces.component.ActionSource2;
import javax.faces.component.UIComponent;
import javax.faces.component.UIViewRoot;
import javax.faces.context.FacesContext;
import javax.faces.el.EvaluationException;
import javax.faces.el.MethodBinding;
import javax.faces.el.MethodNotFoundException;
import javax.faces.event.ActionEvent;
import javax.faces.event.ActionListener;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.context.RequestContext;

import com.kobil.ssms.kernel.logic.licencing.LicenceException;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Christian Valentin
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class UncheckedExceptionActionListener implements ActionListener {

	private static final Logger logger = Logger.getLogger(UncheckedExceptionActionListener.class);

	@Override
	public void processAction(ActionEvent event) {

		try {
			processActionFromFacesImpl(event);
		} catch (RuntimeException e) {
			FacesContext facesContext = FacesContext.getCurrentInstance();
			if (facesContext == null) {
				logger.error("unable to handle exception (facesContext==null)", e);
				return;
			}
			Application application = facesContext.getApplication();
			if (application == null) {
				logger.error("unable to handle exception (application==null)", e);
				return;
			}
			if (containsExceptionInStackTrace(e, LicenceException.class)) {
				handleExceptionDialog(SSMSMessages.MESSAGE_LICENCE_CHECK_FAILED, facesContext, application);
			} else if (containsExceptionInStackTrace(e, AccessControlException.class)) {
				handleExceptionDialog(SSMSMessages.MESSAGE_NO_PERMISSION, facesContext, application);
			} else {
				logger.error("Unexpected Exception: ", e);
				NavigationHandler navigationHandler = application.getNavigationHandler();
				navigationHandler.handleNavigation(facesContext, null, "uncheckedExceptionNavigation");
			}
			facesContext.renderResponse();
		} catch (Error e) {
			logger.error("unable to handle exception (facesContext==null)", e);
			throw e;
		}
	}

	private void handleExceptionDialog(String message, FacesContext facesContext, Application application) {
		ViewHandler viewHandler = application.getViewHandler();
		UIViewRoot dialog = viewHandler.createView(facesContext, "/helpdesk/error_dialog.jsp");

		Map<String, Object> properties = new HashMap<String, Object>();
		properties.put("width", new Integer(250)); // FIXME: Must be set in CSS
													// / JSP / XHTML
		properties.put("height", new Integer(150)); // FIXME: Must be set in CSS
													// / JSP / XHTML

		RequestContext requestContext = RequestContext.getCurrentInstance();
		requestContext.getPageFlowScope().put("errorMessage",
				SSMSMessages.getMessage(message, facesContext.getViewRoot().getLocale()));

		requestContext.launchDialog(dialog, null, // not launched from
													// any component
				null, // no particular parameters
				true, // show it in a dialog
				properties);
	}

	/**
	 * copied from jsf-impl-2.0.2-b10
	 * 
	 * @param event
	 */
	private void processActionFromFacesImpl(ActionEvent event) {
		UIComponent source = event.getComponent();
		logger.info(MessageFormat.format("GUI-action: process {0} attributes={1}", source.getId(), source.getAttributes()));

		String outcome = null;
		String elString = null;

		FacesContext context = FacesContext.getCurrentInstance();
		// current way of doing it
		if (source instanceof ActionSource2) {
			ActionSource2 actionSource2 = (ActionSource2) source;
			MethodExpression methodExpression = actionSource2.getActionExpression();
			if (methodExpression != null) {
				try {
					Object invokeResult;
					if (null != (invokeResult = methodExpression.invoke(context.getELContext(), null))) {
						outcome = invokeResult.toString();
					}
				} catch (RuntimeException e) {
					logger.error(e.getMessage(), e);
					throw new FacesException(methodExpression.getExpressionString() + ": " + e.getMessage(), e);
				}
				elString = methodExpression.getExpressionString();
			}
		} else
		// Some old trinidad components seem to need this - else we could remove
		// the next section
		if (source instanceof ActionSource) {
			ActionSource actionSource = (ActionSource) source;
			MethodBinding binding = actionSource.getAction();
			if (binding != null) {
				try {
					Object invokeResult;
					if (null != (invokeResult = binding.invoke(context, null))) {
						outcome = invokeResult.toString();
					}
					// else, default to null, as assigned above.
				} catch (MethodNotFoundException e) {
					logger.error(e.getMessage(), e);
					throw new FacesException(binding.getExpressionString() + ": " + e.getMessage(), e);
				} catch (EvaluationException e) {
					logger.error(e.getMessage(), e);
					throw new FacesException(binding.getExpressionString() + ": " + e.getMessage(), e);
				}
				elString = binding.getExpressionString();
			}
		}
		Application application = context.getApplication();
		// Retrieve the NavigationHandler instance..
		NavigationHandler navHandler = application.getNavigationHandler();

		// Invoke nav handling..
		logger.info(MessageFormat.format("GUI-action: {0}: elString={1}; outcome={2}", source.getId(), elString, outcome));
		navHandler.handleNavigation(context, elString, outcome);

		// Trigger a switch to Render Response if needed
		context.renderResponse();
	}

	private static boolean containsExceptionInStackTrace(Throwable e, Class<? extends Exception> clazz) {
		if (clazz.isAssignableFrom(e.getClass())) {
			return true;
		}
		if (e.getCause() == null) {
			return false;
		}
		return containsExceptionInStackTrace(e.getCause(), clazz);
	}
}
