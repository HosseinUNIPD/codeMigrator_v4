package com.kobil.ssms.kernel.logic.logic.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLRecoverableException;
import java.sql.Statement;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.exception.JDBCConnectionException;

// TODO out POC-C3P0 import com.mchange.v2.resourcepool.CannotAcquireResourceException;
// TODO out POC-C3P0 import com.mchange.v2.resourcepool.TimeoutException;

/**
 * This class manages the SQL connection. Connector may delegate this task to
 * this class.
 * 
 * @author Christian Valentin
 * @author Lucas Satabin
 * 
 */
// TODO: decide whether we can move this class to source
public class SQLHelper {
	
	private static final int UNIQUE_KEY_HASHING_LIMIT = 64;
	private static final Logger logger = LogManager.getLogger(SQLHelper.class);
	
    public static void close(final ResultSet rs) {
        try {
            if ((rs != null) && (!rs.isClosed())) {
                rs.close();
            }
        } catch (SQLException e) {
        	logger.error("ResultSet not closed. errorCode="+e.getErrorCode()+", sqlState="+e.getSQLState(), e);
        }
    }
    
    public static void closeStatement(final ResultSet rs) {
        try {
        	if (rs != null) {
        		Statement stat = rs.getStatement();
        		if (stat != null && !stat.isClosed()) {
        			stat.close();
        		}
            }
        } catch (SQLException e) {
        	logger.error("Statement and ResultSet not closed. errorCode="+e.getErrorCode()+", sqlState="+e.getSQLState(), e);
        }
    }    

    public static void close(final Statement statement) {
        try {
            if ((statement != null) && (!statement.isClosed())) {
            	close(statement.getResultSet());
                statement.close();
            }
        } catch (SQLException e) {
        	logger.error("Statement not closed. errorCode="+e.getErrorCode()+", sqlState="+e.getSQLState(), e);
        }
    }
    
    public static void close(final PreparedStatement statement) {
        try {
            if ((statement != null) && (!statement.isClosed())) {
            	close(statement.getResultSet());
                statement.close();
            }
        } catch (SQLException e) {
        	logger.error("Statement not closed. errorCode="+e.getErrorCode()+", sqlState="+e.getSQLState(), e);
        }
    }    

	public static void close(Connection con) {
		try {
			if (con != null && !con.isClosed()) {
				con.close();
			}
		} catch (SQLException e) {
			logger.info(
					"Cannot close sqlHelper.connection it will be ignored. errorCode="
							+ e.getErrorCode() + ", sqlState="
							+ e.getSQLState(), e);
		}
	}

	/**
	 * Concatenates the given parameters into a uniqueKey 
	 * 
	 * Symbols that are used for separation:
	 * < for the start of the sequence
	 * | for separating the parameters
	 * > for the end of the sequence
	 *
	 * @param params		parameters which should be part of this uniqueKey		
	 *
	 * @return				unique representation of the given parameters
	 *
	 * @throws IllegalArgumentException
	 * 						in case the input does not meet the requirements
	 * 						in case the concated unique key is longer than the allowed maxSize.  				
	 */
	public static String calculateUniqueKey(String... params) {

		if (params.length < 1) {
			throw new IllegalArgumentException("Need to pass at least one parameter");
		}

		StringBuilder builder = new StringBuilder();
		builder.append('<');

		for (int i = 0; i < params.length; i++) {

			if (params[i] != null) {
				builder.append(params[i]);
			}

			if (i + 1 < params.length) {
				builder.append('|');
			}
		}

		builder.append('>');

		if (builder.length() < UNIQUE_KEY_HASHING_LIMIT) {
			return builder.toString();
		}

		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			ByteArrayInputStream bis = new ByteArrayInputStream(builder.toString().getBytes());

			byte[] dataBytes = new byte[1024];

			int nread = 0; 
			while ((nread = bis.read(dataBytes)) != -1) {
				md.update(dataBytes, 0, nread);
			}

			String hashValue = StringUtils.toHex(md.digest());
			if (hashValue.length() > UNIQUE_KEY_HASHING_LIMIT) {
				throw new IllegalArgumentException("HashValue exceeds limitation of " + UNIQUE_KEY_HASHING_LIMIT + " characters: " + hashValue.length());
			}

			return hashValue;

		} catch (IOException e) {
			throw new IllegalArgumentException("hashing the concated uniqueKey does not work", e);

		} catch (NoSuchAlgorithmException e) {
			throw new IllegalArgumentException("hashing the concated uniqueKey does not work", e);
		}
	}

	public static boolean isDatabaseConnectionRelatedException(Throwable t) {
		Throwable t1 = t;
		
		while(t1 != null) {

			// TODO out POC-C3P0
//			if(t1 instanceof TimeoutException) {
//				return true;
//			}
			if(t1 instanceof JDBCConnectionException) {
				return true;
			}
			if(t1 instanceof SQLRecoverableException) {
				return true;
			}
			// TODO out POC-C3P0
//			if (t1 instanceof CannotAcquireResourceException) {
//				return true;
//			}

			t1 = t1.getCause();
		}

		return false;
	}
}