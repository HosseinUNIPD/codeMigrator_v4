package com.kobil.ssms.kernel.logic.licencing;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import junit.framework.TestCase;

/**
 * 
 * @author Christian Valentin
 *
 */
public class LicenceComponentTest extends TestCase {

	public void testObjectCreation() throws IOException, SAXException, ParserConfigurationException {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		Document doc = dbf.newDocumentBuilder().parse(
				new FileInputStream(new File("testdata/licencing/licence_6.xml")));
		
		List<LicenceComponent> components = LicenceUtils.getComponentList(doc);

		LicenceComponent infoObject = components.get(0);
		RestrictionInfoObject[] restrictions = infoObject.getRestrictions();

		assertEquals("som", infoObject.getComponentID());

		assertEquals(1, restrictions.length);
		assertEquals("assignedTokens", restrictions[0].getRestrictionName());
		

//		infoObject = new LicenceComponentInfoObject(components.get(1));
//		restrictions = infoObject.getRestrictions();
//
//		assertEquals("um", infoObject.getID());
//		assertEquals(1, restrictions.size());
//		assertEquals("maxDevices", restrictions.get(0).getRestrictionName());
		
		 
	}
}
