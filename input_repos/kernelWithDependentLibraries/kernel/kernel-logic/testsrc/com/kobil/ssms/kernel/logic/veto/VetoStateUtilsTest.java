package com.kobil.ssms.kernel.logic.veto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Joachim Frank
 *
 */
public class VetoStateUtilsTest {

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void getHighestPriorityState_wrongUsage() throws Exception {
		
		// vetoActionElement is null
		try {
			VetoStateUtils.getHighestPriorityState(null);
			fail("Exception Expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", "vetoActionElement must not be null", e.getMessage());
		}
	}

	/**default value is PERMITTED
	 * @throws Exception
	 */
	@Test
	public void getHighestPriorityState_EmptyList() throws Exception {

		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		
		VetoState vetoState = VetoStateUtils.getHighestPriorityState(vetoActionElement);
		assertEquals(VetoState.PERMITTED, vetoState);
	}

	/**get highest priority of (PERMITTED)  is PERMITTED
	 * @throws Exception
	 */
	@Test
	public void getHighestPriorityState_OneElement() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		
		VetoState vetoState = VetoStateUtils.getHighestPriorityState(vetoActionElement);
		assertEquals(VetoState.PERMITTED, vetoState);
	}

	/**get highest priority of (PERMITTED, PERMITTED_WITH_COMMENT) is PERMITTED_WITH_COMMENT
	 * @throws Exception
	 */
	@Test
	public void getHighestPriorityState_PERMITTED__PERMITTED_WITH_COMMENT() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text3_2", "text3_1") );
		
		VetoState vetoState = VetoStateUtils.getHighestPriorityState(vetoActionElement);
		assertEquals(VetoState.PERMITTED_WITH_COMMENT, vetoState);
	}

	/**get highest priority of (PERMITTED_WITH_COMMENT, PROHIBITED) is PROHIBITED
	 * @throws Exception
	 */
	@Test
	public void getHighestPriorityState_PERMITTED_WITH_COMMENT__PROHIBITED() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		
		VetoState vetoState = VetoStateUtils.getHighestPriorityState(vetoActionElement);
		assertEquals(VetoState.PROHIBITED, vetoState);
	}

	/**get highest priority of (PERMITTED, PROHIBITED) is PROHIBITED
	 * @throws Exception
	 */
	@Test
	public void getHighestPriorityState_PERMITTED_PROHIBITED() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		
		VetoState vetoState = VetoStateUtils.getHighestPriorityState(vetoActionElement);
		assertEquals(VetoState.PROHIBITED, vetoState);
	}

	/**get highest priority of (PERMITTED, PROHIBITED, PERMITTED_WITH_COMMENT) is PROHIBITED
	 * @throws Exception
	 */
	@Test
	public void getHighestPriorityState_PERMITTED__PROHIBITED__PERMITTED_WITH_COMMENT() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text3_2", "text3_1") );
		
		VetoState vetoState = VetoStateUtils.getHighestPriorityState(vetoActionElement);
		assertEquals(VetoState.PROHIBITED, vetoState);
	}

	@Test
	public void isActionProhibited_wrongUsage() throws Exception {
		
		// vetoActionElement is null
		try {
			VetoStateUtils.isActionProhibited((VetoActionElement<?, VetoState>)null);
			fail("Exception Expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", "vetoActionElement must not be null", e.getMessage());
		}
	}

	/**default value is PERMITTED, which is not prohibited!
	 * @throws Exception
	 */
	@Test
	public void isActionProhibited_EmptyList() throws Exception {

		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");

		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	@Test
	public void isActionProhibited_PERMITTED() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		
		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	@Test
	public void isActionProhibited__PERMITTED_WITH_COMMENT() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text1_2", "text1_1") );
		
		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	@Test
	public void isActionProhibited_PROHIBITED() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text1_2", "text1_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	/**
	 * @throws Exception
	 */
	@Test
	public void isActionProhibited_PERMITTED__PERMITTED_WITH_COMMENT() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text3_2", "text3_1") );
		
		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	/**
	 * @throws Exception
	 */
	@Test
	public void isActionProhibited_PERMITTED_WITH_COMMENT__PROHIBITED() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	@Test
	public void isActionProhibited_PERMITTED_PROHIBITED() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	@Test
	public void isActionProhibited_PERMITTED__PROHIBITED__PERMITTED_WITH_COMMENT() throws Exception {
		VetoActionElement<String, VetoState> vetoActionElement = new VetoActionElement<String, VetoState>("1");
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		vetoActionElement.addRequirement( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text3_2", "text3_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetoActionElement));
	}

	@Test
	public void isActionProhibited_List_wrongUsage() throws Exception {
		
		// list is null
		try {
			VetoStateUtils.isActionProhibited((List<VetoRequirement<VetoState>>)null);
			fail("Exception Expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", "vetos must not be null", e.getMessage());
		}
	}

	/**default value is PERMITTED, which is not prohibited!
	 * @throws Exception
	 */
	@Test
	public void isActionProhibited_List_EmptyList() throws Exception {

		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();

		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List_PERMITTED() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add(new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1"));
		
		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List__PERMITTED_WITH_COMMENT() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add(new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text1_2", "text1_1"));
		
		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List_PROHIBITED() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text1_2", "text1_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List_PERMITTED__PERMITTED_WITH_COMMENT() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetos.add( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text3_2", "text3_1") );
		
		assertFalse("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List_PERMITTED_WITH_COMMENT__PROHIBITED() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text1_2", "text1_1") );
		vetos.add( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List_PERMITTED_PROHIBITED() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetos.add( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}

	@Test
	public void isActionProhibited_List_PERMITTED__PROHIBITED__PERMITTED_WITH_COMMENT() throws Exception {
		List<VetoRequirement<VetoState>> vetos = new ArrayList<VetoRequirement<VetoState>>();
		vetos.add( new VetoRequirement<VetoState>(VetoState.PERMITTED, "text1_2", "text1_1") );
		vetos.add( new VetoRequirement<VetoState>(VetoState.PROHIBITED, "text2_2", "text2_1") );
		vetos.add( new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, "text3_2", "text3_1") );
		
		assertTrue("wrong boolean", VetoStateUtils.isActionProhibited(vetos));
	}
}
