package com.kobil.ssms.kernel.logic.logic.jpa;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import io.opencensus.common.Scope;
import io.opencensus.trace.Status;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Transaction;
import org.hibernate.resource.transaction.spi.TransactionStatus;

import jakarta.transaction.Synchronization;

public class TraceSynchronization implements Synchronization {
	
	private final Scope scope;
	private final TraceManager traceManager;
	private final Transaction tx;
	private final Logger logger;

	public TraceSynchronization(TraceManager traceManager, Scope scope, Transaction tx, Logger logger) {
		this.traceManager = traceManager;
		this.scope = scope;
		this.tx = tx;
		this.logger = logger;
	}

	@Override
	public void beforeCompletion() {
		//nothing to do
	}

	@Override
	public void afterCompletion(int status) {
		try {
			traceManager.getCurrentSpan().putAttributes(
					new TraceAttributesBuilder().withPrefix(Constants.TRACING_DB_TRANSACTION_PREFIX)
							.add(Constants.TRACING_DB_TRANSACTION_STATUS, tx.getStatus().toString()).build());
			if (!TransactionStatus.COMMITTED.equals(tx.getStatus())) {
				traceManager.setStatus(Status.INTERNAL);
			}
		} catch (Exception e) {
			logger.error("Unexpected error during tracing... ", e);
		} finally {
			scope.close();
		}
	}
}
