package com.kobil.ssms.kernel.logic.codec.tlv;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Map;

public class SimpleTLVDataTest {
    private SimpleTLVData simpleTLVData;
    private final int ARRAY_SIZE = 1024;

    @Before
    public void setup() {
        simpleTLVData = new SimpleTLVData();
    }

    @After
    public void tearDown() {
        simpleTLVData = null;
    }

    @Test
    public void put_not_null() {
        Assert.assertNotNull(simpleTLVData);
        byte[] tag = new byte[ARRAY_SIZE];
        new SecureRandom().nextBytes(tag);
        byte[] value = new byte[ARRAY_SIZE];
        new SecureRandom().nextBytes(value);
        simpleTLVData.put(tag, value);
        Map<Integer, byte[]> mappings = simpleTLVData.getMappings();
        Assert.assertNotNull(mappings);
        int intValue = new BigInteger(1, tag).intValue();
        byte[] bytes = mappings.get(intValue);
        Assert.assertEquals(value, bytes);
    }

    @Test
    public void put_toString() {
        Assert.assertNotNull(simpleTLVData);
        byte[] tag = new byte[ARRAY_SIZE];
        new SecureRandom().nextBytes(tag);
        byte[] value = new byte[ARRAY_SIZE];
        new SecureRandom().nextBytes(value);
        simpleTLVData.put(tag, value);
        Map<Integer, byte[]> mappings = simpleTLVData.getMappings();
        Assert.assertNotNull(mappings);
        String result = simpleTLVData.toString();
        Assert.assertNotNull(result);
    }
}
