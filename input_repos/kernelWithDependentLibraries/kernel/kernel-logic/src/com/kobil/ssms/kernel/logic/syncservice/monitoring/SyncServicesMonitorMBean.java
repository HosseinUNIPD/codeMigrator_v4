package com.kobil.ssms.kernel.logic.syncservice.monitoring;

import com.kobil.ssms.kernel.logic.jmx.DescriptionJmx;

public interface SyncServicesMonitorMBean {
	
	@DescriptionJmx("Current number of ABS tasks in the queue to be processed")
	public long getQueueSize();
	
	@DescriptionJmx("Number of ABS rest calls")
	public long getTotalNoOfRequest();
	
	@DescriptionJmx("Number of ABS rest calls rejected due to high load")
	public long getTotalNoOfRequestRejectedDueToHighLoad();
	
	@DescriptionJmx("Number of ABS rest calls with success response")
	public long getTotalNoOfResponseSuccess();
	
	@DescriptionJmx("Number of ABS rest calls with error response")
	public long getTotalNoOfResponseError();
	
	@DescriptionJmx("Number of ABS rest calls failed because client was closed. *NOT USED NOW*")
	public long getTotalNoOfClientCloseConnection();
	
	@DescriptionJmx("Number of ABS rest calls failed with timeout exception")
	public long getTotalNoOfOprationTimeout();
	
	@DescriptionJmx("Number of ABS rest calls failed because response did not reach client. *NOT USED NOW*")
	public long getTotalNoResponseNotReachClient();
	
	
	@DescriptionJmx("Number of PUT User requests")
	public long getTotalNoOfPutUserRequest();

	@DescriptionJmx("Number of PUT User Attributes requests")
	public long getTotalNoOfPutUserAttributesRequest();
	
	@DescriptionJmx("Number of PUT User Affiliations requests")
	public long getTotalNoOfPutUserAffiliationsRequest();

	@DescriptionJmx("Number of PUT List requests")
	public long getTotalNoOfPutListRequest();
	
	@DescriptionJmx("Number of PUT List Senders requests")
	public long getTotalNoOfPutListSendersRequest();
	
	@DescriptionJmx("Number of DELETE User requests")
	public long getTotalNoOfDeleteUserRequest();

	
	@DescriptionJmx("Number of successful PUT User requests")
	public long getTotalNoOfPutUserSuccess();

	@DescriptionJmx("Number of successful PUT User Attributes requests")
	public long getTotalNoOfPutUserAttributesSuccess();
	
	@DescriptionJmx("Number of successful PUT User Affiliations requests")
	public long getTotalNoOfPutUserAffiliationsSuccess();

	@DescriptionJmx("Number of successful PUT List requests")
	public long getTotalNoOfPutListSuccess();
	
	@DescriptionJmx("Number of successful PUT List Senders requests")
	public long getTotalNoOfPutListSendersSuccess();
	
	@DescriptionJmx("Number of successful DELETE User requests")
	public long getTotalNoOfDeleteUserSuccess();
	
	
	@DescriptionJmx("Number of failed PUT User requests")
	public long getTotalNoOfPutUserError();

	@DescriptionJmx("Number of failed PUT User Attributes requests")
	public long getTotalNoOfPutUserAttributesError();
	
	@DescriptionJmx("Number of failed PUT User Affiliations requests")
	public long getTotalNoOfPutUserAffiliationsError();

	@DescriptionJmx("Number of failed PUT List requests")
	public long getTotalNoOfPutListError();
	
	@DescriptionJmx("Number of failed PUT List Senders requests")
	public long getTotalNoOfPutListSendersError();
	
	@DescriptionJmx("Number of failed DELETE User requests")
	public long getTotalNoOfDeleteUserError();

}