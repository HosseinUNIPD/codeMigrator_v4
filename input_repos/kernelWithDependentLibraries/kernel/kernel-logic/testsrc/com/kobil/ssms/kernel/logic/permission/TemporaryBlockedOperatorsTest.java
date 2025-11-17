package com.kobil.ssms.kernel.logic.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.Test;

import com.kobil.utils.ReflectionUtils;

public class TemporaryBlockedOperatorsTest {
	private static final int DEFAULT_BLOCK_DURATION = ReflectionUtils.getPrivateStaticField(TemporaryBlockedOperators.class, "DEFAULT_BLOCK_DURATION");

	@Test
	public void getBlockDataForOperator_OperatorNotInMap() {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();

		// map is empty
		validateMap(tempBloOp, 0);
		assertNull("BlockData must not exist (1)", tempBloOp.getBlockDataForOperator("UnknownOperator"));

		// map contains a element
		blockOperator(tempBloOp, op, 1);
		assertNull("BlockData must not exist (2)", tempBloOp.getBlockDataForOperator("UnknownOperator"));
	}

	@Test
	public void getBlockDataForOperator() {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		blockOperator(tempBloOp, op, 1);
		
		OperatorBlockData data = tempBloOp.getBlockDataForOperator(op);
		validateBlockData(data, op, DEFAULT_BLOCK_DURATION);
	}

	@Test
	public void blockOperator_OneOperator() {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		validateMap(tempBloOp, 0);
		tempBloOp.blockOperator(op);
		Map<String, OperatorBlockData> blockedOperators = validateMap(tempBloOp, 1, op);
		validateBlockData(blockedOperators, op, DEFAULT_BLOCK_DURATION);
	}

	@Test
	public void blockOperator_TwoOperators() {
		String op1 = "operator1";
		String op2 = "operator2";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		validateMap(tempBloOp, 0);

		tempBloOp.blockOperator(op1);
		Map<String, OperatorBlockData> blockedOperators = validateMap(tempBloOp, 1, op1);
		validateBlockData(blockedOperators, op1, DEFAULT_BLOCK_DURATION);

		tempBloOp.blockOperator(op2);
		blockedOperators = validateMap(tempBloOp, 2, op1, op2);
		validateBlockData(blockedOperators, op2, DEFAULT_BLOCK_DURATION);
	}

	@Test
	public void blockOperator_DoubledDuration() throws Exception {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		validateMap(tempBloOp, 0);

		tempBloOp.blockOperator(op);
		Map<String, OperatorBlockData> blockedOperators = validateMap(tempBloOp, 1, op);
		validateBlockData(blockedOperators, op, DEFAULT_BLOCK_DURATION);

		// wait until the blocking period is passed
		Thread.sleep(DEFAULT_BLOCK_DURATION * 1000);

		// Next blocking period should be 4 seconds (doubled)
		tempBloOp.blockOperator(op); 
		blockedOperators = validateMap(tempBloOp, 1, op);
		validateBlockData(blockedOperators, op, DEFAULT_BLOCK_DURATION * 2);

		// wait until the blocking period is passed
		Thread.sleep(DEFAULT_BLOCK_DURATION * 1000 * 2);

		// Next blocking period should be 8 seconds (doubled again)
		tempBloOp.blockOperator(op); 
		blockedOperators = validateMap(tempBloOp, 1, op);
		validateBlockData(blockedOperators, op, DEFAULT_BLOCK_DURATION * 2 * 2);
	}

	@Test
	public void blockOperator_StartCleanup() {
		String opToBeCleaned = "toBeCleaned";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();

		// Prepare operator, which must be cleaned. He failed to login 3 days ago.
		Map<String, OperatorBlockData> blockedOperators = getBlockedOperators(tempBloOp);
		long beforeThreeDays = System.currentTimeMillis() - 3 * 24 * 3600 * 1000;
		blockedOperators.put(opToBeCleaned, new OperatorBlockData(beforeThreeDays, DEFAULT_BLOCK_DURATION));
		validateMap(tempBloOp, 1, opToBeCleaned);
 
		String[] names = new String[100];
		names[0] = opToBeCleaned;
		for (int i = 1; i <= 99; i++) {
			String name = "operator" + i;
			blockOperator(tempBloOp, name, i + 1);
			names[i] = name;
		}
		validateMap(tempBloOp, 100, names);

		// Now we block another operator. This will trigger the cleanup, which removes opToBeCleaned.
		// nextName must be in the map and opToBeCleaned must be removed.
		String nextName = "operator100";
		tempBloOp.blockOperator(nextName);
		names[0] = nextName;
		validateMap(tempBloOp, 100, names);
	}

	@Test
	public void unblockOperator_OperatorNameIsNull() {
		String op1 = "operator1";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		blockOperator(tempBloOp, op1, 1);
		validateMap(tempBloOp, 1, op1);

		tempBloOp.unblockOperator(null);
		validateMap(tempBloOp, 1, op1);
	}

