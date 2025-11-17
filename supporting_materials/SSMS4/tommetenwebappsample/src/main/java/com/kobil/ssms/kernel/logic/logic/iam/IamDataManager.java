package com.kobil.ssms.kernel.logic.logic.iam;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

/**We use this @ApplicationScoped bean, because no validated session is required.
 * @author joachim.frank
 *
 */
@ApplicationScoped
public class IamDataManager {
	private Map<String, OidcAuthInfo> iamStateMap = new ConcurrentHashMap<String, OidcAuthInfo>(1000);

    public OidcAuthInfo newState() {
        OidcAuthInfo authInfo = new OidcAuthInfo();
        iamStateMap.put(authInfo.getState().getValue(), authInfo);
        return authInfo;
    }

	public OidcAuthInfo removeFromNonceMap(String state) {
		return iamStateMap.remove(state);
	}

	public int getSizeNonceMap() {
		return iamStateMap.size();
	}

	public Set<Entry<String, OidcAuthInfo>> entries() {
		return iamStateMap.entrySet();
	}
}
