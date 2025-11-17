package com.kobil.ssms.kernel.logic.presentation.jsf;

/**
 * 
 * This bean allows to store the anonymous statistics
 * 
 * @author Lucas Satabin
 * 
 * @deprecated move to SOM?
 * 
 */
@Deprecated
public class AnonymousStatInfoObject {

    private String label;

    private long total;

    private long successful;

    private long failed;

    /**
     * Creates a new {@link AnonymousStatInfoObject}.
     * 
     * @param label
     *            the key for the label
     * @param total
     *            all the statistics
     * @param successful
     *            the successful updates
     * @param failed
     *            the failed updates
     */
    public AnonymousStatInfoObject(String label, long total, long successful,
            long failed) {
        super();
        this.label = label;
        this.total = total;
        this.successful = successful;
        this.failed = failed;
    }

    /**
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return the total
     */
    public long getTotal() {
        return total;
    }

    /**
     * @return the successful
     */
    public long getSuccessful() {
        return successful;
    }

    /**
     * @return the failed
     */
    public long getFailed() {
        return failed;
    }

}
