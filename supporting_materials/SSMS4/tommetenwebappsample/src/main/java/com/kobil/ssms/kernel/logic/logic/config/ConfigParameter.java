package com.kobil.ssms.kernel.logic.logic.config;

import org.jboss.weld.exceptions.IllegalArgumentException;

/**
 * This class contains all SSMS configuration parameters and the corresponding maximum values, which could be adjusted by the scalability factor.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public enum ConfigParameter {

	TOMCAT_MAX_THREADS("tomcat.maxThreads", 1200),
	TOMCAT_MAX_ACCEPT_COUNT("tomcat.acceptCount", 200),
	JGROUP_MAX_THREAD_POOL_SIZE("cluster.threadPoolSize", 100),
	KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE("kernelTaskExecutor.threadPoolSize", 200),
	KERNEL_ONE_SHOT_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE("kernelOneShotTaskExecutor.threadPoolSize", 400);

	private String key;

	private int value;

	ConfigParameter(String key, int value) {
		this.key = key;
		this.value = value;
	}

	public String getKey() {
		return key;
	}

	public int getScalabilityDefault() {
		return value;
	}

	public int getScalabilityDefault(String key) {

		if (key == null) {
			throw new IllegalArgumentException("key must not be null");
		}

		if (TOMCAT_MAX_THREADS.key.equals(key)) {
			return TOMCAT_MAX_THREADS.value;
		} else if (TOMCAT_MAX_ACCEPT_COUNT.key.equals(key)) {
			return TOMCAT_MAX_ACCEPT_COUNT.value;
		} else if (JGROUP_MAX_THREAD_POOL_SIZE.key.equals(key)) {
			return JGROUP_MAX_THREAD_POOL_SIZE.value;
		} else if (KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE.key.equals(key)) {
			return KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE.value;
		} else if (KERNEL_ONE_SHOT_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE.key.equals(key)) {
			return KERNEL_ONE_SHOT_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE.value;
		} else {
			throw new IllegalArgumentException("Invalid key: " + key + ".");
		}

	}

	public ConfigParameter getScalabilityConstant(String key) {

		if (key == null) {
			throw new IllegalArgumentException("key must not be null");
		}

		if (TOMCAT_MAX_THREADS.key.equals(key)) {
			return TOMCAT_MAX_THREADS;
		} else if (TOMCAT_MAX_ACCEPT_COUNT.key.equals(key)) {
			return TOMCAT_MAX_ACCEPT_COUNT;
		} else if (JGROUP_MAX_THREAD_POOL_SIZE.key.equals(key)) {
			return JGROUP_MAX_THREAD_POOL_SIZE;
		} else if (KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE.key.equals(key)) {
			return KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE;
		} else if (KERNEL_ONE_SHOT_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE.key.equals(key)) {
			return KERNEL_ONE_SHOT_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE;
		} else {
			throw new IllegalArgumentException("Invalid key: " + key + ".");
		}

	}

}
