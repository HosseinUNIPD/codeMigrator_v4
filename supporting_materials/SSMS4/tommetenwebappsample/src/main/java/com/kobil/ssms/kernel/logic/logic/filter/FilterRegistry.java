package com.kobil.ssms.kernel.logic.logic.filter;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.presentation.jsf.ViewConstants;
import com.kobil.utils.ValidationUtils;

/**
 * This singleton class contains the registered filters for a specific view.
 * 
 * The filters will be registered and unregistered through the ModuleRegistry
 * (installing / uninstalling modules).
 * 
 * Currently all modules will be registered when the application starts.
 * Uninstalling is currently not used.
 * 
 * @author Simon Kulessa
 * 
 */
public class FilterRegistry {

	private static final Logger logger = LogManager.getLogger(FilterRegistry.class);

	/** Singleton */
	private static FilterRegistry instance = new FilterRegistry();

	/**
	 * Returns an instance of the filter registry.
	 * 
	 * @return filter registry
	 */
	public static FilterRegistry getInstance() {
		return instance;
	}

	/**
	 * This map contains the view identifier and a list of the applicable
	 * filters.
	 */
	private Map<ViewConstants, List<FilterColumnInfo>> filterPerView = new HashMap<>();

	/**
	 * This map contains a mapping of the unique filter id (view name + "$" +
	 * (position in list + 1)) for each registered filter.
	 */
	private Map<String, FilterColumnInfo> filterMapping = new HashMap<>();

	private FilterRegistry() {
	}

	/**
	 * Registers the views of the module and their filters.
	 * 
	 * @param view
	 *            reference to the module interface(ui)
	 */
	public void register(ViewConstants view, List<FilterColumnInfo> filterColumnInfos) {

		ValidationUtils.validateNotNull(filterColumnInfos, "filterColumnInfos must not be null");
		ValidationUtils.validateNotNull(view, "view must not be null");

		synchronized (filterPerView) {

			if (!this.filterPerView.containsKey(view)) {
				for (FilterColumnInfo info : filterColumnInfos) {
					logger.trace("registering filter with " + view.name() + ":" + info.getId());

					String filterID = determineFilterID(view, info.getId());

					if (!filterMapping.containsKey(filterID)) {
						filterMapping.put(filterID, info);
					} else {
						logger.warn("There already is a filter with the name '" + filterID + "' for view '" + view.name() + "'");
						assert false : "There already is a filter with the name '" + filterID + "' for view '" + view.name() + "'";
					}
				}
				filterPerView.put(view, filterColumnInfos);
			} else {
				logger.warn("The filters for view '" + view.name() + "' were already registered");
			}
		}
	}

	/**
	 * Unregisters the views of the module and their filters.
	 * 
	 * @param view
	 *            reference to the module interface(ui)
	 */
	void unregister(ViewConstants view) {
		ValidationUtils.validateNotNull(view, "view must not be null");

		synchronized (filterPerView) {
			if (this.filterPerView.containsKey(view)) {
				List<FilterColumnInfo> infos = this.filterPerView.remove(view);

				for (FilterColumnInfo info : infos) {
					logger.trace("unregistering filter " + view.name() + ":"
							+ info.getId());
					this.filterMapping.remove(determineFilterID(view, info.getId()));
				}
			} else {
				logger.warn("The filters for view " + view.name() + " were not registered");
			}
		}
	}

	/**
	 * Returns the unique filter id.
	 * 
	 * @param view
	 *            view identifier
	 * @param id
	 *            position of the filter in the list
	 * 
	 * @return unique id
	 */
	private static String determineFilterID(final ViewConstants view, final String id) {
		assert view != null;
		return view.getKey() + "$" + id;
	}

	/**
	 * Returns a list of filters for the specified view or null if no such view
	 * is registered.
	 * 
	 * @param view
	 *            view id
	 * @return list of applicable filters
	 */
	@SuppressWarnings("unchecked")
	public List<FilterColumnInfo> getFiltersForView(final ViewConstants view) {

		ValidationUtils.validateNotNull(view, "view must not be null");
		
		List<FilterColumnInfo> list = this.filterPerView.get(view);
		
		if (list != null) {
			return list;
		}
		
		return Collections.EMPTY_LIST;
	}

	/**
	 * Returns whether the view is registered or not.
	 * 
	 * @param view
	 *            view id
	 * @return TRUE | FALSE
	 */
	/*
	 * commented out because code has 0 references on it 
	public boolean hasFiltersForView(final ViewConstants view) {
		
		ValidationUtils.validateNotNull(view, "view must not be null");

		synchronized (filterPerView) {
			return this.filterPerView.containsKey(view);
		}
	}
	*/

	/**
	 * Returns the specified filter or null if no such filter is registered.
	 * 
	 * @param view
	 *            view id
	 * @param filterID
	 *            filter id
	 * 
	 * @return filter information
	 */
	public FilterColumnInfo getFiltersForID(final ViewConstants view, final String filterID) {
		
		ValidationUtils.validateNotNull(view, "view must not be null");
		ValidationUtils.validateNonEmptyString(filterID, "filterID must not be null or empty");
		
		return this.filterMapping.get(determineFilterID(view, filterID));
	}

}
