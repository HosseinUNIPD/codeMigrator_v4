package com.kobil.ssms.kernel.logic;

import java.util.Date;

import com.kobil.ssms.kernel.entity.KernelMonitoring;

/**
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
public class MonitorTestdataGenerator {

	public static final String PROPERTY_MAX_MEMORY = "Max. Memory##Count";

	public static final String PROPERTY_TOTAL_MEMORY = "Total Memory##Count";

	public static final String PROPERTY_FREE_MEMORY = "Free Memory##Count";

	public static final String PROPERTY_TOTAL_FREE_MEMORY = "Total Free Memory##Count";
	
	public static final String PROPERTY_ACTIVE_THREADS = "Active Threads##Count";
	
	public static final String PROPERTY_DB_NUM_BUSY_CONNECTIONS = "DB-NumBusyConnections##Count";
	
	public static final String PROPERTY_DB_NUM_IDLE_CONNECTIONS = "DB-NumIdleConnections##Count";
	
	public static final String PROPERTY_DB_NUM_CONNECTIONS = "DB-NumConnections##Count";
	
	public static final String PROPERTY_DB_NUM_USER_POOLS = "DB-NumUserPools##Count";
	
	public static final String PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS = "DB-ThreadPoolNumActiveThreads##Count";
	
	public static final String PROPERTY_TASK_POOL_ACTIVE = "TaskPool-Active##Count";
	
	public static final String PROPERTY_TASK_POOL_COMPLETED_TASK = "TaskPool-CompletedTask##Count";
	
	public static final String PROPERTY_TASK_POOL_TASK = "TaskPool-Task##Count";
	
	public static final String PROPERTY_SESSION_COUNT = "SessionCount";
	
	public static final String PROPERTY_LOGIN_OTP_COUNT = "LoginOtpCount";
	
	public static final String PROPERTY_TRANSACTIONS_ACCUMULATED = "Transactions-Accumulated";
	
	public static final String PROPERTY_DISPLAY_MESSAGES_ACCUMULATED = "DisplayMessages-Accumulated";
	
	public static final String PROPERTY_LOGINS_ACCUMULATED = "Logins-Accumulated";
	
	public static final String PROPERTY_SET_PROPERTIES_ACCUMULATED = "SetProperties-Accumulated";
	
	public static final String PROPERTY_GET_PROPERTIES_ACCUMULATED = "GetProperties-Accumulated";
	
	public static final String PROPERTY_TEST_PROPERTY_COUNT_ALL = "TestPropertyCountAll";
	
	public static final String PROPERTY_TEST_PROPERTY_ACCUMULATED = "TestPropertyAccumulated";
	
	public static enum MonitoringTestdata {

		RECORD_1(
				"<monitorRecord> " +
					//ssms1-MGT
					"<nodes nodeId='ssms1' state='ONLINE' type='MGT'>" +
						"<module id='kernel' started='true'>" +
							"<prop name='" + PROPERTY_MAX_MEMORY + "' value='2.000.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_MEMORY + "' value='1.600.000 KBytes'/>" +
							"<prop name='" + PROPERTY_FREE_MEMORY + "' value='250.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_FREE_MEMORY + "' value='650.000 KBytes'/>" +
							"<prop name='" + PROPERTY_ACTIVE_THREADS + "' value='250'/>" +
							"<prop name='" + PROPERTY_DB_NUM_BUSY_CONNECTIONS + "' value='10'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_IDLE_CONNECTIONS + "' value='20'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_CONNECTIONS + "' value='30'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_USER_POOLS + "' value='40'/>" + 
							"<prop name='" + PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS + "' value='100'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_ACTIVE + "' value='1'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_COMPLETED_TASK + "' value='2'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_TASK + "' value='3'/>" +
							"<prop name='" + PROPERTY_TEST_PROPERTY_COUNT_ALL + "' value='4'/>" + 
							"<prop name='" + PROPERTY_TEST_PROPERTY_ACCUMULATED + "' value='5'/>" + 
						"</module>" +
					"</nodes>" +
					
					//ssms1-SVC
					"<nodes nodeId='ssms1' state='ONLINE' type='SVC'>" +
						"<module id='kernel' started='true'>" +
							"<prop name='" + PROPERTY_MAX_MEMORY + "' value='2.000.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_MEMORY + "' value='1.600.000 KBytes'/>" +
							"<prop name='" + PROPERTY_FREE_MEMORY + "' value='250.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_FREE_MEMORY + "' value='650.000 KBytes'/>" + 
							"<prop name='" + PROPERTY_ACTIVE_THREADS + "' value='250'/>" +
							"<prop name='" + PROPERTY_DB_NUM_BUSY_CONNECTIONS + "' value='10'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_IDLE_CONNECTIONS + "' value='20'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_CONNECTIONS + "' value='30'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_USER_POOLS + "' value='40'/>" + 
							"<prop name='" + PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS + "' value='100'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_ACTIVE + "' value='1'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_COMPLETED_TASK + "' value='2'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_TASK + "' value='3'/>" + 
							"<prop name='" + PROPERTY_TEST_PROPERTY_COUNT_ALL + "' value='4'/>" + 
							"<prop name='" + PROPERTY_TEST_PROPERTY_ACCUMULATED + "' value='5'/>" + 
						"</module>" +
					"</nodes>" +
				"</monitorRecord>"),
		
		RECORD_2 ("<monitorRecord> " +
					//ssms1-MGT
					"<nodes nodeId='ssms1' state='ONLINE' type='MGT'>" +
						"<module id='kernel' started='true'>" +
							"<prop name='" + PROPERTY_MAX_MEMORY + "' value='2.000.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_MEMORY + "' value='1.600.000 KBytes'/>" +
							"<prop name='" + PROPERTY_FREE_MEMORY + "' value='250.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_FREE_MEMORY + "' value='650.000 KBytes'/>" +
							"<prop name='" + PROPERTY_ACTIVE_THREADS + "' value='250'/>" +
							"<prop name='" + PROPERTY_DB_NUM_BUSY_CONNECTIONS + "' value='10'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_IDLE_CONNECTIONS + "' value='20'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_CONNECTIONS + "' value='30'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_USER_POOLS + "' value='40'/>" + 
							"<prop name='" + PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS + "' value='100'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_ACTIVE + "' value='1'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_COMPLETED_TASK + "' value='2'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_TASK + "' value='3'/>" + 
						"</module>" +
						
						"<module id='asm' started='true'>" +
							"<prop name='" + PROPERTY_SESSION_COUNT + "' value='1'/>" +
							"<prop name='" + PROPERTY_LOGIN_OTP_COUNT + "' value='2'/>" +
							"<prop name='" + PROPERTY_TRANSACTIONS_ACCUMULATED + "' value='3'/>" +
							"<prop name='" + PROPERTY_DISPLAY_MESSAGES_ACCUMULATED + "' value='4'/>" +
							"<prop name='" + PROPERTY_LOGINS_ACCUMULATED + "' value='5'/>" +
							"<prop name='" + PROPERTY_SET_PROPERTIES_ACCUMULATED + "' value='6'/>" +
							"<prop name='" + PROPERTY_GET_PROPERTIES_ACCUMULATED + "' value='7'/>" +
							"<prop name='" + PROPERTY_TEST_PROPERTY_COUNT_ALL + "' value='8' />" +
						"</module>" +
					"</nodes>" +
					
					//ssms1-SVC
					"<nodes nodeId='ssms1' state='ONLINE' type='SVC'>" +
						"<module id='kernel' started='true'>" +
							"<prop name='" + PROPERTY_MAX_MEMORY + "' value='2.000.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_MEMORY + "' value='1.600.000 KBytes'/>" +
							"<prop name='" + PROPERTY_FREE_MEMORY + "' value='250.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_FREE_MEMORY + "' value='650.000 KBytes'/>" +
							"<prop name='" + PROPERTY_ACTIVE_THREADS + "' value='250'/>" +
							"<prop name='" + PROPERTY_DB_NUM_BUSY_CONNECTIONS + "' value='10'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_IDLE_CONNECTIONS + "' value='20'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_CONNECTIONS + "' value='30'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_USER_POOLS + "' value='40'/>" + 
							"<prop name='" + PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS + "' value='100'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_ACTIVE + "' value='1'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_COMPLETED_TASK + "' value='2'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_TASK + "' value='3'/>" + 
						"</module>" +
							
						"<module id='asm' started='true'>" +
							"<prop name='" + PROPERTY_SESSION_COUNT + "' value='1'/>" +
							"<prop name='" + PROPERTY_LOGIN_OTP_COUNT + "' value='2'/>" +
							"<prop name='" + PROPERTY_TRANSACTIONS_ACCUMULATED + "' value='3'/>" +
							"<prop name='" + PROPERTY_DISPLAY_MESSAGES_ACCUMULATED + "' value='4'/>" +
							"<prop name='" + PROPERTY_LOGINS_ACCUMULATED + "' value='5'/>" +
							"<prop name='" + PROPERTY_SET_PROPERTIES_ACCUMULATED + "' value='6'/>" +
							"<prop name='" + PROPERTY_GET_PROPERTIES_ACCUMULATED + "' value='7'/>" +
							"<prop name='" + PROPERTY_TEST_PROPERTY_COUNT_ALL + "' value='8' />" +
						"</module>" +
					"</nodes>" +
				"</monitorRecord>"),
		
		RECORD_3(
				"<monitorRecord> " +
					//ssms1-MGT
					"<nodes nodeId='ssms1' state='ONLINE' type='MGT'>" +
						"<module id='kernel' started='true'>" +
							"<prop name='" + PROPERTY_MAX_MEMORY + "' value='3.000.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_MEMORY + "' value='2.600.000 KBytes'/>" +
							"<prop name='" + PROPERTY_FREE_MEMORY + "' value='250.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_FREE_MEMORY + "' value='1650.000 KBytes'/>" +
							"<prop name='" + PROPERTY_ACTIVE_THREADS + "' value='253'/>" +
							"<prop name='" + PROPERTY_DB_NUM_BUSY_CONNECTIONS + "' value='13'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_IDLE_CONNECTIONS + "' value='23'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_CONNECTIONS + "' value='33'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_USER_POOLS + "' value='43'/>" + 
							"<prop name='" + PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS + "' value='103'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_ACTIVE + "' value='13'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_COMPLETED_TASK + "' value='23'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_TASK + "' value='33'/>" +
							"<prop name='" + PROPERTY_TEST_PROPERTY_COUNT_ALL + "' value='43'/>" + 
							"<prop name='" + PROPERTY_TEST_PROPERTY_ACCUMULATED + "' value='53'/>" + 
						"</module>" +
					"</nodes>" +
					
					//ssms1-SVC
					"<nodes nodeId='ssms1' state='ONLINE' type='SVC'>" +
						"<module id='kernel' started='true'>" +
							"<prop name='" + PROPERTY_MAX_MEMORY + "' value='3.000.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_MEMORY + "' value='2.600.000 KBytes'/>" +
							"<prop name='" + PROPERTY_FREE_MEMORY + "' value='250.000 KBytes'/>" +
							"<prop name='" + PROPERTY_TOTAL_FREE_MEMORY + "' value='1650.000 KBytes'/>" + 
							"<prop name='" + PROPERTY_ACTIVE_THREADS + "' value='2533'/>" +
							"<prop name='" + PROPERTY_DB_NUM_BUSY_CONNECTIONS + "' value='10'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_IDLE_CONNECTIONS + "' value='20'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_CONNECTIONS + "' value='30'/>" + 
							"<prop name='" + PROPERTY_DB_NUM_USER_POOLS + "' value='40'/>" + 
							"<prop name='" + PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS + "' value='100'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_ACTIVE + "' value='1'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_COMPLETED_TASK + "' value='2'/>" + 
							"<prop name='" + PROPERTY_TASK_POOL_TASK + "' value='3'/>" + 
							"<prop name='" + PROPERTY_TEST_PROPERTY_COUNT_ALL + "' value='4'/>" + 
							"<prop name='" + PROPERTY_TEST_PROPERTY_ACCUMULATED + "' value='5'/>" + 
						"</module>" +
					"</nodes>" +
				"</monitorRecord>");

		private String data;

		private MonitoringTestdata(String data) {
			this.data = data;
		}

		public String getData() {
			return data;
		}

	}
	
	public static KernelMonitoring createKernelMonitoring(final Date timestamp, final String data) {

		return new KernelMonitoring(timestamp, data);

	}
	
}
