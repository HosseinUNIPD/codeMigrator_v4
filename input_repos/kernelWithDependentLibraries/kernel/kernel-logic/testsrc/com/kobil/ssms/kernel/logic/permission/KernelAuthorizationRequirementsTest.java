package com.kobil.ssms.kernel.logic.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.utils.ReflectionUtils;

public class KernelAuthorizationRequirementsTest {

    private KernelAuthorizationRequirements kar;

    @Before
    public void setUp() {
	    kar = new KernelAuthorizationRequirements();
    }
    
    @Test
    public void testGetID() {
    	assertEquals(KernelModuleControl.ID, kar.getModuleID());
    }
 
    @Test
    public void testGetDefaultPermissionsOfModule() {

        TenantContext tenantCtx = mock(TenantContext.class);
        when(tenantCtx.isCurrentTenantMaster()).thenReturn(false);

        ReflectionUtils.setPrivateField(kar, "tenantCtx", tenantCtx);

    	assertEquals("Number of default permissions is wrong", 35, kar.getDefaultPermissionsOfModule().size());
    	assertTrue("Does not contain "+KernelPermissions.S_DB_TEXT_RESOURCE_MANAGE, kar.getDefaultPermissionsOfModule().contains(KernelPermissions.DB_TEXT_RESOURCE_MANAGE));
    }
}
