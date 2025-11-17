package com.kobil.ssms.kernel.logic.pagination;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class RangeParamsTest {

    @Test
    public void init_PaginationParams() {
        RangeParams entity = new RangeParams(1, 2);
        assertEquals(new Integer(1), entity.getFrom());
        assertEquals(new Integer(2), entity.getLimit());
    }

    @Test
    public void change_PaginationParams_success() {
        RangeParams entity = new RangeParams(1, 2);
        assertEquals(new Integer(1), entity.getFrom());
        assertEquals(new Integer(2), entity.getLimit());
        entity.setFrom(10);
        entity.setLimit(20);
        assertEquals(new Integer(10), entity.getFrom());
        assertEquals(new Integer(20), entity.getLimit());
    }

    @Test
    public void validate_success() {
        RangeParams entity = new RangeParams(1, 2);
        entity.validate();
    }

    @Test(expected = IllegalArgumentException.class)
    public void validate_both_null_failed() throws IllegalArgumentException {
        RangeParams entity = new RangeParams(null, null);
        entity.validate();
        fail("An exception expected");
    }

    @Test(expected = IllegalArgumentException.class)
    public void validate_currentPage_null_failed() throws IllegalArgumentException {
        RangeParams entity = new RangeParams(null, 1);
        entity.validate();
        fail("An exception expected");
    }

    @Test(expected = IllegalArgumentException.class)
    public void validate_elementsPerPage_null_failed() throws IllegalArgumentException {
        RangeParams entity = new RangeParams(1, null);
        entity.validate();
        fail("An exception expected");
    }

    @Test()
    public void validate_currentPage_zero_success() throws IllegalArgumentException {
        RangeParams entity = new RangeParams(0, 1);
        entity.validate();
    }

    @Test(expected = IllegalArgumentException.class)
    public void validate_elementsPerPage_zero_failed() throws IllegalArgumentException {
        RangeParams entity = new RangeParams(1, 0);
        entity.validate();
        fail("An exception expected");
    }
}
