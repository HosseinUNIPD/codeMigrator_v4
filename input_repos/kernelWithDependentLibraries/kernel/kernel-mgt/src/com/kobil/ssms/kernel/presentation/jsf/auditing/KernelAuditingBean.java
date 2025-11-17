package com.kobil.ssms.kernel.presentation.jsf.auditing;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelAuditing_;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.auditing.AuditingAction;
import com.kobil.ssms.kernel.logic.auditing.AuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingDTO;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterItem;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.JSFModule;
import com.kobil.ssms.kernel.presentation.jsf.KernelJSFModule;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author dmichel KObil GmbH
 * 
 */
@Named("kernelAuditingBean")
@SessionScoped
public class KernelAuditingBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelAuditingBean.class);


	public static final String FILTERS = "kernelAuditing.filters";
	public static final String FILTER_GROUP = "kernelAuditing.filterGroup";

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.Logs.error.dataRetrievalFailed";

	@Inject
	UserSession userSession;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Override
	protected String getPageFlowFilterCollectionKey() {
		return FILTERS;
	}

	@Override
	protected String getPageFlowFilterGroupKey() {
		return FILTER_GROUP;
	}

	@Override
	protected void setSelectedElements(Object o) {
		setSearchString((String) o);
	}

	@Override
	public String getSelectedDefault() {
		return getSearchString();
	}

	public void setSearchString(String searchString) {
		this.searchString = searchString;
	}

	public String getSearchString() {
		return (this.searchString == null || this.searchString.isEmpty()) ?  Constants.DEFAULT_SELECTED : this.searchString;
	}

	@Override
	public UIXTable getDataTable() {
		return this.getKernelAuditingTable();
	}

	public UIXTable getKernelAuditingTable() {
		return kernelAuditingTable == null ? null : kernelAuditingTable.getComponent();
	}

	public void setKernelAuditingTable(UIXTable kernelAuditingTable) {
		this.kernelAuditingTable = ComponentReference.newUIComponentReference(kernelAuditingTable);
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_AUDITING;
	}

	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getDataTable();
		if (table != null && table.getSelectedRowKeys() != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	private String searchString;

	private transient List<KernelAuditingDTO> dataList = new ArrayList<KernelAuditingDTO>();
	private transient List<KernelAuditingDTO> groups = new ArrayList<KernelAuditingDTO>();

	// lists for drop down filtering
	private List<AuditingAction> auditingActions;
	private List<AuditingSubject> auditingSubjects;
	private List<KernelRole> kernelRoles;
	private Map<String, String> auditingModulesMap = new HashMap<>();	

	private ComponentReference<UIXTable> kernelAuditingTable;

	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	transient private KernelAuditingLogic kernelAuditingLogic;
	
	@Inject
	@Any
	private Instance<JSFModule> allModules;

	@Inject
	private transient ModuleManager moduleManager;

	@Inject
	private transient KernelAuditingAssignment kernelAuditingAssignment;

	@Inject
	transient KernelRoleLogic kernelRoleLogic;

	private String selectedPeriod = PeriodType.WEEK.name();

	public enum PeriodType {
		DAY, 
		WEEK,
		MONTH,
		YEAR
	}
	
	// advanced search action / subject name collections for DropDownMapping
	private List<FilterItem> auditActionCollection = new ArrayList<FilterItem>();
	private List<FilterItem> auditSubjectCollection = new ArrayList<FilterItem>();
	private List<FilterItem> kernelRoleCollection = new ArrayList<FilterItem>();
	private List<FilterItem> auditModulesCollection = new ArrayList<FilterItem>();

	public List<KernelAuditingDTO> getAuditings() {
		return this.dataList;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

    public String getSelectedPeriod() {
		return selectedPeriod;
	}

	public void setSelectedPeriod(String selectedPeriod) {
		this.selectedPeriod = selectedPeriod;
	}	
	
	@PostConstruct
	public void init(){
		// fetch most up to date drop down value mappings
		updateMappingsForSearch();
		setSortBy("auditTimestamp");
	}
	
	/**
	 * Refresh the module display names according to the current locale. 
	 */
	private void refreshAuditingModulesMap() {
		if (allModules != null) {
			for (JSFModule module : allModules) {
				auditingModulesMap.put(module.getModuleName(), module.getDisplayName());
			}
		}
	}

	@Override
	protected void createDefaultFilter(String selectedElement) {
		selectedElement = getModuleName(selectedElement);
		UsableSearchFilter auditingModuleFilter = 
				JPAFilterHelper.createStringUsableSearchFilter(1, getViewConstant(), KernelAuditing_.auditModuleId, 
					FilterConditionType.EQUALS, selectedElement);
		addFilter(auditingModuleFilter, true);	
		setLogicalConnector(LogicalOperators.OR);
	}

	@Override
	public void reload() {
		reloadAuditingData();
	}

	@Override
	public boolean isDataExists() {
		return dataList.size() > 0;
	}

	private String getModuleName(final String moduleDisplayName) {
		for (Entry<String, String> entry : auditingModulesMap.entrySet()) {
			if (entry.getValue().equalsIgnoreCase(moduleDisplayName)) {
				return entry.getKey();
			}
		}

		return moduleDisplayName;
	}
	
	/**
	 * This method calls the KernelAuditingLogic to retrieve the filtered data from the database.
	 */
	@CheckPermission(value = KernelPermissions.S_KERNEL_AUDITING_VIEW, messageFaces = MessagingStrategy.EXCEPTION) 	
	public void reloadAuditingData() {
		logger.info("reload AuditingData");

		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			dataList.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				groups.clear();
				CombinedFilter reportingFilter = createCombinedFilter();
				JPASortingColumnInfo jpaSortingColumnInfo = getSortingColumnInfoFromTable(getSortBy(), isAscending());
				if (jpaSortingColumnInfo == null) {
					if ("auditDetails".equals(getSortBy())) {
						JPAFilterColumnInfo jpaFilterColumnInfo = new JPAFilterColumnInfo(KernelAuditing_.auditDetails, FilterType.STRING);
						jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, isAscending());
					}
				}
                RangeResponse<KernelAuditingDTO> rangeResult = kernelAuditingLogic.getKernelAuditingList(reportingFilter, rangeParams, jpaSortingColumnInfo);
				groups = rangeResult.getValues();
				logger.info("Number of paged audits: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}

			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			dataList = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found AuditingsData: " + this.dataList.size());
		} catch (LogicLayerException e) {
			logger.warn("Reloading of report data has failed", e);

			// clear the old data
			this.dataList.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}
		
		refreshAuditingModulesMap();

		jsfKernelBean.addPartialTarget(getDataTable());
		jsfKernelBean.addPartialTarget(getFilterGroup());
		jsfKernelBean.addPartialTarget(getMessageDisplay());
		jsfKernelBean.addPartialTarget(pagerBean.getPagerData());
	}
	
    private CombinedFilter createCombinedFilter() {
    	
    	FilterCollection<UsableSearchFilter> reportingFilter = this.getFilterCollection();
        if (reportingFilter == null || reportingFilter.isEmpty()) {

        	addDefaultFilter();

			reportingFilter = this.getFilterCollection();
			if (reportingFilter == null) {
				reportingFilter = new FilterCollection<UsableSearchFilter>(LogicalOperators.AND);
			}
        }

    	FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
    	CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, reportingFilter);

    	assert (selectedPeriod != null);
    	if (!selectedPeriod.equals("UNLIMITED")) {

        	// Calculate the default time period starting date
        	Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
        	calendar.set(Calendar.HOUR_OF_DAY, 0);
        	calendar.set(Calendar.MINUTE, 0);
        	calendar.set(Calendar.SECOND, 0);
        	calendar.set(Calendar.MILLISECOND, 0);    

	    	PeriodType type = PeriodType.valueOf(selectedPeriod);
	    	switch (type) {
	    		case DAY:
	    			calendar.add(Calendar.DATE, -2);
	    			break;
	    		case WEEK:
	    			calendar.add(Calendar.DATE, -8);
	    			break;
	    		case MONTH:
	    			calendar.add(Calendar.MONTH, -1);
	    			calendar.add(Calendar.DATE, -1);
	    			break;
	    		case YEAR:
	    			calendar.add(Calendar.YEAR, -1);
	    			calendar.add(Calendar.DATE, -1);
	    			break;
	    	}
	    	
	    	InternalSearchFilter dateFilter = JPAFilterHelper.createDateInternalSearchFilter(3,
					KernelAuditing_.auditTimestamp, FilterConditionType.GREATER, calendar.getTime());

	    	internalFilters.addFilter(dateFilter);
    	}

        return cFilter;
    }

    /**
	 * Gets a description for a given auditing action key. If the property is not found, the actionnamekey is returned. 
	 * 
	 * @param permissionName	The permission name.
	 * 
	 * @return	The permission description
	 */
    /**
     * Gets a internationalized auditing action name for a given auditing action key and moduleId.
     * @param moduleId - the moduleid where the auditing action should be propagated
     * @param actionKey - the auditing action key to be resolved
     * @return empty if the auditing action name could not be found in the cached set of auditing actions
     * <br> the auditing actionname according to the propagated auditing action and the moduleId was not found 
     * <br> the auditing actionname according to the propagated auditing action if the resource key could not be resolved by the message resource
     * <br> the auditing internationalized resource value according to the module message resource and language
     */
	public String getActionDescription(String moduleId, int actionKey) {
		String actionName = kernelAuditingAssignment.getAuditingActionsSetActionName(actionKey);
		if (actionName == null || actionName.isEmpty()){
			return "";
		}
		if (moduleId == null || moduleId.isEmpty()){
			return actionName;
		}
		ModuleControl moduleControl = null;
		if (actionKey == KernelAuditingAction.SSMSMODIFY.getKey() && !moduleId.equals(KernelModuleControl.ID)){
			// in case advanced settings are modified we have to get the kernel resource keys
			moduleId = KernelModuleControl.ID;
		}
		moduleControl = moduleManager.getModuleControl(moduleId);
		if( moduleControl == null){
			logger.error("Missing module control for moduleid "+moduleId);
			return actionName;
		}
		String key = "audit.action." + actionName.toUpperCase();
		String value =  SSMSMessages.getMessage(moduleControl.getResourceClassName(), key , localeBean.getLocale());
		if (value.equals(key)) {
			logger.warn("Missing resource for key "+key);
			return actionName;
		}
		return value;
	}
	
	/**
	 * Gets a internationalized auditing subject name for a given auditing subject key and moduleId.
	 * @param moduleId - the moduleid where the auditing subject should be propagated
	 * @param subjectKey - the auditing subject key to be resolved
	 * @return empty if the auditing subject name could not be found in the cached set of auditing subjects
	 * <br> the auditing subjectname according to the propagated auditing subject and the moduleId was not found 
	 * <br> the auditing subjectname according to the propagated auditing subject if the resource key could not be resolved by the message resource
	 * <br> the auditing internationalized resource value according to the module message resource and language
	 */
	public String getSubjectDescription(String moduleId, int subjectKey) {
		String subjectName = kernelAuditingAssignment.getAuditingSubjectsSetSubjectName(subjectKey);
		if (subjectName == null || subjectName.isEmpty()){
			return "";
		}
		if (moduleId == null || moduleId.isEmpty()){
			return subjectName;
		}		
		ModuleControl moduleControl = null;
		if (subjectKey == KernelAuditingSubject.SSMSADVANCEDSETTINGS.getKey() && !moduleId.equals(KernelModuleControl.ID)){
			// in case advanced settings are modified we have to get the kernel resource keys 
			moduleId = KernelModuleControl.ID;
		}		
		moduleControl = moduleManager.getModuleControl(moduleId);
		if( moduleControl == null){
			logger.error("Missing module control for moduleid "+moduleId);
			return subjectName;
		}
		String key = "audit.subject." + subjectName.toUpperCase();
		String value =  SSMSMessages.getMessage(moduleControl.getResourceClassName(), key , localeBean.getLocale());
		if (value.equals(key)) {
			logger.warn("Missing resource for key "+key);
			return subjectName;
		}
		return value;
	}
	
	public String getModuleDisplayName(String moduleName) {
		String moduleDisplayName = auditingModulesMap.get(moduleName);
		return moduleDisplayName == null? StringUtils.EMPTY : moduleDisplayName;
	}
	

	@Override
	protected Map<FilterColumnInfo, List<FilterItem>> getDropDownFilterMapping() {
		updateMappingsForSearch();
	
		Map<FilterColumnInfo, List<FilterItem>> map = new LinkedHashMap<FilterColumnInfo, List<FilterItem>>(); 
		
		map.put(KernelJSFModule.KERNEL_AUDITING_FILTER_ACTION, auditActionCollection);
		map.put(KernelJSFModule.KERNEL_AUDITING_FILTER_SUBJECT, auditSubjectCollection);
		map.put(KernelJSFModule.KERNEL_AUDITING_FILTER_OPERATORROLE, kernelRoleCollection);
		map.put(KernelJSFModule.KERNEL_AUDITING_FILTER_MODULE, auditModulesCollection);
		
		return map;
	}
	
	/**
	 * extract moduleid from auditingaction or auditingsubject item
	 * @param action - might be null, then subject should be defined
	 * @param subject -might be null, then action should be not null
	 * @return moduleID or empty string if both parameter are null or the moduleid could not be extracted
	 */
	private String getModuleFromAuditingKey(AuditingAction action, AuditingSubject subject){
		List<String> moduleIds = kernelAuditingAssignment.getModulesList();
		String auditname;
		if(action != null){
			auditname = action.name();
		} else if (subject != null) {
			auditname = subject.name();
		} else {
			return "";
		}
		if(auditname.startsWith("SSMS")){
			return KernelModuleControl.ID;
		}
		for(String moduleId : moduleIds){
			if(auditname.startsWith(moduleId.toUpperCase())){
				return moduleId;
			}
		}
		logger.warn("Unable to determine auditing action or auditing subject module name: " + auditname); // should never happen, but ;)
		return "";
	}

	/**
	 * use during init and call of dropdownfiltermapping to deliver must up to date drop down lists
	 */
	private void updateMappingsForSearch(){
		//clean up first
		if(auditActionCollection != null && !auditActionCollection.isEmpty()){
			auditActionCollection.clear();
		}
		if(auditSubjectCollection != null && !auditSubjectCollection.isEmpty()){
			auditSubjectCollection.clear();
		}
		if(kernelRoleCollection != null && !kernelRoleCollection.isEmpty()){
			kernelRoleCollection.clear();
		}
		if(auditModulesCollection != null && !auditModulesCollection.isEmpty()){
			auditModulesCollection.clear();
		}

		// initialize
		auditingActions = kernelAuditingAssignment.getAvailableAuditingActions(false);
		for(AuditingAction action : auditingActions){
			auditActionCollection.add(new FilterItem(Integer.toString(action.getKey()), 
												getActionDescription(getModuleFromAuditingKey(action, null), action.getKey())));
		}

		auditingSubjects = kernelAuditingAssignment.getAvailableAuditingSubjects(false);
		for(AuditingSubject subject : auditingSubjects){
			auditSubjectCollection.add(new FilterItem(Integer.toString(subject.getKey()), 
												getSubjectDescription(getModuleFromAuditingKey(null, subject), subject.getKey())));
		}

		kernelRoles = kernelRoleLogic.getKernelRoles();
		for(KernelRole role : kernelRoles) {
			kernelRoleCollection.add(new FilterItem(Integer.toString(role.getId()), role.getRole()));
		}

		if (allModules != null) {
			for(JSFModule module : allModules) {
				auditModulesCollection.add(new FilterItem(module.getModuleName(), module.getDisplayName()));
				auditingModulesMap.put(module.getModuleName(), module.getDisplayName());
			}
		}		
	}
}
