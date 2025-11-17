package com.kobil.ssms.kernel.logic.jgroups.communicator;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import javax.enterprise.inject.Vetoed;
import javax.management.MBeanServer;
import javax.management.MBeanServerFactory;
import javax.validation.constraints.NotNull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgroups.Address;
import org.jgroups.JChannel;
import org.jgroups.Message.Flag;
import org.jgroups.blocks.MethodCall;
import org.jgroups.blocks.RequestOptions;
import org.jgroups.blocks.ResponseMode;
import org.jgroups.conf.ConfiguratorFactory;
import org.jgroups.conf.ProtocolConfiguration;
import org.jgroups.conf.ProtocolStackConfigurator;
import org.jgroups.jmx.JmxConfigurator;
import org.jgroups.util.NameCache;
import org.jgroups.util.RspList;
import org.jgroups.util.Util;

import com.kobil.ssms.UsedOutsideOfCDIContext;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.SsmsJgroupsMethodInvoker;
import com.kobil.ssms.kernel.logic.jgroups.async.SsmsRpcDispatcher;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.NodeConfig;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;

/**
 * 
 * @author Simon Kulessa
 * 
 */
@UsedOutsideOfCDIContext
@Vetoed
public class Communicator {

	private static final Logger logger = LogManager.getLogger(Communicator.class);

	public static final short BY_METHOD_NAME_AND_SIGNATURE = 0;//not used
	public static final short BY_METHOD_ID = 1;

	private static final String SYSTEMPROP_JGROUPS_BIND_ADDR = "jgroups.bind_addr";
	static final String JGROUP_CONF_MCAST_PORT = "mcast_port";
	static final String JGROUP_CONF_BIND_PORT = "bind_port";
	static final String JGROUP_CONF_UDP = "UDP";
	static final String JGROUP_CONF_TCPGOSSIP = "TCPGOSSIP";
	static final String JGROUP_CONF_TCPGOSSIP_INITIAL_HOSTS = "initial_hosts";
	static final String JGROUP_CONF_FD_SOCK = "FD_SOCK";
	static final String JGROUP_CONF_FD_SOCKS_PORT = "start_port";
	static final String JGROUP_CONF_VERIFY_SUSPECT = "VERIFY_SUSPECT";
	static final String JGROUP_CONF_UDP_BIND_ADDR = "bind_addr";
	static final String JGROUP_CONF_VERIFY_SUSPECT_BIND_ADDR = "bind_addr";
	static final String JGROUP_CONF_FD_SOCK_BIND_ADDR = "bind_addr";

	private JChannel channel = null;
	private SsmsRpcDispatcher dispatcher = null;

	private final String memberName;
	private volatile long timeout;

	private File config;

	/** Acts as target for RPC calls and resolves methodIds for that */
	private final ServerLogic serverLogic;

	private final List<JChannel> channelList = new ArrayList<>();
	private ProtocolStackConfigurator configurator;
	private String clusterName;

	private JgroupsTraceHandler traceHandler;
	
	private TraceManager traceManager;

	ClusterMembershipManager clusterMembershipManager;
	MembershipLogic membershipLogic;

	Communicator(String memberName, File config, ServerLogic serverLogic) throws LogicLayerException {
		this.memberName = memberName;
		setConfig(config);

		this.serverLogic = serverLogic;
		this.clusterMembershipManager = new ClusterMembershipManager();
	}

	protected String getMemberName() {
		return memberName;
	}

	private synchronized void setConfig(File config) throws LogicLayerException {

		if (!config.exists() || !config.isFile()) {
			throw new LogicLayerException(CommunicationErrorCodes.CONFIGURATION_NOT_FOUND,
					"Configuration not found (" + config.getAbsolutePath() + ")");
		}

		this.config = config;
	}

