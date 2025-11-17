package com.kobil.ssms.kernel.logic.logic.util;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerFactoryConfigurationError;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 * common xml utilities
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class XMLUtils {

	/**
	 * serialize a xml tree into a string
	 * 
	 * @param node
	 * @return
	 * @throws TransformerFactoryConfigurationError
	 * @throws TransformerException
	 */
	public static String serializeXML(Node node)
			throws TransformerFactoryConfigurationError, TransformerException {
		return serializeXML(node, false, false);
	}
	
	public static String serializeXML(Node node, boolean indent, boolean setStandAloneYes)
			throws TransformerFactoryConfigurationError, TransformerException {
		Transformer transformer = TransformerFactory.newInstance()
				.newTransformer();
		transformer.setOutputProperty(OutputKeys.INDENT, indent ? "yes" : "no");
		transformer.setOutputProperty(OutputKeys.STANDALONE, setStandAloneYes ? "yes" : "no");
// Note: following code did not work;
		if (setStandAloneYes) {
			((Document)node).setXmlStandalone(true);
		}
		StreamResult result = new StreamResult(new StringWriter());
		transformer.transform(new DOMSource(node), result);
		return result.getWriter().toString();
	}	
	
	/**
	 * 
	 * @param xmlString
	 * @return
	 * @throws SAXException
	 * @throws ParserConfigurationException
	 * @throws IOException
	 */
	public static Document createDOMfromString(String xmlString) throws ParserConfigurationException, SAXException, IOException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = factory.newDocumentBuilder();
		return builder.parse(new InputSource(new StringReader(xmlString)));
	}	

}
