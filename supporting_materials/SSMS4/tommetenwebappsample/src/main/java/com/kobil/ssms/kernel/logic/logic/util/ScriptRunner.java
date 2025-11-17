package com.kobil.ssms.kernel.logic.logic.util;

import java.io.IOException;
import java.io.LineNumberReader;
import java.io.Reader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Tool to run database scripts
 * 
 * * @author tdesai
 */
public class ScriptRunner {

	private Logger logger = LogManager.getLogger(ScriptRunner.class);

	private static final String DEFAULT_DELIMITER = ";";
	private Connection connection;
	private boolean stopOnError;
	private boolean autoCommit;
	private String delimiter = DEFAULT_DELIMITER;
	private static final String PLSQL_START = "DECLARE";
	private static final String TRIGGER = "TRIGGER";
	private static final String PLSQL_END = "END;";

	private static final String PROCEDURE_START = "PROCEDURE";
	private static final String FUNCTION_START = "FUNCTION";
	private static final String CREATE = "CREATE";
	private static final String PLSQL_BEGIN = "BEGIN";
	private static final String END = "END";
	private static final String EndOfBlockOracle = "/";
	private static final String EndOfBlockMssql = "GO";
	private static final String MICROSOFT = "MICROSOFT";
	private static final String AUTOCOMMIT = "autocommit";
	private static final String SQL = "SQL";
	private static final String ORIGINAL = "ORIGINAL";
	private static final String DELIMITER = "DELIMITER";
	private static final String TAB = "\t";
	private static final String DASHES = "--";
	private static final String SLASHES = "//";
	private static final String SPACE = " ";
	private static final String EMPTY = "";
	private static final String ERROR_EXECUTING = "Error executing: ";
	private static final String NOTICE_EMPTY_SCRIPT = "** NOTICE - SQL script is empty.";
	private static final String START_TRACING_MSG = "** START - tracing content and execution of SQL execution script:";
	private static final String END_TRACING_MSG = "** END - tracing content and execution of SQL execution script.";
	
	enum DBTYPE {MSSQL, ORACLE, MYSQL, OTHER};

	/** 
	 * procedures are nested into PL/SQL script blocks beginning with {@link #PLSQL_START}.
	 * They end with same string as {@link #PLSQL_END}. For clarity, we use different constant
	 * here. 
	 */
	private static final String PROCEDURE_END = "END;";
	private boolean fullLineDelimiter = false;

	/**
	 * Default constructor
	 */
	public ScriptRunner(Connection connection, boolean autoCommit,
			boolean stopOnError) {
		this.connection = connection;
		this.autoCommit = autoCommit;
		this.stopOnError = stopOnError;
	}

	public void setDelimiter(String delimiter, boolean fullLineDelimiter) {
		this.delimiter = delimiter;
		this.fullLineDelimiter = fullLineDelimiter;
	}

	/**
	 * Runs an SQL script (read in using the Reader parameter)
	 * 
	 * @param reader
	 *            - the source of the script
	 */
	public void runScript(Reader reader) throws IOException, SQLException {
		try {
			boolean originalAutoCommit = connection.getAutoCommit();
			try {
				if (originalAutoCommit != this.autoCommit) {
					connection.setAutoCommit(this.autoCommit);
				}
				runScript(connection, reader);
			} finally {
				connection.setAutoCommit(originalAutoCommit);
			}
		} catch (IOException e) {
			throw e;
		} catch (SQLException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException("Error running script.  Cause: " + e, e);
		}
	}

