package com.kobil.ssms.kernel.logic.logic.iam;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import com.kobil.ssms.kernel.logic.logic.iam.settings.IamSettings;

@ApplicationScoped
public class IamObserver {

    @Inject
    private TokenVerifier tokenVerifier;

    @Inject
	private IamConfigHolder iamConfigHolder;

	/**
	 * Listen for changes in IamSettings and get changes effective within a running SSMS.
	 * 
	 * @param iamSettingsNew
	 */
	public void listenAsmSettings(@Observes IamSettings iamSettingsNew) {
		iamConfigHolder.init(iamSettingsNew);
		tokenVerifier.init(iamConfigHolder);
	}
}
