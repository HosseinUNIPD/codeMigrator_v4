package com.kobil.ssms.kernel.logic.logic.filter;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.exception.SearchFilterConversionException;
import com.kobil.ssms.kernel.logic.presentation.jsf.ViewConstants;

/**
 * Filter object that supports the conversion of user input.
 * 
 * @author Simon Kulessa
 *
 */
public class UsableSearchFilter extends InternalSearchFilter implements Serializable {

	private static final long serialVersionUID = -7535597966240204507L;

	private static Logger logger = LogManager.getLogger(UsableSearchFilter.class);

    private String value;
    private String label;

    private FilterItem item;

    private ViewConstants view;

    private Locale locale;

	/**
     * Creates a new empty filter.
     *
     * This constructor will be used, when the beans create Default SearchFilters without values.
     *
     * @param view				view identifier
     * @param locale			locale
     * @param id				the filter id
     *
     */
    public UsableSearchFilter(final ViewConstants view, final Locale locale, final int id) { 
    	
    	super(id); // new JDBCFilterColumnInfo(null,null,FilterType.STRING));
    	// initialize first first registered filter
		if (info == null) {
			info = FilterRegistry.getInstance().getFiltersForView(view).get(0);
		}
    	// for JSF bean
    	this.view = view;
    	this.locale = locale;

    	assert(locale != null);
    	assert(view != null); if (view==null) throw new IllegalArgumentException("view is null");
    }
    
    public UsableSearchFilter(
				final ViewConstants view, final int id, 
				final FilterConditionType condition, final FilterColumnInfo info, 
				final String value, final Object convertedValue) {

		super(id, condition, info, convertedValue);

		// for JSF bean
		this.view = view;
		this.value = value;
	}

    private UsableSearchFilter(
    			final ViewConstants view, final Locale locale, final int id, 
    			final FilterConditionType condition, final FilterColumnInfo info, 
    			final String value, final Object convertedValue) {

    	this(view, id, condition, info, value, convertedValue);

		assert(view != null); 
		if (view==null) throw new IllegalArgumentException("view is null");
    	
    	// for JSF bean
    	this.locale = locale;
    }

    public FilterItem getItem() {
		return item;
	}

