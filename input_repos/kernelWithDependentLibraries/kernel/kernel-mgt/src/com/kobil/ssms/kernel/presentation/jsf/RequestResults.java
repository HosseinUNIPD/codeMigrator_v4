package com.kobil.ssms.kernel.presentation.jsf;

import java.util.HashMap;
import java.util.Map;

import javax.faces.context.FacesContext;

/**
 *
 * This class allows to store the icons of the result in the request to be
 * rendered by the client.
 *
 * @author Lucas Satabin
 *
 */
public class RequestResults {

    private static final String KOBIL_SSMS_STATUS_RESULTS = "kobil.ssms.statusResults";
    public static final String STATE_OK = "application.icon.ok";
    public static final String STATE_NOK = "application.icon.nok";
    public static final String STATE_WARN = "application.icon.warning";

    /*
     * Cannot be instantiated.
     */
    private RequestResults() {
    }

    /**
     * Returns the map containing all the result values stored for this request
     *
     * @return the map containing the values (not <code>null</code>);
     */
    @Deprecated
    @SuppressWarnings("unchecked")
    public static Map<String, ResultEntry> getAllStatus() {
        Map<String, Object> requestValues = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestMap();
        Map<String, ResultEntry> results = (Map<String, ResultEntry>) requestValues.get(
                KOBIL_SSMS_STATUS_RESULTS);

        if (results == null) {
            results = new HashMap<String, ResultEntry>();
        }

        return results;
    }

    /**
     * Adds the given value for the key in the request. The value is overwritten
     * if it was already present. The comment is empty in this case
     *
     * @param key
     *            the key
     * @param value
     *            the value
     */
    public static void addStatus(Object key, String value) {
        addStatus(key, value, "application.text.ok");
    }

    /**
     * Adds the given value for the key in the request. The value is overwritten
     * if it was already present.
     *
     * @param key
     *            the key
     * @param value
     *            the value
     * @param comment
     *            a short comment.
     * @param args
     *            the optional arguments for the comment
     */
    @SuppressWarnings("unchecked")
    public static void addStatus(Object key, String value, String comment,
            String... args) {

        Map<String, Object> requestValues = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestMap();

        // get the currently stored values
        Map<Object, ResultEntry> results = (Map<Object, ResultEntry>) requestValues
                .get(KOBIL_SSMS_STATUS_RESULTS);

        if (results == null) {
            // if none create a new map
            results = new HashMap<Object, ResultEntry>();
            // register the new map in the request
            requestValues.put(KOBIL_SSMS_STATUS_RESULTS, results);
        }

        // add the value for this key
        results.put(key, new ResultEntry(value, comment, args));

    }

    /**
     * Returns the map containing all the result values stored for this request
     *
     * @return the map containing the values (not <code>null</code>);
     */
    @SuppressWarnings("unchecked")
    public static Map<Object, ResultEntry> getStatusMap() {
        Map<String, Object> requestValues = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestMap();
        Map<Object, ResultEntry> results = (Map<Object, ResultEntry>) requestValues.get(
                KOBIL_SSMS_STATUS_RESULTS);

        if (results == null) {
            results = new HashMap<Object, ResultEntry>();
        }

        return results;
    }
}