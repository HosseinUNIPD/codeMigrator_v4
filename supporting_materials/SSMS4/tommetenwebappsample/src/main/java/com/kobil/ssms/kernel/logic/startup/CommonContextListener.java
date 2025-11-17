package com.kobil.ssms.kernel.logic.startup;

import java.io.IOException;
import java.security.Provider;
import java.security.Security;
import java.util.List;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.codec.tlv.TagRegistry;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.exception.ConfigurationException;
import com.kobil.ssms.kernel.logic.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.JCEUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldRequestContext;

import iaik.security.provider.IAIK;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public abstract class CommonContextListener implements ServletContextListener {
	protected Logger logger;

	protected String nodeId;

	/**
	 * @see ServletContextListener#contextInitialized(ServletContextEvent)
	 */
	public final void contextInitialized(ServletContextEvent event) {

		// for WELD: disable beans.xml xsd validation (for speedup and independence of internet connection)
		System.setProperty("org.jboss.weld.xml.disableValidating", "true");

		// for Metro (JAX-WS) SOAP Web services: Disable the including of stack traces in soap fault messages
		System.setProperty("com.sun.xml.ws.fault.SOAPFaultBuilder.disableCaptureStackTrace", "false");

		System.setProperty("java.net.preferIPv4Stack", "true");
		
		// Enables  OpenCensus Trace Injector, that adds OpenCensus tracing data to log events
		System.setProperty("log4j2.ContextDataInjector",
				"io.opencensus.contrib.logcorrelation.log4j2.OpenCensusTraceContextDataInjector");
		WeldRequestContext requestContext = null;
		try {

			requestContext = WeldContextUtils.activateRequestContext(); 

			ServletContext context = event.getServletContext();
			initializeNodeType();
			
			MasterTenant masterTenant = CDIUtils.getReference(MasterTenant.class);
			TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
			try {
				tenantCtx.initTenantLight(masterTenant.getKsTenantId());
			} catch (KernelTenantException e) {
				throw new RuntimeException("Could not initialize tenant with master tenant", e);
			}
			
			/**
			 * init logger
			 */
			try {
				initializeLogger(context);
			} catch (IOException e) {
				throw new RuntimeException("FATAL: Error Error initializing logger, servlet not started.", e);
			}
			if (logger == null) {
				throw new RuntimeException(getClass().getName() + " must set logger reference");
			}
			
			/**
			 * init everything except logging
			 */
			try {
				if (!JCEUtils.isUnlimitedPolicy()) {
					throw new RuntimeException(
							"unlimited JCE policy not detected - ensure running in a JRE with unlimited JCE policy");
				}

				Provider iaik = new IAIK();
				if (Security.getProvider(iaik.getName()) == null) {
					logger.info("IAIK had not been installed yet. Inserting it at position 2.");
					Security.insertProviderAt(iaik, 2);
				}

				TagRegistry.registerTags();

				LocalConfigProvider localConfigProvider = CDIUtils.getReference(LocalConfigProvider.class);
				nodeId = localConfigProvider.getLocalNodeID();
				logger.info("nodeId resolved to " + nodeId);

				PermissionEscape permissionEscape = CDIUtils.getReference(PermissionEscape.class);
				permissionEscape.avoidLazyInitialization();

				logger.info("TODO out POC-JGROUPS");
//				KernelCommunicationLogic kernelCommunicationLogic = CDIUtils.getReference(KernelCommunicationLogic.class);
//				kernelCommunicationLogic.avoidLazyInitialization();

				try {
					DatabaseEncryption.createDbCiphers(localConfigProvider.getLocalConfig());
				} catch (DatabaseDecryptionException e1) {
					logger.fatal(e1);
					throw new RuntimeException("Couldn't get the database encryption key");
				}

				initializeWebAppSpecifics(context);

				checkOnStartupBeans(context);

				logToContextAndOptionallyToFile(context, "Application started.");

			} catch (RuntimeException re) {
				logger.error(re.getMessage(), re);
				throw re;
			}
		} finally {
			WeldContextUtils.deactivateRequestContext(requestContext);
		}
	}

	/**
	 * put your code for initializing the logger here.
	 * 
	 * @param context
	 * @throws IOException
	 */
	protected abstract void initializeLogger(ServletContext context) throws IOException;

	protected abstract void initializeNodeType();

	/**
	 * is called from {@link #contextInitialized(ServletContextEvent)} after the
	 * 
	 * Put every servlet-specific (webapp-mgt, webapp-svc, ...) initialization
	 * code here.
	 * 
	 * @param context
	 */
	protected abstract void initializeWebAppSpecifics(ServletContext context);

	/**
	 * @see ServletContextListener#contextDestroyed(ServletContextEvent)
	 */
	public final void contextDestroyed(ServletContextEvent event) {
		// TODO how can we log, who called us and why we are shutdown. The event is hard to log.
		ServletContext context = event.getServletContext();
		
		SsmsTasksManager ssmsTasksManager = CDIUtils.getReference(SsmsTasksManager.class);
		ssmsTasksManager.destroySsmsTaskManager();

		logger.info("TODO out POC-JGROUPS");
//		JgroupsCallsThreadPoolExecutor jgroupsCallsThreadPoolExecutor = CDIUtils.getReference(JgroupsCallsThreadPoolExecutor.class);
//		jgroupsCallsThreadPoolExecutor.destroyExecutor();
		
		TraceManager traceManager = CDIUtils.getReference(TraceManager.class);
		traceManager.shutdown();
		
		logToContextAndOptionallyToFile(context, "Tracing stopped");

		logToContextAndOptionallyToFile(context, "application(servlet) stopped with event=" + event.toString());
	}

	/**
	 * @param context
	 */
	private void checkOnStartupBeans(ServletContext context) {

		// run code on all classes that implement CheckedOnStartup
		List<CheckedOnStartup> checkedOnStartupBeans = CDIUtils.getReferences(CheckedOnStartup.class);
		for (CheckedOnStartup checkedOnStartupBean : checkedOnStartupBeans) {
			try {
				checkedOnStartupBean.startupCheck(nodeId);
			} catch (ConfigurationException e) {
				logToContextAndOptionallyToFile(context, "initialization of "
						+ checkedOnStartupBean.getClass().getName() + " failed");
				throw new RuntimeException(e);
			}
		}
	}

	private void logToContextAndOptionallyToFile(ServletContext context, String message) {
		context.log(message);
		if (logger != null) {
			logger.info(message);
		}
	}

	protected void startupNode() {
		logger.info("TODO out POC-JGROUPS");
//		JGroupsStartUp jGroupsStartUp = CDIUtils.getReference(JGroupsStartUp.class);
//		jGroupsStartUp.startupJGroups();
//
//		JgroupsCallsThreadPoolExecutor jgroupsCallsThreadPoolExecutor = CDIUtils.getReference(JgroupsCallsThreadPoolExecutor.class);
//		jgroupsCallsThreadPoolExecutor.invokeInit();

		ModuleManager moduleManager = CDIUtils.getReference(ModuleManager.class);
		moduleManager.startModules();
	}
}
