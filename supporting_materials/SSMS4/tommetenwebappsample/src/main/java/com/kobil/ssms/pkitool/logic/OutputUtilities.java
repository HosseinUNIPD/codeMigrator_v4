package com.kobil.ssms.pkitool.logic;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.ssms.pkitool.logic.exceptions.PKIToolException;
import com.kobil.ssms.pkitool.logic.exceptions.ReturnValues;
import com.kobil.utils.ValidationUtils;

import iaik.utils.PemOutputStream;

/** This class contains method for writing certificates to files.
  *
  * @author Simon Kulessa
  * 
  */

public class OutputUtilities {

	private final static Logger logger = LogManager.getLogger(OutputUtilities.class);

	/** Utility class
	 */
    private OutputUtilities() {
    }

    /** Writes all certificates contained in the array into a pem encoded file.
      *
      * @param outputFile			path for the output file
      * @param x509certs		array of x509 certificate objects
      *
      * @throws PKIToolException	if an error occurred
      */
    public static void writeChain(final File outputFile,
    							  final X509Certificate[] x509certs) 
    					throws PKIToolException {
    	
    	ValidationUtils.validateNotNull(outputFile, "outputFile must not be null");
    	ValidationUtils.validateNotNull(x509certs, "x509certs must not be null");

        FileOutputStream output = null;
        PemOutputStream outpem = null;

        try {

        	for (int i = 0; i < x509certs.length; i++) {

        		logger.info("Write " + (i+1) + ". certificate as pem to "+outputFile.getAbsolutePath());
	            output = new FileOutputStream(outputFile, i > 0);
	
	            String beg = "-----BEGIN CERTIFICATE-----";
	            String end = "-----END CERTIFICATE-----";
	
	            try {
		            outpem = new PemOutputStream(output, beg, end);
		            outpem.write(x509certs[i].getEncoded());
	            } finally {
	            	StreamUtils.close(outpem);
	            }
        	}

        } catch (FileNotFoundException e) {
            throw new PKIToolException(
                    ReturnValues.ERROR_WRITECHAIN_PEM_FileNotFoundException,
                    outputFile.getAbsolutePath(),
                    e);
        } catch (IOException e) {
            throw new PKIToolException(
                    ReturnValues.ERROR_WRITECHAIN_PEM_IOException, 
                    outputFile.getAbsolutePath(),
                    e);
        } catch (CertificateEncodingException e) {
            throw new PKIToolException(
                    ReturnValues.ERROR_WRITECHAIN_PEM_CertificateEncodingException,
                    outputFile.getAbsolutePath(),
                    e);
        } finally {
        	StreamUtils.close(output);
        }
    }
}
