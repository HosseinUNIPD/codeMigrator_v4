package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.context.RequestContext;

import com.kobil.ssms.kernel.logic.dbresources.LocaleUtils;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;
import com.kobil.utils.ValidationUtils;

/**
 * The add language dialog GUI logic. 
 * 
 * @author Peter Sammer
 * @author Roman Trenda
 * 
 */
@Named("dbTextLanguageBeanKernel")
@SessionScoped
public class DbTextLanguageBean implements Serializable {
	static final String NEW_LANGUAGE_CODE = "newLanguage";

	private static final String EMPTY_STRING = " ";

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(DbTextLanguageBean.class);

	private static final String MESSAGE_LANGUAGE_EMPTY = "dialog.addLanguage.error.language.isempty";;

	@Inject
	protected transient JSFKernelBean jsfKernelBean;

	@Inject
	protected transient LocaleBean localeBean;
	
	@Inject
	transient DbTextResourceBean dbTextResourceBean;

	private String defaultSelectedLanguage;
	private String selectedLanguage;
	private String selectedLanguageCode;
	Hashtable<String, String> availableLanguageCodes;

	/**
	 * Gets the selected language which shall be added.
	 * 
	 * @return	The selected language.
	 */
	public String getSelectedLanguage() {
		return (selectedLanguage == null ? defaultSelectedLanguage : selectedLanguage);
	}

	/**
	 * Gets the selected language ISO code which shall be added.
	 * 
	 * @return	The selected language ISO code.
	 */	
	public String getSelectedLanguageCode() {
		return (selectedLanguageCode == null ? EMPTY_STRING : selectedLanguageCode);
	}

	/**
	 * Sets the language which shall be added.
	 * 
	 * @param selectedLanguage	The language which shall be added.
	 */
	public void setSelectedLanguage(final String selectedLanguage) {
		selectedLanguageCode = EMPTY_STRING;
		if (selectedLanguage == null || selectedLanguage.isEmpty()) {
			this.selectedLanguage = null;
		} else {
			this.selectedLanguage = selectedLanguage;

			selectedLanguageCode = availableLanguageCodes.get(selectedLanguage);
		}
	}

	/**
	 * Gets the default text which shall be displayed when no language is selected. 
	 * 
	 * @return	The default text.
	 */
	public String getDefaultSelectedConstant() {
		return defaultSelectedLanguage;
	}

	/**
	 * Returns all available languages that can be added.
	 * 
	 * @return	All available languages.
	 */
	public List<String> getAvailableLanguages() {
		// get all java language names and codes (names in specific language)
		availableLanguageCodes = LocaleUtils.getLanguageNames2Codes(localeBean.getLocale().getLanguage());

		List<String> alreadyAddedLanguages = dbTextResourceBean.getAvailableLanguages();

		// FIXME: hotfixed this, needs to be adjusted
		if (alreadyAddedLanguages == null) {
			alreadyAddedLanguages = dbTextResourceBean.getRecalcedAvailableLanguages();
		}

		List<String> languages = new ArrayList<String>(availableLanguageCodes.size());
		for (String languageName : availableLanguageCodes.keySet()) {
			if (alreadyAddedLanguages.contains(languageName) == false) {
				languages.add(languageName);
			}
		}		
		
		Collections.sort(languages, String.CASE_INSENSITIVE_ORDER);

		return languages;
	}

	/**
	 * Initialize some data.
	 */
	@PostConstruct
	public void init() {
		// set the default language
		defaultSelectedLanguage = TextResourceMessages.getMessage("view.dbTextResource.select.language.select",
				localeBean.getLocale());			
	}

	/**
	 * Sets the changed language.
	 * 
	 * @param valueChangeEvent		The event which contains the new data. 
	 */
	public void valueChangeListener_selectedLanguage(final ValueChangeEvent valueChangeEvent) {
		setSelectedLanguage((String) valueChangeEvent.getNewValue());
	}

	protected Class<?> getMessageClass() {
		return TextResourceMessages.class;
	}

	/**
	 * Adds a new language resource bundle to the database.
	 */
	public void action_addLanguage() {
		if (ValidationUtils.checkNullOrEmpty(getSelectedLanguage())) {
			LOGGER.error("Error validating input for new language. "
					+ TextResourceMessages.getMessage(MESSAGE_LANGUAGE_EMPTY, Locale.ENGLISH));
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_LANGUAGE_EMPTY,
					getSelectedLanguage());
			return;
		}

		// Hotfix - prevent selecting the default 'empty string' value
		String languageCode = getSelectedLanguageCode();
		if (ValidationUtils.checkNullOrEmpty(languageCode)) {
			LOGGER.error("Error validating input for new language. "
					+ TextResourceMessages.getMessage(MESSAGE_LANGUAGE_EMPTY, Locale.ENGLISH));
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_LANGUAGE_EMPTY,
					getSelectedLanguage());
			return;
		}

		Map<Object, Object> dialogData = new HashMap<Object, Object>();
		dialogData.put(NEW_LANGUAGE_CODE, languageCode);

		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.OK, dialogData);

		// reset the selection;
		selectedLanguage = null;
		selectedLanguageCode = null;
	}

	public void action_cancelDialog() {
		// reset the selection;
		selectedLanguage = null;
		selectedLanguageCode = null;
		
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}

	/**
	 * Gets all available language codes.
	 * 
	 * @return		A table with all available language codes.
	 */
	public Hashtable<String, String> getAvailableLanguageCodes() {
		return availableLanguageCodes;
	}
}
