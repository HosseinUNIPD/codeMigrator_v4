package com.kobil.ssms.kernel.presentation.b2b;

import java.util.List;

import javax.jws.HandlerChain;
import javax.jws.WebService;

import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.KernelServicesWSFault;

public interface IKernelServicesWs {
	
	List<SsmsNode> getNodes() throws KernelServicesWSFault;
}
