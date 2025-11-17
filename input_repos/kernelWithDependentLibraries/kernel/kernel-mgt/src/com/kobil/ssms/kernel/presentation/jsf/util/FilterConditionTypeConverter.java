package com.kobil.ssms.kernel.presentation.jsf.util;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

import com.kobil.ssms.kernel.logic.filter.FilterConditionType;

/**
 * !!! this class is referenced in faces-config.xml
 * 
 * This converter allow to use
 * enum in JSF pages.
 * 
 * @author Lucas Satabin
 * 
 */
public class FilterConditionTypeConverter implements Converter {

    /*
     * (non-Javadoc)
     * 
     * @see
     * javax.faces.convert.Converter#getAsObject(javax.faces.context.FacesContext
     * , javax.faces.component.UIComponent, java.lang.String)
     */
    @Override
    public Object getAsObject(FacesContext context, UIComponent comp,
            String value) {
        return FilterConditionType.getFilterTypeFromName(value);

    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * javax.faces.convert.Converter#getAsString(javax.faces.context.FacesContext
     * , javax.faces.component.UIComponent, java.lang.Object)
     */
    @Override
    public String getAsString(FacesContext context, UIComponent comp,
            Object object) {
		if (object == null) {
			return null;
		}
        FilterConditionType type = (FilterConditionType) object;
        return type.getKey();
    }

}
