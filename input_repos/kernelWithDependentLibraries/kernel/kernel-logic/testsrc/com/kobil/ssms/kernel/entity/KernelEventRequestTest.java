package com.kobil.ssms.kernel.entity;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Date;
import java.util.UUID;

public class KernelEventRequestTest {

	KernelEventRequest entity;

	@Before
	public void setup() {
		entity = new KernelEventRequest();
	}

	@Test
	public void toStringTest() {
		Assert.assertEquals("ToString result for KernelEventRequest is wrong",
				"KernelEventRequest[id=<null>, type=<null>, status=<null>, createDate=<null>,"
						+ " data=<null>, result=<null>, owner=<null>, ownerTenant=<null>, recipient=<null>]",
				entity.toString());
		UUID recipientId = UUID.randomUUID();
		UUID ownerTenantId = UUID.randomUUID();
		entity.setRecipientId(recipientId);
		entity.setOwnerTenantId(ownerTenantId);
		KernelX509Certificate owner = new KernelX509Certificate();
		owner.setName("operatorName");
		owner.setKsTid(UUID.randomUUID());
		entity.setOwner(owner);
		entity.setResult("testResult");
		entity.setData("testData");
		UUID id = UUID.randomUUID();
		entity.setId(id);
		Date createDate = new Date();
		entity.setCreateDate(createDate);
		entity.setStatus(EventRequestStatus.APPROVED);
		entity.setType(EventRequestType.BUNDLE_REQUEST);
		String result = entity.toString();
		Assert.assertEquals("ToString result for KernelEventRequest is wrong", String.format(
				"KernelEventRequest[id=%s, type=%s, status=%s, createDate=%s, data=testData, "
						+ "result=testResult, owner=%s(%s), ownerTenant=%s, recipient=%s]",
				id, EventRequestType.BUNDLE_REQUEST, EventRequestStatus.APPROVED, createDate, owner.getName(),
				owner.getKsTid(), ownerTenantId, recipientId), result);
	}
}
