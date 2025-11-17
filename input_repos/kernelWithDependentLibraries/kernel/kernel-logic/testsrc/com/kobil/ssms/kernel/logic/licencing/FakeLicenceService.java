package com.kobil.ssms.kernel.logic.licencing;

public class FakeLicenceService extends LicenceService {
	public boolean checkExpired(String moduleId) {
		return true;
	}
}
