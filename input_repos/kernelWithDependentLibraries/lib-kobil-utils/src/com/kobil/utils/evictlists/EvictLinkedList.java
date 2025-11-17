package com.kobil.utils.evictlists;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/** 
 * This is a synchronized linked list with eviction feature. Entries older than the "timeToLive" will be evicted.<br>
 * The class has no threads. The eviction is triggered in two ways:<br>
 * - when "addElement()" is called and last eviction process is older than the timeToLive<br>
 * - by calling the method evictElements().<br>
 * If EvictElementListener is not null, the function onElementEvict is called, when an element is evicted from list.
 * @param <E> the type of the elements that the list will hold
 * @author Joachim Frank, KOBIL Systems
 * @author Emanuel Galea, KOBIL Systems
 */
public final class EvictLinkedList<E> implements Iterable<E>, Serializable {

	private static final long serialVersionUID = -8138954080526958199L;

	private final static int TIME_TO_LIVE_MILLIS_DEFAULT = 5 * 60 * 1000; // 5 Minutes is the default

	private int timeToLive;

	private int size = 0;

	private volatile EvictElementListener listener = null;

	private long timeLastEviction;
	
	private volatile Entry<E> firstEntry;

	private volatile Entry<E> lastEntry;

	private static final Object LOCK = new Object();
	
	

	public EvictLinkedList() {
		timeToLive = TIME_TO_LIVE_MILLIS_DEFAULT;
		timeLastEviction = System.currentTimeMillis();
	}

	/**
	 * @param timeToLiveMillis When this time is elapsed, the according element will be evicted, when next eviction is processed.
	 * @param listener if not null, the function onElementEvict is called, when an element is evicted from list.
	 */
	public EvictLinkedList(int timeToLiveMillis, EvictElementListener listener) {
		this.timeToLive = timeToLiveMillis;
		timeLastEviction = System.currentTimeMillis();
		this.listener = listener;
	}

	/**
	 * This class defines an entry in an {@link EvictLinkedList}. Each entry contains the timestamp at which it was added, a reference to
	 * the actual element (data) and a reference to the next entry in the list (internal).
	 * 
	 */
	public static class Entry<E> implements Serializable {

		private static final long serialVersionUID = -8935994856186000573L;

		private final E element;
		long timestamp;

		private Entry<E> nextEntry = null;

		public Entry(E e) {
			this.element = e;
			timestamp = System.currentTimeMillis();
		}

		private synchronized Entry<E> getNextEntry() {
			return nextEntry;
		}

		private synchronized void setNextEntry(Entry<E> nextEntry) {
			this.nextEntry = nextEntry;
		}

		public long getTimestamp() {
			return timestamp;
		}

		public void setTimestamp(long timestamp) {
			this.timestamp = timestamp;
		}

		public E getElement() {
			return element;
		}
	}

	
	/**
	 * Iterator-implementation that knows how to iterate a {@link EvictLinkedList} and returns the elements in the list.
	 * 
	 */
	private final class EntryElementIterator<T> implements Iterator<T> {

		private Entry<E> currentEntry = null;
		private Entry<E> myFirstEntry = firstEntry;
		private Entry<E> myLastEntry = lastEntry;

		@Override
		public boolean hasNext() {
			if (currentEntry != null && currentEntry.nextEntry == null) {
				return false;
			}
			return myFirstEntry != null && currentEntry != myLastEntry;
		}

		@SuppressWarnings("unchecked")
		@Override
		public T next() {
			if (myFirstEntry == null || currentEntry == myLastEntry) {
				throw new NoSuchElementException();
			}
			if (currentEntry == null) {
				currentEntry = myFirstEntry;
			} else {
				currentEntry = currentEntry.getNextEntry();
			}
			return (T) currentEntry.getElement();
		}

		/**
		 * This operation is not supported.
		 */
		@Override
		public void remove() {
			throw new UnsupportedOperationException();
		}

	}

	/* (non-Javadoc)
	 * @see java.lang.Iterable#iterator()
	 */
	public Iterator<E> iterator() {
		return new EntryElementIterator<E>();
	}

