package com.kobil.ssms.kernel.presentation.jsf.tenant;

import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.filter.FilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import org.apache.log4j.spi.LoggerFactory;
import org.junit.*;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import javax.persistence.metamodel.Attribute;


import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({JPAFilterHelper.class, LoggerFactory.class } )
public class KernelTenantBeanTest{
    private KernelTenantBean kernelTenantBean;

    @Before
    public void setUp() throws Exception {
        kernelTenantBean = new KernelTenantBean();
    }

    @After
    public void tearDown() throws Exception {
        kernelTenantBean = null;
    }

    @Test
    public void createDefaultFilter_empty_search_value() {
        String selectedElement = "";

        Attribute<?, ?>  mockJpaAttribute= mock(Attribute.class);

        FilterColumnInfo info = new JPAFilterColumnInfo(mockJpaAttribute, FilterType.STRING);

        UsableSearchFilter filter = new UsableSearchFilter(null, 1, FilterConditionType.EQUALS, info, selectedElement, selectedElement);

        PowerMockito.mockStatic(JPAFilterHelper.class);

        when(JPAFilterHelper.createStringUsableSearchFilter(1,
                KernelViewConstants.VIEW_TENANTS,
                KernelTenant_.tenantId,
                FilterConditionType.EQUALS,
                selectedElement )).thenReturn(filter);

        kernelTenantBean.createDefaultFilter(selectedElement);

        Assert.assertTrue(this.kernelTenantBean instanceof AbstractSearchFilterBean);

        AbstractSearchFilterBean abstractSearchFilterBean = this.kernelTenantBean;
        Assert.assertNotNull( abstractSearchFilterBean);

        List<UsableSearchFilter> filters = abstractSearchFilterBean.getFilters();
        Assert.assertNotNull( filters );
        Assert.assertEquals(1, filters.size());

        UsableSearchFilter entity = filters.get(0);

        Assert.assertEquals(filter.getId(), entity.getId());
        Assert.assertEquals(filter.getValue(), entity.getValue());
        Assert.assertEquals(filter.getConvertedValue(), entity.getConvertedValue());
        Assert.assertEquals(filter.getFilterType(), entity.getFilterType());
        Assert.assertEquals(filter.getLabel(), entity.getLabel());
        Assert.assertEquals(filter.getItem(), entity.getItem());
    }

    @Test
    public void createDefaultFilter_search_value() {
        String selectedElement = "SEARCH_VALUE";

        Attribute<?, ?>  mockJpaAttribute= mock(Attribute.class);

        FilterColumnInfo info = new JPAFilterColumnInfo(mockJpaAttribute, FilterType.STRING);

        UsableSearchFilter filter = new UsableSearchFilter(null, 1, FilterConditionType.EQUALS, info, selectedElement, selectedElement);

        PowerMockito.mockStatic(JPAFilterHelper.class);

        when(JPAFilterHelper.createStringUsableSearchFilter(1,
                KernelViewConstants.VIEW_TENANTS,
                KernelTenant_.tenantId,
                FilterConditionType.EQUALS,
                selectedElement)).thenReturn(filter);

        kernelTenantBean.createDefaultFilter(selectedElement);

        Assert.assertTrue(this.kernelTenantBean instanceof AbstractSearchFilterBean);

        AbstractSearchFilterBean abstractSearchFilterBean = this.kernelTenantBean;

        Assert.assertNotNull( abstractSearchFilterBean);

        List<UsableSearchFilter> filters = abstractSearchFilterBean.getFilters();
        Assert.assertNotNull( filters );
        Assert.assertEquals(1, filters.size());

        UsableSearchFilter entity = filters.get(0);

        Assert.assertEquals(filter.getId(), entity.getId());
        Assert.assertEquals(filter.getValue(), entity.getValue());
        Assert.assertEquals(filter.getConvertedValue(), entity.getConvertedValue());   
        Assert.assertEquals(filter.getFilterType(), entity.getFilterType());
        Assert.assertEquals(filter.getLabel(), entity.getLabel());
        Assert.assertEquals(filter.getItem(), entity.getItem());
        

    }

    @Test
    public void createDefaultFilter_UUID_search_value() {
        UUID uuid = UUID.randomUUID();

        String selectedElement = uuid.toString();

        Attribute<?, ?>  mockJpaAttribute= mock(Attribute.class);

        FilterColumnInfo info = new JPAFilterColumnInfo(mockJpaAttribute, FilterType.STRING);

        UsableSearchFilter filter = new UsableSearchFilter(null, 1, FilterConditionType.EQUALS, info, selectedElement, selectedElement);

        PowerMockito.mockStatic(JPAFilterHelper.class);

        when(JPAFilterHelper.createUUIDUsableSearchFilter(1,
                KernelViewConstants.VIEW_TENANTS,
                KernelTenant_.tenantId,
                FilterConditionType.EQUALS,
                uuid)).thenReturn(filter);

        kernelTenantBean.createDefaultFilter(selectedElement);

        Assert.assertTrue(this.kernelTenantBean instanceof AbstractSearchFilterBean);

        AbstractSearchFilterBean abstractSearchFilterBean = this.kernelTenantBean;

        Assert.assertNotNull( abstractSearchFilterBean);

        List<UsableSearchFilter> filters = abstractSearchFilterBean.getFilters();
        Assert.assertNotNull( filters );
        Assert.assertEquals(1, filters.size());

        UsableSearchFilter entity = filters.get(0);

        Assert.assertEquals(filter.getId(), entity.getId());
        Assert.assertEquals(filter.getValue(), entity.getValue());
        Assert.assertEquals(filter.getConvertedValue(), entity.getConvertedValue());
        Assert.assertEquals(filter.getFilterType(), entity.getFilterType());
        Assert.assertEquals(filter.getLabel(), entity.getLabel());
        Assert.assertEquals(filter.getItem(), entity.getItem());
    }
}
