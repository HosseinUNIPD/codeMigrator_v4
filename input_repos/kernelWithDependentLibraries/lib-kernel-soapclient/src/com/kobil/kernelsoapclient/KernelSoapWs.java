package com.kobil.kernelsoapclient;

import com.kobil.ssms.kernel.webservices.kernelmanagementws.jaxws.KernelManagementWs;
import com.kobil.ssms.kernel.webservices.kernelmanagementws.jaxws.KernelManagementWs_Service;
import com.kobil.ssms.kernel.webservices.kernelservicesws.jaxws.KernelServicesWs;
import com.kobil.ssms.kernel.webservices.kernelservicesws.jaxws.KernelServicesWs_Service;
import com.kobil.utils.soap.SoapWS;

/**
 * Soap Ws class for KERNEL.
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
public class KernelSoapWs extends SoapWS<KernelServicesWs, KernelManagementWs> {

	public KernelSoapWs() {
		super("kernel", KernelServicesWs.class, KernelManagementWs.class, KernelServicesWs_Service.class,
				KernelManagementWs_Service.class);
	}

}
