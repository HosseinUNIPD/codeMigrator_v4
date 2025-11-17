package com.kobil.ssms.kernel.logic.logic.filter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * This class contains a collection of filters bound to a table name and an
 * AND/OR relationship.
 * 
 * @author Lucas Satabin
 * 
 */
public class FilterCollection<E extends InternalSearchFilter> implements java.lang.Cloneable, Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private List<E> filters;

    private LogicalOperators logicalConnector;

    /**
     * Creates a new filter collection.
     * 
     * @param logicalConnector
     *            the logical operation, which filters are connected with.
     */
    public FilterCollection(final LogicalOperators logicalConnector) {
        this.logicalConnector = logicalConnector;
        this.filters = new ArrayList<E>();
    }

    /**
     * Adds a new filter to the collection. If the filter is already present, do
     * not add it.
     * 
     * @param filter
     *            the filter to add
     */
    public void addFilter(E filter) {
        if (!filters.contains(filter)) {
            filters.add(filter);
        }
    }

    /**
     * Returns the list of all the filters in this collection
     * 
     * @return list containing the filters
     */
    public List<E> getFilters() {
        return filters;
    }

    /**
     * Returns the logical connector between the filters.
     * 
     * @return the connector
     */
    public LogicalOperators getLogicalConnector() {
        return logicalConnector;
    }

    /**
     * Sets the logical connector for this filter collection
     * 
     * @param logicalConnector  the logical operation, which filters are connected with.
     */
    public void setConnector(final LogicalOperators logicalConnector) {
        this.logicalConnector = logicalConnector;
    }

    /**
     * @param filters
     */
    public void setFilters(List<E> filters) {
        this.filters = filters;
    }
    
    /**
     * Returns the number of filters in this collection.
     * 
     * @return the size of the collection.
     */
    public int size() {
        return filters.size();
    }

    public boolean isEmpty() {
    	return filters.isEmpty();
    }
    
    /*
     * (non-Javadoc)
     * 
     * @see java.lang.Object#clone()
     */
    @Override
    public FilterCollection<E> clone() {

        FilterCollection<E> result = new FilterCollection<E>(this.logicalConnector);

        for (E filter : this.filters) {
            result.addFilter((E) filter.clone());
        }

        return result;
    }

	@Override
	public String toString() {

    	StringBuilder buffer = new StringBuilder();

    	int size = this.filters.size();
        for (int i = 0; i < size; i++) {
        	buffer.append(filters.get(i));
        	if (i+1 < size) {
        		buffer.append(",");
        	}
        }

        return buffer.toString();
    }    
}
