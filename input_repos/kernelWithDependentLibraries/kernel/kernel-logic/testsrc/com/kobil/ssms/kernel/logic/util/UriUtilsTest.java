package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;

import java.net.URL;

import org.junit.Test;

public class UriUtilsTest {

	@Test
	public void encode_String_noEncodableChars() throws Exception {
		String test = "http://host:80/some/path/to/file.exe?query1&query2=1#fragment";
		assertEquals(test, UriUtils.encode(test));
	}

	@Test
	public void encode_String_encodableChars() throws Exception {
		// spaces and umlauts need to be encoded
		// in query, extra "equals" needs to be encoded
		// in fragment, extra # needs to be encoded
		String test = "http://host:80/spaces here/and umläuts/file.php?query=1=2#fragm#ent";
		assertEquals("http://host:80/spaces%20here/and%20uml%C3%A4uts/file.php?query=1%3D2#fragm%23ent",
				UriUtils.encode(test));
	}

	@Test
	public void encode_String_escapedChars() throws Exception {
		// Already escaped characters shouldn't be escaped again
		// lower case hex notation should be converted to upper case
		// Additional forbidden characters should be encoded (see above)
		String test = "http://host:80/escaped%20spaces%20here/and uml%c3%A4uts/file.php?query=1%3d=2#fragm%23#ent";
		assertEquals("http://host:80/escaped%20spaces%20here/and%20uml%C3%A4uts/file.php?query=1%3D%3D2#fragm%23%23ent",
				UriUtils.encode(test));
	}


	@Test
	public void encode_URL_noEncodableChars() throws Exception {
		URL test = new URL("http://host:80/some/path/to/file.exe?query1&query2=1#fragment");
		assertEquals(test.toString(), UriUtils.encode(test).toString());
	}

	@Test
	public void encode_URL_encodableChars() throws Exception {
		// spaces and umlauts need to be encoded
		// in query, extra "equals" needs to be encoded
		// in fragment, extra # needs to be encoded
		URL test = new URL("http://host:80/spaces here/and umläuts/file.php?query=1=2#fragm#ent");
		assertEquals("http://host:80/spaces%20here/and%20uml%C3%A4uts/file.php?query=1%3D2#fragm%23ent",
				UriUtils.encode(test).toString());
	}

	@Test
	public void encode_URL_escapedChars() throws Exception {
		// Already escaped characters shouldn't be escaped again
		// lower case hex notation should be converted to upper case
		// Additional forbidden characters should be encoded (see above)
		URL test = new URL(
				"http://host:80/escaped%20spaces%20here/and uml%c3%A4uts/file.php?query=1%3d=2#fragm%23#ent");
		assertEquals("http://host:80/escaped%20spaces%20here/and%20uml%C3%A4uts/file.php?query=1%3D%3D2#fragm%23%23ent",
				UriUtils.encode(test).toString());
	}

	@Test
	public void encodePath_noEncodableChars() throws Exception {
		String testPath = "/some/test/path/to/file.exe";
		assertEquals(testPath, UriUtils.encodePath(testPath));
	}

	@Test
	public void encodePath_encodableChars() throws Exception {
		assertEquals("/spaces%20here/%3F/and/other.php", UriUtils.encodePath("/spaces here/?/and/other.php"));
	}

	@Test
	public void encodePath_escapedChars() throws Exception {
		assertEquals("/spaces%20here/%3F/and/other.php", UriUtils.encodePath("/spaces%20here/?/and/other.php"));
	}

	@Test
	public void encodeFragment_noEncodableChars() throws Exception {
		String testFragment = "test123?2";
		assertEquals(testFragment, UriUtils.encodeFragment(testFragment));
	}

	@Test
	public void encodeFragment_encodableChars() throws Exception {
		assertEquals("test1%232%20test", UriUtils.encodeFragment("test1#2 test"));
	}

	@Test
	public void encodeFragment_escapedChars() throws Exception {
		assertEquals("test1%23%232%20%20test", UriUtils.encodeFragment("test1%23#2%20 test"));
	}

	@Test
	public void encodeQuery_noEncodableChars() throws Exception {
		String testQuery = "test=1&test2=test2";
		assertEquals(testQuery, UriUtils.encodeQuery(testQuery));
	}

	@Test
	public void encodeQuery_encodableChars() throws Exception {
		assertEquals("test=1%3D2&test2=test%202", UriUtils.encodeQuery("test=1=2&test2=test 2"));
	}

	@Test
	public void encodeQuery_escapedChars() throws Exception {
		assertEquals("test=1%3D+%3D2&test2=test%202", UriUtils.encodeQuery("test=1%3d+=2&test2=test 2"));
	}

	@Test
	public void encodeQuery_noValueParam() throws Exception {
		String testQuery = "test=1&test2&test3=1";
		assertEquals(testQuery, UriUtils.encodeQuery(testQuery));
	}
	
	@Test
	public void absServerEncoding_spaces() throws Exception {
		assertEquals("https://es005k.eco.kobil.com/address%20book/test%20test", UriUtils.encode("https://es005k.eco.kobil.com/address book/test test"));
	}
}
