package com.kobil.ssms.kernel.logic.logic.licencing;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.PublicKey;
import java.security.SignatureException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.security.auth.x500.X500Principal;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.logic.logic.exception.XMLException;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceDifference.Grade;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.ssms.kernel.logic.logic.util.XMLSchemaCheck;

/**
 * 
 * @author Christian Valentin
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class LicenceUtils {
	private static final Logger logger = LogManager.getLogger(LicenceUtils.class);

	private static final String XPATH_COMPONENT = "/licence/products/product[@id='ssms']/components/component";

	private static final String TAG_SIGNATURE = "Signature";

	private static final String RES_XSD_2 = "licence1.xsd";
	private static final String RES_XSD_1 = "licence.xsd";

	/**
	 * checks the xml file vs xsd schemas (fixed as resource in the jar)
	 * @param xmlStream
	 * @throws XMLException
	 */
	public static void checkLicenceSchema(InputStream xmlStream) throws XMLException {

		InputStream s = null;
		InputStream t = null;

		try {
			s = LicenceUtils.class.getResourceAsStream(RES_XSD_1);
			assert s != null : RES_XSD_1 + " == null";

			t = LicenceUtils.class.getResourceAsStream(RES_XSD_2);
			assert t != null : RES_XSD_2 + " == null";

			InputStream schemaStreams[] = { t, s };

			XMLSchemaCheck.checkSchema(xmlStream, schemaStreams);
		} finally {
			StreamUtils.close(s);
			StreamUtils.close(t);
		}
	}

	/**
	 * This method is used to verify the licence signature. It check for
	 * issuerDN and serial number in signed licence file and customer's
	 * certificate and if any of this is not equal, it return false.
	 * 
	 * @param pubKey
	 *
	 * @param licenceInputStream
	 *            InputStream object referring to signed licence file
	 * @return boolean
	 * 
	 */
	public static boolean verifySignature(final PublicKey pubKey, final InputStream licenceInputStream)
			throws LicenceException {

		try {
			XMLSignatureFactory fac = XMLSignatureFactory.getInstance("DOM");

			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();

			dbf.setNamespaceAware(true);

			Document doc = dbf.newDocumentBuilder().parse(licenceInputStream);

			// Find Signature element.
			NodeList nl = doc.getElementsByTagNameNS(XMLSignature.XMLNS, TAG_SIGNATURE);
			if (nl.getLength() == 0) {
				throw new LicenceException("Cannot find Signature element");
			}

			// Create a DOMValidateContext and specify a KeySelector
			// and document context.
			DOMValidateContext valContext = new DOMValidateContext(pubKey, nl.item(0));

			// Unmarshal the XMLSignature.
			XMLSignature signature = fac.unmarshalXMLSignature(valContext);

			// here I use a nasty trick...
			// IAIK does not catch the bad padding exception and interpret it as
			// a wrong signature verification
			// IAIK should catch and return false, as the XMLSignature
			// verification algorithm relies on this
			// behavior. Maybe we'll be able to remove it, if IAIK is updated.
			try {
				return signature.validate(valContext);
			} catch (XMLSignatureException e) {
				if (e.getCause() instanceof SignatureException) {
					return false;
				} else {
					throw e;
				}
			}
		} catch (MarshalException e) {
			throw new LicenceException("Exception during unmarshal XML Signature." + e.getMessage(), e);
		} catch (XMLSignatureException e) {
			throw new LicenceException("Exception during verifing XML Signature." + e.getMessage(), e);
		} catch (FileNotFoundException e) {
			throw new LicenceException("Cannot find Licence file." + e.getMessage(), e);
		} catch (SAXException e) {
			throw new LicenceException("Licence file is not valid." + e.getMessage(), e);
		} catch (IOException e) {
			throw new LicenceException("Cannot open licence file." + e.getMessage(), e);
		} catch (ParserConfigurationException e) {
			throw new LicenceException("Cannot open licence file." + e.getMessage(), e);
		}
	}

	/**
	 * This method is used to verify the licence's customer information with
	 * customer certificate. It check for issuerDN and serial number in signed
	 * licence file and customer's certificate and if any of this is not equal,
	 * it return false.
	 * 
	 * @param cert
	 *            X509Certificate object
	 * @param licenceInputStream
	 *            InputStream object referring to signed licence file
	 * @return boolean
	 * 
	 */
	public static boolean verifyCustomer(final X509Certificate cert, final InputStream licenceInputStream)
			throws LicenceException {

		try {
			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();

			dbf.setNamespaceAware(true);

			Document doc = dbf.newDocumentBuilder().parse(licenceInputStream);

			// validate issuerdn element.
			NodeList issuerDN = doc.getElementsByTagName("issuerdn");
			if (issuerDN.getLength() == 0) {
				throw new LicenceException("Cannot find issuerDN in licence file");
			}

			// validate issuerserial element.
			NodeList issuerserial = doc.getElementsByTagName("issuerserial");
			if (issuerserial.getLength() == 0) {
				throw new LicenceException("Cannot find issuerserial in licence file");
			}

			BigInteger sIssuerSerial = new BigInteger(((Element) (issuerserial.item(0))).getTextContent());
			X500Principal issuerPrincipal = new X500Principal(((Element) (issuerDN.item(0))).getTextContent());

			if (!cert.getIssuerX500Principal().equals(issuerPrincipal) || !cert.getSerialNumber().equals(sIssuerSerial)) {
				logger.warn("Licence check failed: Mismatch of customer: expected issuer=" + cert.getIssuerX500Principal() + "; expected serial number=" + cert.getSerialNumber() +
						"; found issuer=" + issuerPrincipal + "; found serial number=" + sIssuerSerial);
				return false;
			}

		} catch (FileNotFoundException e) {
			throw new LicenceException("Customer CA certificate file not found." + e.getMessage(), e);
		} catch (SAXException e) {
			throw new LicenceException("Licence file is not valid." + e.getMessage(), e);
		} catch (IOException e) {
			throw new LicenceException("Cannot open licence file." + e.getMessage(), e);
		} catch (ParserConfigurationException e) {
			throw new LicenceException("Cannot open licence file." + e.getMessage(), e);
		}
		return true;
	}

	/**
	 * This method is used to verify the licence signature.
	 * 
	 * @param cert
	 *            X509Certificate object
	 * @param licenceInputStream
	 *            InputStream object referring to signed licence file
	 * @return boolean
	 * 
	 */
	static boolean verifySignature(final X509Certificate cert, final InputStream licenceInputStream)
			throws LicenceException {

		return verifySignature(cert.getPublicKey(), licenceInputStream);
	}

	
	/**
	 * calculate the grade of a set of differences
	 * @param differences
	 * @return
	 */
	static Grade calculateGradeOfDifferencesSet(Collection<LicenceDifference> differences) {
		assert differences != null;
		assert differences.size() >= 1;
		Grade result = null;
		for (LicenceDifference difference : differences) {
			if (result == null) {
				result = difference.getChangeGrade();
				continue;
			}
			if (result != difference.getChangeGrade()) {
				result = Grade.MIXED;
				return result;
			}
		}
		assert result != null;
		return result;
	}

	/**
	 * 
	 * @param componentID
	 * @param grade
	 * @return
	 */
	static LicenceDifference getCompleteChangedModuleDifferenceObject(String componentID, Grade grade) {

		LicenceDifference result = new LicenceDifference(componentID);
		result.setChangeGrade(grade);
		return result;
	}

	/**
	 * 
	 * @param restrictionID
	 * @param changedValue
	 * @param grade
	 * @return
	 */
	static LicenceDifference getCompleteChangedRestrictionDifference(String restrictionID, String changedValue,
			Grade grade) {

		LicenceDifference result = new LicenceDifference(restrictionID);
		switch (grade) {
		case UPGRADE:
			result.setOldValue("N/A");
			result.setNewValue(changedValue);
			result.setChangeGrade(grade);
			break;
		case DOWNGRADE:
			result.setNewValue("N/A");
			result.setOldValue(changedValue);
			result.setChangeGrade(grade);
			break;
		case MIXED:
			// nothing to do
			break;
		}

		return result;
	}

	/**
	 * 
	 * @param licence
	 * @return
	 * @throws LicenceException 
	 */
	static List<LicenceComponent> getComponentList(Node licence) throws IOException {

		XPath xPath = XPathFactory.newInstance().newXPath();

		List<LicenceComponent> result = new ArrayList<LicenceComponent>();

		try {
			NodeList nodes = (NodeList) xPath.evaluate(XPATH_COMPONENT, licence, XPathConstants.NODESET);
			if (nodes != null) {
				for (int i = 0; i < nodes.getLength(); i++) {
					result.add(new LicenceComponent(nodes.item(i)));
				}
			}
		} catch (XPathExpressionException e) {
			throw new IOException(e.getMessage(), e);
		}
		return result;
	}

}
