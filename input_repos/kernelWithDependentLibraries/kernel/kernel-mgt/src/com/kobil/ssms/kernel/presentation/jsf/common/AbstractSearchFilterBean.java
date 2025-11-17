package com.kobil.ssms.kernel.presentation.jsf.common;

import java.io.Serializable;
import java.util.*;
import java.util.Map.Entry;

import javax.enterprise.context.Conversation;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.component.UIComponent;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.filter.*;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.presentation.jsf.DataControlBean;
import com.kobil.ssms.kernel.presentation.jsf.RequestStatuses;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.logging.log4j.util.Strings;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.component.core.layout.CorePanelGroupLayout;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.LaunchEvent;
import org.apache.myfaces.trinidad.event.ReturnEvent;

import com.kobil.ssms.kernel.logic.exception.SearchFilterConversionException;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * Abstract class for beans with !! one !! search filter function
 * 
 * @author Simon Kulessa
 */
public abstract class AbstractSearchFilterBean extends DataControlBean implements Serializable {

	private static final String MESSAGE_SEARCH_CRITERIA_MATCH = "dialog.advancedSearch.criteria.match";

	private static final Logger logger = Logger.getLogger(AbstractSearchFilterBean.class);

	private static final long serialVersionUID = 1L;
	
	private FilterCollection<UsableSearchFilter> usableSearchFiltersCollection = new FilterCollection<>(
			LogicalOperators.AND);
	
	private CorePanelGroupLayout filterGroup;
	
	@Inject
	protected LocaleBean localeBean;

	@Inject
	protected Conversation conversation;

	@Inject
	protected JSFKernelBean jsfKernelBean;

	@Inject 
	AdvancedSearchBean advancedSearch;
	
	@Inject
	private TenantContext tenantCtx;
	
	private UUID storedTenantId = null;
	
	/**
	 * @return the filter collection key
	 */
	@Deprecated
	protected abstract String getPageFlowFilterCollectionKey();
	
	/**
	 * @return the filter group key
	 */
	@Deprecated
	protected abstract String getPageFlowFilterGroupKey();
	
	/**
	 * Stores the selected element 
	 *
	 * @param o		reference to the selected element
	 */
	protected abstract void setSelectedElements(Object o);
	
	/**
	 * Returns the reference to the data table
	 *
	 * @return		data table
	 */
	public abstract UIXTable getDataTable();
	
	/**
	 * Returns the unique view identifier
	 *
	 * @return 		view constant
	 */
	protected abstract ViewConstants getViewConstant();
	
	/**
	 * Returns the message class for localizing module specific filter messages.
	 * 
	 * @return		message class
	 */
	protected abstract Class<?> getMessageClass();
	
	/**
	 * This method is called after an action was executed
	 * 
	 * @param e		ActionEvent
	 */
	public abstract void cleanSelected(ActionEvent e);

	/**
	 * Creates the default filter
	 * 
	 * @param selectedElement						selected element / default input
	 *
	 * @throws SearchFilterConversionException		if the creation of the default filter fails, because the input is invalid
	 */
    protected abstract void createDefaultFilter(final String selectedElement) throws SearchFilterConversionException;


    /**
     * Returns a mapping of columns that are supposed to have a drop down representation
     * in the advanced search dialog.
     * 
     * In the default version no such filters are present. If you want to
     * add some dropdown filter this method needs to be overridden
     *
     * @return	contains for each desired column the list of available choices
     */
	@SuppressWarnings("unchecked")
	protected Map<FilterColumnInfo, List<FilterItem>> getDropDownFilterMapping() {
		return Collections.emptyMap();
	}

    
    /**
     * Returns the basic search string
     *
     * @return basic search string
     */
    public abstract String getSelectedDefault();

    /*
     * Returns the filter collection contained in the page flow
     */
	protected FilterCollection<UsableSearchFilter> getFilterCollection() {
		dropFiltersIfTenantWasChanged();
		fillStoredTenantId();
    	return usableSearchFiltersCollection;
    }

    protected void fillStoredTenantId() {
		if (tenantCtx != null) {
			storedTenantId = tenantCtx.getKsTenantId();
		}
	}

    /**
     * Returns the filters
     * 
     * @return the filters
     */
	public List<UsableSearchFilter> getFilters() {

    	FilterCollection<UsableSearchFilter> userFilter = getFilterCollection();
    	if (userFilter == null) {
    		return null;
    	}

    	return userFilter.getFilters();
    }
    
