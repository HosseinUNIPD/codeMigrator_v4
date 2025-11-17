/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.request.handler;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import javax.xml.namespace.QName;
import jakarta.xml.soap.Node;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.NodeList;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.request.RequestType;
import com.kobil.ssms.kernel.logic.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

/**
 * @author emil
 *
 */
public class JmxSoapHandler implements SOAPHandler<SOAPMessageContext> {

	private static final Logger logger = LogManager.getLogger(JmxSoapHandler.class);

	private static final String UNRECOGNIZED_WSDL_OPERATION = "UNRECOGNIZED_WSDL_OPERATION";
	private static final String UNRECOGNIZED_SSMS_MODULE = "UNRECOGNIZED_SSMS_MODULE";

	private RequestsStatisticsManager requestsStatisticsManager;
	
	private List<String> errors = Collections
			.unmodifiableList(Arrays.asList("GENERAL_ERROR", "UNSPECIFIED_ERROR", "INTERNAL_SERVER_ERROR"));

	public JmxSoapHandler() {
		requestsStatisticsManager = CDIUtils.getReference(RequestsStatisticsManager.class);
	}

	@Override
	public boolean handleMessage(SOAPMessageContext context) {
		if (requestsStatisticsManager.isEnabledSOAP()) {
			try {
				if ((boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY)) {
					writeStatistics(context, false);
				}
			} catch (Exception e) {
				logger.warn("Unexpected exception during SOAP requests hadnling", e);
			}
		}
		return true;
	}

	private void writeStatistics(SOAPMessageContext context, boolean failed) {
		String operationWithNamespace = context
				.getOrDefault(MessageContext.WSDL_OPERATION, UNRECOGNIZED_WSDL_OPERATION).toString();
		Optional<String> operation = Optional.empty();
		Optional<String> namespace = Optional.empty();
		Optional<String> moduleId = Optional.empty();
		if (operationWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET) != -1) {
			operation = Optional.of(operationWithNamespace
					.substring(operationWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET) + 1));
			namespace = Optional
					.of(operationWithNamespace.substring(1, operationWithNamespace.lastIndexOf(Constants.END_CURLY_BRACKET)));
			moduleId = Optional.of(namespace.get()
					.substring(namespace.get().indexOf(Constants.DOT) + 1, namespace.get().indexOf(Constants.SSMS_IN_NAMESPACE))
					.toLowerCase());
		}
		HttpServletRequest httpServletRequest = (HttpServletRequest) context
				.get(MessageContext.SERVLET_REQUEST);
		if (httpServletRequest.getAttribute(Constants.MONITORING_START_TIME) != null) {
			requestsStatisticsManager.writeStatistics(RequestType.SOAP,
					moduleId.orElse(UNRECOGNIZED_SSMS_MODULE) + "-" + operation.orElse(UNRECOGNIZED_WSDL_OPERATION),
					(long) httpServletRequest.getAttribute(Constants.MONITORING_START_TIME), failed);
		}
	}

	@Override
	public boolean handleFault(SOAPMessageContext context) {
		if (requestsStatisticsManager.isEnabledSOAP()) {
			try {
				SOAPFault soapFault = context.getMessage().getSOAPBody().getFault();
				NodeList nodelist = soapFault.getDetail().getElementsByTagName(Constants.ERROR_CODE_TAG);
				if (nodelist != null && nodelist.getLength() == 1) {
					String errorCodeFromSoapResponse = ((Node) nodelist.item(0)).getValue();
					writeStatistics(context, errors.contains(errorCodeFromSoapResponse));
				}
			} catch (Exception e) {
				logger.warn("Error during soap response parsing", e);
			}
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
