package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.context.RequestContext;

import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue.TextResourceValueState;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;

/**
 * The deletion dialog GUI logic.
 * 
 * @author  Roman Trenda
 *
 */
@Named("dbDeletionBeanKernel")
@SessionScoped
public class DbDeletionBean implements Serializable {
	private enum DeletionType {
		KEY, LANGUAGE
	}

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(DbDeletionBean.class);

	private static final String MESSAGE_KEY_MARKED_FOR_DELETION = "dialog.deletionConfirmation.info.key.markedForDeletion";
	public static final String MESSAGE_LANGUAGE_DELETED = "dialog.deletionConfirmation.info.language.deleted";

	static final String DELETION_RESOURCES = "deletionResources";

	@Inject
	transient JSFKernelBean jsfKernelBean;

	@Inject
	DbTextResourceBean dbTextResourceBean;

	List<String> deletionElements;
	transient List<TextResourceValue> deletionTextResources;

	private DeletionType deletionType;

	/**
	 * Returns the message class for this bean.
	 * @return	The message class.
	 */
	protected Class<?> getMessageClass() {
		return TextResourceMessages.class;
	}

	/**
	 * Gets the selected elements which shall be deleted.
	 * 
	 * @return	The selected elements.
	 */
	public List<String> getSelection() {
		return deletionElements;
	}

	/**
	 * Removes keys from text resources.
	 * 
	 * @return	The navigation key.
	 */
	public String action_removeKey() {
		assert (dbTextResourceBean.getDataTable() != null);

		deletionType = DeletionType.KEY;

		deletionElements = new ArrayList<String>();
		deletionTextResources = new ArrayList<TextResourceValue>();

		jsfKernelBean.processSelection(dbTextResourceBean.getDataTable(),
				new TableSelectionProcessingInterface<TextResourceValue>() {

					@Override
					public void process(TextResourceValue selectedTextResourceValue) {
						deletionElements.add(selectedTextResourceValue.getKey());
						deletionTextResources.add(selectedTextResourceValue);
					}
				}, DbTextResourceBean.MESSAGE_SELECT_AT_LEAST_ONE_ITEM, getMessageClass());

		if (deletionElements.size() == 0) {
			return null;
		}

		return null;//; SSMSNavigationRules.DIALOG_TEXT_DELETE_KEY.getKey();
	}

	/**
	 * Removes available languages.
	 * 
	 * @return	The navigation key.
	 */
	public String action_removeLanguage() {
		assert (dbTextResourceBean.getSelectedLanguage() != null);

		deletionType = DeletionType.LANGUAGE;

		deletionElements = new ArrayList<>();
		deletionElements.add(dbTextResourceBean.getSelectedLanguage());

		return SSMSNavigationRules.DIALOG_DB_TEXT_DELETE_LANGUAGE.getKey();
	}

	/**
	 * Continues action when the "OK" button was pressed.
	 */
	public void action_continueAction() {
		if (deletionType == DeletionType.KEY && deletionTextResources != null) {
			for (TextResourceValue resource : deletionTextResources) {
				resource.setState(TextResourceValueState.DELETED);

				LOGGER.info("Key [" + resource.getKey() + "] marked for deletion.");

				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(),
						MESSAGE_KEY_MARKED_FOR_DELETION, resource.getKey());
			}
		} else if (deletionType == DeletionType.LANGUAGE && deletionElements != null && deletionElements.size() > 0) {
			if (dbTextResourceBean.deleteLanguage(deletionElements.get(0))) {
				LOGGER.info("Language [" + deletionElements.get(0) + "] deleted.");
			} else {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_LANGUAGE_DELETED,
						deletionElements.get(0));
			}
		}
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.OK, null);
	}

	/**
	 * Continues the action when the "Cancel" button was pressed.
	 */
	public void action_cancelDialog() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}
}