	@Test
	public void unblockOperator_OperatorNotInMap() {
		String op1 = "operator1";
		String op2 = "operator2";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		blockOperator(tempBloOp, op1, 1);
		blockOperator(tempBloOp, op2, 2);
		validateMap(tempBloOp, 2, op1, op2);

		tempBloOp.unblockOperator("UnknownOperator");
		validateMap(tempBloOp, 2, op1, op2);
	}

	@Test
	public void unblockOperator() {
		String op1 = "operator1";
		String op2 = "operator2";
		String op3 = "operator3";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();

		blockOperator(tempBloOp, op1, 1);
		blockOperator(tempBloOp, op2, 2);
		blockOperator(tempBloOp, op3, 3);

		tempBloOp.unblockOperator(op1);
		validateMap(tempBloOp, 2, op2, op3);

		tempBloOp.unblockOperator(op2);
		validateMap(tempBloOp, 1, op3);

		tempBloOp.unblockOperator(op3);
		validateMap(tempBloOp, 0);
	}

	@Test
	public void getRemainingBlockTime_OperatorNotInMap() {
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		
		assertEquals("Wrong RemainingBlockTime", 0, tempBloOp.getRemainingBlockTime("UnknownOperator"));
	}

	@Test
	public void getRemainingBlockTime_Negative() throws Exception {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();

		blockOperator(tempBloOp, op, 1);
		Map<String, OperatorBlockData> blockedOperators = validateMap(tempBloOp, 1, op);
		validateBlockData(blockedOperators, op, DEFAULT_BLOCK_DURATION);

		// wait until the blocking period is passed
		Thread.sleep((DEFAULT_BLOCK_DURATION + 1) * 1000);
		
		assertTrue("RemainingBlockTime must be negative", 0 > tempBloOp.getRemainingBlockTime(op));
	}

	@Test
	public void getRemainingBlockTime_Positive() throws Exception {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		blockOperator(tempBloOp, op, 1);
		
		assertTrue("RemainingBlockTime must be positive", 0 < tempBloOp.getRemainingBlockTime(op));
	}

	@Test
	public void getBlockDuration_OperatorNotInMap() {
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		validateMap(tempBloOp, 0);
		
		assertEquals("Wrong BlockDuration", 0, tempBloOp.getBlockDuration("UnknownOperator"));
	}

	@Test
	public void getBlockDuration() {
		String op = "operator";
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		blockOperator(tempBloOp, op, 1);
		
		assertEquals("Wrong BlockDuration", DEFAULT_BLOCK_DURATION, tempBloOp.getBlockDuration(op));
	}

	@Test
	public void getCountOfBlockedOperators() {
		TemporaryBlockedOperators tempBloOp = new TemporaryBlockedOperators();
		assertEquals("wrong size",  0, tempBloOp.getCountOfBlockedOperators());

		String op = "operator";
		tempBloOp.blockOperator(op);
		assertEquals("wrong size",  1, tempBloOp.getCountOfBlockedOperators());

		tempBloOp.unblockOperator(op);
		assertEquals("wrong size",  0, tempBloOp.getCountOfBlockedOperators());
	}

	private void blockOperator(TemporaryBlockedOperators temporaryBlockedOperators, String op1, int expectedSize) {
		temporaryBlockedOperators.blockOperator(op1);
		validateMap(temporaryBlockedOperators, expectedSize, op1);
	}

	@SuppressWarnings("unchecked")
	private Map<String, OperatorBlockData> getBlockedOperators(TemporaryBlockedOperators temporaryBlockedOperators) {
		Map<String, OperatorBlockData> blockedOperators = (Map<String, OperatorBlockData>) ReflectionUtils
				.getPrivateField(temporaryBlockedOperators, "blockedOperators");
		return blockedOperators;
	}

	private Map<String, OperatorBlockData> validateMap(TemporaryBlockedOperators temporaryBlockedOperators, int expectedSize, String... expectedOperatorNames) {
		Map<String, OperatorBlockData> blockedOperators = getBlockedOperators(temporaryBlockedOperators);

		assertEquals("Map blockedOperators has wrong size", expectedSize, blockedOperators.size());
		for (String operatorName : expectedOperatorNames) {
			assertTrue("OperatorName not found in map: " + operatorName, blockedOperators.containsKey(operatorName));
		}
		return blockedOperators;
	}

	private void validateBlockData(Map<String, OperatorBlockData> blockedOperators, String operator, int expctedBlockDuration) {
		OperatorBlockData data = blockedOperators.get(operator);
		validateBlockData(data, operator, expctedBlockDuration);
	}

	private void validateBlockData(OperatorBlockData data, String operator, int expctedBlockDuration) {
		assertNotNull("OperatorBlockData must exist for " + operator, data);
		assertEquals("wrong BlockDuration", expctedBlockDuration, data.getBlockDuration());
		assertTrue("wrong BlockedSince", data.getBlockedSince() >= (System.currentTimeMillis() - 1000));
	}
}
