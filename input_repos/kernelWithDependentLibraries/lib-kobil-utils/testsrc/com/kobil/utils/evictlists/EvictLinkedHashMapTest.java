package com.kobil.utils.evictlists;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.Iterator;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import org.awaitility.Awaitility;
import org.junit.Test;

public class EvictLinkedHashMapTest implements EvictMapListener {
	
	private static final String BLABLA = "blabla";

	private int currentAdded = 0;
	
	Object evictEvent;
	int evictedElementsCallBacks;

	@Test
	public void test_putGet() throws IOException {
		int countElements = 10;		
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 10000, null);

		Iterator<Integer> iter = evictHashMap.keyIterator();
		int i = 1;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			if (key.intValue() != i) {
				fail("Keys are different at position " + i);
				return;
			}
			String value = evictHashMap.get(key);
			String expected = BLABLA + i;
			if (!value.equals(expected)) {
				fail("Values are different at position " + i + ": " + expected + "/" + value);
				return;
			}
			i++;
		}
	}
	
	@Test
	public void test_EvictionTriggeredByGetWithEvictionCheck() throws IOException, InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 3;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 1000, this);
		
		//--------------------------------------------
		// Case: TimeToLive not expired: item must be returned; all items must stay in list
		int number = 1;
		String s1 = evictHashMap.getWithEvictionCheck(number);
		assertEquals(BLABLA + number, s1);
		assertEquals(countElements, evictHashMap.getSize());

		
		//--------------------------------------------
		// Case: TimeToLive  expired: all items must be deleted
		Thread.sleep(1200); // wait until all entries are expired
		s1 = evictHashMap.getWithEvictionCheck(number);
		assertEquals(null, s1);
		assertEquals(0, evictHashMap.getSize());
		assertEquals(countElements, evictedElementsCallBacks);
	}
	
	@Test
	public void test_EvictionTriggeredByAdd() throws IOException, InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);

		Thread.sleep(120); // wait until all entries are expired

		Integer add = 11;
		evictHashMap.put(add, BLABLA + add);

		// Only the last added item should be in list.
		Iterator<Integer> iter = evictHashMap.keyIterator();
		assertEquals(evictHashMap.getSize(), 1);
		while (iter.hasNext()) {
			Integer key = (Integer)iter.next();
			if (key.intValue() != add) {
				fail ("Eviction didn't happen");
				return;
			}
			String value = evictHashMap.get(key);
			String expected = BLABLA + add;
			if (!value.equals(expected)) {
				fail("Values are different at position " + add + ": " + expected + "/" + value);
				return;
			}
		}
		assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
	public void test_evictElements_all() throws IOException, InterruptedException {
		resetEvictedElementsCallBacks();
		
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		Thread.sleep(120); // wait until all entries are expired

		int countEvictedElements = evictHashMap.evictElements();
		assertEquals(countElements, countEvictedElements);
		assertTrue(evictHashMap.isEmpty());
		assertEquals(countElements, evictedElementsCallBacks);
	}
	
	@Test
	public void test_evictElements() throws IOException, InterruptedException {
		resetEvictedElementsCallBacks();
		
		int countElementsExpired = 4;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElementsExpired, 1000, this);
		
		Thread.sleep(500); // wait a bit, then add new items
		
		int countElementsNotExpired = 2;		
		int startValueNotExpired = 10;
		for (int i = startValueNotExpired; i < startValueNotExpired + countElementsNotExpired; i++) {
			evictHashMap.put(i, BLABLA + i);
		}
		
		Thread.sleep(800); // wait until the first entries are expired
		
		int countEvictedElements = evictHashMap.evictElements();
		assertEquals(countElementsExpired, countEvictedElements);
		assertEquals(countElementsExpired, evictedElementsCallBacks);

		// Only the last 2 added items should be in list.
		Iterator<Integer> iter = evictHashMap.keyIterator();
		assertEquals(countElementsNotExpired, evictHashMap.getSize());
		while (iter.hasNext()) {
			Integer key = (Integer)iter.next();
			if (key.intValue() == startValueNotExpired) {
				String value = evictHashMap.get(key);
				String expected = BLABLA + key;
				if (!value.equals(expected)) {
					fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			else if (key.intValue() == startValueNotExpired+1) {
				String value = evictHashMap.get(key);
				String expected = BLABLA + key;
				if (!value.equals(expected)) {
					fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			else {
				fail ("Eviction didn't happen: " + key.intValue());
				return;
			}
		}  
	}
	
	@Test
	public void test_remove() throws IOException {
		resetEvictedElementsCallBacks();
		
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		int keyUnknown = 22;
		String value = evictHashMap.remove(new Integer(keyUnknown));
		assertEquals(value, null);
		assertEquals(countElements, evictHashMap.getSize());
		
		Integer remove = new Integer(1);
		value = evictHashMap.remove(remove);
		assertEquals(BLABLA + remove, value);
		assertEquals(countElements-1, evictHashMap.getSize());
		
		remove = new Integer(10);
		value = evictHashMap.remove(remove);
		assertEquals(BLABLA + remove, value);
		assertEquals(countElements-2, evictHashMap.getSize());
		
		remove = new Integer(5);
		value = evictHashMap.remove(remove);
		assertEquals(BLABLA + remove, value);
		assertEquals(countElements-3, evictHashMap.getSize());
		
		Iterator<Integer> iter = evictHashMap.keyIterator();
		int[] remainingKeys = new int[] {2,3,4,6,7,8, 9};
		int idx = 0;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			assertEquals(remainingKeys[idx], key.intValue());
			
			value = evictHashMap.get(key);
			String expected = BLABLA + key;
			if (!value.equals(expected)) {
				fail("Values are different at position " + key + ": " + expected + "/" + value);
				return;
			}
			
			idx++;
		}
		
		assertEquals(0, evictedElementsCallBacks);
	}
	
	@Test
	public void test_removeElements_WithConcurrentEviction() throws IOException, InterruptedException {
		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<Integer, String>(100, this);  // 100 milliseconds
		resetEvictedElementsCallBacks();
		
		// At least one element is expired and evicted during adding!
		int countElements = 10;
		for (int i = 0; i < countElements; i++) {
			evictHashMap.put(i, BLABLA + i);
			Thread.sleep(30);
		}
		
		Thread.sleep(2000);
		
		int evictedElements = evictHashMap.evictElements();
		assertTrue(evictedElements < countElements);
		assertTrue (evictHashMap.isEmpty());
		assertEquals(countElements, evictedElementsCallBacks);
	}
	
	@Test
	public void test_get() throws IOException {
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		String value = evictHashMap.get(new Integer(22));
		assertEquals(null, value);
		assertEquals(countElements, evictHashMap.getSize());
		
		Integer get = new Integer(1);
		value = evictHashMap.get(get);
		assertEquals(BLABLA + get, value);
		assertEquals(countElements, evictHashMap.getSize());
		
		get = new Integer(9);
		value = evictHashMap.get(get);
		assertEquals(BLABLA + get, value);
		assertEquals(countElements, evictHashMap.getSize());
		
		get = new Integer(5);
		value = evictHashMap.get(get);
		assertEquals(BLABLA + get, value);
		assertEquals(countElements, evictHashMap.getSize());		

		int[] keys = new int [] {2,3,4,6,7,8,10,1,9,5} ;
		Iterator<Integer> iter = evictHashMap.keyIterator();
		int idx = 0;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			assertEquals(keys[idx], key.intValue());

			value = evictHashMap.get(key);
			String expected = BLABLA + key;
			if (!value.equals(expected)) {
				fail("Values are different at position " + key + ": " + expected + "/" + value);
				return;
			}

			idx++;
		}
	}
	
	@Test
	public void test_putReplace() throws IOException {
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		int replace = 5;
		String replacement = "5555";
		evictHashMap.put(replace, replacement);  // replace the 5

		Iterator<Integer> iter = evictHashMap.keyIterator();

		int[] keys = new int [] {1,2,3,4,6,7,8,9,10,5} ;
		int idx = 0;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			assertEquals(keys[idx], key.intValue());
			
			String value = evictHashMap.get(key);
			if (key == replace) {
				String expected = replacement;
				if (!value.equals(expected)) {
					fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			else {
				String expected = BLABLA + key;
				if (!value.equals(expected)) {
					fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			
			idx++;
		}
	}

	@Test
	public void test_synchronization() throws InterruptedException {
		// --------------------------------------------
		// Case:
		// The main thread adds countElements to the map. 2 RemoverThread, which are started during adding,
		// remove items either from odd or from even positions. This shall simulate random access.
		// At the end the list must be empty.

		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<Integer, String>(100000, this);
		resetEvictedElementsCallBacks();

		int countElements = 1000000;
		assertTrue(isNumberEven(countElements));

		RemoverThread removerThreadForOddNumbers = new RemoverThread(evictHashMap, countElements, false);
		RemoverThread removerThreadForEvenNumbers = new RemoverThread(evictHashMap, countElements, true);

		for (int i = 0; i < countElements; i++) {
			evictHashMap.put(i, BLABLA + i);
			currentAdded = i;
//			System.err.println("added " + i);
//			System.err.println("currentAdded " + currentAdded);
			if (i == 10) {
				removerThreadForOddNumbers.start();
				removerThreadForEvenNumbers.start();
			}
		}

		Awaitility.await().atMost(20, TimeUnit.MINUTES).until(removerThreadForOddNumbers.isAllElementRemoved()); 
		Awaitility.await().atMost(20, TimeUnit.MINUTES).until(removerThreadForEvenNumbers.isAllElementRemoved());	

		assertEquals(0, evictHashMap.getSize());
	}


	@Test
	public void test_pop_with_eviction_check() {
		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<Integer, String>(100000, this);

		evictHashMap.put(1, "test");

		assertEquals(evictHashMap.keySet().size(), 1);

		evictHashMap.popWithEvictionCheck(1);

		assertEquals(evictHashMap.keySet().size(), 0);

		assertTrue(evictHashMap.popWithEvictionCheck(1) == null);

	}

	@Override
	public void onMapEviction(Object key, Object value) {
		this.evictEvent = key;
		evictedElementsCallBacks++;
		
	}
	
	private void resetEvictedElementsCallBacks() {
		this.evictEvent = null;
		evictedElementsCallBacks = 0;
	}

	private EvictLinkedHashMap<Integer, String> prepareSimpleList(int countElements, int timeToLiveMillis, EvictMapListener evictMapListener) {
		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<Integer, String>(timeToLiveMillis, evictMapListener);
		for (int i = 1; i <= countElements; i++) {
			evictHashMap.put(i, BLABLA + i);
		}
		assertEquals(countElements, evictHashMap.getSize());
		return evictHashMap;
	}

	private boolean isNumberEven(int number) {
		if ( (number & 1) == 0 ) {
			return true;
		}
		return false;
	}

	class RemoverThread extends Thread {

		private EvictLinkedHashMap<Integer, String> evictHashMap;
		private int countElements;
		private int countElementsToRemove;
		private boolean removeEvenNumbers = false;
		EvictLinkedListTest test;
		private int countRemoved = 0;

		public RemoverThread(EvictLinkedHashMap<Integer, String> evictHashMap, int countElements, boolean removeEvenNumbers) {
			super();
			this.evictHashMap = evictHashMap;
			this.countElements = countElements;
			this.removeEvenNumbers = removeEvenNumbers;
			
			this.countRemoved = 0;
			this.countElementsToRemove = countElements/2;
		}

		@Override
		public void run() {
			
			for (int i = 0; i < countElements; i++) {
				ensureRemovingDoesNotOvertakeAdding(i);
				
				if ( (!removeEvenNumbers && !isNumberEven(i)) || (removeEvenNumbers && isNumberEven(i)) ) {
					removeFromList(i);
					this.countRemoved++;
				}
			}
			assertEquals(countElementsToRemove, countRemoved);
		}

		public Callable<Boolean> isAllElementRemoved() {
			  return new Callable<Boolean>() {
			    public Boolean call() throws Exception {
			    	return countElementsToRemove == countRemoved;
			    }
			  };
			}

		private void removeFromList(int i) {
			String removed = evictHashMap.remove(i);			
//			System.err.println("remove no=" + i + "; removed item=" + removed);
			if (removed == null) {
				fail("Removed item at index " + i + " is null.");
				return;
			}
			assertEquals(BLABLA + i, removed);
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