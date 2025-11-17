package com.kobil.ssms.kernel.presentation.jsf.common;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.exception.SearchFilterConversionException;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterItem;
import com.kobil.ssms.kernel.logic.filter.FilterRegistry;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.presentation.jsf.KernelNavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * This bean allows to execute a search. All the values are stored in the page
 * flow to avoid concurrency problems when the user has two open windows.
 * 
 * @author Marcus Lippert
 * @author Simon Kulessa
 */
@Named("advancedSearchBean")
@ConversationScoped
public class AdvancedSearchBean implements Serializable {
	private static final String PAGE_BASE_PAGE_SUFFIX = "Page_basePage";

	private static final long serialVersionUID = 1L;

	private static final String ADVANCEDSEARCH_DIALOG_FILTER_INPUTMISSING = "dialog.advancedsearch.filter.inputMissing";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_NUMBERWANTED = "dialog.advancedsearch.filter.numberWanted";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_HEXSTRINGWANTED = "dialog.advancedsearch.filter.hexStringWanted";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_UUIDSTRINGWANTED = "dialog.advancedsearch.filter.uuidStringWanted";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_DATEWANTED = "dialog.advancedsearch.filter.dateWanted";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_DATEWANTED_PATTERN = "dialog.advancedsearch.filter.dateWanted.pattern";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_DATE_TIME_WANTED = "dialog.advancedsearch.filter.dateTimeWanted";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_DATE_TIME_WANTED_PATTERN = "dialog.advancedsearch.filter.dateTimeWanted.pattern";
	private static final String ADVANCEDSEARCH_DIALOG_FILTER_FAILEDCONVERSION = "dialog.advancedsearch.filter.failedConversion";

	private static final Logger logger = Logger.getLogger(AdvancedSearchBean.class);



	private ViewConstants view;

	private ComponentReference<UIXTable> filterTable;

	private List<FilterRow> filterRows = new ArrayList<FilterRow>();

	private FilterRow currentFilter;

	private LogicalOperators logicalOperation;

	private List<FilterColumnInfo> possibleFilters;

	private List<SelectItem> possibleColumnNames = new ArrayList<SelectItem>();

	private Map<String, List<FilterItem>> renderedChoices = new HashMap<String, List<FilterItem>>();

	private List<SelectItem> filterConditionTypes;

	@Inject
	private transient LocaleBean localeBean;

	@Inject
	private transient JSFKernelBean jsfKenelBean;

	@PostConstruct
	public void init() {
		filterConditionTypes = new ArrayList<SelectItem>(FilterConditionType.usableFilters().length);

		for (FilterConditionType ft : FilterConditionType.usableFilters()) {
			filterConditionTypes.add(new SelectItem(ft, SSMSMessages.getMessage(ft.getKey(), localeBean.getLocale())));
		}
	}

	/**
	 * provides the possible selections for equals-only filter
	 * @return list of selected items
	 */
	public List<SelectItem> getEqualsFilter() {

		List<SelectItem> result = new ArrayList<SelectItem>();

		SelectItem current = new SelectItem();
		current.setLabel(SSMSMessages.getMessage(FilterConditionType.EQUALS.getKey(), localeBean.getLocale()));

		current.setValue(FilterConditionType.EQUALS);
		result.add(current);

		return result;
	}

	/**
	 * provides the possible selections for equals-only filter
	 * @return list of selected items
	 */
	public List<SelectItem> getEqualsAndNotEqualsFilter() {

		List<SelectItem> result = new ArrayList<SelectItem>();

		result.add(new SelectItem(FilterConditionType.EQUALS, SSMSMessages.getMessage(
				FilterConditionType.EQUALS.getKey(), localeBean.getLocale())));

		result.add(new SelectItem(FilterConditionType.NEQUALS, SSMSMessages.getMessage(
				FilterConditionType.NEQUALS.getKey(), localeBean.getLocale())));

		return result;
	}

	public List<SelectItem> getFilterTypes() {
		return filterConditionTypes;
	}

