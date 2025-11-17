package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.both;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.core.Is.is;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockserver.integration.ClientAndServer.startClientAndServer;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.notFoundResponse;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.verify.VerificationTimes.exactly;
import static org.mockserver.verify.VerificationTimes.once;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.glassfish.jersey.client.JerseyClient;
import org.hamcrest.Matcher;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.weld.interceptor.util.proxy.TargetInstanceProxy;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.HttpRequest;

import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.ServerData;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import com.netflix.hystrix.Hystrix;
import com.netflix.hystrix.strategy.concurrency.HystrixRequestContext;

@RunWith(Arquillian.class)
public abstract class UserSyncTaskFailoverAbstract {

    public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
        return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
                KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
                CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
                MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
                ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
                TransactionMethodStackProducer.class, PermissionEscape.class, UserManager.class, KernelRoleLogic.class,
                RoleCertificateManager.class, RolePermissionLogic.class, RolePermissionAssignment.class,
                InformationManager.class, UserRoleMgtLogic.class, KernelAuditingLogic.class, LocaleBean.class,
                SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class, X509CertificateLogic.class,
                UserSyncTaskHandler.class, AddressBookClient.class, SsmsTasksManager.class,
                SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class, SyncServiceUtils.class,
                CalculateConfigValue.class, TenantSessionContext.class, MasterTenant.class,
                ReadonlyEntityManager.class, TraceTestHandler.class, TestTraceManager.class, KernelTenantLogic.class,
                KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

    private final static String TENANT_LOGIN_ID = "testTenantLoginId";

    @Inject
    UserSyncTaskHandler userSyncTaskHandler;

    @Inject
    AddressBookClient addressBookClient;

    @Inject
    @Named("kernelSettings")
    KernelSettings kernelSettings;

    @Inject
	EntityManager entityManager;

    private volatile ClientAndServer mockServer1;
    private volatile ClientAndServer mockServer2;
    private volatile ClientAndServer mockServer3;
    private HystrixRequestContext hystrixRequestContext;

    @BeforeClass
    public static void setUpEnvironment() {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
        SettingsProducer.setMgtRunning(true);
    }

    @Before
    public void setup() throws Exception {

    	// Must call this function to setup database table before test.
    	createDatabaseTable();

        mockServer1 = startClientAndServer(0);
        mockServer2 = startClientAndServer(0);
        mockServer3 = startClientAndServer(0);

        // Wait for the servers to come up...
        mockServer1.isRunning(3, 1000, TimeUnit.MILLISECONDS);
        mockServer2.isRunning(3, 1000, TimeUnit.MILLISECONDS);
        mockServer3.isRunning(3, 1000, TimeUnit.MILLISECONDS);

        kernelSettings.setAddressBookTimeoutConnect(1); //seconds
        kernelSettings.setAddressBookTaskHandlers(10);
        kernelSettings.setUrlsAddressBookServers(
                "http://localhost:" + mockServer1.getPort() + ",http://localhost:"
                        + mockServer2.getPort() + ",http://localhost:" + mockServer3.getPort());

        kernelSettings.setAddressBookCertificateIgnore(true);

        userSyncTaskHandler.init();

        warmupClient();

        Hystrix.reset(2, TimeUnit.SECONDS);
        hystrixRequestContext = HystrixRequestContext.initializeContext();

        setLogLevel(Level.WARN);
    }

    private void setLogLevel(Level level) {
        LoggerContext context = (LoggerContext) LogManager.getContext(false);
        Configuration conf = context.getConfiguration();

        // change root logger
        conf.getLoggerConfig(LogManager.ROOT_LOGGER_NAME).setLevel(level);

        // change all loggers
        Collection<LoggerConfig> loggerConfigs = conf.getLoggers().values();
        for (LoggerConfig lc : loggerConfigs) {
            lc.setLevel(level);
        }
        context.updateLoggers(conf);
    }

    private void warmupClient() {
        try {
            ServerData server = new ServerData(-1, "http://localhost:" + mockServer1.getPort(), 1000,
                    1000, true);
            addressBookClient.put(server, "namespace", TENANT_LOGIN_ID, "warming/up", null, null, null);
        } catch (Exception e) {
            // Ignoring any errors here.
            e.printStackTrace();
        }

        // Reset so that the previous call does not show up in verification
        mockServer1.reset();
    }

