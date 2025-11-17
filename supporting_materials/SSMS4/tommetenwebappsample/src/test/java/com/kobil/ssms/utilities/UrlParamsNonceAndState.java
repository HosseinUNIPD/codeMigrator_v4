package com.kobil.ssms.utilities;

import static org.junit.Assert.assertEquals;

import java.util.Map.Entry;

import com.kobil.ssms.kernel.logic.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.logic.iam.OidcAuthInfo;

public class UrlParamsNonceAndState {
	private String nonceParam = null;
	private String stateParam = null;

	public UrlParamsNonceAndState(IamDataManager iamDataManager) {
		assertEquals("Wrong size iamDataManager", 1, iamDataManager.getSizeNonceMap());

		for (Entry<String, OidcAuthInfo> entry : iamDataManager.entries()) {
			stateParam = "&state=" + entry.getKey();
			OidcAuthInfo oidcAuthInfo = entry.getValue();
			nonceParam = "&nonce=" + oidcAuthInfo.getNonce();
		}
	}

	public String getNonceParam() {
		return nonceParam;
	}

	public String getStateParam() {
		return stateParam;
	}
}
