package com.kobil.ssms.kernel.logic.logic.http;

/**
 *  {{{ The Protomatter Software License, Version 1.0
 *  derived from The Apache Software License, Version 1.1
 *
 *  Copyright (c) 1998-2002 Nate Sammons.  All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions
 *  are met:
 *
 *  1. Redistributions of source code must retain the above copyright
 *     notice, this list of conditions and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright
 *     notice, this list of conditions and the following disclaimer in
 *     the documentation and/or other materials provided with the
 *     distribution.
 *
 *  3. The end-user documentation included with the redistribution,
 *     if any, must include the following acknowledgment:
 *        "This product includes software developed for the
 *         Protomatter Software Project
 *         (http://protomatter.sourceforge.net/)."
 *     Alternately, this acknowledgment may appear in the software itself,
 *     if and wherever such third-party acknowledgments normally appear.
 *
 *  4. The names "Protomatter" and "Protomatter Software Project" must
 *     not be used to endorse or promote products derived from this
 *     software without prior written permission. For written
 *     permission, please contact support@protomatter.com.
 *
 *  5. Products derived from this software may not be called "Protomatter",
 *     nor may "Protomatter" appear in their name, without prior written
 *     permission of the Protomatter Software Project
 *     (support@protomatter.com).
 *
 *  THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED
 *  WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 *  OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 *  DISCLAIMED.  IN NO EVENT SHALL THE PROTOMATTER SOFTWARE PROJECT OR
 *  ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 *  SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 *  LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF
 *  USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 *  ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 *  OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT
 *  OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 *  SUCH DAMAGE.   }}}
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;

/**
 * A MIME encoded message. This is basically a collection of MIMEAttachment
 * objects. This class takes care of the ASCII encoding of the message as a
 * whole, including the segment boundary, etc... It does <b><i>NOT</i></b>
 * take care of any headers other than the Content-Type, which it always
 * identifies as "MULTIPART/MIXED". This class can also be used to parse "file
 * upload" information out of HTML forms.
 * 
 * @see MIMEAttachment
 */
//NotThreadSafe
public class MIMEMessage implements Serializable {
	private static final long serialVersionUID = -1551733868350197139L;
    
	private List<MIMEAttachment> attachments;

	private String boundary;

	private static final String CRLF = "\r\n";

	/**
	 * Initialize the MIMEMessage.
	 */
	public MIMEMessage() {
		attachments = new ArrayList<MIMEAttachment>();
		boundary = "--------------74329329-84328432-279-4382"; // some
																// gibberish
	}

	/**
	 * Get the Content-Type of this message, also includes the boundary.
	 */
	public String getContentType() {
		return "MULTIPART/MIXED; BOUNDARY=\"" + boundary + "\"";
	}

	/**
	 * Add an attachment to this message
	 */
	public void addAttachment(MIMEAttachment a) {
		attachments.add(a);
	}

	/**
	 * Remove an attachment to this message
	 */
	public void removeAttachment(MIMEAttachment a) {
		attachments.remove(a);
	}

	/**
	 * Get an enumeration of the attachments to this message.
	 */
	public Iterator<MIMEAttachment> getAttachments() {
		return attachments.iterator();
	}

	/**
	 * Get the boundary between parts of the message.
	 */
	public String getBoundary() {
		return boundary;
	}

	/**
	 * Set the boundary between parts of the message.
	 */
	public void setBoundary(String boundary) {
		this.boundary = boundary;
	}

	/**
	 * Return the encoded message (including all attachments)
	 */
	public String toString() {
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		write(pw);
		pw.flush();
		return sw.toString();
	}

	/**
	 * Write this message to the given output stream.
	 */
	public void write(PrintWriter w) {
		Iterator<MIMEAttachment> e = getAttachments();
		while (e.hasNext()) {
			MIMEAttachment a = (MIMEAttachment) e.next();
			w.print("--");
			w.print(boundary);
			w.print(CRLF);
			a.write(w);
			w.print(CRLF);
		}
		w.print("--");
		w.print(boundary);
		w.print("--");
		w.print(CRLF);
	}

	/**
	 * Return a MIMEMessage built from the InputStream that points to a MIME
	 * message. Reads the stream fully before parsing, so watch out.
	 */
	public static MIMEMessage parse(InputStream s) throws MIMEException {
		byte[] data = null;
		try {
			data = readInputStreamFully(s);
		} catch (IOException e) {
			throw new MIMEException(MessageFormat.format(
					"{0} thrown in read of InputStream.", new Object[] { e
							.toString() }), e);
		}
		return parse(data);
	}

