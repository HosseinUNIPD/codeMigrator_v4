package com.kobil.ssms.kernel.logic.syncservice.user.commands;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.MultivaluedMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.syncservice.ServerData;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.AddressBookSettings;
import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.HystrixCommandGroupKey;
import com.netflix.hystrix.HystrixCommandKey;
import com.netflix.hystrix.HystrixCommandProperties;
import com.netflix.hystrix.HystrixCommandProperties.ExecutionIsolationStrategy;
import com.netflix.hystrix.HystrixThreadPoolKey;

public abstract class ABSv3Command extends HystrixCommand<AddressBookResponse> {
    static final String GROUP_KEY = "ABSv3_UserSync";

    private static final Logger logger = LogManager.getLogger(ABSv3Command.class);

    final AddressBookSettings addressBookSettings;
    protected final AddressBookClient addressBookClient;
    protected final SsmsDataSyncTask task;
    protected String namespace;
    protected String tenantId;
    protected String path;
    protected String query;
    protected MultivaluedMap<String, Object> headers;
    protected Setter setter;
    protected ServerData server;
    Queue<ServerData> fallbackServers;
    Object messageBody;

    public static class ABSCommandWithSettings {

        private ABSCommandWithSettings(AddressBookSettings settings, SsmsDataSyncTask task) {
            this.settings = settings;
            this.task = task;
        }

        final SsmsDataSyncTask task;
        final AddressBookSettings settings;

        public AddressBookResponse put(AddressBookClient addressBookClient,
                                       Queue<ServerData> servers,
                                       String namespace,
                                       String tenantId,
                                       String path,
                                       String query,
                                       Object messageBody) {
            try {
				return new Put(Setter.withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
				        .andCommandKey(HystrixCommandKey.Factory.asKey(servers.peek().getBaseUrl()))
				        .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(servers.peek().getBaseUrl())),
				        addressBookClient, this.settings, servers, this.task, namespace, tenantId, path, query, messageBody)
				        .queue().get();
			} catch (InterruptedException | ExecutionException e) {
				logger.error(() -> String.format("Could not get response for PUT task [%s] due to exception", task), e);
				return null;
			}
        }

