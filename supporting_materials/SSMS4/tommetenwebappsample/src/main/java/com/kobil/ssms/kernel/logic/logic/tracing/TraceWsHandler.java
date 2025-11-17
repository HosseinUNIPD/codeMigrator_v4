package com.kobil.ssms.kernel.logic.logic.tracing;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import javax.xml.namespace.QName;
import jakarta.xml.soap.Node;
import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.NodeList;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

import io.opencensus.trace.AttributeValue;

/**
 * SOAP handler class has been used to trace all incoming and outgoing calls
 * to/from SSMS Soap Services, respectively.
 * 
 * @author Tarana Desai
 *
 */
public class TraceWsHandler implements SOAPHandler<SOAPMessageContext> {

	private static final Logger logger = LogManager.getLogger(TraceWsHandler.class);

	private static final String INVALID_SOAP_MSG = "Invalid soap request.";
	
	static final String ERROR_SOAP_MESSAGE = "error processing soap message";

	static final String SOAP_ERROR_CODE = "ssms.soap.response.errorCode";

	static final String SOAP_ERROR_MESSAGE = "ssms.soap.response.errorMessage";

	static final String SOAP_RESPONSE_MSG = "SOAP Response";

	static final String NOT_TRACED = "NOT_TRACED";

	static final String SERVICE = "ssms.soap.service";

	static final String NAMESPACE = "ssms.soap.namespace";

	static final String OPERATION = "ssms.soap.operation";

	static final String SOAP_REQUEST_RECEIVED_MSG = "SOAP Request Received";

	static final String SOAP_OPERATION_PARAM = "ssms.soap.input.param.";

	static final String COLON = ":";

	TraceManager traceManager;

	Map<String, Map<String, List<String>>> traceRestrictionsPerModule = new HashMap<>();

	public TraceWsHandler() {
		traceManager = CDIUtils.getReference(TraceManager.class);
		// collect soap method parameters restricted for tracing
		TraceWsRestriction traceWsRestriction = CDIUtils.getReference(TraceWsRestriction.class);
		
		traceRestrictionsPerModule = traceWsRestriction.getTraceRestrictionsPerModule();
	}

