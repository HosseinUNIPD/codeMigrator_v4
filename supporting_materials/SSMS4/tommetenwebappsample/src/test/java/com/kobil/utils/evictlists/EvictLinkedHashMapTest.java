package com.kobil.utils.evictlists;

import java.util.Iterator;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EvictLinkedHashMapTest implements EvictMapListener {
	
	private static final String BLABLA = "blabla";

	private int currentAdded = 0;
	
	Object evictEvent;
	int evictedElementsCallBacks;

	@Test
    void test_putGet() {
		int countElements = 10;		
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 10000, null);

		Iterator<Integer> iter = evictHashMap.keyIterator();
		int i = 1;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			if (key != i) {
				Assertions.fail("Keys are different at position " + i);
				return;
			}
			String value = evictHashMap.get(key);
			String expected = BLABLA + i;
			if (!value.equals(expected)) {
				Assertions.fail("Values are different at position " + i + ": " + expected + "/" + value);
				return;
			}
			i++;
		}
	}
	
	@Test
    void test_EvictionTriggeredByGetWithEvictionCheck() throws InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 3;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 1000, this);
		
		//--------------------------------------------
		// Case: TimeToLive not expired: item must be returned; all items must stay in list
		int number = 1;
		String s1 = evictHashMap.getWithEvictionCheck(number);
		Assertions.assertEquals(BLABLA + number, s1);
		Assertions.assertEquals(countElements, evictHashMap.getSize());

		
		//--------------------------------------------
		// Case: TimeToLive  expired: all items must be deleted
		Thread.sleep(1200); // wait until all entries are expired
		s1 = evictHashMap.getWithEvictionCheck(number);
        Assertions.assertNull(s1);
		Assertions.assertEquals(0, evictHashMap.getSize());
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}
	
	@Test
    void test_EvictionTriggeredByAdd() throws InterruptedException {
		resetEvictedElementsCallBacks();

		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);

		Thread.sleep(120); // wait until all entries are expired

		int add = 11;
		evictHashMap.put(add, BLABLA + add);

		// Only the last added item should be in list.
		Iterator<Integer> iter = evictHashMap.keyIterator();
		Assertions.assertEquals(evictHashMap.getSize(), 1);
		while (iter.hasNext()) {
			Integer key = iter.next();
			if (key != add) {
				Assertions.fail("Eviction didn't happen");
				return;
			}
			String value = evictHashMap.get(key);
			String expected = BLABLA + add;
			if (!value.equals(expected)) {
				Assertions.fail("Values are different at position " + add + ": " + expected + "/" + value);
				return;
			}
		}
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}

	@Test
    void test_evictElements_all() throws InterruptedException {
		resetEvictedElementsCallBacks();
		
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		Thread.sleep(120); // wait until all entries are expired

		int countEvictedElements = evictHashMap.evictElements();
		Assertions.assertEquals(countElements, countEvictedElements);
		Assertions.assertTrue(evictHashMap.isEmpty());
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}
	
	@Test
    void test_evictElements() throws InterruptedException {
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
		Assertions.assertEquals(countElementsExpired, countEvictedElements);
		Assertions.assertEquals(countElementsExpired, evictedElementsCallBacks);

		// Only the last 2 added items should be in list.
		Iterator<Integer> iter = evictHashMap.keyIterator();
		Assertions.assertEquals(countElementsNotExpired, evictHashMap.getSize());
		while (iter.hasNext()) {
			Integer key = iter.next();
			if (key == startValueNotExpired) {
				String value = evictHashMap.get(key);
				String expected = BLABLA + key;
				if (!value.equals(expected)) {
					Assertions.fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			else if (key == startValueNotExpired+1) {
				String value = evictHashMap.get(key);
				String expected = BLABLA + key;
				if (!value.equals(expected)) {
					Assertions.fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			else {
				Assertions.fail("Eviction didn't happen: " + key);
				return;
			}
		}  
	}
	
	@Test
    void test_remove() {
		resetEvictedElementsCallBacks();
		
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		int keyUnknown = 22;
		String value = evictHashMap.remove(keyUnknown);
        Assertions.assertNull(value);
		Assertions.assertEquals(countElements, evictHashMap.getSize());
		
		int remove = 1;
		value = evictHashMap.remove(remove);
		Assertions.assertEquals(BLABLA + remove, value);
		Assertions.assertEquals(countElements-1, evictHashMap.getSize());
		
		remove = 10;
		value = evictHashMap.remove(remove);
		Assertions.assertEquals(BLABLA + remove, value);
		Assertions.assertEquals(countElements-2, evictHashMap.getSize());
		
		remove = 5;
		value = evictHashMap.remove(remove);
		Assertions.assertEquals(BLABLA + remove, value);
		Assertions.assertEquals(countElements-3, evictHashMap.getSize());
		
		Iterator<Integer> iter = evictHashMap.keyIterator();
		int[] remainingKeys = new int[] {2,3,4,6,7,8, 9};
		int idx = 0;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			Assertions.assertEquals(remainingKeys[idx], key.intValue());
			
			value = evictHashMap.get(key);
			String expected = BLABLA + key;
			if (!value.equals(expected)) {
				Assertions.fail("Values are different at position " + key + ": " + expected + "/" + value);
				return;
			}
			
			idx++;
		}
		
		Assertions.assertEquals(0, evictedElementsCallBacks);
	}
	
	@Test
    void test_removeElements_WithConcurrentEviction() throws InterruptedException {
		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<>(100, this);  // 100 milliseconds
		resetEvictedElementsCallBacks();
		
		// At least one element is expired and evicted during adding!
		int countElements = 10;
		for (int i = 0; i < countElements; i++) {
			evictHashMap.put(i, BLABLA + i);
			Thread.sleep(30);
		}
		
		Thread.sleep(2000);
		
		int evictedElements = evictHashMap.evictElements();
		Assertions.assertTrue(evictedElements < countElements);
		Assertions.assertTrue(evictHashMap.isEmpty());
		Assertions.assertEquals(countElements, evictedElementsCallBacks);
	}
	
	@Test
    void test_get() {
		int countElements = 10;
		EvictLinkedHashMap<Integer, String> evictHashMap = prepareSimpleList(countElements, 100, this);
		
		String value = evictHashMap.get(22);
        Assertions.assertNull(value);
		Assertions.assertEquals(countElements, evictHashMap.getSize());
		
		int get = 1;
		value = evictHashMap.get(get);
		Assertions.assertEquals(BLABLA + get, value);
		Assertions.assertEquals(countElements, evictHashMap.getSize());
		
		get = 9;
		value = evictHashMap.get(get);
		Assertions.assertEquals(BLABLA + get, value);
		Assertions.assertEquals(countElements, evictHashMap.getSize());
		
		get = 5;
		value = evictHashMap.get(get);
		Assertions.assertEquals(BLABLA + get, value);
		Assertions.assertEquals(countElements, evictHashMap.getSize());

		int[] keys = new int [] {2,3,4,6,7,8,10,1,9,5} ;
		Iterator<Integer> iter = evictHashMap.keyIterator();
		int idx = 0;
		Integer key;
		while (iter.hasNext()) {
			key = iter.next();
			Assertions.assertEquals(keys[idx], key.intValue());

			value = evictHashMap.get(key);
			String expected = BLABLA + key;
			if (!value.equals(expected)) {
				Assertions.fail("Values are different at position " + key + ": " + expected + "/" + value);
				return;
			}

			idx++;
		}
	}
	
	@Test
    void test_putReplace() {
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
			Assertions.assertEquals(keys[idx], key.intValue());
			
			String value = evictHashMap.get(key);
			if (key == replace) {
                if (!value.equals(replacement)) {
					Assertions.fail("Values are different at position " + key + ": " + replacement + "/" + value);
					return;
				}
			}
			else {
				String expected = BLABLA + key;
				if (!value.equals(expected)) {
					Assertions.fail("Values are different at position " + key + ": " + expected + "/" + value);
					return;
				}
			}
			
			idx++;
		}
	}

	@Test
    void test_synchronization() {
		// --------------------------------------------
		// Case:
		// The main thread adds countElements to the map. 2 RemoverThread, which are started during adding,
		// remove items either from odd or from even positions. This shall simulate random access.
		// At the end the list must be empty.

		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<>(100000, this);
		resetEvictedElementsCallBacks();

		int countElements = 1000000;
		Assertions.assertTrue(isNumberEven(countElements));

		RemoverThread removerThreadForOddNumbers = new RemoverThread(evictHashMap, countElements, false);
		RemoverThread removerThreadForEvenNumbers = new RemoverThread(evictHashMap, countElements, true);

		for (int i = 0; i < countElements; i++) {
			evictHashMap.put(i, BLABLA + i);
			currentAdded = i;
			if (i == 10) {
				removerThreadForOddNumbers.start();
				removerThreadForEvenNumbers.start();
			}
		}

		Awaitility.await().atMost(20, TimeUnit.MINUTES).until(removerThreadForOddNumbers.isAllElementRemoved()); 
		Awaitility.await().atMost(20, TimeUnit.MINUTES).until(removerThreadForEvenNumbers.isAllElementRemoved());	

		Assertions.assertEquals(0, evictHashMap.getSize());
	}


	@Test
    void test_pop_with_eviction_check() {
		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<>(100000, this);

		evictHashMap.put(1, "test");

		Assertions.assertEquals(evictHashMap.keySet().size(), 1);

		evictHashMap.popWithEvictionCheck(1);

		Assertions.assertEquals(evictHashMap.keySet().size(), 0);

        Assertions.assertNull(evictHashMap.popWithEvictionCheck(1));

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
		EvictLinkedHashMap<Integer, String> evictHashMap = new EvictLinkedHashMap<>(timeToLiveMillis, evictMapListener);
		for (int i = 1; i <= countElements; i++) {
			evictHashMap.put(i, BLABLA + i);
		}
		Assertions.assertEquals(countElements, evictHashMap.getSize());
		return evictHashMap;
	}

	private boolean isNumberEven(int number) {
		if ( (number & 1) == 0 ) {
			return true;
		}
		return false;
	}

	class RemoverThread extends Thread {

		private final EvictLinkedHashMap<Integer, String> evictHashMap;
		private final int countElements;
		private final int countElementsToRemove;
		private final boolean removeEvenNumbers;
		private int countRemoved;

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
			Assertions.assertEquals(countElementsToRemove, countRemoved);
		}

		public Callable<Boolean> isAllElementRemoved() {
			  return new Callable<>() {
                  public Boolean call() {
                      return countElementsToRemove == countRemoved;
                  }
              };
			}

		private void removeFromList(int i) {
			String removed = evictHashMap.remove(i);
			if (removed == null) {
				Assertions.fail("Removed item at index " + i + " is null.");
				return;
			}
			Assertions.assertEquals(BLABLA + i, removed);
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