        public AddressBookResponse post(AddressBookClient addressBookClient,
                                        Queue<ServerData> servers,
                                        String namespace,
                                        String tenantId,
                                        String path,
                                        String query,
                                        Object messageBody) {
            try {
				return new Post(Setter.withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
				        .andCommandKey(HystrixCommandKey.Factory.asKey(servers.peek().getBaseUrl()))
				        .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(servers.peek().getBaseUrl())),
				        addressBookClient, this.settings, servers, this.task, namespace, tenantId, path, query, messageBody)
				        .queue().get();
			} catch (InterruptedException | ExecutionException e) {
				logger.error(() -> String.format("Could not get response for POST task [%s] due to exception", task), e);
				return null;
			}
        }

        public AddressBookResponse delete(AddressBookClient addressBookClient,
                                          Queue<ServerData> servers,
                                          String namespace,
                                          String tenantId,
                                          String path) {
            return new Delete(Setter
                    .withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
                    .andCommandKey(HystrixCommandKey.Factory.asKey(servers.peek().getBaseUrl()))
                    .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(servers.peek().getBaseUrl())),
                    addressBookClient, this.settings, servers, this.task, namespace, tenantId, path)
                    .execute();
        }
        
        public AddressBookResponse get(AddressBookClient addressBookClient,
                Queue<ServerData> servers,
                String namespace,
                String tenantId,
                String path,
                String query) {
					return get(addressBookClient,
			                servers,
			                namespace,
			                tenantId,
			                path,
			                query,
			                null);
		}

        public AddressBookResponse get(AddressBookClient addressBookClient,
                Queue<ServerData> servers,
                String namespace,
                String tenantId,
                String path,
                String query,
                MultivaluedMap<String, Object> headers) {
					return new Get(Setter
						.withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
						.andCommandKey(HystrixCommandKey.Factory.asKey(servers.peek().getBaseUrl()))
						.andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(servers.peek().getBaseUrl())),
						addressBookClient, this.settings, servers, this.task, namespace, tenantId, path, query, headers)
						.execute();
		}
    }

    public static ABSCommandWithSettings with(AddressBookSettings addressBookSettings, SsmsDataSyncTask task) {
        return new ABSCommandWithSettings(addressBookSettings, task);
    }


    ABSv3Command(Setter setter,
                 AddressBookClient addressBookClient,
                 AddressBookSettings addressBookSettings,
                 Queue<ServerData> servers,
                 SsmsDataSyncTask task,
                 String namespace,
                 String tenantId,
                 String path,
                 String query) {
    	this(setter, addressBookClient, addressBookSettings, servers, task, namespace, tenantId, path, query, null);
    };
    
    ABSv3Command(Setter setter,
                 AddressBookClient addressBookClient,
                 AddressBookSettings addressBookSettings,
                 Queue<ServerData> servers,
                 SsmsDataSyncTask task,
                 String namespace,
                 String tenantId,
                 String path,
                 String query,
                 MultivaluedMap<String, Object> headers) {
        super(setter
                .andCommandPropertiesDefaults(
                        HystrixCommandProperties.Setter()
                        		.withExecutionIsolationStrategy(ExecutionIsolationStrategy.SEMAPHORE)
                        		.withExecutionIsolationSemaphoreMaxConcurrentRequests(
                        				addressBookSettings.getTaskHandlerCount() * 2)
                                .withFallbackIsolationSemaphoreMaxConcurrentRequests(
                                        addressBookSettings.getTaskHandlerCount() * 2)
                                .withExecutionTimeoutInMilliseconds(addressBookSettings.getTimeoutConnect() * 1000))
        );

        assert !servers.isEmpty() : "Server list may not be empty";
        assert addressBookClient != null : "AddressBookClient is required";

        this.setter = setter;
        this.server = servers.peek();
        this.fallbackServers = servers.stream().skip(1).collect(Collectors.toCollection(ConcurrentLinkedQueue::new));
        this.addressBookClient = addressBookClient;
        this.namespace = namespace;
        this.tenantId = tenantId;
        this.path = path;
        this.query = query;
        this.headers = headers;
        this.addressBookSettings = addressBookSettings;
        this.task = task;
    }

    void validateResponse(AddressBookResponse absResponse) throws SyncServiceException {
        int responseStatus = absResponse.getResponseStatus();
        
        if ((responseStatus >= 200 && responseStatus <= 299) 
        		|| responseStatus == HttpServletResponse.SC_CONFLICT // 409-Neither this nor 404 should make the circuit breaker
        		|| responseStatus == HttpServletResponse.SC_NOT_FOUND) { // 404-short-circuit, so we don't throw any exception here.
        	return;
        } else {        
			throw new SyncServiceException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
					String.format("Request with task[%s] to %s failed with status %d", this.task.toString(),
							this.server.getBaseUrl(), responseStatus));
        }
    }

    abstract ABSv3Command getFallbackCommand();

    @Override
    protected AddressBookResponse getFallback() {

        Throwable t = getExecutionException();
        String errMessage = (t != null) ? 
        		String.format("[%s]: %s", t.getClass().getSimpleName(),  t.getMessage())
        		: "<no error message>";
        

        if (this.fallbackServers.isEmpty()) {
            logger.warn(() ->
                    String.format("HystrixCommand [%s] with task [%s] against server [%s]: " +
                                    "no more fallback servers with error: %s",
                            this.toString(), task.toString(), server.getBaseUrl(), errMessage));

            return null;
        }

        logger.warn(() -> String.format("HystrixCommand [%s] with task %s falls back from %s to %s with error: %s",
                this.getClass().getSimpleName(),
                this.task,
                this.server.getBaseUrl(),
                this.fallbackServers.peek().getBaseUrl(), errMessage));

        return this.getFallbackCommand()
                .execute();
    }

    static class Put extends ABSv3Command {

        Put(Setter setter,
            AddressBookClient addressBookClient,
            AddressBookSettings settings,
            Queue<ServerData> servers,
            SsmsDataSyncTask task,
            String namespace,
            String tenantId,
            String path,
            String query,
            Object messageBody) {
            super(setter, addressBookClient, settings, servers, task, namespace, tenantId, path, query);
            this.messageBody = messageBody;
        }


        @Override
        ABSv3Command getFallbackCommand() {
            return new Put(Setter
                    .withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
                    .andCommandKey(HystrixCommandKey.Factory.asKey(fallbackServers.peek().getBaseUrl()))
                    .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(getThreadPoolKey() + "_Fallback")),
                    this.addressBookClient,
                    this.addressBookSettings,
                    this.fallbackServers,
                    this.task,
                    this.namespace,
                    this.tenantId,
                    this.path,
                    this.query,
                    this.messageBody);
        }

        @Override
        protected AddressBookResponse run() throws Exception {
        	long start = System.nanoTime();
        	try {
                AddressBookResponse response =
                        addressBookClient.put(server, namespace, this.tenantId, this.path, this.query, this.messageBody, this.task.getResourceName());
                logger.debug(() -> "PUT response-status: " + response.getResponseStatus());
                validateResponse(response);
                return response;
        	} finally {
        		long diff = TimeUnit.MILLISECONDS.convert(System.nanoTime()-start, TimeUnit.NANOSECONDS);
        		logger.debug(String.format("PUT [taskId=%s] execution time (ms): %d", task.getTaskId(), diff));
        	}

        }
    }

    static class Post extends ABSv3Command {

        Post(Setter setter,
             AddressBookClient addressBookClient,
             AddressBookSettings settings,
             Queue<ServerData> servers,
             SsmsDataSyncTask task,
             String namespace,
             String tenantId,
             String path,
             String query,
             Object messageBody) {
            super(setter, addressBookClient, settings, servers, task, namespace, tenantId, path, query);
            this.messageBody = messageBody;
        }


        @Override
        ABSv3Command getFallbackCommand() {
            return new Post(Setter
                    .withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
                    .andCommandKey(HystrixCommandKey.Factory.asKey(fallbackServers.peek().getBaseUrl()))
                    .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(getThreadPoolKey() + "_Fallback")),
                    this.addressBookClient,
                    this.addressBookSettings,
                    this.fallbackServers,
                    this.task,
                    this.namespace,
                    this.tenantId,
                    this.path,
                    this.query,
                    this.messageBody);
        }

        @Override
        protected AddressBookResponse run() throws Exception {
            AddressBookResponse response =
                    addressBookClient.post(server, namespace, this.tenantId, this.path, this.query, this.messageBody, this.task.getResourceName());
            logger.debug(() -> "POST response-status: " + response.getResponseStatus());
            validateResponse(response);
            return response;
        }
    }

    static class Delete extends ABSv3Command {

        protected Delete(Setter setter,
                         AddressBookClient addressBookClient,
                         AddressBookSettings settings,
                         Queue<ServerData> servers,
                         SsmsDataSyncTask task,
                         String namespace,
                         String tenantId,
                         String path) {
            super(setter, addressBookClient, settings, servers, task, namespace, tenantId, path, null);
        }

        @Override
        ABSv3Command getFallbackCommand() {
            return new Delete(Setter
                    .withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
                    .andCommandKey(HystrixCommandKey.Factory.asKey(fallbackServers.peek().getBaseUrl()))
                    .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(getThreadPoolKey() + "_Fallback")),
                    this.addressBookClient,
                    this.addressBookSettings,
                    this.fallbackServers,
                    this.task,
                    this.namespace,
                    this.tenantId,
                    this.path);
        }

        @Override
        protected AddressBookResponse run() throws Exception {
            AddressBookResponse response = this.addressBookClient.delete(this.server, this.namespace, this.tenantId, this.path, this.task.getResourceName());
            logger.debug(() -> "DELETE response-status: " + response.getResponseStatus());
            validateResponse(response);
            return response;
        }
    }

    static class Get extends ABSv3Command {

        protected Get(Setter setter,
                         AddressBookClient addressBookClient,
                         AddressBookSettings settings,
                         Queue<ServerData> servers,
                         SsmsDataSyncTask task,
                         String namespace,
                         String tenantId,
                         String path,
                         String query,
                         MultivaluedMap<String, Object> headers) {
            super(setter, addressBookClient, settings, servers, task, namespace, tenantId, path, query, headers);
        }

        @Override
        ABSv3Command getFallbackCommand() {
            return new Get(Setter
                    .withGroupKey(HystrixCommandGroupKey.Factory.asKey(GROUP_KEY))
                    .andCommandKey(HystrixCommandKey.Factory.asKey(fallbackServers.peek().getBaseUrl()))
                    .andThreadPoolKey(HystrixThreadPoolKey.Factory.asKey(getThreadPoolKey() + "_Fallback")),
                    this.addressBookClient,
                    this.addressBookSettings,
                    this.fallbackServers,
                    this.task,
                    this.namespace,
                    this.tenantId,
                    this.path,
                    this.query,
                    this.headers);
        }

        @Override
        protected AddressBookResponse run() throws Exception {
            AddressBookResponse response = this.addressBookClient.get(this.server, this.namespace, this.tenantId, this.path, this.query, this.headers, this.task.getResourceName());
            logger.debug(() -> "GET response-status: " + response.getResponseStatus());
            validateResponse(response);
            return response;
        }
    }
}