	synchronized void init(KernelSettings kernelSettings, NodeConfig nodeConfig) throws LogicLayerException {

		if (this.channel != null) {
			throw new LogicLayerException(CommunicationErrorCodes.COMMUNICATOR_IS_ALREADY_INITIALIZED,
					"Communicator has already been initialized");
		}

		System.setProperty("java.net.preferIPv4Stack", "true");
		System.setProperty("java.net.preferIPv4Addresses", "true");
		System.setProperty("java.net.preferIPv6Addresses", "false");

		try {
			this.configurator = configureProtocolStack(kernelSettings, nodeConfig);
			this.clusterName = kernelSettings.getClusterName();
			this.channel = createChannel(this.memberName, clusterName);

			registerJGroupsToJmx(this.channel);

			logger.info("connected to cluster: {}", channel.getClusterName());
			logger.info("channel's address: {}", channel.getAddressAsString());

			this.channelList.add(channel);
			this.timeout = kernelSettings.getClusterResponseTimeout();

			this.dispatcher = new SsmsRpcDispatcher(this.channel, this.serverLogic);
			this.dispatcher.setMembershipListener(clusterMembershipManager);
			this.dispatcher.asyncDispatching(true);
			this.dispatcher.setMethodInvoker(new SsmsJgroupsMethodInvoker());

		} catch (RuntimeException | LogicLayerException e) {
			throw e;
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.COMMUNICATOR_COULD_NOT_BE_INITIALIZED,
					"The initialization of the JGroups failed", e);
		}

		this.clusterMembershipManager.init(this, channel.getView());
		this.traceHandler = getTraceHandler();
		
