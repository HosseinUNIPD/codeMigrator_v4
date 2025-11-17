package com.kobil.ssms.kernel.logic.presentation.jsf;

/**
 * This class represents a result entry. It is composed of the path to the
 * picture and of a short comment.
 * 
 * @author Lucas Satabin
 * 
 * TODO: move to MGT?
 */
public class ResultEntry {

    private String path;

    private String comment;

    private String[] args;

    /**
     * Creates a new result entry.
     * 
     * @param path
     *            path to the picture
     * @param comment
     *            a short comment
     * @param args
     *            the optional arguments for the comment
     */
    public ResultEntry(String path, String comment, String... args) {
        this.path = path;
        this.comment = comment;
        this.args = args;
    }

    /**
     * @return the path
     */
    public String getPath() {
        return path;
    }

    /**
     * @return the comment
     */
    public String getComment() {
        return comment;
    }

    /**
     * @return the args
     */
    public String[] getArgs() {
        return args;
    }

}