	/**
	 * Return a MIMEMessage built from the data.
	 */
	public static MIMEMessage parse(byte data[]) throws MIMEException {
		try {
			MIMEMessage message = new MIMEMessage();

			// set up a vector for passing a second argument back out of
			// methods.
			// v holds the new current index after calls to readLine() and
			// readBody()
			int index = 0;
			int endIndex = data.length - 1;

			// MSIE 4.0Bsomething puts in extra whitespace at the front of
			// the file, which does not conform to the specification!
			// In the immortal words of Charlton Heston "Damn You! Damn You!"
			// also clip whitespace at the end of the message.
			try {
				while (Character.isWhitespace((char) data[index]))
					++index;
				while (Character.isWhitespace((char) data[endIndex]))
					--endIndex;
				endIndex++;
			} catch (Exception x) {
				throw new MIMEException(
						"Message consists entirely of whitespace.");
			}

			// this vector contains the begin and end indexes of the data. I
			// didn't
			// truncate the data, since it's a waste of time and memory.
			List<Integer> v = new ArrayList<Integer>(2);
			v.add(Integer.valueOf(index));
			v.add(Integer.valueOf(endIndex));

			// first line is the separator
			String sep = null;
			try {
				sep = readLine(data, v);
			} catch (Exception x) {
				throw new MIMEException(MessageFormat.format(
						"{0} thrown while reading attachment separator.",
						new Object[] { x.toString() }));
			}
			if (sep == null) {
				throw new MIMEException("Content separator not found!");
			}

			try {
				while (index < endIndex) {
					// read headers
					String line = "x";
					Map<String, String> headers = new HashMap<String, String>();
					line = readLine(data, v);
					while (!line.equals("")) // headers are separated from
												// body by a blank line
					{
						// header looks like "name: value"
						int cIndex = line.indexOf(":");
						if (cIndex != -1) // dodge MSIE lameness.
						{
							headers.put(line.substring(0, cIndex), line
									.substring(cIndex + 2));
						}
						line = readLine(data, v);
					}

					// read content
					StringBuilder info = new StringBuilder(); // either "ascii" or
															// "binary"
					byte[] content = readBody(sep, data, info, v);

					// add the attachment to the list.
					if (content != null) {
						MIMEAttachment a = new MIMEAttachment();
						// a.setBinary(info.toString().equals("binary"));
						a.setHeaders(headers); // set headers in the
												// attachment.
						String encoding = a
								.getHeader("Content-Transfer-Encoding");
						if (encoding != null
								&& encoding.equalsIgnoreCase("BASE64")) {
							byte[] c = Base64.decode(removeWhitespace(content));
							a.setContent(c);
							a.setBinary(isBinaryContent(c));
						} else {
							a.setContent(content);
							a.setBinary(isBinaryContent(content));
						}
						message.addAttachment(a); // now add the attachment.
					} else {
						return message;
					}
					index = getIndex(v);
				}
			} catch (Exception x) {
				 // done reading... not a problem.
			}
			return message;
		} catch (Exception x) {
			throw new MIMEException(MessageFormat.format(
					"{0} thrown in message parse.",
					new Object[] { x.toString() }));
		}
	}

	// these should get inlined when -O is used to compile
	private static final int getIndex(List<Integer> v) {
		return v.get(0).intValue();
	}

	private static final int getEndIndex(List<Integer> v) {
		return v.get(1).intValue();
	}

	private static final void setIndex(List<Integer> v, int i) {
		v.set(0, Integer.valueOf(i));
	}

	// reads a line of text. The end can be any of:
	// CR, LF, CRLF Sets index in v to be the first char
	// *AFTER* the end of the line marker. Text returned does
	// *NOT* include the end of line marker.
	private static final String readLine(byte[] data, List<Integer> v) {
		String result;
		
		int index = getIndex(v);
		int endIndex = getEndIndex(v);
		if (index == endIndex) {
			return "";
		}
		int c;
		ByteArrayOutputStream b = null;
		try {
			b = new ByteArrayOutputStream();
			while (index < endIndex) {
				c = data[index];
				if (isLF(c)) // "\n"
				{
					index++;
					setIndex(v, index);
					return new String(b.toByteArray());
				}
				if (isCR(c)) // "\r"
				{
					index++;
					if (isLF(data[index])) {
						++index;
					}
					setIndex(v, index);
					return new String(b.toByteArray());
				}
				b.write(c);
				index++;
			}
			setIndex(v, index);
			result = new String(b.toByteArray());
		} finally {
			StreamUtils.close(b);
		}
		
		return result;
	}

	/**
	 * Scan the content and decide if it's binary or ASCII data.
	 */
	public static boolean isBinaryContent(byte[] data) {
		return isBinaryContent(data, 0, data.length);
	}

	/**
	 * Scan the content and decide if it's binary or ASCII data.
	 */
	public static boolean isBinaryContent(byte[] data, int start, int len) {
		byte[] d = data;
		for (int i = start; i < len; i++) {
			if ((d[i]) < 0) {
				return true;
			}
		}
		return false;
	}

