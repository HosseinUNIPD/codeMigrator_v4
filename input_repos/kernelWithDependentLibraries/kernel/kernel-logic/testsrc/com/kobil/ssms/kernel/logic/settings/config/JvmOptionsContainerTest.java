package com.kobil.ssms.kernel.logic.settings.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
public class JvmOptionsContainerTest {
	
	private static final List<String> EMPTY_LIST = new ArrayList<String>();

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();
	}

	@Test
	public void compare_inputsAreEqual() throws Exception {
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertTrue("jvmOptionsContainer are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentNumberMinusD() throws Exception {
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentMinusD() throws Exception {
		String diff = "292";
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\" + diff + "\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\" + diff + "\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentNumberMinusX() throws Exception {
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentMinusX() throws Exception {
		String diff = "8002";
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx" + diff + "m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx" + diff + "m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentNumberMinusXX() throws Exception {
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentMinusXX() throws Exception {
		String diff = "202";
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=" + diff + " -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);
	
		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
	
		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=" + diff));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentNumberMinusJavaAgent() throws Exception {
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);

		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));

		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), EMPTY_LIST);
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
	}

	@Test
	public void compare_differentMinusJavaAgent() throws Exception {
		String diff = "9092";
		String jvmOptions1 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		String jvmOptions2 = "-DSSMS_INSTALL=\"C:\\Daten\\SSMS\\installations\\290\" -DSSMS_HOME=\"C:\\Daten\\SSMS\\installations\\290\\home\" -Xms6144m -Xmx8000m -XX:+UseG1GC -XX:MaxGCPauseMillis=201 -javaagent:SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=" + diff + ":SSMS_INSTALL/prometheus/prometheus-exporter.yml";
		JvmOptionsParser jvmOptionsParser1 = new JvmOptionsParser();
		JvmOptionsParser jvmOptionsParser2 = new JvmOptionsParser();
		JvmOptionsContainer jvmOptionsContainer1 = jvmOptionsParser1.parse(jvmOptions1);
		JvmOptionsContainer jvmOptionsContainer2 = jvmOptionsParser2.parse(jvmOptions2);
	
		validateParamsMinusD(jvmOptionsContainer1.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer1.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer1.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer1.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=9099:SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
	
		validateParamsMinusD(jvmOptionsContainer2.getParamsMinusD(), Arrays.asList("SSMS_INSTALL", "SSMS_HOME"), Arrays.asList("\"C:\\Daten\\SSMS\\installations\\290\"", "\"C:\\Daten\\SSMS\\installations\\290\\home\""));
		validateParamsMinusX(jvmOptionsContainer2.getParamsMinusX(), Arrays.asList("ms6144m", "mx8000m"));
		validateParamsMinusXX(jvmOptionsContainer2.getParamsMinusXX(), Arrays.asList("+UseG1GC", "MaxGCPauseMillis=201"));
		validateParamsMinusJavaAgent(jvmOptionsContainer2.getParamsMinusJavaAgent(), Arrays.asList("SSMS_INSTALL/prometheus/jmx_prometheus_javaagent-0.13.0.jar=" + diff + ":SSMS_INSTALL/prometheus/prometheus-exporter.yml"));
		
		assertFalse("jvmOptionsContainers are different", jvmOptionsContainer1.equals(jvmOptionsContainer2));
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