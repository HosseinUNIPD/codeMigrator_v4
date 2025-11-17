package com.kobil.ssms.kernel.logic.logic.parser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.csvreader.CsvReader;
import com.kobil.ssms.kernel.logic.logic.xml.UnicodeBOMInputStream;

/**
 * 
 * @author Simon Kulessa
 *
 * @param <Identifier>			object that represents the unique key 
 * @param <OperationResult>		object that represents the result codes
 */
public abstract class CSVParser<Identifier, OperationResult> {

	protected Map<String, HeaderDefinition> headerDefintions;
	protected Logger logger = LogManager.getLogger(CSVParser.class);

	/**
	 * Sets the header column definitions.
	 * 
	 * @param headerDefintions		possible header defintions
	 */
	protected void setHeaderDefintions(Map<String, HeaderDefinition> headerDefintions) {
		this.headerDefintions = headerDefintions;
	}

	/**
	 * Verifies whether the given headers contains all mandatory fields.
	 *
	 * Override this method for a more specific validation.
	 * 
	 * @param headers				identified column headers
	 * @param possibleHeaders		remaining column headers
	 * @return
	 */
	protected boolean verifyHeaders(Map<String, HeaderDefinition> headers, Map<String, HeaderDefinition> possibleHeaders) {

		for (HeaderDefinition def : possibleHeaders.values()) {
			if (!def.isOptional()) {
				return false;
			}
		}

		return true;
	}

	/**
	 * Parses the csv header and triggers a validation, wether all necesarry fields are contained.
	 *
	 * @param headerArray				content of the csv header
	 * @return							mapping of the identified keys to the definition.
	 *
	 * @throws CSVParserException
	 */
	protected Map<String, HeaderDefinition> parseHeaders(String[] headerArray) throws CSVParserException {

		if (headerArray == null) {
			throw new CSVParserException(CSVParserResults.NO_HEADER);
		}

		Map<String, HeaderDefinition> possibleHeaders = new HashMap<String, HeaderDefinition>(this.headerDefintions);
		Map<String, HeaderDefinition> headers = new HashMap<String, HeaderDefinition>();

		for (int index = 0; index < headerArray.length; index++) {

			assert (headerArray[index] != null);
			if (possibleHeaders.containsKey(headerArray[index])) {

				// the object reference does not change, so the index will change in all objects, but that should not matter
				HeaderDefinition def = possibleHeaders.remove(headerArray[index]);
				def.setIndex(index);
				headers.put(headerArray[index], def);
			} else {
			
				throw new CSVParserException(CSVParserResults.INVALID_OR_DUPLICATED_FIELD, headerArray[index]);
			}
		}

		if (!verifyHeaders(headers, possibleHeaders)) {
			throw new CSVParserException(CSVParserResults.MANDATORY_FIELD_MISSING);
		}

		return headers;
	}

	/**
	 * Returns the base object for the statistic that parseRow(...) returns.
	 *
	 * Override this method to return a more specific statistic.
	 *
	 * @return		statistic
	 */
	protected ImportStatistic<Identifier, OperationResult> createImportStatistic() {
		return new ImportStatistic<Identifier, OperationResult>();
	}

	/**
	 * Parses the csv content of the input stream and returns and statistic object that
	 * gathers the results of the parsing.
	 *
	 * @param stream			csv import stream
	 * @return					import statistic
	 *
	 * @throws CSVParserException	if a general error occurs, like
	 * 									parsing of the content failed,
	 * 									csv header is missing or
	 * 									mandatory fields are missing in the csv header
	 */
	protected ImportStatistic<Identifier, OperationResult> parse(InputStream stream) throws CSVParserException {

		ImportStatistic<Identifier, OperationResult> importStat = createImportStatistic();

		CsvReader importer = null; 
		try {
			importer = new CsvReader(new InputStreamReader(new UnicodeBOMInputStream(stream), "UTF-8"));

			if (!importer.readHeaders()) {
				throw new CSVParserException(CSVParserResults.NO_HEADER);
			}

			// without the headerline
			int lineNumber = 0;
			Map<String, HeaderDefinition> header = parseHeaders(importer.getHeaders());			
			importStat.setHeader(importer.getRawRecord());

			IResult<Identifier, OperationResult> result;

			while (importer.readRecord()) {
				
				result = parseRow(header, importer.getValues());
				result.setLineNumber(++lineNumber);
				
				if (logger.isDebugEnabled()) {
					logger.log(Level.DEBUG, "result of line <" + lineNumber + ">: " + result.getOpResult());
					logger.log(Level.TRACE, "raw csv record: "+importer.getRawRecord());
				}
				if (!result.isSuccess()) {
					result.setCsvContent(importer.getRawRecord());
				}

				importStat.addResult(result);
			}

			return importStat;
	
		} catch (IOException ioe) {	
			throw new CSVParserException(CSVParserResults.PARSING_ERROR, ioe);
		} finally {
			if (importer != null) {
				importer.close();
			}
		}
	}

	/**
	 * Parses a row and returns the Result
	 *
	 * @param headers		csv header informations 
	 * @param values		values contained in the csv row
	 * @return				Result
	 */
	protected abstract IResult<Identifier, OperationResult> parseRow(Map<String, HeaderDefinition> headers, String[] values);

	/**
	 * IMPORTANT:
	 * Implement this method to do a licenceCheck (use the annotation) for the module
	 *
	 * @param stream		csv file stream
	 * @return				results
	 * 
	 * @throws CSVParserException	if an parsing error occurs
	 */
	public abstract ImportStatistic<Identifier, OperationResult> startParsing(InputStream stream) throws CSVParserException;
}
