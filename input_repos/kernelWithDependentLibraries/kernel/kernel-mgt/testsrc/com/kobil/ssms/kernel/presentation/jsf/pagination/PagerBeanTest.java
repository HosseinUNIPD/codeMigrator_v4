package com.kobil.ssms.kernel.presentation.jsf.pagination;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.presentation.jsf.DataControlBean;
import com.kobil.utils.ReflectionUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PagerBeanTest {

    @Mock
    private UserSession userSession;
    
    private PagerBean pagerBean;

    @Before
    public void setUp() {
        pagerBean = new PagerBean();
        DataControlBean dataControlBean = Mockito.mock(DataControlBean.class);
        ReflectionUtils.setPrivateField(pagerBean,"bean", dataControlBean);

        ReflectionUtils.setPrivateField(pagerBean,"userSession", userSession);
        when(userSession.getRowsPerPage()).thenReturn(10);
    }

    @Test
    public void init_pagerBean() {
        pagerBean.init();
        Object rangeParams = ReflectionUtils.getPrivateField(PagerBean.class, pagerBean, "rangeParams");
        assertNotNull(rangeParams);
        RangeParams pager = (RangeParams) rangeParams;
        assertEquals(new Integer(0), pager.getFrom());
        assertEquals(new Integer(userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB), pager.getLimit());

        pagerBean.updatePageItems(pager.getFrom(), userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB, true);
        assertEquals(1, pagerBean.getCurrentPageNumber());
    }

    @Test
    public void change_active_page_success() {
        pagerBean.init();
        Object rangeParams = ReflectionUtils.getPrivateField(PagerBean.class, pagerBean, "rangeParams");
        RangeParams pager = (RangeParams) rangeParams;
        pagerBean.updatePageItems(pager.getFrom(), userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB, true);

        pagerBean.setActivePage(2);
        assertNull(pagerBean.getRangeParams());
        assertEquals(2, pagerBean.getCurrentPageNumber());
    }

    @Test
    public void show_next_and_previous_page_success() {
        pagerBean.init();
        Object rangeParams = ReflectionUtils.getPrivateField(PagerBean.class, pagerBean, "rangeParams");
        RangeParams pager = (RangeParams) rangeParams;
        pagerBean.updatePageItems(pager.getFrom(), userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB, true);

        pagerBean.showNextPage();
        assertEquals(2, pagerBean.getCurrentPageNumber());

        pagerBean.showPreviousPage();
        assertEquals(1, pagerBean.getCurrentPageNumber());
    }

    @Test
    public void show_next_group_and_previous_group_success() {
        pagerBean.init();
        Object rangeParams = ReflectionUtils.getPrivateField(PagerBean.class, pagerBean, "rangeParams");
        RangeParams pager = (RangeParams) rangeParams;
        pagerBean.updatePageItems(pager.getFrom(), userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB, true);

        pagerBean.showNextGroup();
        pager = pagerBean.getRangeParams();
        assertNotNull(pager);
        pagerBean.updatePageItems(pager.getFrom(), userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB, true);

        assertEquals(new Integer(userSession.getRowsPerPage() * Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB), pager.getFrom());
        assertEquals(Constants.AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB + 1, pagerBean.getCurrentPageNumber());

        pagerBean.showPreviousGroup();
        pager = pagerBean.getRangeParams();
        assertNotNull(pager);
        assertEquals(new Integer(0), pager.getFrom());
        assertEquals(1, pagerBean.getCurrentPageNumber());
    }
}
