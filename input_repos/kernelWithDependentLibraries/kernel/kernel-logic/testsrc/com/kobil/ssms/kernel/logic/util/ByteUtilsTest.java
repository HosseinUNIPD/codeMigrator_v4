package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;

import com.kobil.ssms.MoveTo;

/**
 * 
 * @author Christian Valentin / FlexSecure GmbH
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Marcus Lippert
 *
 */
@MoveTo(comment = "lib-kobil-utils")
public class ByteUtilsTest {

	@Test
	public void trailBytesToByteArray() {
		byte[] arrayToTrail = { (byte) 0x01, (byte) 0x02, (byte) 0x03 };
		byte[] trailedArray = { (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x01, (byte) 0x02,
				(byte) 0x03 };

		byte trailByte = (byte) 0x00;
		int numberOfTrailBytes = 4;

		assertArrayEquals(trailedArray, ByteUtils.trailBytesToByteArray(trailByte, numberOfTrailBytes, arrayToTrail));
	}

	@Test
	public void trailBytesToByteArray_nullArray() {
		try {
			ByteUtils.trailBytesToByteArray((byte) 0x00, 1, null);
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("byteArrayToTrail must not be null.", e.getMessage());
		}
	}

	@Test
	public void trailBytesToByteArray_ZeroTrailBytes() {
		try {
			ByteUtils.trailBytesToByteArray((byte) 0, 0, new byte[] { 1, 2, 3 });
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("numberOfTrailBytes must be greater than 0.", e.getMessage());
		}
	}

	@Test
	public void concatByteArray() {

		byte[] left = { (byte) 0x01, (byte) 0x02, (byte) 0x03 };
		byte[] right = { (byte) 0x04, (byte) 0x05, (byte) 0x06 };
		byte[] expected = { (byte) 0x01, (byte) 0x02, (byte) 0x03, (byte) 0x04, (byte) 0x05, (byte) 0x06 };

		assertArrayEquals(expected, ByteUtils.concatByteArray(left, right));
	}

	@Test
	public void concatByteArray_leftIsNull() {
		try {
			ByteUtils.concatByteArray(null, new byte[] { 1, 2, 3 });
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("left byte array must not be null", e.getMessage());
		}
	}

	@Test
	public void concatByteArray_rightIsNull() {
		try {
			ByteUtils.concatByteArray(new byte[] { 1, 2, 3 }, null);
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("right byte array must not be null", e.getMessage());
		}
	}

	@Test
	public void byteArrayToLong_arrayNull() {
		try {
			ByteUtils.byteArrayToLong(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("byte[] must not be null and must have a length of 8", e.getMessage());
		}
	}

	@Test
	public void byteArrayToLong_arrayTooLong() {
		try {
			ByteUtils.byteArrayToLong(new byte[9]);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("byte[] must not be null and must have a length of 8", e.getMessage());
		}
	}

	@Test
	public void byteArrayToLong_arrayTooShort() {
		try {
			ByteUtils.byteArrayToLong(new byte[7]);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("byte[] must not be null and must have a length of 8", e.getMessage());
		}
	}

	@Test
	public void byteArrayToLong() {

		assertEquals(0L, ByteUtils.byteArrayToLong(new byte[] { 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 }));
		assertEquals(1L, ByteUtils.byteArrayToLong(new byte[] { 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01 }));
		assertEquals(0x12345678FFEF0001L,
				ByteUtils.byteArrayToLong(new byte[] { 0x12, 0x34, 0x56, 0x78, (byte) 0xFF, (byte) 0xef, 0x00, 0x01 }));
		assertEquals(-1L, ByteUtils.byteArrayToLong(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
				(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }));
	}

	@Test
	public void longToByteArray() {
		assertArrayEquals(new byte[] { 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 }, ByteUtils.longToByteArray(0));
		assertArrayEquals(new byte[] { 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01 }, ByteUtils.longToByteArray(1));
		assertArrayEquals(new byte[] { 0x12, 0x34, 0x56, 0x78, (byte) 0xFF, (byte) 0xef, 0x00, 0x01 },
				ByteUtils.longToByteArray(0x12345678FFEF0001L));
		assertArrayEquals(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
				(byte) 0xFF, (byte) 0xFF }, ByteUtils.longToByteArray(-1L));
	}

	@Test
	public void byteArrayToInt_arrayNull() {
		try {
			ByteUtils.byteArrayToInt(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("byte[] must not be null and must have a length of 4", e.getMessage());
		}
	}

	@Test
	public void byteArrayToInt_arrayTooLong() {
		try {
			ByteUtils.byteArrayToInt(new byte[5]);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("byte[] must not be null and must have a length of 4", e.getMessage());
		}
	}

	@Test
	public void byteArrayToInt_arrayTooShort() {
		try {
			ByteUtils.byteArrayToInt(new byte[3]);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("byte[] must not be null and must have a length of 4", e.getMessage());
		}
	}

	@Test
	public void byteArrayToInt() {
		assertEquals(0L, ByteUtils.byteArrayToInt(new byte[] { 0x00, 0x00, 0x00, 0x00 }));
		assertEquals(1L, ByteUtils.byteArrayToInt(new byte[] { 0x00, 0x00, 0x00, 0x01 }));
		assertEquals(0x12345678, ByteUtils.byteArrayToInt(new byte[] { 0x12, 0x34, 0x56, 0x78 }));
		assertEquals(-1, ByteUtils.byteArrayToInt(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }));
	}

	@Test
	public void intToByteArray() {
		assertArrayEquals(new byte[] { 0x00, 0x00, 0x00, 0x00 }, ByteUtils.intToByteArray(0));
		assertArrayEquals(new byte[] { 0x00, 0x00, 0x00, 0x01 }, ByteUtils.intToByteArray(1));
		assertArrayEquals(new byte[] { 0x12, 0x34, 0x56, 0x78 }, ByteUtils.intToByteArray(0x12345678));
		assertArrayEquals(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, },
				ByteUtils.intToByteArray(-1));
	}