    @After
    public void teardown() throws IOException {
        hystrixRequestContext.shutdown();

        mockServer1.stop(true);
        mockServer2.stop(true);
        mockServer3.stop(true);

        EntityManagerHelper.close(entityManager);
    }

    @AfterClass
    public static void tearDownClass() {

    }

    protected abstract void createDatabaseTable() throws Exception;


    @Test
    public void testSuccess() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1.when(req).respond(
                response()
                        .withStatusCode(200)
                        .withDelay(TimeUnit.MILLISECONDS, 200)
        );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(200));

        mockServer3.verify(req, exactly(0));
        mockServer2.verify(req, exactly(0));
        mockServer1.verify(req, once());
    }

    @Test
    public void testTimeout() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1
                .when(req)
                .respond(
                        response()
                                .withDelay(TimeUnit.MILLISECONDS, 2100)
                                .withStatusCode(400)
                );

        mockServer2
                .when(req)
                .respond(
                        response()
                                .withDelay(TimeUnit.MILLISECONDS, 200)
                                .withStatusCode(201)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(201));

        mockServer3.verify(req, exactly(0));
        mockServer2.verify(req, once());
        mockServer1.verify(req, once());
    }

    @Test
    public void testDoubleFailure() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        makeAddressBookClientFailOnCalls(2);

        mockServer3
                .when(req)
                .respond(
                        response()
                                .withDelay(TimeUnit.MILLISECONDS, 200)
                                .withStatusCode(200)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(200));

        mockServer3.verify(req, once());
        mockServer2.verify(req, exactly(0));
        mockServer1.verify(req, exactly(0));
    }

    @Test
    public void testFailure() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1
                .when(req)
                .respond(
                        response()
                                .withDelay(TimeUnit.MILLISECONDS, 200)
                                .withStatusCode(500)
                );

        mockServer2
                .when(req)
                .respond(
                        response()
                                .withDelay(TimeUnit.MILLISECONDS, 200)
                                .withStatusCode(201)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);

        makeAddressBookClientFailOnCalls(1);

        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(201));

        mockServer2.verify(req, once());
        mockServer1.verify(req, exactly(0));
        mockServer3.verify(req, exactly(0));
    }

    /**
     * Make the addressBookClient fail for during calls for a defined number of times.
     * <p>
     * It does so by injecting a spy of the {@link JerseyClient} using reflection, which will
     * throw an {@link IllegalStateException} for the required amount of times.
     * When all failures have been executed, the old, "unmocked" JerseyClient is injected back.
     *
     * @param numberOfFailures - number of failures
     */
    private void makeAddressBookClientFailOnCalls(int numberOfFailures) {
        Object unproxiedClient = ((TargetInstanceProxy<?>) addressBookClient).getTargetInstance();
        JerseyClient oldClient = ReflectionUtils.getPrivateField(unproxiedClient, "client");

        JerseyClient client = Mockito.spy(JerseyClient.class);
        AtomicInteger remainingCalls = new AtomicInteger(numberOfFailures);

        when(client.target(anyString())).thenAnswer(spy -> {
            if (remainingCalls.getAndDecrement() == 0) {
                ReflectionUtils.setPrivateField(unproxiedClient, "client", oldClient);
                return spy.callRealMethod();
            } else {
                throw new IllegalStateException("Died during test. Remaining deaths: " + remainingCalls.get());
            }
        });

        ReflectionUtils.setPrivateField(unproxiedClient, "client", client);
    }

    @Test
    public void testUnreachable() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1.stop(true);

        mockServer2
                .when(req)
                .respond(
                        response()
                                .withDelay(TimeUnit.MILLISECONDS, 200)
                                .withStatusCode(200)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(200));

        mockServer3.verify(req, exactly(0));
        mockServer2.verify(req, once());
    }

    @Test
    public void testUnreachableTwice() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1.stop(true);
        mockServer2.stop(true);

        mockServer3
                .when(req)
                .respond(
                        response()
                                .withStatusCode(200)
                                .withDelay(TimeUnit.MILLISECONDS, 100)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(200));

        mockServer3.verify(req, once());
    }

    @Test
    public void testAllUnreachable() throws SyncServiceException {
        kernelSettings.setAddressBookTimeoutConnect(50);
        kernelSettings.setAddressBookTimeoutRead(100);
        final String userId = UUID.randomUUID().toString();

        mockServer1.stop(true);
        mockServer2.stop(true);
        mockServer3.stop(true);

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(nullValue()));
    }

    @Test
    public void testDoubleTimeout() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1
                .when(req)
                .respond(
                        response()
                                .withStatusCode(500)
                                .withDelay(TimeUnit.MILLISECONDS, 2200)
                );

        mockServer2
                .when(req)
                .respond(
                        response()
                                .withStatusCode(500)
                                .withDelay(TimeUnit.MILLISECONDS, 2200)
                );

        mockServer3
                .when(req)
                .respond(
                        response()
                                .withStatusCode(200)
                                .withDelay(TimeUnit.MILLISECONDS, 200)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(200));

        mockServer3.verify(req, once());
        mockServer2.verify(req, once());
        mockServer1.verify(req, once());
    }

    @Test
    public void testFailureAndTimeout() throws SyncServiceException {
        final String userId = UUID.randomUUID().toString();

        makeAddressBookClientFailOnCalls(1);

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1
                .when(req)
                .respond(
                        response()
                                .withStatusCode(500)
                                .withDelay(TimeUnit.MILLISECONDS, 100)
                );

        mockServer2
                .when(req)
                .respond(
                        response()
                                .withStatusCode(500)
                                .withDelay(TimeUnit.MILLISECONDS, 2200)
                );

        mockServer3
                .when(req)
                .respond(
                        response().withStatusCode(200)
                );

        String taskId = SyncServiceUtils.getUniqueId();

        UserData userData = new UserData();
        userData.setUserType("person");

        UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
        AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

        assertThat(response, is(not(nullValue())));
        assertThat(response.getResponseStatus(), is(200));

        mockServer3.verify(req, once());
        mockServer2.verify(req, once());
        mockServer1.verify(req, exactly(0));
    }

    @Test
    public void concurrentRequestsSuccess() throws InterruptedException {
        final String taskId = SyncServiceUtils.getUniqueId();
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        mockServer1
                .when(req)
                .respond(
                        response().withStatusCode(200).withDelay(TimeUnit.MILLISECONDS, 50)
                );

        ConcurrentLinkedQueue<Exception> errors = new ConcurrentLinkedQueue<>();
        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        IntStream.range(0, 100).forEach(i -> executorService.submit(() -> {

            UserData userData = new UserData();
            userData.setUserType("person");

            UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
            try {
                AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

                if (response.getResponseStatus() != 200) {
                    throw new IllegalStateException("Response (" + i + ") from " + response.getTarget().get().getBaseUrl()
                            + " was not 200, but" + response.getResponseStatus());
                }
            } catch (Exception e) {
                errors.add(e);
            }
        }));


        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(45, TimeUnit.SECONDS)) {
                System.out.println("WARN: shutdownNow() being called!");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("WARN: shutdownNow() being called!");
            executorService.shutdownNow();
        }

        assertThat(errors, is(empty()));
        mockServer1.verify(req, exactly(100));
    }

    @Test
    public void concurrentRequestsFirstServerGoesDown() {
        final String taskId = SyncServiceUtils.getUniqueId();
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        AtomicInteger server1Count = new AtomicInteger();
        mockServer1.when(req).callback(httpRequest -> {
            if (server1Count.incrementAndGet() > 40) {
                mockServer1.stop(true);
            }

            if (httpRequest.getPath().getValue().endsWith(userId)) {
                return response().withDelay(TimeUnit.MILLISECONDS, 50).withStatusCode(200);
            }

            return notFoundResponse();
        });

        mockServer2
                .when(req)
                .respond(response().withStatusCode(200).withDelay(TimeUnit.MILLISECONDS, 50));

        ConcurrentLinkedQueue<Exception> errors = new ConcurrentLinkedQueue<>();

        String server1 = "http://localhost:" + mockServer1.getPort();
        String server2 = "http://localhost:" + mockServer2.getPort();
        ConcurrentHashMap<String, Integer> requestCounts = new ConcurrentHashMap<>();
        requestCounts.put(server1, 0);
        requestCounts.put(server2, 0);

        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        IntStream.range(0, 100).forEach(i -> executorService.submit(() -> {
            UserData userData = new UserData();
            userData.setUserType("person");

            UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
            try {
                AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

                int status = response.getResponse().get().getStatus();
                if (status != 200) {
                    throw new IllegalStateException("Request to " + response.getTarget().get().getBaseUrl()
                            + " returned status " + response.getResponseStatus());
                }

                incrementCounts(requestCounts, response.getTarget().get().getBaseUrl());
            } catch (Exception e) {
                errors.add(e);
            }
        }));

        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(45, TimeUnit.SECONDS)) {
                System.out.println("WARN: shutdownNow() being called!");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("WARN: shutdownNow() being called!");
            executorService.shutdownNow();
        }
        

        String methodName = new Object() {}.getClass().getEnclosingMethod().getName();
        System.out.printf("Results of test case [%s]: Requests against server1=%d, requests against server2=%d%n",
                methodName, requestCounts.get(server1), requestCounts.get(server2));

        // We allow a number equal to the thread-pool size of threads, but not more, to "disappear".
        // e.g. are still waiting for timeout or other failure modes when the test finishes, etc.
        assertThat(errors, is(empty()));
        assertThat(requestCounts.get(server1)
        		+ requestCounts.get(server2), within(100-kernelSettings.getAddressBookTaskHandlers()-10, 100));
    }

    @Test
    public void concurrentRequestsFirstServerGoesSlow() throws InterruptedException {
        final String taskId = SyncServiceUtils.getUniqueId();
        final String userId = UUID.randomUUID().toString();

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(String.format("/users/%s/%s", TENANT_LOGIN_ID, userId));

        AtomicInteger server1Count = new AtomicInteger();
        mockServer1.when(req).callback(httpRequest -> {
            if (httpRequest.getPath().getValue().endsWith(userId)) {
                if(server1Count.incrementAndGet() > 40) {
                    response().withDelay(TimeUnit.MILLISECONDS, 3000).withStatusCode(200);
                }
                return response().withDelay(TimeUnit.MILLISECONDS, 50).withStatusCode(200);
            }

            return notFoundResponse();
        });

        mockServer2
                .when(req)
                .respond(response().withStatusCode(200).withDelay(TimeUnit.MILLISECONDS, 50));

        ConcurrentLinkedQueue<Exception> errors = new ConcurrentLinkedQueue<>();

        String server1 = "http://localhost:" + mockServer1.getPort();
        String server2 = "http://localhost:" + mockServer2.getPort();
        ConcurrentHashMap<String, Integer> requestCounts = new ConcurrentHashMap<>();
        requestCounts.put(server1, 0);
        requestCounts.put(server2, 0);

        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        IntStream.range(0, 100).forEach(i -> executorService.submit(() -> {
            UserData userData = new UserData();
            userData.setUserType("person");

            UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
            try {
                AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

                int status = response.getResponse().get().getStatus();
                if (status != 200) {
                    throw new IllegalStateException("Request to " + response.getTarget().get().getBaseUrl()
                            + " returned status " + response.getResponseStatus());
                }

                incrementCounts(requestCounts, response.getTarget().get().getBaseUrl());
            } catch (Exception e) {
                errors.add(e);
            }
        }));

        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(45, TimeUnit.SECONDS)) {
                System.out.println("WARN: shutdownNow() being called!");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("WARN: shutdownNow() being called!");
            executorService.shutdownNow();
        }

        assertThat(errors, is(empty()));
        assertThat(requestCounts.get(server1)
				+ requestCounts.get(server2), within(100 - kernelSettings.getAddressBookTaskHandlers() - 10, 100));

        String methodName = new Object() {}.getClass().getEnclosingMethod().getName();
        System.out.printf("Results of test case [%s]: Requests against server1=%d, requests against server2=%d%n",
                methodName, requestCounts.get(server1), requestCounts.get(server2));
    }

    private void incrementCounts(Map<String, Integer> map, String key) {
        map.put(key, map.get(key) + 1);
    }

    @Test
    public void concurrentRequestsMultipleFailures() throws InterruptedException {
        final String taskId = SyncServiceUtils.getUniqueId();
        final String userId = UUID.randomUUID().toString();
        final String path = String.format("/users/%s/%s", TENANT_LOGIN_ID, userId);
        final int generalDelayMs = 100;

        // These are not additive
        AtomicInteger numRequests = new AtomicInteger();
        final int server1downAfterMs = 400;
        final int server2downAfterMs = 4500;
        final int server1backAfterMs = 6000;
        final int shutdownAfter = 8000;

        AtomicBoolean step1outstanding = new AtomicBoolean(true);
        AtomicBoolean step2outstanding = new AtomicBoolean(true);
        AtomicBoolean step3outstanding = new AtomicBoolean(true);

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(path);

        int mockServer1Port = mockServer1.getPort();
        int mockServer2Port = mockServer2.getPort();

        String server1 = "http://localhost:" + mockServer1Port;
        String server2 = "http://localhost:" + mockServer2Port;
        String server3 = "http://localhost:" + mockServer3.getPort();

        ConcurrentHashMap<String, Integer> finishedRequests = new ConcurrentHashMap<>();
        finishedRequests.put(server1, 0);
        finishedRequests.put(server2, 0);
        finishedRequests.put(server3, 0);

        mockServer1.when(req).respond(response().withDelay(TimeUnit.MILLISECONDS, generalDelayMs).withStatusCode(200));
        mockServer2.when(req).respond(response().withDelay(TimeUnit.MILLISECONDS, generalDelayMs).withStatusCode(200));
        mockServer3.when(req).respond(response().withDelay(TimeUnit.MILLISECONDS, generalDelayMs).withStatusCode(200));

        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        ConcurrentLinkedQueue<Exception> errors = new ConcurrentLinkedQueue<>();

        AtomicBoolean continueRequests = new AtomicBoolean(true);

        LocalDateTime startTime = LocalDateTime.now();
        IntStream.iterate(0, i -> i + 1).map(i -> {
            LocalDateTime now = LocalDateTime.now();
            if(now.isAfter(startTime.plus(Duration.ofMillis(server1downAfterMs)))
                    && step1outstanding.getAndSet(false)) {
                mockServer1.stop(true);
            }
            
            if(now.isAfter(startTime.plus(Duration.ofMillis(server2downAfterMs)))
                    && step2outstanding.getAndSet(false)) {
                mockServer2.stop(true);
            }
            
            if(now.isAfter(startTime.plus(Duration.ofMillis(server1backAfterMs)))
                    && step3outstanding.getAndSet(false)) {
                mockServer1 =
                        startClientAndServer(mockServer1Port);
                mockServer1
                        .when(req)
                        .respond(response().withDelay(TimeUnit.MILLISECONDS, generalDelayMs).withStatusCode(200));
            }

            if(now.isAfter(startTime.plus(Duration.ofMillis(shutdownAfter)))) {
                continueRequests.set(false);
                return -1;
            }

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            executorService.submit(() -> {
                numRequests.incrementAndGet();

                UserData userData = new UserData();
                userData.setUserType("person");

                UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
                try {
                    AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

                    int status = response.getResponse().get().getStatus();
                    if (status != 200) {
                        System.out.printf("Task %03d died.%n", i);
                        throw new IllegalStateException("Request to " + response.getTarget().get().getBaseUrl()
                                + " returned status " + response.getResponseStatus());
                    }

                    synchronized(this) {
                    	incrementCounts(finishedRequests, response.getTarget().get().getBaseUrl());
                    }
                    
                } catch (Exception e) {
                    errors.add(e);
                }

            });

            // we return -1 when we should finish
            // `anyMatch` will make the stream run until the first -1 is encountered
            return continueRequests.get() ? i : -1;
        }).anyMatch(i -> i == -1);

        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                System.out.println("WARN: shutdownNow() being called!");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("WARN: shutdownNow() being called!");
            executorService.shutdownNow();
        }

        System.out.printf("Server %d (%s) serviced request count: %d%n", 1, server1, finishedRequests.get(server1));
        System.out.printf("Server %d (%s) serviced request count: %d%n", 2, server2, finishedRequests.get(server2));
        System.out.printf("Server %d (%s) serviced request count: %d%n", 3, server3, finishedRequests.get(server3));

        assertThat(errors.size(), is(lessThan(kernelSettings.getAddressBookTaskAcceptCount())));
        int requestsStarted = numRequests.get();
        assertThat(
                sumMap(finishedRequests),
                is(within(requestsStarted - kernelSettings.getAddressBookTaskHandlers(), requestsStarted)));


        assertThat(finishedRequests.get(server1), is(greaterThan(0)));
        assertThat(finishedRequests.get(server2), is(greaterThan(0)));
        assertThat(finishedRequests.get(server3), is(greaterThan(0)));

        
    }

	/**
	 * Test is currently ignored, see MUL-2751 for details.
	 */
	@Ignore
    @Test
    public void concurrentRequestsServerDownAndUpAgain() throws InterruptedException {
        final String taskId = SyncServiceUtils.getUniqueId();
        final String userId = UUID.randomUUID().toString();
        final String path = String.format("/users/%s/%s", TENANT_LOGIN_ID, userId);
        final int generalDelayMs = 150;

        int numRequests = 200;
        int server1diesAfterRequests = 30;
        int server1resurrectedAfterRequests = 60;

        HttpRequest req = request()
                .withMethod("PUT")
                .withPath(path);

        int mockServer1Port = mockServer1.getPort();

        String server1 = "http://localhost:" + mockServer1Port;
        String server2 = "http://localhost:" + mockServer2.getPort();
        ConcurrentHashMap<String, Integer> requestCounts = new ConcurrentHashMap<>();
        requestCounts.put(server1, 0);
        requestCounts.put(server2, 0);

        mockServer1.when(req).callback(httpRequest -> {
            int reqCountServer1 = requestCounts.get(server1);
            if (reqCountServer1 == server1diesAfterRequests) {
                mockServer1.stop(true);
            }

            if (httpRequest.getPath().getValue().endsWith(path)) {
                return response().withDelay(TimeUnit.MILLISECONDS, 50).withStatusCode(200);
            }

            return notFoundResponse();
        });

        mockServer2.when(req).callback(httpRequest -> {
            int reqCount = requestCounts.get(server2);
            if (reqCount == server1resurrectedAfterRequests) {
                ClientAndServer newMockServer = startClientAndServer(mockServer1Port);
                newMockServer
                        .when(req)
                        .respond(
                                response().withStatusCode(200).withDelay(TimeUnit.MILLISECONDS, generalDelayMs)
                        );

                if (newMockServer.isRunning(5, 1, TimeUnit.SECONDS)) {
                    mockServer1 = newMockServer;
                    System.out.println("Swapping stopped server for running one");
                }
            }

            if (httpRequest.getPath().getValue().endsWith(userId)) {
                return response().withStatusCode(200).withDelay(TimeUnit.MILLISECONDS, generalDelayMs);
            }

            return notFoundResponse();
        });

        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        ConcurrentLinkedQueue<Exception> errors = new ConcurrentLinkedQueue<>();

        IntStream.range(0, numRequests).forEach(i -> {
            try {
                Thread.sleep(90);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            executorService.submit(() -> {
                UserData userData = new UserData();
                userData.setUserType("person");

                UserDataSyncTask task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_LOGIN_ID, userId, userData);
                try {
                    AddressBookResponse response = userSyncTaskHandler.putAtABS(task);

                    int status = response.getResponse().get().getStatus();
                    if (status != 200) {
                        System.out.printf("Task %03d died.%n", i);
                        throw new IllegalStateException("Request to " + response.getTarget().get().getBaseUrl()
                                + " returned status " + response.getResponseStatus());
                    }

                    incrementCounts(requestCounts, response.getTarget().get().getBaseUrl());
                } catch (Exception e) {
                    errors.add(e);
                }
            });
        });

        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(45, TimeUnit.SECONDS)) {
                System.out.println("WARN: shutdownNow() being called!");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("WARN: shutdownNow() being called!");
            executorService.shutdownNow();
        }

        // Sometimes a complete threadPool times out because of server start/stop
        // and we assert that no more errors than twice the size of a threadPool is encountered.
        assertThat(errors.size(), is(lessThan(kernelSettings.getAddressBookTaskHandlers())));

        assertThat(sumMap(requestCounts),
                within(numRequests - kernelSettings.getAddressBookTaskHandlers() * 2, numRequests));

        assertThat(requestCounts.get(server1), is(greaterThan(server1diesAfterRequests)));
        assertThat(requestCounts.get(server2), is(greaterThan(server1resurrectedAfterRequests)));

        String methodName = new Object() { }.getClass().getEnclosingMethod().getName();
        System.out.printf("Results of test case [%s]: Requests against server1=%d, requests against server2=%d%n",
                methodName, requestCounts.get(server1), requestCounts.get(server2));
    }

    private Matcher<Integer> within(Integer lower, Integer upper) {
        return both(greaterThan(lower - 1)).and(lessThan(upper + 1));
    }

    private int sumMap(Map<?, Integer> map) {
        return map.values().stream().reduce(Integer::sum).orElse(0);
    }
}
