package com.kobil.utils.evictlists;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Iterator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EvictLinkedListTest implements EvictElementListener {

	private int currentAdded = 0;

	Object evictEvent;
	int evictedElementsCallBacks;

	@Test
    void test_putGet() {
		int countElements = 10;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		Iterator<Integer> iter = evictLinkedList.iterator();
		int i = 1;
		Integer value;
		while (iter.hasNext()) {
			value = iter.next();
			if (value != i) {
				Assertions.fail("Values are different");
				return;
			}
			i++;
		}
	}

	@Test
    void test_EvictionTriggeredByAdd() throws InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 10;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements, 100, this);

		Thread.sleep(120); // wait until all entries are expired

		int add = 11;
		evictLinkedList.addElement(add);

		// Only the last added item should be in list.
		Iterator<Integer> iter = evictLinkedList.iterator();
		Assertions.assertEquals(1, evictLinkedList.getSize());
		while (iter.hasNext()) {
			Integer value = iter.next();
			if (value != add) {
				Assertions.fail("Eviction didn't happen");
				return;
			}
		}
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
    void test_evictElements_all() throws InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 10;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements, 100, this);

		Thread.sleep(120); // wait until all entries are expired

		int countEvictedElements = evictLinkedList.evictElements();
		Assertions.assertEquals(countElements, countEvictedElements);
		Assertions.assertTrue(evictLinkedList.isEmpty());
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
    void test_evictElements() throws InterruptedException {
		resetEvictedElementsCallBacks();

		int countElementsExpired = 4;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElementsExpired, 1000, this);

		Thread.sleep(500); // wait a bit, then add new items

		int countElementsNotExpired = 2;
		int startValueNotExpired = 10;
		for (int i = startValueNotExpired; i < startValueNotExpired + countElementsNotExpired; i++) {
			evictLinkedList.addElement(i);
		}

		Thread.sleep(800); // wait until the first entries are expired

		int countEvictedElements = evictLinkedList.evictElements();
		Assertions.assertEquals(countElementsExpired, countEvictedElements);
		Assertions.assertEquals(countElementsExpired, evictedElementsCallBacks);

		// Only the last 2 added items should be in list.
		Iterator<Integer> iter = evictLinkedList.iterator();
		Assertions.assertEquals(countElementsNotExpired, evictLinkedList.getSize());
		while (iter.hasNext()) {
			Integer value = iter.next();
			if ((value != startValueNotExpired) && (value != startValueNotExpired + 1)) {
				Assertions.fail("Eviction didn't happen: " + value);
				return;
			}
		}
	}

	@Test
    void test_removeElements_FromBegin() {
		int countElements = 5;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		for (int i = 1; i <= countElements; i++) {
            Integer removed = evictLinkedList.remove(i);
			Assertions.assertEquals(Integer.valueOf(i), removed);
			Assertions.assertEquals(countElements - i, evictLinkedList.getSize());
		}

		Assertions.assertTrue(evictLinkedList.isEmpty());
	}

	@Test
    void test_removeElements_FromEnd() {
		int countElements = 5;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		int loops = 0;
		for (int i = countElements; i > 0; i--) {
			Integer expected = i;
			Integer removed = evictLinkedList.remove(expected);
			Assertions.assertEquals(expected, removed);
			loops++;
			Assertions.assertEquals(countElements - loops, evictLinkedList.getSize());
		}

		Assertions.assertTrue(evictLinkedList.isEmpty());
	}

	@Test
    void test_removeElements_FromMiddle() {
		int countElements = 5;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		Integer expected = 3;
		Integer removed = evictLinkedList.remove(expected);
		Assertions.assertEquals(expected, removed);
		Assertions.assertEquals(countElements - 1, evictLinkedList.getSize());
	}

	@Test
    void test_removeElements_WithConcurrentEviction() throws InterruptedException {
		EvictLinkedList<Integer> evictLinkedList = new EvictLinkedList<>(100, this);
		resetEvictedElementsCallBacks();

		// At least one element is expired and evicted during adding!
		int countElements = 10;
		for (int i = 0; i < countElements; i++) {
			evictLinkedList.addElement(i);
			Thread.sleep(30);
		}

		Thread.sleep(2000);

		int evictedElements = evictLinkedList.evictElements();
		Assertions.assertTrue(evictedElements < countElements);
		Assertions.assertTrue(evictLinkedList.isEmpty());
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
    void test_synchronization() throws InterruptedException {
		// --------------------------------------------
		// Case:
		// The main thread adds countElements to the list. 2 RemoverThread, which are started during adding,
		// remove items either from odd or from even positions. This shall simulate random access.
		// At the end the list must be empty.

		EvictLinkedList<Integer> evictLinkedList = new EvictLinkedList<>(100000, this);
		resetEvictedElementsCallBacks();

		int countElements = 1000000;
		Assertions.assertTrue(isNumberEven(countElements));

		RemoverThread removerThreadForOddNumbers = new RemoverThread(evictLinkedList, countElements, false);
		RemoverThread removerThreadForEvenNumbers = new RemoverThread(evictLinkedList, countElements, true);

		for (int i = 0; i < countElements; i++) {
			evictLinkedList.addElement(i);
			currentAdded = i;
			if (i == 10) {
				removerThreadForOddNumbers.start();
				removerThreadForEvenNumbers.start();
			}
		}

		ensureRemoverThreadsAreFinished(removerThreadForOddNumbers, removerThreadForEvenNumbers);

		Assertions.assertEquals(0, evictLinkedList.getSize());
	}

	private void ensureRemoverThreadsAreFinished(RemoverThread oddRemover, RemoverThread evenRemover) throws InterruptedException {
		while (oddRemover.isAlive() || evenRemover.isAlive()) {
			Thread.sleep(10);
		}
	}

	private void resetEvictedElementsCallBacks() {
		evictedElementsCallBacks = 0;
	}

	@Override
	public void onElementEviction(Object evictEvent1) {
		this.evictEvent = evictEvent1;
		evictedElementsCallBacks++;
	}

	private EvictLinkedList<Integer> prepareSimpleList(int countElements) {
		EvictLinkedList<Integer> defaultList = new EvictLinkedList<>();
		return prepareSimpleList(countElements, defaultList.getTimeToLive(), null);
	}

	private EvictLinkedList<Integer> prepareSimpleList(int countElements, int timeToLiveMillis,
			EvictElementListener listener) {
		EvictLinkedList<Integer> evictLinkedList = new EvictLinkedList<>(timeToLiveMillis, listener);
		for (int i = 1; i <= countElements; i++) {
			evictLinkedList.addElement(i);
		}
		Assertions.assertEquals(countElements, evictLinkedList.getSize());
		return evictLinkedList;
	}

	private boolean isNumberEven(int number) {
		if ( (number & 1) == 0 ) {
			return true;
		}
		return false;
	}

	class RemoverThread extends Thread {

		private final EvictLinkedList<Integer> evictLinkedList;
		private final int countElements;
		private final int countElementsToRemove;
		private final boolean removeEvenNumbers;

		public RemoverThread(EvictLinkedList<Integer> evictLinkedList, int countElements, boolean removeEvenNumbers) {
			super();
			this.evictLinkedList = evictLinkedList;
			this.countElements = countElements;
			this.removeEvenNumbers = removeEvenNumbers;
			
			countElementsToRemove = countElements/2;
		}

		@Override
		public void run() {
			int countRemoved = 0;
			for (int i = 0; i < countElements; i++) {
				ensureRemovingDoesNotOvertakeAdding(i);
				
				if ( (!removeEvenNumbers && !isNumberEven(i)) || (removeEvenNumbers && isNumberEven(i)) ) {
					removeFromList(i);
					countRemoved++;
				}
			}
			Assertions.assertEquals(countElementsToRemove, countRemoved);
		}

		private void removeFromList(int i) {
			Integer removed = evictLinkedList.remove(i);
			if (removed == null) {
				Assertions.fail("Removed item at index " + i + " is null.");
				return;
			}
			Assertions.assertEquals(i, removed.intValue());
		}

		private void ensureRemovingDoesNotOvertakeAdding(int currentIndex) {
			int threshHold = 3;
			while ((currentAdded != countElements - 1) && (currentIndex == (currentAdded - threshHold))) {
				try {
					Thread.sleep(1);
				} catch (InterruptedException e) {
					e.printStackTrace();
					throw new RuntimeException(e);
				}
			}
		}

	}
}