		this.traceManager = getTraceManager();
	}

	/**
	 * @return
	 */
	TraceManager getTraceManager() {
		return CDIUtils.getReference(TraceManager.class);
	}

	private void registerJGroupsToJmx(JChannel channel) {
		MBeanServerFactory.findMBeanServer(null).stream().findFirst()
				.ifPresent(server -> tryRegisterChannelToMbeanServer(server, channel));
	}

	private void tryRegisterChannelToMbeanServer(MBeanServer server, JChannel channel) {
		try {
			JmxConfigurator.registerChannel(channel, server, channel.getClusterName() + "_" + channel.getName());
		} catch (Exception e) {
			logger.warn("Failed to register channel at MBeanServer", e);
		}
	}

	private JChannel createChannel(String memberName, String clusterName) throws Exception {
		logger.info("Creating channel for member '{}' in cluster '{}'", memberName, clusterName);
		JChannel ch = new JChannel(configurator);
		ch.setName(memberName);
		ch.connect(clusterName);
		logger.info("Channels's LocalPhysicalAddress: {}", ch.getProtocolStack().getTransport().getLocalPhysicalAddress());
		if (logger.isDebugEnabled()) {
			logger.debug(ch.toString(true).replace("\n", "; ")); 
			logger.debug(ch.getProtocolStack().printProtocolSpecAsPlainString().replace("\n", "; "));
		} else {
			logger.info("Channels's info: {}", ch.toString(false).replace("\n", "; "));
		}
		// no more detailed info: logger.info(ch.getProtocolStack().getTransport().getBindAddress());
		// this is the configured not the really bound port: logger.info(ch.getProtocolStack().getTransport().getBindPort());
		// is always null: logger.info(ch.getProtocolStack().getTransport().getLocalAddress()); 

		return ch;
	}

	private ProtocolStackConfigurator configureProtocolStack(KernelSettings kernelSettings, NodeConfig nodeConfig)
			throws LogicLayerException {

		ProtocolStackConfigurator configurator;
		try {
			configurator = ConfiguratorFactory.getStackConfigurator(this.config.getAbsolutePath());
		} catch (RuntimeException e) {
			throw e;
		} catch (IOException e) {
			throw new LogicLayerException(CommunicationErrorCodes.CONFIGURATION_INVALID,
					"Content of the configuration file could not be parsed", e);
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.CONFIGURATION_INVALID,
					"Failed to process the configuration file", e);
		}

		// This check is only here, because JUnit Tests can not handle CDIUtils
		if (membershipLogic == null) {
			membershipLogic = CDIUtils.getReference(MembershipLogic.class);
		}

		membershipLogic.updateClusterInformations(memberName, new HashMap<>());

		List<ProtocolConfiguration> protocols = configurator.getProtocolStack();

		boolean putUdpPort = false;
		String networkAdapterIp = nodeConfig.getNetworkAdapterIP();
		if (networkAdapterIp != null) {
			networkAdapterIp = networkAdapterIp.trim();
			if (networkAdapterIp.length() > 0) {
				logger.info("Network Adapter IP: {}", networkAdapterIp);
			} else {
				logger.info("Network Adapter IP for cluster network not set. Will use any adapter.");
				networkAdapterIp = null;
			}
		}

		for (ProtocolConfiguration protocol : protocols) {
			if (protocol.getProtocolName().equals(JGROUP_CONF_TCPGOSSIP)) {
				Map<String, String> props = protocol.getProperties();

				String initialHosts = createGossipInitialHost(kernelSettings.getClusterRegistrationPort());
				if (!initialHosts.isEmpty()) {
					props.put(JGROUP_CONF_TCPGOSSIP_INITIAL_HOSTS, initialHosts);
					logger.info("Initial Hosts of the GossipRouter set internally (SSMS RegistrationNodes): {}", initialHosts);
				} else {
					logger.info("Initial Hosts of the GossipRouter set externally");
				}
				logger.info(protocol.toString());
			} else if (protocol.getProtocolName().equals(JGROUP_CONF_UDP) ||
					protocol.getProtocolName().equals("TCP")) {

				Map<String, String> props = protocol.getProperties();
				String port = Integer.toString(kernelSettings.getClusterCommunicationPort());
				props.put(JGROUP_CONF_BIND_PORT, port);
				logger.info("UDP Bind Port: {}", port);
				putUdpPort = true;

				if (networkAdapterIp != null) {
					props.put(JGROUP_CONF_UDP_BIND_ADDR, networkAdapterIp);
					System.setProperty(SYSTEMPROP_JGROUPS_BIND_ADDR, networkAdapterIp);
				}
				logger.info(protocol.toString());

			} else if (protocol.getProtocolName().equals(JGROUP_CONF_FD_SOCK)) {

				Map<String, String> props = protocol.getProperties();
				String port = Integer.toString(kernelSettings.getClusterRegistrationPort() + 1);
				props.put(JGROUP_CONF_FD_SOCKS_PORT, port);
				logger.info("FD_SOCK Start Port: {}", port);
				if (networkAdapterIp != null) {
					props.put(JGROUP_CONF_FD_SOCK_BIND_ADDR, networkAdapterIp);
				}
				logger.info(protocol.toString());

			} else if (protocol.getProtocolName().equals(JGROUP_CONF_VERIFY_SUSPECT)) {

				Map<String, String> props = protocol.getProperties();
				if (networkAdapterIp != null) {
					props.put(JGROUP_CONF_VERIFY_SUSPECT_BIND_ADDR, networkAdapterIp);
				}
				logger.info(protocol.toString());
			}
		}

		if (putUdpPort == false) {
			throw new LogicLayerException(CommunicationErrorCodes.CONFIGURATION_INVALID,
					"Unable to configure the udp bind_port");
		}

		logger.info("jgroups ProtocolStack: " + configurator.getProtocolStackString());
		return configurator;
	}

	private String createGossipInitialHost(int port) throws LogicLayerException {

		StringBuilder hosts = new StringBuilder();

		Map<String, SsmsNode> map = membershipLogic.retrieveRegistrationNodes();
		for (Entry<String, SsmsNode> entry : map.entrySet()) {

			if (hosts.length() > 0) {
				hosts.append(", ");
			}

		    String hostname = entry.getValue().getInternalUrl().getHost();
			hosts.append(hostname);
			hosts.append('[');
			hosts.append(port);
			hosts.append(']');

			resolveHostname2IP(hostname);
		}

		return hosts.toString();
	}

	private void resolveHostname2IP(String hostname) {
		try {
			InetAddress ipaddress = InetAddress.getByName(hostname);
			logger.info("Hostname '" + hostname + "' resolved to IP address " + ipaddress.getHostAddress());
		} catch (UnknownHostException e) {
			logger.warn("Could not resolve hostname to IP: " + hostname);
		}
	}

	JgroupsTraceHandler getTraceHandler() {
		return new JgroupsTraceHandler(this.dispatcher, this.clusterMembershipManager, memberName);
	}

	/**
	 * @return boolean is current channel is active
	 */
	boolean isActive() {
		return this.channel != null && this.channel.isOpen() && this.channel.isConnected();
	}

	/**
	 * Close all active channels to the cluster
	 */
	void close() {
		for(JChannel chanel: channelList) {
			try {
				if(chanel.isOpen() && chanel.isConnected()) {
					chanel.close();
				}
			} catch (Exception e) {
				logger.warn("Failed to close channel ["+chanel.getName()+"]", e);
			}
		}
		// JGroups documentation states that method 'disconnect' will leave the cluster; 'close' only closes the JChannel-object.
		// Nevertheless JF saw JGroups-traces, which correctly sent the 'cluster-leave'.
	}

	/**
	 * resolves jgroups address to SSMS node name
	 * @param addr to resolve
	 * @return resolved name
	 */
	public String resolveName(Address addr) {
		return NameCache.get(addr);
	}

	/**
	 * @return						the return value of the method that is invoked on server side
	 *
	 * @throws TimeoutException		in case of a timeout
	 * @throws Exception
	 */
	public <T> T unicast(Address dest, SsmsRpcMethodCall methodCall) throws Exception {

		assert (this.timeout > 0);

		RequestOptions options = new RequestOptions(ResponseMode.GET_FIRST, this.timeout).setFlags(Flag.OOB, Flag.DONT_BUNDLE);

		return unicast(dest, methodCall, options);
	}
	
	/**
	 * @throws Exception
	 * @throws TimeoutException		in case of a timeout
	 */
	public void unicastNoResponse(Address dest, SsmsRpcMethodCall methodCall) throws Exception {
		RequestOptions options = new RequestOptions(ResponseMode.GET_NONE, 0);
		unicast(dest, methodCall, options);
	}

	/**
	 * @return						the return value of the method that is invoked on server side
	 *
	 * @throws TimeoutException		in case of a timeout
	 * @throws Exception
	 */
	public <T> T unicast(Address dest, SsmsRpcMethodCall methodCall, RequestOptions options) throws Exception {

		if (!isActive()) {
			throw new LogicLayerException(CommunicationErrorCodes.CHANNEL_IS_NOT_ACTIVE, "Channel is inactive");
		}
		
		if(traceManager.isTracingEnable()) {
			return traceHandler.callTracedRemoteMethod(dest, methodCall, options);
		} else {
			return traceHandler.callRemoteMethod(dest, methodCall, options);
		}
	}

	public static @NotNull MethodCall prepareCall(@NotNull SsmsRpcMethodCall ssmsRpcMethodCall) {

		UUID tenantId = CDIUtils.getReference(TenantContext.class).getKsTenantId();

		return new MethodCall(BY_METHOD_ID, ssmsRpcMethodCall.getModuleID(), ssmsRpcMethodCall.getSsmsRpcScope(),
				ssmsRpcMethodCall.getMethodId(), ssmsRpcMethodCall.getSsmsSpanContext(), tenantId,
				ssmsRpcMethodCall.getArgs());
	}

	public static void logRpcPayload(String message, SsmsRpcMethodCall rpcCall, MethodCall jgrpCall) {
		if (logger.isDebugEnabled() == false) {
			return;
		}

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
			oos.writeObject(rpcCall);
			logger.debug("JGroups call '{}.{}' SSMS-Call {} jgrp {}", message, rpcCall.getMethodIdForLog(),
					baos.toByteArray().length, Util.objectToBuffer(jgrpCall));
		} catch (Exception e) {
			logger.debug("Error using jgrp serialization of MethodCall", e);
		}
	}

	/**
	 * Send the message specified by multicast to all nodes.
	 * 
	 * Implementation waits for answer of all nodes that are known to the {@link ClusterMembershipManager}. 
	 * I.e. the list of destinations is explicitly provided. 
	 * 
	 * @param methodCall specification of the reflection call to be done on the recipients
	 * @return Response list 
	 * @throws Exception
	 */
	public <T> RspList<T> multicast(SsmsRpcMethodCall methodCall) throws Exception {

		RequestOptions options = new RequestOptions(ResponseMode.GET_ALL, this.timeout).setFlags(Flag.OOB,
				Flag.DONT_BUNDLE);

		// dest == null means that we await answers from all nodes that we sent to.
		return multicast(null, methodCall, options);
	}

	/**
	 * @param methodCall
	 * @return
	 * @throws Exception
	 */
	public <T> RspList<T> multicastWithoutMe(SsmsRpcMethodCall methodCall) throws Exception {

		Address me = this.getClusterMembershipManager().retrieveMemberAddress(memberName);
		if (logger.isTraceEnabled()) {
			logger.trace("Sending without {} / address: {}", memberName, me);
		}
		RequestOptions options = new RequestOptions(ResponseMode.GET_ALL, this.timeout).exclusionList(me)
				.setFlags(Flag.OOB, Flag.DONT_BUNDLE);

		// dest == null means that we await answers from all nodes that we sent to.
		return multicast(null, methodCall, options);
	}

	public void multicastNoResponse(SsmsRpcMethodCall methodCall) throws Exception {
		RequestOptions options = new RequestOptions(ResponseMode.GET_NONE, 0);

		multicast(null, methodCall, options);
	}

	/**
	 * Multicast for all but me, no response is awaited. 
	 * 
	 * @param methodCall
	 * @throws Exception
	 */
	public void multicastNoResponseWithoutMe(SsmsRpcMethodCall methodCall) throws Exception {

		Address me = this.getClusterMembershipManager().retrieveMemberAddress(memberName);
		if (logger.isTraceEnabled()) {
			logger.trace("Sending without {} / address: {}; method={}", memberName, me, methodCall.getMethodIdForLog());
		}
		RequestOptions options = new RequestOptions(ResponseMode.GET_NONE, 0).exclusionList(me);

		multicast(null, methodCall, options);
	}

	/** 
	 * sends to all services nodes (optionally without itself)
	 * @param methodCall
	 * @param withoutMe
	 * @throws Exception
	 */
	public void multicastServicesNoResponse(SsmsRpcMethodCall methodCall, boolean withoutMe) throws Exception {

		Collection<Address> address;
		Collection<Address> exclusionList = this.clusterMembershipManager.getManagementAddresses();
		if (withoutMe) {
			address = this.clusterMembershipManager.getServicesAddressesWithoutMe();
			exclusionList.add(this.clusterMembershipManager.retrieveMemberAddress(memberName));
		} else {
			address = this.clusterMembershipManager.getServicesAddresses();
		}
		Address[] exclusions = exclusionList.toArray(new Address[exclusionList.size()]);
		RequestOptions options = new RequestOptions(ResponseMode.GET_NONE, 0).exclusionList(exclusions);

		if (logger.isTraceEnabled()) {
			logger.trace("Sending method={}", methodCall.getMethodIdForLog());
		}

		multicast(address, methodCall, options);
	}

	/**
	 * @param dests
	 * @param methodCall
	 * @return
	 * @throws Exception
	 */
	public <T> RspList<T> multicast(Collection<Address> dests, SsmsRpcMethodCall methodCall) throws Exception {

		RequestOptions options = new RequestOptions(ResponseMode.GET_ALL, this.timeout).setFlags(Flag.OOB,
				Flag.DONT_BUNDLE);

		return multicast(dests, methodCall, options);
	}

	
	/**
	 * PLEASE DO NOT USE THIS FUNCTION DIRECTLY EXCEPT FOR TESTS.
	 * 
	 * @param <T> expected result type
	 * @param 
	 *     dests list of destination addresses, you await answer from (put {@code null} to await answers from all).
	 *     Please note that you can turn off waiting for answers by means of the RequestOptions.
	 * @param methodCall specification of the function that should be called on the recipient side using reflection.
	 * @param options request options
	 * @return list of responses of type T
	 * @throws Exception
	 */
	public <T> RspList<T> multicast(Collection<Address> dests, SsmsRpcMethodCall methodCall, RequestOptions options)
			throws Exception {

		if (!isActive()) {
			throw new LogicLayerException(CommunicationErrorCodes.CHANNEL_IS_NOT_ACTIVE, "Channel is inactive");
		}
		if(traceManager.isTracingEnable()) {
			return traceHandler.callTracedRemoteMethod(dests, methodCall, options);
		} else {
			return traceHandler.callRemoteMethod(dests, methodCall, options);
		}
	}

	public <T> RspList<T> multicastServices(SsmsRpcMethodCall methodCall, boolean withoutMe) throws Exception {
		Collection<Address> address;
		Collection<Address> exclusionList = this.clusterMembershipManager.getManagementAddresses();
		if (withoutMe) {
			address = this.clusterMembershipManager.getServicesAddressesWithoutMe();
			exclusionList.add(this.clusterMembershipManager.retrieveMemberAddress(memberName));
		} else {
			address = this.clusterMembershipManager.getServicesAddresses();
		}
		RequestOptions options = new RequestOptions(ResponseMode.GET_ALL, this.timeout)
				.setFlags(Flag.OOB, Flag.DONT_BUNDLE)
				.exclusionList(exclusionList.toArray(new Address[exclusionList.size()]));

		logger.trace(()->String.format("Sending method=%s", methodCall.getMethodIdForLog()));

		return multicast(address, methodCall, options);
	}

	/**
	 * Send multicast message to all management nodes.
	 * 
	 * @param <T>
	 * @param methodCall
	 * @param withoutMe
	 * @return
	 * @throws Exception
	 */
	public <T> RspList<T> multicastManagement(SsmsRpcMethodCall methodCall, boolean withoutMe) throws Exception {

		Collection<Address> address;
		Collection<Address> exclusionList = this.clusterMembershipManager.getServicesAddresses();
		if (withoutMe) {
			address = this.clusterMembershipManager.getManagementAddressesWithoutMe();
			exclusionList.add(this.clusterMembershipManager.retrieveMemberAddress(memberName));
		} else {
			address = this.clusterMembershipManager.getManagementAddresses();
		}
		
		RequestOptions options = new RequestOptions(ResponseMode.GET_ALL, this.timeout)
				.setFlags(Flag.OOB, Flag.DONT_BUNDLE)
				.exclusionList(exclusionList.toArray(new Address[exclusionList.size()]));

		if (logger.isTraceEnabled()) {
			logger.trace("Sending method={}", methodCall.getMethodIdForLog());
		}

		return multicast(address, methodCall, options);
	}

	/**
	 * @return cluster membership manager that is configured for this communicator.
	 */
	public ClusterMembershipManager getClusterMembershipManager() {
		return this.clusterMembershipManager;
	}

	/**
	 * @return timeout for cluster responses
	 */
	public long getTimeout() {
		return timeout;
	}

	/**
	 * @param timeout for cluster responses
	 */
	public void setTimeout(long timeout) {
		if (timeout <= 0) {
			throw new IllegalArgumentException("Cluster response timeout must not be zero or negative.");
		}
		this.timeout = timeout;
	}
}
