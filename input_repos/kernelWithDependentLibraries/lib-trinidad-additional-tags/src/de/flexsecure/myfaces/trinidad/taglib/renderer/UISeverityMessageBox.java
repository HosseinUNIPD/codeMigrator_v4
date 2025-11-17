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
package de.flexsecure.myfaces.trinidad.taglib.renderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.component.UIOutput;
import javax.faces.context.FacesContext;
import javax.faces.context.ResponseWriter;

import org.apache.myfaces.trinidad.render.XhtmlConstants;

import de.flexsecure.myfaces.trinidad.taglib.contants.TagAttributes;
import de.flexsecure.myfaces.trinidad.taglib.resources.TaglibMessages;
import de.flexsecure.myfaces.trinidad.taglib.tags.SeverityMessageBox;

/**
 * MyFaces Trinidad MessageBox Element which only display messages of the defined severity.
 *
 * Based on the Renderer for org.apache.myfaces.trinidad.Messages, 
 * family org.apache.myfaces.trinidad.Messages.
 *
 * Notice:
 * This class uses the css files of trinidad.
 *
 * @author Simon Kulessa
 * @see org.apache.myfaces.trinidad.Messages;
 */
public class UISeverityMessageBox extends UIOutput {

	/* This class should generate the following output:

    <table cellspacing="0" cellpadding="0" border="0" summary="" class="af_messages">
	    <tbody>
	        <tr>
	            <td class="af_messages_top-start">
	            </td>
	            <td class="af_messages_top">
	            </td>
	            <td class="af_messages_top-end">
	            </td>
	        </tr>
	        <tr>
	            <td class="af_messages_start">
	            </td>
	            <td>
	                <div class="af_messages_body">
	                    <div>
	                        <h1 class="af_messages_header" style="color: <COLOR>"> ... LOCALIZED TEXT ... </h1>
	                    </div>
	
						<ol class="af_messages_list af_messages_list-single" style="color: <COLOR>">
						
							LIST OF MESSAGES TO DISPLAY (OF <SEVERITY> LEVEL)
							<li> ... SINGLE MESSAGE ... </li>

						</ol>
	
	                </div>
	            </td>
	            <td class="af_messages_end">
	            </td>
	        </tr>
	        <tr>
	            <td class="af_messages_bottom-start">
	            </td>
	            <td class="af_messages_bottom">
	            </td>
	            <td class="af_messages_bottom-end">
	            </td>
	        </tr>
	    </tbody>
	</table>
	*/

	private static String KEY_LOCALISATION_SEVERITY_FATAL = "renderer.severitymessagebox.severity.level.fatal";
	private static String KEY_LOCALISATION_SEVERITY_ERROR = "renderer.severitymessagebox.severity.level.error";
	private static String KEY_LOCALISATION_SEVERITY_WARN = "renderer.severitymessagebox.severity.level.warning";
	private static String KEY_LOCALISATION_SEVERITY_INFO = "renderer.severitymessagebox.severity.level.info";

	public UISeverityMessageBox() {
		super();
	}
	
	private void addTableDataElement(final ResponseWriter writer, final String styleClass) throws IOException {

		writer.startElement(XhtmlConstants.TABLE_DATA_ELEMENT, this);
		writer.writeAttribute("class", styleClass, null);
		writer.endElement(XhtmlConstants.TABLE_DATA_ELEMENT);
	}

	private String localizeSeverity(final FacesContext context, final Severity severity) {

		Locale locale = context.getViewRoot().getLocale();

		if (locale == null) {
			throw new NullPointerException("No locale defined");
		}

		if (severity == FacesMessage.SEVERITY_FATAL) {
			return TaglibMessages.getMessage(KEY_LOCALISATION_SEVERITY_FATAL, locale, null);
		} else if (severity == FacesMessage.SEVERITY_ERROR) {
			return TaglibMessages.getMessage(KEY_LOCALISATION_SEVERITY_ERROR, locale, null);
		} else if (severity == FacesMessage.SEVERITY_WARN) {
			return TaglibMessages.getMessage(KEY_LOCALISATION_SEVERITY_WARN, locale, null);
		} else if (severity == FacesMessage.SEVERITY_INFO) {
			return TaglibMessages.getMessage(KEY_LOCALISATION_SEVERITY_INFO, locale, null);
		}

		throw new NullPointerException("Unknown severity defined : " + severity.toString());
	}
	
	private void createMessageElements(final FacesContext context, final ResponseWriter writer, 
			                           final List<FacesMessage> messages, 
			                           final Severity severity,
			                           final String color,
			                           final boolean escape)
				throws IOException {

		assert(context != null);
		assert(writer != null);
		assert(severity != null);

		writer.startElement(XhtmlConstants.TABLE_DATA_ELEMENT, this);
		writer.startElement(XhtmlConstants.DIV_ELEMENT, this);
		writer.writeAttribute("class", "af_messages_body", null);

		writer.startElement(XhtmlConstants.DIV_ELEMENT, this);

		writer.startElement(XhtmlConstants.HEADER_ELEMENTS.get(0), this);
		writer.writeAttribute("class", "af_messages_header", null);
		writer.writeAttribute("style", "color: " + color, null);
		writer.write(localizeSeverity(context, severity));
		writer.endElement(XhtmlConstants.HEADER_ELEMENTS.get(0));

		writer.startElement("ol", this);
		writer.writeAttribute("class", "af_messages_list af_messages_list-single", null);
		writer.writeAttribute("style", "color: " + color, null);

		String summary;
		
		for(FacesMessage msg : messages) {

			writer.startElement("li", null);

			summary = msg.getSummary();
//			if (!summary.startsWith("- ")) {
//				summary = "- " + summary;
//			}

			// If escaping is disabled, we add existing <br> tags into the html
			if (!escape) {
				String[] msgParts = summary.split("<br>");
	
				for (int i = 0; i < msgParts.length; i++) {
	
					if (i != 0) {
						writer.startElement("br", null);
						writer.endElement("br");
					}
	
					writer.writeText(msgParts[i], null);
				}
			} else {
				writer.writeText(summary, null);
			}

			writer.endElement("li");
		}
		
		writer.endElement("ol");

		writer.endElement(XhtmlConstants.DIV_ELEMENT);
		writer.endElement(XhtmlConstants.DIV_ELEMENT);
		writer.endElement(XhtmlConstants.TABLE_DATA_ELEMENT);
		
	}