	/**
	 * Adds a filter to the filter list
	 * 
	 * @param e
	 */
	public void addFilter(final ActionEvent e) {

		// TODO: do it in another way
		int nextId = 0;
		for (FilterRow row : filterRows) {
			nextId = Math.max(nextId, row.getFilter().getId());
		}

		UsableSearchFilter filter = new UsableSearchFilter(view, nextId + 1, FilterConditionType.EQUALS,
				this.possibleFilters.get(0), "", "");
		filter.setLocale(FacesContext.getCurrentInstance().getViewRoot().getLocale());

		filterRows.add(filterRows.indexOf(getCurrentFilter()) + 1, new FilterRow(filter));

		jsfKenelBean.addPartialTarget(getFilterTable());
	}

	/**
	 * Removes a filter from the filter list
	 * 
	 * @param e
	 */
	public void removeFilter(ActionEvent e) {
		if (filterRows.size() > 1) { // only remove if anything is left
			filterRows.remove(filterRows.indexOf(getCurrentFilter()));

			jsfKenelBean.addPartialTarget(getFilterTable());
		}
	}

	/**
	 * Indicates whether the button to remove a filter is disabled.
	 * 
	 * @return <code>true</code> if the remove button should be disabled,
	 *         <code>false</code> otherwise.
	 */
	public boolean isRemoveDisabled() {
		return filterRows.size() <= 1;
	}

	public boolean isFailed() {
		// TODO: filter-stuff: review
		FacesContext context = jsfKenelBean.getFacesContext();

		Iterator<FacesMessage> msgIter = context.getMessages();
		return msgIter.hasNext();
	}

	/**
	 * Cancels the advanced search
	 * 
	 * @return <code>null</code>
	 */
	public String cancel() {
		jsfKenelBean.getRequestContext().returnFromDialog(null, null);
		
		// To reset the page when advanced search is used.
		resetAdvancedSearchPageToBasePage();
		
		return null;
	}

	private void addErrorMessage(Severity serverity, String messageKey, Object... data) {
		jsfKenelBean.addFacesMessage(serverity, SSMSMessages.class, messageKey, data);
	}

