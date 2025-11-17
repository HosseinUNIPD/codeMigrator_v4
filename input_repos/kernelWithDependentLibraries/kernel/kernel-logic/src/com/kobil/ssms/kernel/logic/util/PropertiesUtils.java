package com.kobil.ssms.kernel.logic.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParsePosition;
import java.util.Enumeration;
import java.util.Properties;
import java.util.StringTokenizer;

/**
 * 
 * This class provides some utilities for the properties such as the replacement
 * of variables in the properties values.
 * 
 * @author Lucas Satabin
 * 
 */
public class PropertiesUtils {

    /**
     * Expands the values in the properties by replacing the encountered
     * variables. If the variable is unknown the value is not replaced.
     * 
     * @param toExpand
     *            the properties
     * @return the new {@link Properties}
     */
    public static Properties expandValues(Properties toExpand) { 
		assert toExpand != null : "toExpand==null";
    	return expandValues(toExpand, null);    	 
    }
    
    
    public static Properties expandValues(Properties toExpandOrg, String[] expandedQuoteChars) {
		assert toExpandOrg != null : "toExpandOrg==null";
    	Properties toExpand = (Properties) toExpandOrg.clone();

        // iterate over all the properties and expand if needed
        Enumeration<?> keys = toExpand.propertyNames();
        String key;
        while (keys.hasMoreElements()) {
            key = (String) keys.nextElement();
            String value = parseProperties(toExpand, toExpand.getProperty(key), expandedQuoteChars);
            if (value == null) {
            	throw new RuntimeException("No value for key '"+key+"'");
            }           
            toExpand.setProperty(key, value);
        }

        return toExpand;
    }

    /*
     * Expand the given property with the properties in the object.
     */
    private static String parseProperties(Properties prop, String value, String[] expandedQuoteChars) {
        if (value == null || value.isEmpty() || value.indexOf('$') == -1) {
            // if empty or if no property is referenced in the value, simply
            // return the value "as it"
            return value;
        }
        // start at the beginning of the first variable
        ParsePosition pos = new ParsePosition(0);
        // get the next referenced property in the value (the next variable)
        String o = parseNextProperty(prop, value, expandedQuoteChars, pos);
        if (o != null && pos.getIndex() == value.length()) {
            return o;
        }
        StringBuffer sb = new StringBuffer(value.length() * 2);
        if (o == null) {
            sb.append(value.charAt(pos.getIndex()));
            pos.setIndex(pos.getIndex() + 1);
        } else {
            sb.append(o);
        }
        while (pos.getIndex() < value.length()) {
            o = parseNextProperty(prop, value, expandedQuoteChars, pos);
            if (o == null) {
                sb.append(value.charAt(pos.getIndex()));
                pos.setIndex(pos.getIndex() + 1);
            } else {
                sb.append(o);
            }
        }
        return sb.toString();
    }

    /*
     * Returns the value of the given property, or the variable name if the
     * property is not known.
     */
    private static String parseNextProperty(Properties prop, String value, String[] expandedQuoteChars,
            ParsePosition pos) {
        // get the property name (with optional brackets)
        String propertyNameWithBrackets = parsePropertyName(value, pos);      
        if (propertyNameWithBrackets != null) {
        	String propertyName;
        	//supporting ${{..}}, ${<digit>{..}}
        	int quoteIndex;
        	if (propertyNameWithBrackets.startsWith("{") && propertyNameWithBrackets.endsWith("}")) { //${{..}}
        		quoteIndex = 0;
        		propertyName = propertyNameWithBrackets.substring(1, propertyNameWithBrackets.length()-1);     		
        	} else if (Character.isDigit(propertyNameWithBrackets.charAt(0)) && propertyNameWithBrackets.charAt(1) == '{' && propertyNameWithBrackets.endsWith("}")) { //${<digit>{..}  
        		quoteIndex = Integer.parseInt(propertyNameWithBrackets.substring(0,1));
        		propertyName = propertyNameWithBrackets.substring(2, propertyNameWithBrackets.length()-1);           		 
        	} else { //${..} no second brackets
        		quoteIndex = -1;
        		propertyName = propertyNameWithBrackets;
        	}
        	
            // get the corresponding value
            String result = prop.getProperty(propertyName);
            if (result == null) {
                // if the property does not exist check if there is a System property ..
				if (System.getProperty(propertyName) != null) {
					result = System.getProperty(propertyName);
				} else if (System.getenv(propertyName) != null) {
					result = System.getenv(propertyName);
				} else { // .. otherwise return the value from the start
							// position until the new calculated position
					result = "${" + propertyNameWithBrackets + "}";
				}
            } else if (quoteIndex!=-1) { //${{..}}, ${<digit>{..}}
				String expandedQuoteCharBegin = "";
				String expandedQuoteCharEnd = "";
            	if (expandedQuoteChars!=null && expandedQuoteChars.length>quoteIndex) {
            		StringTokenizer st = new StringTokenizer(expandedQuoteChars[quoteIndex], ",");
            		expandedQuoteCharBegin = st.nextToken();
            		expandedQuoteCharEnd = st.nextToken();
            	}
            			    		
            	result = expandedQuoteCharBegin + result + expandedQuoteCharEnd;
            }

            return result;
        }
        return null;
    }

