package com.kobil.utils.evictlists;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/** 
 * This is a synchronized LinkedHashMap with eviction feature. Entries older than the "timeToLive" will be evicted.<br>
 * The class has no threads. The eviction is triggered in two ways:<br>
 * - when "put()" is called and last eviction process is older than the timeToLive<br>
 * - by calling the method evictElements().<br>
 * If EvictElementListener is not null, the function onElementEvict is called, when an element is evicted from list.
 * @param <E> the type of the elements that the list will hold
 * @author Joachim Frank, KOBIL Systems
 * @author Emanuel Galea, KOBIL Systems
 */
public class EvictLinkedHashMap<K, V> implements EvictElementListener {

	private volatile HashMap<K, V> hashMap = new HashMap<K, V>();
	private volatile EvictLinkedList<K> evictLinkedList;

	private volatile EvictMapListener evictMapListener = null;

	public final static int TIME_TO_LIVE_MILLIS_DEFAULT = 5 * 60 * 1000; // 5 minutes
	


	@Override
	public void onElementEviction(Object element) {
		if (evictMapListener != null) {
			Object value = hashMap.remove(element);
			evictMapListener.onMapEviction(element, value);
		}
	}

	public EvictLinkedHashMap() {
		evictLinkedList = new EvictLinkedList<K>(TIME_TO_LIVE_MILLIS_DEFAULT, this);
	}

	/**
	 * @param timeToLiveMillis When this time is elapsed, the according element will be evicted, when next eviction is processed.
	 * @param evictMapListener
	 */
	public EvictLinkedHashMap(int timeToLiveMillis, EvictMapListener evictMapListener) {
		this.evictMapListener = evictMapListener;
		evictLinkedList = new EvictLinkedList<K>(timeToLiveMillis, this);
	}

	public int getTimeToLive() {
		return evictLinkedList.getTimeToLive();
	}

	public void setTimeToLive(int timeToLive) {
		this.evictLinkedList.setTimeToLive(timeToLive);
	}

	synchronized int getSize() {
		return evictLinkedList.getSize();
	}

	synchronized boolean isEmpty() {
		return evictLinkedList.getSize() == 0;
	}

	synchronized public int evictElements() {
		return evictLinkedList.evictElements();
	}

	synchronized public void clear() {
		hashMap.clear();
		evictLinkedList.removeAll();
	}

	/**
	 * @param key
	 * @return
	 */
	synchronized public V get(K key) {
		V value = hashMap.get(key);
		if (value != null) {
			// If someone is interested in this element, we assume it might be interesting in future; therefore we put it to the end of the list.
			// Element shall be deleted, when it was not called for TimeToLive.
			K removed = (K) evictLinkedList.remove(key);
			evictLinkedList.addElement(removed); // put entry at the end; this resets TimeToLive
		}
		return value;
	}
	
	/**
	 * @param key
	 * @return
	 */
	synchronized public V getWithoutExtendingTimeToLive(K key) {
		return hashMap.get(key);
	}

	/**
	 * It could be, that no action was done on this EvictLinkedHashMap, so that no eviction was triggered. 
	 * So it might happen, that the requested item should have been evicted, but is still in map.
	 * 
	 * @param key
	 * @return This method returns null, if the requested element is not in list. Otherwise it triggers an eviction. 
	 * 			Then it returns the element only, when it is in list after eviction.
	 */
	synchronized public V getWithEvictionCheck(K key) {
		V value = hashMap.get(key);
		if (value != null) {
			evictLinkedList.evictElements();
			value = hashMap.get(key);
		}
		return value;
	}

	/**
	 * This method returns the requested element and DELETES it from the list, only if the eviction before looking for the key did not delete the element.
	 * 
	 * @param key
	 * @return the requested element, null otherwise.
	 */
	synchronized public V popWithEvictionCheck(K key) {
		V withEvictionCheck = getWithEvictionCheck(key);
		if (withEvictionCheck != null) {
			hashMap.remove(key);
		}
		return withEvictionCheck;
	}

	/**
	 * @param key
	 * @param value
	 */
	synchronized public void put(K key, V value) {
		V valueOld = hashMap.get(key);   
		if (valueOld != null) {
			evictLinkedList.remove(key);
		}
		
		/** put returns the old element, so its sufficient to remove this element from the list */
		hashMap.put(key, value);

		evictLinkedList.addElement(key);
		return;
	}

	/**
	 * @param key
	 * @return
	 */
	synchronized public V remove(K key) {
		evictLinkedList.remove(key);
		return hashMap.remove(key);
	}
	
	synchronized public Set<K> keySet() {
		return hashMap.keySet();
	}
	
	synchronized public boolean contains(K key) {
		return hashMap.keySet().contains(key);
	}

	public Iterator<K> keyIterator() {
		return (Iterator<K>) evictLinkedList.iterator();
	}

}
