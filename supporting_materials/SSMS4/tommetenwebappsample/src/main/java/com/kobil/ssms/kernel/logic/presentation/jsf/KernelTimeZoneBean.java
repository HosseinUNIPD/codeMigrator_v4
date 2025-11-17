package com.kobil.ssms.kernel.logic.presentation.jsf;

import java.io.Serializable;
import java.text.DateFormat;
import java.util.Date;
import java.util.TimeZone;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.kobil.ssms.kernel.logic.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;

/**
 * 
 * @author tdesai
 * @author Simon Kulessa
 */
@Named("kernelTimeZoneBean")
@ApplicationScoped
public class KernelTimeZoneBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private TimeZone serverTimeZone;

	private TimeZone serverTimeZoneInPosixStyle;

	private int DEFAULT_TIMESTYLE = DateFormat.MEDIUM;
	private int DEFAULT_DATESTYLE = DateFormat.MEDIUM;

	private String DEFAULT_TIMESTYLE_STRING = "medium";
	private String DEFAULT_DATESTYLE_STRING = "medium";


	@Inject
	LocaleBean locale;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@PostConstruct
	public void init(){
		updateTimeZone();		
	}
	
	
	public void listenKernelSettings(@Observes KernelSettings kernelSettings) {
		updateTimeZone();
	}
	
	void updateTimeZone () {
		String serverTimeZoneID = kernelSettings.getServerTimeZone();

		if(serverTimeZoneID != null && !serverTimeZoneID.isEmpty()){
			this.serverTimeZoneInPosixStyle = TimeZone.getTimeZone(serverTimeZoneID);
		} else {
			this.serverTimeZoneInPosixStyle = TimeZone.getDefault();			
		}
		this.serverTimeZone = TimeZone.getDefault();
	}
	

	public String getDateStyle() {
		return DEFAULT_DATESTYLE_STRING;
	}

	public String getTimeStyle() {
		return DEFAULT_TIMESTYLE_STRING;
	}

	public TimeZone getServerTimeZone() {
		return serverTimeZone;
	}

	public TimeZone getServerTimeZoneInPosixStyle() {
		return serverTimeZoneInPosixStyle;
	}

	public String formatTime(Date date) {
		if(date == null) {
			return null;
		}

		DateFormat df = DateFormat.getTimeInstance(DEFAULT_TIMESTYLE, locale.getLocale());
		df.setTimeZone(serverTimeZoneInPosixStyle);
		return df.format(date);
	}

	public String formatDate(Date date) {
		if(date == null) {
			return null;
		}

		DateFormat df = DateFormat.getDateInstance(DEFAULT_DATESTYLE, locale.getLocale());
		df.setTimeZone(serverTimeZoneInPosixStyle);
		return df.format(date);
	}

	public String formatDateTime(Date date) {
		if(date == null) {
			return null;
		}
		
		DateFormat df = DateFormat.getDateTimeInstance(DEFAULT_DATESTYLE, DEFAULT_TIMESTYLE, locale.getLocale());
		df.setTimeZone(serverTimeZoneInPosixStyle);
		return df.format(date);
	}
}
