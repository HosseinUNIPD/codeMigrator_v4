package com.kobil.ssms.kernel.logic;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;

public class KernelModuleControlSvc extends KernelModuleControl {

	@Override
	public Map<String, List<String>> getSoapTracingRestrictions() {
		Map<String, List<String>> restictedMethodParams = new HashMap<>();
		restictedMethodParams.put("setProperty", Arrays.asList("property.binaryValue"));
		return restictedMethodParams;
	}

}
