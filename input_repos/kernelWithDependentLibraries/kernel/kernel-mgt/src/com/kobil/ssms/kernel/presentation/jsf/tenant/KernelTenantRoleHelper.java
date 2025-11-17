package com.kobil.ssms.kernel.presentation.jsf.tenant;

import java.io.Serializable;
import java.util.UUID;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Event;
import javax.enterprise.inject.Any;
import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.interfaces.asm.AsmInterface;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.TenantBaseModel;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantCertificateException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;

@ApplicationScoped
public class KernelTenantRoleHelper implements Serializable {

	private static final long serialVersionUID = -8830654971556122939L;
	
	private static final Logger logger = LogManager.getLogger(KernelTenantRoleHelper.class);

	@Inject
	private RolePermissionLogic rolePermissionLogic;
	
	@Inject
	private KernelTenantLogic kernelTenantLogic;
	
	@Inject
	private KernelConfigLogic kernelConfigLogic;
	
	@Inject
	private KernelCommunicationInterface kernelCommunication;
	
	@Inject
	@Any
	private Event<KernelX509Certificate> asmCaCreationEvent;

	public UUID addTenant(KernelTenantOperator kernelTenantOperator)
			throws KernelTenantException, CACreationLogicException, KernelTenantCertificateException,
			RolePermissionLogicException, TextResourceLogicException {
		String caPassPhrase = kernelConfigLogic.getSsmsCaPassPhrase();
		if (caPassPhrase != null) {
			kernelTenantOperator.getOperator().setCaKeyStorePassphrase(caPassPhrase);
		}
		TenantBaseModel tenantBaseModel = kernelTenantLogic.createTenantBase(kernelTenantOperator);

		rolePermissionLogic.triggerRolePermissionUpdate(tenantBaseModel.getRoles());

		// Fire an event for ASM-CA creation
		AsmInterface asm = kernelTenantLogic.getInterface();
		if (asm != null) {
			asm.getAsmCa(tenantBaseModel.getTenantId()).ifPresent(x -> asmCaCreationEvent.fire(x));
		}
		kernelCommunication.notifyChangedTenant(tenantBaseModel.getTenantId());
		return tenantBaseModel.getTenantId();
	}	
}