package com.kobil.ssms.kernel.logic.locale;

import java.io.Serializable;
import java.util.Locale;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean;

/**
 * 
 * This bean allow to manage the locale.
 * 
 * @author Lucas Satabin
 */
@Named("localeBean")
@SessionScoped
public class LocaleBean implements Serializable {

	private static final long serialVersionUID = 1L;

    private Locale locale = null;

    public String changeDe() { // NO_UCD
        return changeLocale(Locale.GERMAN);
    }

    public String changeFr() {// NO_UCD
        return changeLocale(Locale.FRENCH);
    }

    public String changeTr() {// NO_UCD
        return changeLocale(new Locale("tr"));
    }

    public String changeEn() {// NO_UCD
        return changeLocale(Locale.ENGLISH);
    }

    private String changeLocale(Locale locale) {
        setLocale(locale);
        return AbstractNavigationBean.LINK_RELOAD;
    }
    
    public Locale getStartupLocale() {
    	return locale;
    }

    /**
     * @return the locale
     */
    public Locale getLocale() {
    	if (locale == null) {
    		return Locale.ENGLISH;
    	}
        return locale;
    }

    /**
     * @param locale
     *            the locale to set
     */
    public void setLocale(Locale locale) {
        this.locale = locale;
    }
}
