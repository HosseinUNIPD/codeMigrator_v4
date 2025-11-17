package com.kobil.ssms.kernel.logic.logic.filter.jpa;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.SingularAttribute;
// import org.hibernate.query.criteria.internal.path.SingularAttributePath;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.metamodel.SingularAttribute;

import com.kobil.ssms.kernel.logic.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.logic.filter.LogicalOperators;

/**
 * 
 * @author Simon Kulessa
 */
public class JPAFilterFactory {
	
	/**
	 * This function is used to escape SQL Wildcard Characters like '\', '?','%','*','_', '[charlist]'.
	 * I.e. "abc?" will be converted to "abc\?".
	 *  
	 * @param searchStr
	 * @return
	 */
	public static String escapeWildcardChars(String searchStr){
		return searchStr.replaceAll("(?=[]\\[\\\\?%*_])", "\\\\");
	}

	/**
	 * removes escapes so that JPA equals search works correctly (it would not go for escapes, so we need to remove them first).
	 * 
	 * Strategy is to always skip first escape char. This also means that an escape char followed by a non-escapable char (other than '\', '?','%','*','_') is silently discarded as well. I.e. "\abc" will be converted to "abc".
	 * @param string
	 * @return
	 */
	static String unescapeStringForJPAEquals(final String string) {
		assert (string != null) : "value is not supposed to be null";

		StringBuilder sb = new StringBuilder(string.length());
		
		boolean escaped = false;
		
		for (char c : string.toCharArray()) {

			if (c == '\\' && !escaped) {
				escaped = true;
				continue;
			}
			escaped = false; // everything terminates escapes
			sb.append(c);
		}
		
		return sb.toString();
	}

	/**
	 * parses String and converts wild cards for JPA like search. I.e. converts '*' to '%' and '?' to '_', if they are not escaped.
	 * 
	 * @param string to converts
	 * @return converted String
	 */
	static String convertWildcardsForJPALike(final String string) {
		assert (string != null) : "value is not supposed to be null";

		StringBuilder sb = new StringBuilder(string.length());
		
		boolean escaped = false;
		
		for (char c: string.toCharArray()) {
			switch (c) {
			case '\\':
				sb.append(c);

				escaped = escaped ? false : true;
				break;
			case '?':
			case '*':
				if (escaped) {
					// remove escape sign and keep char
					sb.setCharAt(sb.length() - 1, c);
					escaped = false;
				} else {
					// leave escape sign and convert wildcard
					sb.append(c == '?' ? '_' : '%');
				}
				break;
			default:
				if (escaped) {
					escaped = false;
				}
				sb.append(c);
			}
		}
		
		return sb.toString();
	}


	
	static boolean containsWildcards(final String string) {
		assert string != null : "argument must not be null";

		boolean escaped = false;
		for (char c : string.toCharArray()) {
			switch (c) {
			case '\\':
				escaped = escaped ? false : true;
				break;
			case '%':
			case '*':
			case '_':
			case '?':
				if (escaped) {
					escaped = false;
				} else {
					return true;
				}
				break;
			default:
				if (escaped) {
					escaped = false;
				}
			}
		}

		return false;
	}

