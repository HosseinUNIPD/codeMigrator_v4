package com.kobil.ssms.kernel.logic.settings.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Joachim Frank
 *
 */
public class JvmOptionsParserTest {
	
	private static final List<String> emptyList = new ArrayList<String>();

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();
	}

	@Test
	public void parse_JvmOptionsAreNull() throws Exception {
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		try {
			jvmOptionsParser.parse(null);
			fail("exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "jvmOptions must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void parse_JvmOptionsAreEmpty() throws Exception {
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		try {
			jvmOptionsParser.parse("");
			fail("exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "jvmOptions must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void parse_JvmOptionsAreBlank() throws Exception {
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		try {
			jvmOptionsParser.parse(" ");
			fail("exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "jvmOptions must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void parse_MinusD_SingleOption() throws Exception {
		String jvmOptions = "-Dkey1=value1";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("key1"), Arrays.asList("value1"));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusD_SingleOption_WithQuotes() throws Exception {
		String valueWithQuotes = "\"value1\"";
		String jvmOptions = "-Dkey1=" + valueWithQuotes;
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("key1"), Arrays.asList(valueWithQuotes));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusD_TwoOptions() throws Exception {
		String valueWithQuotes = "\"value1\"";
		String jvmOptions = "-Dkey1=" + valueWithQuotes + " -Dkey2=value2";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("key1", "key2"), Arrays.asList(valueWithQuotes, "value2"));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusD_SingleOptionWithPath() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=C:\\Daten\\SSMS\\installations\\290";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("SSMS_INSTALL"), Arrays.asList("C:\\Daten\\SSMS\\installations\\290"));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusD_TwoOptionsWithPath() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\"";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"),
				Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusD_TwoOptionsWithPathIncludingMinus() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\with-Minus\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\-MinusAtStart\\290\\home\"";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"),
				Arrays.asList("\"C:\\Daten\\SSMS\\with-Minus\\290\"", "\"C:\\Daten\\SSMS\\-MinusAtStart\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusD_TwoOptionsWithPathIncludingBlank() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\with Blank\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\ BlankAtStart\\290\\home\"";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"),
				Arrays.asList("\"C:\\Daten\\SSMS\\with Blank\\290\"", "\"C:\\Daten\\SSMS\\ BlankAtStart\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusX_SingleOption() throws Exception {
		String jvmOptions = "-Xms6144m";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("ms6144m"));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusX_TwoOptions() throws Exception {
		String jvmOptions = "-Xms6144m -XshowSettings:all";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("ms6144m", "showSettings:all"));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusX_TwoOptionsWithEqualsAndBlank() throws Exception {
		String jvmOptions = "-Xmaxjitcodesize=size -Xloggc:\"file name\"";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("maxjitcodesize=size", "loggc:\"file name\""));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusXX_SingleOption() throws Exception {
		String jvmOptions = "-XX:+UseG1GC";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), Arrays.asList("+UseG1GC"));
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusXX_TwoOptions() throws Exception {
		String jvmOptions = "-XX:+UseG1GC -XX:MaxGCPauseMillis=200";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=200"));
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusXX_TwoOptionsWithEqualsAndMinus() throws Exception {
		String jvmOptions = "-XX:+Use-G1GC -XX:MaxGCPause-Millis=200";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), Arrays.asList("+Use-G1GC", "MaxGCPause-Millis=200"));
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_MinusJavaAgent() throws Exception {
		String jvmOptions = "-javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), emptyList, emptyList);
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), emptyList);
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), emptyList);
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
	}

	@Test
	public void parse_All() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(),
				Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("ms6144m"));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=200"));
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
	}
	
	/**
	 * Invalid value -Dcom.sun.management.jmxremote ("=<value>" is missing!) will be ignored.
	 */
	@Test
	public void parse_ignoreInvalidValue() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Dcom.sun.management.jmxremote -Xms6144m -XX:+UseG1GC -XX:MaxGCPauseMillis=200";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays
				.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("ms6144m"));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(),
				Arrays.asList("+UseG1GC", "MaxGCPauseMillis=200"));
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	/**
	 * Unexpected value -agentpath:\"C:\\Program Files (x86)\\DynaTrace\\agent\\lib64\\dtagent.dll\"=name=MBLBNK_SSMS_IS,server=isapmcollt01.vakifbank.intra:9998 will be ignored.
	 */
	@Test
	public void parse_ignoreUnexpectedValue() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -agentpath:\"C:\\Program Files (x86)\\DynaTrace\\agent\\lib64\\dtagent.dll\"=name=MBLBNK_SSMS_IS,server=isapmcollt01.vakifbank.intra:9998 -Xms6144m -XX:+UseG1GC -XX:MaxGCPauseMillis=200";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays
				.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("ms6144m"));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(),
				Arrays.asList("+UseG1GC", "MaxGCPauseMillis=200"));
		validateParamsMinusJavaAgent(jvmOptionsContainer.getParamsMinusJavaAgent(), emptyList);
	}

	@Test
	public void parse_realLax() throws Exception {
		String jvmOptions = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Xmx8192m -Dcatalina.home=\"C:\\Daten\\SSMS\\installations\\290\\tomcat\" -Dcatalina.base=\"C:\\Daten\\SSMS\\installations\\290\\tomcat\" -Djava.endorsed.dirs=\"C:\\Daten\\SSMS\\installations\\290\\tomcat\\endorsed\" -Djava.io.tmpdir=\"C:\\Daten\\SSMS\\installations\\290\\tomcat\\temp\" -Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager -Djava.util.logging.config.file=\"C:\\Daten\\SSMS\\installations\\290\\tomcat\\conf\\logging.properties\" -Dorg.apache.tomcat.util.buf.UDecoder.ALLOW_ENCODED_SLASH=false -Dorg.apache.catalina.connector.CoyoteAdapter.ALLOW_BACKSLASH=false -Djavax.net.ssl.trustStore=\"C:\\Daten\\SSMS\\installations\\290\\jre\\lib\\security\\cacerts\" -Djavax.net.ssl.trustStorePassword=changeit";
		JvmOptionsParser jvmOptionsParser = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer = jvmOptionsParser.parse(jvmOptions);

		validateParamsMinusD(jvmOptionsContainer.getParamsMinusD(),
				Arrays.asList("SSMS_INSTALL", "SSMS_HOME","catalina.home", "catalina.base", "java.endorsed.dirs", "java.io.tmpdir", "java.util.logging.manager", "java.util.logging.config.file", "org.apache.tomcat.util.buf.UDecoder.ALLOW_ENCODED_SLASH", "org.apache.catalina.connector.CoyoteAdapter.ALLOW_BACKSLASH", "javax.net.ssl.trustStore", "javax.net.ssl.trustStorePassword"),
				Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\"","\"C:\\Daten\\SSMS\\installations\\290\\tomcat\"", "\"C:\\Daten\\SSMS\\installations\\290\\tomcat\"", "\"C:\\Daten\\SSMS\\installations\\290\\tomcat\\endorsed\"", "\"C:\\Daten\\SSMS\\installations\\290\\tomcat\\temp\"", "org.apache.juli.ClassLoaderLogManager", "\"C:\\Daten\\SSMS\\installations\\290\\tomcat\\conf\\logging.properties\"", "false", "false", "\"C:\\Daten\\SSMS\\installations\\290\\jre\\lib\\security\\cacerts\"", "changeit"));
		validateParamsMinusX(jvmOptionsContainer.getParamsMinusX(), Arrays.asList("ms6144m", "mx8192m"));
		validateParamsMinusXX(jvmOptionsContainer.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=200"));
	}

	private void validateParamsMinusX(List<String> paramsMinusX, List<String> values) {
		assertEquals("paramsMinusX has wrong size", values.size(), paramsMinusX.size());
		for (int i = 0; i < values.size(); i++) {
			assertEquals("wrong value", values.get(i), paramsMinusX.get(i));
		}
	}

	private void validateParamsMinusXX(List<String> paramsMinusXX, List<String> values) {
		assertEquals("paramsMinusXX has wrong size", values.size(), paramsMinusXX.size());
		for (int i = 0; i < values.size(); i++) {
			assertEquals("wrong value", values.get(i), paramsMinusXX.get(i));
		}
	}

	private void validateParamsMinusD(Map<String, String> params, List<String> keys, List<String> values) {
		assertEquals("wrong size of keys/values", keys.size(), values.size());
		int expectedSize = keys.size();
		assertEquals("map has wrong size", expectedSize, params.size());
		for (int i = 0; i < keys.size(); i++) {
			String key = keys.get(i);
			assertTrue("unknown key: " + key, params.containsKey(key));
			assertEquals("wrong value for key " + key, values.get(i), params.get(key));
		}
	}

	private void validateParamsMinusJavaAgent(List<String> paramsMinusJavaAgent, List<String> values) {
		assertEquals("paramsMinusJavaAgent has wrong size", values.size(), paramsMinusJavaAgent.size());
		for (int i = 0; i < values.size(); i++) {
			assertEquals("wrong value", values.get(i), paramsMinusJavaAgent.get(i));
		}
	}
}