package com.kobil.ssms.utilities.tests;

import java.io.FileInputStream;
import java.util.Properties;

import com.kobil.ssms.kernel.logic.util.PropertiesUtils;
import com.kobil.ssms.kernel.logic.util.StreamUtils;

import junit.framework.TestCase;

/**
 * 
 * This class tests the {@link PropertiesUtils} class.
 * 
 * @author Lucas Satabin
 * 
 */
public class PropertiesUtilsTest extends TestCase {

    private static final String PROPERTY_FILE = "testdata/utils/testExpand.properties";
    private static final String VARIABLES_FILE = "testdata/utils/testVariables.properties";

    private static final String INCLUDED_KEY_1 = "included.1";
    private static final String INCLUDED_KEY_2 = "included.2";
    private static final String INCLUDED_KEY_3 = "included.3";
    private static final String INCLUDED_VALUE_1 = "value";
    private static final String INCLUDED_VALUE_2 = "other ${included.3}";
    private static final String INCLUDED_VALUE_2_EXPANDED = "other values";
    private static final String INCLUDED_VALUE_3 = "values";

    private static final String INCLUDE_OK_KEY = "include.ok";
    private static final String INCLUDE_NOK_KEY = "include.nok";
    private static final String INCLUDE_OK_VALUE = "This ${included.1} includes some ${included.2}.";
    private static final String INCLUDE_NOK_VALUE = "This variable does not exist: ${included.nok}.";
    private static final String INCLUDE_OK_VALUE_EXPANDED = "This "
            + INCLUDED_VALUE_1 + " includes some " + INCLUDED_VALUE_2_EXPANDED
            + ".";

    private Properties props;

    private Properties variables;

