package com.kobil.ssms.kernel.logic.logic.util;

import java.io.File;
import java.io.IOException;

import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

/**
 * 
 * @author tdesai
 *
 */
public class XPathReader {

	private File xmlFile;
	private Document xmlDocument;
	private XPath xPath;

	public XPathReader(File xmlFile) {
		this.xmlFile = xmlFile;
		initObjects();
	}

	private void initObjects() {
		try {
			xmlDocument = DocumentBuilderFactory.newInstance()
					.newDocumentBuilder().parse(xmlFile);
			xPath = XPathFactory.newInstance().newXPath();
		} catch (IOException ex) {
			throw new RuntimeException("Cannot read file : "
					+ xmlFile.getAbsolutePath(), ex);
		} catch (SAXException ex) {
			throw new RuntimeException("Cannot read file : "
					+ xmlFile.getAbsolutePath(), ex);
		} catch (ParserConfigurationException ex) {
			throw new RuntimeException("Cannot parse file : "
					+ xmlFile.getAbsolutePath(), ex);
		}
	}

	public Object read(String expression, QName returnType)
			throws RuntimeException {
		try {
			XPathExpression xPathExpression = xPath.compile(expression);
			return xPathExpression.evaluate(xmlDocument, returnType);
		} catch (XPathExpressionException ex) {
			throw new RuntimeException(
					"Cannot read expression[" + expression + "] from file : "
							+ xmlFile.getAbsolutePath(), ex);
		}
	}
}
