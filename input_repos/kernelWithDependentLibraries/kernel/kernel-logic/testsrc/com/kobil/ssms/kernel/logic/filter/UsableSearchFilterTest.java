package com.kobil.ssms.kernel.logic.filter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;

public class UsableSearchFilterTest {

	@Before
	public void setUp() throws Exception {
	}

	@Test
	public void test_ValidDate_German() {
		
		FilterColumnInfo fci = mock(FilterColumnInfo.class);
		when(fci.getFilterType()).thenReturn(FilterType.DATE);
		
		UsableSearchFilter filter = 
				new UsableSearchFilter(KernelViewConstants.VIEW_GROUPS, 1, FilterConditionType.EQUALS, fci, "", null);

		filter.setLocale(Locale.GERMAN);
		filter.setValue("03.07.2013");

		assertTrue(filter.validate());

		filter.setLocale(Locale.GERMAN);
		filter.setValue("13.12.2013");

		assertTrue(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("3.7.2013");

		assertTrue(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("3.7.1913");

		assertTrue(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("2.2.13");

		assertFalse(filter.validate());

		filter.setLocale(Locale.GERMAN);
		filter.setValue("3.7.1813");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("3.7.21913");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("32.7.2113");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("2.72.2113");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("2-2-2113");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.GERMAN);
		filter.setValue("2-2-13");

		assertFalse(filter.validate());

		filter.setLocale(Locale.GERMAN);
		filter.setValue("7/3/1913");

		assertFalse(filter.validate());

	}

	@Test
	public void test_ValidDate_English() {
		
		FilterColumnInfo fci = mock(FilterColumnInfo.class);
		when(fci.getFilterType()).thenReturn(FilterType.DATE);
		
		UsableSearchFilter filter = 
				new UsableSearchFilter(KernelViewConstants.VIEW_GROUPS, 1, FilterConditionType.EQUALS, fci, "", null);

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("07/03/2013");

		assertTrue(filter.validate());

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("7/3/2013");

		assertTrue(filter.validate());

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("12/13/2013");

		assertTrue(filter.validate());

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("7/3/1913");

		assertTrue(filter.validate());
		
		filter.setLocale(Locale.ENGLISH);
		filter.setValue("2/2/13");

		assertFalse(filter.validate());

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("7/3/1813");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.ENGLISH);
		filter.setValue("7/3/21913");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.ENGLISH);
		filter.setValue("7/32/2113");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.ENGLISH);
		filter.setValue("72/2/2113");

		assertFalse(filter.validate());

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("2-2-2113");

		assertFalse(filter.validate());

		filter.setLocale(Locale.ENGLISH);
		filter.setValue("2-2-13");

		assertFalse(filter.validate());
		
		filter.setLocale(Locale.ENGLISH);
		filter.setValue("2.2.2113");

		assertFalse(filter.validate());

	}

}
