package com.kobil.ssms.kernel.presentation.jsf.tasks;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.task.SsmsCallableTask;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * 
 * This task delivers a {@link List} of {@link KernelGroup}, matching to the prefix of groupName.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class FindMatchingGroupNamesTask extends SsmsCallableTask {

	private static final Logger LOGGER = LogManager.getLogger(FindMatchingGroupNamesTask.class);

	private static final String GROUP_NAME = "Find Matching Group Names Task";

	private String groupNameInput;

	public FindMatchingGroupNamesTask(UUID ksTenantId, KernelRole kernelRole, String commonName, String groupNameInput) {
		super(ksTenantId,GROUP_NAME, "", kernelRole, commonName);
		this.groupNameInput = groupNameInput;
	}

	@Override
	public Object runTask() {
		try {
			FilterCollection<UsableSearchFilter> groupFilters = new FilterCollection<UsableSearchFilter>(
					LogicalOperators.AND);

			FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);

			internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
					FilterConditionType.EQUALS, groupNameInput + Constants.DEFAULT_SELECTED));

			CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, groupFilters);

			KernelGroupLogic kernelGroupLogic = CDIUtils.getReference(KernelGroupLogic.class);
			
			JPASortingColumnInfo sortingInfo = new JPASortingColumnInfo( new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING), true);
			return kernelGroupLogic.getGroupList(cFilters, false, null, sortingInfo).getValues();
		} catch (Throwable t) {
			LOGGER.info("Run of FindMatchingGroupNamesTask was terminated with exception.", t);
			return Collections.emptyList();
		}
	}
}