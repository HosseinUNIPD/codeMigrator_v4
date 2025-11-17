package com.kobil.ssms.kernel.logic.logic.reporting;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.kobil.ssms.kernel.logic.logic.exception.ConfigurationException;

/**
 * 
 * This class contains the configuration for logs. It indicates for a state, if
 * the detail has to be logged or if only the counter must be incremented.
 * 
 * @author Lucas Satabin
 * 
 */
public class LogStateConfiguration implements Serializable {

	private static final long serialVersionUID = 1L;

	// the config constants: ATTENTION: This constants should only be used private or in Test classes.
	public static final String STATE_CLIENT_ALL = "reporting.state.process.all"; // clientAll

	public static final String STATE_NOT_LOGGABLE = "reporting.state.notloggable"; // notToLog

	// these are all the states which can be used for client statistics
	private List<String> clientAll = new ArrayList<String>();

	// the list of state to log
	private List<String> toLog = new ArrayList<String>();

	public LogStateConfiguration(String statesSettings, String loggableSettings) throws ConfigurationException {

		String[] states;

		try {

			// when adding a state to successful, failed or canceled, we check
			// if the state is declared in the complete list, if not, it is
			// ignored

			// all the client states ---
			// empty the list
			clientAll.clear();

			states = statesSettings.split(",");
			// add the not empty states
			for (String state : states) {
				// remove trailing and leading spaces
				state = state.trim();
				if (!state.isEmpty()) {
					// add the state to the list
					clientAll.add(state);
				}
			}

			// the states to log ---
			toLog.clear();
			toLog.addAll(clientAll);
			// add all S_-states from LogStates
			toLog.add(LogStates.S_OK.name());
			toLog.add(LogStates.S_FAILED.name());

			states = loggableSettings.split(",");
			// add the not empty states
			for (String state : states) {
				// remove trailing and leading spaces
				state = state.trim();
				if (!state.isEmpty()) {
					// add the state to the list
					toLog.remove(state);
				}
			}

		} catch (NullPointerException e) {
			throw new ConfigurationException("The configuration is corrupted", e);
		}

	}

	/**
	 * Indicates whether the given state must be logged or not.
	 * 
	 * @param state
	 *            the state to test
	 * @return <code>true</code> if the state must be logged with detail,
	 *         <code>false</code> otherwise.
	 */
	public boolean isToLog(String state) {
		return toLog.contains(state);
	}

	/**
	 * Returns the list of all the client states that are possible.
	 * 
	 * @return the array containing the corresponding states
	 */
	public String[] getClientAll() {
		return clientAll.toArray(new String[clientAll.size()]);
	}

	/**
	 * Indicates whether the state is valid or not
	 * 
	 * @param state
	 * @return
	 */
	public boolean isClientStateValid(String state) {

		if (state == null) {
			return false;
		}

		String[] allStates = getClientAll();

		boolean contains = false;

		for (String s : allStates) {
			if (state.equals(s)) {
				contains = true;
				break;
			}
		}

		return contains;
	}
}
