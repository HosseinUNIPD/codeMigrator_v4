package com.kobil.ssms.kernel.logic.logic.codec.tlv;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * This class contains functions for simple parsing and returns an object
 * 
 * @author Christian Valentin / FlexSecure GmbH
 * 
 */
public class SimpleTLVParser {

	public static SimpleTLVData parseTLV(byte[] tlv) throws IOException {
		return parseTLV(new ByteArrayInputStream(tlv));
	}

	public static SimpleTLVData parseTLV(InputStream stream) throws IOException {
		SimpleTLVData result = new SimpleTLVData();

		while (stream.available() > 0) {
			byte[] tag = new byte[1];
			tag[0] = (byte) stream.read();
			boolean twobyteTag = false;
			// is bit7 (MSB) set and bit6 unset?
			if (((tag[0] & 0x80) == 0x80) && ((tag[0] & 0x40) == 0x00)) {
				twobyteTag = true;
			}
			// 011
			if (((tag[0] & 0x80) == 0x00) && ((tag[0] & 0x40) == 0x40)
					&& ((tag[0] & 0x20) == 0x20)) {
				twobyteTag = true;
			}
			if (twobyteTag) {
				tag = new byte[] { tag[0], 0x00 };
				tag[1] = (byte) stream.read();
			}
			/**
			 * read len
			 */
			int len = getLen(stream);
			/**
			 * read value
			 */
			byte[] value = new byte[len];
			DataInputStream dis = new DataInputStream(stream);
			dis.readFully(value, 0, len);
			if (Arrays.equals(tag, new byte[] { 0x7f, 0x26 })) {
				return SimpleTLVParser.parseTLV(value);
			} else {
				result.put(tag, value);
			}

		}
		return result;
	}

	public static int getLen(InputStream is) throws IOException {
		int len = 0;
		int firstLenByte = is.read();
		if (firstLenByte < 0x80) {
			len = firstLenByte;
		} else
			switch (firstLenByte) {
			case 0x81:
				len = is.read();
				break;
			case 0x82:
				len = is.read() << 8;
				len += is.read();
				break;
			}
		return len;
	}
}
