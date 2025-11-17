package com.kobil.ssms.kernel.logic.logic.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 *
 * @author Simon Kulessa
 *
 */
public class CollectionUtils {

	private CollectionUtils() {
	}

	/**
	 * Copies the values of a set to a new set.
	 *
	 * This method is using an iterator to minimize
	 * the time the set needs to be locked. 
	 * 
	 * TODO: might need to changed the interface to Iterator of the set instead the set itself
	 *
	 * @param set
	 * @return
	 */
	public static <E> Set<E> copySet(Set<E> set) {

		Iterator<E> it = set.iterator();

		Set<E> newSet = new HashSet<E>();
		while (it.hasNext()) {
			newSet.add(it.next());
		}

		return newSet;
	}

	/**
	 * Converts a collection of Integer's into an primitive int array.
	 *
	 * @param collection		collection of Integer's
	 * @return					int array
	 */
	public static int[] convertToArray(Collection<Integer> collection) {

		int[] result = new int[collection.size()];

		Iterator<Integer> iter = collection.iterator();
		for (int i=0;iter.hasNext();i++) {
			result[i] = iter.next();
		}

		return result;
	}

	/**
	 * Null-safe check if the specified collection is empty.
	 * Null returns true.
	 *
	 * @param col				the collection to check, may be null
	 * @return					true if empty or null
	 */
	public static boolean isEmpty(Collection<?> col) {
		return col == null || col.isEmpty();
	}

	/**
	 * Check a collection is not empty
	 *
	 * @param col
	 * @return True, if collection null or empty
	 */
	public static boolean isNotEmpty(Collection<?> col) {
		return isEmpty(col) == false;
	}
}
