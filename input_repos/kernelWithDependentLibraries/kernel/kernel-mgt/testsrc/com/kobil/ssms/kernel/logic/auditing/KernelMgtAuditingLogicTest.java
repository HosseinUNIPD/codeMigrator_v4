package com.kobil.ssms.kernel.logic.auditing;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.test.MyLogEntry;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.test.MyLogger;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link KernelMgtAuditingLogic}.
 * 
 * @authorJoachim Frank
 *
 */
public class KernelMgtAuditingLogicTest {
	MyLogger myLogger = new MyLogger("mylogger");

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		myLogger.reset();
	}

	@SuppressWarnings("unchecked")
	@Test
	public void parseAuditFilter_FilterStringIsNull() throws Exception {
		String filterString = null;
		Object[] objs = new Object[] {filterString};
		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();

		Method method = ReflectionUtils.makeMethodVisible(KernelMgtAuditingLogic.class, "parseAuditFilter", new Class[] { String.class });
		Set<Integer> auditFilters = (Set<Integer>) method.invoke(kernelMgtAuditingLogic, objs);

		assertEquals("auditFilters must be empty", 0, auditFilters.size());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void parseAuditFilter_FilterStringIsEmpty() throws Exception {
		String filterString = "";
		Object[] objs = new Object[] {filterString};
		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();

		Method method = ReflectionUtils.makeMethodVisible(KernelMgtAuditingLogic.class, "parseAuditFilter", new Class[] { String.class });
		Set<Integer> auditFilters = (Set<Integer>) method.invoke(kernelMgtAuditingLogic, objs);

		assertEquals("auditFilters must be empty", 0, auditFilters.size());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void parseAuditFilter_FilterStringIsBlank() throws Exception {
		String filterString = " ";
		Object[] objs = new Object[] {filterString};
		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();

		Method method = ReflectionUtils.makeMethodVisible(KernelMgtAuditingLogic.class, "parseAuditFilter", new Class[] { String.class });
		Set<Integer> auditFilters = (Set<Integer>) method.invoke(kernelMgtAuditingLogic, objs);

		assertEquals("auditFilters must be empty", 0, auditFilters.size());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void parseAuditFilter_FilterNotWithinAvailableAuditingActions() throws Exception {
		String filterString = KernelAuditingAction.SSMSLOGOUT.name();
		Object[] objs = new Object[] {filterString};
		KernelMgtAuditingLogic kernelMgtAuditingLogic = setupKernelMgtAuditingLogicWithAvailableAuditingActions(Arrays.asList(KernelAuditingAction.SSMSLOGIN, KernelAuditingAction.SSMSACTIVATE)); // filterString is not contained!

		Method method = ReflectionUtils.makeMethodVisible(KernelMgtAuditingLogic.class, "parseAuditFilter", new Class[] { String.class });
		Set<Integer> auditFilters = (Set<Integer>) method.invoke(kernelMgtAuditingLogic, objs);

		assertEquals("auditFilters must be empty", 0, auditFilters.size());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void parseAuditFilter_FilterConveredByAvailableAuditingActions() throws Exception {
		String filterString = KernelAuditingAction.SSMSLOGOUT.name();
		Object[] objs = new Object[] {filterString};
		KernelMgtAuditingLogic kernelMgtAuditingLogic = setupKernelMgtAuditingLogicWithAvailableAuditingActions(Arrays.asList(KernelAuditingAction.SSMSLOGIN, KernelAuditingAction.SSMSLOGOUT)); // filterString is contained!

		Method method = ReflectionUtils.makeMethodVisible(KernelMgtAuditingLogic.class, "parseAuditFilter", new Class[] { String.class });
		Set<Integer> auditFilters = (Set<Integer>) method.invoke(kernelMgtAuditingLogic, objs);

		assertEquals("auditFilters must not be empty", 1, auditFilters.size());
		assertTrue("auditFilters contains wrong number for filter", auditFilters.contains(KernelAuditingAction.SSMSLOGOUT.getKey()));
	}

	@Test
	public void listenKernelSettings(){
		String filterString = KernelAuditingAction.SSMSLOGOUT.name();
		KernelMgtAuditingLogic kernelMgtAuditingLogic = setupKernelMgtAuditingLogicWithAvailableAuditingActions(Arrays.asList(KernelAuditingAction.SSMSLOGIN, KernelAuditingAction.SSMSLOGOUT)); // filterString is contained!

		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setAuditFilter(filterString);
		kernelMgtAuditingLogic.listenKernelSettings(kernelSettings);

		Set<Integer> auditFilters = ReflectionUtils.getPrivateField(kernelMgtAuditingLogic, "auditFilter");
		assertEquals("auditFilters must not be empty", 1, auditFilters.size());
		assertTrue("auditFilters contains wrong number for filter", auditFilters.contains(KernelAuditingAction.SSMSLOGOUT.getKey()));
	}

	@Test
	public void doAudit_5Parameters_UserSessionIsNull() throws Exception {
		String details = "doAudit_5Parameters_UserSessionIsNull";
		int subject = 2;
		int action = 4;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();
		UnitTestUtils.replaceLogger(kernelMgtAuditingLogic.getClass(), myLogger);

		kernelMgtAuditingLogic.doAudit(subject, action, moduleId, subjectid, details);
		validateLogEntry(getLastLogEntry(), "Cannot perform auditing, User Session is not properly initialized. User Session[null].", MyLogEntry.WARN);
	}

	@Test
	public void doAudit_5Parameters_RoleIsNull() throws Exception {
		String details = "doAudit_5Parameters_RoleIsNull";
		int subject = 2;
		int action = 4;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();
		UnitTestUtils.replaceLogger(kernelMgtAuditingLogic.getClass(), myLogger);
		kernelMgtAuditingLogic.userSession = new UserSession();

		kernelMgtAuditingLogic.doAudit(subject, action, moduleId, subjectid, details);
		validateLogEntry(getLastLogEntry(), "Cannot perform auditing, User Session is not properly initialized. Operator Role[null].", MyLogEntry.WARN);
	}

	@Test
	public void doAudit_5Parameters_NameIsNull() throws Exception {
		String details = "doAudit_5Parameters_NameIsNull";
		int subject = 2;
		int action = 4;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();
		UnitTestUtils.replaceLogger(kernelMgtAuditingLogic.getClass(), myLogger);
		kernelMgtAuditingLogic.userSession = new UserSession();
		kernelMgtAuditingLogic.userSession.setRole(new KernelRole());
		kernelMgtAuditingLogic.userSession.setCommonName(null);

		kernelMgtAuditingLogic.doAudit(subject, action, moduleId, subjectid, details);
		validateLogEntry(getLastLogEntry(), "Cannot perform auditing, User Session is not properly initialized. Operator Name is null or empty.", MyLogEntry.WARN);
	}

	@Test
	public void doAudit_5Parameters_NameIsEmpty() throws Exception {
		String details = "doAudit_5Parameters_NameIsEmpty";
		int subject = 2;
		int action = 4;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();
		UnitTestUtils.replaceLogger(kernelMgtAuditingLogic.getClass(), myLogger);
		kernelMgtAuditingLogic.userSession = new UserSession();
		kernelMgtAuditingLogic.userSession.setRole(new KernelRole());
		kernelMgtAuditingLogic.userSession.setCommonName("");

		kernelMgtAuditingLogic.doAudit(subject, action, moduleId, subjectid, details);
		validateLogEntry(getLastLogEntry(), "Cannot perform auditing, User Session is not properly initialized. Operator Name is null or empty.", MyLogEntry.WARN);
	}

	@Test
	public void doAuditLoginFailure_UserSessionIsNull() throws Exception {
		String details = "doAuditLoginFailure_UserSessioneIsNull";
		int subject = 2;
		int action = 4;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();
		UnitTestUtils.replaceLogger(kernelMgtAuditingLogic.getClass(), myLogger);
		
		kernelMgtAuditingLogic.doAuditLoginFailure(subject, action, moduleId, subjectid, details);
		validateLogEntry(getLastLogEntry(), "Cannot perform auditing, User Session is not properly initialized. User Session[null].", MyLogEntry.WARN);
	}

	@Test
	public void getAvailableAuditingActions_sortByName_true() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingAction> actions = new HashSet<AuditingAction>(Arrays.asList(KernelAuditingAction.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingActionsSet", actions);
		List<AuditingAction> availableAuditingActions = auditingAssignment.getAvailableAuditingActions(true);
		assertNotNull(availableAuditingActions);
		assertEquals(21, availableAuditingActions.size());
	}

	@Test
	public void getAvailableAuditingActions_sortByName_false(){
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingAction> actions = new HashSet<AuditingAction>(Arrays.asList(KernelAuditingAction.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingActionsSet", actions);
		List<AuditingAction> availableAuditingActions = auditingAssignment.getAvailableAuditingActions(false);
		assertNotNull(availableAuditingActions);
		assertEquals(21, availableAuditingActions.size());
	}

	@Test
	public void getAvailableAuditingSubjects_sortByName_true() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingSubject> auditingSubjectsSet = new HashSet<>(Arrays.asList(KernelAuditingSubject.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingSubjectsSet", auditingSubjectsSet);
		List<AuditingSubject> availableAuditingSubjects = auditingAssignment.getAvailableAuditingSubjects(true);
		assertNotNull(availableAuditingSubjects);
		assertEquals("Number of auditing subjects is wrong", 17, auditingSubjectsSet.size());
	}

	@Test
	public void getAvailableAuditingSubjects_sortByName_false() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingSubject> auditingSubjectsSet = new HashSet<>(Arrays.asList(KernelAuditingSubject.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingSubjectsSet", auditingSubjectsSet);
		List<AuditingSubject> availableAuditingSubjects = auditingAssignment.getAvailableAuditingSubjects(false);
		assertNotNull(availableAuditingSubjects);
		assertEquals("NUmber of auditing subjects is wrong", 17, auditingSubjectsSet.size());
	}

	private KernelMgtAuditingLogic setupKernelMgtAuditingLogicWithAvailableAuditingActions(List<AuditingAction> auditingActions) {
		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();

		KernelAuditingAssignment mockedKernelAuditingAssignment = mock(KernelAuditingAssignment.class);
		when(mockedKernelAuditingAssignment.getAvailableAuditingActions(false)).thenReturn(auditingActions);
		ReflectionUtils.setPrivateField(kernelMgtAuditingLogic, "kernelAuditingAssignment", mockedKernelAuditingAssignment);

		kernelMgtAuditingLogic.kernelSettings = mock(KernelSettings.class);

		kernelMgtAuditingLogic.init();
		kernelMgtAuditingLogic.kernelSettings = mock(KernelSettings.class);
		
		kernelMgtAuditingLogic.init();
		
		return kernelMgtAuditingLogic;
	}

	@Test
	public void getAuditingActionsSetActionName_succeed_null() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingSubject> auditingSubjectsSet = new HashSet<>(Arrays.asList(KernelAuditingSubject.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingSubjectsSet", auditingSubjectsSet);
		String result = auditingAssignment.getAuditingActionsSetActionName(1);
		assertNull(result);
	}

	@Test
	public void getAuditingActionsSetActionName_succeed() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingAction> data = new HashSet<>(Arrays.asList(KernelAuditingAction.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingActionsSet", data);
		KernelAuditingAction action = KernelAuditingAction.SSMSADD;
		String result = auditingAssignment.getAuditingActionsSetActionName(action.key);
		assertNotNull(result);
		assertEquals(action.name(), result);
	}

	@Test
	public void getAuditingSubjectsSetSubjectName_succeed() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Set<AuditingSubject> auditingSubjectsSet = new HashSet<>(Arrays.asList(KernelAuditingSubject.values()));
		ReflectionUtils.setPrivateField(auditingAssignment, "auditingSubjectsSet", auditingSubjectsSet);
		KernelAuditingSubject subject = KernelAuditingSubject.SSMSOPERATOR;
		String result = auditingAssignment.getAuditingSubjectsSetSubjectName(subject.key);
		assertNotNull(result);
		assertEquals(subject.name(), result);
	}

	@Test
	public void getAuditingSubjectsSetSubjectName_succeed_null() {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		KernelAuditingSubject subject = KernelAuditingSubject.SSMSOPERATOR;
		String result = auditingAssignment.getAuditingSubjectsSetSubjectName(subject.key);
		assertNull(result);
	}

	private void validateLogEntry(MyLogEntry lastLogEntry, String message, String logLevel) {
		assertEquals("wrong log message", message, lastLogEntry.getMessage());
		assertEquals("wrong log level", logLevel, lastLogEntry.getLevel());
	}

	private MyLogEntry getLastLogEntry() {
		return myLogger.getLastLogEntry();
	}
}