	/**
	 * Gathers all messages which are assigned to components with messages.
	 *
	 * @param context		FacesContext
	 * @param severity		defined severity level
	 *
	 * @return				list of messages
	 */
	private List<FacesMessage> createMessageList(final FacesContext context, final Severity severity) {

		String id;
	    Iterator<String> idIter = context.getClientIdsWithMessages();
	    
	    FacesMessage msg;
	    Iterator<FacesMessage> msgIter;
	    
	    List<FacesMessage> messages = new ArrayList<FacesMessage>();;
	    
		while (idIter.hasNext()) {

			id = idIter.next();

			// Retrieve messages for the component
			msgIter = context.getMessages(id);
			while (msgIter.hasNext()) {

				msg = msgIter.next();

				// Add the message if the severity level matches the specified
				// level
				if (severity.equals(msg.getSeverity())) {
					messages.add(msg);
				}
			}
		}

		return messages;
	}
	
	/**
	 * Encodes the box arround the messages and calls the method to render the messages.
	 *
	 * @param context			FacesContext
	 * @param writer			ResponseWriter
	 * @param messages			list of messages to display
	 * @param severity			defined severity level
	 * @param color				defined text color
	 *
	 * @throws IOException		if an error occurs
	 */
	private void encodeMessageBox(
						final FacesContext context, final ResponseWriter writer, 
						final List<FacesMessage> messages,
						final Severity severity, 
						final String color,
						final boolean escape) 
				throws IOException {

		writer.startElement(XhtmlConstants.TABLE_ELEMENT, this);
		writer.writeAttribute("cellspacing", "0", null);
		writer.writeAttribute("cellpadding", "0", null);
		writer.writeAttribute("border", "0", null);
		writer.writeAttribute("summary", "", null);
		writer.writeAttribute("class", "af_messages", null);
		
		writer.startElement(XhtmlConstants.TABLE_BODY_ELEMENT, this);
		
		// TOP
		writer.startElement(XhtmlConstants.TABLE_ROW_ELEMENT, this);
		this.addTableDataElement(writer, "af_messages_top-start");
		this.addTableDataElement(writer, "af_messages_top");
		this.addTableDataElement(writer, "af_messages_top-end");
		writer.endElement(XhtmlConstants.TABLE_ROW_ELEMENT);
		
		// MESSAGES
		writer.startElement(XhtmlConstants.TABLE_ROW_ELEMENT, this);
		this.addTableDataElement(writer, "af_messages_messages-start");
		this.createMessageElements(context, writer, messages, severity, color, escape);
		this.addTableDataElement(writer, "af_messages_messages-end");
		writer.endElement(XhtmlConstants.TABLE_ROW_ELEMENT);
		
		// BOTTOM
		writer.startElement(XhtmlConstants.TABLE_ROW_ELEMENT, this);
		this.addTableDataElement(writer, "af_messages_bottom-start");
		this.addTableDataElement(writer, "af_messages_bottom");
		this.addTableDataElement(writer, "af_messages_bottom-end");
		writer.endElement(XhtmlConstants.TABLE_ROW_ELEMENT);
		
		writer.endElement(XhtmlConstants.TABLE_BODY_ELEMENT);
		writer.endElement(XhtmlConstants.TABLE_ELEMENT);
	}

	public void encodeBegin(final FacesContext context) throws IOException {

		Severity severity = 
			SeverityMessageBox.getSeverityFromString(
				(String) getAttributes().get(TagAttributes.SEVERITY));

		String color = (String) getAttributes().get(TagAttributes.COLOR);		
		String sEscape = (String) getAttributes().get(TagAttributes.ESCAPE);

		if (severity == null) {
			throw new NullPointerException("severity attribute is missing");
		}
		if (color == null) {
			throw new NullPointerException("color attribute is missing");
		}
		
		boolean escape = true;
		if (sEscape != null) {
			escape = Boolean.parseBoolean(sEscape);
		}

		// Retrieve all non global messages
		List<FacesMessage> messages = this.createMessageList(context, severity);

		// Don't render anything if there is no message
		if (messages.isEmpty()) {
			return;
		}

		encodeMessageBox(context, context.getResponseWriter(), messages, severity, color, escape);
	}

	public void encodeEnd(final FacesContext context) throws IOException {
		
		// No content allowed
		// TODO: if the tag defintion is incorrect, the content will be displayed after the element
		return;
	}
}
