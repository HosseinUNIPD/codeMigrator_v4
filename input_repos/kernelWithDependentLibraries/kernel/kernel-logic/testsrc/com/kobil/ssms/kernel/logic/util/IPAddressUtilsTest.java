package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;

/**
 * 
 * @author Tarana Desai
 *
 */
public class IPAddressUtilsTest {
	
	private static final String X_FORWARDED_FOR = "X-Forwarded-For";
	private static final String PROXY_CLIENT_IP = "Proxy-Client-IP";
	private static final String WL_PROXY_CLIENT_IP = "WL-Proxy-Client-IP";
	private static final String HTTP_X_FORWARDED_FOR = "HTTP_X_FORWARDED_FOR";
	private static final String HTTP_X_FORWARDED = "HTTP_X_FORWARDED";
	private static final String HTTP_X_CLUSTER_CLIENT_IP = "HTTP_X_CLUSTER_CLIENT_IP";
	private static final String HTTP_CLIENT_IP = "HTTP_CLIENT_IP";
	private static final String HTTP_FORWARDED_FOR = "HTTP_FORWARDED_FOR";
	private static final String HTTP_FORWARDED = "HTTP_FORWARDED";
	private static final String HTTP_VIA = "HTTP_VIA";
	private static final String REMOTE_ADDR = "REMOTE_ADDR";

	
	@Test
	public void isIPv4Address() {
		
		// Not valid IPs
		String ipAddress = null;
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));

		ipAddress = "";
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));

		ipAddress = "10.10.10";
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "10.10.10";
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "10.10.10.999";
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "a.a.a.a";
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "fe80::68c1:9440:e0a9:dc92%4";
		assertFalse("Must be not valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		// Valid IPs
		ipAddress = "127.0.0.1";
		assertTrue("Must be valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "0.0.0.0";
		assertTrue("Must be valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));			
		
		ipAddress = "255.255.255.0";
		assertTrue("Must be valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "255.255.255.255";
		assertTrue("Must be valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));		
		
		ipAddress = "169.254.220.146";
		assertTrue("Must be valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
		
		ipAddress = "10.0.1.3";
		assertTrue("Must be valid IPv4 Address", IPAddressUtils.isIPv4Address(ipAddress));
	}
	
	@Test
	public void isIPv6StdAddress() {
		
		// Not valid IPs
		String ipAddress = null;
		assertFalse("Must be not valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));

		ipAddress = "";
		assertFalse("Must be not valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));

		ipAddress = "10.10.10";
		assertFalse("Must be not valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));
		
		ipAddress = "fe80::68c1:9440:e0a9:dc92";
		assertFalse("Must be not valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));
		
		// valid IPs
		ipAddress = "2001:0db8:0000:0000:0000:ff00:0042:8329";
		assertTrue("Must be valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));
		
		ipAddress = "2001:db8:0:0:0:ff00:42:8329";
		assertTrue("Must be valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));
		
		ipAddress = "0000:0000:0000:0000:0000:0000:0000:0001";
		assertTrue("Must be valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));

		ipAddress = "0:0:0:0:0:0:0:1";
		assertTrue("Must be valid IPv6 standard Address", IPAddressUtils.isIPv6StdAddress(ipAddress));
	}
	
	@Test
	public void isIPv6HexCompressedAddress() {
		// Not valid IPs
		String ipAddress = null;
		assertFalse("Must be not valid IPv6 HexCompressed Address", IPAddressUtils.isIPv6HexCompressedAddress(ipAddress));

		ipAddress = "";
		assertFalse("Must be not valid IPv6 HexCompressed Address", IPAddressUtils.isIPv6HexCompressedAddress(ipAddress));

		ipAddress = "10.10.10";
		assertFalse("Must be not valid IPv6 HexCompressed Address", IPAddressUtils.isIPv6HexCompressedAddress(ipAddress));
		
		// valid IPs
		ipAddress = "fe80::68c1:9440:e0a9:dc92";
		assertTrue("Must be valid IPv6 HexCompressed Address", IPAddressUtils.isIPv6HexCompressedAddress(ipAddress));
		
		ipAddress = "fe80::64e1:c50a:c164:8387";
		assertTrue("Must be valid IPv6 HexCompressed Address", IPAddressUtils.isIPv6HexCompressedAddress(ipAddress));
		
		ipAddress = "::1";
		assertTrue("Must be valid IPv6 HexCompressed Address", IPAddressUtils.isIPv6HexCompressedAddress(ipAddress));
	}
	
	@Test
	public void isInetAddress() {
		
		// Not valid IPs
		String ipAddress = null;
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));

		ipAddress = "";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));

		ipAddress = "10.10.10";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "10.10.10";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "10.10.10.999";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "a.a.a.a";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "fe80::68c1:9440:e0a9:dg92%4";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		
		// Valid IPs
		ipAddress = "127.0.0.1";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "0.0.0.0";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));			
		
		ipAddress = "255.255.255.0";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "255.255.255.255";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));		
		
		ipAddress = "169.254.220.146";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "10.0.1.3";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "fe80:0:68c1:9440:e0a9:dc92";
		assertFalse("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "2001:0db8:0000:0000:0000:ff00:0042:8329";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "2001:db8:0:0:0:ff00:42:8329";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));

		ipAddress = "2001:db8:0:0:0:ff00:42:8329%63";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "0000:0000:0000:0000:0000:0000:0000:0001";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));

		ipAddress = "0:0:0:0:0:0:0:1";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "fe80::64e1:c50a:c164:8387";
		assertTrue("Must be valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "0000:0000:0000:0000:0000:0000:192.168.0.1";
		assertTrue("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
		
		ipAddress = "::1";
		assertTrue("Must be not valid InetAddress", IPAddressUtils.isInetAddress(ipAddress));
	}
	
	@Test
	public void getRemoteAddress() {
		String ipAddressIP4 = "192.168.152.100";
		String ipAddressIP4WithProxy = "192.168.152.100,192.168.152.105";
		String ipAddressIP4_another = "192.168.152.101";
		
		// check for null
		HttpServletRequest req = mock(HttpServletRequest.class);
		assertNull(IPAddressUtils.getRemoteAddress(req));
		
		// X_FORWARDED_FOR
		req = mock(HttpServletRequest.class);
		
		when(req.getHeader(X_FORWARDED_FOR)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		req = mock(HttpServletRequest.class);
		when(req.getHeader(X_FORWARDED_FOR)).thenReturn(ipAddressIP4WithProxy);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// PROXY_CLIENT_IP
		req = mock(HttpServletRequest.class);
		when(req.getHeader(PROXY_CLIENT_IP)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// WL_PROXY_CLIENT_IP
		req = mock(HttpServletRequest.class);
		when(req.getHeader(WL_PROXY_CLIENT_IP)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// HTTP_X_FORWARDED_FOR
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_X_FORWARDED_FOR)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// HTTP_X_FORWARDED
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_X_FORWARDED)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// HTTP_X_CLUSTER_CLIENT_IP
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_X_CLUSTER_CLIENT_IP)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));

		// HTTP_CLIENT_IP
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_CLIENT_IP)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));

		// HTTP_FORWARDED_FOR
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_FORWARDED_FOR)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));

		// HTTP_FORWARDED
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_FORWARDED)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));

		// HTTP_VIA
		req = mock(HttpServletRequest.class);
		when(req.getHeader(HTTP_VIA)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));

		// REMOTE_ADDR
		req = mock(HttpServletRequest.class);
		when(req.getHeader(REMOTE_ADDR)).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// WL_PROXY_CLIENT_IP & HTTP_X_FORWARDED_FOR - the highest priority comes first
		req = mock(HttpServletRequest.class);
		when(req.getHeader(WL_PROXY_CLIENT_IP)).thenReturn(ipAddressIP4);
		when(req.getHeader(HTTP_X_FORWARDED_FOR)).thenReturn(ipAddressIP4_another);
		when(req.getRemoteAddr()).thenReturn(ipAddressIP4_another);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
		
		// getRemoteAddr()
		req = mock(HttpServletRequest.class);
		when(req.getRemoteAddr()).thenReturn(ipAddressIP4);
		assertEquals(ipAddressIP4, IPAddressUtils.getRemoteAddress(req));
	}
}
