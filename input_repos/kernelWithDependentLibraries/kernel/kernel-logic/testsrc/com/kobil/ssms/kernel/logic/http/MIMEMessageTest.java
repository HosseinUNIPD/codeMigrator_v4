package com.kobil.ssms.kernel.logic.http;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.codec.Base64;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class MIMEMessageTest {

	@Test
	public void testIndexOutOfBoundBug() throws MIMEException {
		String mimeMessage=Base64.encode("sdpofjksdpofjsodijafopisjf asoidjfsoaidjf aoisjdf oisdj foi".getBytes());
		MIMEMessage.parse(mimeMessage.getBytes());
	}

}