	//
	// read until, and including, the separator. Sets index in v to be the first
	// char after any CRLF action after the separator.
	//
	// reads:
	// binary data<CRLF>
	// SEPARATOR<CRLF>
	//
	// or
	//
	// binary data<CRLF>
	// SEPARATOR--<CRLF>
	//
	private static final byte[] readBody(String sep, byte data[],
			StringBuilder info, List<Integer> v) {
		byte[] result;
		
		int index = getIndex(v);
		int endIndex = getEndIndex(v);
		int sepLen = sep.length();
		ByteArrayOutputStream buffer = null;
		
		try {
			buffer = new ByteArrayOutputStream();

			// assume ascii
			boolean isBinary = false;
			info.insert(0, "ascii");
			info.setLength(5);

			while (index < endIndex) {
				// check to see if we're reading binary or ascii
				if (data[index] < 0 && !isBinary) // binary (only do this once)
				{
					info.insert(0, "binary");
					info.setLength(6);
					isBinary = true;
				}

				// if we get a CRLF, check some stuff.
				if (isCR(data[index]) && isLF(data[index + 1])
						|| isLF(data[index])
						&& !isCRLF(data[index + 1])) {
					int skip = 0;
					if (isLF(data[index + 1])) {
						skip = 2;
					} else {
						skip = 1;
					}

					// look ahead and see if the separator is coming up
					//
					// index
					// vv <- sep ->
					// [CR][LF][?][?][?][END] // MSIE end (incorrect)
					// [CR][LF][?][?][?][-][-][END] // MSIE end (incorrect)
					// [CR][LF][?][?][?][-][-][CR][LF][END] // netscape end
					// (correct)
					// [CR][LF][?][?][?][CR][LF] // middle (both)
					//
					// Remember that trailing whitespace was remove above.
					//

					// sepTry is a string we think might be the separator.
					String sepTry = new String(data, index + skip, sepLen);

					// if the attempt at a separator is indeed the separator...
					if (sepTry.equals(sep)) {
						// separator is the end of the data, or
						// separator is followed by "--" and then the end.
						if (((index + skip + sepLen) == endIndex)
								|| ((index + skip + sepLen + 2) == endIndex)) {
							setIndex(v, endIndex);
							return buffer.toByteArray();
						}

						// check if this is not the end of the entire message,
						// but is the end of the current attachment's body
						// (separator is followed by CRLF)
						if (isCR(data[skip + index + sepLen])
								&& isLF(data[skip + index + sepLen + 1])
								|| isLF(data[skip + index + sepLen])
								&& !isCRLF(data[skip + index + sepLen + 1])) {
							// position index after the CRLF action
							if (isLF(data[index + sepLen + 1])) {
								setIndex(v, index + sepLen + 2);
							} else {
								setIndex(v, index + sepLen + 1);
							}
							return buffer.toByteArray();
						}
						sepTry = null;
						buffer.write(data, index, skip);
						index += skip;
					}

					// separator didn't match... we can fast-forward a bit.
					// all we do here is write the CRLF to the buffer.
					else {
						buffer.write(data, index, skip);
						index += skip;
					}
				} else {
					buffer.write(data[index++]);
				}
			}

			// hit the end -- return null -- should not get here.
			setIndex(v, index);
			result = buffer.toByteArray();		
		} finally {
			StreamUtils.close(buffer);
		}
		
		return result;
	}

	//
	// read a stream fully and return it's contents as an
	// array of bytes.
	//

	private static byte[] readInputStreamFully(InputStream is)
			throws IOException {
		byte[] result;
		
		ByteArrayOutputStream b = null;
		try {
			b = new ByteArrayOutputStream();

			// InputStream -> ByteArrayOutputStream
			int in = 0;
			while ((in = is.read()) != -1) {
				b.write(in);
			}
				
			result = b.toByteArray();
		} finally {
			StreamUtils.close(b);
		}
		
		return result;
	}

	// is the given character a CR?
	private static final boolean isCR(int i) {
		return (i == 13);
	}

	// is the given character a LF?
	private static final boolean isLF(int i) {
		return (i == 10);
	}

	// is the given character a CR or an LF?
	private static final boolean isCRLF(int i) {
		return ((i == 10) || (i == 13));
	}

	private static final byte[] removeWhitespace(byte[] data) {
		byte[] result;
		
		byte[] d = data;		
		ByteArrayOutputStream out = null;
		try { 
			out = new ByteArrayOutputStream();	
			for (int i = 0; i < d.length; i++) {
				if (!Character.isWhitespace((char) d[i])) {
					out.write(d[i]);
				}
			}
			result = out.toByteArray();
		} finally {
			StreamUtils.close(out);
		}
		return result;
	}
}
