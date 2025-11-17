package com.kobil.ssms.kernel.logic.logic.http;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;

import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
 
/**
 * 
 * @author Jens Zoerkler / FlexSecure GmbH
 *
 */
public class MIMEUtils {

	public static Map<String, RequestValue> parseParams(HttpServletRequest request, Set<File> tempFiles) throws IOException {
        Map<String, RequestValue> params = new HashMap<String, RequestValue>();
        
		String contentType = request.getContentType();      
		
		if ((contentType==null) || (contentType.toLowerCase().indexOf("multipart/form-data")==-1)) { //no multipart request
	        Enumeration<String> paramNames = request.getParameterNames();
	        String name;
	        while (paramNames.hasMoreElements()) {
	            name = paramNames.nextElement();   
	            params.put(name, new RequestValue(name, request.getParameter(name)));
	        }			
		} else { //multipart request
			//This inputStream receives the attachment
			ServletInputStream servletInputStream = request.getInputStream();

			//The result of the parse process itself is a MIMEMessage
			MIMEMessage mimeMessage = MIMEMessage.parse(servletInputStream);
			//It is possible that a MIMEMessage contains more than one attachments
			//though it is not probable
			Iterator<MIMEAttachment> recievedMimeAttachment = mimeMessage.getAttachments();

			while (recievedMimeAttachment.hasNext()){
				//This variable is used to store the attachments which were
				//encapsulated by the MIMEMessage
				MIMEAttachment mimeAttachment = (MIMEAttachment) recievedMimeAttachment.next();
				if ((mimeAttachment.getHeader("Content-Type") == null || mimeAttachment.getHeader("Content-Type").lastIndexOf("text/plain") != -1)
					&& 	mimeAttachment.getHeader("Content-Disposition").lastIndexOf("filename") == -1){ //normal parameter: String
					String name=mimeAttachment.getSubHeader("Content-Disposition", "name");					
					String value=new String(mimeAttachment.getContent());
					params.put(name, new RequestValue(name, value));
					
				} else if (mimeAttachment.getHeader("Content-Type").lastIndexOf("application/octet-stream") != -1
						&& 	mimeAttachment.getHeader("Content-Disposition").lastIndexOf("filename") == -1 ) { //byte []
					
					String name=mimeAttachment.getSubHeader("Content-Disposition", "name");
					byte[] value=mimeAttachment.getContent();
					params.put(name, new RequestValue(name, value));
					
				} else if (mimeAttachment.getHeader("Content-Disposition").lastIndexOf("filename") != -1) { //file
					String name = mimeAttachment.getSubHeader("Content-Disposition", "name");
					String filename = mimeAttachment.getSubHeader("Content-Disposition", "filename").trim();
					File file = null;
					if (filename.length()>0) {
						//Save the file in tempDir
	                    file = File.createTempFile("ssms_mimeutils", ""); 
                   
	                    // The Stream to the file
						FileOutputStream fileOutputStream = null;
						try {
							fileOutputStream = new FileOutputStream(file);
							// Use the stream for writing to the file
							fileOutputStream.write(mimeAttachment.getContent());
							
							fileOutputStream.flush();
						} finally {
							StreamUtils.close(fileOutputStream);
				        }
						
						if (file.length() > 0) { // received a valid file
							//Store file for later deletion by cleanUp() method
							tempFiles.add(file);
						} else { //no file
							if (!file.delete()) {  //delete does not work
								throw new IOException("Cannot delete "+file+". ");
							}
						}
					}
					
					params.put(name, new FileRequestValue(name, filename, file));
				} else {
					throw new IOException("Content-Type not supported: " + mimeAttachment.getHeader("Content-Type"));
				}
			}			
		}
		
		return params;
	}
}
