package com.kobil.ssms.kernel.logic.eventrequest;

import java.net.URL;
import java.util.Optional;
import java.util.UUID;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.interfaces.asm.AsmInterface;

public class FakeAsmInterface implements AsmInterface {

	@Override
	public Modules getModuleID() {
		return AsmInterface.Modules.ASM;
	}

	@Override
	public void generateAndImportAsmCAfromMaster(char[] passPhrase) throws CACreationLogicException {
		// TODO Auto-generated method stub
	}

	@Override
	public void storeUserLockReasonsToDbTextResources() throws TextResourceLogicException {
		// TODO Auto-generated method stub
	}

	@Override
	public byte[] generateAppConfigurationBundle(URL webPortalSecureUrlEncoded, URL secureAsmUrlEncoded,
			byte[] trustStoreBytes, char[] caPassPhrase) throws EventRequestException {
		byte[] bundle = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 0 };
		return bundle;
	}

	@Override
	public Optional<KernelX509Certificate> getAsmCa(UUID tenantId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void triggerDeleteDeviceEventToPoll(int deviceId) {
		// TODO Auto-generated method stub
		
	}

}
