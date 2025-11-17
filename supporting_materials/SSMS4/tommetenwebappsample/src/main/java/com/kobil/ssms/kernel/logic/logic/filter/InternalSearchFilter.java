package com.kobil.ssms.kernel.logic.logic.filter;

import java.io.Serializable;


/**
 * This class implements a filter for searching elements.
 * 
 * @author Lucas Satabin
 * @author Simon Kulessa
 * 
 */
public class InternalSearchFilter implements Cloneable, Serializable {

	private static final long serialVersionUID = -1244774432096314803L;

	protected int id;

    protected FilterColumnInfo info;

    protected FilterConditionType condition;

    protected Object convertedValue;

    /**
     * Internal Constructor
     * Used for the cloning of filters.
     *
     * @param id				unique filter id		
     * @param condition			condition	
     * @param info				filter information
     * @param convertedValue	converted value (real class type)
     */
    public InternalSearchFilter(final int id, final FilterConditionType condition, final FilterColumnInfo info, 
    		 			   final Object convertedValue) {

    	this.id = id;
    	
        this.condition = condition;
        this.convertedValue = convertedValue;
        this.info = info;
    }

    protected InternalSearchFilter(final int id) { // ,final FilterColumnInfo info
    	
    	this.id = id;

        condition = FilterConditionType.EQUALS;
    }

    /**
     * @return the type
     */
    public FilterConditionType getCondition() {
        return this.condition;
    }

    /**
     * Returns the converted value.
     * 
     * Note:
     * This method should only be used during the assembling of the filter query.
     * 
     * @return		object
     */
    public Object getConvertedValue() {
		return this.convertedValue;
	}

    /**
     * @return the dataType
     */
    public int getFilterType() {
    	return this.info.getFilterType();
    }

    /**
     * @return the id
     */
    public int getId() {
        return this.id;
    }
    
	public FilterColumnInfo getFilterColumnInfo() {
		return info;
	}
    
    /**
     * @param type
     *            the type to set
     */
    public void setCondition(FilterConditionType type) {
        this.condition = type;
    }

    /*
     * (non-Javadoc)
     * 
     * @see java.lang.Object#clone()
     */
    @Override
    public InternalSearchFilter clone() {

        return new InternalSearchFilter(
        		this.id,
        		this.condition,
        		this.info, 
        		this.convertedValue);

    }

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		InternalSearchFilter other = (InternalSearchFilter) obj;
		if (id != other.id)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "InternalSearchFilter [id=" + id + ", info=" + info
				+ ", condition=" + condition + ", convertedValue="
				+ convertedValue + "]";
	}
	
}
