package com.kobil.ssms.kernel.logic.logic.task;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import javax.management.MBeanServer;
import javax.management.ObjectName;

import org.apache.commons.lang.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.config.ConfigParameter;
import com.kobil.ssms.kernel.logic.logic.jmx.AnnotatedStandardMXBean;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.task.ScheduledSsmsTask.Information;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;

/**
 * 
 * This class provides wrapper class of ScheduleThreadPoolExecutor for executing any SSMS Task(Thread).
 *  
 * @author Tarana Desai
 *
 */

@ApplicationScoped
public class SsmsTasksManager implements SsmsTasksManagerMXBean {

	private static final Logger logger = LogManager.getLogger(SsmsTasksManager.class);

	private static final int MINUTES_IN_DAY = 24 * 60;
	private static final int KEEP_ALIVE_TIME = 300; // 5 Minutes
	private static final TimeUnit KEEP_ALIVE_TIME_UNIT = TimeUnit.SECONDS;
	private static final int FUTURE_WAITING_FOR_COMPLETION_PERIOD = 10000;
	private static final String MAIN_EXECUTOR_NAME = "Main";
	private static final String ONE_SHOT_TASK_EXECUTOR_NAME = "OneShotTask";

	@Inject
	private LocalConfigProvider configProvider;

	@Inject
	private CalculateConfigValue calculateConfigValue;

	@Inject
	TraceManager traceManager;

	private ScheduledThreadPoolExecutor executor;
	private ScheduledThreadPoolExecutor oneShotTaskExecutor;

	private ConcurrentMap<String, ScheduledSsmsTask> tasksMap = new ConcurrentHashMap<>();

	@PostConstruct
	public void init() {
		executor = createExecutor(ConfigParameter.KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE, MAIN_EXECUTOR_NAME);
		oneShotTaskExecutor = createExecutor(ConfigParameter.KERNEL_ONE_SHOT_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE, ONE_SHOT_TASK_EXECUTOR_NAME);

		SsmsNodeType ssmsNodeType = SettingsProducer.getNodeType();
		try {
			MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
			ObjectName mBeanName = new ObjectName("com.kobil.ssms.kernel.monitoring:type=" + ssmsNodeType.name() + ",name=SsmsTasksManager");
			mBeanServer.registerMBean(new AnnotatedStandardMXBean(this, SsmsTasksManagerMXBean.class), mBeanName);
			logger.info("MBean for SsmsTasksManager for node " + ssmsNodeType.name() + " registered with name: " + mBeanName.toString());
		} catch (Exception e) {
			logger.warn("Could not register MBean for SsmsTasksManager for node " + ssmsNodeType.name(), e);
		}
	}

	private ScheduledThreadPoolExecutor createExecutor(ConfigParameter configParameter, String executorName) {
		int noOfParallelRequest = calculateConfigValue.getConfigurationValue(
				configParameter,
				configProvider.getLocalConfig().getScalabilityFactor());

		ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(noOfParallelRequest);
		executor.setKeepAliveTime(KEEP_ALIVE_TIME, KEEP_ALIVE_TIME_UNIT);
		executor.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);