	/**
	 * Searches the entries which correspond to the given filter list.
	 * 
	 * @return <code>null</code>
	 */
	public String search() {

		boolean failed = false;
		for (int count = 1; count <= filterRows.size(); count++) {
			UsableSearchFilter filter = filterRows.get(count - 1).getFilter();

			if (filter.getValue() == null || filter.getValue().isEmpty()) {

				addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_INPUTMISSING,
						Integer.valueOf(count));
				failed = true;

			} else {
				try {
					// set locale before conversion
					filter.setLocale(localeBean.getLocale());
					if (!filter.validate()) {

						switch (filter.getFilterType()) {
						case FilterType.NUMERIC:

							addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_NUMBERWANTED,
									Integer.valueOf(count));

							failed = true;
							break;

						case FilterType.HEXSTRING:

							addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_HEXSTRINGWANTED,
									Integer.valueOf(count));

							failed = true;
							break;
							
						case FilterType.DATE:
							String datePattern = null;
							DateFormat df = UsableSearchFilter.getDateFormatter(localeBean.getLocale());

							if (df instanceof SimpleDateFormat) {
								datePattern = ((SimpleDateFormat) df).toPattern();

								addErrorMessage(FacesMessage.SEVERITY_WARN,
										ADVANCEDSEARCH_DIALOG_FILTER_DATEWANTED_PATTERN, Integer.valueOf(count),
										datePattern);

							} else {
								datePattern = df.format(new Date());

								addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_DATEWANTED,
										Integer.valueOf(count), datePattern);
							}

							failed = true;
							break;
							
						case FilterType.DATE_TIME:
							String dateTimePattern = null;
							DateFormat dateFormat = UsableSearchFilter.getDateTimeFormatter(localeBean.getLocale());

							if (dateFormat instanceof SimpleDateFormat) {
								dateTimePattern = ((SimpleDateFormat) dateFormat).toPattern();

								addErrorMessage(FacesMessage.SEVERITY_WARN,
										ADVANCEDSEARCH_DIALOG_FILTER_DATE_TIME_WANTED_PATTERN, Integer.valueOf(count),
										dateTimePattern);

							} else {
								dateTimePattern = dateFormat.format(new Date());

								addErrorMessage(FacesMessage.SEVERITY_WARN,
										ADVANCEDSEARCH_DIALOG_FILTER_DATE_TIME_WANTED, Integer.valueOf(count),
										dateTimePattern);
							}

							failed = true;
							break;
							
						case FilterType.UUID:

							addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_UUIDSTRINGWANTED,
									Integer.valueOf(count));

							failed = true;
							break;
						}

					} else {
						// TODO: filter stuff:
						// For filter choices we'd need to set the label as well.
						// This is not supported at the moment
						filter.convert();

					}

				} catch (SearchFilterConversionException e) {
					failed = true;
					logger.warn("search filter value conversion failed ", e);

					addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_FAILEDCONVERSION,
							Integer.valueOf(count));

				} catch (RuntimeException e) {
					failed = true;
					logger.warn("search filter value conversion failed ", e);

					addErrorMessage(FacesMessage.SEVERITY_WARN, ADVANCEDSEARCH_DIALOG_FILTER_FAILEDCONVERSION,
							Integer.valueOf(count));
				}
			}
		}

		if (failed) {
			return null;
		}

		List<InternalSearchFilter> convertedFilters = new ArrayList<InternalSearchFilter>();
		for (FilterRow cur : filterRows) {
			convertedFilters.add(cur.getFilter());
		}
		FilterCollection<InternalSearchFilter> coll = new FilterCollection<InternalSearchFilter>(logicalOperation);
		coll.setFilters(convertedFilters);

		jsfKenelBean.getRequestContext().returnFromDialog(coll, null);
		
		// To reset the page when advanced search is used.
		resetAdvancedSearchPageToBasePage();

		return null;
	}

	/**
	 * Returns the column names for this advanced search
	 * 
	 * @return the column names
	 */
	public List<SelectItem> getColumnNames() {
		return possibleColumnNames;
	}

	/**
	 * @param connector
	 *            the connector type to set
	 */
	public void setLogicalOperation(LogicalOperators operation) {
		this.logicalOperation = operation;
	}

	/**
	 * @return the type
	 */
	public LogicalOperators getLogicalOperation() {
		return logicalOperation;
	}

	/**
	 * marks the currently selected filter
	 */
	public void setCurrentFilter(FilterRow currentFilter) {
		this.currentFilter = currentFilter;
	}

	/**
	 * 
	 * @return the currently selected filter
	 */
	public FilterRow getCurrentFilter() {
		return currentFilter;
	}

	/**
	 * @return the view constant
	 */
	public ViewConstants getView() {
		return view;
	}

	/**
	 * Sets the view constant for this dialog. Currently, this needs to be done
	 * as we can't get rid of the registry...
	 */
	public void setView(ViewConstants view) {
		this.view = view;
		this.possibleFilters = FilterRegistry.getInstance().getFiltersForView(view);
		setViewPage();
	}
	
	
	/**
	 * Set the page view as advancedSearch in session map, this will be used inside each module to overwrite the default page view in case of advancedSearch dialog. 
	 * Because the default page view as an ex. may calling get all devices from DB.    
	 */
	public void setViewPage() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		String moduleID = (String) sessionMap.get("selectedModule");
		// To store the base page (which is a previous page of advanced search dialog page)
		if (KernelNavigationBean.Pages.advancedSearch.equals(sessionMap.get(moduleID + "Page")) == false){
			sessionMap.put(moduleID + PAGE_BASE_PAGE_SUFFIX, sessionMap.get(moduleID + "Page"));
		}
		sessionMap.put(moduleID + "Page", KernelNavigationBean.Pages.advancedSearch);
	}
	
	/**
	 * To reset the page when advanced search is used. i.e: before click on advancedSearch link the base page is ex.asmUsers, 
	 * so reset it back to page param in session map.
	 * This method is very important to refresh the entity bean according to the applied filter using search.
	 */
	public void resetAdvancedSearchPageToBasePage() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		String moduleID = (String) sessionMap.get("selectedModule");
		if (null != moduleID && null != sessionMap.get(moduleID + "Page") && null != sessionMap.get(moduleID + PAGE_BASE_PAGE_SUFFIX)){
			sessionMap.put(moduleID + "Page", sessionMap.get(moduleID + PAGE_BASE_PAGE_SUFFIX));
			sessionMap.remove(moduleID + PAGE_BASE_PAGE_SUFFIX);
		}
	}

	/**
	 * @param filters
	 *            the filters to set
	 */
	public void setFilters(List<UsableSearchFilter> filters) {
		filterRows.clear();
		if (filters != null && !filters.isEmpty()) {
			for (UsableSearchFilter filter : filters) {
				filterRows.add(new FilterRow(filter));
			}
		} else {
			filterRows.add(new FilterRow(new UsableSearchFilter(view, 0, FilterConditionType.EQUALS,
					this.possibleFilters.get(0), "", "")));
		}
	}

	/**
	 * Adds a choice for a filterColumInfo. This method can be used for text- and
	 * nummeric-valued choices. If a choice was set, the respective filter will be
	 * rendered as <code>tr:selectOneChoice</code> instead of <code>tr:inputText</code>
	 * 
	 * @param filterInfo describes the filter that shall be rendered as choice
	 * @param choices the choices 
	 */
	public void addRenderAsChoice(FilterColumnInfo filterInfo, List<FilterItem> choices) {

		assert filterInfo != null : "filterId must not be null";
		assert choices != null : "choices must not be null";

		String filterColumnInfoId = filterInfo.getId();
		if (renderedChoices.containsKey(filterColumnInfoId)) {
			throw new RuntimeException("FilterID '" + filterColumnInfoId + "' already registered");
		}

		renderedChoices.put(filterColumnInfoId, choices);
	}

	/**
	 * This method must be called from the calling search filter before the
	 * filter is opened, usually inside the launch listener. The method is used
	 * to initialize all required fields.
	 * 
	 * @param possibleFilters install possible filters
	 * @param messageClass to access resource bundles from
	 */
	public void installFilterBean(List<FilterColumnInfo> possibleFilters, Class<?> messageClass) {

		for (FilterColumnInfo filterColumnInfo : possibleFilters) {
			possibleColumnNames.add(new SelectItem(filterColumnInfo.getId(), SSMSMessages.getMessage(
					messageClass.getName(), filterColumnInfo.getId(), localeBean.getLocale())));
		}
	}

	/**
	 * @param filterRows set of filters to be set
	 */
	public void setFilterRows(List<FilterRow> filterRows) {
		this.filterRows = filterRows;
	}

	/**
	 * @return the list of filter rows to the JSP
	 */
	public List<FilterRow> getFilterRows() {
		return filterRows;
	}

	//
	// Access to UIX components
	//
	/**
	 * @param filterTable
	 *            the filterTable to set
	 */
	public void setFilterTable(UIXTable filterTable) {
		this.filterTable = ComponentReference.newUIComponentReference(filterTable);
	}

	/**
	 * @return the filterTable
	 */
	public UIXTable getFilterTable() {
		return filterTable == null ? null : filterTable.getComponent();
	}

	/**
	 * Wrapper class for a filter which by itself can determine its current row
	 * in the dialog. Moreover, it caches the rendering type and recalculates it
	 * only on respective value change.
	 * 
	 * @author Marcus Lippert
	 */
	public class FilterRow implements Serializable {

		private static final long serialVersionUID = -8400147902321712992L;

		private UsableSearchFilter filter;
		private RenderingStyle renderingStyle;

		private List<SelectItem> choices = new ArrayList<SelectItem>();
		
		/**
		 * Wrapper-constructor...
		 * @param filter
		 */
		public FilterRow(UsableSearchFilter filter) {
			this.filter = filter;
			calculateRenderingStyle(filter.getFilterColumnInfo());
			calculateChoices(filter.getFilterColumnInfo());
		}

		/**
		 * 
		 * @return the embedded filter
		 */
		public UsableSearchFilter getFilter() {
			return filter;
		}

		/**
		 * @return the row id of this filter (basically by look up in the collection)
		 */
		public int getRow() {
			// could be better;)
			for (int i = 0; i < filterRows.size(); i++) {
				if (filter == filterRows.get(i).filter) {
					return i;
				}
			}
			return -1;
		}

		/**
		 * @return the choices for filters that shall be rendered as choices
		 */
		public List<SelectItem> getChoices() {
			return choices;
		}

		/**
		 * provides information to the JSP / faclets, how to render the input.
		 * (I.e. choice, string, int, ...) This should later on be included in a
		 * model that really fits the filter...
		 * 
		 * @return {@link RenderingStyle}
		 */
		public RenderingStyle getRenderedAs() {
			return renderingStyle;
		}

		/**
		 * clears the value of a filter if the FilterColumnId is changed.
		 * Triggers the calculation of the renderingStyle for the changed
		 * filter.
		 * 
		 * Please note that the filter is relocated to act after the
		 * UPDATE_MODEL_VALUE phase of JSF
		 * 
		 * @param event
		 */
		public void columnChanged(ValueChangeEvent event) {

			if (event.getPhaseId() == PhaseId.UPDATE_MODEL_VALUES) {

				filter.reset();
				filter.setCondition(FilterConditionType.EQUALS);

				FilterColumnInfo fi = FilterRegistry.getInstance().getFiltersForID(view, (String) event.getNewValue());
				if (fi != null) {
					calculateRenderingStyle(fi);
					calculateChoices(fi);
				}
				jsfKenelBean.addPartialTarget(getFilterTable());

			} else {
				event.setPhaseId(PhaseId.UPDATE_MODEL_VALUES);
				event.queue();
			}
		}

		private final void calculateChoices(FilterColumnInfo info) {

			this.choices.clear();
			String filterColumnInfoId = filter.getFilterColumnInfo().getId();

			if (!renderedChoices.containsKey(filterColumnInfoId)) {
				return;
			}

			List<FilterItem> items = renderedChoices.get(filterColumnInfoId);
			for (FilterItem item : items) {
				choices.add(new SelectItem(item, item.getLabel()));
			}
		}

		/**
		 * sets information on how this filter shall be rendered
		 */
		private final void calculateRenderingStyle(FilterColumnInfo info) {
			switch (info.getFilterType()) {
			case FilterType.ENUM:
				if (renderedChoices.containsKey(info.getId())) {
					setDefaultChoiceIfRequires();
					renderingStyle = RenderingStyle.INPUT_STRING_CHOICE;
				} else {
					throw new RuntimeException("Enum filter type only supports choices");
				}
				break;
			case FilterType.STRING:
				if (renderedChoices.containsKey(info.getId())) {
					setDefaultChoiceIfRequires();
					renderingStyle = RenderingStyle.INPUT_STRING_CHOICE;
				} else {
					renderingStyle = RenderingStyle.INPUT_STRING_TEXTFIELD;
				}
				break;
			case FilterType.NUMERIC:
				if (renderedChoices.containsKey(info.getId())) {
					setDefaultChoiceIfRequires();
					renderingStyle = RenderingStyle.INPUT_INT_CHOICE;

					List<FilterItem> values = renderedChoices.get(info.getId());
					if (values != null) {
						for (FilterItem item : values) {
							try {
								NumberFormat.getInstance().parse(item.getLabel());
							} catch (ParseException e) {
								// not numeric value, we change the rendering style
								renderingStyle = RenderingStyle.INPUT_STRING_CHOICE;
								break;
							}
						}
					}

				} else {
					renderingStyle = RenderingStyle.INPUT_INT_TEXTFIELD;
				}
				break;
			case FilterType.HEXSTRING:
				renderingStyle = RenderingStyle.INPUT_HEXSTRING_TEXTFIELD;
				break;
			case FilterType.BOOLEAN:
				renderingStyle = RenderingStyle.BOOLEAN;
				break;
			case FilterType.PRESENT:
				renderingStyle = RenderingStyle.PRESENT;
				break;
			case FilterType.DATE:
				renderingStyle = RenderingStyle.DATE;
				break;
			case FilterType.DATE_TIME:
				renderingStyle = RenderingStyle.DATE_TIME;
				break;
			case FilterType.UUID:
				renderingStyle = RenderingStyle.INPUT_HEXSTRING_TEXTFIELD;
				break;
			default:
				renderingStyle = RenderingStyle.INPUT_STRING_TEXTFIELD;
			}
		}

		/**
		 * sets the first available choice as default, if the filter's value is <code>null</code> or
		 * not in the range of the choice  
		 */
		private final void setDefaultChoiceIfRequires() {
			String id = filter.getFilterColumnInfo().getId();

			List<FilterItem> choices = renderedChoices.get(id);
			if (!choices.isEmpty()) {
				String value = filter.getValue();

				if (value == null) {
					filter.setItem(choices.get(0));
					return;
				}

				for (FilterItem item : choices) {
					if (item.getValue().equals(value)) {
						filter.setItem(item);
						return;
					}
				}

				filter.setItem(choices.get(0));
				return;
			}
		}
	}
}
