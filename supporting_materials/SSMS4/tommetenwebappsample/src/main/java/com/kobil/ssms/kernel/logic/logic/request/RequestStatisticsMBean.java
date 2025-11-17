package com.kobil.ssms.kernel.logic.logic.request;

import java.util.Date;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

public interface RequestStatisticsMBean {
	

	@DescriptionJmx("Number of successfully processed requests")
	public long getSuccessfulRequestsCount();
	@DescriptionJmx("Number of requests failed to be processed")
	public long getFailedRequestsCount();
	@DescriptionJmx("Total processing time of all requests starting from 'StatisticsSince' in milliseconds")
	public long getTotalProcessingTime();
	@DescriptionJmx("Minimal processing time of the quickest request starting from 'StatisticsSince' in milliseconds")
	public int getMinProcessingTime();
	@DescriptionJmx("Average processing time of all requests starting from 'StatisticsSince' in milliseconds")
	public float getAvgProcessingTime();
	@DescriptionJmx("Maximum processing time of the longest request starting from 'StatisticsSince' in milliseconds")
	public int getMaxProcessingTime();
	@DescriptionJmx("Name of request/operation")
	public String getRequest();
	@DescriptionJmx("Date since this statistics is being gathered")
	public Date getStatisticsSince();
	
	void setEnabled(boolean enabled);
	@DescriptionJmx("Allows the user to enable or disable monitoring for this jmx mbean")
	boolean isEnabled();
	
	@DescriptionJmx("Resets this requests statistics counters to zero and date to sysdate")
	public void reset();

}
