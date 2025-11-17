package com.kobil.ssms.kernel.logic.logic.interfaces.asm;

import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestException;

import java.net.URL;
import java.util.Optional;
import java.util.UUID;

public interface AsmInterface {

	enum Modules {
		ASM
	}

	Modules getModuleID();

	void generateAndImportAsmCAfromMaster(char[] passPhrase) throws CACreationLogicException;

	void storeUserLockReasonsToDbTextResources() throws TextResourceLogicException;

	byte[] generateAppConfigurationBundle(URL webPortalSecureUrlEncoded, URL secureAsmUrlEncoded,
			byte[] trustStoreBytes, char[] caPassPhrase) throws EventRequestException;

	Optional<KernelX509Certificate> getAsmCa(UUID tenantId);
	
	void triggerDeleteDeviceEventToPoll(int deviceId);

}
