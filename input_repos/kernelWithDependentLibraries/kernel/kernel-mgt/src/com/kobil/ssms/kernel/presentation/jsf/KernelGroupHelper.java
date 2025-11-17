package com.kobil.ssms.kernel.presentation.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterItem;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;

/**
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class KernelGroupHelper {

	@Inject
	private KernelGroupLogic kernelGroupLogic;
	
	public List<FilterItem> getGroupsDropdownData() throws LogicLayerException {
		List<FilterItem> groupCollection = new ArrayList<FilterItem>();
		
		FilterCollection<UsableSearchFilter> groupFilters = new FilterCollection<UsableSearchFilter>(
				LogicalOperators.AND);

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);

		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, Constants.JPA_SEARCH_STR));

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, groupFilters);

		List<KernelGroup> groups = kernelGroupLogic.getGroupList(cFilters, true);
		for (KernelGroup group : groups) {
			String label = group.getGroupName();
			String value = JPAFilterFactory.escapeWildcardChars(label);
			groupCollection.add(new FilterItem(value, label));
		}
		
		return groupCollection;
	}
}