	/**
	 * Create {@link Stream} for given {@link Iterator} object.
	 * 
	 * @param sourceIterator {@link Iterator} object.
	 * @param parallel       true - to create Parallel stream false - to create
	 *                       sequential stream
	 * 
	 * @return returns {@link Stream}
	 * 
	 */
	private static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
		Iterable<T> iterable = () -> sourceIterator;
		return StreamSupport.stream(iterable.spliterator(), parallel);
	}

	/**
	 * Returns true, if given {@link SOAPElement} object is having at least one
	 * child, false otherwise.
	 * 
	 * @param ele {@link SOAPElement} object
	 * @return true, if given {@link SOAPElement} object is having at least one
	 *         child, false otherwise.
	 * 
	 */
	@SuppressWarnings("unchecked")
	private boolean hasChildSOAPElement(SOAPElement ele) {
		return asStream(ele.getChildElements(), false).anyMatch(childElement -> childElement instanceof SOAPElement);
	}

	/**
	 * Collects all SOAP operation input parameters for given SOAP element for
	 * tracing. This method recursively collect all child elements data into
	 * {@link Map}.
	 * 
	 * @param soapElement    {@link SOAPElement} object
	 * 
	 * @param parentNodeName Parent node name to prefix the attribute key in
	 *                       returning {@link Map}
	 * 
	 * @return {@link Map} object with tag name(canonical name) and tag value as
	 *         key/value pair of map, respectively.
	 */
	private Map<String, AttributeValue> collectSoapOperationParams(String moduleId, String operation,
			SOAPElement soapElement, Optional<String> parentNodeName, Map<String, AtomicInteger> paramCounters) {

		Map<String, AttributeValue> attributes = new LinkedHashMap<>();

		Iterator<?> itr = soapElement.getChildElements();

		Map<String, List<String>> restictedSoapParams = traceRestrictionsPerModule.get(moduleId);

		while (itr.hasNext()) {

			Node node = (Node) itr.next();

			if (node instanceof SOAPElement) {
				SOAPElement ele = (SOAPElement) node;

				if (hasChildSOAPElement(ele)) {

					Optional<String> innerParentNodeName = parentNodeName.isPresent()
							? Optional.of(parentNodeName.get() + Constants.DOT + ele.getNodeName())
							: Optional.of(ele.getNodeName());

					addOCAttributes(attributes,
							collectSoapOperationParams(moduleId, operation, ele, innerParentNodeName, paramCounters),
							paramCounters);

				} else {
					AttributeValue value = null;
					String paramCName = parentNodeName.isPresent() ? (parentNodeName.get() + Constants.DOT + ele.getNodeName())
							: ele.getNodeName();

					if (restictedSoapParams != null && !restictedSoapParams.isEmpty()
							&& restictedSoapParams.get(operation) != null
							&& restictedSoapParams.get(operation).contains(paramCName)) {
						value = AttributeValue.stringAttributeValue(NOT_TRACED);
					} else {
						value = AttributeValue.stringAttributeValue(
								(ele.getValue() == null) ? Constants.TRACING_N_A : ele.getValue());
					}

					addOCAttribute(attributes, paramCName, value, paramCounters);
				}
			}
		}

		return attributes;
	}

	/**
	 * This method returns numeric counter suffix for given {@code key} from given
	 * {@code paramCounters}.
	 * 
	 * @param key           attribute key
	 * @param paramCounters Map containing attribute key as key and
	 *                      {@link AtomicInteger counter} as value
	 * 
	 * @return int counter suffix
	 */

	private int getKeySuffix(String key, Map<String, AtomicInteger> paramCounters) {
		int counterSuffix = 2;

		if (paramCounters.containsKey(key)) {
			counterSuffix = paramCounters.get(key).getAndIncrement();
		} else {
			paramCounters.put(key, new AtomicInteger(counterSuffix + 1));
		}

		return counterSuffix;
	}

	/**
	 * This method adds given {@code childNodeAttributes} to tracing attributes map.
	 * 
	 * Additionally it also appends the counter suffix to the given key, if it is
	 * already exists in tracing attributes map. This usually occurs when the soap
	 * method parameter is having type of array or list.
	 * 
	 * @param attributes          The tracing attributes map
	 * @param childNodeAttributes The tracing attributes map for child soap nodes
	 * @param paramCounters       Map containing attribute key as key and
	 *                            {@link AtomicInteger counter} as value
	 */

	private void addOCAttributes(Map<String, AttributeValue> attributes,
			Map<String, AttributeValue> childNodeAttributes, Map<String, AtomicInteger> paramCounters) {

		for (Entry<String, AttributeValue> entry : childNodeAttributes.entrySet()) {
			String attributeKey = entry.getKey();

			if (attributes.get(entry.getKey()) != null) {
				attributeKey = entry.getKey() + Constants.DOT + getKeySuffix(entry.getKey(), paramCounters);
			}

			attributes.put(attributeKey, childNodeAttributes.get(entry.getKey()));
		}

	}

	/**
	 * This method adds new attribute to tracing attributes map with given key and
	 * value parameters.
	 * 
	 * Additionally it also appends the counter suffix to the given key, if it is
	 * already exists in tracing attributes map. This usually occurs when the soap
	 * method parameter is having type of array or list.
	 * 
	 * @param attributes    The tracing attributes map
	 * @param key           attribute key
	 * @param value         attribute value
	 * @param paramCounters Map containing attribute key as key and
	 *                      {@link AtomicInteger counter} as value
	 */
	private void addOCAttribute(Map<String, AttributeValue> attributes, String key, AttributeValue value,
			Map<String, AtomicInteger> paramCounters) {
		String attributeKey = SOAP_OPERATION_PARAM + key;

		if (attributes.get(attributeKey) != null) {
			attributeKey = SOAP_OPERATION_PARAM + key + Constants.DOT + getKeySuffix(attributeKey, paramCounters);
		}

		attributes.put(attributeKey, value);
	}

	/**
	 * Returns SOAP operation element matching with given operation name from SOAP
	 * message body.
	 *
	 * @param context   {@SOAPMessageContext } object
	 * @param operation String object - SOAP operation name
	 * @return Returns SOAP operation element from SOAP message body.
	 * @throws SOAPException
	 */
	@SuppressWarnings("unchecked")
	private Optional<Node> getSOAPOperationElement(SOAPMessageContext context, String operation)
			throws SOAPException {
		return asStream(context.getMessage().getSOAPBody().getChildElements(), false)
				.filter(childElement -> (childElement instanceof SOAPElement
						&& ((SOAPElement) childElement).getTagName().endsWith(COLON + operation)))
				.findFirst();
	}

	/**
	 * Returns value from {@link SOAPMessageContext} for given key, if value is not
	 * {@code null}. Otherwise returns defaultValue.
	 * 
	 * @param context {@link SOAPMessageContext} object
	 * 
	 * @return
	 */
	private Object getOrDefault(SOAPMessageContext context, String key, String defaultValue) {
		Object value = context.getOrDefault(key, defaultValue);

		return value == null ? defaultValue : value;
	}

	@Override
	public boolean handleMessage(SOAPMessageContext context) {
		
		if(!traceManager.isTracingEnable()) {
			return true; 
		}

		Map<String, AttributeValue> attributes = new LinkedHashMap<>();

		Boolean outBoundProperty = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);

		// Soap exception tracing has been handle in {@code handleFault) method.
		if (outBoundProperty) {
			return true;
		}

		try {

			String serviceWithNamespace = getOrDefault(context, MessageContext.WSDL_SERVICE, Constants.TRACING_N_A).toString();
			Optional<String> serviceName = Optional.empty();
			Optional<String> namespace = Optional.empty();
			Optional<String> moduleId = Optional.empty();

			// Extract service name, for example "{http://ws.asm.ssms.kobil.com/}AsmManagementWs"
			if (serviceWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET) != -1) {

				serviceName = Optional
						.of(serviceWithNamespace.substring(serviceWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET) + 1));
				namespace = Optional
						.of(serviceWithNamespace.substring(1, serviceWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET)));
				moduleId = Optional.of(namespace.get()
						.substring(namespace.get().indexOf(Constants.DOT) + 1, namespace.get().indexOf(Constants.SSMS_IN_NAMESPACE))
						.toLowerCase());

			} else {

				attributes.put(SERVICE, AttributeValue.stringAttributeValue(serviceWithNamespace));
				logger.warn(INVALID_SOAP_MSG);
				return true;
			}

			attributes.put(NAMESPACE, AttributeValue.stringAttributeValue(namespace.orElse(Constants.TRACING_N_A)));

			attributes.put(SERVICE, AttributeValue.stringAttributeValue(serviceName.orElse(Constants.TRACING_N_A)));

			String operationWithNamespace = getOrDefault(context, MessageContext.WSDL_OPERATION, Constants.TRACING_N_A).toString();
			Optional<String> operation = Optional.empty();

			if (operationWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET) != -1) {

				operation = Optional.of(
						operationWithNamespace.substring(operationWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET) + 1));

			}

			attributes.put(OPERATION, AttributeValue.stringAttributeValue(operation.orElse(Constants.TRACING_N_A)));

			if (!operation.isPresent()) {
				logger.warn(INVALID_SOAP_MSG);
				return true;
			}

			Optional<Node> operationElement = getSOAPOperationElement(context, operation.get());

			if (operationElement.isPresent()) {

				attributes.putAll(collectSoapOperationParams(moduleId.get(), operation.get(), (SOAPElement) operationElement.get(),
						Optional.empty(), new HashMap<>()));

			} else {
				logger.warn(INVALID_SOAP_MSG);
			}

		} catch (SOAPException e) {
			logger.warn(INVALID_SOAP_MSG, e);
			// do not re-throw this exception, as Tracing should not affect normal execution.
		} catch (RuntimeException e) {
			logger.warn(e);
			// do not re-throw this exception, as Tracing should not affect normal execution.
		} finally {
			traceManager.addAnnotation(() -> SOAP_REQUEST_RECEIVED_MSG, () -> attributes);
		}

		return true;
	}

	@Override
	public boolean handleFault(SOAPMessageContext context) {
		
		if(!traceManager.isTracingEnable()) {
			return true; 
		}

		Map<String, AttributeValue> attributes = new LinkedHashMap<>();

		try {
			SOAPFault soapFault = context.getMessage().getSOAPBody().getFault();

			attributes.put(SOAP_ERROR_MESSAGE, AttributeValue.stringAttributeValue(soapFault.getFaultString()));

			NodeList nodelist = soapFault.getDetail().getElementsByTagName(Constants.ERROR_CODE_TAG);

			if (nodelist != null && nodelist.getLength() == 1) {

				Node node = (Node) nodelist.item(0);

				attributes.put(SOAP_ERROR_CODE, AttributeValue.stringAttributeValue(node.getValue()));
			}

		} catch (SOAPException | RuntimeException e) {
			logger.warn(ERROR_SOAP_MESSAGE, e);
			attributes.put(SOAP_ERROR_MESSAGE, AttributeValue.stringAttributeValue(ERROR_SOAP_MESSAGE));
			// do not re-throw this exception, as Tracing should not affect normal execution.
		} finally {
			traceManager.addAnnotation(() -> SOAP_RESPONSE_MSG, () -> attributes);
		}

		return true;
	}

	@Override
	public void close(MessageContext context) {
		// nothing to do
	}

	@Override
	public Set<QName> getHeaders() {
		return Collections.emptySet();
	}

}
