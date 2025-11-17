package com.kobil.ssms.kernel.presentation.jsf.tasks;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.task.SsmsCallableTask;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * 
 * This task delivers a {@link List} of {@link KernelUser}, matching to the prefix of userLoginId.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class FindMatchingUserNamesTask extends SsmsCallableTask {

	private static final Logger LOGGER = LogManager.getLogger(FindMatchingUserNamesTask.class);

	private static final String GROUP_NAME = "KERNEL - Find Matching User Names Task";

	private String userNameInput;

	public FindMatchingUserNamesTask(UUID ksTenantId, KernelRole kernelRole, String commonName, String userNameInput) {
		super(ksTenantId,GROUP_NAME, "", kernelRole, commonName);
		this.userNameInput = userNameInput;
	}

	@Override
	public Object runTask() {
		try {
			FilterCollection<UsableSearchFilter> userFilters = new FilterCollection<UsableSearchFilter>(
					LogicalOperators.AND);

			FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);

			internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelUser_.userLoginId,
					FilterConditionType.EQUALS, userNameInput + Constants.DEFAULT_SELECTED));

			CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);

			UserManager userManager = CDIUtils.getReference(UserManager.class);

			return userManager.getUserList(cFilters);
		} catch (Throwable t) {
			LOGGER.info("Run of KERNEL - FindMatchingUserNamesTask was terminated with exception.", t);
			return Collections.emptyList();
		}
	}
}