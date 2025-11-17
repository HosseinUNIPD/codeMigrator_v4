package com.kobil.ssms.kernel.presentation.jsf.settings;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.html.HtmlPanelGrid;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXPage;
import org.apache.myfaces.trinidad.context.RequestContext;

import com.kobil.ssms.NeedsToBeReviewed;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.settings.ParentSettingsProducer;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;


/**
 * parses settings (implementations of {@link ModuleSettings}) and visualizes them on an auto-generated
 * view. 
 * 
 * The framework will take care of all member variables of the concrete implementation of the interface, retrieved with
 * by {@link ParentSettingsProducer#getModuleSettings()}, as well as all of it's super classes (excluding {@link Object}).
 * 
 * @author Emanuel Galea
 * 
 */
@NeedsToBeReviewed
@SessionScoped
@Named("autoSettingsBean")
public class AutoSettingsBean implements Serializable {

	// TODO: define a resource key and use it instead of a hardcoded message
	private static final String SAVING_SETTINGS_FAILED = "Saving settings failed!";
	private static final String SAVING_SETTINGS_SUCCESS = "Saving settings succeeds. You may need to reload the page to update components changed in background.";
	private static final String SAVING_SETTINGS_WARNING_USED_DEFAULT= "view.settings.warning.message.used.default";

	private static final Logger logger = Logger.getLogger(AutoSettingsBean.class);

	private static final long serialVersionUID = 1L;

	@Inject
	protected JSFKernelBean jsfKernelBean;
	
	@Inject
	protected KernelCommunicationInterface kernelCommunication;
	
	@Inject
	protected LocaleBean localeBean;

	private ParentSettingsProducer parentSettingsProducer;

	/* FIXME : this fields is not serializable */
	private transient HtmlPanelGrid htmlTable;

	private ModuleSettings moduleSettings;

	/* FIXME : this fields is not serializable */
	private transient UIXPage trPage;

	private List<SettingField> values;

	public ParentSettingsProducer getConfigObject() {
		return parentSettingsProducer;
	}

	public HtmlPanelGrid getHtmlTable() {
		htmlTable = new HtmlPanelGrid();

		reloadData();
		
		try {
			return SettingsUtil.populateTable(localeBean.getLocale(), values, htmlTable, moduleSettings,
					"autoSettingsBean.values");
		} catch (Exception e) {
			logger.error("Cannot populate the variables tables", e);
		}
		return htmlTable;
	}

	public String getReloadData() {
		RequestContext.getCurrentInstance().addPartialTarget(getTrPage());
        return null;
	}

	public UIXPage getTrPage() {
		return trPage;
	}

	public List<SettingField> getValues() {
		return values;
	}

	public void checkLoadedSettings() {
		checkAndNoticeIfSettingsDefaultLoaded();
	}

	public String save() {
		logger.info("save settings");

		try {
			ModuleSettings recentModuleSettings = (ModuleSettings) parentSettingsProducer.getModuleSettings().clone(); //get new settings (maybe they were updated by smb)
			List<SettingField> dirtyFields = values.stream().filter(SettingField::isDirty).collect(Collectors.toList());
			SettingsUtil.deserializeClass(dirtyFields, recentModuleSettings);
			
			boolean saved = parentSettingsProducer.writeConfig(recentModuleSettings, true);
			if (!saved) {
				return createErrorMessage(SAVING_SETTINGS_FAILED, null);
			}

			reloadData();
			moduleSettings.setDefaultLoaded(false);

			if (FacesContext.getCurrentInstance() != null) {
				logger.info("save settings succeeded");
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, SAVING_SETTINGS_SUCCESS, null));
			}
			
		} catch (SettingsException e) {
			if (e.getMessage().startsWith("Warning")) {
				return createWarningMessage("", e, true);
			} else {
				return createErrorMessage("Validation Error: ", e, true);
			}
		} catch (LogicLayerException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, SAVING_SETTINGS_SUCCESS, null));

			if (e.getErrorCode() == CommunicationErrorCodes.INTERNAL_ERROR) {
				createErrorMessage("Failed to trigger the settings update", e);
			} else if (e.getErrorCode() == KernelErrorCodes.SETTINGS_UPDATE_FAILED_ON_CLUSTER) {
				logger.warn(e.getMessage());
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, e.getMessage());
				reloadData();
				moduleSettings.setDefaultLoaded(false);
			}
		} catch (Exception e) {
			return createErrorMessage(SAVING_SETTINGS_FAILED, e);
		}
		return null;
	}

	private void reloadData() {
		moduleSettings = parentSettingsProducer.getModuleSettings();
		values = SettingsUtil.serializeClass(moduleSettings);
	}
	
	public void setHtmlTable(HtmlPanelGrid htmlTable) {
		this.htmlTable = htmlTable;
	}

	public void setSettingsObject(ParentSettingsProducer parentSettingsProducer) {
		this.parentSettingsProducer = parentSettingsProducer;
	}

	public void setTrPage(UIXPage trPage) {
		this.trPage = trPage;
	}

	public void setValues(List<SettingField> values) {
		this.values = values;
	}
	
	private String createErrorMessage(String msg, Exception e) {
		return createErrorMessage(msg, e, false);
	}
	
	private String createErrorMessage(String msg, Exception e, boolean appendExceptionMessage) {
		String message = msg;

		if (e != null) {
			logger.warn(message, e);

			if (appendExceptionMessage) {
				message = msg + e.getMessage();
			}
		} else {
			logger.warn(message);
		}

		if (FacesContext.getCurrentInstance() != null) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
		}

		return "error";
	}
	
	private String createWarningMessage(String msg, Exception e, boolean appendExceptionMessage) {

		String message = msg;
		if (e != null) {
			logger.warn(message, e);
			if (appendExceptionMessage) {
				message = msg + e.getMessage();
			}
		} else {
			logger.warn(message);
		}

		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_WARN, message, null));
		return "error";
	}

	private void checkAndNoticeIfSettingsDefaultLoaded() {
		if (moduleSettings.isDefaultLoaded()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class, SAVING_SETTINGS_WARNING_USED_DEFAULT);
		}
	}
}
