package com.kobil.ssms.kernel.logic.syncservice.monitoring;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;

import javax.enterprise.context.ApplicationScoped;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.ListSendersSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAffiliationsSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAttributesSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserDataSyncTask;
import com.kobil.ssms.kernel.monitor.SsmsJmxMetricMBean;

@ApplicationScoped
public class SyncServicesMonitor extends SsmsJmxMetricMBean implements SyncServicesMonitorMBean {

	private LongAdder totalNoOfRequest = new LongAdder();
	private LongAdder totalNoOfRequestRejected = new LongAdder();
	private LongAdder totalNoOfResponseSuccess = new LongAdder();
	private LongAdder totalNoOfResponseError = new LongAdder();
	private LongAdder totalNoOfClientCloseConnection = new LongAdder();
	private LongAdder totalNoOfOprationTimeout = new LongAdder();
	private LongAdder totalNoResponseNotReachClient = new LongAdder();
	private LongAdder queueSize = new LongAdder();

	private Map<String, LongAdder> taskRequestMap = new HashMap<String, LongAdder>();
	private Map<String, LongAdder> taskSuccessMap = new HashMap<String, LongAdder>();
	private Map<String, LongAdder> taskErrorMap = new HashMap<String, LongAdder>();

	private long getCounter(Map<String, LongAdder> map, String taskName) {
		
		LongAdder counter = map.get(taskName);

		if (counter == null) {
			return 0;
		}

		return counter.longValue();

	}

	public void incTaskSuccessCounter(String taskName) {

		LongAdder counter = taskSuccessMap.get(taskName);

		if (counter == null) {
			counter = new LongAdder();
			this.taskSuccessMap.put(taskName, counter);
		}

		counter.increment();
	}

	public void incTaskErrorCounter(String taskName) {

		LongAdder counter = taskErrorMap.get(taskName);

		if (counter == null) {
			counter = new LongAdder();
			this.taskErrorMap.put(taskName, counter);
		}

		counter.increment();
	}

	public void incTaskRequestCounter(String taskName) {

		LongAdder counter = taskRequestMap.get(taskName);

		if (counter == null) {
			counter = new LongAdder();
			this.taskRequestMap.put(taskName, counter);
		}

		counter.increment();
	}

	public void incResponseNotReachClient() {
		totalNoResponseNotReachClient.increment();
	}
	
	public void incTotalNoOfRequestRejected() {
		totalNoOfRequestRejected.increment();
	}


	public void incTotalNoOfResponseSuccess() {
		totalNoOfResponseSuccess.increment();
	}

	public void incTotalNoOfResponseError() {
		totalNoOfResponseError.increment();
	}

	public void incTotalNoOfClientCloseConnection() {
		totalNoOfClientCloseConnection.increment();
	}

	public void incTotalNoOfOprationTimeout() {
		totalNoOfOprationTimeout.increment();
	}
	
	public void incTotalNoOfRequest() {
		totalNoOfRequest.increment();
	}

	@Override
	public long getTotalNoOfRequest() {
		return totalNoOfRequest.longValue();
	}
	
	@Override
	public long getTotalNoOfRequestRejectedDueToHighLoad() {
		return totalNoOfRequestRejected.longValue();
	}

	@Override
	public long getTotalNoOfResponseSuccess() {
		return totalNoOfResponseSuccess.longValue();
	}

	@Override
	public long getTotalNoOfResponseError() {
		return totalNoOfResponseError.longValue();
	}

	@Override
	public long getTotalNoOfClientCloseConnection() {
		return totalNoOfClientCloseConnection.longValue();
	}

	@Override
	public long getTotalNoOfOprationTimeout() {
		return totalNoOfOprationTimeout.longValue();
	}
	
	@Override
	public long getTotalNoResponseNotReachClient() {
		return totalNoResponseNotReachClient.longValue();
	}

	@Override
	public long getTotalNoOfPutUserRequest() {
		return getCounter(taskRequestMap, SsmsDataSyncAction.PUT + UserDataSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserAttributesRequest() {
		return getCounter(taskRequestMap, SsmsDataSyncAction.PUT + UserAttributesSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserAffiliationsRequest() {
		return getCounter(taskRequestMap, SsmsDataSyncAction.PUT + UserAffiliationsSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutListRequest() {
		return getCounter(taskRequestMap, SsmsDataSyncAction.PUT + ListDataSyncTask.RESOURCE_NAME);
	}
	
	@Override
	public long getTotalNoOfPutListSendersRequest() {
		return getCounter(taskRequestMap, SsmsDataSyncAction.PUT + ListSendersSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfDeleteUserRequest() {
		return getCounter(taskRequestMap, SsmsDataSyncAction.DELETE + UserDataSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserSuccess() {
		return getCounter(taskSuccessMap, SsmsDataSyncAction.PUT + UserDataSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserAttributesSuccess() {
		return getCounter(taskSuccessMap, SsmsDataSyncAction.PUT + UserAttributesSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserAffiliationsSuccess() {
		return getCounter(taskSuccessMap, SsmsDataSyncAction.PUT + UserAffiliationsSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutListSuccess() {
		return getCounter(taskSuccessMap, SsmsDataSyncAction.PUT + ListDataSyncTask.RESOURCE_NAME);
	}
	
	@Override
	public long getTotalNoOfPutListSendersSuccess() {
		return getCounter(taskSuccessMap, SsmsDataSyncAction.PUT + ListSendersSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfDeleteUserSuccess() {
		return getCounter(taskSuccessMap, SsmsDataSyncAction.DELETE + UserDataSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserError() {
		return getCounter(taskErrorMap, SsmsDataSyncAction.PUT + UserDataSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserAttributesError() {
		return getCounter(taskErrorMap, SsmsDataSyncAction.PUT + UserAttributesSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutUserAffiliationsError() {
		return getCounter(taskErrorMap, SsmsDataSyncAction.PUT + UserAffiliationsSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfPutListError() {
		return getCounter(taskErrorMap, SsmsDataSyncAction.PUT + ListDataSyncTask.RESOURCE_NAME);
	}
	
	@Override
	public long getTotalNoOfPutListSendersError() {
		return getCounter(taskErrorMap, SsmsDataSyncAction.PUT + ListSendersSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getTotalNoOfDeleteUserError() {
		return getCounter(taskErrorMap, SsmsDataSyncAction.DELETE + UserDataSyncTask.RESOURCE_NAME);
	}

	@Override
	public long getQueueSize() {
		return queueSize.longValue();
	}

	public void incQueueSize() {
		queueSize.increment();
	}

	public void decrQueueSize() {
		queueSize.decrement();
	}

	@Override
	public String getName() {
		return "SyncServicesMonitor";
	}

	@Override
	public String getPostfix() {
		return "kernel.logic.syncservice";
	}

	@Override
	public String getType() {
		return SettingsProducer.getNodeType().name();
	}

	@Override
	public String getSampledNode() {
		return null;
	}
}
