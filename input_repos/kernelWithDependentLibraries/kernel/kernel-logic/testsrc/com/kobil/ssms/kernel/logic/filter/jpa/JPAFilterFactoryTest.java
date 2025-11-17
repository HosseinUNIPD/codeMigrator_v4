package com.kobil.ssms.kernel.logic.filter.jpa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.metamodel.ManagedType;
import javax.persistence.metamodel.SingularAttribute;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterFactoryTest.ParameterMock.MockProvider;

/**
 * 
 * @author Manuel Hartl / Joachim Frank
 *
 */
public class JPAFilterFactoryTest {

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	public void testGetFilterPredicates() {
		CriteriaBuilder cb = mock(CriteriaBuilder.class);
		Root<?> root=null;
		CombinedFilter filters =mock(CombinedFilter.class);
		FilterCollection internalFilterCollection = mock(FilterCollection.class);
		FilterCollection userFilterCollection = mock(FilterCollection.class);
		when(filters.getInternalFilter()).thenReturn(internalFilterCollection);
		when(filters.getUserFilter()).thenReturn(userFilterCollection);
		Predicate predicate = JPAFilterFactory.getFilterPredicates(cb, root, filters);
		assertNull("predicate is null",predicate);
	}


	@Test
	public void testConvertWildCardsForLike() {
		
		// the expected string is the string, which shall be sent to database
		// Note: '*' and '?' must not be escaped in this string, because database does not know '*' and '?' as wildcards. 

		assertEquals("%abc\\%", JPAFilterFactory.convertWildcardsForJPALike("%abc\\%"));
		assertEquals("%abc\\_", JPAFilterFactory.convertWildcardsForJPALike("%abc\\_"));
		assertEquals("%abc*", JPAFilterFactory.convertWildcardsForJPALike("%abc\\*"));
		assertEquals("%abc?", JPAFilterFactory.convertWildcardsForJPALike("%abc\\?"));
		
		assertEquals("\\%abc%", JPAFilterFactory.convertWildcardsForJPALike("\\%abc%"));
		assertEquals("\\_abc_", JPAFilterFactory.convertWildcardsForJPALike("\\_abc_"));
		assertEquals("*abc%", JPAFilterFactory.convertWildcardsForJPALike("\\*abc*"));
		assertEquals("?abc_", JPAFilterFactory.convertWildcardsForJPALike("\\?abc?"));


		assertEquals("%ab\\%c", JPAFilterFactory.convertWildcardsForJPALike("%ab\\%c"));
		assertEquals("%ab\\_c", JPAFilterFactory.convertWildcardsForJPALike("%ab\\_c"));
		assertEquals("%ab*c", JPAFilterFactory.convertWildcardsForJPALike("%ab\\*c"));
		assertEquals("%ab?c", JPAFilterFactory.convertWildcardsForJPALike("%ab\\?c"));

		assertEquals("\\%%abc", JPAFilterFactory.convertWildcardsForJPALike("\\%%abc"));
		assertEquals("\\_%abc", JPAFilterFactory.convertWildcardsForJPALike("\\_%abc"));
		assertEquals("*%abc", JPAFilterFactory.convertWildcardsForJPALike("\\*%abc"));
		assertEquals("?%abc", JPAFilterFactory.convertWildcardsForJPALike("\\?%abc"));

		// no escaping
		assertEquals("\\\\%%abc", JPAFilterFactory.convertWildcardsForJPALike("\\\\%%abc"));
		assertEquals("\\\\_%abc", JPAFilterFactory.convertWildcardsForJPALike("\\\\_%abc"));
		assertEquals("\\\\%%abc", JPAFilterFactory.convertWildcardsForJPALike("\\\\*%abc")); // unknown wildcard must be replaced
		assertEquals("\\\\_%abc", JPAFilterFactory.convertWildcardsForJPALike("\\\\?%abc")); // unknown wildcard must be replaced
	}
	
	
	@Test
	public void testUnescapeStringForJPAEquals() {
		assertEquals("abc%", JPAFilterFactory.unescapeStringForJPAEquals("abc\\%"));
		assertEquals("abc_", JPAFilterFactory.unescapeStringForJPAEquals("abc\\_"));
		assertEquals("abc*", JPAFilterFactory.unescapeStringForJPAEquals("abc\\*"));
		assertEquals("abc?", JPAFilterFactory.unescapeStringForJPAEquals("abc\\?"));
		assertEquals("abc\\", JPAFilterFactory.unescapeStringForJPAEquals("abc\\\\"));

		
		assertEquals("ab%c", JPAFilterFactory.unescapeStringForJPAEquals("ab\\%c"));
		assertEquals("ab_c", JPAFilterFactory.unescapeStringForJPAEquals("ab\\_c"));
		assertEquals("ab*c", JPAFilterFactory.unescapeStringForJPAEquals("ab\\*c"));
		assertEquals("ab?c", JPAFilterFactory.unescapeStringForJPAEquals("ab\\?c"));
		assertEquals("ab\\c", JPAFilterFactory.unescapeStringForJPAEquals("ab\\\\c"));

		assertEquals("%abc", JPAFilterFactory.unescapeStringForJPAEquals("\\%abc"));
		assertEquals("_abc", JPAFilterFactory.unescapeStringForJPAEquals("\\_abc"));
		assertEquals("*abc", JPAFilterFactory.unescapeStringForJPAEquals("\\*abc"));
		assertEquals("?abc", JPAFilterFactory.unescapeStringForJPAEquals("\\?abc"));
		assertEquals("\\abc", JPAFilterFactory.unescapeStringForJPAEquals("\\\\abc"));
	}
	
