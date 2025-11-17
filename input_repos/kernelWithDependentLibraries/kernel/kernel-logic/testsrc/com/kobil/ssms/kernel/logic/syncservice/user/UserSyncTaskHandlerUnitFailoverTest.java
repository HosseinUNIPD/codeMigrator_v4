package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Matchers;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.syncservice.ServerData;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;

@RunWith(MockitoJUnitRunner.class)
public class UserSyncTaskHandlerUnitFailoverTest {

    private static final int OK = 200;

    @Mock
    KernelSettings kernelSettings;

    @Mock
    AddressBookClient addressBookClient;

    @InjectMocks
    UserSyncTaskHandler userSyncTaskHandler;

    @Before
    public void setup() {
        when(kernelSettings.getAddressBookTimeoutConnect()).thenReturn(1);
        when(kernelSettings.getAddressBookTaskHandlers()).thenReturn(10);
    }

    @Test
    public void testOk() throws SyncServiceException {
        when(kernelSettings.getUrlsAddressBookServers()).thenReturn("localhost:1234");

        when(addressBookClient.put(
                Matchers.any(ServerData.class), // Server
                anyString(),                    // Namespace
                anyString(),                    // ksTid
                anyString(),                    // Path
                anyString(),                    // Query
                anyObject(),					// Message body
                anyString()))                  
                .thenReturn(new AddressBookResponse(OK));

        userSyncTaskHandler.init(); // parse new kernel settings

        UserDataSyncTask task = new UserDataSyncTask(
                SsmsDataSyncAction.PUT,
                "taskId1",
                "tenant1",
                "resource1",
                new UserData("userType1"));

        AddressBookResponse actualResponse = userSyncTaskHandler.putAtABS(task);

        assertThat(actualResponse.getResponseStatus(), is(OK));
    }

    @Test
    public void testTimeout() throws SyncServiceException {
        final int hystrixTimeout = 1000; //ms

        when(kernelSettings.getUrlsAddressBookServers()).thenReturn("localhost:1234");
        when(addressBookClient.put(
                Matchers.any(ServerData.class), // Server
                anyString(),                    // Namespace
                anyString(),                    // ksTid
                anyString(),                    // Path
                anyString(),                    // Query
                anyObject(),					// Message body
                anyString()))                   
                .thenAnswer(stubbing -> {
                    Thread.sleep(hystrixTimeout + 50);
                    return new AddressBookResponse(OK);
                });

        userSyncTaskHandler.init(); // parse new kernel settings

        UserDataSyncTask task = new UserDataSyncTask(
                SsmsDataSyncAction.PUT, "taskId1", "tenant1", "resource1", new UserData("userType1"));
        AddressBookResponse actualResponse = userSyncTaskHandler.putAtABS(task);

        assertThat(actualResponse, is(nullValue()));
    }

    @Test
    public void testFailure() throws SyncServiceException {
        when(kernelSettings.getUrlsAddressBookServers()).thenReturn("localhost:1234,localhost:1235");
        when(addressBookClient.put(
                Matchers.any(ServerData.class), // Server
                anyString(),                    // Namespace
                anyString(),                    // ksTid
                anyString(),                    // Path
                anyString(),                    // Query
                anyObject(),					// Message body
                anyString()))                   
                .thenThrow(new IllegalStateException("Runtime error for testing"))
                .thenReturn(new AddressBookResponse(OK));

        userSyncTaskHandler.init(); // parse new kernel settings

        UserDataSyncTask task = new UserDataSyncTask(
                SsmsDataSyncAction.PUT, "taskId1", "tenant1", "resource1", new UserData("userType1"));
        AddressBookResponse actualResponse = userSyncTaskHandler.putAtABS(task);

        assertThat(actualResponse, is(not(nullValue())));
        assertThat(actualResponse.getResponseStatus(), is(OK));
    }

    @Test
    public void testDoubleFailure() throws SyncServiceException {
        when(kernelSettings.getUrlsAddressBookServers()).thenReturn("localhost:1234,localhost:1235");
        when(addressBookClient.put(
                Matchers.any(ServerData.class), // Server
                anyString(),                    // Namespace
                anyString(),                    // ksTid
                anyString(),                    // Path
                anyString(),                    // Query
                anyObject(), 					// Message body
                anyString()))                   
                .thenThrow(new IllegalStateException("Runtime error for testing"));

        userSyncTaskHandler.init(); // parse new kernel settings

        UserDataSyncTask task = new UserDataSyncTask(
                SsmsDataSyncAction.PUT, "taskId1", "tenant1", "resource1", new UserData("userType1"));
        AddressBookResponse actualResponse = userSyncTaskHandler.putAtABS(task);

        // Both calls should have failed
        assertThat(actualResponse, is(nullValue()));

        // Verify that the call was actually made twice, once for the main
        // server and once for the fallback
        verify(addressBookClient, times(2)).put(
                Matchers.any(ServerData.class), // Server
                anyString(),                    // Namespace
                anyString(),                    // ksTid
                anyString(),                    // Path
                anyString(),                    // Query
                anyObject(),
                anyString());                   // Message body
    }
}