    /*
     * Return the property name corresponding to this variable. That is to say
     * if the variable is ${property.name}, the result will be "property.name"
     */
    private static String parsePropertyName(String value, ParsePosition pos) {
        if ('$' == value.charAt(pos.getIndex())
                && '{' == value.charAt(pos.getIndex() + 1)) {
            pos.setIndex(pos.getIndex() + 2);
            StringBuffer sb = new StringBuffer(value.length() * 2);
            while (value.charAt(pos.getIndex()) != '}') {
                sb.append(value.charAt(pos.getIndex()));
                pos.setIndex(pos.getIndex() + 1);
            }            
            pos.setIndex(pos.getIndex() + 1);   
                  
            //supporting ${{..}}, ${<digit>{..}}
            if (value.length()>=pos.getIndex()+1 && value.charAt(pos.getIndex()) == '}') {
                sb.append(value.charAt(pos.getIndex()));
                pos.setIndex(pos.getIndex() + 1);            	
            }        

            return sb.toString();
        }
        return null;
    }

    /**
     * Returns all the properties whose key starts with the given prefix.
     * 
     * @param prefix
     *            the prefix
     * @param props
     *            the initial properties
     * @return all the properties for this prefix.
     */
    public static Properties getPropertiesStartingWith(String prefix,
            Properties props) {

        Properties result = new Properties();

        // get the properties for the prefix
        Enumeration<?> names = props.propertyNames();
        String name;
        while (names.hasMoreElements()) {
            name = (String) names.nextElement();
            if (name.startsWith(prefix)) {
                // this property is for prefix
                result.setProperty(name, props.getProperty(name));
            }
        }

        return result;

    }

    /**
     * Creates a new Properties from property files in classpath and closes the InputStream. The property
     * files should not conflict.
     * 
     * @param propFileURIs
     * @return
     * @throws IOException
     */
    public static Properties loadProp(InputStream stream) throws IOException {
        Properties result = new Properties();
        try {
        	result.load(stream);
        } finally {
        	StreamUtils.close(stream);
        }
        return result;
    }    
    
    
    public static Properties loadProp(InputStream[] streams) throws IOException {
        Properties result = new Properties();
        for (InputStream stream : streams) {
        	try {
        		result.load(stream);
        	} finally {
        		StreamUtils.close(stream);
        	}
        }
        return result;
    }
    
    public static Properties loadProp(File file) throws IOException {
    	InputStream is = null;
    	try {
    		is = new FileInputStream(file);
    		Properties result = new Properties();
    		result.load(is);
    		return expandValues(result);
    	} finally {
    		StreamUtils.close(is);
    	}
    }
        
    public static void saveProp(File filename, Properties prop) throws IOException {    	
    	OutputStream os = null;
    	try {
    		os = new FileOutputStream(filename);
    		prop.store(os, "");
    	} finally {
    		StreamUtils.close(os);
    	}
    }    

}
