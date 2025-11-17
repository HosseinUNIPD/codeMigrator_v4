
package com.kobil.ssms.kernel.presentation.jsf.properties;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;

import com.kobil.ssms.kernel.logic.filter.*;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelUserProperty;
import com.kobil.ssms.kernel.entity.KernelUserProperty_;
import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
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
@Named("userPropertiesBean")
@SessionScoped
public class UserPropertiesBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(UserPropertiesBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.userProperties.error.dataRetrievalFailed";

	private static final String DEFAULT_SELECTED = "*";

	private static final String FILTER_GROUP = "kernelUserProperties.filterGroup";

	private static final String FILTERS = "kernelUserProperties.filters";

	private String selectedUserProperty;

	private List<KernelUserProperty> userProperties = new ArrayList<KernelUserProperty>();
	private List<KernelUserProperty> groups = new ArrayList<KernelUserProperty>();

	private ComponentReference<UIXTable> userPropertiesTable;

	private ComponentReference<UIXComponent> messageDisplay;
	
	@Inject
	private transient UserPropertyLogic userPropertyLogic;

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
		setSelectedUserProperty((String) o);
	}

	@Override
	public UIXTable getDataTable() {
		return getUserPropertiesTable();
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_USERPROPERTIES;
	}

	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getUserPropertiesTable();
		if (table != null && table.getSelectedRowKeys() != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	@Override
	protected void createDefaultFilter(String selectedElement) {

		UsableSearchFilter uidFilter = JPAFilterHelper.createStringUsableSearchFilter(1,
				KernelViewConstants.VIEW_USERPROPERTIES, KernelUser_.userLoginId, KernelUserProperty_.kernelUser, FilterConditionType.EQUALS,
				selectedElement);

		addFilter(uidFilter, true);

		setLogicalConnector(LogicalOperators.OR);
	}

	@Override
	public String getSelectedDefault() {
		return getSelectedUserProperty();
	}

	public List<KernelUserProperty> getUserProperties() {
		return userProperties;
	}

	public UIXTable getUserPropertiesTable() {
		return userPropertiesTable == null ? null : userPropertiesTable.getComponent();
	}

	public void setUserPropertiesTable(UIXTable userPropertiesTable) {
		this.userPropertiesTable = ComponentReference.newUIComponentReference(userPropertiesTable);
	}

	public String getSelectedUserProperty() {
		return (selectedUserProperty == null || selectedUserProperty.isEmpty()) ? DEFAULT_SELECTED
				: selectedUserProperty;
	}

	public void setSelectedUserProperty(String selectedUserProperty) {
		this.selectedUserProperty = selectedUserProperty;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	@Override
	public void reload() {
		reloadUserProperties();
	}

	@PostConstruct
	public void init() {
		setSortBy("propertyId");
	}

	@Override
	public boolean isDataExists() {
		return userProperties.size() > 0;
	}

	public void reloadUserProperties() {
		logger.info("reload UserProperties");
		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			userProperties.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				FilterCollection<UsableSearchFilter> userPropertyFilter = getFilterCollection();
				if (userPropertyFilter == null || userPropertyFilter.isEmpty()) {
					addDefaultFilter();

					userPropertyFilter = getFilterCollection();
					if (userPropertyFilter == null) {
						userPropertyFilter = new FilterCollection<UsableSearchFilter>(LogicalOperators.AND);
					}

					if (logger.isDebugEnabled()) {
						logger.debug("no filters found - use default filters: " + userPropertyFilter.toString());
					}
				} else {
					if (logger.isDebugEnabled()) {
						logger.debug("use predefined filters: " + userPropertyFilter.toString());
					}
				}
				JPASortingColumnInfo sortingColumnInfo = getSortingColumnInfoFromTable(getSortBy(), isAscending());
				if (sortingColumnInfo == null) {
					if ("propertyId".equals(getSortBy())) {
						JPAFilterColumnInfo jpaFilterColumnInfo = new JPAFilterColumnInfo(KernelUserProperty_.id, FilterType.NUMERIC);
						sortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, isAscending());
					}
				}
				RangeResponse<KernelUserProperty> rangeResult = userPropertyLogic.getUserPropertyList(userPropertyFilter, rangeParams, sortingColumnInfo);
				groups = rangeResult.getValues();
				logger.info("Number of paged user properties: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}
			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			userProperties = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found user properties: " + userProperties.size());
		} catch (PropertyLogicException e) {
			logger.warn("Reloading of user properties data has failed", e);
			// clear the old data
			userProperties.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		} catch (PersistenceException e) {
			logger.warn("Reloading of user properties data has failed", e);
			// clear the old data
			userProperties.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		jsfKernelBean.addPartialTarget(getDataTable());
		jsfKernelBean.addPartialTarget(getFilterGroup());
		jsfKernelBean.addPartialTarget(getMessageDisplay());
		jsfKernelBean.addPartialTarget(pagerBean.getPagerData());
	}
}
