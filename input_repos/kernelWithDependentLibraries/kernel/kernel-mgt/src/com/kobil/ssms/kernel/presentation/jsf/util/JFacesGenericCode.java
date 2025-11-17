package com.kobil.ssms.kernel.presentation.jsf.util;

import java.util.Locale;

import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;

import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.model.RowKeySet;

import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * Generic processing of Trinidad table rows
 * 
 * @author Simon Kulessa / FlexSecure GmbH
 * @deprecated use @link{JSFKernelBean}
 */
@Deprecated
public class JFacesGenericCode {

	/**
	 * Iterates over the selected elements of the given table. 
	 * If no element was selected message key and message class parameters are used to return an unique error message.
	 * 
	 * @param table			reference to the table component
	 * @param processor		reference to the processor, that handles the processing of the selected entries
	 * @param messageKey	the key of the message (inside the resource file)
	 * @param messageClass	the module specific message class
	 * @return				TRUE, if an selected element was processed
	 * 						FALSE, otherwise
	 */
    public static boolean processSelection(final UIXTable table, TableSelectionProcessingInterface processor, String messageKey, Class<?> messageClass) {

    	assert (table != null);
    	assert (processor != null);
    	assert (messageKey != null);
    	assert (messageClass != null);
    	
        RowKeySet keys = table.getSelectedRowKeys();
        if (checkSelected(keys, messageKey, messageClass)) {

            Object oldKey = table.getRowKey();

            for (Object o : keys) {

                table.setRowKey(o);
                processor.process(table.getRowData());
            }

            // restore the old key
            table.setRowKey(oldKey);
            table.getSelectedRowKeys().clear();

            return true;
        }

        return false;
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
    public static boolean checkSelected(RowKeySet set, String messageKey, Class<?> messageClass) {

		if (set == null) {
			throw new IllegalArgumentException("The keySet reference is undefined");
		}

        if (set.size() <= 0) {
            // set a warning
            FacesContext context = FacesContext.getCurrentInstance();
            Locale locale = context.getViewRoot().getLocale();
            context.addMessage(null, new FacesMessage(
            		
                    FacesMessage.SEVERITY_ERROR, SSMSMessages.getMessage(
                    		messageClass.getName(),
                    		messageKey,
                            locale), null));
            // end of the cycle. directly render the page
            context.renderResponse();
            return false;
        }

        return true;
    }

	/**
	 * Adds a global faces message without details.
	 *
	 * @param severity			Severity Level (Error or Info)
	 * @param messageClass		message class
	 * @param messageKey		a resource file key corresponding to the message class
	 * @param data				additional message data
	 * @deprecated use #link {@link #addFacesMessage(Severity, String, String, Locale, Object...)}
	 *             or #link {@link JSFKernelBean#addFacesMessage(Severity, String, String, Object...)} instead
	 */
    @Deprecated
	public static void addFacesMessage(final Severity severity,
			final String messageClass, final String messageKey, Object... data) {

    	addFacesMessage(severity, messageClass, messageKey, 
						FacesContext.getCurrentInstance().getViewRoot().getLocale(), 
						data);
	}
	
	public static void addFacesMessage(final Severity severity, final String messageClass, final String messageKey, final Locale locale, Object... data) {

		// others severity levels won't be displayed currently
		assert (severity == FacesMessage.SEVERITY_ERROR || severity == FacesMessage.SEVERITY_WARN || severity == FacesMessage.SEVERITY_INFO);
		assert messageClass != null;
		assert messageKey != null;
		
      	FacesMessage facesMessage = 
      		new FacesMessage(
      			severity, 
      			SSMSMessages.getMessage(messageClass, 
      					                messageKey,
      					                locale,
      								    data), 
      									"");
        FacesContext.getCurrentInstance().addMessage(null, facesMessage);	
	}	
	
	public static void addFacesMessage(final Severity severity, String message) {
		FacesMessage facesMessage = new FacesMessage(severity, message, "");
		FacesContext.getCurrentInstance().addMessage(null, facesMessage);	
	}
	
    
	public static void addPartialTarget(UIComponent component) {
		if (component != null) {
			RequestContext.getCurrentInstance().addPartialTarget(component);
		}
	}

	public static final void renderJSFResponse() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (ctx != null) {
			ctx.renderResponse();
		}
	}

	public static Object getPageFlowScopeParameter(Object key) {

		RequestContext rc = RequestContext.getCurrentInstance();
		if ( (rc == null) || (rc.getPageFlowScope() == null)) {
			return null;
		}

		return rc.getPageFlowScope().get(key);
	}
}