	static Date setMinimumTime(Date date) {
		assert (date != null) : "date is not supposed to be null";
		
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, cal.getMinimum(Calendar.HOUR_OF_DAY));
		cal.set(Calendar.MINUTE, cal.getMinimum(Calendar.MINUTE));
		cal.set(Calendar.SECOND, cal.getMinimum(Calendar.SECOND));
		cal.set(Calendar.MILLISECOND, cal.getMinimum(Calendar.MILLISECOND));
		return cal.getTime();
	}

	static Date setMaxTime(Date date) {
		assert (date != null) : "date is not supposed to be null";
		
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, cal.getMaximum(Calendar.HOUR_OF_DAY));
		cal.set(Calendar.MINUTE, cal.getMaximum(Calendar.MINUTE));
		cal.set(Calendar.SECOND, cal.getMaximum(Calendar.SECOND));
		cal.set(Calendar.MILLISECOND, cal.getMaximum(Calendar.MILLISECOND));
		return cal.getTime();
	}
	
	private static Date setMinimumMilliseconds(Date date) {
		assert (date != null) : "date is not supposed to be null";

		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.MILLISECOND, cal.getMinimum(Calendar.MILLISECOND));
		return cal.getTime();
	}

	private static Date setMaximumMilliseconds(Date date) {
		assert (date != null) : "date is not supposed to be null";

		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.MILLISECOND, cal.getMaximum(Calendar.MILLISECOND));
		return cal.getTime();
	}
	
	public static Predicate getFilterPredicates(CriteriaBuilder cb, Root<?> root, CombinedFilter filters) {
		return getFilterPredicates(cb, root, filters, null);
	}

	public static Predicate getFilterPredicates(CriteriaBuilder cb, Root<?> root, CombinedFilter filters, DatabaseTypes databaseType) {

		assert filters != null : "filters == null";
		assert filters.getInternalFilter() != null : "filters.getInternalFilter() == null";
		assert filters.getUserFilter() != null : "filters.getUserFilter() == null";

    	if (filters.getInternalFilter() == null || filters.getInternalFilter().size() == 0) {

        	if (filters.getUserFilter().size() == 0) {
        		return null;
        	} else {
        		return getFilterPredicates(cb, root, filters.getUserFilter(), databaseType);
        	}

        // Assemble normal field
    	} else if (filters.getUserFilter() == null || filters.getUserFilter().size() == 0) {
    		return getFilterPredicates(cb, root, filters.getInternalFilter());
    	}
    	
    	// Assemble both parts and concatenate them
    	Predicate userPredicates = getFilterPredicates(cb, root, filters.getUserFilter(), databaseType);
    	Predicate internalPredicates = getFilterPredicates(cb, root, filters.getInternalFilter());

		if (filters.getLogicalConnector().equals(LogicalOperators.AND)) {
			return (cb.and(userPredicates, internalPredicates));
		} else {
			return (cb.or(userPredicates, internalPredicates));
		}
	}

	/**
	 * find join identified by declaring type in a set of joins
	 * 
	 * @param rootJoins
	 * @param declaringType the type to find in the joins
	 * @return
	 */
	private static From<?, ?> getJoinByDeclaringType(Set<? extends Join<?,?>> rootJoins, Class<?> declaringType, Attribute<?,?> joinAttribute) {
		
		Set<? extends Join<?,?>> tableJoins;
		Set<? extends Join<?,?>> subJoins;
		
		Stack<Set<? extends Join<?,?>>> stack = new Stack<Set<? extends Join<?,?>>>();
		stack.push(rootJoins);

		while (!stack.isEmpty()) {

			tableJoins = stack.pop();
			for(Join<?, ?> join : tableJoins){
				if (declaringType.isAssignableFrom(join.getJavaType())) {
					
					if (joinAttribute == null || join.getAttribute().equals(joinAttribute)) {
						return join;
					}
				}

				subJoins = join.getJoins();
				if (subJoins != null) {
					stack.push(subJoins);
				}
			}
		}

		return null;
	}
	
	/**
	 * find Fetch identified by declaring type in a set of Fetches
	 * 
	 * @param fetches
	 * @param declaringType the type to find in the Fetches
	 * @return
	 */
	private static From<?, ?> getFetchByDeclaringType(Set<? extends Fetch<?,?>> fetches, Class<?> declaringType, Attribute<?,?> fetchAttribute) {
		
		Set<? extends Fetch<?,?>> tableFetches;
		Set<? extends Fetch<?,?>> subFetches;
		
		Stack<Set<? extends Fetch<?,?>>> stack = new Stack<>();
		stack.push(fetches);

		while (!stack.isEmpty()) {

			tableFetches = stack.pop();
			for(Fetch<?, ?> fetch : tableFetches){
				if (declaringType.isAssignableFrom(((Join<?, ?>)fetch).getJavaType())) {
					
					if (fetchAttribute == null || fetch.getAttribute().equals(fetchAttribute)) {
						return (Join<?, ?>)fetch;
					}
				}

				subFetches = fetch.getFetches();
				if (subFetches != null) {
					stack.push(subFetches);
				}
			}
		}

		return null;
	}

	public static Expression<?> getExpression(Root<?> root, JPASortingColumnInfo orderInfo) {
		Expression<?> expression = null;
		SingularAttribute<?, ?> attribute = (SingularAttribute<?, ?>) (orderInfo).getJPAReference();
		SingularAttribute<?, ?> joinAttribute = (SingularAttribute<?, ?>) (orderInfo).getJoinReference();
		assert (attribute != null);

		From<?, ?> from = null;
		if(orderInfo.getRootJPAReference() != null) {
			SingularAttribute<Object, Object> rootJpaAttr = (SingularAttribute<Object, Object>) orderInfo.getRootJPAReference();
			Path<?> rootExpression = root.get(rootJpaAttr);
			if(rootExpression == null){
				throw new RuntimeException("Invalid Sorting Root: "+ rootJpaAttr.getDeclaringType().getJavaType() + " - " + attribute.getName()
						                   + " : No path could be created from the root to the defined root attribute. ");
			}
			expression = getExpressionByType(rootExpression, attribute, orderInfo.getFilterType());
			return expression;
		}
		if (attribute.getDeclaringType().getJavaType().isAssignableFrom(root.getJavaType())) {
			from = root;
		} else if (root.getJoins() != null && root.getJoins().size() > 0) {
			from = getJoinByDeclaringType(root.getJoins(), attribute.getDeclaringType().getJavaType(), joinAttribute);
		} else if(root.getFetches() != null && root.getFetches().size() > 0) {
			from = getFetchByDeclaringType(root.getFetches(), attribute.getDeclaringType().getJavaType(), joinAttribute);
		}  

		if(from == null){
			throw new RuntimeException("Invalid Sorting : "+ attribute.getDeclaringType().getJavaType() + " - " + attribute.getName()
					                   + " : No path could be created from the root to the defined attribute. The reason might be a missing join.");
		}

		return getExpressionByType(from, attribute, orderInfo.getFilterType());
	}
	
	private static Expression<?> getExpressionByType(Path<?> from, SingularAttribute<?, ?> attribute, int filterType) {
		Expression<?> expression = null;
		switch (filterType) {
			case FilterType.ENUM:
				expression = from.<Enum> get((SingularAttribute<Object, Enum>) attribute);				
				break;
			case FilterType.STRING: 
				expression = from.<String> get((SingularAttribute<Object, String>) attribute);
				break;
			case FilterType.NUMERIC: 
				expression = from.<Long> get((SingularAttribute<Object, Long>) attribute);
				break;
			case FilterType.DATE: 
				expression = from.<Date> get((SingularAttribute<Object, Date>) attribute);
				break;
			case FilterType.DATE_TIME: 
				expression = from.<Date> get((SingularAttribute<Object, Date>) attribute);
				break;
			case FilterType.UUID: 
				expression = from.get((SingularAttribute<Object, UUID>) attribute);		
				break;
			case FilterType.BOOLEAN: 
				expression = from.get((SingularAttribute<Object, Boolean>) attribute);		
				break;				
			default:
				throw new RuntimeException("Unsupported sotring field type : " + filterType);				
		}
		return expression;
	}

	public static Predicate getFilterPredicates(CriteriaBuilder cb, Root<?> root, FilterCollection<? extends InternalSearchFilter> filters) {
		return getFilterPredicates(cb, root, filters, null);
	}

	public static Predicate getFilterPredicates(CriteriaBuilder cb, Root<?> root, FilterCollection<? extends InternalSearchFilter> filters, DatabaseTypes databaseType) {

		assert (cb != null);
		assert (root != null);
		assert (filters != null);
		assert (!filters.isEmpty());

		List<Predicate> predicates = new ArrayList<>();
		
		for (InternalSearchFilter filter : filters.getFilters()) {

			SingularAttribute<?, ?> attribute = (SingularAttribute<?, ?>) ((JPAFilterColumnInfo) filter.getFilterColumnInfo()).getJPAReference();
			SingularAttribute<?, ?> joinAttribute = (SingularAttribute<?, ?>) ((JPAFilterColumnInfo) filter.getFilterColumnInfo()).getJoinReference();
			assert (attribute != null);

			From<?, ?> from = null;
			if (attribute.getDeclaringType().getJavaType().isAssignableFrom(root.getJavaType())) {
				from = root;
			} else if (root.getJoins() != null && root.getJoins().size() > 0) {
				from = getJoinByDeclaringType(root.getJoins(), attribute.getDeclaringType().getJavaType(), joinAttribute);
			} else if(root.getFetches() != null && root.getFetches().size() > 0) {
				from = getFetchByDeclaringType(root.getFetches(), attribute.getDeclaringType().getJavaType(), joinAttribute);
			}

			if(from == null){
				throw new RuntimeException("Invalid Filter : "+ attribute.getDeclaringType().getJavaType() + " - " + attribute.getName()
						                   + " : No path could be created from the root to the defined attribute. The reason might be a missing join.");
			}

			switch (filter.getFilterType()) {
				case FilterType.ENUM: {
					// TODO: Check; should be ok as we go for equals
					String convertedString = unescapeStringForJPAEquals((String) filter.getConvertedValue());
					
					@SuppressWarnings("rawtypes")
					Expression<Enum> expression = from.<Enum> get((SingularAttribute<Object, Enum>) attribute);
					@SuppressWarnings("unchecked")
					Enum<?> enumValue = Enum.valueOf(expression.getJavaType(), convertedString);
					if (filter.getCondition() == FilterConditionType.EQUALS) {
						predicates.add(cb.equal(expression, enumValue));			
					} else if (filter.getCondition() == FilterConditionType.NEQUALS) {
						predicates.add(cb.notEqual(expression, enumValue));
					} else {
						throw new RuntimeException("unsupported operation <" + filter.getFilterType() + ", " + filter.getCondition() + ">");
					}
					
					break;
				}
				case FilterType.STRING: {

					String rawString = (String) filter.getConvertedValue();
					Expression<String> expression = from.<String> get((SingularAttribute<Object, String>) attribute);

					if (DatabaseTypes.POSTGRESQL.equals(databaseType) && isNeedCaseInsensitiveCompare(expression)) {
						expression = cb.lower(expression);
						rawString = rawString.toLowerCase();
					}

					FilterConditionType type = filter.getCondition();
					if (type == FilterConditionType.IS) {
						// IS should be used when it is clear that no wildcards are supported, so nothing to do here. TODO: Check 
						predicates.add(cb.equal(expression, rawString));
						
					} else if (type == FilterConditionType.EQUALS) {
						if (containsWildcards(rawString)) {
							predicates.add(cb.like(expression, convertWildcardsForJPALike(rawString), '\\'));
						} else {
							// no wildcards used, so just use equals
							predicates.add(cb.equal(expression, unescapeStringForJPAEquals(rawString)));
						}
						
					} else if (type == FilterConditionType.LESSER) {
						predicates.add(cb.lessThan(expression, rawString));
						
					} else if (type == FilterConditionType.GREATER) {
						predicates.add(cb.greaterThan(expression, rawString));
						
					} else if (type == FilterConditionType.NEQUALS) {
						
						if (containsWildcards(rawString)) {
							predicates.add(cb.notLike(expression, convertWildcardsForJPALike(rawString), '\\'));
						} else {
							// no wildcards used, so just use equals
							predicates.add(cb.notEqual(expression, unescapeStringForJPAEquals(rawString)));
						}
					} else {
						throw new RuntimeException("unsupported operation <" + filter.getFilterType() + ", " + filter.getCondition() + ">");
					}
				} break;
				
			case FilterType.HEXSTRING: {
				
				Long longValue = (Long) filter.getConvertedValue();
				Expression<String> expression = from.<String> get((SingularAttribute<Object, String>) attribute);
				if (filter.getCondition() == FilterConditionType.EQUALS) {
					predicates.add(cb.equal(expression, longValue));
				} else if (filter.getCondition() == FilterConditionType.NEQUALS) {
					predicates.add(cb.notEqual(expression, longValue));
				} else {
					throw new RuntimeException("unsupported operation <" + filter.getFilterType() + ", " + filter.getCondition() + ">");
				}
			} break;

			case FilterType.BOOLEAN:

				assert (filter.getConvertedValue() != null) : "converted value is not supposed to be null";

				predicates.add(cb.equal(from.get((SingularAttribute<Object, Boolean>) attribute),
						filter.getConvertedValue()));
				break;
				
		    case FilterType.PRESENT:
	    		if (((Boolean) filter.getConvertedValue()).booleanValue()) {
	    			predicates.add(cb.isNotNull(from.get((SingularAttribute<Object, Object>) attribute)));
	    		} else {
	    			predicates.add(cb.isNull(from.get((SingularAttribute<Object, Object>) attribute)));
	    		}
		    	break;

			case FilterType.NUMERIC: {
				
				Expression<Long> expression = from.<Long> get((SingularAttribute<Object, Long>) attribute);
				Number number = (Number) filter.getConvertedValue();
				
				if (filter.getCondition() == FilterConditionType.EQUALS) {
					predicates.add(cb.equal(expression, number));
				} else if (filter.getCondition() == FilterConditionType.LESSER) {
					predicates.add(cb.lt(expression, number));
				} else if (filter.getCondition() == FilterConditionType.GREATER) {
					predicates.add(cb.gt(expression, number));
				} else if (filter.getCondition() == FilterConditionType.NEQUALS) {
					predicates.add(cb.notEqual(expression, number));
				} else if (filter.getCondition() == FilterConditionType.GREATER_EQUALS) {
					predicates.add(cb.ge(expression, number));
				}
			} break;

			case FilterType.DATE: {
				Expression<Date> expressionDate = from.<Date> get((SingularAttribute<Object, Date>) attribute);
				Date date = (Date) filter.getConvertedValue();
				if (filter.getCondition() == FilterConditionType.EQUALS) {
					predicates.add(cb.between(expressionDate, setMinimumTime(date), setMaxTime(date)));
				} else if (filter.getCondition() == FilterConditionType.LESSER) {
					predicates.add(cb.lessThan(expressionDate, setMinimumTime(date)));
				} else if (filter.getCondition() == FilterConditionType.GREATER) {
					predicates.add(cb.greaterThan(expressionDate, setMaxTime(date)));
				} else if (filter.getCondition() == FilterConditionType.NEQUALS) {
					predicates.add(cb.not(cb.between(expressionDate, setMinimumTime(date), setMaxTime(date))));
				} else if (filter.getCondition() == FilterConditionType.GREATER_EQUALS) {
					predicates.add(cb.greaterThanOrEqualTo(expressionDate, setMinimumTime(date)));
				}
			} break;

			case FilterType.DATE_TIME: {
				Expression<Date> expression = from.<Date> get((SingularAttribute<Object, Date>) attribute);
				Date date = (Date) filter.getConvertedValue();
				if (filter.getCondition() == FilterConditionType.EQUALS) {
					predicates.add(cb.between(expression, setMinimumMilliseconds(date), setMaximumMilliseconds(date)));
				} else if (filter.getCondition() == FilterConditionType.LESSER) {
					predicates.add(cb.lessThan(expression, date));
				} else if (filter.getCondition() == FilterConditionType.GREATER) {
					predicates.add(cb.greaterThan(expression, date));
				} else if (filter.getCondition() == FilterConditionType.NEQUALS) {
					predicates.add(cb.not(cb.between(expression, date, date)));
				} else if (filter.getCondition() == FilterConditionType.GREATER_EQUALS) {
					predicates.add(cb.greaterThanOrEqualTo(expression, date));
				}
			}
				break;

			case FilterType.UUID: {
				Expression<UUID> expression = from.get((SingularAttribute<Object, UUID>) attribute);
				Object convertedValue = filter.getConvertedValue();
				
				UUID uuid = null;
				if(convertedValue instanceof String){
					uuid = UUID.fromString((String) convertedValue);
				} else {
					uuid = (UUID) filter.getConvertedValue();
				}

				if (filter.getCondition() == FilterConditionType.EQUALS) {
					predicates.add(cb.equal(expression, uuid));
				} else if (filter.getCondition() == FilterConditionType.NEQUALS) {
					predicates.add(cb.notEqual(expression, uuid));
				}
			}
				break;

			default:
				throw new RuntimeException("Unsupported filter type : " + filter.getFilterType());	
			}
		}

		if (predicates.size() == 0) {
			throw new RuntimeException("no criteria");
		} else if (predicates.size() == 1) {
			return predicates.get(0);
		} else {
			if (filters.getLogicalConnector().equals(LogicalOperators.AND)) {
				return (cb.and(predicates.toArray(new Predicate[predicates.size()])));
			} else {
				return (cb.or(predicates.toArray(new Predicate[predicates.size()])));
			}
		}
	}

//	private static boolean isNeedCaseInsensitiveCompare(Expression expression) {
//		boolean result = ((SingularAttributePath) expression).getAttribute().equals(KernelTenant_.tenantId);
//		return result;
//	}

	private static boolean isNeedCaseInsensitiveCompare(Expression<?> expression) {
		if (expression instanceof Path<?> path) {
			if (path.getModel() instanceof SingularAttribute<?, ?> attribute) {
				return attribute.equals(KernelTenant_.tenantId);
			}
		}
		return false;
	}


}
