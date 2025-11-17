package com.kobil.ssms.kernel.presentation.jsf.util;

import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.inject.Inject;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.model.RowKeySet;

import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Simon Kulessa
 *
 */
//ThreadSafe
@ApplicationScoped
public class JSFKernelBean {

	private static final Logger logger = Logger.getLogger(JSFKernelBean.class);

	@Inject
	LocaleBean localeBean;

	public FacesContext getFacesContext() {
		FacesContext context = FacesContext.getCurrentInstance();
		return context;
	}

	public RequestContext getRequestContext() {
		RequestContext context = RequestContext.getCurrentInstance();
		return context;
	}
	
	public Map<String, Object> getPageFlowScope() {
		return getRequestContext().getPageFlowScope();
	}
	
	public void addFacesMessage(final Severity severity, final Class<?> messageClass, final String messageKey, Object... data) {
      	if (getFacesContext() != null) {
    		String msg = SSMSMessages.getMessage(messageClass.getName(), messageKey, localeBean.getLocale(), data);
    		logger.info(msg);
      		FacesMessage facesMessage = new FacesMessage(severity, msg, null);
      		getFacesContext().addMessage(null, facesMessage);	
      	}
	}	

	public void addFacesMessage(final Severity severity, String message) {
		if (getFacesContext() != null) {
			logger.info(message);
			FacesMessage facesMessage = new FacesMessage(severity, message, null);
			getFacesContext().addMessage(null, facesMessage);	
		}
	}
	
	public void addPartialTarget(UIComponent component) {
		if (component != null) {
			getRequestContext().addPartialTarget(component);
		}
	}

	public void handleNavigation(String redirectTarget) {
		logger.info("redirectTarget=" + redirectTarget);
		FacesContext ctx = getFacesContext();
		ctx.getApplication().getNavigationHandler().handleNavigation(ctx, "", redirectTarget);
	}

	public void renderJSFResponse() {
		FacesContext ctx = getFacesContext();
		if (ctx != null) {
			ctx.renderResponse();
		}
	}

	public Object getPageFlowScopeParameter(Object key) {
		return getPageFlowScope().get(key);
	}

	/**
	 * Iterates over the selected elements of the given table. 
	 * If no element was selected message key and message class parameters are used to return an unique error message.
	 * 
	 * @param table			reference to the table component
	 * @param processor		reference to the processor, that handles the processing of the selected entries
	 * @param messageKey	the key of the message (inside the resource file)
	 * @param messageClass	the module specific message class
	 * @param reset			whether the selected items should be cleared after the processing
	 *
	 * @return				TRUE, if an selected element was processed
	 * 						FALSE, otherwise
	 */
    public boolean processSelection(final UIXTable table, TableSelectionProcessingInterface processor, String messageKey, Class<?> messageClass, boolean reset) {
        RowKeySet keys = table.getSelectedRowKeys();
        if (checkSelected(keys, messageKey, messageClass)) {

            Object oldKey = table.getRowKey();

            for (Object o : keys) {

                table.setRowKey(o);
                if (table.getRowData() != null) {
                	processor.process(table.getRowData());
                }
            }

            // restore the old key
            table.setRowKey(oldKey);

            if (reset) {
            	table.getSelectedRowKeys().clear();
            }

            return true;
        }

        return false;
    }

	/**
	 * Iterates over the selected elements of the given table. 
	 * If no element was selected message key and message class parameters are used to return an unique error message.
	 * 
	 * @param table			reference to the table component
	 * @param processor		reference to the processor, that handles the processing of the selected entries
	 * @param messageKey	the key of the message (inside the resource file)
	 * @param messageClass	the module specific message class
	 *
	 * @return				TRUE, if an selected element was processed
	 * 						FALSE, otherwise
	 */
    public boolean processSelection(final UIXTable table, TableSelectionProcessingInterface<?> processor, String messageKey, Class<?> messageClass) {
    	return processSelection(table, processor, messageKey, messageClass, true);
    }

    /**
     * Checks if at least one element is selected in the table. If none is
     * selected write a warning message and render the response.
     * 
     * @param set
     *            	the selected rows
     * @param messageKey
     * 				the key of the message (inside the resource file)
     * @param messageClass
     * 				the module specific message class
     * @return <code>true</code> if at least one is selected, <code>false</code>
     *         otherwise.
     */
    public boolean checkSelected(RowKeySet set, String messageKey, Class<?> messageClass) {

		if (set == null) {
			throw new IllegalArgumentException("The keySet reference is undefined");
		}

        if (set.size() <= 0) {
            FacesContext ctx = getFacesContext();
            if (ctx != null) {
	            String msg = SSMSMessages.getMessage(messageClass.getName(), messageKey, localeBean.getLocale());
	    		logger.info(msg);
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
	
	            // end of the cycle. directly render the page
	            ctx.renderResponse();
            }
            return false;
        }

        return true;
    }
    
    /**
     * return localized message by message key
     * @param messageClass - message class where the message key is defined
     * @param messageKey 
     * @param data - parameter for the message
     * @return
     */
    public String getMessage(final Class<?> messageClass, final String messageKey, Object... data){
		return SSMSMessages.getMessage(messageClass.getName(), 
	                messageKey,
	                localeBean.getLocale(),
				    data);    	
    }
}
