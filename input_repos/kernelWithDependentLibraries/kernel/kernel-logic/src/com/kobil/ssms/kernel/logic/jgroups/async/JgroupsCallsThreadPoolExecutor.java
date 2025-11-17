package com.kobil.ssms.kernel.logic.jgroups.async;

import java.lang.management.ManagementFactory;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.management.MBeanServer;
import javax.management.ObjectName;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.jmx.AnnotatedStandardMXBean;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.task.ThreadPoolExecutorMXBean;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 * @author emil
 *
 */
@ApplicationScoped
public class JgroupsCallsThreadPoolExecutor implements ThreadPoolExecutorMXBean {

	private static final Logger logger = LogManager.getLogger(JgroupsCallsThreadPoolExecutor.class);

	private static final int INITIAL_POOL_SIZE = 20;
	private static final int KEEP_ALIVE_TIME_PERIOD = 300; // 5 Minutes
	private static final TimeUnit KEEP_ALIVE_TIME_UNIT = TimeUnit.SECONDS;

	private ThreadPoolExecutor executor;

	@PostConstruct
	public void init() {
		initializeExecutor();
		registerJMXBean();
	}

	public void execute(Runnable runnable) {
		executor.execute(runnable);
	}
	
	public void destroyExecutor() {
		logger.info(
				"Before DESTROYING JgroupsCallsThreadPoolExecutor core_pool_size:{}, current pool_size:{}, current active threads:{}, current queue_size:{}",
				executor.getCorePoolSize(), executor.getPoolSize(), executor.getActiveCount(),
				executor.getQueue().size());

		executor.shutdown();

		try {
			if (executor.awaitTermination(60, TimeUnit.SECONDS)) {
				logger.info("JgroupsCallsThreadPoolExecutor completed units of work successfully.");
			} else {
				logger.info(
						"Before SHUTTING DOWN JgroupsCallsThreadPoolExecutor core_pool_size:{}, current pool_size:{}, current active threads:{}, current queue_size:{}",
						executor.getCorePoolSize(), executor.getPoolSize(), executor.getActiveCount(),
						executor.getQueue().size());

				logger.warn("Cannot execute tasks in allowed time period. trying to shutdown JgroupsCallsThreadPoolExecutor now.");

				executor.shutdownNow();
			}
		} catch (InterruptedException e) {
			logger.error("Could not dispose JgroupsCallsThreadPoolExecutor.", e);
		}
	}

	@Override
	public int getActiveCount() {
		return executor.getActiveCount();
	}

	@Override
	public long getTaskCount() {
		return executor.getTaskCount();
	}

	@Override
	public int getPoolSize() {
		return executor.getPoolSize();
	}

	@Override
	public int getLargestPoolSize() {
		return executor.getLargestPoolSize();
	}

	@Override
	public long getCompletedTaskCount() {
		return executor.getCompletedTaskCount();
	}

	@Override
	public int getMaximumPoolSize() {
		return executor.getMaximumPoolSize();
	}

	@Override
	public int getQueueSize() {
		return executor.getQueue().size();
	}
	
	@Override
	public int getCorePoolSize() {
		return executor.getCorePoolSize();
	}

	/**
	 * This is dummy method introduced to invoke this bean initialization eagerly on
	 * Server startup because it MAY take too long to execute the first call.
	 */
	public void invokeInit() {
		// DON'T REMOVE!!!
	}
	
	private void registerJMXBean() {
		SsmsNodeType ssmsNodeType = SettingsProducer.getNodeType();
		try {
			MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
			ObjectName mBeanName = new ObjectName("com.kobil.ssms.kernel.monitoring:type=" + ssmsNodeType.name()
					+ ",name=JgroupsCallsThreadPoolExecutor");
			mBeanServer.registerMBean(new AnnotatedStandardMXBean(this, ThreadPoolExecutorMXBean.class), mBeanName);
			logger.info("MBean for JgroupsCallsThreadPoolExecutor for node {} registered with name: {}", ssmsNodeType,
					mBeanName);
		} catch (Exception e) {
			logger.warn("Could not register MBean for SsmsTasksManager for node " + ssmsNodeType.name(), e);
		}
	}

	private void initializeExecutor() {
		logger.info("JgroupsCallsThreadPoolExecutor initialization process ...");

		executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(INITIAL_POOL_SIZE);
		executor.setMaximumPoolSize(INITIAL_POOL_SIZE * 2);
		executor.setKeepAliveTime(KEEP_ALIVE_TIME_PERIOD, KEEP_ALIVE_TIME_UNIT);
		logger.info(
				"JgroupsCallsThreadPoolExecutor initialized successfully with core_pool_size:{}, max_pool_size:{}, keep_alive_time:{} {}.",
				executor.getCorePoolSize(), executor.getMaximumPoolSize(),
				executor.getKeepAliveTime(KEEP_ALIVE_TIME_UNIT), KEEP_ALIVE_TIME_UNIT);
	}
}
