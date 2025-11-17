package com.kobil.ssms.kernel.logic.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.xml.soap.Detail;
import javax.xml.soap.Node;
import javax.xml.soap.SOAPElement;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPFault;
import javax.xml.ws.handler.MessageContext;
import javax.xml.ws.handler.soap.SOAPMessageContext;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.w3c.dom.NodeList;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.test.UnitTestUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Annotation;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.export.SpanData;
import io.opencensus.trace.export.SpanData.TimedEvent;

/**
 * 
 * @author Tarana Desai
 *
 */

@RunWith(Arquillian.class)
public class TraceWsHandlerTest {

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar")
				.addClasses(TestTraceManager.class, TraceTestHandler.class, ModuleManager.class, TraceWsRestriction.class)
				.addAsManifestResource(new ByteArrayAsset(("<beans></beans>").getBytes()),
						ArchivePaths.create("beans.xml"));
	}


	@Inject
	TraceManager traceManager;
	
	@Inject
	TraceTestHandler traceHandler;
	
	@Before
	public void setUp() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Test
	public void testHandleMessageWithNoWsdlService() {

		TraceWsHandler traceWsHandler = new TraceWsHandler();

		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A)).thenReturn(null);

		String spanName = "testNoWsdlService";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertNotNull(traces);
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(1, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue(Constants.TRACING_N_A).toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
	}

	@Test
	public void testHandleMessageWithNoOperation() throws SOAPException {
		
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelManagementWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A)).thenReturn(null);

		String spanName = "testNoOperation";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(3, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelManagementWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue(Constants.TRACING_N_A).toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
	}

	@Test
	public void testHandleMessageWithEmptyOperation() throws SOAPException {
		
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelManagementWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A)).thenReturn("");

		String spanName = "testEmptyOperation";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(3, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelManagementWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue(Constants.TRACING_N_A).toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
	}

	@Test
	public void testHandleMessageWithNoModuleId() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A)).thenReturn("{http://ws.kobil.com/}");

		String spanName = "testNoModuleId";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(0, attributes.size());
	}

	@Test
	public void testHandleMessageWithNoOperationParams() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelManagementWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}addUser");

		SOAPElement operationSOAPElement = mock(SOAPElement.class);

		Set<SOAPElement> soapBodyElements = new HashSet<>();
		soapBodyElements.add(operationSOAPElement);

		when(context.getMessage().getSOAPBody().getChildElements()).thenReturn(null);

		String spanName = "testEmptyOperation";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(3, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelManagementWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue("addUser").toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
	}

	
	@Test
	public void testHandleMessageWithOperationParam() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		String operation = "addUser";
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelManagementWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}" + operation);

		String param1 = "userId";
		String value1 = "testuser";
		SOAPElement param1SOAPElement = mock(SOAPElement.class);
		when(param1SOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(param1SOAPElement.getNodeName()).thenReturn(param1);
		when(param1SOAPElement.getValue()).thenReturn(value1);
		
		Set<SOAPElement> operationParamsElements = new HashSet<>();
		operationParamsElements.add(param1SOAPElement);

		SOAPElement operationSOAPElement = mock(SOAPElement.class);
		when(operationSOAPElement.getTagName()).thenReturn(TraceWsHandler.COLON + operation);
		when(operationSOAPElement.getChildElements()).thenReturn(operationParamsElements.iterator());

		Set<SOAPElement> soapBodyElements = new HashSet<>();
		soapBodyElements.add(operationSOAPElement);
		
		when(context.getMessage().getSOAPBody().getChildElements()).thenReturn(soapBodyElements.iterator());

		String spanName = "testOperationParam";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(4, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelManagementWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue(operation).toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
		assertEquals(AttributeValue.stringAttributeValue(value1).toString(),
				attributes.get(TraceWsHandler.SOAP_OPERATION_PARAM + param1).toString());
	}
	
	@Test
	public void testHandleMessageWithOperationParams() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		String operation = "modifyGroup";
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelManagementWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}" + operation);

		String param1 = "oldGroupName";
		String value1 = "testGroup";
		SOAPElement param1SOAPElement = mock(SOAPElement.class);
		when(param1SOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(param1SOAPElement.getNodeName()).thenReturn(param1);
		when(param1SOAPElement.getValue()).thenReturn(value1);
		
		String param2 = "newGroupName";
		String value2 = "testNewGroup";		
		SOAPElement param2SOAPElement = mock(SOAPElement.class);
		when(param2SOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(param2SOAPElement.getNodeName()).thenReturn(param2);
		when(param2SOAPElement.getValue()).thenReturn(value2);
		
		String param3 = "removeAutoGroup";
		String value3 = "true";		
		SOAPElement param3SOAPElement = mock(SOAPElement.class);
		when(param3SOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(param3SOAPElement.getNodeName()).thenReturn(param3);
		when(param3SOAPElement.getValue()).thenReturn(value3);

		Set<SOAPElement> operationParamsElements = new HashSet<>();
		operationParamsElements.add(param1SOAPElement);
		operationParamsElements.add(param2SOAPElement);
		operationParamsElements.add(param3SOAPElement);

		SOAPElement operationSOAPElement = mock(SOAPElement.class);
		when(operationSOAPElement.getTagName()).thenReturn(TraceWsHandler.COLON + operation);
		when(operationSOAPElement.getChildElements()).thenReturn(operationParamsElements.iterator());

		Set<SOAPElement> soapBodyElements = new HashSet<>();
		soapBodyElements.add(operationSOAPElement);
		
		when(context.getMessage().getSOAPBody().getChildElements()).thenReturn(soapBodyElements.iterator());

		String spanName = "testOperationParams";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {

			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(6, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelManagementWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue(operation).toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
		assertEquals(AttributeValue.stringAttributeValue(value1).toString(),
				attributes.get(TraceWsHandler.SOAP_OPERATION_PARAM + param1).toString());
		assertEquals(AttributeValue.stringAttributeValue(value2).toString(),
				attributes.get(TraceWsHandler.SOAP_OPERATION_PARAM + param2).toString());
		assertEquals(AttributeValue.stringAttributeValue(value3).toString(),
				attributes.get(TraceWsHandler.SOAP_OPERATION_PARAM + param3).toString());
	}
	
	@Test
	public void testHandleMessageWithRestrictedOperationParam() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		String operation = "createServerSSLCertificate";
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelManagementWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}" + operation);

		String param1 = "certificateRequest";
		String value1 = "testCertRequest";
		SOAPElement param1SOAPElement = mock(SOAPElement.class);
		when(param1SOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(param1SOAPElement.getNodeName()).thenReturn(param1);
		when(param1SOAPElement.getValue()).thenReturn(value1);
		
		String param2 = "caPassphrase";
		String value2 = "123456";		
		SOAPElement param2SOAPElement = mock(SOAPElement.class);
		when(param2SOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(param2SOAPElement.getNodeName()).thenReturn(param2);
		when(param2SOAPElement.getValue()).thenReturn(value2);
		
		Set<SOAPElement> operationParamsElements = new HashSet<>();
		operationParamsElements.add(param1SOAPElement);
		operationParamsElements.add(param2SOAPElement);

		SOAPElement operationSOAPElement = mock(SOAPElement.class);
		when(operationSOAPElement.getTagName()).thenReturn(TraceWsHandler.COLON + operation);
		when(operationSOAPElement.getChildElements()).thenReturn(operationParamsElements.iterator());

		Set<SOAPElement> soapBodyElements = new HashSet<>();
		soapBodyElements.add(operationSOAPElement);
		
		when(context.getMessage().getSOAPBody().getChildElements()).thenReturn(soapBodyElements.iterator());
		
		Map<String, Map<String, List<String>>> tracingRestrictionsPerModule = new HashMap<>();
		Map<String, List<String>> tracingRestrictions = new HashMap<>();
		tracingRestrictions.put("createServerSSLCertificate", Arrays.asList("caPassphrase"));
		tracingRestrictionsPerModule.put("kernel", tracingRestrictions);
		traceWsHandler.traceRestrictionsPerModule = tracingRestrictionsPerModule;

		String spanName = "testOperationParams";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {
			
			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(5, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelManagementWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue(operation).toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
		assertEquals(AttributeValue.stringAttributeValue(value1).toString(),
				attributes.get(TraceWsHandler.SOAP_OPERATION_PARAM + param1).toString());
		assertEquals(AttributeValue.stringAttributeValue(TraceWsHandler.NOT_TRACED).toString(),
				attributes.get(TraceWsHandler.SOAP_OPERATION_PARAM + param2).toString());
	}
	
	@Test
	public void testHandleMessageWithPOJOAsOperationParam() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();

		String operation = "getProperty";
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		when(context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)).thenReturn(false);
		when(context.getOrDefault(MessageContext.WSDL_SERVICE, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}KernelServicesWs");
		when(context.getOrDefault(MessageContext.WSDL_OPERATION, Constants.TRACING_N_A))
				.thenReturn("{http://ws.kernel.ssms.kobil.com/}" + operation);

		String childParam1 = "owner";
		String childValue1 = "OWNER_USER";		
		SOAPElement ownerSOAPElement = mock(SOAPElement.class, "propertyOwner");
		when(ownerSOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(ownerSOAPElement.getNodeName()).thenReturn(childParam1);
		when(ownerSOAPElement.getValue()).thenReturn(childValue1);
		
		String childParam2 = "id";
		String childValue2 = "123";		
		SOAPElement idSOAPElement = mock(SOAPElement.class, "propertyId");
		when(idSOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(idSOAPElement.getNodeName()).thenReturn(childParam2);
		when(idSOAPElement.getValue()).thenReturn(childValue2);

		
		String childParam3 = "key";
		String childValue3 = "testPropertyKey";		
		SOAPElement keySOAPElement = mock(SOAPElement.class, "propertyKey");
		when(keySOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(keySOAPElement.getNodeName()).thenReturn(childParam3);
		when(keySOAPElement.getValue()).thenReturn(childValue3);
		
		String childParam4 = "test";
		String childValue4 = "testProperty";		
		SOAPElement testSOAPElement = mock(SOAPElement.class, "propertyTest");
		when(testSOAPElement.getChildElements()).thenReturn(mock(Iterator.class));
		when(testSOAPElement.getNodeName()).thenReturn(childParam4);
		when(testSOAPElement.getValue()).thenReturn(childValue4);
		
		List<SOAPElement> childElements = new ArrayList<>();
		childElements.add(keySOAPElement);
		childElements.add(idSOAPElement);
		childElements.add(ownerSOAPElement);
		//childElements.add(testSOAPElement);
		
		String pojoParam = "propertyParam";
		SOAPElement pojoSOAPElement = mock(SOAPElement.class, "propertyParam");
		when(pojoSOAPElement.getChildElements()).thenReturn(childElements.iterator());
		when(pojoSOAPElement.getNodeName()).thenReturn(pojoParam);
		
		Set<SOAPElement> operationParamsElements = new HashSet<>();
		operationParamsElements.add(pojoSOAPElement);

		SOAPElement operationSOAPElement = mock(SOAPElement.class);
		when(operationSOAPElement.getTagName()).thenReturn(TraceWsHandler.COLON + operation);
		when(operationSOAPElement.getChildElements()).thenReturn(operationParamsElements.iterator());

		Set<SOAPElement> soapBodyElements = new HashSet<>();
		soapBodyElements.add(operationSOAPElement);
		
		when(context.getMessage().getSOAPBody().getChildElements()).thenReturn(soapBodyElements.iterator());
		
		String spanName = "testPOJOAsOperationParam";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {
			
			traceWsHandler.handleMessage(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_REQUEST_RECEIVED_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(5, attributes.size());
		assertEquals(AttributeValue.stringAttributeValue("http://ws.kernel.ssms.kobil.com/").toString(),
				attributes.get(TraceWsHandler.NAMESPACE).toString());
		assertEquals(AttributeValue.stringAttributeValue("KernelServicesWs").toString(),
				attributes.get(TraceWsHandler.SERVICE).toString());
		assertEquals(AttributeValue.stringAttributeValue(operation).toString(),
				attributes.get(TraceWsHandler.OPERATION).toString());
//		assertEquals(AttributeValue.stringAttributeValue(childValue1).toString(), attributes
//				.get(TraceWsHandler.SOAP_OPERATION_PARAM + pojoParam + TraceWsHandler.DOT + childParam1).toString());
//		assertEquals(AttributeValue.stringAttributeValue(childValue2).toString(), attributes
//				.get(TraceWsHandler.SOAP_OPERATION_PARAM + pojoParam + TraceWsHandler.DOT + childParam2).toString());
//		assertEquals(AttributeValue.stringAttributeValue(childValue3).toString(), attributes
//				.get(TraceWsHandler.SOAP_OPERATION_PARAM + pojoParam + TraceWsHandler.DOT + childParam3).toString());
	}
	
	@Test
	public void testHandleFaultWithNoFaultString() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();
		
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		
		SOAPFault soapFault = mock(SOAPFault.class);
		when(soapFault.getFaultString()).thenReturn(null);
		
		when(context.getMessage().getSOAPBody().getFault()).thenReturn(soapFault);
		
		String spanName = "testFaultWithNoFaultString";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {
			
			traceWsHandler.handleFault(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_RESPONSE_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(1, attributes.size());
		
		assertEquals(AttributeValue.stringAttributeValue(TraceWsHandler.ERROR_SOAP_MESSAGE).toString(),
				attributes.get(TraceWsHandler.SOAP_ERROR_MESSAGE).toString());
	}
	
	@Test
	public void testHandleFaultWithNoErrorCode() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();
		
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		
		SOAPFault soapFault = mock(SOAPFault.class);
		String errorMsg = "Invalid userID";
		when(soapFault.getFaultString()).thenReturn(errorMsg);
		Detail faultDetail = mock(Detail.class);
		when(faultDetail.getElementsByTagName(Constants.ERROR_CODE_TAG)).thenReturn(null);
		when(soapFault.getDetail()).thenReturn(faultDetail);
		
		when(context.getMessage().getSOAPBody().getFault()).thenReturn(soapFault);
		
		String spanName = "testFaultWithNoFaultString";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {
			
			traceWsHandler.handleFault(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_RESPONSE_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(1, attributes.size());
		
		assertEquals(AttributeValue.stringAttributeValue(errorMsg).toString(),
				attributes.get(TraceWsHandler.SOAP_ERROR_MESSAGE).toString());

	}
	
	@Test
	public void testHandleFaultWithEmptyErrorCode() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();
		
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		
		SOAPFault soapFault = mock(SOAPFault.class);
		String errorMsg = "Invalid userID";
		when(soapFault.getFaultString()).thenReturn(errorMsg);
		Detail faultDetail = mock(Detail.class);
		NodeList nodeList = mock(NodeList.class);
		when(faultDetail.getElementsByTagName(Constants.ERROR_CODE_TAG)).thenReturn(nodeList);
		when(soapFault.getDetail()).thenReturn(faultDetail);
		
		when(context.getMessage().getSOAPBody().getFault()).thenReturn(soapFault);
		
		String spanName = "testFaultWithNoFaultString";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {
			
			traceWsHandler.handleFault(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_RESPONSE_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(1, attributes.size());
		
		assertEquals(AttributeValue.stringAttributeValue(errorMsg).toString(),
				attributes.get(TraceWsHandler.SOAP_ERROR_MESSAGE).toString());

	}
	
	@Test
	public void testHandleFaultWithErrorCode() throws SOAPException {
		TraceWsHandler traceWsHandler = new TraceWsHandler();
		
		SOAPMessageContext context = mock(SOAPMessageContext.class, RETURNS_DEEP_STUBS);
		
		SOAPFault soapFault = mock(SOAPFault.class);
		String errorMsg = "Invalid userID";
		String errorCode = "INVALID_USERID";
		when(soapFault.getFaultString()).thenReturn(errorMsg);
		Detail faultDetail = mock(Detail.class);
		Node errorCodeNode = mock(Node.class);
		when(errorCodeNode.getValue()).thenReturn(errorCode);
		NodeList nodeList = mock(NodeList.class);
		when(nodeList.getLength()).thenReturn(1);
		when(nodeList.item(0)).thenReturn(errorCodeNode);
		when(faultDetail.getElementsByTagName(Constants.ERROR_CODE_TAG)).thenReturn(nodeList);
		when(soapFault.getDetail()).thenReturn(faultDetail);
		
		when(context.getMessage().getSOAPBody().getFault()).thenReturn(soapFault);
		
		String spanName = "testFaultWithNoFaultString";
		try (Scope ss = traceManager.startScopedSpan(spanName)) {
			
			traceWsHandler.handleFault(context);
		}

		List<SpanData> traces = traceHandler.waitForExport(1);
		assertFalse(traces.isEmpty());
		assertEquals(1, traces.size());
		assertNotNull(traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(spanName, spanData.getName());

		List<TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
		assertEquals(1, annotations.size());
		assertNotNull(annotations.get(0));

		TimedEvent<Annotation> annotation = annotations.get(0);
		assertEquals(TraceWsHandler.SOAP_RESPONSE_MSG, annotation.getEvent().getDescription());

		Map<String, AttributeValue> attributes = annotation.getEvent().getAttributes();
		assertEquals(2, attributes.size());
		
		assertEquals(AttributeValue.stringAttributeValue(errorMsg).toString(),
				attributes.get(TraceWsHandler.SOAP_ERROR_MESSAGE).toString());
		
		assertEquals(AttributeValue.stringAttributeValue(errorCode).toString(),
				attributes.get(TraceWsHandler.SOAP_ERROR_CODE).toString());

	}

}
