package com.kobil.ssms.kernel.presentation.jsf.rolepermission;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.Permission;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import javax.enterprise.context.SessionScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.UploadedFile;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.permission.AuthorizationRequirementsAnnouncer;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.SimplePermission;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.PermissionInfos;
import com.kobil.ssms.kernel.logic.rolepermission.RoleAssignmentXml;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionAssignmentXml;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;


/**
 * The role permission view logic implementation.
 * 
 * @author Roman Trenda
 * @author DM
 * 
 */
@SessionScoped
@Named("rolePermissionBean")
public class RolePermissionBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(RolePermissionBean.class);

	private static final String MESSAGE_UNSAVED = "view.rolePermissions.unsaved";
	private static final String MESSAGE_SAVED = "view.rolePermissions.saved";
	private static final String MESSAGE_SAVING_FAILED = "view.rolePermissions.savingFailed";
	private static final String UNASSIGNMENT_NOT_PERMITTED = "view.rolePermissions.unassignmentNotPermitted";
	private static final String MESSAGE_DELETE_RP_FAILED = "view.rolePermissions.deleteRPFailed";
	private static final String MESSAGE_ADD_RP_FAILED = "view.rolePermissions.addRPFailed";
	private static final String VALUE_ALL_MODULES_LABEL = "view.rolePermissions.selectItem.allModules";
	private static final String MESSAGE_PERMISSIONS_IMPORTED = "view.rolePermissions.imported";
	private static final String MESSAGE_PERMISSION_IMPORT_FAILED = "view.rolePermissions.importFailed";
	private static final String MESSAGE_PERMISSION_UPLOAD_FAILED = "view.rolePermissions.uploadFailed";
	private static final String DIALOG_IMPORT_PERMISSIONS_MESSAGE = "dialog.importPermissionsConfirmation.text";
	private static final String MESSAGE_UPLOAD_INVALID_PERMISSION_FILE = "view.importPermissionsConfirmation.invalidFile";
	private static final String DIALOG_IMPORT_PERMISSIONS_MESSAGE_PERMISSION_INFO = "dialog.importPermissionsConfirmation.permissionInfo";
	private static final String DIALOG_IMPORT_PERMISSIONS_MESSAGE_ROLE_INFO = "dialog.importPermissionsConfirmation.roleInfo";
	private static final String DIALOG_IMPORT_PERMISSIONS_MESSAGE_ROLE_INFO_ASSIGNED = "dialog.importPermissionsConfirmation.assignedText";
	private static final String DIALOG_IMPORT_PERMISSIONS_MESSAGE_ROLE_INFO_UNASSIGNED = "dialog.importPermissionsConfirmation.unassignedText";

	
	private static final String MESSAGE_IMPORT_CONFIRMATION_MESSAGE_KEY = "confirmationMessage";
	
	public static final String EXPORT_FILE_DATE_FORMAT = "yyyyMMddHHmmss";
	
	private static final String XML_FILE_EXTENSION = ".xml";

	@Inject
	protected transient JSFKernelBean jsfKernelBean;

	@Inject
	private transient UserSession userSession;

	@Inject
	private transient ModuleManager moduleManager;

	private transient List<String> permissions;
	private transient List<String> roleNames;
	private transient List<SelectItem> modules;
	private transient List<KernelRole> roles;
	
	private transient PermissionInfos uploadedPermissions;
	private transient int numberRowsImportConfirmationInfo;

	// map for getting the displayed role-permissions. key = "ROLE|PERMISSION", contains assigned permissions (which are
	// KernelRolePermission entities)
	private transient Map<String, KernelRolePermission> kernelRolePermissionMap;

	// data table map
	private transient TreeMap<String, TreeMap<KernelRole, RolePermission>> mapPermissionRoles;

	private Map<String, Boolean> originValues;

	private String selectedModule;
	private int selectedModuleId;

	private String preselectedModule;
	private int preselectedModuleId;

	private String bkupselectedModule;
	private int bkupselectedModuleId;

	private ComponentReference<UIXTable> table;

	private ComponentReference<UIComponent> input;

	private ComponentReference<UIXComponent> messageDisplay;

	private ComponentReference<UIXComponent> moduleSelection;
	
	private transient UploadedFile rolePermissionsFile;
	
	@Inject
	transient RolePermissionLogic rolePermissionLogic;

	@Inject
	transient KernelRoleLogic kernelRoleLogic;

	@Inject
	transient LocaleBean localeBean;

	@Inject
	@Any
	transient Instance<AuthorizationRequirementsAnnouncer> authorizationRequirementsAnnouncer;

	private boolean isChanged = false;

	public boolean isIsChanged() {
		return this.isChanged;
	}
	
	/**
	 * Sets the module selection component.
	 * 
	 * @param moduleSelection		The module selection component.
	 */
	public void setModuleSelection(final UIXComponent moduleSelection) {
		this.moduleSelection = ComponentReference.newUIComponentReference(moduleSelection);
	}

	/**
	 * Gets the module selection component.
	 * 
	 * @return	The module selection component.
	 */
	public UIXComponent getModuleSelection() {
		return moduleSelection == null ? null : moduleSelection.getComponent();
	}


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
	 * Sets the component.
	 * 
	 * @param input		The component.
	 */
	public void setInput(final UIComponent input) {
		this.input = ComponentReference.newUIComponentReference(input);
	}

	/**
	 * Gets the component.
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
	 * Sets the selected module.
	 * 
	 * @param valueChangeEvent		The event which contains the new data. 
	 */
	public void valueChangeListener_selectedModule(final ValueChangeEvent valueChangeEvent) {
		this.bkupselectedModule = this.selectedModule;
		this.bkupselectedModuleId = this.selectedModuleId;
		this.preselectedModule = modules.get((Integer) valueChangeEvent.getNewValue()).getLabel();
		this.preselectedModuleId = (Integer) valueChangeEvent.getNewValue();
	}

	/**
	 * Saves the changed text resources.
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE, messageFaces = MessagingStrategy.FACES_MESSAGE)
	public void action_save() {
		LOGGER.info("save rolePermissions");

		List<KernelRolePermissionPK> rolePermissionsToBeAdd = new ArrayList<>();
		List<KernelRolePermission> rolePermissionsToBeDeleted = new ArrayList<>();

		List<RolePermission> notPermittedPermissionChanges = new ArrayList<>();
		Set<Integer> rolesIds = new HashSet<>();

		for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles.entrySet()) {
			for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue().entrySet()) {
				RolePermission rolePermission = rolePermissionEntry.getValue();
				if (isChanged(rolePermission)) {
					rolesIds.add(rolePermissionEntry.getKey().getId());

					if (!unassignPermited(rolePermission)) {
						notPermittedPermissionChanges.add(rolePermission);
						continue;
					}

					KernelRolePermission kernelRolePermision = kernelRolePermissionMap
							.get(getRolePermissionKey(rolePermission));

					if (kernelRolePermision == null) {
						// there is no KernelRolePermission, it is assigned newlycreate a new one
						rolePermissionsToBeAdd.add(new KernelRolePermissionPK(rolePermissionEntry.getKey().getId(),
								rolePermissionEntry.getValue().getPermission()));
					} else {
						if (rolePermission.isAssigned() == false) {
							rolePermissionsToBeDeleted.add(kernelRolePermision);
						}
					}
				}
			}
		}

		// handle the not permitted permission changes
		if (notPermittedPermissionChanges.size() > 0) {
			Set<String> revertedPermissions = new HashSet<String>();

			// first revert the permissions...
			for (RolePermission rolePermission : notPermittedPermissionChanges) {
				revertPermission(null, rolePermission);
				revertedPermissions.add(rolePermission.getPermission());
			}

			StringBuilder permissions = new StringBuilder();

			// then create the permission info
			for (String rolePermission : revertedPermissions) {
				if (permissions.length() > 0) {
					permissions.append(", ");
				}
				permissions.append(rolePermission);
			}

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), UNASSIGNMENT_NOT_PERMITTED,
					permissions.toString());
		}

		boolean deleteSuccessful = false;
		boolean addSuccessful = false;
		try {
			if (rolePermissionsToBeDeleted.size() > 0) {
				try {
					// do not trigger update of unifiedRolePermissionMap in cache
					rolePermissionLogic.removePermissions(rolePermissionsToBeDeleted, false);
					deleteSuccessful = true;
				} catch (RolePermissionLogicException e) {
					LOGGER.warn("Could not delete deassigned role permissions:", e);
				}
			} else {
				// if none to delete then set successful delete to enable the correct mjsf message
				deleteSuccessful = true;
			}
			if (rolePermissionsToBeAdd.size() > 0) {
				try {
					// do not trigger update of unifiedRolePermissionMap in cache
					rolePermissionLogic.addRolePermissions(rolePermissionsToBeAdd);
					addSuccessful = true;
				} catch (RolePermissionLogicException e) {
					LOGGER.warn("Could not delete changed role permissions:", e);
				}
			} else {
				// if none to add then set successful add to enable the correct jsf message
				addSuccessful = true;
			}
			if (deleteSuccessful || addSuccessful) {
				// everything successful, trigger the update of the unifiedRolePermissionMap in the cache to update the
				// authorization
				rolePermissionLogic.triggerRolePermissionUpdate(rolesIds);
			}
			if (deleteSuccessful && addSuccessful) {
				// the changed values are now the origin values
				storePermissionOriginValues();
				isChanged = false;
			}
		} finally {
			LOGGER.info("outcome of save rolePermissions: deleteSuccessful=" + deleteSuccessful + "; addSuccessful=" + addSuccessful);
			if (deleteSuccessful && addSuccessful) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_SAVED);
			} else if (!deleteSuccessful && !addSuccessful) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_SAVING_FAILED);
			} else if (!deleteSuccessful && addSuccessful) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_DELETE_RP_FAILED);
			} else if (deleteSuccessful && !addSuccessful) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_ADD_RP_FAILED);
			}
		}
	}

	/**
	 * this method is a workaround for problem #32763. autosubmit on checkboxes causes long response times on several machines.
	 * As a workaround we investigate if the checkboxes of the current table list (mapPermissionROles) has been changed by the user
	 * WHEN the user tries to change the module selection. On process time when the value_change listener is called (before action handling), 
	 * the changed data of the table is not present, so isChangedData() will not work in the valuechangelistener. 
	 * So this dummy method checks the Data by itself because now the new table data is available for validation.
	 * If it finds changes, the isChanged flag is set to true and the selected module id will be reverted for redisplay the old situation.
	 * reloadData then displays the warning and the module selection is disabled by the isChanged flag until save or revert is pressed. 
	 * IF nothing is changed in table this method sets the newly selected module and module id to enable module change and 
	 * reloadData called afterwards will reload new data for the new module.
	 */
	public void action_changeModule() {
		for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles.entrySet()) {
			for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue().entrySet()) {
				if (isChanged(rolePermissionEntry.getValue())) {
					isChanged = true;
					break;
				}
			}
			if (isChanged) {
				break;
			}
		}
		if (!isChanged) {
			// nothing was changed - just set the new module for new data to display
			this.selectedModule = this.preselectedModule;
			this.selectedModuleId = this.preselectedModuleId;
		}
	}
	
	/**
	 * Uploads a file with role permission settings.
	 */
	public String action_uploadPermissionFile() {
		String selectedFile = null;

		// get the selected file
		if (getRolePermissionsFile() == null) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_UPLOAD_INVALID_PERMISSION_FILE);
			return null;
		} else {
			selectedFile = getRolePermissionsFile().getFilename();
		}
		
		if (selectedFile != null && !selectedFile.endsWith(XML_FILE_EXTENSION)) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_UPLOAD_INVALID_PERMISSION_FILE);
			return null;
		}
		
		try (InputStream is = getRolePermissionsFile().getInputStream()) {
			uploadedPermissions = rolePermissionLogic.getChangedPermissions(is);
			if (uploadedPermissions != null) {
				uploadedPermissions.setFileName(selectedFile);
			}
		} catch (RolePermissionLogicException e) {
			LOGGER.warn("Can't upload permission file " + selectedFile + ": " + e.getMessage());
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_PERMISSION_UPLOAD_FAILED, e.getMessage());
			return null;
		} catch (IOException e) {
			LOGGER.warn("Can't load permission file " + selectedFile + ": " + e.getMessage());
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_PERMISSION_UPLOAD_FAILED, e.getMessage());
			return null;
		}
		
		// set confirmation text in confirmation dialog
		Map<String, Object> pageFlow = RequestContext.getCurrentInstance().getPageFlowScope();
		pageFlow.put(MESSAGE_IMPORT_CONFIRMATION_MESSAGE_KEY, getImportConfirmationText());
		
		return SSMSNavigationRules.DIALOG_CONFIRMATION_WITHOUT_HTML_ESCAPE.getKey();
	}
	
	public String getImportConfirmationText() {
		String assigned = SSMSMessages.getMessage(getMessageClass().getName(), DIALOG_IMPORT_PERMISSIONS_MESSAGE_ROLE_INFO_ASSIGNED,
				localeBean.getLocale());
		String unassigned = SSMSMessages.getMessage(getMessageClass().getName(), DIALOG_IMPORT_PERMISSIONS_MESSAGE_ROLE_INFO_UNASSIGNED,
				localeBean.getLocale());
		
		
		numberRowsImportConfirmationInfo = 0;
		
		StringBuilder changedRolesInfo = new StringBuilder();
		
		changedRolesInfo.append("<br>");
		numberRowsImportConfirmationInfo++;
		
		for (RolePermissionAssignmentXml rolePermissionAssignmentXml : uploadedPermissions.getRolePermissionsXml().getRolePermission()) {
			// no info about permissions for which no role assignments will be changed 
			if (rolePermissionAssignmentXml.getRole() == null || rolePermissionAssignmentXml.getRole().isEmpty()) {
				continue;
			}
				
			changedRolesInfo.append(SSMSMessages.getMessage(getMessageClass().getName(), DIALOG_IMPORT_PERMISSIONS_MESSAGE_PERMISSION_INFO,
					localeBean.getLocale(), rolePermissionAssignmentXml.getPermission()) + "<br>");
			numberRowsImportConfirmationInfo++;
			
			for (RoleAssignmentXml roleAssignmentXml : rolePermissionAssignmentXml.getRole()) {
				changedRolesInfo.append(SSMSMessages.getMessage(getMessageClass().getName(), DIALOG_IMPORT_PERMISSIONS_MESSAGE_ROLE_INFO,
						localeBean.getLocale(), roleAssignmentXml.getRole(), (roleAssignmentXml.isAssigned() ? assigned : unassigned)) + "<br>");
				numberRowsImportConfirmationInfo++;
			}
			
			changedRolesInfo.append("<br>");
			numberRowsImportConfirmationInfo++;
		}
		
		return SSMSMessages.getMessage(getMessageClass().getName(), DIALOG_IMPORT_PERMISSIONS_MESSAGE,
				localeBean.getLocale(), changedRolesInfo);
	}
	
	public int getImportConfirmationDialogHeight() {
		return Math.min(numberRowsImportConfirmationInfo * 15 + 140, 800);
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_uploadPermissionFile(ReturnEvent event) {
		if (ConfirmationBean.OK.equals(event.getReturnValue())) {
			try {
				rolePermissionLogic.importRolePermissions(uploadedPermissions);

				LOGGER.info("Import of permissions succeeded for file " + uploadedPermissions.getFileName());
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_PERMISSIONS_IMPORTED);
			} catch (RolePermissionLogicException e) {
				LOGGER.warn("Can't import data from permission file " + uploadedPermissions.getFileName(), e);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_PERMISSION_IMPORT_FAILED, e.getMessage());
			} finally {
				// reset selected file 
				rolePermissionsFile = null;
			}
			
			jsfKernelBean.addPartialTarget(getMessageDisplay());
			jsfKernelBean.addPartialTarget(getDataTable());
		}
	}
	
	/**
	 * Downloads the role permission settings.
	 */
	public void action_downloadPermissionFile() {
		LOGGER.info("downloadPermissionFile");

		String fileName = "role_export_"
				+ new SimpleDateFormat(EXPORT_FILE_DATE_FORMAT).format(GregorianCalendar.getInstance().getTime())
				+ XML_FILE_EXTENSION;

		OutputStream outStream = null;

		try {
			FacesContext facesContext = FacesContext.getCurrentInstance();
			ExternalContext externalContext = facesContext.getExternalContext();
			externalContext.responseReset();
			externalContext.setResponseContentType("text/xml");
			externalContext.addResponseHeader("Content-Disposition", "attachment;filename=\""
					+ fileName + "\"");

			outStream = externalContext.getResponseOutputStream();
			
			byte[] exportData = rolePermissionLogic.createExportData().getBytes(StandardCharsets.UTF_8);
			
			outStream.write(exportData, 0, exportData.length);

			facesContext.responseComplete();
			LOGGER.info("downloading permission file succeeded");
		} catch (IOException e) {
			LOGGER.warn("Can't write file " + fileName, e);
		} catch (RolePermissionLogicException e) {
			LOGGER.warn("Could not create role permission export data ", e);
		} finally {
			StreamUtils.close(outStream);
		}
	}

	/**
	 * Checks if unassignment of the permission is permitted.  
	 * 
	 * @param rolePermission	The permission.
	 * 
	 * @return	True, if unassignment is permitted, else false.
	 */
	private boolean unassignPermited(RolePermission rolePermission) {
		if (this.mapPermissionRoles == null) {
			initializePermissionRoles();
		}
		// we only check unassigned permissions, so return always true if this permission was assigned
		if (rolePermission.isAssigned() == true) {
			return true;
		}

		// removing assignment of permission to view or change permissions not allowed for the current user. This would
		// cause GUI display problems
		if (rolePermission.getRoleId() == userSession.getRole().getId()) {
			if (rolePermission.getPermission().equals(KernelPermissions.S_SSMS_OPERATOR_VIEW)
					|| rolePermission.getPermission().equals(KernelPermissions.S_SSMS_OPERATOR_MANAGE)
					|| rolePermission.getPermission().equals(KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE)
					|| rolePermission.getPermission().equals(KernelPermissions.S_SSMS_ROLEPERMISSION_VIEW)
					|| rolePermission.getPermission().equals(KernelPermissions.S_SSMS_VIEW)
					|| rolePermission.getPermission().equals(KernelPermissions.S_KERNEL_VIEW)) {
				// not allowed / prohibited
				return false;
			}
		}

		// kernel permissions have to be assigned at least to one role
		if ("kernel".equals(rolePermission.getModuleId())) {
			// at least one role has to have this permission still assigned, so if we found at least
			// one assignment, it's ok
			for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles
					.entrySet()) {
				for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue()
						.entrySet()) {
					RolePermission rolePermissionFromMap = rolePermissionEntry.getValue();
					if (rolePermissionFromMap.getPermission().endsWith(rolePermission.getPermission())
							&& rolePermissionFromMap.isAssigned()) {
						// check whether the found role is assigned to an active operator if inactive it is not allowed
						// or search for another
						if (kernelRoleLogic.isRoleAssigned(rolePermissionFromMap.getRoleId())) {
							return true;
						}
					}
				}
			}

			return false;
		}

		return true;
	}

	/**
	 * Reverts all changes.
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE, messageFaces = MessagingStrategy.FACES_MESSAGE)
	public void action_revert() {
		isChanged = false;
		if (mapPermissionRoles == null || originValues == null) {
			return;
		}

		for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles.entrySet()) {
			for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue().entrySet()) {
				revertPermission(null, rolePermissionEntry.getValue());
			}
		}
	}

	/**
	 * Reverts one role permission. 
	 * 
	 * @param key				The key of the role permission. If null, will be retrieved.
	 * @param rolePermission	The role permission to be reverted.
	 * 
	 */
	public void revertPermission(String key, final RolePermission rolePermission) {
		if (key == null) {
			key = getRolePermissionKey(rolePermission);
		}

		Boolean originValue = this.originValues.get(key);

		// theoretically this may not happen
		if (originValue == null) {
			return;
		}

		rolePermission.setAssigned(originValue);
	}

	/**
	 * Gets the message class for this bean. 
	 * 
	 * @return
	 */
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	/**
	 * clean up method for navigation action before reloaddata is called by RolesNavigationBean
	 * This is in case the user changed something without saving it before leaving the page. When
	 *  he navigates back to this view the old data will be displayed and might contain corrupted data 
	 *  (roles might be deactivated after they have been edit here changing the role permission assignment
	 *  without saving the changes).
	 */
	public void action_clean() {
		if (this.mapPermissionRoles != null && this.mapPermissionRoles.isEmpty() == false) {
			this.mapPermissionRoles = null;
			isChanged = false;
		}
	}

	/**
	 * Reloads the data.
	 */
	public void reloadData() {
		if (isChanged) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_UNSAVED);
		} else {
			if (this.modules == null) {
				reloadModules();
			}

			loadPermissions();
		}

		jsfKernelBean.addPartialTarget(getMessageDisplay());
	}

	/**
	 * Loads the role properties for the selected role and module.
	 */
	private void loadPermissions() {
		LOGGER.info("reload Permissions");
		kernelRolePermissionMap = new HashMap<String, KernelRolePermission>();

		// first some initialization
		initializePermissionRoles();
		for (KernelRole role : this.roles) {
			// get all assigned permissions
			// List<KernelRolePermission> rolePermissions = rolePermissionLogic.getKernelRolePermissions();
			List<Permission> assignedPermissionsOfRole = rolePermissionLogic.getAssignedPermissionsOfRole(role.getId());
			if (assignedPermissionsOfRole.isEmpty()) {
				continue;
			}
			for (Permission assignedPermissionOfRole : assignedPermissionsOfRole) {
				// mapPermissionRoles contains all permissions of the currently selected module
				TreeMap<KernelRole, RolePermission> roleMap = this.mapPermissionRoles.get(assignedPermissionOfRole
						.getName());
				if (roleMap == null) {
					continue;
				}
				// replace the dummy
				RolePermission rolePermission = roleMap.get(role);
				rolePermission.setDummy(false);
				rolePermission.setModuleId(roleMap.get(role).getModuleId());
				rolePermission.setAssigned(true);
				rolePermission.setDefaultAssignment(true);
				KernelRolePermission kernelRolePermission = null;
				try {
					kernelRolePermission = rolePermissionLogic.getKernelRolePermission(role.getId(),
							assignedPermissionOfRole.getName());
				} catch (RolePermissionLogicException e) {
					// should never happen
					LOGGER.error(e.getMessage());
				}
				kernelRolePermissionMap.put(getRolePermissionKey(rolePermission), kernelRolePermission);
			}
		}
		LOGGER.info("Number of found Permissions: " + this.kernelRolePermissionMap.size());

		storePermissionOriginValues();
	}

	/**
	 * Creates the role permission map and fills it with dummy data for the selected module.
	 */
	private void initializePermissionRoles() {
		this.mapPermissionRoles = new TreeMap<String, TreeMap<KernelRole, RolePermission>>();

		this.roles = null;
		this.permissions = null;

		getPermissionsOfModule();
		getRoles(); // get all active roles

		HashMap<Permission, String> rolesPermissionsMap = new HashMap<Permission, String>();
		if (this.selectedModuleId == 0) {
			rolesPermissionsMap = rolePermissionLogic.getModulePermissionMap();
		}

		if (this.permissions == null || this.roles == null) {
			return;
		}

		for (String permission : this.permissions) {

			TreeMap<KernelRole, RolePermission> roleMap = new TreeMap<KernelRole, RolePermission>(
					new Comparator<KernelRole>() {

						@Override
						public int compare(KernelRole o1, KernelRole o2) {
							if (o1.isSystemRole()) {
								if (o2.isSystemRole()) {
									return o1.getId() - o2.getId();
								}
								return 1;
							} else if (o2.isSystemRole()) {
								return -1;
							}

							return o1.getRole().compareTo(o2.getRole());
						}
					});
			for (KernelRole role : this.roles) {
				if (this.selectedModuleId == 0) {
					roleMap.put(
							role,
							new RolePermission(role, permission, rolesPermissionsMap.get(new SimplePermission(
									permission)), true));
				} else {
					roleMap.put(role, new RolePermission(role, permission, this.selectedModule, true));
				}
			}

			this.mapPermissionRoles.put(permission, roleMap);
		}
	}

	/**
	 * Gets the key for the map which contains the role permission entities. 
	 * 
	 * @param rolePermission	The role permission for which the key shall be created.
	 * 
	 * @return	The key.
	 */
	private String getRolePermissionKey(RolePermission rolePermission) {
		return getRolePermissionKey(rolePermission.getRoleName(), rolePermission.getPermission());
	}

	private String getRolePermissionKey(final String role, final String permission) {
		return role + "|" + permission;
	}

	/**
	 * Checks whether the displayed data was changed. 
	 * 
	 * @return		True, if changed data is displayed, else false.
	 */
	public boolean isChangedData() {
		if (mapPermissionRoles == null || originValues == null) {
			return false;
		}
		// if(!isChanged) {
		for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles.entrySet()) {
			for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue().entrySet()) {
				if (isChanged(rolePermissionEntry.getValue())) {
					isChanged = true;
					return true;
				}
			}
		}
		// }

		return false;
	}

	/**
	 * Checks whether a {@link KernelRolePermission} was changed.  
	 * 
	 * @param rolePermission	The permission.
	 * 
	 * @return	True, if the permission was changed, else false.
	 */
	private boolean isChanged(final RolePermission rolePermission) {
		if (rolePermission.isAssigned() != originValues.get(getRolePermissionKey(rolePermission))) {
			return true;
		}

		return false;
	}

	/**
	 * Checks whether the displayed data was changed. 
	 * 
	 * @return		True, if changed data is displayed, else false.
	 */
	public boolean isDefaultDifferent() {
		if (this.mapPermissionRoles == null) {
			return false;
		}

		for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles.entrySet()) {
			for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue().entrySet()) {
				RolePermission rolePermission = rolePermissionEntry.getValue();

				if (rolePermission.isAssigned() != rolePermission.isDefaultAssignment()) {
					return true;
				}
			}
		}

		return false;
	}

	/**
	 * Stores the origin values of the role permissions. 
	 */
	private void storePermissionOriginValues() {
		originValues = new HashMap<String, Boolean>();

		for (Entry<String, TreeMap<KernelRole, RolePermission>> mapPermissionRolesEntry : mapPermissionRoles.entrySet()) {
			for (Entry<KernelRole, RolePermission> rolePermissionEntry : mapPermissionRolesEntry.getValue().entrySet()) {
				originValues.put(getRolePermissionKey(rolePermissionEntry.getValue()), rolePermissionEntry.getValue()
						.isAssigned());
			}
		}
	}

	/**
	 * Gets the selected module.
	 * 
	 * @return		The selected module. 
	 */
	public String getSelectedModule() {
		return selectedModule;
	}

	/**
	 * Gets all available modules which are stored in the database.
	 * 
	 * @return	A list with all available modules.
	 */
	public List<SelectItem> getAvailableModules() {
		if (this.modules == null) {
			reloadModules();
		}
		if (isChanged) {
			// some check-boxes have been changed and need to be saved or reverted before another module can be selected
			// reset component to the backup value of module id before change of module was called
			this.selectedModuleId = this.bkupselectedModuleId;
			this.selectedModule = this.bkupselectedModule;
		}

		return this.modules;
	}

	/**
	 * Reloads the modules.
	 */
	public void reloadModules() {
		LOGGER.info("reload Modules");
		this.modules = new ArrayList<SelectItem>();

		List<String> moduleStrings = rolePermissionLogic.getModules();

		Collections.sort(moduleStrings, String.CASE_INSENSITIVE_ORDER);

		int counter = 0;
		this.modules.add(new SelectItem(counter++, SSMSMessages.getMessage(VALUE_ALL_MODULES_LABEL,
				localeBean.getLocale())));
		for (String module : moduleStrings) {
			this.modules.add(new SelectItem(counter++, module));
		}
		LOGGER.info("Number of found Modules: " + this.modules.size());

		this.selectedModuleId = 0;
		this.selectedModule = this.modules.get(this.selectedModuleId).getLabel();
	}

	/**
	 * @return the selectedModuleId
	 */
	public int getSelectedModuleId() {
		return selectedModuleId;
	}

	/**
	 * @param selectedModuleId the selectedModuleId to set
	 */
	public void setSelectedModuleId(final int selectedModuleId) {
		// this.selectedModuleId = selectedModuleId;
	}

	/**
	 * Gets a list of all existing permissions.
	 * 
	 * @return A list with permissions.
	 */
	public List<String> getPermissionsOfModule() {
		if (this.permissions == null) {
			if (this.selectedModuleId == 0) {
				// all modules
				this.permissions = rolePermissionLogic.getPermissionNames(null);
			} else {
				this.permissions = rolePermissionLogic.getPermissionNames(this.selectedModule);
			}
			Collections.sort(this.permissions, String.CASE_INSENSITIVE_ORDER);
		}

		return permissions;
	}

	/**
	 * @return the roleNames
	 */
	public List<String> getRoleNames() {
		if (roleNames == null) {
			roleNames = rolePermissionLogic.getRoleNames();
			Collections.sort(roleNames, String.CASE_INSENSITIVE_ORDER);
		}
		return roleNames;
	}

	/**
	 * @return the KernelRole roles - all active roles
	 */
	public List<KernelRole> getRoles() {
		if (roles == null) {
			roles = kernelRoleLogic.getActiveKernelRolesFilterByTenantId();
		}
		return roles;
	}

	/**
	 * Gets a list with the role permissions for a specific permission.
	 * 
	 * @param permission	The permission to get the roleNames for.
	 * 
	 * @return	A list with role permissions.
	 */
	public List<RolePermission> getRolesPermission(String permission) {
		if (this.mapPermissionRoles == null) {
			loadPermissions();
		}
		TreeMap<KernelRole, RolePermission> mapRole = this.mapPermissionRoles.get(permission);
		if (mapRole == null) {
			return new ArrayList<RolePermission>(this.mapPermissionRoles.firstEntry().getValue().values());
		}

		List<RolePermission> perm = new ArrayList<RolePermission>(mapRole.values());
		return perm;
	}

	/**
	 * Gets a description for a given permission name. If the property is not found, the key is returned. 
	 * 
	 * @param permissionName	The permission name.
	 * 
	 * @return	The permission description
	 */
	public String getPermissionDescription(String permissionName) {
		ModuleControl moduleControl = null;
		if (this.selectedModuleId == 0) {
			// all modules has been selected
			moduleControl = getModuleControlFromPermission(permissionName);
			if (moduleControl == null) {
				// This is an unknown module!!
				return "";
			}
		} else {
			moduleControl = moduleManager.getModuleControl(selectedModule);
		}
		String key = "permission." + permissionName + ".shortDescription";
		String value = SSMSMessages.getMessage(moduleControl.getResourceClassName(), key, localeBean.getLocale());
		if (value.equals(key)) {
			return "";
		}
		return value;
	}

	/**
	 * determine the modulecontrol as part of the permission name
	 * @param permissionName
	 * @return
	 */
	private ModuleControl getModuleControlFromPermission(final String permissionName) {
		List<String> listModules = rolePermissionLogic.getModules();
		String mod = null;
		try{
			mod = permissionName.substring(0, permissionName.indexOf(Constants.SEP_US)).toLowerCase();
		} catch (IndexOutOfBoundsException e) {
			LOGGER.warn("Unable to determine module of permission name. Permission seems not containing any moudle prefix separated by '"+Constants.SEP_US+"'");
			return null;
		}
		// Kernel permissions have different prefixes. Try to identify and set default module control name for message resource
		if(KernelPermissions.LIST_KERNELPERMISSION_PREFIXES.contains(mod.toUpperCase())){
			mod = KernelModuleControl.ID;
		}
		if (listModules.contains(mod)){
			return moduleManager.getModuleControl(mod);
		}
		LOGGER.warn("Unable to determine module of permission name. Unsupported permission.");
		return null;
	}

	/**
	 * @return the mapPermissionRoles
	 */
	public TreeMap<String, TreeMap<KernelRole, RolePermission>> getMapPermissionRoles() {
		return mapPermissionRoles;
	}

	/**
	 * @param mapPermissionRoles the mapPermissionRoles to set
	 */
	public void setMapPermissionRoles(TreeMap<String, TreeMap<KernelRole, RolePermission>> mapPermissionRoles) {
		this.mapPermissionRoles = mapPermissionRoles;
	}
	
	/**
	 * Gets the file which contains the permission that have to be assigned or unassigned.
	 * 
	 * @return
	 */
	public UploadedFile getRolePermissionsFile() {
		return rolePermissionsFile;
	}

	/**
	 * Sets the file which contains the permissions that have to be assigned or unassigned.
	 * 
	 * @param rolePermissionsFile
	 */
	public void setRolePermissionsFile(UploadedFile rolePermissionsFile) {
		this.rolePermissionsFile = rolePermissionsFile;
	}
}
