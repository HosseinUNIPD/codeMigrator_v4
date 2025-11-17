/*
  *  Licensed to the Apache Software Foundation (ASF) under one
  *  or more contributor license agreements.  See the NOTICE file
  *  distributed with this work for additional information
  *  regarding copyright ownership.  The ASF licenses this file
  *  to you under the Apache License, Version 2.0 (the
  *  "License"); you may not use this file except in compliance
  *  with the License.  You may obtain a copy of the License at
  *
  *  http://www.apache.org/licenses/LICENSE-2.0
  *
  *  Unless required by applicable law or agreed to in writing,
  *  software distributed under the License is distributed on an
  *  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
  *  KIND, either express or implied.  See the License for the
  *  specific language governing permissions and limitations
  *  under the License.
  */
package de.flexsecure.myfaces.trinidad.taglib.tags;

import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.component.UIComponent;
import javax.faces.webapp.UIComponentELTag;

import de.flexsecure.myfaces.trinidad.taglib.contants.TagAttributes;

/**
  * MyFaces Trinidad MessageBox Tag
  *
  * Example:
  * <sk:severityMessageBox severity="info" color="blue" />
  * <sk:severityMessageBox severity="info" color="blue" escape="false" />
  *
  * @author Simon Kulessa
  */
public class SeverityMessageBox extends UIComponentELTag {

	/** Severity level of messages that should be displayed */
	private String severity;
	
	/** Text color of the component */
	private String color;

	/** If escaping is turned off, <br> tags contained in the message will be written into the html */
	private String escape;

	/**
	 * Returns the text color of the component.
	 *
	 * @return color		text color
	 */
	public String getColor() {
		return color;
	}

	/**
	 * Sets the text color of the component.
	 *
	 * @param color			text color
	 */
	public void setColor(final String color) {
		this.color = color;
	}

	/**
	 * Returns the severity level as string.
	 *
	 * @return		severity level
	 */
	public String getSeverity() {
		return this.severity;
	}

	/**
	 * Sets and validates the severity level.
	 *
	 * @param severity		severity level
	 */
	public void setSeverity(final String severity) {
		Severity result = getSeverityFromString(severity);
		if (result != null) {
			this.severity = severity;
		} else {
			throw new IllegalArgumentException("Unknown severity level : "
					+ severity);
		}
	}
	
	public static Severity getSeverityFromString(String s) {
		Severity result = null;
		if (s.equalsIgnoreCase("fatal")) {
			result = FacesMessage.SEVERITY_FATAL;
		} else if (s.equalsIgnoreCase("error")) {
			result = FacesMessage.SEVERITY_ERROR;
		} else if (s.equalsIgnoreCase("warn")) {
			result = FacesMessage.SEVERITY_WARN;
		} else if (s.equalsIgnoreCase("info")) {
			result = FacesMessage.SEVERITY_INFO;
		}
		return result;
	}

	/**
	 * Returns the tag of the component.
	 *
	 * Notice:
	 * This value must match the defined names in the taglib.tld and faces-config.xml.
	 *
	 * @return tag	component identifier
	 */
	public String getComponentType() {
		return "severityMessageBox";
	}

	public void setEscape(String escape) {
		this.escape = escape;
	}
	
	public String getEscape() {
		return escape;
	}

	public void setProperties(UIComponent component) {

		super.setProperties(component);
		component.getAttributes().put(TagAttributes.SEVERITY, this.severity);
		component.getAttributes().put(TagAttributes.COLOR, this.color);
		
		if (this.escape != null) {
			component.getAttributes().put(TagAttributes.ESCAPE, this.escape);
		}
	}

	/**
	 * Releases the objects -
	 * All attributes are set to null / default values.
	 */
	public void release() {
		super.release();
		this.severity = null;
		this.color = null;
		this.escape = null;
	}

	public String getRendererType() {
		// Object renders itself
		return null;
	}
	
	
}