	/**
	 * Removes all the elements  from the list.
	 * 
	 * @return a collection of all elements
	 */
	public Collection<E> removeAllElements() {
		final LinkedList<E> allElements = new LinkedList<E>();
		
		synchronized (LOCK) {
			if (firstEntry == null) {
				return Collections.emptyList();
			}
			
			Entry<E> currentEntry = firstEntry;
			while (currentEntry != null) {
				allElements.add((E) currentEntry.element);
				currentEntry = currentEntry.getNextEntry();
			}

			firstEntry = currentEntry;
			if (firstEntry == null) {
				lastEntry = null;
			}
			size = 0;
		}
		
		return allElements;
	}

	public void removeAll() {
		synchronized (LOCK) {
			firstEntry = null;
			lastEntry = null;
			size = 0;
		}
	}

	/**
	 * Removes all the elements that were added at or before <code>threshold</code> from the list.
	 * 
	 * @param olderThan
	 * 				remove all elements older than
	 * @return amount of removed elements
	 */
	public int evictElements() {
		long now = System.currentTimeMillis();
		timeLastEviction = now;

		if (firstEntry == null) {
			return 0;
		}
		// System.out.println("EvictLinkedList.evictElements() currrentEim" + System.currentTimeMillis());
		long threshold = now - timeToLive;
		int countEvicted = 0;

		synchronized (LOCK) {
			Entry<E> currentEntry = firstEntry;
			// System.out.println("EvictLinkedList.evictElements() Threshold" + threshold);
	
			while (currentEntry != null && currentEntry.getTimestamp() <= threshold) {
				// System.out.println("EvictLinkedList.evictElements() EvictEntry" + currentEntry.getTimestamp());
				if (listener != null) {
					try {
						listener.onElementEviction(currentEntry.getElement());
					} catch (Throwable e) {
						// go on anyway!
					}
				}
				currentEntry = currentEntry.getNextEntry();
				countEvicted++;
				size--;
			}
			firstEntry = currentEntry;
			if (firstEntry == null) {
				lastEntry = null;
			}
		}
		return countEvicted;
	}

	public E remove(E e) {
		Entry<E> entry = removeEntry(e);
		if (entry == null) {
			return null;
		}
		return entry.element;
	}

	/**
	 * @param e
	 * @return
	 */
	public Entry<E> removeEntry(E e) {
		if (firstEntry == null) {
			return null;
		}

		Entry<E> previous = null;
		synchronized (LOCK) {
			for (Entry<E> entry = firstEntry; entry != null; entry = entry.nextEntry) {
				if (e.equals(entry.element)) {
					if (previous == null) {
						firstEntry = entry.nextEntry;
						if (firstEntry == null) {
							lastEntry = null;
						}
					} else {
						previous.nextEntry = entry.nextEntry;
					}
					if (entry == lastEntry) { // was it the last one
						lastEntry = previous;
					}
					size--;
					return entry;
				}
				previous = entry;
			}
		}
		return null;
	}

	public void addElement(E e) {
		addElement(new Entry<E>(e));
	}

	/**
	 * Adds <code>element</code> to the end of the list.
	 * 
	 * @param element
	 *            the element to add.
	 */
	private void addElement(Entry<E> entry) {
		// Check for Last Eviction
		final long now = System.currentTimeMillis();
		if (now > (timeLastEviction + timeToLive)) {
			evictElements();
		}
		
		synchronized (LOCK) {
			if (firstEntry == null) {
				firstEntry = entry;
				lastEntry = entry;
			} else {
				lastEntry.setNextEntry(entry); // put to end
				lastEntry = entry;
			}
			size++;
		}
	}

	/**
	 * Checks if the list is empty.
	 * 
	 * @return true if the list is empty, false otherwise.
	 */
	public boolean isEmpty() {
		return firstEntry == null;
	}

	public int getTimeToLive() {
		return timeToLive;
	}

	public void setTimeToLive(int timeToLive) {
		this.timeToLive = timeToLive;
	}

	public long getTimeLastEviction() {
		return timeLastEviction;
	}

	public EvictElementListener getListener() {
		return listener;
	}

	public int getSize() {
		return size;
	}
}