    /**
     * Returns the localized explanation string for the used filter logic connector.
     * 
     * If the connector is unknown or empty, function returns null.
     * 
     * @return localized explanation string
     */
    public String getFilterLogicConnectorText() {
		try {
			FilterCollection<UsableSearchFilter> collection = getFilterCollection();

			if (collection != null) {

				LogicalOperators connector = collection.getLogicalConnector();

				if(Strings.isNotEmpty(this.getSelectedDefault()) &&
						!this.getSelectedDefault().equals(Constants.JPA_SEARCH_STR) ){
					return  SSMSMessages.getMessage(MESSAGE_SEARCH_CRITERIA_MATCH, localeBean.getLocale(), this.getSelectedDefault() );
				}

				if (connector != null) {
					return SSMSMessages.getMessage(connector.getKey(), localeBean.getLocale());

				} else {
					logger.warn("No logical connector defined");
					return null;
				}
			}

		} catch (RuntimeException t) {
			logger.warn(t.getMessage(), t);
		}

		return null;
	}

	public void launchListener_launchAdvancedSearch(LaunchEvent event){
		RequestStatuses.preventDataReload();
		if (conversation.isTransient()) {
			conversation.begin();
		}

		advancedSearch.setView(getViewConstant());

		Map<FilterColumnInfo, List<FilterItem>> map = getDropDownFilterMapping();
		for (Entry<FilterColumnInfo, List<FilterItem>> entry : map.entrySet()) {
			advancedSearch.addRenderAsChoice(entry.getKey(), entry.getValue());
		}

		List<FilterColumnInfo> possibleFilters = 
				FilterRegistry.getInstance().getFiltersForView(getViewConstant());
		advancedSearch.installFilterBean(possibleFilters, getMessageClass());

		FilterCollection<UsableSearchFilter> userFilters = getFilterCollection().clone();
		advancedSearch.setFilters(userFilters.getFilters());
		advancedSearch.setLogicalOperation(getLogicalConnector());
	}


    /**
     * Sets the filters given in the advanced search dialog
     * 
     * @param e
     */
    @SuppressWarnings("unchecked")
	public void returnListener_saveAdvancedFilters(ReturnEvent e) {

        if (e.getReturnValue() != null) {

            FilterCollection<UsableSearchFilter> userFilters = 
            	(FilterCollection<UsableSearchFilter>) e.getReturnValue();
            
            setFilters(userFilters.getFilters());
            setLogicalConnector(userFilters.getLogicalConnector());
			reload();
        } else {
			RequestStatuses.preventDataReload();
		}

        // refresh table
        addPartialTarget(getDataTable());
        // refresh the summary of entered filters
        addPartialTarget(getFilterGroup());
        // clear selected elements
        cleanSelected(null);

        // End the conversation
		if (!conversation.isTransient()) {
	        conversation.end();
		}

    }
    
    /**
     * Removes the filters that the user entered.
     */
    public void removeFilters() {

        // empty the filters
        setFilters(null);

        // also empty the page flow
        setSelectedElements(null);
        
        UIXTable table = getDataTable();
        if (table != null) {
        	table.setSortCriteria(null);
        }
        
		// To reset the page when advanced search is used.
		advancedSearch.resetAdvancedSearchPageToBasePage();

		if (storedTenantId != null && tenantCtx.getKsTenantId().equals(storedTenantId)) {
			reload();
		}
    }
    

    
    /**
     * Sets the filter collection
     * 
     * @param filters
     */
	public void setFilters(List<UsableSearchFilter> filters) {
        if (filters != null) {
            if (usableSearchFiltersCollection == null) {
            	usableSearchFiltersCollection = new FilterCollection<>(LogicalOperators.AND);
            }

            usableSearchFiltersCollection.setFilters(filters);
        } else {
        	usableSearchFiltersCollection = null;
        }

    }
    
	protected void addFilter(UsableSearchFilter filter, boolean clear) {
        if (usableSearchFiltersCollection == null) {
            // create a new filter collection
        	usableSearchFiltersCollection = new FilterCollection<>(LogicalOperators.AND);
        } else if (clear) {
            usableSearchFiltersCollection.getFilters().clear();
        }
        // add the filter
        usableSearchFiltersCollection.addFilter(filter);
    }
    
    /**
     * Returns the logical connector.
     * 
     * @return the logical connector
     */
	public LogicalOperators getLogicalConnector() {
        if (usableSearchFiltersCollection != null) {
        	return usableSearchFiltersCollection.getLogicalConnector();
        }

        return LogicalOperators.AND;
    }