	public void setItem(FilterItem item) {
		this.item = item;
		if (item == null) {
			setValue(null);
			setLabel(null);
		} else {
			setValue(item.getValue());
			setLabel(item.getLabel());
		}
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	/**
     * @return the value
     */
    public String getValue() {
        return this.value;
    }

    /**
     * @param value
     *            the value to set
     */
    public void setValue(final String value) {
    	this.value = value;        
    }
    
    public void reset() {
    	this.value = null;
    	this.convertedValue = null;
    	this.label = null;
    }

    public void setLocale(Locale locale) {
		this.locale = locale;
	}

    /*
     * (non-Javadoc)
     * 
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((this.info.getId() == null) ? 0 : this.info.getId().hashCode());
        result = prime * result + id;
        result = prime * result + ((condition == null) ? 0 : condition.hashCode());
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        
        return result;
    }

    /*
     * (non-Javadoc)
     * 
     * @see java.lang.Object#clone()
     */
    @Override
    public InternalSearchFilter clone() {

        return new UsableSearchFilter(
        		this.view, this.locale, this.id, 
        		this.condition, this.info, 
        		this.value, this.convertedValue);

    }
    
	/*
     * (non-Javadoc)
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }

        UsableSearchFilter other = (UsableSearchFilter) obj;
        if (id != other.id) {
            return false;
        }
        return true;
    }

    /**
     * Converts the string value into the adequate object type.
     * 
     * PRESENT, BOOLEAN:	boolean
     * NUMERIC:				long or int
     * DATE:				java.util.Date
     * STRING:				String
     *
     * Note:
     * This method should only be used during the verification of filter content.
     *
     * @throws SearchFilterConversionException		if the string value can not converted
     */
    public void convert() throws SearchFilterConversionException {

    	assert(this.info != null);
    	assert(this.value != null);

    	if (value == null) {
    		throw new SearchFilterConversionException("No value was set");
    	}
    	
    	try {
			switch (this.info.getFilterType()) {
	
				case FilterType.PRESENT:
		    	case FilterType.BOOLEAN:
		    			this.convertedValue = Boolean.parseBoolean(value);
		    		break;
	
		    	case FilterType.NUMERIC:
		    			this.convertedValue = Long.parseLong(value);
		    		break;
		    	case FilterType.HEXSTRING:
	    				this.convertedValue = Long.parseLong(value, 16);
	    			break;

		    	case FilterType.DATE:
		    	    	if (locale == null) {
		    	    		throw new SearchFilterConversionException("Locale is undefined");
		    	    	}
		    		
		    			DateFormat df = getDateFormatter(locale);
		    			this.convertedValue = df.parse(value);

		    			// Replace the input with the parsed date information
		    			this.value = df.format(this.convertedValue);
		    		break;
		    		
				case FilterType.DATE_TIME:
					if (locale == null) {
						throw new SearchFilterConversionException("Locale is undefined");
					}
	
					DateFormat dateFormat = getDateTimeFormatter(locale);
					this.convertedValue = dateFormat.parse(value);
	
					// Replace the input with the parsed date information
					this.value = dateFormat.format(this.convertedValue);
	
					break;
		
	    		default:
	    			this.convertedValue = value;
			}

    	} catch (RuntimeException t) {
    		throw new SearchFilterConversionException(
    				"Error while converting <Type: " + this.info.getFilterType() + ", Value: " + this.value + ">", t);
    	} catch (ParseException t) {
    		throw new SearchFilterConversionException(
    				"Error while converting <Type: " + this.info.getFilterType() + ", Value: " + this.value + ">", t);
		}
    }

    public boolean validate() {

    	assert(this.info != null);
    	assert(this.value != null);
    	assert(!this.value.isEmpty());

    	try {
			switch (this.info.getFilterType()) {
	
				case FilterType.PRESENT:
		    	case FilterType.BOOLEAN:
		    			Boolean.parseBoolean(value);
		    		break;
	
		    	case FilterType.NUMERIC:
		    			Long.parseLong(value);
		    		break;
	
		    	case FilterType.HEXSTRING:
	    				Long.parseLong(value, 16);
	    			break;
	    			
		    	case FilterType.UUID:
						UUID.fromString(value);
    				break;
		    		
		    	case FilterType.DATE:
		    	    	if (locale != null) {
			    			DateFormat df = getDateFormatter(locale);
			    			df.setLenient(false);
			    			
			    			Calendar c = (Calendar) GregorianCalendar.getInstance().clone();
			    			c.setTime(df.parse(value));

			    			if (c.get(Calendar.YEAR) < 1900 || c.get(Calendar.YEAR) > 9999) {
			    				return false;
			    			}
		    	    	}
		    		break;
		    		
				case FilterType.DATE_TIME:
					if (locale != null) {
						DateFormat df = getDateTimeFormatter(locale);
						df.setLenient(false);
	
						Calendar c = (Calendar) GregorianCalendar.getInstance().clone();
						c.setTime(df.parse(value));
	
						if (c.get(Calendar.YEAR) < 1900 || c.get(Calendar.YEAR) > 9999) {
							return false;
						}
					}
	
					break;

			}

			return true;
			
    	} catch (RuntimeException t) {
    		logger.warn(t.getMessage(),t);
    	} catch (ParseException e) {
    		logger.debug(e.getMessage(),e);
		}

		return false;
    }
    
    /**
     *
     * @return	the column information
     */
    public String getColumnInfoID() {
    	return info.getId();
    }

    public void setColumnInfoID(final String filterColumnInfoID) {
    	this.info = FilterRegistry.getInstance().getFiltersForID(view,filterColumnInfoID); 
		assert info != null : "info == null";
    }

    /**
     * Indicates whether the value is a boolean.
     * 
     * @return <code>true</code> if the value is a boolean, <code>false</code>
     *         otherwise.
     */
    public boolean isTypeBoolean() {
    	return this.info.getFilterType() == FilterType.BOOLEAN;
    }

    /**
     * Indicates whether the value is a date.
     * 
     * @return <code>true</code> if the value is a date, <code>false</code>
     *         otherwise.
     */
    public boolean isTypeDate() {
    	return this.info.getFilterType() == FilterType.DATE;
    }

	/**
	 * Indicates whether the value is a date time.
	 * 
	 * @return <code>true</code> if the value is a date time, 
	 * 		   <code>false</code> otherwise.
	 */
	public boolean isTypeDateTime() {
		return this.info.getFilterType() == FilterType.DATE_TIME;
	}
    
    /**
     * Indicates whether the value is an integer.
     * 
     * @return <code>true</code> if the value is a boolean, <code>false</code>
     *         otherwise.
     */
    public boolean isTypeInteger() {
    	return this.info.getFilterType() == FilterType.NUMERIC;
    }

    /**
     * If this FilterType is used, it will be determined whether the value is null or not null
     *
     * @return <code>true</code> if the value is a string, <code>false</code>
     *         otherwise.
     */
    public boolean isTypePresent() {
    	return this.info.getFilterType() == FilterType.PRESENT;
    }

    /**
     * Indicates whether the value is a string.
     * 
     * @return <code>true</code> if the value is a string, <code>false</code>
     *         otherwise.
     */
    public boolean isTypeString() {
    	return this.info.getFilterType() == FilterType.STRING;
    }
    
    /**
     * Indicates whether the value is a hex string.
     * 
     * @return <code>true</code> if the value is a hex string, <code>false</code>
     *         otherwise.
     */
    public boolean isTypeHexString() {
    	return this.info.getFilterType() == FilterType.HEXSTRING;
    }
    
	public String toString() {
		return "<Search Filter (" + this.id + ", " + this.condition + ", "
				+ this.value + ", View: " + this.view + ", FilterInfo: " 
				+ (info == null ? "null" : this.info.getId()) 
				+ ")>";
	}

    public static DateFormat getDateFormatter(Locale locale) {

    	if (locale.getLanguage().equals(Locale.GERMAN.getLanguage())) {
    		return new SimpleDateFormat("dd.MM.yyyy", locale);
    	}

    	return new SimpleDateFormat("M/d/yyyy", locale);
    }
    
	public static DateFormat getDateTimeFormatter(final Locale locale) {

		if (locale.getLanguage().equals(Locale.GERMAN.getLanguage())) {
			return new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", locale);
		}

		return new SimpleDateFormat("M/d/yyyy HH:mm:ss", locale);

	}
}