	/**
	 * Runs an SQL script (read in using the Reader parameter) using the
	 * connection passed in
	 * 
	 * @param conn
	 *            - the connection to use for the script
	 * @param reader
	 *            - the source of the script
	 * @throws SQLException
	 *             if any SQL errors occur
	 * @throws IOException
	 *             if there is an error reading from the Reader
	 */
	private void runScript(Connection conn, Reader reader) throws IOException,
			SQLException {
		StringBuilder command = null;
		LineNumberReader lineReader = null;
		boolean readerEmpty = true;
		try {
			lineReader = new LineNumberReader(reader);
			String line = null;
			boolean encounteredProcedureStart = false;
			boolean encounteredCreateStart = false;
			String procedureName = EMPTY; //Oracle Procedure/Function could end with "END procedureName;"
			if(logger.isDebugEnabled()){
				logger.debug(START_TRACING_MSG);
			}
			while ((line = lineReader.readLine()) != null) {
				if(readerEmpty){
					readerEmpty = false;
				}
				if (command == null) {
					command = new StringBuilder();
				}
				String trimmedLine = line.trim();
				
				if (trimmedLine.contains(DASHES)) {
					//For some scripts autocommit needed. For this add comment in the begin of script: autocommit true
					if (trimmedLine.split(SPACE).length>2 && trimmedLine.split(SPACE)[1].equals(AUTOCOMMIT)) {
						autoCommit = Boolean.parseBoolean(trimmedLine.split(SPACE)[2]);
					} else if (trimmedLine.split(SPACE).length>2 && trimmedLine.split(SPACE)[1].equalsIgnoreCase(SQL)
							&& trimmedLine.split(SPACE)[2].equalsIgnoreCase(ORIGINAL)) {
						if (connection.getMetaData().getDatabaseProductName().toUpperCase().contains(DBTYPE.ORACLE.toString())) {
							runOracleScript(connection, lineReader);
							return;
						} else if (connection.getMetaData().getDatabaseProductName().toUpperCase().contains(MICROSOFT)) {
							runMssqlScript(connection, lineReader);
							return;
						}
					}
					if(logger.isDebugEnabled()){
						logger.debug(trimmedLine.substring(trimmedLine.indexOf(DASHES)));
					}
					line = line.substring(0, line.indexOf(DASHES));
					trimmedLine = line.trim();
				} 
				if (trimmedLine.length() < 1
						|| trimmedLine.startsWith(SLASHES)) {
					// Do nothing
				} else if (trimmedLine.length() < 1
						|| trimmedLine.startsWith(DASHES)) {

					// Do nothing
				} else if (trimmedLine.startsWith(DELIMITER)) {
					String[] splittedStr = trimmedLine.split(SPACE);
					if (splittedStr.length > 1) {
						setDelimiter(splittedStr[1], false);
					}
					
				} else if (	isStringStartWithCreate(trimmedLine.toUpperCase()) &&
							( trimmedLine.toUpperCase().split(SPACE)[1].equals(FUNCTION_START)									
								||trimmedLine.toUpperCase().split(SPACE)[1].equals(PROCEDURE_START)
								||(trimmedLine.split(SPACE).length>=4 && trimmedLine.toUpperCase().split(SPACE)[3].equals(FUNCTION_START))
								||(trimmedLine.split(SPACE).length>=4 && trimmedLine.toUpperCase().split(SPACE)[3].equals(PROCEDURE_START))
							)) {
					encounteredProcedureStart=true;
					encounteredCreateStart = true;
					procedureName = trimmedLine.toUpperCase().contains(PROCEDURE_START)?trimmedLine.substring(trimmedLine.toUpperCase().indexOf(PROCEDURE_START)+PROCEDURE_START.length()).trim().split(SPACE)[0].toUpperCase():
						trimmedLine.substring(trimmedLine.toUpperCase().indexOf(FUNCTION_START)+FUNCTION_START.length()).trim().split(SPACE)[0].toUpperCase();
					command.append(line);
					command.append(SPACE);
				} else if (
						command.toString().toUpperCase().indexOf(TRIGGER) > 0 
						||	trimmedLine.toUpperCase().startsWith(PLSQL_START)
						|| (command.toString().toUpperCase().startsWith(PLSQL_START)
								&& !trimmedLine.toUpperCase().endsWith(PLSQL_END)) 
						|| (command.toString().toUpperCase().contains(PLSQL_BEGIN)
							&& !trimmedLine.toUpperCase().endsWith(PLSQL_END) && !encounteredCreateStart)
						|| (encounteredCreateStart && encounteredProcedureStart 
							&& !(isStringContainLastEnd(trimmedLine.toUpperCase())&&trimmedLine.substring(trimmedLine.indexOf(END)+END.length()).trim().toUpperCase().endsWith(procedureName.isEmpty()?delimiter:procedureName+delimiter)
									|| trimmedLine.toUpperCase().endsWith(END+delimiter))
							)
						){
							if (trimmedLine.toUpperCase().startsWith(PROCEDURE_START)) {
								// If we encounter PROCEDURE_START, we need to wait for one more "END;" before submitting
								// command to database.
								encounteredProcedureStart = true;
							}
					command.append(line);
					command.append(SPACE);
				} else if (encounteredProcedureStart && trimmedLine.toUpperCase().endsWith(PROCEDURE_END) && !encounteredCreateStart) {
					// We read an "END;" of a procedure and not of a TRIGGER or , so we read and wait for next
					// "END;" to come
					encounteredProcedureStart = false;
					command.append(line);
					command.append(SPACE);
				} else if (!fullLineDelimiter && trimmedLine.endsWith(getDelimiter())
							|| fullLineDelimiter && trimmedLine.equals(getDelimiter())) {
					int lastIndexOfDelemiter = line.lastIndexOf(getDelimiter());
					if(trimmedLine.toUpperCase().endsWith(PLSQL_END) 
							|| ( isStringContainLastEnd(trimmedLine.toUpperCase())
									&& trimmedLine.substring(trimmedLine.indexOf(END)+END.length()).trim().toUpperCase().endsWith(procedureName.isEmpty()?delimiter:procedureName+delimiter))) {
						command.append(line, 0, lastIndexOfDelemiter + 1);
					// PostgreSQL script for create function should be end with 'UNUSED END'. See script for create 'is_portal_has_access' function
					} else if (!trimmedLine.toUpperCase().equals("UNUSED END" + delimiter)) {
						command.append(line, 0, lastIndexOfDelemiter);
					}
					command.append(SPACE);
					encounteredProcedureStart = false;
					encounteredCreateStart = false;
					procedureName = EMPTY;
					Statement statement = null;
					try {
						statement = conn.createStatement();
		
						String commandStr = command.toString();
						if(logger.isDebugEnabled()){
							logger.debug(commandStr);
						}

						boolean hasResults = false;
						if (stopOnError) {
							hasResults = statement.execute(commandStr);
						} else {
							try {
								statement.execute(commandStr);
							} catch (SQLException e) {
								e.fillInStackTrace();
								logger.error(ERROR_EXECUTING + commandStr, e);
							}
						}
	
						if (autoCommit && !conn.getAutoCommit()) {
							conn.commit();
						}
	
						ResultSet rs = statement.getResultSet();
						if (hasResults && rs != null) {
							ResultSetMetaData md = rs.getMetaData();
							int cols = md.getColumnCount();
							StringBuilder columnNameString = new StringBuilder();
							for (int i = 1; i <= cols; i++) {
								String name = md.getColumnLabel(i);
								columnNameString.append(name + TAB);
							}
							if(logger.isDebugEnabled()){
								logger.debug(columnNameString.toString());
							}
							while (rs.next()) {
								StringBuilder columnValuesString = new StringBuilder();
								for (int i = 1; i <= cols; i++) {
									String value = rs.getString(i);
									columnValuesString.append(value + TAB);
								}
								if(logger.isDebugEnabled()){
									logger.debug(columnValuesString.toString());
								}
							}
						}
						command = null;
					} finally {
						closeStatement(statement);
					}
					Thread.yield();
				} else {
					command.append(line);
					command.append(SPACE);
				}
			}
			if (!autoCommit) {
				conn.commit();
			}
		} catch (SQLException e) {
			logger.error(ERROR_EXECUTING + command + ", " + e.getMessage(),	e);
			if (!autoCommit) {
				conn.rollback();
			}
			throw e;
		} catch (IOException e) {
			logger.error(ERROR_EXECUTING + command, e);
			if (!autoCommit) {
				conn.rollback();
			}
			throw e;
		} finally {
			if(readerEmpty && logger.isDebugEnabled()){
				logger.debug(NOTICE_EMPTY_SCRIPT);
				
			}
			closeLineReader(lineReader);
			if(logger.isDebugEnabled()){
				logger.debug(END_TRACING_MSG);
			}
		}
	}
	
