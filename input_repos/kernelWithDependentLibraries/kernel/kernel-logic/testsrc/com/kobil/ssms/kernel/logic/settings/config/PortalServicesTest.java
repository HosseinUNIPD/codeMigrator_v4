package com.kobil.ssms.kernel.logic.settings.config;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;

import org.junit.Test;

public class PortalServicesTest {

	@Test
	public void test() {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		PrintWriter writer = null;
		try {
			writer = new PrintWriter(baos);
			PortalServicesConfig portalServices = new PortalServicesConfig();
			portalServices.getPortals().put("portala", new PortalService("portala", "secreta", "blaBla"));
			portalServices.getPortals().put("portalb", new PortalService("portalb", "secretb", "blaBla"));

			JAXBContext jc;
			jc = JAXBContext.newInstance(PortalServicesConfig.class);

			Marshaller marshaller = jc.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			marshaller.setProperty(Marshaller.JAXB_FRAGMENT, Boolean.FALSE);

			marshaller.marshal(portalServices, writer);
			
			assertNotNull(baos.toByteArray());
			assertNotEquals("Must have marshaled to stream", 0, baos.toByteArray().length);
		} catch (JAXBException e) {
			fail(e.getMessage()); 
		} finally {
			if (writer != null) {
				writer.close();
			}
		}

	}

}
