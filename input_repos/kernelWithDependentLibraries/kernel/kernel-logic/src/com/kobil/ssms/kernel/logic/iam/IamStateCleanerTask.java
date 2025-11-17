package com.kobil.ssms.kernel.logic.iam;

import java.time.Duration;

import com.kobil.ssms.kernel.logic.task.IntervalSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

public class IamStateCleanerTask extends IntervalSsmsTask {

	public IamStateCleanerTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "IamStateCleanerTask", "");
	}

	@Override
	public void execute() {
		Duration age = Duration.ofSeconds(30);
		IamStateCleaner iamStateCleaner = CDIUtils.getReference(IamStateCleaner.class);
		iamStateCleaner.cleanExpiredNonces(age);
	}
}
