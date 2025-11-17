package com.kobil.ssms.kernel.logic.util;

import com.google.common.collect.Maps;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectUtilsTest {

	@Test
	public void copyObjects_simple_success() throws IllegalAccessException {

		PortalServicesConfig source = new PortalServicesConfig();
		source.setAuthenticationRequired(true);

		Map<String, PortalService> portalMap = Maps.newHashMap();
		portalMap.put("portal1", new PortalService.Builder()
				.portalId("portal1")
				.comments("comment1")
				.build());
		source.setPortals(portalMap);

		PortalServicesConfig dest = new PortalServicesConfig();
		ObjectUtils.copyObjects(source, dest);

		assertTrue("dest class does not identical with source", dest.isAuthenticationRequired());
		assertEquals("dest class does not identical with source", 1, dest.getPortals().size());
		assertTrue("dest class does not identical with source", dest.getPortals().containsKey("portal1"));
		assertTrue("dest class does not identical with source", dest.getPortals().values().iterator().next()
				.getComments().equalsIgnoreCase("comment1"));
	}

	@Test
	public void copyObjects_success() throws NoSuchFieldException, IllegalAccessException {
		B source = new B();

		source.setA(1);
		source.setB("b");
		source.setC(Maps.newHashMap());
		source.setD(2);

		C dest = new C();
		ObjectUtils.copyObjects(source, dest);

		assertEquals("int field can not copied", source.getA(), dest.getA());
		assertEquals("String field can not copied", source.getB(), dest.getB());
		assertNull("transient field copied", dest.getC());

		assertEquals("", source.getD(), dest.getD());
		assertNotEquals("final field copied", source.getF(), dest.getF());
	}

	@Test
	public void compareObjectsContainsList_success() throws NoSuchFieldException, IllegalAccessException {
		Y oldConfig = new Y();
		oldConfig.setConfigName("oldConfig");
		oldConfig.setActive(true);

		Y newConfig = new Y();
		newConfig.setConfigName("newConfig");
		newConfig.setActive(true);

		List<Y> oldlist = new ArrayList<>();
		oldlist.add(oldConfig);

		List<Y> newlist = new ArrayList<>();
		newlist.add(newConfig);

		Z oldObject = new Z();
		oldObject.setList(oldlist);

		Z newObject = new Z();
		newObject.setList(newlist);

		String result = ObjectUtils.compareObjectsContainsList(oldObject, newObject);
		assertEquals(
				"list: new=[Y{configName='newConfig', active=true}], old=[Y{configName='oldConfig', active=true}];  ",
				result);

		String resultWrong = ObjectUtils.compareObjects(oldObject, newObject);
		assertNotEquals(
				"list: new=[Y{configName='newConfig', active=true}], old=[Y{configName='oldConfig', active=true}];  ",
				resultWrong);
	}

	static class C extends B { }

	static class B extends A {
		private int d;
		private final String f;

		B() {
			this.f = getClass().getCanonicalName();
		}

		public int getD() {
			return d;
		}

		public void setD(int d) {
			this.d = d;
		}

		public String getF() {
			return f;
		}
	}

	static class A {
		private int a;
		private String b;
		private transient Map<String, String> c;

		public int getA() {
			return a;
		}

		public void setA(int a) {
			this.a = a;
		}

		public String getB() {
			return b;
		}

		public void setB(String b) {
			this.b = b;
		}

		public Map<String, String> getC() {
			return c;
		}

		public void setC(Map<String, String> c) {
			this.c = c;
		}
	}

	static class Z {

		private List<Y> list;

		public List<Y> getList() {
			return list;
		}

		public void setList(List<Y> list) {
			this.list = list;
		}

		@Override
		public String toString() {
			return "Z{" + "list=" + list + '}';
		}
	}

	static class Y {
		private String configName;
		private boolean active;

		public String getConfigName() {
			return configName;
		}

		public void setConfigName(String configName) {
			this.configName = configName;
		}

		public boolean isActive() {
			return active;
		}

		public void setActive(boolean active) {
			this.active = active;
		}

		@Override
		public String toString() {
			return "Y{" + "configName='" + configName + '\'' + ", active=" + active + '}';
		}
	}
}
