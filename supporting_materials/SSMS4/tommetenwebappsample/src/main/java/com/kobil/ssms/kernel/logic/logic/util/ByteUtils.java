package com.kobil.ssms.kernel.logic.logic.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;

import jakarta.validation.constraints.NotNull;

import com.kobil.ssms.MoveTo;

/**
 * 
 * @author Christian Valentin, Kobil Group
 * 
 */
@MoveTo(comment = "lib-kobil-utils")
public class ByteUtils {
	private ByteUtils() {
	}

	/**
	 * Concatenates two byte arrays
	 * @param left byte array
	 * @param right byte array
	 * @return byte[] first||last
	 */
	public static byte[] concatByteArray(@NotNull byte[] left, @NotNull byte[] right) {
		Objects.requireNonNull(left, "left byte array must not be null");
		Objects.requireNonNull(right, "right byte array must not be null");
		byte[] result = new byte[left.length + right.length];
		System.arraycopy(left, 0, result, 0, left.length);
		System.arraycopy(right, 0, result, left.length, right.length);
		return result;
	}

	/**
	 * Trails a certain amount of equal bytes to a byte array.
	 * 
	 * @param trailByte byte that will be used as trail byte.
	 * @param numberOfTrailBytes int how many trailing bytes will be added 
	 * @param byteArrayToTrail the byte array where the bytes will be trailed to, must not be null
	 * @return byte array consisting of @code{bytesToTrail} bytes followed by 
	 * @code{numberOfTrailBytes} many bytes with value {@code trailByte}
	 */
	public static byte[] trailBytesToByteArray(byte trailByte, int numberOfTrailBytes,
			@NotNull byte[] byteArrayToTrail) {
		Objects.requireNonNull(byteArrayToTrail, "byteArrayToTrail must not be null.");
		if (numberOfTrailBytes <= 0) {
			throw new IllegalArgumentException("numberOfTrailBytes must be greater than 0.");
		}

		byte[] trailBytes = new byte[numberOfTrailBytes];
		Arrays.fill(trailBytes, trailByte);

		return concatByteArray(trailBytes, byteArrayToTrail);
	}

	/**
	 * 
	 * @param s
	 * @return sequence of byte arrays specified by hexadecial formatted string
	 */
	public static byte[] hexStringToByteArray(@NotNull String s) {
		Objects.requireNonNull(s, "string must not be null.");

		int len = s.length();
		if (len % 2 != 0) {
			throw new IllegalArgumentException("string must consist of hexadecimal number with two digits each.");
		}

		byte[] data = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			int left = Character.digit(s.charAt(i), 16);
			if (left == -1) {
				throw new IllegalArgumentException("Invalid character '" + s.charAt(i) + "'.");
			}
			int right = Character.digit(s.charAt(i + 1), 16);
			if (right == -1) {
				throw new IllegalArgumentException("Invalid character '" + s.charAt(i + 1) + "'.");
			}

			data[i / 2] = (byte) ((left << 4) + right);
		}
		return data;
	}

	/**
	 * Converts the content of the input stream into an byteArray
	 *
	 * @param stream to read from
	 * @return byte array
	 */
	public static byte[] toByteArray(@NotNull InputStream stream) throws IOException {
		Objects.requireNonNull(stream, "stream must not be null.");

		int nRead;
		byte[] data = new byte[16384];

		try (ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
			while ((nRead = stream.read(data, 0, data.length)) != -1) {
				buffer.write(data, 0, nRead);
			}
			buffer.flush();
			return buffer.toByteArray();
		}
	}
	
	public static byte[] intToByteArray(long value) {
        return new byte[] {
                (byte)(value >>> 24),
                (byte)(value >>> 16),
                (byte)(value >>> 8),
                (byte)value};
	}
	
	public static byte[] longToByteArray(long value) {
		byte[] array = new byte[8];
		array[0] = (byte) (0xff & (value >> 56));
		array[1] = (byte) (0xff & (value >> 48));
		array[2] = (byte) (0xff & (value >> 40));
		array[3] = (byte) (0xff & (value >> 32));
		array[4] = (byte) (0xff & (value >> 24));
		array[5] = (byte) (0xff & (value >> 16));
		array[6] = (byte) (0xff & (value >> 8));
		array[7] = (byte) (0xff & value);
		return array;
	}

	/**
	 * converts 4 bytes given as byte array to a long primitive
	 * 
	 * @param bytes to be converted
	 * @return converted integer
	 * @throws IllegalArgumentException in case the byte array is {@code null} not of proper size 4. 
	 */
	public static final int byteArrayToInt(final byte[] bytes) {
		if (bytes == null || bytes.length != 4) {
			throw new IllegalArgumentException("byte[] must not be null and must have a length of 4");
		}

		return (bytes[0] << 24) | ((bytes[1] & 0xFF) << 16) | ((bytes[2] & 0xFF) << 8) | (bytes[3] & 0xFF);
	}
	
	/**
	 * converts 8 bytes given as byte array to a long primitive
	 * 
	 * @param bytes to be converted
	 * @return converted long
	 * @throws IllegalArgumentException in case the byte array is {@code null} not of proper size 8. 
	 */
	public static final long byteArrayToLong(final byte[] bytes) {
		if (bytes == null || bytes.length != 8) {
            throw new IllegalArgumentException("byte[] must not be null and must have a length of 8");
        }
		return    ((long)(bytes[0] & 0xff) << 56) |
			      ((long)(bytes[1] & 0xff) << 48) |
			      ((long)(bytes[2] & 0xff) << 40) |
			      ((long)(bytes[3] & 0xff) << 32) |
			      ((long)(bytes[4] & 0xff) << 24) |
			      ((long)(bytes[5] & 0xff) << 16) |
			      ((long)(bytes[6] & 0xff) <<  8) |
			      ((long)(bytes[7] & 0xff));
	}
	
	/**
	 * Serializes an object to an byte array.
	 * 
	 * @param object		The object which has to be serialized. 
	 * 
	 * @return				The serialized byte array.
	 */
	public static <T extends Serializable> byte[] serialize(final  T object) throws IOException {
		try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
				ObjectOutputStream objectOutput = new ObjectOutputStream(byteArrayOutputStream)) {
			objectOutput.writeObject(object);
			return byteArrayOutputStream.toByteArray();
		}
	}

	/**
	 * Deserializes an byte array to an object.
	 * 
	 * @param bytes		The byte array which has to be deserialized. 
	 * 
	 * @return			The deserialized object.
	 * @throws ClassNotFoundException 
	 */
	public static <T> T deserialize(final byte[] bytes) throws IOException, ClassNotFoundException {
		try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
				ObjectInputStream objectInput = new ObjectInputStream(byteArrayInputStream)) {
			return (T) objectInput.readObject();
		}
	}
}
