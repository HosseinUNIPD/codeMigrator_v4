package com.kobil.ssms.utilities;

import static org.junit.Assert.assertEquals;

import java.io.File;

import org.junit.Test;
import org.w3c.dom.Document;

import com.kobil.ssms.kernel.logic.util.XMLUtils;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class XMLUtilsTest {

	@Test
	public void testSerializeXMLNode() throws Exception {
		File file = new File("testdata/licencing/licence_6.xml");
		String xmlString = UnitTestUtils.readFileIntoString(file);
		xmlString=xmlString.replaceAll("\n", "");
		xmlString=xmlString.replaceAll("\r", "");
		Document document = XMLUtils.createDOMfromString(xmlString);
		assertEquals(xmlString,XMLUtils.serializeXML(document));
	}

	@Test
	public void testSerializeXMLNode_standaloneYes() throws Exception {
		File file = new File("testdata/licencing/licence_6_standaloneYes.xml");
		String xmlString = UnitTestUtils.readFileIntoString(file);
		xmlString=xmlString.replaceAll("\n", "");
		xmlString=xmlString.replaceAll("\r", "");
		Document document = XMLUtils.createDOMfromString(xmlString);
		assertEquals(xmlString,XMLUtils.serializeXML(document, false, true));
	}

}
