package com.kobil.ssms.kernel.entity;

import java.util.UUID;

import org.apache.logging.log4j.core.util.Assert;
import org.junit.Before;
import org.junit.Test;

public class KernelX509CertificateTest {

    KernelX509Certificate entity;

    @Before
    public void setup() {
        entity = new KernelX509Certificate();
    }

    @Test
    public void toStringTest() {
        String result = entity.toString();
        Assert.isNonEmpty( result );

        int indexOfResult = result.indexOf("tenantId=<null>");
        org.junit.Assert.assertTrue( indexOfResult != -1 );

        UUID uuid = UUID.randomUUID();
        entity.setKsTid(uuid);

        result = entity.toString();
        Assert.isNonEmpty( result );

        indexOfResult = result.indexOf("tenantId=<null>");
        org.junit.Assert.assertTrue( indexOfResult == -1 );

        indexOfResult = result.indexOf("tenantId="+uuid);
        org.junit.Assert.assertTrue( indexOfResult != -1 );
    }
}