		logger.info("Ssms task {} executor initialized successfully with core_pool_size:{}, keep_alive_time:{} {}",  executorName, noOfParallelRequest, KEEP_ALIVE_TIME, KEEP_ALIVE_TIME_UNIT.name());
		return executor;
	}

	/**
	 * This method schedule the executing of the {@link SsmsTask} daily starting from
	 * specific {@code initialExecutionTime}. <br>
	 * If a node already has an {@link SsmsTask} with the same name - then existing
	 * job will be cancelled and replaced by newly created {@link SsmsTask} that
	 * will also run daily
	 *
	 * <br>
	 * <br>
	 * Supports only {@link SsmsTaskExecutionType#INTERVAL} tasks
	 *
	 * @param ssmsTask             - task to be executed DAILY
	 * @param initialExecutionTime - {@link LocalTime} when the job should run daily
	 * @throws SsmsTaskException
	 */
	public void executeDaily(SsmsTask ssmsTask, LocalTime initialExecutionTime) throws SsmsTaskException {
		validateTask(ssmsTask, SsmsTaskExecutionType.INTERVAL);
		long initialDelay = LocalTime.now().until(initialExecutionTime, ChronoUnit.MINUTES);
		initialDelay = (initialDelay < 0) ? (MINUTES_IN_DAY + initialDelay) : initialDelay;
		logger.info("Configuring {} to start with initial delay {} with interval {} {}", ssmsTask.getTaskName(),
				initialDelay, MINUTES_IN_DAY, TimeUnit.MINUTES);
		rescheduleAtFixedRate(ssmsTask, initialDelay, MINUTES_IN_DAY, TimeUnit.MINUTES);

		traceManager
				.addAnnotation(() -> Constants.TRACING_DESCRIPTION_SSMS_TASKS_SCHEDULING,
						() -> new TraceAttributesBuilder().add(Constants.TRACING_TASK_NAME, ssmsTask.getTaskName())
								.add(Constants.TRACING_INFO_ATTR,
										String.format("SsmsTasksManager scheduled %s to run every %d %s",
												ssmsTask.getTaskName(), MINUTES_IN_DAY, TimeUnit.MINUTES.toString()))
								.build());
	}

	/**
	 * This method schedule the executing of the {@link SsmsTask} regularly with specific
	 * interval between executions. <br>
	 * If a node already has an {@link SsmsTask} with the same name - then existing
	 * job will be cancelled and replaced by newly created {@link SsmsTask}
	 *
	 * <br>
	 * <br>
	 * Supports only {@link SsmsTaskExecutionType#INTERVAL} tasks
	 *
	 * @param ssmsTask     - task to be executed regularly
	 * @param initialDelay - delay after which the 1st execution will start
	 * @param interval     - interval between executions
	 * @param timeUnit     - {@link TimeUnit} of the initialDelay and interval
	 *                     parameters
	 * @throws SsmsTaskException
	 */
	public void executeWithInterval(SsmsTask ssmsTask, int initialDelay, int interval, TimeUnit timeUnit)
			throws SsmsTaskException {
		validateTask(ssmsTask, SsmsTaskExecutionType.INTERVAL);
		logger.info("Configuring {} to start with initial delay {} with interval {} {}", ssmsTask.getTaskName(),
				initialDelay, interval, timeUnit);
		rescheduleAtFixedRate(ssmsTask, initialDelay, interval, timeUnit);
		traceManager.addAnnotation(() -> Constants.TRACING_DESCRIPTION_SSMS_TASKS_SCHEDULING,
				() -> new TraceAttributesBuilder().add(Constants.TRACING_TASK_NAME, ssmsTask.getTaskName())
						.add(Constants.TRACING_INFO_ATTR,
								String.format("SsmsTasksManager scheduled %s to run every %d %s",
										ssmsTask.getTaskName(), interval, timeUnit.toString()))
						.build());
	}

	/**
	 * This method execute the {@link SsmsTask} once. Should be used for
	 * one-shot background tasks and {@link AlwaysRunningSsmsTask}. <br>
	 * If {@code ssmsTask} is an instance of {@link AlwaysRunningSsmsTask} - then
	 * the job will be registered in {@link SsmsTasksManager} {@code tasksMap}.
	 * Otherwise the job will be simply submitted without registering. <br>
	 * <br>
	 * Supports only {@link SsmsTaskExecutionType#ALWAYS_RUNNING} and
	 * {@link SsmsTaskExecutionType#ONE_SHOT} tasks
	 *
	 * @param ssmsTask - task to be executed ONCE!
	 * @throws SsmsTaskException
	 */
	public void execute(SsmsTask ssmsTask) throws SsmsTaskException {
		validateTask(ssmsTask, SsmsTaskExecutionType.ALWAYS_RUNNING, SsmsTaskExecutionType.ONE_SHOT);
		logger.debug("(Re)Starting {} task", ssmsTask.getTaskName());
		startTask(ssmsTask);
		traceManager
				.addAnnotation(() -> Constants.TRACING_DESCRIPTION_SSMS_TASKS_SCHEDULING,
						() -> new TraceAttributesBuilder().add(Constants.TRACING_TASK_NAME, ssmsTask.getTaskName())
								.add(Constants.TRACING_INFO_ATTR,
										String.format("SsmsTasksManager submitted %s", ssmsTask.getTaskName()))
								.build());
	}

	/**
	 * Returns collection containing short details for each {@link SsmsTask}
	 * registered in {@link SsmsTasksManager} in the current node
	 *
	 * @return {@link List} of {@link Information}
	 */
	public List<Information> getTasksInformation() {
		return tasksMap.values().stream().map(ScheduledSsmsTask::getInformation)
				.sorted(Comparator.comparing(Information::getName)).collect(Collectors.toList());
	}

	/**
	 * Drop all {@link SsmsTask}s currently existed/scheduled. <br>
	 * Cancel all {@link Future} instances registered, cleans up {@code tasksMap}
	 */
	private void destroyAllTasks() {
		tasksMap.keySet().stream().forEach(this::destroyTask);
	}

	/**
	 * Drop a {@link SsmsTask} currently existed/scheduled by its name. <br>
	 * Cancel a {@link Future} instance associated with {@code taskName}, removes an
	 * entry from {@code tasksMap}
	 *
	 * @param taskName - name of {@link SsmsTask}
	 *
	 * @return <code>true</code> - if a task with {@code taskName} was present in
	 *         map and successfully removed, otherwise - <code>false</code>
	 */
	public boolean destroyTask(String taskName) {
		logger.info("Destroying {}...", taskName);
		ScheduledSsmsTask scheduledSsmsTask = tasksMap.get(taskName);
		SsmsTask existingSsmsTask = scheduledSsmsTask != null ? scheduledSsmsTask.getSsmsTask() : null;
		if (existingSsmsTask != null
				&& SsmsTaskExecutionType.ALWAYS_RUNNING == existingSsmsTask.getSsmsTaskExecutionType()) {
			((AlwaysRunningSsmsTask) existingSsmsTask).shutdown();
		}
		cancelFutureAssociatedWithTask(scheduledSsmsTask);
		return tasksMap.remove(taskName) != null;
	}

	/**
	 * @param taskName - name of {@link SsmsTask}
	 *
	 * @return <code>true</code> - if a task with {@code taskName} is present in map
	 *         and {@link Future} exists <br>
	 *         otherwise - <code>false</code>
	 */
	public boolean isRunning(String taskName) {
		return taskName != null && tasksMap.get(taskName) != null && tasksMap.get(taskName).getFuture() != null;
	}

	public void destroySsmsTaskManager() {
		logger.info("SsmsTaskManager will destroy all tasks"); // TODO how can we log, who called us
		destroyAllTasks();

		destroyExecutor(executor, MAIN_EXECUTOR_NAME);
		destroyExecutor(oneShotTaskExecutor, ONE_SHOT_TASK_EXECUTOR_NAME);
	}

	private void destroyExecutor(ScheduledThreadPoolExecutor executor, String executorName) {
		logger.info(
				"Before DESTROYING Ssms tasks of {} executor core_pool_size:{}, current pool_size {}, current active threads: {}, current queue_size : {} \n",
				executorName, executor.getCorePoolSize(), executor.getPoolSize(), executor.getActiveCount(),
				executor.getQueue().size());

		executor.shutdown();

		try {
			if (executor.awaitTermination(60, TimeUnit.SECONDS)) {
				logger.info("Ssms task {} executor completed units of work successfully.", executorName);
			} else {
				logger.info(
						"Before SHUTTING DOWN Ssms tasks core_pool_size:{}, current pool_size {}, current active threads: {}, current queue_size : {}",
						executor.getCorePoolSize(), executor.getPoolSize(), executor.getActiveCount(),
						executor.getQueue().size());

				logger.warn("Cannot execute tasks in allowed time period. trying to shutdown ssms executor now.");

				executor.shutdownNow();
			}
		} catch (InterruptedException e) {
			logger.error("Could not dispose Ssms task Executor.", e);
		}
	}
	
	public int getActiveCount() {
		return executor.getActiveCount();
	}

	public int getActiveCountOneShotTask() {
		return oneShotTaskExecutor.getActiveCount();
	}
	
	public long getTaskCount() {
		return executor.getTaskCount();
	}

	public long getTaskCountOneShotTask() {
		return oneShotTaskExecutor.getTaskCount();
	}

	public int getPoolSize() {
		return executor.getPoolSize();
	}

	public int getPoolSizeOneShotTask() {
		return oneShotTaskExecutor.getPoolSize();
	}
	
	public int getLargestPoolSize() {
		return executor.getLargestPoolSize();
	}

	public int getLargestPoolSizeOneShotTask() {
		return oneShotTaskExecutor.getLargestPoolSize();
	}

	private void startTask(SsmsTask ssmsTask) throws SsmsTaskException {
		if (SsmsTaskExecutionType.ALWAYS_RUNNING == ssmsTask.getSsmsTaskExecutionType()) {
			logCurrentStateOfExecutor(executor);
			ScheduledSsmsTask currentAlwaysRunningSsmsTask = tasksMap.get(ssmsTask.getTaskName());
			SsmsTask existingSsmsTask = currentAlwaysRunningSsmsTask != null
					? currentAlwaysRunningSsmsTask.getSsmsTask()
					: null;
			if (existingSsmsTask != null) {
				((AlwaysRunningSsmsTask) existingSsmsTask).shutdown();
			}

			cancelFutureAssociatedWithTask(ssmsTask.getTaskName());
			Future<?> newFuture = executor.submit(ssmsTask);
			updateSsmsTasksMap(ssmsTask, newFuture);
		} else if (SsmsTaskExecutionType.ONE_SHOT == ssmsTask.getSsmsTaskExecutionType()) {
			logCurrentStateOfExecutor(oneShotTaskExecutor);
			oneShotTaskExecutor.execute(ssmsTask);
		} else {
			throw new SsmsTaskException(String.format("Ssms Task %s with type %s cannot be executed in this way",
					ssmsTask.getTaskName(), ssmsTask.getSsmsTaskExecutionType().toString()));
		}

	}

	private void rescheduleAtFixedRate(SsmsTask ssmsTask, long initialDelay, long period, TimeUnit unit) {

		cancelFutureAssociatedWithTask(ssmsTask.getTaskName());

		Future<?> newFuture = null;
		if (period > 0) {
			logCurrentStateOfExecutor(executor);
			newFuture = executor.scheduleAtFixedRate(ssmsTask, initialDelay, period, unit);
		}

		updateSsmsTasksMap(ssmsTask, newFuture);
	}

	private void cancelFutureAssociatedWithTask(String ssmsTaskName) {
		cancelFutureAssociatedWithTask(tasksMap.get(ssmsTaskName));
	}

	private void cancelFutureAssociatedWithTask(ScheduledSsmsTask scheduledSsmsTask) {
		Future<?> existingFuture = scheduledSsmsTask != null ? scheduledSsmsTask.getFuture() : null;
		if (existingFuture != null) {
			if (scheduledSsmsTask.getSsmsTask() != null
					&& SsmsTaskExecutionType.ALWAYS_RUNNING == scheduledSsmsTask.getSsmsTask().getSsmsTaskExecutionType()) {
				String ssmsTaskName = scheduledSsmsTask.getSsmsTask().getTaskName();
				try {
					existingFuture.get(FUTURE_WAITING_FOR_COMPLETION_PERIOD, TimeUnit.MILLISECONDS);
				} catch (InterruptedException | ExecutionException | TimeoutException e) {
					logger.warn("Unexpected exception during waiting for completion of SsmsTask " + ssmsTaskName, e);
				} catch (CancellationException ce) {
					logger.warn("CancellationException during waiting for completion of SsmsTask " + ssmsTaskName, ce);
				}
			}
			existingFuture.cancel(false);
		}
	}

	private void updateSsmsTasksMap(SsmsTask ssmsTask, Future<?> newFuture) {
		if (newFuture != null) {
			tasksMap.put(ssmsTask.getTaskName(), new ScheduledSsmsTask(ssmsTask, newFuture));
		} else {
			tasksMap.remove(ssmsTask.getTaskName());
		}
	}

	private void validateTask(SsmsTask ssmsTask, SsmsTaskExecutionType... allowedExecutionTypes)
			throws SsmsTaskException {
		if (ssmsTask == null) {
			throw new SsmsTaskException("Ssms Task cannot be null");
		}
		if (allowedExecutionTypes.length > 0
				&& !ArrayUtils.contains(allowedExecutionTypes, ssmsTask.getSsmsTaskExecutionType())) {
			throw new SsmsTaskException(String.format("Ssms Task %s with type %s cannot be executed in this way",
					ssmsTask.getTaskName(), ssmsTask.getSsmsTaskExecutionType()));
		}
	}

	private void logCurrentStateOfExecutor(ScheduledThreadPoolExecutor executor) {
		if (logger.isTraceEnabled()) {
			logger.trace("Ssms task manager current_pool_size:{}, current_active_ threads: {}, current_queue_size:{}",
					executor.getPoolSize(), executor.getActiveCount(), executor.getQueue().size());
		}
	}
	public <T> Future<T> submit(Callable<T> task) {
		logCurrentStateOfExecutor(executor);
		return executor.submit(task);
	}
	public Future<?> submit(Runnable task) {
		logCurrentStateOfExecutor(executor);
		return executor.submit(task);
	}

	public <T> Future<T> submit(Runnable task, T result) {
		logCurrentStateOfExecutor(executor);
		return executor.submit(task, result);
	}

	@Override
	public long getCompletedTaskCount() {
		return executor.getCompletedTaskCount();
	}

	@Override
	public long getCompletedTaskCountOneShotTask() {
		return oneShotTaskExecutor.getCompletedTaskCount();
	}

	@Override
	public int getMaximumPoolSize() {
		return executor.getMaximumPoolSize();
	}

	@Override
	public int getMaximumPoolSizeOneShotTask() {
		return oneShotTaskExecutor.getMaximumPoolSize();
	}

	@Override
	public int getQueueSize() {
		return executor.getQueue().size();
	}

	@Override
	public int getQueueSizeOneShotTask() {
		return oneShotTaskExecutor.getQueue().size();
	}

	@Override
	public int getCorePoolSize() {
		return executor.getCorePoolSize();
	}

	@Override
	public int getCorePoolSizeOneShotTask() {
		return oneShotTaskExecutor.getCorePoolSize();
	}
}
