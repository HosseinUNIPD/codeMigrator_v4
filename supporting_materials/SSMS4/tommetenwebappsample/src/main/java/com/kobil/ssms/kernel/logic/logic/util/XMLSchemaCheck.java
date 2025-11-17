package com.kobil.ssms.kernel.logic.logic.util;

import java.io.IOException;
import java.io.InputStream;

import javax.xml.XMLConstants;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.logic.logic.exception.XMLException;

/**
 * This class loads a schema (xsd) file and validates the xml input data file.
 * 
 * @author Alberstadt
 * @author Christian Valentin
 *
 */
public class XMLSchemaCheck {

	private XMLSchemaCheck() {	
	}
	
	/**
	 * 
	 * @param xml document to check
	 * @param schemas : attention, if you have dependencies in your schemas, take care that
	 *                  the imported schemas are positioned in the array before the importing schemas.
	 * @throws SAXException 
	 * @throws IOException 
	 */
	public static void checkSchema(InputStream xmlSource, InputStream[] schemas) throws XMLException {
		
		assert(xmlSource != null);
		assert(schemas != null);
		assert(schemas.length > 0);
		
		StreamSource[] schemaSources = new StreamSource[schemas.length];
		
		for(int i = 0; i < schemas.length; i++) {
			schemaSources[i] = new StreamSource(schemas[i]);
		}
		
		Schema schema = null;
		SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		try {
			schema = factory.newSchema(schemaSources);
		} catch (SAXException e) {
			throw new XMLException("Creation of licence schemas failed.", e);
		}
		
		Validator validator = schema.newValidator();
		try {
			validator.validate(new SAXSource(new InputSource(xmlSource)));
		} catch (Exception e) {
			throw new XMLException("Validation of xml input failed.", e);
		} 
	}
	
//	/**
//	 * 
//	 * @param xml
//	 * @param schemas
//	 * @throws XMLException
//	 */
//	public static void checkSchema(Document xml, InputStream[] schemas) throws XMLException {
//		
//		assert(xml != null);
//		assert(schemas != null);
//		assert(schemas.length > 0);
//		
//		StreamSource[] schemaSources = new StreamSource[schemas.length];
//		
//		for(int i = 0; i < schemas.length; i++) {
//			schemaSources[i] = new StreamSource(schemas[i]);
//		}
//		
//		Schema schema = null;
//		SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
//		try {
//			schema = factory.newSchema(schemaSources);
//		} catch (SAXException e) {
//			throw new XMLException("Creation of licence schemas failed.", e);
//		}
//		
//		Validator validator = schema.newValidator();
//		try {
//			validator.validate(new DOMSource(xml));
//		} catch (Exception e) {
//			throw new XMLException("Validation of xml input failed.", e);
//		} 
//	}
}
