package com.kobil.ssms.kernel.logic.logic.request;

import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

import org.apache.commons.lang.math.NumberUtils;

import com.kobil.ssms.kernel.logic.monitor.SsmsJmxMetricWithNodeMBean;

public class RequestStatistics extends SsmsJmxMetricWithNodeMBean implements RequestStatisticsMBean {
	
	private String requestPath;
	private String type;
	
	private final LongAdder successCounter = new LongAdder();
	private final LongAdder failureCounter = new LongAdder();
	private final LongAdder totalProcessingTime = new LongAdder();
	private final AtomicInteger minProcessingTime = new AtomicInteger(NumberUtils.INTEGER_ZERO);
	private final AtomicInteger maxProcessingTime = new AtomicInteger(NumberUtils.INTEGER_ZERO);
	private Date creation = new Date();
	private final AtomicBoolean enabled = new AtomicBoolean(true);

	public RequestStatistics(String requestName, String sampledNode, RequestType type) {
		super(sampledNode);
		this.type = type.toString();
		this.requestPath = requestName;
	}
	
	public void updateStatistics(long startTime, boolean failed) {
		if(enabled.get()) {
			long processingTime = System.currentTimeMillis() - startTime;
			totalProcessingTime.add(processingTime);
			if(!failed) {
				successCounter.increment();
			} else {
				failureCounter.increment();
			}
			
			maxProcessingTime.getAndAccumulate((int) processingTime, Math::max);
			minProcessingTime.getAndAccumulate((int) processingTime, (curr, incoming) -> {
				return curr != 0 ? Math.min(curr, incoming) : incoming;
			});
		}
	}
	
	@Override
	public long getSuccessfulRequestsCount() {
		return successCounter.longValue();
	}
	
	@Override
	public long getFailedRequestsCount() {
		return failureCounter.longValue();
	}

	@Override
	public long getTotalProcessingTime() {
		return totalProcessingTime.longValue();
	}

	@Override
	public int getMinProcessingTime() {
		return minProcessingTime.get();
	}
	
	@Override
	public float getAvgProcessingTime() {
		float denominator = successCounter.floatValue() + failureCounter.floatValue();
		return denominator != NumberUtils.FLOAT_ZERO ? totalProcessingTime.floatValue() / denominator
				: NumberUtils.FLOAT_ZERO;
	}

	@Override
	public int getMaxProcessingTime() {
		return maxProcessingTime.get();
	}

	@Override
	public String getRequest() {
		return requestPath;
	}

	@Override
	public Date getStatisticsSince() {
		return creation;
	}
	
	@Override
	public void reset() {
		this.successCounter.reset();
		this.failureCounter.reset();
		this.totalProcessingTime.reset();
		this.creation = new Date();
		minProcessingTime.set(NumberUtils.INTEGER_ZERO);
		maxProcessingTime.set(NumberUtils.INTEGER_ZERO);
	}

	@Override
	public String getName() {
		return requestPath;
	}

	@Override
	public String getPostfix() {
		return "requestStats";
	}

	@Override
	public String getType() {
		return this.type;
	}

	@Override
	public void setEnabled(boolean enabled) {
		if (!this.enabled.getAndSet(enabled) && enabled) {
			reset();
		}
	}

	@Override
	public boolean isEnabled() {
		return enabled.get();
	}

}
