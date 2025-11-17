package com.kobil.ssms.kernel.presentation.jsf.properties;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;

import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelGroupProperty;
import com.kobil.ssms.kernel.entity.KernelGroupProperty_;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.property.GroupPropertyLogic;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Joachim Frank
 *
 */
@Named("groupPropertiesBean")
@SessionScoped
public class GroupPropertiesBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(GroupPropertiesBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.groupProperties.error.dataRetrievalFailed";

	private static final String DEFAULT_SELECTED = "*";

	private static final String FILTER_GROUP = "kernelGroupProperties.filterGroup";

	private static final String FILTERS = "kernelGroupProperties.filters";

	private String selectedGroupProperty;

	private List<KernelGroupProperty> groupProperties = new ArrayList<KernelGroupProperty>();
	private List<KernelGroupProperty> groups = new ArrayList<KernelGroupProperty>();

	private ComponentReference<UIXTable> groupPropertiesTable;

	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	private transient GroupPropertyLogic groupPropertyLogic;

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
		setSelectedGroupProperty((String) o);
	}

	@Override
	public UIXTable getDataTable() {
		return getGroupPropertiesTable();
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_GROUPPROPERTIES;
	}

	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getGroupPropertiesTable();
		if (table != null && table.getSelectedRowKeys() != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	@Override
	protected void createDefaultFilter(String selectedElement) {

		UsableSearchFilter groupNameFilter = JPAFilterHelper.createStringUsableSearchFilter(1,
				KernelViewConstants.VIEW_GROUPPROPERTIES, KernelGroup_.groupName, KernelGroupProperty_.kernelGroup, FilterConditionType.EQUALS,
				selectedElement);

		addFilter(groupNameFilter, true);

		setLogicalConnector(LogicalOperators.OR);
	}

	@Override
	public String getSelectedDefault() {
		return getSelectedGroupProperty();
	}

	public List<KernelGroupProperty> getGroupProperties() {
		return groupProperties;
	}

	public UIXTable getGroupPropertiesTable() {
		return groupPropertiesTable == null ? null : groupPropertiesTable.getComponent();
	}

	public void setGroupPropertiesTable(UIXTable groupPropertiesTable) {
		this.groupPropertiesTable = ComponentReference.newUIComponentReference(groupPropertiesTable);
	}

	public String getSelectedGroupProperty() {
		return (selectedGroupProperty == null || selectedGroupProperty.isEmpty()) ? DEFAULT_SELECTED
				: selectedGroupProperty;
	}

	public void setSelectedGroupProperty(String selectedGroupProperty) {
		this.selectedGroupProperty = selectedGroupProperty;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	@Override
	public void reload() {
		reloadGroupProperties();
	}

	@Override
	public boolean isDataExists() {
		return groupProperties.size() > 0;
	}

	public void reloadGroupProperties() {
		logger.info("reload GroupProperties");
		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			groupProperties.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				FilterCollection<UsableSearchFilter> groupPropertyFilter = getFilterCollection();
				if (groupPropertyFilter == null || groupPropertyFilter.isEmpty()) {
					addDefaultFilter();

					groupPropertyFilter = getFilterCollection();
					if (groupPropertyFilter == null) {
						groupPropertyFilter = new FilterCollection<>(LogicalOperators.AND);
					}

					logger.info("no filters found - use default filters: " + groupPropertyFilter.toString());
				} else {
					logger.info("use predefined filters: " + groupPropertyFilter.toString());
				}

				JPASortingColumnInfo orderColumnInfo = null;
				RangeResponse<KernelGroupProperty> rangeResult = groupPropertyLogic.getGroupPropertyList(groupPropertyFilter, rangeParams, orderColumnInfo);
				groups = rangeResult.getValues();
				logger.info("Number of paged group properties: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}
			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			groupProperties = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found group properties: " + groupProperties.size());
		} catch (PropertyLogicException e) {
			logger.warn("Reloading of group properties data has failed", e);
			// clear the old data
			groupProperties.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		} catch (PersistenceException e) {
			logger.warn("Reloading of group properties data has failed", e);
			// clear the old data
			groupProperties.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		jsfKernelBean.addPartialTarget(getDataTable());
		jsfKernelBean.addPartialTarget(getFilterGroup());
		jsfKernelBean.addPartialTarget(getMessageDisplay());
		jsfKernelBean.addPartialTarget(pagerBean.getPagerData());
	}
}
