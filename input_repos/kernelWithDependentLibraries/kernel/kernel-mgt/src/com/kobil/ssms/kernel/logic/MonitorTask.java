package com.kobil.ssms.kernel.logic;

import com.kobil.ssms.kernel.logic.task.IntervalSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

public class MonitorTask extends IntervalSsmsTask {

	public MonitorTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "Monitor Task");
	}

	@Override
	public void execute() {
		MonitorLogic monitorLogic = CDIUtils.getReference(MonitorLogic.class);
		monitorLogic.getherDataAndDeleteHistory();
	}
}
