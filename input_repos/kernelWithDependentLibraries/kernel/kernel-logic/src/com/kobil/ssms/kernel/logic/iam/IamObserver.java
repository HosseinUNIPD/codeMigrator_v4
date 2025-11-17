package com.kobil.ssms.kernel.logic.iam;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;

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