	@Test
	public void hexStringToByteArray() {
		assertArrayEquals(new byte[] { 0x00, 0x00, 0x00, 0x00 }, ByteUtils.hexStringToByteArray("00000000"));
		assertArrayEquals(new byte[] { 0x00, 0x00, 0x00, 0x01 }, ByteUtils.hexStringToByteArray("00000001"));
		assertArrayEquals(new byte[] { 0x12, 0x34, 0x56, 0x78 }, ByteUtils.hexStringToByteArray("12345678"));
		assertArrayEquals(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, },
				ByteUtils.hexStringToByteArray("FFFFFFFF"));
		assertArrayEquals(
				new byte[] { 0x1a, 0x2b, 0x3c, 0x4d, 0x5e, 0x6f, 0x7a, (byte) 0x8b, (byte) 0x9c, 0x0d, (byte) 0xef },
				ByteUtils.hexStringToByteArray("1a2b3c4d5e6f7A8B9C0DEF"));

	}

	@Test
	public void hexStringToByteArray_stringIsNull() {
		try {
			ByteUtils.hexStringToByteArray(null);
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("string must not be null.", e.getMessage());
		}
	}

	@Test
	public void hexStringToByteArray_illegalCharacters() {
		try {
			ByteUtils.hexStringToByteArray("g1");
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("Invalid character 'g'.", e.getMessage());
		}

		try {
			ByteUtils.hexStringToByteArray("1ü");
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("Invalid character 'ü'.", e.getMessage());
		}
	}

	@Test
	public void hexStringToByteArray_incompleteDigits() {
		try {
			ByteUtils.hexStringToByteArray("012345678");
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("string must consist of hexadecimal number with two digits each.", e.getMessage());
		}
	}

	@Test
	public void toByteArray_null() throws IOException {
		try {
			ByteUtils.toByteArray(null);
		} catch (NullPointerException e) {
			assertEquals("stream must not be null.", e.getMessage());
		}
	}

	@Test
	public void toByteArray() throws IOException {
		assertArrayEquals(new byte[] { 0x00, 0x01, 0x02, 0x03 },
				ByteUtils.toByteArray(new ByteArrayInputStream(new byte[] { 0x00, 0x01, 0x02, 0x03 })));
		assertArrayEquals(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }, ByteUtils.toByteArray(
				new ByteArrayInputStream(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF })));

		byte[] largeArray = new byte[64535];
		Arrays.fill(largeArray, (byte) 1);
		assertArrayEquals("Converting a large array should work.", largeArray,
				ByteUtils.toByteArray(new ByteArrayInputStream(largeArray)));
	}

	@Test
	public void toByteArray_empty() throws IOException {
		assertEquals("reading from empty stream returns empty array", 0,
				ByteUtils.toByteArray(new ByteArrayInputStream(new byte[0])).length);
	}

	@Test
	public void serialize_String() throws IOException, ClassNotFoundException {
		byte[] result = ByteUtils.serialize("This is a test string.");
		assertNotNull("We should get some serialized result.", result);
		assertEquals("This is a test string.", ByteUtils.deserialize(result));

	}

	@Test
	public void serialize_SomeClass() throws IOException, ClassNotFoundException {
		SomeClass someClass = new SomeClass(42, 4711L);
		byte[] result = ByteUtils.serialize(someClass);
		assertNotNull("We should get some serialized result.", result);
		assertEquals("Resulting object should be equal.", someClass, ByteUtils.deserialize(result));
	}

	@Test
	public void serialize_ListOfSomeClass() throws IOException, ClassNotFoundException {
		ArrayList<SomeClass> list = new ArrayList<>(2);
		list.add(new SomeClass(42, 4711L));
		list.add(new SomeClass(-1, 1L));
		byte[] result = ByteUtils.serialize(list);
		assertNotNull("We should get some serialized result.", result);
		assertEquals("Resulting object should be equal.", list, ByteUtils.deserialize(result));

	}

	@Test
	public void serialize_null() throws IOException, ClassNotFoundException {
		byte[] result = ByteUtils.serialize(null);
		assertEquals("serializing null leads to an array with 5 bytes", 5, result.length);
		assertNull("dezerializing null leads to null again.", ByteUtils.deserialize(result));
	}

	@Test
	public void deserialize_wrongClaee() throws IOException, ClassNotFoundException {
		try {
			byte[] serialized = ByteUtils.serialize(new SomeClass(42, 4711L));
			@SuppressWarnings("unused")
			SomeDerivedClass result = ByteUtils.deserialize(serialized);
			fail("Exception expected when assigining the result of deserialize.");
		} catch (ClassCastException e) {
			assertEquals(
					"com.kobil.ssms.kernel.logic.util.ByteUtilsTest$SomeClass cannot be cast to com.kobil.ssms.kernel.logic.util.ByteUtilsTest$SomeDerivedClass",
					e.getMessage());
		}
	}

	private static class SomeClass implements Serializable {
		private static final long serialVersionUID = 1L;
		private int anInt;
		private Long aLong;

		private SomeClass(int anInt, Long aLong) {
			this.anInt = anInt;
			this.aLong = aLong;
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((aLong == null) ? 0 : aLong.hashCode());
			result = prime * result + anInt;
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			SomeClass other = (SomeClass) obj;
			if (aLong == null) {
				if (other.aLong != null)
					return false;
			} else if (!aLong.equals(other.aLong))
				return false;
			if (anInt != other.anInt)
				return false;
			return true;
		}
	}

	private static class SomeDerivedClass extends SomeClass {

		private static final long serialVersionUID = 3146691133982036341L;

		private SomeDerivedClass(int anInt, long aLong) {
			super(anInt, aLong);
		}
	}
}
