package com.kobil.ssms.kernel.logic.logic.util;

import java.io.*;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerFactoryConfigurationError;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * 
 * @author Simon Kulessa
 *
 */
public class XmlDocumentUtils {

	private static final String UTF_8 = "UTF-8";

	private XmlDocumentUtils() {
	}

	public static Node getNode(Document document, String expression)
			throws XPathExpressionException {

		XPath xpath = XPathFactory.newInstance().newXPath();
		return (Node) xpath.evaluate(expression, document, XPathConstants.NODE);
	}
	
	public static NodeList getNodeList(Document document, String expression)
			throws XPathExpressionException {

		XPath xpath = XPathFactory.newInstance().newXPath();
		return (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
	}

	public static void setAttribute(Node node, String name, String value) {

		for (int i = 0; i < node.getAttributes().getLength(); i++) {
			
			Node n = node.getAttributes().item(i);
			if (n.getNodeName().equalsIgnoreCase(name)) {
				n.setNodeValue(value);
				return;
			}
		}
	}

	public static String getAttribute(Node node, String name) {

		for (int i = 0; i < node.getAttributes().getLength(); i++) {

			Node n = node.getAttributes().item(i);
			if (n.getNodeName().equalsIgnoreCase(name)) {
				return n.getNodeValue();
			}
		}

		return null;
	}

	/**
	 * Adds a new attribute. If an attribute with that name is already present in the element, its value is changed to be that of the value parameter.
	 * 
	 * @param node
	 * 			the attribute will be added to this node
	 * @param name
	 * 			attribute name
	 * @param value
	 * 			attribute value
	 */
	public static void addAttribute(Node node, String name, String value) {

		Element element = (Element) node;
		element.setAttribute(name, value);

	}

	/**
	 * Removes an attribute by name. If no attribute with this name is found, this method has no effect. 
	 * 
	 * @param node
	 * 			the attribute will be removed from this node
	 * @param name
	 * 			attribute name
	 */
	public static void removeAttribute(Node node, String name) {

		Element element = (Element) node;
		element.removeAttribute(name);

	}
	
	public static Node getSingleNode(Document document, String expression) 
					throws XPathExpressionException {

		XPath xpath = XPathFactory.newInstance().newXPath();
		NodeList nodeList = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
		switch (nodeList.getLength()) {
			case 0:
				return null;
			case 1:
				return nodeList.item(0);
			default:
				throw new XPathExpressionException("Multiple entries found");
		}
	}

	public static Node retrieveNode(Document document, String expression) 
			throws XPathExpressionException {

		Node node = getSingleNode(document, expression);
		if (node == null) {
			throw new XPathExpressionException("No entry was found");
		}

		return node;
	}

	public static Document readXmlWithoutComments(File source) throws ParserConfigurationException, SAXException, IOException {

		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setIgnoringComments(true);

		DocumentBuilder builder = factory.newDocumentBuilder();
		Document document = builder.parse(source);
		
		return document;
	}
	
	public static void writeDocumentAsXml(Document document, File dest) 
			throws TransformerFactoryConfigurationError, 
			       TransformerException {
		
        Result result = new StreamResult(dest);

        Transformer xformer = createTransformer(false);

        Source source = new DOMSource(document);
        xformer.transform(source, result);
	}

	public static void writeDocumentAsXml(Document document, OutputStream dest)
			throws TransformerFactoryConfigurationError,
			TransformerException {

		Result result = new StreamResult(dest);

		Transformer xformer = createTransformer(false);

		Source source = new DOMSource(document);
		xformer.transform(source, result);
	}

	/**
	 * Converts a document (here: sun-jaxws.xml) to an input stream
	 *
	 * @param document	document
	 * @return			input stream
	 *
	 * @throws TransformerFactoryConfigurationError
	 * @throws TransformerException 
	 */
	public static InputStream convertDocumentToInputStream(Document document) throws TransformerFactoryConfigurationError, TransformerException {
        return convertDocumentToInputStream(document, false);
	}

	/**
	 * Converts a document (here: sun-jaxws.xml) to an input stream
	 *
	 * @param document	document
	 * @param setStandAloneYes if true "standalone=yes" will get written into the xml-declaration
	 * @return			input stream
	 *
	 * @throws TransformerFactoryConfigurationError
	 * @throws TransformerException
	 */
	public static InputStream convertDocumentToInputStream(Document document, boolean setStandAloneYes) throws TransformerFactoryConfigurationError, TransformerException {
		
		if (setStandAloneYes) {
			document.setXmlStandalone(true);
		}
		
		StringWriter writer = new StringWriter();
        Result result = new StreamResult(writer);

        Transformer xformer = createTransformer(setStandAloneYes);

        Source source = new DOMSource(document);
        xformer.transform(source, result);

        return new ByteArrayInputStream(writer.toString().getBytes(StandardCharsets.UTF_8));
	}

	private static Transformer createTransformer(boolean setStandAloneYes) throws TransformerConfigurationException, TransformerFactoryConfigurationError {

		Transformer xformer = TransformerFactory.newInstance().newTransformer();
        xformer.setOutputProperty(OutputKeys.INDENT, "yes");
        xformer.setOutputProperty(OutputKeys.STANDALONE, setStandAloneYes ? "yes" : "no"); // TODO is this necessary; in com.kobil.ssms.kernel.logic.util.XMLUtils it seems to be required
        xformer.setOutputProperty(OutputKeys.ENCODING, UTF_8);
		return xformer;
	}
}