	private boolean isStringStartWithCreate(String str) {
		//check that END-string is not a part of another word
		return !StringUtils.isEmpty(str) && str.toUpperCase().startsWith(CREATE) && !isCharExistAfterString(str, CREATE);
	}

	private Boolean isStringContainLastEnd(String str) {
		if( !StringUtils.isEmpty(str) && str.toUpperCase().contains(END)) {
			//check that END-string is not a part of another word
			boolean isCharBefor = isCharExistBeforeString(str, END);
			boolean isCharAfter = isCharExistAfterString(str, END);
			return ! (isCharBefor || isCharAfter);
		}				
		return false;
	}

	private boolean isCharExistBeforeString(String line, String str) {
		if( !StringUtils.isEmpty(str) && line.lastIndexOf(str) > 0 ) {
			String s = line.substring(line.lastIndexOf(str)-1, line.lastIndexOf(str));
			Character chr = s.charAt(0);
			return Character.isAlphabetic(chr);
		}
		return false;
	}

	private boolean isCharExistAfterString(String line, String str) {
		if( !StringUtils.isEmpty(line) 
				&&  !StringUtils.isEmpty(str) 
				&& line.lastIndexOf(str) >= 0  
				&& line.length() > line.lastIndexOf(str)+str.length()) {
			String s = line.substring(line.lastIndexOf(str) +str.length(), line.lastIndexOf(str)+str.length()+1);
			Character chr = s.charAt(0);
			return Character.isAlphabetic(chr);
		}
		return false;
	}
	
