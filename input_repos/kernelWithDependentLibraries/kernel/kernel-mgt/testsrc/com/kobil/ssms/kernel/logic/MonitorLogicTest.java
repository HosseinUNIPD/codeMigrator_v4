package com.kobil.ssms.kernel.logic;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelMonitoring;
import com.kobil.ssms.kernel.logic.MonitorTestdataGenerator.MonitoringTestdata;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.info.KsEntry;
import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.KernelMonitoringBean;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.MonitorRecordDto;

/**
 * This class contains test cases for {@link MonitorLogic}.
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
public class MonitorLogicTest {

	private MonitorLogic logic;

	private Date date;

	private List<KernelMonitoring> monitoringItems;

	@Before
	public void setup() {

		logic = new MonitorLogic();

		monitoringItems = new ArrayList<KernelMonitoring>();

		date = new Date();

	}

	@Test
	public void createNodeIdentifier_successful() {

		String nodeId = "ssms";
		String nodeType = "MGT";

		String nodeIdentifier = MonitorLogic.createNodeIdentifier(nodeId, nodeType);
		assertEquals(nodeId + "-" + nodeType, nodeIdentifier);

	}

	@Test
	public void createMonitoringRecordDtoList_receiveSingleManagementNode() throws LogicLayerException {

		monitoringItems
				.add(MonitorTestdataGenerator.createKernelMonitoring(date, MonitoringTestdata.RECORD_1.getData()));

		/*
		 * Receive all modules (KERNEL) and all properties for node 'ssms1-MGT'.
		 */
		String filter = "ssms1-MGT";
		List<MonitorRecordDto> result = logic.createMonitoringRecordDtoList(monitoringItems, filter);

		assertNotNull(result);
		assertEquals(1, result.size());

		MonitorRecordDto monitorRecordDto = result.get(0);
		assertEquals(date, monitorRecordDto.getMonitoringDate());

		assertNotNull(monitorRecordDto.getNodes());
		assertEquals(1, monitorRecordDto.getNodes().size());
		assertEquals("ssms1", monitorRecordDto.getNodes().get(0).getNodeId());
		assertEquals("MGT", monitorRecordDto.getNodes().get(0).getType());
		assertEquals("ONLINE", monitorRecordDto.getNodes().get(0).getState());

		assertNotNull(monitorRecordDto.getModuleInformation());
		assertEquals(1, monitorRecordDto.getModuleInformation().size());

		ModuleInformation moduleInformation = new ArrayList<ModuleInformation>(monitorRecordDto.getModuleInformation()).get(0);

		assertEquals("kernel", moduleInformation.getId());

		assertNotNull(moduleInformation.getModuleProperties());
		assertEquals("wrong size", 15, moduleInformation.getModuleProperties().size());

		List<KsEntry> expectedProperties = createPropertiesList(
				new KsEntry(MonitorTestdataGenerator.PROPERTY_MAX_MEMORY, "2.000.000 KBytes"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TOTAL_MEMORY, "1.600.000 KBytes"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_FREE_MEMORY, "250.000 KBytes"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TOTAL_FREE_MEMORY, "650.000 KBytes"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_ACTIVE_THREADS, "250"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_DB_NUM_BUSY_CONNECTIONS, "10"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_DB_NUM_IDLE_CONNECTIONS, "20"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_DB_NUM_CONNECTIONS, "30"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_DB_NUM_USER_POOLS, "40"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_DB_THREAD_POOL_NUM_ACTIVE_THREADS, "100"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TASK_POOL_ACTIVE, "1"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TASK_POOL_COMPLETED_TASK, "2"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TASK_POOL_TASK, "3"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TEST_PROPERTY_COUNT_ALL, "4"),
				new KsEntry(MonitorTestdataGenerator.PROPERTY_TEST_PROPERTY_ACCUMULATED, "5"));

		assertArrayEquals("arrays are not equal", expectedProperties.toArray(), moduleInformation.getModuleProperties()
				.toArray());
	}

	@Test
	public void createMonitoringRecordDtoList_receiveAllNodes() throws LogicLayerException {

		monitoringItems
				.add(MonitorTestdataGenerator.createKernelMonitoring(date, MonitoringTestdata.RECORD_2.getData()));

		String filter = KernelMonitoringBean.getDefaultFilterConstant();
		List<MonitorRecordDto> result = logic.createMonitoringRecordDtoList(monitoringItems, filter);

		/*
		 * Receive only ASM module, because KERNEL module contains only 'count' properties which are not calculated for 'all nodes'. 
		 */
		assertNotNull(result);
		assertEquals(1, result.size());

		assertEquals(date, result.get(0).getMonitoringDate());

		assertNotNull(result.get(0).getNodes());
		assertEquals(2, result.get(0).getNodes().size());
		assertEquals("ssms1", result.get(0).getNodes().get(0).getNodeId());
		assertEquals("MGT", result.get(0).getNodes().get(0).getType());
		assertEquals("ONLINE", result.get(0).getNodes().get(0).getState());
		assertEquals("ssms1", result.get(0).getNodes().get(1).getNodeId());
		assertEquals("SVC", result.get(0).getNodes().get(1).getType());
		assertEquals("ONLINE", result.get(0).getNodes().get(1).getState());

		assertNotNull(result.get(0).getModuleInformation());
		assertEquals(1, result.get(0).getModuleInformation().size());

		List<ModuleInformation> moduleInformations = new ArrayList<ModuleInformation>(result.get(0)
				.getModuleInformation());

		assertEquals("asm", moduleInformations.get(0).getId());

		assertNotNull(moduleInformations.get(0).getModuleProperties());
		assertEquals(6, moduleInformations.get(0).getModuleProperties().size());

		List<KsEntry> expectedProperties = createPropertiesList(new KsEntry(
				MonitorTestdataGenerator.PROPERTY_TRANSACTIONS_ACCUMULATED, "6"), new KsEntry(
				MonitorTestdataGenerator.PROPERTY_DISPLAY_MESSAGES_ACCUMULATED, "8"), new KsEntry(
				MonitorTestdataGenerator.PROPERTY_LOGINS_ACCUMULATED, "10"), new KsEntry(
				MonitorTestdataGenerator.PROPERTY_SET_PROPERTIES_ACCUMULATED, "12"), new KsEntry(
				MonitorTestdataGenerator.PROPERTY_GET_PROPERTIES_ACCUMULATED, "14"), new KsEntry(
				MonitorTestdataGenerator.PROPERTY_TEST_PROPERTY_COUNT_ALL, "16"));

		assertTrue(Arrays.equals(expectedProperties.toArray(), moduleInformations.get(0).getModuleProperties()
				.toArray()));

	}

	@Test
	public void createMonitoringRecordDtoList_internalError() {

		monitoringItems.add(MonitorTestdataGenerator.createKernelMonitoring(date, "invalid data"));

		try {
			logic.createMonitoringRecordDtoList(monitoringItems, KernelMonitoringBean.getDefaultFilterConstant());
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.INTERNAL_SERVER_ERROR, e.getErrorCode());
		}

	}

	@Test
	public void getKernelMonitoringList_wrongUsage() {

		try {
			logic.getKernelMonitoringList(null);
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.FILTER_INVALID, e.getErrorCode());
		}

	}

	private static List<KsEntry> createPropertiesList(KsEntry... entries) {
		List<KsEntry> expectedProperties = new ArrayList<KsEntry>();

		for (KsEntry entry : entries) {
			expectedProperties.add(entry);
		}

		return expectedProperties;

	}

}
