package com.kobil.ssms.kernel.logic.auditing;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import org.junit.Assert;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class KernelAuditingUtilsTest {

	private static final UUID tenantId = UUID.randomUUID();

	@Test()
	public void checkUserSession_succeed() {
		UserSession userSession = mock(UserSession.class);
		when(userSession.getRole()).thenReturn(new KernelRole());
		when(userSession.getName()).thenReturn("TN_1");
		boolean result = KernelAuditingUtils.checkUserSession(userSession);
		Assert.assertTrue(result);
	}

	@Test()
	public void checkUserSession_failed() {
		UserSession userSession = mock(UserSession.class);
		when(userSession.getRole()).thenReturn(new KernelRole());
		when(userSession.getName()).thenReturn("");
		boolean result = KernelAuditingUtils.checkUserSession(userSession);
		Assert.assertFalse(result);
	}

	@Test
	public void testConvertToCsvFormat() {

		SimpleDateFormat dateFormatter = new SimpleDateFormat(KernelAuditingUtils.KERNEL_AUDITING_CSV_DATEFORMAT);

		Date date = new Date();
		KernelAuditing ka = createAuditing("convertToCsvFormat", date);
		assertEquals("Unexpected result",
				dateFormatter.format(date)
						+ ",1,1,\"AuditSubjectId\",\"convertToCsvFormat\",\"kernel\",\"AuditOperatorName\",222,,\""
						+ tenantId.toString() + "\"",
				KernelAuditingUtils.convertToCsvFormat(ka));

		date = new Date();
		KernelAuditing ka2 = createAuditing("convert To \"Csv\" Format with IP and Quotes", date);
		ka2.setIpAddress("127.0.0.1");
		assertEquals("Unexpected result", dateFormatter.format(date)
				+ ",1,1,\"AuditSubjectId\",\"convert To \"\"Csv\"\" Format with IP and Quotes\",\"kernel\",\"AuditOperatorName\",222,\"127.0.0.1\",\""
				+ tenantId.toString() + "\"", KernelAuditingUtils.convertToCsvFormat(ka2));

		KernelAuditing empty = new KernelAuditing();
		date = new Date();
		empty.setAuditTimestamp(date);
		empty.setKsTid(tenantId);
		assertEquals("Unexpected result", dateFormatter.format(date) + ",,,,,,,,,\"" + tenantId.toString() + "\"",
				KernelAuditingUtils.convertToCsvFormat(empty));

	}

	private KernelAuditing createAuditing(String auditDetails, Date date) {
		KernelAuditing kernelAuditing = new KernelAuditing();
		kernelAuditing.setAuditAction(1);
		kernelAuditing.setAuditModuleId(KernelModuleControl.ID);
		kernelAuditing.setAuditTimestamp(date);
		kernelAuditing.setAuditOperatorName("AuditOperatorName");
		kernelAuditing.setAuditOperatorRoleId(222);
		kernelAuditing.setAuditDetails(auditDetails);
		kernelAuditing.setAuditSubject(1);
		kernelAuditing.setAuditSubjectId("AuditSubjectId");
		kernelAuditing.setKsTid(tenantId);
		return kernelAuditing;
	}
}
