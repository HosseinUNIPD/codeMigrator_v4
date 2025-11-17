package com.kobil.ssms.kernel.logic.logic.codec;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;

import iaik.utils.Base64InputStream;
import iaik.utils.Base64OutputStream;


/**
 * Encodes and decodes data according to Base64 encoding
 * as described in RFC 1521. Encoded data is broken into
 * lines of 76 charcters each (19 groups of 4 characters
 * which represent 3 bytes of input per group.<p>
 *
 * The three input bytes are divided into four groups of
 * six bits each which are encoded according to the
 * table <code>base64</code> given below.
 *
 * @author Jens Zoerkler
 * @author Volker Roth
 */
public class Base64 {

	/**
	 * Utility class - no object
	 */
	private Base64() {
	}

	
    /**
     * Encodes the input array of bytes into a Base64 encoded
     * string with padding if required. The output is <b>not</b>
     * broken into lines.
     *
     * @param byteArray The byte array to be encoded.
     * @return The Base64 encoded String representing the
     *   input byte array.
     */	
	public static String encode(byte[] byteArray) {
		ByteArrayOutputStream baos = null;
		Base64OutputStream base64os = null;
		try {
			baos = new ByteArrayOutputStream(); 
			base64os = new Base64OutputStream(baos);
			
			base64os.write(byteArray); 
			base64os.flush(); 
			base64os.close();

			String result = baos.toString();
			return result;
		} catch (IOException e) {
			throw new RuntimeException("Cannot encode ByteArray (should not happen)", e);
        } finally {
			StreamUtils.close(base64os);	        
			StreamUtils.close(baos);		
        }
	}

	
    /**
     * Decodes a Base64 encoded string into an array of bytes
     * with exactly the length of the encoded data. The encoded
     * string may contain arbitrarily much garbage data in the
     * form of control sequences and non-base64 characters as
     * long as the local charcter encoding is Unicode BASE_LATIN.
     * <p>
     *
     * @param base64 The encoded Base64 character String.
     * @return The decoded data.
     * @exception CorruptedCodeException if the Base64 code
     *   contains errors such as a missing character or bad
     *   padding.
     */	
	public static byte[] decode(String base64) throws CorruptedCodeException {
		ByteArrayInputStream bais = null;
		Base64InputStream base64is = null;
		try {
			bais = new ByteArrayInputStream(base64.getBytes());
			base64is = new Base64InputStream(bais);
			
			ByteArrayOutputStream baos = new ByteArrayOutputStream(4196);			
			byte[] buf = new byte[1024]; 
			int cnt;			
			while ((cnt = base64is.read(buf)) >= 0) {
				baos.write(buf,0,cnt);
			}
			base64is.close();
			
			byte[] result = baos.toByteArray();
			return result;			
		} catch (IOException e) {
			throw new CorruptedCodeException("Cannot decode ByteArray", e);			
        } finally {
			StreamUtils.close(base64is);        
			StreamUtils.close(bais);			
        }
	}	

    /**
     * Decodes a given byte array containing Unicode BASE_LATIN
     * encoded characters with one byte encoding per character.
     * This method is used by the decoding method <code>byte[] 
     * decode(String)</code>.
     *
     * @param base64 The BASE_LATIN Base64 encoded input with
     *   one byte per character.
     * @return The byte array containing the decoded data. The
     *   array has the exact length of the decoded data.
     * @exception CorruptedCodeException if the decoding process
     *   revealed errors such as bad padding or missing charcters.
     */	
	public static byte[] decode(byte[] base64) throws CorruptedCodeException {
		return decode(new String(base64));
	}	
}
