package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.UploadedFile;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.dbresources.LocaleUtils;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue.TextResourceValueState;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;

import static com.kobil.ssms.kernel.presentation.jsf.dbtextresources.DbDeletionBean.MESSAGE_LANGUAGE_DELETED;

/**
 * The text resource view logic implementation.
 * 
 * @author Peter Sammer
 * @author Roman Trenda
 * 
 */
@SessionScoped
@Named("dbTextResourceBeanKernel")
public class DbTextResourceBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(DbTextResourceBean.class);

	private static final String MESSAGE_KEY_ADDED = "dialog.addKey.info.key.added";
//	private static final String MESSAGE_LANGUAGE_ADDED = "dialog.addLanguage.info.language.added";
	public static final String MESSAGE_SELECT_AT_LEAST_ONE_ITEM = "view.dbTextResources.warning.selectOne.text";
	private static final String MESSAGE_DATA_IMPORTED = "view.dbTextResources.info.dataImported";
	private static final String MESSAGE_UNSAVED = "view.dbTextResource.unsaved";
	private static final String MESSAGE_UNSAVED_LANGUAGE = "view.dbTextResource.unsaved.language";
	private static final String MESSAGE_SELECT_FILE = "view.dbTextResource.selectFile";
	private static final String MESSAGE_UNABLE_TO_UPLOAD = "view.dbTextResource.fileHandling.fileUpload.error";
	private static final String MESSAGE_SAVED = "view.dbTextResource.saved";
	private static final String MESSAGE_LANGUAGE_DELETING = "view.dbTextResources.warning.language.deleting";

	private Map<FacesMessage.Severity, String> resultMessageMap = new HashMap<>();
	private String deletedLanguage = "";

	@Inject
	protected transient JSFKernelBean jsfKernelBean;

	@Inject
	protected transient KernelCommunicationInterface kernelCommunication;

	@Inject
	protected transient LocaleBean localeBean;

	private Locale currentLocale;

	private transient List<TextResourceValue> textResourceValues;

	// this maps store changed but unsaved data when switching between modules so the changed data can be restored
	// when switching back
	private transient Map<String, String> moduleSelectedLanguage;
	private transient Map<String, List<TextResourceValue>> moduleSelectedTextResources;

	private transient TextResourceValue selectedTextResourceValue;

	private transient UploadedFile propertiesFile;

	private ComponentReference<UIXTable> table;

	private ComponentReference<UIComponent> input;

	private ComponentReference<UIXComponent> messageDisplay;

	private ComponentReference<UIXComponent> bindDropdown;

	private ComponentReference<UIXComponent> bindButton;

	private boolean changedLanguage = false;

	@Inject
	transient DbTextResources dbTextResources;

	@Inject
	transient DbTextLanguageBean dbTextLanguageBean;

	private String defaultSelectedLanguage;
	private List<String> availableLanguages;
	private Set<String> temporaryAddedLanguages;
	private String selectedIsoLanguage;

	private String previousSelectedModule;

	/**
	 * Sets the message component.
	 * 
	 * @param messageDisplay		The message component.
	 */
	public void setMessageDisplay(final UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/**
	 * Gets the message component.
	 * 
	 * @return	The message component.
	 */
	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	/**
	 * Sets the data table.
	 * 
	 * @param table		The table.
	 */
	public void setDataTable(final UIXTable table) {
		this.table = ComponentReference.newUIComponentReference(table);
	}

	/**
	 * Gets the data table.
	 * 
	 * @return		The data table.
	 */
	public UIXTable getDataTable() {
		return this.table == null ? null : this.table.getComponent();
	}

	/**
	 * Gets the component.
	 *
	 * @return		The component.
	 */
	public UIXComponent getBindDropdown() {
		return bindDropdown == null ? null : bindDropdown.getComponent();
	}

	/**
	 * Sets the component.
	 *
	 * @param bindDropdown		The component.
	 */
	public void setBindDropdown(UIXComponent bindDropdown) {
		this.bindDropdown = ComponentReference.newUIComponentReference(bindDropdown);
	}

	/**
	 * Gets the component.
	 *
	 * @return		The component.
	 */
	public UIXComponent getBindButton() {
		return bindButton == null ? null : bindButton.getComponent();
	}

	/**
	 * Sets the component.
	 *
	 * @param bindButton		The component.
	 */
	public void setBindButton(UIXComponent bindButton) {
		this.bindButton = ComponentReference.newUIComponentReference(bindButton);
	}

	/**
	 * @return	the changedLanguage.
	 */
	public boolean isChangedLanguage() {
		return changedLanguage;
	}

    /**
     * Sets the component.
     *
     * @param input		The component.
     */
    public void setInput(final UIComponent input) {
        this.input = ComponentReference.newUIComponentReference(input);
    }

    /**
     * Gets the compunent.
     *
     * @return		The component.
     */
    protected UIComponent getInput() {
        return this.input == null ? null : this.input.getComponent();
    }

	/**
	 * Informs about changed value.
	 * 
	 * @param valueChangeEvent		The event which contains the changed data.
	 */
	public void valueChangeListener_valueChanged(final ValueChangeEvent valueChangeEvent) {
		jsfKernelBean.addPartialTarget(getInput());
	}

	/**
	 * Sets the selected language.
	 * 
	 * @param valueChangeEvent		The event which contains the new data. 
	 */
	public void valueChangeListener_selectedLanguage(final ValueChangeEvent valueChangeEvent) {
		if (isChangedData()) {
			return;
		}

		setSelectedLanguage((String) valueChangeEvent.getNewValue());
	}

	/**
	 * Adds a new text resource to the selected language. 
	 * 
	 * @param returnEvent		The event which contains the new data. 
	 */
	public void returnListener_addTextResources(final ReturnEvent returnEvent) {
		if (ConfirmationBean.OK.equals(returnEvent.getReturnValue())) {
			Map<Object, Object> dialogData = returnEvent.getReturnParameters();

			// get the data for the new text resource
			String newKey = (String) dialogData.get(DbAddKeyBean.NEW_KEY);
			String newValue = (String) dialogData.get(DbAddKeyBean.NEW_VALUE);

			// create the new text resource...
			TextResourceValue newTextResourceValue = new TextResourceValue(newKey, newValue,
					TextResourceValueState.ADDED);

			if (textResourceValues == null) {
				textResourceValues = new ArrayList<TextResourceValue>();
			}

			// ...dialogData.and add the text resource
			textResourceValues.add(newTextResourceValue);

			// some logging
			LOGGER.info("Key [" + newKey + "] added temporary for language [" + getSelectedLanguage() + "].");

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_KEY_ADDED, newKey);
		}
	}

	/**
	 * Adds a new language to the list of available languages. 
	 * 
	 * @param returnEvent		The event which contains the new data. 
	 */
	public void returnListener_addLanguage(final ReturnEvent returnEvent) {
		if (ConfirmationBean.OK.equals(returnEvent.getReturnValue())) {
			Map<Object, Object> dialogData = returnEvent.getReturnParameters();

			// get the new language
			String isoLanguage = (String) dialogData.get(DbTextLanguageBean.NEW_LANGUAGE_CODE);

			if (temporaryAddedLanguages == null) {
				temporaryAddedLanguages = new HashSet<String>();
			}

			// and add the new language
			temporaryAddedLanguages.add(isoLanguage);
			
			selectedIsoLanguage = isoLanguage;

			changedLanguage = true;
//
//			// some logging
//			Hashtable<String, String> languages = LocaleUtils.getLanguageCodes2Names(localeBean.getLocale()
//					.getLanguage());
//			
//			String languageName = languages.get(isoLanguage);
//
//			LOGGER.info("Language " + languageName + " added temporary.");
//
//			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_LANGUAGE_ADDED,
//					languageName);
		}
	}

	public void returnListener_removeLanguage(final ReturnEvent returnEvent) {
		if (ConfirmationBean.OK.equals(returnEvent.getReturnValue())) {
			if (!resultMessageMap.isEmpty()) {
				if (resultMessageMap.get(FacesMessage.SEVERITY_INFO) != null) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), resultMessageMap.get(FacesMessage.SEVERITY_INFO), deletedLanguage);
				} else if (resultMessageMap.get(FacesMessage.SEVERITY_WARN) != null) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), resultMessageMap.get(FacesMessage.SEVERITY_WARN), deletedLanguage);
				} else if (resultMessageMap.get(FacesMessage.SEVERITY_ERROR) != null) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), resultMessageMap.get(FacesMessage.SEVERITY_ERROR), deletedLanguage);
				}
			}
			jsfKernelBean.addPartialTarget(getBindDropdown());
			jsfKernelBean.addPartialTarget(getBindButton());
		}
	}

	/**
	 * Saves the changed text resources.
	 */
	@CheckPermission(value = KernelPermissions.S_DB_TEXT_RESOURCE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_save() {
		Properties properties = new Properties();

		// create properties from edited data
		if (textResourceValues != null) {
			for (TextResourceValue textResourceValue : textResourceValues) {
				if (textResourceValue.getState() != TextResourceValueState.DELETED) {
					properties.put(textResourceValue.getKey(), textResourceValue.getValue());
				}
			}
		}

		try {
			// save the properties
			dbTextResources.saveDbTextResource(getSelectedModule(), getSelectedIsoCode(), null, null, properties);

			// update the edited data: remove all deleted key and adopt the changes of all other keys
			if (textResourceValues != null) {
				Iterator<TextResourceValue> textResourceIterator = textResourceValues.iterator();
				while (textResourceIterator.hasNext()) {
					TextResourceValue textResourceValue = textResourceIterator.next();
					if (textResourceValue.getState() == TextResourceValueState.DELETED) {
						textResourceIterator.remove();
					} else {
						textResourceValue.adoptChange();
					}
				}
			}

			LOGGER.info("Saved text resources for module [" + getSelectedModule() + "], language ["
					+ getSelectedLanguage() + "].");

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_SAVED);
			changedLanguage = false;
		} catch (TextResourceLogicException e) {
			LOGGER.error("Saving database text resource went wrong.", e);
		}

		// we can remove the language from the temporary added languages list, if we save the language in the database
		if (temporaryAddedLanguages != null) {
			temporaryAddedLanguages.remove(getSelectedIsoCode());
		}
	}

	/**
	 * Resets the selected text resource value.
	 */
	@CheckPermission(value = KernelPermissions.S_DB_TEXT_RESOURCE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_resetValue() {
		TextResourceValue textResourceValue = getSelectedTextResource();
		if (textResourceValue != null) {
			resetValue(textResourceValue);
		}
	}

	/**
	 * Deletes the selected text resource.
	 */
	@CheckPermission(value = KernelPermissions.S_DB_TEXT_RESOURCE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_removeKey() {
		TextResourceValue textResourceValue = getSelectedTextResource();
		if (textResourceValue != null) {
			deleteKey(textResourceValue);
		}
	}

	/**
	 * Deletes all selected text resources.
	 */
	@CheckPermission(value = KernelPermissions.S_DB_TEXT_RESOURCE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_removeKeys() {
		assert (getDataTable() != null);

		jsfKernelBean.processSelection(getDataTable(), new TableSelectionProcessingInterface<TextResourceValue>() {

			@Override
			public void process(TextResourceValue selectedTextResourceValue) {
				deleteKey(selectedTextResourceValue);
			}
		}, DbTextResourceBean.MESSAGE_SELECT_AT_LEAST_ONE_ITEM, getMessageClass());
	}

	/**
	 * Reverts the changes of the selected text resources.
	 */
	@CheckPermission(value = KernelPermissions.S_DB_TEXT_RESOURCE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_undoChanges() {
		assert (getDataTable() != null);

	    jsfKernelBean.processSelection(getDataTable(), new TableSelectionProcessingInterface<TextResourceValue>() {

			@Override
			public void process(TextResourceValue selectedTextResourceValue) {
				resetValue(selectedTextResourceValue);
			}
		}, DbTextResourceBean.MESSAGE_SELECT_AT_LEAST_ONE_ITEM, getMessageClass());
	}

	/**
	 * Reverts all changes.
	 */
	public void action_undoAllChanges() {

		if (textResourceValues != null) {
			for (TextResourceValue textResourceValue : textResourceValues) {
				resetValue(textResourceValue);
			}
		}
	}

	/**
	 * Uploads a file.
	 */
	public void action_uploadFile() {
		String selectedFile = null;

		// get the selected file
		if (getPropertiesFile() == null) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_SELECT_FILE);
			return;
		} else {
			selectedFile = getPropertiesFile().getFilename();
		}

		// create new properties
		InputStream is = null;
		InputStreamReader inputStreamReader = null;
		Properties properties = new Properties();
		try {
			// load the properties
			is = getPropertiesFile().getInputStream();
			inputStreamReader = new InputStreamReader(is, "UTF-8");
			properties.load(inputStreamReader);

			// replace the old data with the loaded data
			mergeData(properties);

			// some logging
			LOGGER.info("File [" + selectedFile + "] imported and language [" + getSelectedLanguage()
					+ "] replaced (temporary).");

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_DATA_IMPORTED,
					selectedFile, getSelectedLanguage());
		} catch (Exception e) {
			LOGGER.error("Can't load file " + selectedFile, e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_UNABLE_TO_UPLOAD,
					selectedFile, getSelectedLanguage());
		} finally {
			StreamUtils.close(is);
			StreamUtils.close(inputStreamReader);
		}
	}

	/**
	 * Downloads the text resources.
	 */
	public void action_downloadFile() {
		// create properties from the text resource data
		if (textResourceValues == null) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), "Any Text Resource Exist!");
		} else {
			Properties properties = new Properties();
			for (TextResourceValue textResourceValue : textResourceValues) {
				properties.setProperty(textResourceValue.getKey(), textResourceValue.getValue());
			}

			String fileName = null;
			OutputStream outStream = null;
			OutputStreamWriter outputStreamWriter = null;
			try {
				// store the properties
				fileName = getSelectedModule().toUpperCase();
				String propertiesMessage = "Export of database text resources for module " + getSelectedModule().toUpperCase();
				if (selectedIsoLanguage != null) {
					fileName += "_" + getSelectedIsoCode();
					propertiesMessage += ", language " + LocaleUtils.getLanguageCodes2Names("en").get(getSelectedIsoCode());
				}
				fileName += ".properties";

				FacesContext facesContext = FacesContext.getCurrentInstance();
				ExternalContext externalContext = facesContext.getExternalContext();
				externalContext.responseReset();
				externalContext.setResponseContentType("text/plain");
				externalContext.addResponseHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");

				outStream = externalContext.getResponseOutputStream();
				outputStreamWriter = new OutputStreamWriter(outStream, "UTF-8");
				properties.store(outputStreamWriter, propertiesMessage);

				outStream.flush();
				outputStreamWriter.flush();

				facesContext.responseComplete();
			} catch (IOException e) {
				LOGGER.error("Can't write file " + fileName, e);
			} finally {
				StreamUtils.close(outStream);
				StreamUtils.close(outputStreamWriter);
			}
		}
	}

	/**
	 * Gets all available languages which are stored in the database or were added temporary by the user.
	 * Does not rebuild the list. Should be used when a list of all available languages is needed but the
	 * GUI languages was not changed.
	 * 
	 * @return	A list with all available languages.
	 */
	public List<String> getAvailableLanguages() {
		return availableLanguages;
	}

	/**
	 * Gets all available languages which are stored in the database or were added temporary by the user.
	 * Rebuilds the list. If the GUI language was changed, this method needs to be called.
	 * 
	 * @return	A list with all available languages.
	 */
	public List<String> getRecalcedAvailableLanguages() {
		// get available languages from database
		final Set<String> availableDbLanguages = dbTextResources.getAvailableLanguages(getSelectedModule());

		availableLanguages = new ArrayList<String>() {
			private static final long serialVersionUID = 1L;
			{
				Hashtable<String, String> languages = LocaleUtils.getLanguageCodes2Names(localeBean.getLocale()
						.getLanguage());

				// set the available languages
				for (String language : availableDbLanguages) {
					add(languages.get(language));
				}

				// add the temporary added languages
				if (temporaryAddedLanguages != null) {
					for (String newLanguage : temporaryAddedLanguages) {
						add(languages.get(newLanguage));
					}
				}
			}
		};

		Collections.sort(availableLanguages, String.CASE_INSENSITIVE_ORDER);

		return availableLanguages;
	}

	/**
	 * Gets the selected language.
	 * 
	 * @return		The selected language. 
	 */
	public String getSelectedLanguage() {
		String result = defaultSelectedLanguage;
		if (selectedIsoLanguage != null) {
			Hashtable<String, String> codes2Names = LocaleUtils.getLanguageCodes2Names(localeBean.getLocale()
					.getLanguage());

			assert (!codes2Names.contains(selectedIsoLanguage)) : "Unkown IsoCode: " + selectedIsoLanguage;
			result = codes2Names.get(selectedIsoLanguage);

		} else {
			result = getDefaultSelectedConstant();
		}

		return result;
	}

	/**
	 * Sets the selected language.
	 * 
	 * @param selectedLanguage		The selected language.
	 */
	public void setSelectedLanguage(final String selectedLanguage) {
		if (selectedLanguage == null || selectedLanguage.isEmpty()) {
			this.selectedIsoLanguage = null;
		} else {
			Hashtable<String, String> availableLanguageCodes = LocaleUtils.getLanguageNames2Codes(localeBean
					.getLocale().getLanguage());

			selectedIsoLanguage = availableLanguageCodes.get(selectedLanguage);
		}
		
		textResourceValues = null;
	}

	/**
	 * Gets the ISO code of the selected language.
	 * 
	 * @return		The ISO code of the selected language.
	 */
	private String getSelectedIsoCode() {
		return selectedIsoLanguage;
	}

	/**
	 * Gets the default language selection.
	 * 
	 * @return		The default language selection.
	 */
	public String getDefaultSelectedConstant() {
		if (currentLocale == null || currentLocale.getLanguage().equals(localeBean.getLocale().getLanguage()) == false) {
			currentLocale = localeBean.getLocale();
			defaultSelectedLanguage = TextResourceMessages.getMessage("view.dbTextResource.select.language.default",
					localeBean.getLocale());
		}
		return defaultSelectedLanguage;
	}

	/**
	 * Gets the message class for this bean. 
	 * 
	 * @return
	 */
	protected Class<?> getMessageClass() {
		return TextResourceMessages.class;
	}

	/**
	 * Reloads the data.
	 */
	public void reloadData() {
		if (isChangedData()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_UNSAVED);
		} else {
			loadTextResources();
			if (changedLanguage) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_UNSAVED_LANGUAGE);
			}
		}
		jsfKernelBean.addPartialTarget(getBindDropdown());
		jsfKernelBean.addPartialTarget(getBindButton());
		jsfKernelBean.addPartialTarget(getMessageDisplay());
	}

	/**
	 * Loads the text resources for the selected module and selected language.
	 */
	private void loadTextResources() {
		LOGGER.info("reload TextResources");
		try {
			textResourceValues = dbTextResources.getDbTextResourceList(getSelectedModule(), getSelectedIsoCode(), null,
					null);
			
			if (textResourceValues != null) {
				LOGGER.info("sort TextResources");
				Collections.sort(textResourceValues);
			}
			LOGGER.info("Number of found TextResources: " + this.textResourceValues.size());	
		} catch (TextResourceLogicException e) {
			LOGGER.error("Getting database text resource went wrong.", e);
		}
	}

	/**
	 * Gets the text resource values.
	 * 
	 * @return		A list of the text resource values.
	 */
	public List<TextResourceValue> getTextResourceValues() {
		return textResourceValues;
	}

	/**
	 * Sets the text resource values.
	 * 
	 * @param textResourceValues		The text resource values.
	 */
	public void setTextResourceValues(final List<TextResourceValue> textResourceValues) {
		this.textResourceValues = textResourceValues;
	}

	/**
	 * Deletes a language.
	 * 
	 * @param language		The language which shall be deleted.
	 * @return true - if language was deleted and false if not
	 */
	public boolean deleteLanguage(final String language) {
		resultMessageMap.clear();
		deletedLanguage = language;
		// get iso code for language
		Hashtable<String, String> languages = LocaleUtils.getLanguageNames2Codes(localeBean.getLocale().getLanguage());
		String isoCode = languages.get(language);

		if (isoCode == null) {
			// no mapping
			LOGGER.warn("Could not delete language [" + language + "]. No ISO code found.");
			resultMessageMap.put(FacesMessage.SEVERITY_WARN, MESSAGE_LANGUAGE_DELETING);
			return false;
		}

		// try to delete from temporary added languages
		if (temporaryAddedLanguages != null && temporaryAddedLanguages.remove(isoCode) == true) {
			resultMessageMap.put(FacesMessage.SEVERITY_INFO, MESSAGE_LANGUAGE_DELETED);
			changedLanguage = false;
			return true;
		}

		// if the language was not in the temporary added languages, delete it from the available languages list
		if (availableLanguages != null && availableLanguages.remove(language) == false) {
			return true;
		}

		// remove the language from the database
		boolean result = false;
		try {
			result = dbTextResources.removeDbTextResource(getSelectedModule(), isoCode, null, null);
			resultMessageMap.put(FacesMessage.SEVERITY_INFO, MESSAGE_LANGUAGE_DELETED);
			changedLanguage = false;
		} catch (TextResourceLogicException e) {
			LOGGER.error("Could not delete language [" + language + "] from database.", e);
			resultMessageMap.put(FacesMessage.SEVERITY_ERROR, MESSAGE_LANGUAGE_DELETING);
		}
		return result;
	}

	/**
	 * Checks whether the displayed data was changed. 
	 * 
	 * @return		True, if changed data is displayed, else false.
	 */
	public boolean isChangedData() {
		if (textResourceValues == null) {
			return false;
		}

		for (TextResourceValue textResourceValue : textResourceValues) {
			if (textResourceValue.getState() != TextResourceValueState.UNCHANGED) {
				return true;
			}
		}

		return false;
	}

	/**
	* Sets the selected text resource. (triggered by an action)
	*
	* @param textResourceValue The selected text resource.
	*/
	public void setSelectedTextResource(final TextResourceValue textResourceValue) {
		selectedTextResourceValue = textResourceValue;
	}

	/**
	 * Gets the selected text resource.
	 * 
	 * @return		The selected text resource.
	 */
	public TextResourceValue getSelectedTextResource() {
		return selectedTextResourceValue;
	}

	/**
	 * Gets the properties file which shall be uploaded. 
	 * 
	 * @return		The properties file.
	 */
	public UploadedFile getPropertiesFile() {
		return propertiesFile;
	}

	/**
	 * Sets the properties file which shall be uploaded.
	 * 
	 * @param propertiesFile		The properties file.
	 */
	public void setPropertiesFile(final UploadedFile propertiesFile) {
		this.propertiesFile = propertiesFile;
	}

	/**
	 * Deletes a text resource.
	 * 
	 * @param textResourceValue		The text resource which shall be deleted.
	 */
	private void deleteKey(final TextResourceValue textResourceValue) {
		// if the key was temporary added (but not saved yet), we can remove it from the list directly
		if (textResourceValue.getState() == TextResourceValueState.ADDED) {
			textResourceValues.remove(textResourceValue);
			LOGGER.info("Temporary added key [" + textResourceValue.getKey() + "] of language ["
						+ getSelectedLanguage() + "] removed.");
		}

		// else we just mark it for deletion
		textResourceValue.setState(TextResourceValueState.DELETED);
		LOGGER.info("Key [" + textResourceValue.getKey() + "] of language [" + getSelectedLanguage()
					+ "] marked for deletion.");
	}

	/**
	 * Resets a text resource.
	 * 
	 * @param textResourceValue		The text resource which shall be reset.
	 */
	private void resetValue(final TextResourceValue textResourceValue) {
		if (textResourceValue.getState() == TextResourceValueState.UNCHANGED) {
			return;
		}

		// different log messages for different state changes
		// the logging is just for debugging because it is not necessary to log reverting of temporary changes
		if (LOGGER.isDebugEnabled()) {
			TextResourceValueState state = textResourceValue.getState();

			if (state == TextResourceValueState.ADDED) {
				LOGGER.debug("Removed temporary added key [" + textResourceValue.getKey() + "] of language ["
						+ getSelectedLanguage() + "].");
			} else if (state == TextResourceValueState.DELETED) {
				LOGGER.debug("Re-added temporary deleted key [" + textResourceValue.getKey() + "] of language ["
						+ getSelectedLanguage() + "].");
			} else if (state == TextResourceValueState.EDITED) {
				LOGGER.debug("Reset key [" + textResourceValue.getKey() + "] of language [" + getSelectedLanguage()
						+ "].");
			}
		}

		textResourceValue.reset();
	}

	/**
	 * Gets the selected module.
	 * 
	 * @return		The selected module.
	 */
	public String getSelectedModule() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();

		String moduleId = (String) sessionMap.get("selectedModule");

		if (moduleSelectedLanguage == null) {
			moduleSelectedLanguage = new HashMap<String, String>();
		}
		if (moduleSelectedTextResources == null) {
			moduleSelectedTextResources = new HashMap<String, List<TextResourceValue>>();
		}

		boolean moduleChanged = true;
		if (previousSelectedModule != null) {
			moduleChanged = !previousSelectedModule.equals(moduleId);

			// store the selected language so we can reselect it when the current selected module is selected again
			moduleSelectedLanguage.put(previousSelectedModule, getSelectedLanguage());
		}

		if (moduleChanged) {
			// store the changed data, so we can display it when we switch back to this module
			if (isChangedData()) {
				moduleSelectedTextResources.put(previousSelectedModule, cloneTextResourceValues(textResourceValues));
			} else { // else we remove the previously stored changes, if there are some
				moduleSelectedTextResources.remove(previousSelectedModule);
			}

			previousSelectedModule = moduleId;

			// reset everything
			action_undoAllChanges();

			String previousSelectedLanguage = moduleSelectedLanguage.get(moduleId);
			if (previousSelectedLanguage == null) {
				previousSelectedLanguage = defaultSelectedLanguage;
			}

			setSelectedLanguage(previousSelectedLanguage);

			List<TextResourceValue> previousTextResourceValues = moduleSelectedTextResources.get(moduleId);
			if (previousTextResourceValues != null) {
				textResourceValues = previousTextResourceValues;
				// delete the changed data from the map. else we would get the previously changed data when we save
				// the data and then switch to a different module and back again.
				moduleSelectedTextResources.remove(moduleId);
			}
		}

		return previousSelectedModule;
	}

	/**
	 * Clones the text resource values. Needed for restoring states when switching between different modules. 
	 * 
	 * @param textResourceValuesSource	The text resource values which shall be cloned.
	 * @return
	 */
	private List<TextResourceValue> cloneTextResourceValues(List<TextResourceValue> textResourceValuesSource) {
		if (textResourceValuesSource == null) {
			return null;
		}

		List<TextResourceValue> clonedTextResourceValues = new ArrayList<TextResourceValue>();

		for (TextResourceValue oldTextResourceValue : textResourceValuesSource) {
			clonedTextResourceValues.add(oldTextResourceValue.clone());
		}

		return clonedTextResourceValues;
	}

	/**
	 * Replaces the current data with the upladed data. 
	 * 
	 * @param properties		The properties which shall replace the current data.
	 */
	private void mergeData(final Properties properties) {
		if (textResourceValues == null) {
			textResourceValues = new ArrayList<TextResourceValue>();
		}

		// if we have temporary keys in the old data, remove it, else set all states initially to DELETED
		Iterator<TextResourceValue> textResourceIterator = textResourceValues.iterator();
		while (textResourceIterator.hasNext()) {
			TextResourceValue textResourceValue = textResourceIterator.next();
			if (textResourceValue.getState() == TextResourceValueState.ADDED) {
				textResourceIterator.remove();
			} else {
				textResourceValue.setState(TextResourceValueState.DELETED);
			}
		}

		// check for each key which has to be added whether it exists in the old data.
		for (Entry<Object, Object> entry : properties.entrySet()) {
			TextResourceValue textResourceValue = findTextResourceValueByKey((String) entry.getKey());

			// if its new, add it and set its state to ADDED
			if (textResourceValue == null) {
				textResourceValues.add(new TextResourceValue((String) entry.getKey(), (String) entry.getValue(),
						TextResourceValueState.ADDED));
			}
			// if it already exists, we need more checks
			else {
				String newValue = (String) entry.getValue();
				// if it exists and its value matches the new value, it is not changed
				if (textResourceValue.getOriginValue().equals(entry.getValue())) {
					textResourceValue.setState(TextResourceValueState.UNCHANGED);
				}
				// if it exists and its value does not match the new value, it is edited
				else {
					textResourceValue.setValue(newValue);
					textResourceValue.setState(TextResourceValueState.EDITED);
				}
			}
		}
		
		Collections.sort(textResourceValues);
	}

	/**
	 * Gets the text resource which key matches the given key.
	 * 
	 * @param key		The key to search for.
	 * 
	 * @return		The matching text resource or null if no key matches. 
	 */
	private TextResourceValue findTextResourceValueByKey(final String key) {
		for (TextResourceValue textResourceValue : textResourceValues) {
			if (textResourceValue.getKey().equals(key)) {
				return textResourceValue;
			}
		}

		return null;
	}
}