	@Test
	public void testContainsWildcards() {
		// escaped wildcards
		assertFalse(JPAFilterFactory.containsWildcards("abc\\%")); // abc\% --> search abc% with equals in sql 
		assertFalse(JPAFilterFactory.containsWildcards("abc\\_")); // abc\_ --> search abc_ with equals in sql 
		assertFalse(JPAFilterFactory.containsWildcards("abc\\*")); // abc\* --> search abc* with equals in sql 
		assertFalse(JPAFilterFactory.containsWildcards("abc\\?")); // abc\? --> search abc? with equals in sql
		assertFalse(JPAFilterFactory.containsWildcards("\\?abc"));
		assertFalse(JPAFilterFactory.containsWildcards("abc\\*"));
		assertFalse(JPAFilterFactory.containsWildcards("ab\\%c"));
		assertFalse(JPAFilterFactory.containsWildcards("a\bc\\_"));

		// escaped wildcards but like-case because of other wildcard
		assertTrue(JPAFilterFactory.containsWildcards("%abc\\%")); // %abc\% --> search %abc\% with like in sql 	
		assertTrue(JPAFilterFactory.containsWildcards("%abc\\_")); // %abc\_ --> search %abc\_ with like in sql 
		assertTrue(JPAFilterFactory.containsWildcards("%abc\\*")); // *abc\* --> search %abc* with like in sql; here escape of * must be removed 
		assertTrue(JPAFilterFactory.containsWildcards("%abc\\?")); // ?abc\? --> search _abc? with like in sql; here escape of ? must be removed

		assertTrue(JPAFilterFactory.containsWildcards("\\%abc%"));  	
		assertTrue(JPAFilterFactory.containsWildcards("\\_abc_"));  
		assertTrue(JPAFilterFactory.containsWildcards("\\*abc*"));  
		assertTrue(JPAFilterFactory.containsWildcards("\\?abc?")); 

		assertTrue(JPAFilterFactory.containsWildcards("abc\\%abc%"));  	
		assertTrue(JPAFilterFactory.containsWildcards("abc\\_abc_"));  
		assertTrue(JPAFilterFactory.containsWildcards("abc\\*abc*"));  
		assertTrue(JPAFilterFactory.containsWildcards("abc\\?abc?")); 

		// no wildcards
		assertFalse(JPAFilterFactory.containsWildcards("abc"));
		assertFalse(JPAFilterFactory.containsWildcards("saduio-fisa."));
		assertFalse(JPAFilterFactory.containsWildcards("aäsdßsdf"));
		
		
		// real wildcards
		assertTrue(JPAFilterFactory.containsWildcards("abc?"));
		assertTrue(JPAFilterFactory.containsWildcards("?abc"));
		assertTrue(JPAFilterFactory.containsWildcards("ab?c"));
		assertTrue(JPAFilterFactory.containsWildcards("*abc"));
		assertTrue(JPAFilterFactory.containsWildcards("ab*c"));
		assertTrue(JPAFilterFactory.containsWildcards("abc*"));
		assertTrue(JPAFilterFactory.containsWildcards("a*bc*"));
		assertTrue(JPAFilterFactory.containsWildcards("*abc*"));
		assertTrue(JPAFilterFactory.containsWildcards("abc%"));
		assertTrue(JPAFilterFactory.containsWildcards("%abc"));
		assertTrue(JPAFilterFactory.containsWildcards("ab%c"));
		assertTrue(JPAFilterFactory.containsWildcards("_abc"));
		assertTrue(JPAFilterFactory.containsWildcards("ab_c"));
		assertTrue(JPAFilterFactory.containsWildcards("abc_"));
		assertTrue(JPAFilterFactory.containsWildcards("abc__"));
		assertTrue(JPAFilterFactory.containsWildcards("a_bc_"));
		assertTrue(JPAFilterFactory.containsWildcards("_abc_"));
		assertTrue(JPAFilterFactory.containsWildcards("_abc%"));
	}

