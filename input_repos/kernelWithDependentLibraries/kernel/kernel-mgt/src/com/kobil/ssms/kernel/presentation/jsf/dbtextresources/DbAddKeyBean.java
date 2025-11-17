package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;
import com.kobil.utils.ValidationUtils;

/**
 * The add key dialog GUI logic.
 * 
 * @author  Roman Trenda
 *
 */
@Named("dbAddKeyBeanKernel")
@RequestScoped
public class DbAddKeyBean implements Serializable {

	static final String NEW_KEY = "newKey";
	static final String NEW_VALUE = "newValue";

	private static final long serialVersionUID = 1L;

	// private static final Logger LOGGER = Logger.getLogger(DbAddKeyBean.class);

	private static final String MESSAGE_KEY_EMPTY = "dialog.addKey.error.key.isempty";
	private static final String MESSAGE_KEY_CONTAINS_BLANK = "dialog.addKey.error.key.containsblanks";
	private static final String MESSAGE_KEY_EXISTS_ALREADY = "dialog.addKey.error.key.existsalready";

	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	protected transient LocaleBean localeBean;

	@Inject
	transient DbTextResourceBean dbTextResourceBean;

	/**
	 * dialog properties
	 */
	private String newKey;

	private String newValue;

	/**
	 * Gets the new key.
	 * 
	 * @return	The new key.
	 */
	public String getNewKey() {
		return newKey;
	}

	/**
	 * Sets the new key.
	 * 
	 * @param newKey	The new key.
	 */
	public void setNewKey(String newKey) {
		this.newKey = newKey;
	}

	/**
	 * Gets the new value.
	 * 
	 * @return	The value of the key.
	 */
	public String getNewValue() {
		return newValue;
	}

	/**
	 * Sets the value of the key.
	 * 
	 * @param newValue	The value of the key.
	 */
	public void setNewValue(String newValue) {
		this.newValue = newValue;
	}

	/**
	 * Returns the message class for this bean.
	 * @return	The message class.
	 */
	protected Class<?> getMessageClass() {
		return TextResourceMessages.class;
	}

	/**
	 * Continues action when the "OK" button was pressed.
	 */
	public void action_continueAction() {
		if (ValidationUtils.checkNullOrEmpty(getNewKey())) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_KEY_EMPTY,
					getNewValue());
			return;
		}

		if (getNewKey().contains(" ")) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_KEY_CONTAINS_BLANK,
					getNewValue());
			return;
		}

		if (dbTextResourceBean.getTextResourceValues() != null
				&& dbTextResourceBean.getTextResourceValues().contains(new TextResourceValue(getNewKey(), null))) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_KEY_EXISTS_ALREADY,
					getNewValue());

			return;
		}

		Map<Object, Object> dialogData = new HashMap<Object, Object>();
		dialogData.put(NEW_KEY, getNewKey());
		dialogData.put(NEW_VALUE, getNewValue());

		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.OK, dialogData);
	}

	/**
	 * Continues the action when the "Cancel" button was pressed.
	 */
	public void action_cancelDialog() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(final UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

}
