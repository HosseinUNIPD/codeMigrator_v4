package com.kobil.ssms.kernel.logic.logic.iam;

import java.time.Duration;
import java.time.Instant;
import java.util.Map.Entry;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.TracingUtils;

/** Delete stored IAM-data, which are expired.
 * 
 * @author Joachim Frank
 */
@ApplicationScoped
public class IamStateCleaner {
	private static final Logger logger = LogManager.getLogger(IamStateCleaner.class);

	@Inject
	IamDataManager iamDataManager;

	@Inject
	TraceManager traceManager;

	/**
	 * cleanup stored state that is older than {@code validity}
	 * 
	 * @param validity age of to-be-cleaned state.
	 */
	public void cleanExpiredNonces(Duration validity) {
		logger.debug(() -> "Remove timed-out entries (older than " + validity.toMillis() + " millis). Size before cleanup: "
				+ iamDataManager.entries().size());

		Instant now = Instant.now();
		int countRemoved = 0;
		for (Entry<String, OidcAuthInfo> entry : iamDataManager.entries()) {
			if (Duration.between(entry.getValue().getTimeStamp(), now).compareTo(validity) > 0) {
				boolean removed = iamDataManager.removeFromNonceMap(entry.getKey()) != null;
				if (removed) {
					countRemoved++;
					logger.info("OidcAuthInfo removed for key=" + entry.getKey());
				} else {
					String detailsMsg = "OidcAuthInfo could not be removed for key=" + entry.getKey();
					logger.info(detailsMsg);
					traceManager.putAttribute(Constants.TRACING_EXECUTING_DETAILS,
							TracingUtils.getStringAttributeValue(detailsMsg));
				}
			}
		}
		String infoMsg = "IamStateCleanerTask finished executing: duration="
				+ Duration.between(now, Instant.now()).toMillis() + "ms; removed entries=" + countRemoved;
		traceManager.putAttribute(Constants.TRACING_INFO_ATTR, TracingUtils.getStringAttributeValue(infoMsg));
		logger.info(infoMsg);
	}
}
