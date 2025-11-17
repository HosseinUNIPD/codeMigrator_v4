package com.kobil.ssms.kernel.logic.presentation.jsf;

import java.io.Serializable;

/**
 * Interface for ViewConstants enums.
 * 
 * @author skulessa
 *
 */
public interface ViewConstants extends Serializable {

	/** Returns a unique key for each view 
	  *
	  * @return 	key
	  */
	String getKey();

	/** Returns the name of the constant 
	  *
	  * @return		name
	  */
	String name();
}
