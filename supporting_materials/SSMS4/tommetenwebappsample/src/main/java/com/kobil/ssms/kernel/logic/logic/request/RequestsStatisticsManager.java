package com.kobil.ssms.kernel.logic.logic.request;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.monitor.SsmsJmxMetricWithNodeMBean;
import com.kobil.ssms.kernel.logic.monitor.SsmsMonitorManager;

@ApplicationScoped
public class RequestsStatisticsManager extends SsmsJmxMetricWithNodeMBean implements RequestsStatisticsManagerMBean {
	
	private static final Logger logger = LogManager.getLogger(RequestsStatisticsManager.class);
	
	@Inject
	LocalConfigProvider localConfigProvider;
	
	private final ConcurrentHashMap<String, RequestStatistics> stats = new ConcurrentHashMap<>();
	private final AtomicBoolean enabledAST = new AtomicBoolean(true);
	private final AtomicBoolean enabledREST = new AtomicBoolean(true);
	private final AtomicBoolean enabledSOAP = new AtomicBoolean(true);
	
	@PostConstruct
	public void init() {
		logger.info("TODO out POC-JGROUPS");
//		sampledNode = CommunicationManager.constructMemberName(localConfigProvider.getLocalNodeID(),
//				SettingsProducer.getNodeType());
	}
	
	public void writeStatistics(RequestType requestType, String requestName, long startTime, boolean failed) {
		try {
			if (enabled(requestType)) {
				if (!stats.containsKey(requestName)) {
					synchronized (stats) {
						if (!stats.containsKey(requestName)) {
							registerNewJMXBean(requestType, requestName);
						}
					}
				}
				stats.get(requestName).updateStatistics(startTime, failed);
			} 
		} catch (Exception e) {
			logger.warn("Unexpected exception during writing JMX statistics: ", e);
		}
	}

	private boolean enabled(RequestType requestType) {
		switch (requestType) {
		case AST:
			return enabledAST.get();
		case REST:
			return enabledREST.get();
		case SOAP:
			return enabledSOAP.get();
		default:
			return false;
		}
	}

	@Override
	public boolean isEnabledAST() {
		return enabledAST.get();
	}

	@Override
	public void setEnabledAST(boolean enableAST) {
		enabledAST.set(enableAST);
		setEnabledForSamplers(RequestType.AST, enableAST);
	}

	@Override
	public boolean isEnabledSOAP() {
		return enabledSOAP.get();
	}

	@Override
	public void setEnabledSOAP(boolean enableSOAP) {
		enabledSOAP.set(enableSOAP);
		setEnabledForSamplers(RequestType.SOAP, enableSOAP);
	}

	@Override
	public boolean isEnabledREST() {
		return enabledREST.get();
	}

	@Override
	public void setEnabledREST(boolean enableREST) {
		enabledREST.set(enableREST);
		setEnabledForSamplers(RequestType.REST, enableREST);
	}
	
	private void registerNewJMXBean(RequestType requestType, String requestName) {
		RequestStatistics newStats = new RequestStatistics(requestName, sampledNode, requestType);
		if (CDIUtils.getReference(SsmsMonitorManager.class).registerNewJmxMetric(newStats, RequestStatisticsMBean.class)) {
			stats.put(requestName, newStats);	
		}
	}
	
	private void setEnabledForSamplers(RequestType requestType, boolean enabled) {
		String type = requestType.toString();
		for (RequestStatistics cur : stats.values()) {
			if(cur.getType().equals(type)) {
				cur.setEnabled(enabled);	
			}
		}
	}

	@Override
	public String getName() {
		return "Sampler";
	}

	@Override
	public String getPostfix() {
		return "requestStats";
	}

	@Override
	public String getType() {
		return "Manager";
	}

}
