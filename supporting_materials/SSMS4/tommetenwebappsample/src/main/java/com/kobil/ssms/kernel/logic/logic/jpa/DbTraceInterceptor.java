package com.kobil.ssms.kernel.logic.logic.jpa;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import io.opencensus.common.Scope;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Interceptor;
import org.hibernate.Transaction;

@ApplicationScoped
public class DbTraceInterceptor implements Interceptor {

	private static final Logger logger = LogManager.getLogger(DbTraceInterceptor.class);

	private static final long serialVersionUID = 1L;

	private static final String PREFIX_KOBIL_PACKAGE = "com.kobil";
	private static final String SUFFIX_INTERCEPTOR = "Interceptor";
	private static final String SUFFIX_PROXY_CLASS = "$Proxy$";

	private TraceManager traceManager;

	public DbTraceInterceptor() {
		traceManager = CDIUtils.getReference(TraceManager.class);
	}

	@Override
	public void afterTransactionBegin(Transaction tx) {
		startTraceTransaction(tx);
	}

	private void startTraceTransaction(Transaction tx) {
		if (traceManager.isTracingEnable()) {
			Scope scope = null;
			try {
				scope = traceManager.startScopedSpan(Constants.TRACING_TRANSACTION);
				traceSourceClassAttributes();
				tx.registerSynchronization(new TraceSynchronization(traceManager, scope, tx, logger));
			} catch (Exception e) {
				logger.error("Unable add start transaction tracing", e);
				if (scope != null) {
					scope.close();
				}
			}
		}
	}

	private void traceSourceClassAttributes() {
		try {
			StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
			StringBuilder className = new StringBuilder();
			StringBuilder methodName = new StringBuilder();

			for (int i = 4; i < stackTrace.length; i++) {
				String cn = stackTrace[i].getClassName();
				if (cn.startsWith(PREFIX_KOBIL_PACKAGE) && !cn.endsWith(SUFFIX_INTERCEPTOR)) {
					int proxyIndex = cn.indexOf(SUFFIX_PROXY_CLASS);
					className.append(proxyIndex > 0 ? cn.substring(0, proxyIndex) : cn);
					methodName.append(stackTrace[i].getMethodName());
					break;
				}
			}
			traceManager.putAttributes(() -> new TraceAttributesBuilder().withPrefix(Constants.TRACING_DB_TRANSACTION_PREFIX)
							.add(Constants.TRACING_DB_TRANSACTION_CLASS, className.toString())
							.add(Constants.TRACING_DB_TRANSACTION_METHOD, methodName.toString()).build());

		} catch (Exception ex) {
			logger.error("Unable add transaction attributes", ex);
		}
	}
}