	static class ParameterMock {
		
		static class MockProvider {
			CriteriaBuilder cb;
			@SuppressWarnings("rawtypes")
			Root root;
			CombinedFilter filters;
		}

		private int filterType = FilterType.STRING;
		private String value;
		private FilterConditionType conditionType;
		
		public ParameterMock() {
		}

		public ParameterMock withValue(String value) {
			this.value = value;
			return this;
		}

		public ParameterMock withCondition(FilterConditionType conditionType) {
			this.conditionType = conditionType;
			return this;
		}
		
		@SuppressWarnings({ "rawtypes", "unchecked" })
		public MockProvider build() {
		
			if (value == null) {
				throw new IllegalArgumentException();
			}
			if (conditionType == null) {
				throw new IllegalArgumentException();
			}
			
			/** mock all the other objects */
			CriteriaBuilder cb = mock(CriteriaBuilder.class);

			Root root= mock(Root.class);
			when(root.getJavaType()).thenReturn(String.class);

			CombinedFilter filters =mock(CombinedFilter.class);

			ManagedType managedType = mock(ManagedType.class);		
			when(managedType.getJavaType()).thenReturn(String.class);

			SingularAttribute attribute = mock(SingularAttribute.class);
			when(attribute.getDeclaringType()).thenReturn(managedType);

			JPAFilterColumnInfo filterColumnInfo = mock(JPAFilterColumnInfo.class);
			when(filterColumnInfo.getJoinReference()).thenReturn(attribute);
			when(filterColumnInfo.getJPAReference()).thenReturn(attribute);

			UsableSearchFilter someFilter = mock(UsableSearchFilter.class);
			when(someFilter.getFilterColumnInfo()).thenReturn(filterColumnInfo);

			when(someFilter.getFilterType()).thenReturn(filterType);
			when(someFilter.getConvertedValue()).thenReturn(value);
			when(someFilter.getCondition()).thenReturn(conditionType);

			FilterCollection userFilterCollection = new FilterCollection<UsableSearchFilter>(LogicalOperators.AND);		
			userFilterCollection.addFilter(someFilter);
			
			FilterCollection internalFilterCollection = mock(FilterCollection.class);
			when(filters.getInternalFilter()).thenReturn(internalFilterCollection);
			when(filters.getUserFilter()).thenReturn(userFilterCollection);
			
			MockProvider provider = new MockProvider();
			provider.cb = cb;
			provider.root = root;
			provider.filters = filters;

			return provider;			
		}
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testGetFilterPredicates_Like() {

		String searchString = "withWildcard%";
		MockProvider provider = new ParameterMock()
			.withCondition(FilterConditionType.EQUALS)
			.withValue(searchString)
			.build();

		JPAFilterFactory.getFilterPredicates(provider.cb, provider.root, provider.filters);

		verify(provider.cb, times(0)).equal(any(Expression.class), eq(searchString));
		verify(provider.cb, times(1)).like(any(Expression.class), eq(searchString), eq('\\'));

		searchString = "withWildcard_";
		provider = new ParameterMock()
			.withCondition(FilterConditionType.EQUALS)
			.withValue(searchString)
			.build();

		JPAFilterFactory.getFilterPredicates(provider.cb, provider.root, provider.filters);

		verify(provider.cb, times(0)).equal(any(Expression.class), eq(searchString));
		verify(provider.cb, times(1)).like(any(Expression.class), eq(searchString), eq('\\'));
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testGetFilterPredicates_Equals() {

		String searchString = "withoutWildcard";
		MockProvider provider = new ParameterMock()
			.withCondition(FilterConditionType.EQUALS)
			.withValue(searchString)
			.build();

		JPAFilterFactory.getFilterPredicates(provider.cb, provider.root, provider.filters);

		verify(provider.cb, times(1)).equal(any(Expression.class), eq(searchString));
		verify(provider.cb, times(0)).like(any(Expression.class), eq(searchString), eq('\\'));
	}
	
	@SuppressWarnings("unchecked")
	@Test
	public void testGetFilterPredicates_NotLike() {

		String searchString = "withWildcard%";
		MockProvider provider = new ParameterMock()
			.withCondition(FilterConditionType.NEQUALS)
			.withValue(searchString)
			.build();

		JPAFilterFactory.getFilterPredicates(provider.cb, provider.root, provider.filters);

		verify(provider.cb, times(0)).notEqual(any(Expression.class), eq(searchString));
		verify(provider.cb, times(1)).notLike(any(Expression.class), eq(searchString), eq('\\'));

		searchString = "withWildcard_";
		provider = new ParameterMock()
			.withCondition(FilterConditionType.NEQUALS)
			.withValue(searchString)
			.build();

		JPAFilterFactory.getFilterPredicates(provider.cb, provider.root, provider.filters);

		verify(provider.cb, times(0)).notEqual(any(Expression.class), eq(searchString));
		verify(provider.cb, times(1)).notLike(any(Expression.class), eq(searchString), eq('\\'));
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testGetFilterPredicates_NotEquals() {

		String searchString = "withoutWildcard";
		MockProvider provider = new ParameterMock()
			.withCondition(FilterConditionType.NEQUALS)
			.withValue(searchString)
			.build();

		JPAFilterFactory.getFilterPredicates(provider.cb, provider.root, provider.filters);

		verify(provider.cb, times(1)).notEqual(any(Expression.class), eq(searchString));
		verify(provider.cb, times(0)).notLike(any(Expression.class), eq(searchString), eq('\\'));
	}
	
	@Test
	public void testEscapSpecialCharacters() {
		String testStr = "Special Character *";
		assertEquals("Special Character \\*", JPAFilterFactory.escapeWildcardChars(testStr));
		
		testStr = "Special Character %";
		assertEquals("Special Character \\%", JPAFilterFactory.escapeWildcardChars(testStr));
		
		testStr = "Special Character \\";
		assertEquals("Special Character \\\\", JPAFilterFactory.escapeWildcardChars(testStr));
		
		testStr = "Special Character _";
		assertEquals("Special Character \\_", JPAFilterFactory.escapeWildcardChars(testStr));
		
		testStr = "Special Character ?";
		assertEquals("Special Character \\?", JPAFilterFactory.escapeWildcardChars(testStr));
		
		testStr = "Special Character ()";
		assertEquals("Special Character ()", JPAFilterFactory.escapeWildcardChars(testStr));
		
		testStr = "Special Character []";
		assertEquals("Special Character \\[\\]", JPAFilterFactory.escapeWildcardChars(testStr));
	}
	
}
