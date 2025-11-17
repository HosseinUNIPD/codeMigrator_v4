package com.kobil.ssms.kernel.logic.interfaces.asm;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;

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
