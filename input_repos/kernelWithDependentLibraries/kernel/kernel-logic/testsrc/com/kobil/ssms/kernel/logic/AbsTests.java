package com.kobil.ssms.kernel.logic;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTaskHSQLIT;
import com.kobil.ssms.kernel.logic.syncservice.list.ListSendersSyncTaskHandlerHSQLIT;
import com.kobil.ssms.kernel.logic.syncservice.tracing.AddressBookClientTracingIT;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAffiliationsSyncTaskHandlerHSQLIT;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAttributesSyncTaskHandlerHSQLIT;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSyncTaskFailoverHSQLTest;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSyncTaskHandlerHSQLIT;

@RunWith(Suite.class)
@SuiteClasses({ ListDataSyncTaskHSQLIT.class, ListSendersSyncTaskHandlerHSQLIT.class, AddressBookClientTracingIT.class,
		UserAffiliationsSyncTaskHandlerHSQLIT.class, UserSyncTaskHandlerHSQLIT.class,
		UserAttributesSyncTaskHandlerHSQLIT.class, UserSyncTaskFailoverHSQLTest.class })
public class AbsTests {

}
