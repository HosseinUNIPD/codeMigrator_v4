package com.kobil.ssms.utilities;

import static org.junit.Assert.assertEquals;

import java.io.File;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import com.kobil.ssms.kernel.logic.logic.util.XMLUtils;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Manuel Hartl / Joachim Frank
 *
 */
public class XMLUtilsTest {

	@Test
	public void serializeXML() throws Exception {
		File file = new File("testdata/licencing/licence_6.xml");
		String xmlString = UnitTestUtils.readFileIntoString(file);
		xmlString = xmlString.replaceAll("\n", "");
		xmlString = xmlString.replaceAll("\r", "");
		Document document = XMLUtils.createDOMfromString(xmlString);
		Assertions.assertEquals(xmlString, XMLUtils.serializeXML(document));
	}

	@Test
	public void serializeXML_standaloneYes() throws Exception {
		File file = new File("testdata/licencing/licence_6_standaloneYes.xml");
		String xmlString = UnitTestUtils.readFileIntoString(file);
		xmlString = xmlString.replaceAll("\n", "");
		xmlString = xmlString.replaceAll("\r", "");
		Document document = XMLUtils.createDOMfromString(xmlString);
		Assertions.assertEquals(xmlString, XMLUtils.serializeXML(document, false, true));
	}
}
