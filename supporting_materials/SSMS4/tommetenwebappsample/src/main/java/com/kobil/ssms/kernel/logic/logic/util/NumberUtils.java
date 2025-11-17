/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.util;

/**
 * @author Tommaso Nuccio [FlexSecure GmbH]
 *
 */
public class NumberUtils {

	public static boolean areWeEqual(final Integer me, final Integer her) {
		if (me != null && her != null) {
			return me.intValue() == her.intValue();
		}
		return false;
	}

}
