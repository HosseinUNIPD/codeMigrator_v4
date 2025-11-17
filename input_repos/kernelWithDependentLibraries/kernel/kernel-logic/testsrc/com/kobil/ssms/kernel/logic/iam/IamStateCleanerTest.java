package com.kobil.ssms.kernel.logic.iam;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.tracing.SsmsTraceManager;
import com.kobil.utils.ReflectionUtils;

public class IamStateCleanerTest {

	private static final Duration validity = Duration.ofSeconds(6);

	@Test
	public void cleanExpiredNonces_MapIsEmpty() {
		IamStateCleaner iamStateCleaner = new IamStateCleaner();
		iamStateCleaner.traceManager = new SsmsTraceManager();
		iamStateCleaner.iamDataManager = new IamDataManager();

		Map<String, OidcAuthInfo> iamStateMap = ReflectionUtils.getPrivateField(iamStateCleaner.iamDataManager, "iamStateMap");
		assertEquals("wrong size before", 0, iamStateMap.size());

		// Cleaner must remove the oldest item, because it is expired.
		iamStateCleaner.cleanExpiredNonces(validity);
		assertEquals("wrong size before", 0, iamStateMap.size());
	}

	@Test
	public void cleanExpiredNonces() {
		IamStateCleaner iamStateCleaner = new IamStateCleaner();
		iamStateCleaner.traceManager = new SsmsTraceManager();
		iamStateCleaner.iamDataManager = new IamDataManager();

		String nonceNow = "nonceNow";
		String noncePast10 = "noncePast10";
		String noncePast2 = "noncePast2";

		// Fill map with 3 items.
		OidcAuthInfo authInfoNow = iamStateCleaner.iamDataManager.newState();
		authInfoNow.setNonce(nonceNow);
		OidcAuthInfo authInfoPast10 = iamStateCleaner.iamDataManager.newState();
		authInfoPast10.setNonce(noncePast10);
		OidcAuthInfo authInfoPast2 = iamStateCleaner.iamDataManager.newState();
		authInfoPast2.setNonce(noncePast2);

		Map<String, OidcAuthInfo> iamStateMap = ReflectionUtils.getPrivateField(iamStateCleaner.iamDataManager, "iamStateMap");
		assertEquals("wrong size before", 3, iamStateMap.size());

		// Set timestamp to 2 seconds in the past.
		Instant twoSecondsInPast = authInfoPast2.getTimeStamp().minusMillis(2000);
		ReflectionUtils.setPrivateField(authInfoPast2, "timeStamp", twoSecondsInPast);

		// Set timestamp to 10 seconds in the past.
		Instant tenSecondsInPast = authInfoPast10.getTimeStamp().minusMillis(10000);
		ReflectionUtils.setPrivateField(authInfoPast10, "timeStamp", tenSecondsInPast);

		// Cleaner must remove the oldest item, because it is expired.
		iamStateCleaner.cleanExpiredNonces(validity);
		assertEquals("wrong size before", 2, iamStateMap.size());
		assertNotNull("keyNow must still exist", iamStateMap.get(authInfoNow.getState().getValue()));
		assertNotNull("keyPast2 must still exist", iamStateMap.get(authInfoPast2.getState().getValue()));
		assertNull("keyPast10 must no more exist", iamStateMap.get(authInfoPast10.getState().getValue()));
	}
}