	/**
	 * Runs an SQL script for Oracle DB (read in using the Reader parameter) using the
	 * connection passed in
	 * 
	 * @param conn
	 *            - the connection to use for the script
	 * @param lineReader
	 *            - the source of the script
	 * @throws SQLException
	 *             if any SQL errors occur
	 * @throws IOException
	 *             if there is an error reading from the Reader
	 */
	private void runOracleScript(Connection conn, LineNumberReader lineReader) throws IOException,
			SQLException {
		StringBuilder command = null;
		boolean readerEmpty = true;
		try {
			String line = null;
			boolean encounteredProcedureStart = false;
			boolean encounteredCreateStart = false;
			boolean blockBegin = false;
			String procedureName = EMPTY; //Oracle Procedure/Function could end with "END procedureName;"
			if(logger.isDebugEnabled()){
				logger.debug(START_TRACING_MSG);
			}
			while ((line = lineReader.readLine()) != null) {
				if(readerEmpty){
					readerEmpty = false;
				}
				if (command == null) {
					command = new StringBuilder();
				}
				String trimmedLine = line.trim();
				
				if (trimmedLine.contains(DASHES)) {
					//For some scripts autocommit needed. For this add comment in the begin of script: autocommit true
					if (trimmedLine.split(SPACE).length>2 && trimmedLine.split(SPACE)[1].equals(AUTOCOMMIT)) {
						autoCommit = Boolean.parseBoolean(trimmedLine.split(SPACE)[2]);
					}
					if(logger.isDebugEnabled()){
						logger.debug(trimmedLine.substring(trimmedLine.indexOf(DASHES)));
					}
					line = line.substring(0, line.indexOf(DASHES));
					trimmedLine = line.trim();
				} 
				if (trimmedLine.length() < 1
						|| trimmedLine.startsWith(SLASHES)) {
					// Do nothing
				} else if (trimmedLine.length() < 1
						|| trimmedLine.startsWith(DASHES)) {

					// Do nothing					
				} else if (!blockBegin && (trimmedLine.toUpperCase().startsWith(PLSQL_START) || 
						trimmedLine.toUpperCase().startsWith(PLSQL_BEGIN))) {
					blockBegin=true;
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin &&(trimmedLine.toUpperCase().startsWith(CREATE) && 
							(trimmedLine.toUpperCase().split(SPACE)[1].equals(FUNCTION_START)||trimmedLine.toUpperCase().split(SPACE)[1].equals(PROCEDURE_START)||
								(trimmedLine.split(SPACE).length>=4 && trimmedLine.toUpperCase().split(SPACE)[3].equals(FUNCTION_START))||(trimmedLine.split(SPACE).length>=4 && trimmedLine.toUpperCase().split(SPACE)[3].equals(PROCEDURE_START))))) {
					encounteredProcedureStart=true;
					encounteredCreateStart = true;
					blockBegin=true;
					procedureName = trimmedLine.toUpperCase().contains(PROCEDURE_START)?trimmedLine.substring(trimmedLine.toUpperCase().indexOf(PROCEDURE_START)+PROCEDURE_START.length()).trim().split(SPACE)[0].toUpperCase():
						trimmedLine.substring(trimmedLine.toUpperCase().indexOf(FUNCTION_START)+FUNCTION_START.length()).trim().split(SPACE)[0].toUpperCase();
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin &&(
						command.toString().toUpperCase().indexOf(TRIGGER) > 0 
						||	trimmedLine.toUpperCase().startsWith(PLSQL_START)
						|| (command.toString().toUpperCase().startsWith(PLSQL_START)
								&& !trimmedLine.toUpperCase().endsWith(PLSQL_END)) 
						|| (command.toString().toUpperCase().contains(PLSQL_BEGIN)
							&& !trimmedLine.toUpperCase().endsWith(PLSQL_END) && !encounteredCreateStart)
						|| (encounteredCreateStart && encounteredProcedureStart 
							&& !( isStringContainLastEnd(trimmedLine)
									&&trimmedLine.substring(trimmedLine.indexOf(END)+END.length()).trim().toUpperCase().endsWith(procedureName.isEmpty()?delimiter:procedureName+delimiter)
									|| trimmedLine.toUpperCase().endsWith(END+delimiter))
							))){
					if (trimmedLine.toUpperCase().startsWith(PROCEDURE_START)) {
						// If we encounter PROCEDURE_START, we need to wait for one more "END;" before submitting
						// command to database.
						encounteredProcedureStart = true;
					}
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin && encounteredProcedureStart && trimmedLine.toUpperCase().endsWith(PROCEDURE_END) && !encounteredCreateStart) {
					// We read an "END;" of a procedure and not of a TRIGGER or , so we read and wait for next
					// "END;" to come
					encounteredProcedureStart = false;
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin && !fullLineDelimiter
						&& trimmedLine.endsWith(getDelimiter())
						|| (blockBegin && trimmedLine.equals(EndOfBlockOracle))) {
					if(trimmedLine.toUpperCase().endsWith(PLSQL_END) 
							|| trimmedLine.toUpperCase().endsWith(EndOfBlockOracle)
							|| ( isStringContainLastEnd(trimmedLine.toUpperCase())
									&&trimmedLine.substring(trimmedLine.indexOf(END)+END.length()).trim().toUpperCase().endsWith(procedureName.isEmpty()?delimiter:procedureName+delimiter))) {
						command.append(line, 0, line.lastIndexOf(getDelimiter()) + 1);
					} else {
						command.append(line, 0, line.lastIndexOf(getDelimiter()));
					}
					command.append(SPACE);
					encounteredProcedureStart = false;
					encounteredCreateStart = false;
					blockBegin=false;
					procedureName = EMPTY;

					Statement statement = null;
					try {
						statement = conn.createStatement();
		
						String commandStr = command.toString();
						if(logger.isDebugEnabled()){
							logger.debug(commandStr);
						}

						boolean hasResults = false;
						if (stopOnError) {
							hasResults = statement.execute(commandStr);
						} else {
							try {
								statement.execute(commandStr);
							} catch (SQLException e) {
								e.fillInStackTrace();
								logger.error(ERROR_EXECUTING + commandStr, e);
							}
						}
	
						if (autoCommit && !conn.getAutoCommit()) {
							conn.commit();
						}
	
						ResultSet rs = statement.getResultSet();
						if (hasResults && rs != null) {
							ResultSetMetaData md = rs.getMetaData();
							int cols = md.getColumnCount();
							StringBuilder columnNameString = new StringBuilder();
							for (int i = 1; i <= cols; i++) {
								String name = md.getColumnLabel(i);
								columnNameString.append(name + TAB);
							}
							if(logger.isDebugEnabled()){
								logger.debug(columnNameString.toString());
							}
							while (rs.next()) {
								StringBuilder columnValuesString = new StringBuilder();
								for (int i = 1; i <= cols; i++) {
									String value = rs.getString(i);
									columnValuesString.append(value + TAB);
								}
								if(logger.isDebugEnabled()){
									logger.debug(columnValuesString.toString());
								}
							}
						}
	
						command = null;
					} finally {
						closeStatement(statement);
					}
					Thread.yield();
				} else {
					if (!trimmedLine.equals(EndOfBlockOracle)) {
						// in case if "/" command set in not after the block
						command.append(line);
						command.append(SPACE);
					}
				}
			}
			if (!autoCommit) {
				conn.commit();
			}
		} catch (SQLException e) {
			logger.error(ERROR_EXECUTING + command + ", " + e.getMessage(),	e);
			if (!autoCommit) {
				conn.rollback();
			}
			throw e;
		} catch (IOException e) {
			logger.error(ERROR_EXECUTING + command, e);
			if (!autoCommit) {
				conn.rollback();
			}
			throw e;
		} finally {
			if(readerEmpty && logger.isDebugEnabled()){
				logger.debug(NOTICE_EMPTY_SCRIPT);				
			}
			closeLineReader(lineReader);
			if(logger.isDebugEnabled()){
				logger.debug(END_TRACING_MSG);
			}
		}
	}

