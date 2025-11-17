package com.kobil.ssms.kernel.logic.syncservice.client;

import java.util.concurrent.TimeUnit;

import org.apache.http.conn.HttpClientConnectionManager;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.task.IntervalSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * This class is used to cleanup Expired and Idle Http Connections from AddressBook Connection pool.
 * 
 * @author Tarana Desai
 *
 */
public class AddressBookConnectionCleanUpTask extends IntervalSsmsTask {
	
    private static final String CLOSED_CONNECTIONS_MSG = "Closed expired/idle Addressbook connections";
	private final HttpClientConnectionManager connectionManager;
	
	int idleTime;
    
	public AddressBookConnectionCleanUpTask(PoolingHttpClientConnectionManager connectionManager, int idleTime) {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "SsmsSyncService",
				"ConnectionCleanUpTask" + SettingsProducer.getNodeType().name());
		this.connectionManager = connectionManager;
		this.idleTime = idleTime;
	}
	
	@Override
	public void execute() {
        connectionManager.closeExpiredConnections();
	    connectionManager.closeIdleConnections(idleTime, TimeUnit.SECONDS);
    	traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(CLOSED_CONNECTIONS_MSG));
	}

}
