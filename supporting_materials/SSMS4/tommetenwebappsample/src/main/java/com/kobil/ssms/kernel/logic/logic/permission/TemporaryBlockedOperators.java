package com.kobil.ssms.kernel.logic.logic.permission;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**Class manages operators, which are temporarily blocked.
 * <br>Blocking is triggered by providing wrong credentials at either login.jsp or calling a SOAP-MGT-method.
 * 
 * @author Joachim Frank
 *
 */
@ApplicationScoped
public class TemporaryBlockedOperators {
	private static Logger logger = LogManager.getLogger(TemporaryBlockedOperators.class);

	private static final int DEFAULT_BLOCK_DURATION = 2; // seconds
	
	private static final int BEFORE_TWO_DAYS_IN_MS = 2 * 24 * 3600 * 1000 * (-1);

	private static final int START_CLEANUP = 100; // When the map contains more entries than this number, delete those entries, which were elapsed before two days.

	private Map<String, OperatorBlockData> blockedOperators = new ConcurrentHashMap<>(30);

	public OperatorBlockData getBlockDataForOperator(String name) {
		return blockedOperators.get(name);
	}

	public void blockOperator(String name) {
		OperatorBlockData operatorBlockData = getBlockDataForOperator(name);
		int blockDuration = DEFAULT_BLOCK_DURATION;
		if (operatorBlockData != null) {
			blockDuration = operatorBlockData.getBlockDuration() * 2;
		}
		logger.info("Block operator " + name + " with blockDuration(sec)=" + blockDuration);
		blockedOperators.put(name, new OperatorBlockData(System.currentTimeMillis(), blockDuration));
		logger.debug("Number of blocked operators: " + blockedOperators.size());

		if (blockedOperators.size() > START_CLEANUP) {
			logger.info("Map size exceeded the limit: " + blockedOperators.size());
			Iterator<OperatorBlockData> iterator = blockedOperators.values().iterator();
			while (iterator.hasNext()) {
				OperatorBlockData operatorBlockData1 = iterator.next();
				long remainingMs = calculateRemainingBlockTime(operatorBlockData1) * 1000;
				logger.debug("remaining=" + remainingMs);
				if (remainingMs < BEFORE_TWO_DAYS_IN_MS) {
					iterator.remove();
				}
			}
			logger.info("Map size after cleanup the limit: " + blockedOperators.size());
		}
	}

	public void unblockOperator(String name) {
		logger.info("Unblock operator " + name);
		if (name == null) {
			return;
		}
		blockedOperators.remove(name);
		logger.debug("Number of blocked operators: " + blockedOperators.size());
	}

	/**
	 * @param name
	 * @return how long this operator will be locked from now (in seconds)
	 */
	public long getRemainingBlockTime(String name) {
		OperatorBlockData operatorBlockData = getBlockDataForOperator(name);
		if (operatorBlockData != null) {
			return calculateRemainingBlockTime(operatorBlockData);
		}
		return 0;
	}

	public int getBlockDuration(String name) {
		OperatorBlockData operatorBlockData = getBlockDataForOperator(name);
		if (operatorBlockData != null) {
			return operatorBlockData.getBlockDuration();
		}
		return 0;
	}

	public int getCountOfBlockedOperators() {
		return blockedOperators.size();
	}

	/**
	 * @param operatorBlockData
	 * @return how long the operator will be blocked (in seconds). Value can be negative, means the last blocking period is elapsed since this value.
	 */
	private long calculateRemainingBlockTime(OperatorBlockData operatorBlockData) {
		long end = operatorBlockData.getBlockedSince() + operatorBlockData.getBlockDuration() * 1000;
		long now = System.currentTimeMillis();
		long remaining = end - now;
		return remaining / 1000;
	}
}
