package com.kobil.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.channels.FileChannel;


/**
 * 
 * This class provides some utilities for Input- and Output-Streams.
 * 
 * @author Jens Zoerkler
 * 
 */
public class StreamUtils {
	
	/**
	 * This is a part of the encryption key, used by {@link}DatabaseEncryption.java.
	 * This key is distributed and hidden in some non related classes for security reasons. 
	 */
	public static final String CODE_KEY_PART3 = "61737465724B6579";
	
	public static void close(OutputStream s) {
		if (s != null) {
			try {
				s.close();
			} catch (IOException e) {
				//nothing to do
			}
		}		
	}

	public static void close(InputStream s) {
		if (s != null) {
			try {
				s.close();
			} catch (IOException e) {
				//nothing to do
			}
		}		
	}	
	
	public static void close(Reader r) {
		if (r != null) {
			try {
                r.close();
            } catch (IOException e) {
            	//nothing to do
            }
        }		
	}	
	
	public static void close(Writer r) {
		if (r != null) {
			try {
                r.close();
            } catch (IOException e) {
            	//nothing to do
            }
        }		
	}		

	public static void close(FileChannel fc) {
		if (fc != null) {
			try {
				fc.close();
			} catch (IOException e) {
				// nothing to do
			}
		}
	}
	
}