    @Override
	protected void setUp() throws Exception {
		// load the libraries
		props = new Properties();
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(PROPERTY_FILE);
			props.load(fis);
		} finally {
			StreamUtils.close(fis);
		}
		variables = new Properties();
		try {
			fis = new FileInputStream(VARIABLES_FILE);
			variables.load(fis);
		} finally {
			StreamUtils.close(fis);
		}
	}

    public void testGetProperties() throws Exception {

        // load all the properties starting with "included"
        Properties subprops = PropertiesUtils.getPropertiesStartingWith(
                "included", props);

        assertEquals(3, subprops.size());
        assertEquals(INCLUDED_VALUE_1, subprops.get(INCLUDED_KEY_1));
        assertEquals(INCLUDED_VALUE_2, subprops.get(INCLUDED_KEY_2));
        assertEquals(INCLUDED_VALUE_3, subprops.get(INCLUDED_KEY_3));

    }

    public void testExpandProperties1() throws Exception {
        // not expanded
        assertEquals(5, props.size());
        assertEquals(INCLUDED_VALUE_1, props.get(INCLUDED_KEY_1));
        assertEquals(INCLUDED_VALUE_2, props.get(INCLUDED_KEY_2));
        assertEquals(INCLUDED_VALUE_3, props.get(INCLUDED_KEY_3));
        assertEquals(INCLUDE_OK_VALUE, props.get(INCLUDE_OK_KEY));
        assertEquals(INCLUDE_NOK_VALUE, props.get(INCLUDE_NOK_KEY));

        // expand the values
        props = PropertiesUtils.expandValues(props);

        // test the values after expanding them
        assertEquals(5, props.size());
        assertEquals(INCLUDED_VALUE_1, props.get(INCLUDED_KEY_1));
        assertEquals(INCLUDED_VALUE_2_EXPANDED, props.get(INCLUDED_KEY_2));
        assertEquals(INCLUDED_VALUE_3, props.get(INCLUDED_KEY_3));
        assertEquals(INCLUDE_OK_VALUE_EXPANDED, props.get(INCLUDE_OK_KEY));
        assertEquals(INCLUDE_NOK_VALUE, props.get(INCLUDE_NOK_KEY));        
    }
        
    public void testExpandProperties2() throws Exception {    
    	Properties props2org = new Properties();    	
        props2org.setProperty("keyValue", "expandedValue");
        Properties props2;
                
        props2org.setProperty("keyToExpand", "${keyValue}");
        props2 = PropertiesUtils.expandValues(props2org, null);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));            
    	
        //quoted expanded values ---       
        props2org.setProperty("keyToExpand", "${{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, null);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));          
        
        props2org.setProperty("keyToExpand", "${{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"[,]"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("[expandedValue]", props2.get("keyToExpand"));  
        
        props2org.setProperty("keyToExpand", "${{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"{,}"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("{expandedValue}", props2.get("keyToExpand"));
        
        props2org.setProperty("keyToExpand", "${{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"XX,}"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("XXexpandedValue}", props2.get("keyToExpand"));          
    }
        
    public void testExpandProperties3() throws Exception {   
        Properties props2org = new Properties();    	
        props2org.setProperty("keyValue", "expandedValue");
        props2org.setProperty("keyToExpand", "aa${{keyValue}}bb ${{keyValue}} cc");        
        Properties props2;    	
        

        props2 = (Properties) props2org.clone();
        props2 = PropertiesUtils.expandValues(props2);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aaexpandedValuebb expandedValue cc", props2.get("keyToExpand"));        

        props2 = (Properties) props2org.clone();
        props2 = PropertiesUtils.expandValues(props2, null);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aaexpandedValuebb expandedValue cc", props2.get("keyToExpand"));          
        
        props2 = (Properties) props2org.clone();
        props2 = PropertiesUtils.expandValues(props2, new String[]{"[,]"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aa[expandedValue]bb [expandedValue] cc", props2.get("keyToExpand"));
        
        props2 = (Properties) props2org.clone();
        props2 = PropertiesUtils.expandValues(props2, new String[]{"{,}"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aa{expandedValue}bb {expandedValue} cc", props2.get("keyToExpand"));           
    }
    
    
    public void testExpandProperties4() throws Exception {    
    	Properties props2org = new Properties();    	
        props2org.setProperty("keyValue", "expandedValue");
        Properties props2;        
    	
        //quoted expanded values ---
        props2org.setProperty("keyToExpand", "${{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, null);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));            
        
        props2org.setProperty("keyToExpand", "${0{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, null);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));          
        
        props2org.setProperty("keyToExpand", "${1{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, null);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));    
        
        
        props2org.setProperty("keyToExpand", "${keyValue}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"0,0", "1,1"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));         
        
        props2org.setProperty("keyToExpand", "${{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"0,0", "1,1"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("0expandedValue0", props2.get("keyToExpand"));            
        
        props2org.setProperty("keyToExpand", "${0{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"0,0", "1,1"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("0expandedValue0", props2.get("keyToExpand"));          
        
        props2org.setProperty("keyToExpand", "${0{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"00,0", "1,1"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("00expandedValue0", props2.get("keyToExpand"));        
        
        props2org.setProperty("keyToExpand", "${1{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"0,0", "1,1"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("1expandedValue1", props2.get("keyToExpand"));
        
        props2org.setProperty("keyToExpand", "${2{keyValue}}");
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"0,0", "1,1"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("expandedValue", props2.get("keyToExpand"));    
        
        props2org.setProperty("keyToExpand", "aa${1{keyValue}}bb ${0{keyValue}} cc");   
        props2 = PropertiesUtils.expandValues(props2org, new String[]{"[A,]","[B,]"});        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aa[BexpandedValue]bb [AexpandedValue] cc", props2.get("keyToExpand"));        
    }    
    
    public void testExpandPropertiesWithError() throws Exception {    
    	Properties props2org = new Properties();
    	props2org.setProperty("keyToExpand", "${{keyValue}}");    	
    	props2org.put("keyValue", 0);   
    	try {
    		PropertiesUtils.expandValues(props2org, null);
    		fail("No RuntimeException");
    	} catch (RuntimeException e) {
    		assertEquals("No value for key 'keyValue'", e.getMessage());
    	}
    }
    
    public void testExpandPropertiesWithSystemProperties() throws Exception {      	
        Properties props2org = new Properties();    	
        props2org.setProperty("keyValue", "expandedValue");
        props2org.setProperty("keyToExpand", "aa${keyValue}bb ${JAVA_PROP0} cc ${JAVA_PROP1} dd");        
        Properties props2;    
        
        props2 = PropertiesUtils.expandValues(props2org);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aaexpandedValuebb ${JAVA_PROP0} cc ${JAVA_PROP1} dd", props2.get("keyToExpand"));            
        
        System.setProperty("JAVA_PROP0", "value0");
        props2 = PropertiesUtils.expandValues(props2org);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aaexpandedValuebb value0 cc ${JAVA_PROP1} dd", props2.get("keyToExpand"));      
        
        System.setProperty("JAVA_PROP1", "value1");
        props2 = PropertiesUtils.expandValues(props2org);        
        assertEquals(2, props2.size());
        assertEquals("expandedValue", props2.get("keyValue"));
        assertEquals("aaexpandedValuebb value0 cc value1 dd", props2.get("keyToExpand"));          
    }
}
