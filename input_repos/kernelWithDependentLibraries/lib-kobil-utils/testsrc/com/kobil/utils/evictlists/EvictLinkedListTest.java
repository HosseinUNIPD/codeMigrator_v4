package com.kobil.utils.evictlists;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.Iterator;

import org.junit.Test;

public class EvictLinkedListTest implements EvictElementListener {

	private int currentAdded = 0;

	Object evictEvent;
	int evictedElementsCallBacks;

	@Test
	public void test_putGet() throws IOException {
		int countElements = 10;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		Iterator<Integer> iter = evictLinkedList.iterator();
		int i = 1;
		Integer value;
		while (iter.hasNext()) {
			value = iter.next();
			if (value.intValue() != i) {
				fail("Values are different");
				return;
			}
			i++;
		}
	}

	@Test
	public void test_EvictionTriggeredByAdd() throws IOException, InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 10;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements, 100, this);

		Thread.sleep(120); // wait until all entries are expired

		Integer add = 11;
		evictLinkedList.addElement(add);

		// Only the last added item should be in list.
		Iterator<Integer> iter = evictLinkedList.iterator();
		assertEquals(1, evictLinkedList.getSize());
		while (iter.hasNext()) {
			Integer value = (Integer) iter.next();
			if (value.intValue() != add) {
				fail("Eviction didn't happen");
				return;
			}
		}
		assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
	public void test_evictElements_all() throws IOException, InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 10;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements, 100, this);

		Thread.sleep(120); // wait until all entries are expired

		int countEvictedElements = evictLinkedList.evictElements();
		assertEquals(countElements, countEvictedElements);
		assertTrue(evictLinkedList.isEmpty());
		assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
	public void test_evictElements() throws IOException, InterruptedException {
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
		assertEquals(countElementsExpired, countEvictedElements);
		assertEquals(countElementsExpired, evictedElementsCallBacks);

		// Only the last 2 added items should be in list.
		Iterator<Integer> iter = evictLinkedList.iterator();
		assertEquals(countElementsNotExpired, evictLinkedList.getSize());
		while (iter.hasNext()) {
			Integer value = (Integer) iter.next();
			if ((value.intValue() != startValueNotExpired) && (value.intValue() != startValueNotExpired + 1)) {
				fail("Eviction didn't happen: " + value.intValue());
				return;
			}
		}
	}

	@Test
	public void test_removeElements_FromBegin() throws IOException, InterruptedException {
		int countElements = 5;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		for (int i = 1; i <= countElements; i++) {
			Integer expected = new Integer(i);
			Integer removed = (Integer) evictLinkedList.remove(expected);
			assertEquals(expected, removed);
			assertEquals(countElements - i, evictLinkedList.getSize());
		}

		assertTrue(evictLinkedList.isEmpty());
	}

	@Test
	public void test_removeElements_FromEnd() throws IOException, InterruptedException {
		int countElements = 5;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		int loops = 0;
		for (int i = countElements; i > 0; i--) {
			Integer expected = new Integer(i);
			Integer removed = (Integer) evictLinkedList.remove(expected);
			assertEquals(expected, removed);
			loops++;
			assertEquals(countElements - loops, evictLinkedList.getSize());
		}

		assertTrue(evictLinkedList.isEmpty());
	}

	@Test
	public void test_removeElements_FromMiddle() throws IOException, InterruptedException {
		int countElements = 5;
		EvictLinkedList<Integer> evictLinkedList = prepareSimpleList(countElements);

		Integer expected = new Integer(3);
		Integer removed = (Integer) evictLinkedList.remove(expected);
		assertEquals(expected, removed);
		assertEquals(countElements - 1, evictLinkedList.getSize());
	}

	@Test
	public void test_removeElements_WithConcurrentEviction() throws IOException, InterruptedException {
		EvictLinkedList<Integer> evictLinkedList = new EvictLinkedList<Integer>(100, this);
		resetEvictedElementsCallBacks();

		// At least one element is expired and evicted during adding!
		int countElements = 10;
		for (int i = 0; i < countElements; i++) {
			evictLinkedList.addElement(i);
			Thread.sleep(30);
		}

		Thread.sleep(2000);

		int evictedElements = evictLinkedList.evictElements();
		assertTrue(evictedElements < countElements);
		assertTrue(evictLinkedList.isEmpty());
		assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
	public void test_synchronization() throws InterruptedException {
		// --------------------------------------------
		// Case:
		// The main thread adds countElements to the list. 2 RemoverThread, which are started during adding,
		// remove items either from odd or from even positions. This shall simulate random access.
		// At the end the list must be empty.

		EvictLinkedList<Integer> evictLinkedList = new EvictLinkedList<Integer>(100000, this);
		resetEvictedElementsCallBacks();

		int countElements = 1000000;
		assertTrue(isNumberEven(countElements));

		RemoverThread removerThreadForOddNumbers = new RemoverThread(evictLinkedList, countElements, false);
		RemoverThread removerThreadForEvenNumbers = new RemoverThread(evictLinkedList, countElements, true);

		for (int i = 0; i < countElements; i++) {
			evictLinkedList.addElement(i);
			currentAdded = i;
//			System.err.println("added " + i);
//			System.err.println("currentAdded " + currentAdded);
			if (i == 10) {
				removerThreadForOddNumbers.start();
				removerThreadForEvenNumbers.start();
			}
		}

		ensureRemoverThreadsAreFinished(removerThreadForOddNumbers, removerThreadForEvenNumbers);

		assertEquals(0, evictLinkedList.getSize());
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
		EvictLinkedList<Integer> defaultList = new EvictLinkedList<Integer>();
		return prepareSimpleList(countElements, defaultList.getTimeToLive(), null);
	}

	private EvictLinkedList<Integer> prepareSimpleList(int countElements, int timeToLiveMillis,
			EvictElementListener listener) {
		EvictLinkedList<Integer> evictLinkedList = new EvictLinkedList<Integer>(timeToLiveMillis, listener);
		for (int i = 1; i <= countElements; i++) {
			evictLinkedList.addElement(i);
		}
		assertEquals(countElements, evictLinkedList.getSize());
		return evictLinkedList;
	}

	private boolean isNumberEven(int number) {
		if ( (number & 1) == 0 ) {
			return true;
		}
		return false;
	}

	class RemoverThread extends Thread {

		private EvictLinkedList<Integer> evictLinkedList;
		private int countElements;
		private int countElementsToRemove;
		private boolean removeEvenNumbers = false;
		EvictLinkedListTest test;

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
			assertEquals(countElementsToRemove, countRemoved);
		}

		private void removeFromList(int i) {
			Integer removed = (Integer) evictLinkedList.remove(i);
//			System.err.println("remove no=" + i + "; removed item=" + removed);
			if (removed == null) {
				fail("Removed item at index " + i + " is null.");
				return;
			}
			assertEquals(i, removed.intValue());
		}

		private void ensureRemovingDoesNotOvertakeAdding(int currentIndex) {
			int threshHold = 3;
			while ((currentAdded != countElements - 1) && (currentIndex == (currentAdded - threshHold))) {
				try {
//					System.err.println("xxxxxxxxxxxxxxxx i=" + currentIndex + "; currentAdded-threshHold="
//							+ (currentAdded - threshHold));
					Thread.sleep(1);
				} catch (InterruptedException e) {
					e.printStackTrace();
					throw new RuntimeException(e);
				}
			}
		}

	}
}