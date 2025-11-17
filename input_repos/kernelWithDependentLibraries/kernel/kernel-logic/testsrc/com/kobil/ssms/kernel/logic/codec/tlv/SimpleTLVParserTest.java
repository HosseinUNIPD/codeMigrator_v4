package com.kobil.ssms.kernel.logic.codec.tlv;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Map;

public class SimpleTLVParserTest {
    private SimpleTLVParser entity;

    @Before
    public void setup() {
        entity = new SimpleTLVParser();
    }

    @After
    public void tearDown() {
        entity = null;
    }

    @Test( expected = NullPointerException.class)
    public void parseTLV_null() throws IOException {
        byte[] tlv = null;
        entity.parseTLV(tlv);
    }

    @Test()
    public void parseTLV() throws IOException {
        byte[] tlv = new byte[] { (byte) 128, 2, 4, 1, 2, 3, 4};
        SimpleTLVData simpleTLVData = entity.parseTLV(tlv);
        Assert.assertNotNull(simpleTLVData);
        Map<Integer, byte[]> mappings = simpleTLVData.getMappings();
        Assert.assertNotNull(mappings);
        int key = new BigInteger(1, new byte[]{tlv[0], tlv[1]}).intValue();
        byte[] bytes = mappings.get(key);
        Assert.assertEquals(1, bytes[0]);
        Assert.assertEquals(2, bytes[1]);
        Assert.assertEquals(3, bytes[2]);
        Assert.assertEquals(4, bytes[3]);
    }

    @Test()
    public void parseTLV_first() throws IOException {
        byte[] tlv = new byte[] { (byte) 128, 2, 4, 1, 2, 3, 4};
        SimpleTLVData simpleTLVData = entity.parseTLV(tlv);
        Assert.assertNotNull(simpleTLVData);
        Map<Integer, byte[]> mappings = simpleTLVData.getMappings();
        Assert.assertNotNull(mappings);
        int key = new BigInteger(1, new byte[]{tlv[0], tlv[1]}).intValue();
        byte[] bytes = mappings.get(key);
        Assert.assertEquals(1, bytes[0]);
        Assert.assertEquals(2, bytes[1]);
        Assert.assertEquals(3, bytes[2]);
        Assert.assertEquals(4, bytes[3]);
    }

    @Test()
    public void parseTLV_second() throws IOException {
        byte[] tlv = new byte[] { (byte) 127, 38, 4, 1, 2, 3, 4};
        SimpleTLVData simpleTLVData = entity.parseTLV(tlv);
        Assert.assertNotNull(simpleTLVData);
        Map<Integer, byte[]> mappings = simpleTLVData.getMappings();
        Assert.assertNotNull(mappings);
        int key = new BigInteger(1, new byte[]{tlv[3]}).intValue();
        byte[] bytes = mappings.get(key);
        Assert.assertEquals(3, bytes[0]);
        Assert.assertEquals(4, bytes[1]);
    }

    @Test()
    public void getLen_zero() throws IOException {
        byte[] data = {(byte) 131, 1 };
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        int result = SimpleTLVParser.getLen(inputStream);
        Assert.assertEquals(0, result);
    }

    @Test()
    public void getLen_first() throws IOException {
        byte[] data = {(byte) 129, 1};
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        int result = SimpleTLVParser.getLen(inputStream);
        Assert.assertEquals(1, result);
    }

    @Test()
    public void getLen_second() throws IOException {
        byte[] data = {(byte) 130, 8};
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        int result = SimpleTLVParser.getLen(inputStream);
        Assert.assertEquals(2047, result);
    }
}