    /**
     * Sets the logical connector.
     * 
     * @param logicalConnector
     */
	public void setLogicalConnector(LogicalOperators logicalConnector) {
        if (usableSearchFiltersCollection == null) {
            // create a new filter collection
        	usableSearchFiltersCollection = new FilterCollection<>(logicalConnector);
        } else {
            // simply change the logical connector
        	usableSearchFiltersCollection.setConnector(logicalConnector);
        }
    }

    /**
     * @return the filterGroup
     */
    public CorePanelGroupLayout getFilterGroup() {
    	return filterGroup;
    }

    /**
     * @param filterGroup
     *            the filterGroup to set
     */
    public void setFilterGroup(CorePanelGroupLayout filterGroup) {
    	this.filterGroup = filterGroup;
    }

    /**
     * Sets a filter to search with a stick ID.
     *
     * @return	true			if the filters could be defined
     * 			false			if the creation of the default filter fails
     */
    public boolean addDefaultFilter() {

        String selectedElement = getSelectedDefault();

        if (selectedElement != null && !selectedElement.isEmpty()) {
        	try {
        		createDefaultFilter(selectedElement);
        	} catch (SearchFilterConversionException e) {
        		logger.warn("An error occurred while creating the default filters", e);
        		addFacesTextMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
        		return false;
        	}
        } else {
            setFilters(null);
        }

		// Trigger partial update of these components (if they exist already)
		RequestContext context = jsfKernelBean.getRequestContext();
		if (context != null) {

			CorePanelGroupLayout filterGroup = getFilterGroup();
			if (filterGroup != null) {
				context.addPartialTarget(filterGroup);
			}

			UIXTable dataTable = getDataTable();
			if (dataTable != null) {
				context.addPartialTarget(dataTable);
			}
		}
		
		// To reset the page when advanced search is used.
		advancedSearch.resetAdvancedSearchPageToBasePage();
		
		return true;
    }

	public void addDefaultFilterWithReload() {
		addDefaultFilter();
		reload();
	}

    protected void addFacesTextMessage(final Severity severity, String textMessage) {    
    	jsfKernelBean.addFacesMessage(severity, textMessage);
    }

    protected void addFacesMessage(final Severity severity, final String messageKey, final Object... data) {
    	jsfKernelBean.addFacesMessage(severity, getMessageClass(), messageKey, data);
    }

    protected void addPartialTarget(final UIComponent component) {
    	jsfKernelBean.addPartialTarget(component);
    }

    protected void processSelection(final TableSelectionProcessingInterface<?> processor, final String messageKey) {
    	jsfKernelBean.processSelection(getDataTable(), processor, messageKey, getMessageClass());
    }
    
	private void dropFiltersIfTenantWasChanged() {
		// tenant switch occurred
		if (storedTenantId != null && !tenantCtx.getKsTenantId().equals(storedTenantId)) {
			removeFilters();
		}
	}
	
	protected JPAFilterColumnInfo getColumnInfoByName(List<FilterColumnInfo> possibleFilters, String orderField) {
		if(possibleFilters == null || orderField == null) return null;
		for(FilterColumnInfo possibleFilter: possibleFilters) {
			if( possibleFilter instanceof JPAFilterColumnInfo) {
				JPAFilterColumnInfo ci = (JPAFilterColumnInfo) possibleFilter;
				if (orderField.contains(".") && ci.getJPAReference() != null && ci.getJoinReference() != null) {
					String columnNameToSort = ci.getJoinReference().getName() + "." + ci.getJPAReference().getName();
					if (orderField.equalsIgnoreCase(columnNameToSort)) {
						return ci;
					}
				}
				if (ci.getJPAReference() != null && orderField.equalsIgnoreCase(ci.getJPAReference().getName()) || ci.getJoinReference() != null && orderField.equalsIgnoreCase(ci.getJoinReference().getName())) {
					return ci;
				}
			}
		}
		return null;
	}

	protected JPASortingColumnInfo getSortingColumnInfoFromTable(String orderField, boolean ascending) {
		JPASortingColumnInfo jpaSortingColumnInfo = null;
        if (StringUtils.isNotEmpty(orderField )) {
            List<FilterColumnInfo> possibleFilters =  FilterRegistry.getInstance().getFiltersForView(getViewConstant());
            // Find column info for sorting from the list above
            JPAFilterColumnInfo jpaFilterColumnInfo = getColumnInfoByName(possibleFilters, orderField);
            if (jpaFilterColumnInfo == null) {
            	return null;
			}
            jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, ascending);
        }

		return jpaSortingColumnInfo;
	}

}
