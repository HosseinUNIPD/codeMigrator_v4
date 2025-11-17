package com.kobil.ssms.kernel.logic.logic.generic;

/** Interface for processing selected objects in a table.
  *
  * @author Simon Kulessa
  *
  */
public interface TableSelectionProcessingInterface<E> {

	/** Processes the selected row represented through an object.
	  * 
	  * @param o		reference to the object
	  */
	void process(final E o);
}