	/**
	 * Runs an SQL script for MSSQL DB (read in using the Reader parameter) using the
	 * connection passed in
	 * 
	 * @param conn
	 *            - the connection to use for the script
	 * @param lineReader
	 *            - the source of the script
	 * @throws SQLException
	 *             if any SQL errors occur
	 * @throws IOException
	 *             if there is an error reading from the Reader
	 */
	private void runMssqlScript(Connection conn, LineNumberReader lineReader) throws IOException,
			SQLException {
		StringBuilder command = null;
		boolean readerEmpty = true;
		try {
			String line = null;
			boolean encounteredProcedureStart = false;
			boolean encounteredCreateStart = false;
			boolean blockBegin = false;
			String procedureName = EMPTY; //Oracle Procedure/Function could end with "END procedureName;"
			if(logger.isDebugEnabled()){
				logger.debug(START_TRACING_MSG);
			}
			while ((line = lineReader.readLine()) != null) {
				if(readerEmpty){
					readerEmpty = false;
				}
				if (command == null) {
					command = new StringBuilder();
				}
				String trimmedLine = line.trim();
				
				if (trimmedLine.contains(DASHES)) {
					//For some scripts autocommit needed. For this add comment in the begin of script: autocommit true
					if (trimmedLine.split(SPACE).length>2 && trimmedLine.split(SPACE)[1].equals(AUTOCOMMIT)) {
						autoCommit = Boolean.parseBoolean(trimmedLine.split(SPACE)[2]);
					}
					if(logger.isDebugEnabled()){
						logger.debug(trimmedLine.substring(trimmedLine.indexOf(DASHES)));
					}
					line = line.substring(0, line.indexOf(DASHES));
					trimmedLine = line.trim();
				} 
				if (trimmedLine.length() < 1
						|| trimmedLine.startsWith(SLASHES)) {
					// Do nothing
				} else if (trimmedLine.length() < 1
						|| trimmedLine.startsWith(DASHES)) {

					// Do nothing					
				} else if (!blockBegin && (trimmedLine.toUpperCase().startsWith(PLSQL_START) || 
						trimmedLine.toUpperCase().startsWith(PLSQL_BEGIN))) {
					blockBegin=true;
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin &&(trimmedLine.toUpperCase().startsWith(CREATE) && 
							(trimmedLine.toUpperCase().split(SPACE)[1].equals(FUNCTION_START)||trimmedLine.toUpperCase().split(SPACE)[1].equals(PROCEDURE_START)||
								(trimmedLine.split(SPACE).length>=4 && trimmedLine.toUpperCase().split(SPACE)[3].equals(FUNCTION_START))||(trimmedLine.split(SPACE).length>=4 && trimmedLine.toUpperCase().split(SPACE)[3].equals(PROCEDURE_START))))) {
					encounteredProcedureStart=true;
					encounteredCreateStart = true;
					blockBegin=true;
					procedureName = trimmedLine.toUpperCase().contains(PROCEDURE_START)?trimmedLine.substring(trimmedLine.toUpperCase().indexOf(PROCEDURE_START)+PROCEDURE_START.length()).trim().split(SPACE)[0].toUpperCase():
						trimmedLine.substring(trimmedLine.toUpperCase().indexOf(FUNCTION_START)+FUNCTION_START.length()).trim().split(SPACE)[0].toUpperCase();
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin &&(
						command.toString().toUpperCase().indexOf(TRIGGER) > 0 
						||	trimmedLine.toUpperCase().startsWith(PLSQL_START)
						|| (command.toString().toUpperCase().startsWith(PLSQL_START)
								&& !trimmedLine.toUpperCase().endsWith(PLSQL_END)) 
						|| (command.toString().toUpperCase().contains(PLSQL_BEGIN)
							&& !trimmedLine.toUpperCase().endsWith(PLSQL_END) && !encounteredCreateStart)
						|| (encounteredCreateStart && encounteredProcedureStart 
							&& !(isStringContainLastEnd(trimmedLine.toUpperCase())
									&&trimmedLine.substring(trimmedLine.indexOf(END)+END.length()).trim().toUpperCase().endsWith(procedureName.isEmpty()?delimiter:procedureName+delimiter)
									|| trimmedLine.toUpperCase().endsWith(END+delimiter))
							))){
					if (trimmedLine.toUpperCase().startsWith(PROCEDURE_START)) {
						// If we encounter PROCEDURE_START, we need to wait for one more "END;" before submitting
						// command to database.
						encounteredProcedureStart = true;
					}
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin && encounteredProcedureStart && trimmedLine.toUpperCase().endsWith(PROCEDURE_END) && !encounteredCreateStart) {
					// We read an "END;" of a procedure and not of a TRIGGER or , so we read and wait for next
					// "END;" to come
					encounteredProcedureStart = false;
					command.append(line);
					command.append(SPACE);
				} else if (!blockBegin && !fullLineDelimiter
						&& trimmedLine.endsWith(getDelimiter())
						|| (blockBegin && trimmedLine.equalsIgnoreCase(EndOfBlockMssql))) {
					if(trimmedLine.toUpperCase().endsWith(PLSQL_END) 
							|| trimmedLine.toUpperCase().toUpperCase().endsWith(EndOfBlockMssql)
							|| (isStringContainLastEnd(trimmedLine.toUpperCase())
									&&trimmedLine.substring(trimmedLine.indexOf(END)+END.length()).trim().toUpperCase().endsWith(procedureName.isEmpty()?delimiter:procedureName+delimiter))) {
						command.append(line, 0, line.lastIndexOf(getDelimiter()) + 1);
					} else {
						command.append(line, 0, line.lastIndexOf(getDelimiter()));
					}
					command.append(SPACE);
					encounteredProcedureStart = false;
					encounteredCreateStart = false;
					blockBegin=false;
					procedureName = EMPTY;

					Statement statement = null;
					try {
						statement = conn.createStatement();
		
						String commandStr = command.toString();
						if(logger.isDebugEnabled()){
							logger.debug(commandStr);
						}

						boolean hasResults = false;
						if (stopOnError) {
							hasResults = statement.execute(commandStr);
						} else {
							try {
								statement.execute(commandStr);
							} catch (SQLException e) {
								e.fillInStackTrace();
								logger.error(ERROR_EXECUTING + commandStr, e);
							}
						}
	
						if (autoCommit && !conn.getAutoCommit()) {
							conn.commit();
						}
	
						ResultSet rs = statement.getResultSet();
						if (hasResults && rs != null) {
							ResultSetMetaData md = rs.getMetaData();
							int cols = md.getColumnCount();
							StringBuilder columnNameString = new StringBuilder();
							for (int i = 1; i <= cols; i++) {
								String name = md.getColumnLabel(i);
								columnNameString.append(name + TAB);
							}
							if(logger.isDebugEnabled()){
								logger.debug(columnNameString.toString());
							}
							while (rs.next()) {
								StringBuilder columnValuesString = new StringBuilder();
								for (int i = 1; i <= cols; i++) {
									String value = rs.getString(i);
									columnValuesString.append(value + TAB);
								}
								if(logger.isDebugEnabled()){
									logger.debug(columnValuesString.toString());
								}
							}
						}
	
						command = null;
					} finally {
						closeStatement(statement);
					}
					Thread.yield();
				} else {
					if (!trimmedLine.equalsIgnoreCase(EndOfBlockMssql)) {
						// in case if "GO" command set in not after the block
						command.append(line);
						command.append(SPACE);
					}
				}
			}
			if (!autoCommit) {
				conn.commit();
			}
		} catch (SQLException e) {
			logger.error(ERROR_EXECUTING + command + ", " + e.getMessage(),	e);
			if (!autoCommit) {
				conn.rollback();
			}
			throw e;
		} catch (IOException e) {
			logger.error(ERROR_EXECUTING + command, e);
			if (!autoCommit) {
				conn.rollback();
			}
			throw e;
		} finally {
			if(readerEmpty && logger.isDebugEnabled()){
				logger.debug(NOTICE_EMPTY_SCRIPT);
			}
			closeLineReader(lineReader);
			if(logger.isDebugEnabled()){
				logger.debug(END_TRACING_MSG);
			}
		}
	}

	private String getDelimiter() {
		return delimiter;
	}
	
	private void closeStatement(Statement statement) {
		try {
			statement.close();
		} catch (Exception e) {
			// Ignore to workaround a bug in Jakarta DBCP
		}
	}
	private void closeLineReader(LineNumberReader lineReader) {
		try {
			lineReader.close();
		} catch (Exception e) {
			// Ignore exception
		}
	}	
}
