package com.kobil.ssms.kernel.presentation.jsf.common;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import org.apache.myfaces.trinidad.context.RequestContext;

/**
 * This simple bean is only used to determine if we have to continue the action
 * or cancel it.
 * 
 * @author Lucas Satabin
 * 
 */
@Named("confirmationBean")
@ApplicationScoped
public class ConfirmationBean {

    public static final String CANCEL = "cancel";
    public static final String CONTINUE = "continue";
    public static final String OK = "ok";
    public static final String NO = "no";
    public static final String YES_ALL = "yesAll";

    /**
     * Action called when cancel is pressed.
     * 
     * @return {@link ConfirmationBean#CANCEL}
     */
    public String cancel() {
        RequestContext.getCurrentInstance().returnFromDialog(CANCEL, null);
        return CANCEL;
    }

    /**
     * Action called when ok is pressed.
     * 
     * @return {@link ConfirmationBean#OK}
     */
    public String ok() {
        RequestContext.getCurrentInstance().returnFromDialog(OK, null);
        return OK;
    }

    /**
     * Action called when no is pressed.
     * 
     * @return {@link ConfirmationBean#NO}
     */
    public String no() {
        RequestContext.getCurrentInstance().returnFromDialog(NO, null);
        return NO;
    }

    /**
     * Action called when yes to all is pressed.
     * 
     * @return {@link ConfirmationBean#YES_ALL}
     */
    public String yesAll() {
        RequestContext.getCurrentInstance().returnFromDialog(YES_ALL, null);
        return YES_ALL;
    }

    /**
     * Action called when continue is pressed.
     * 
     * @return {@link ConfirmationBean#YES_ALL}
     */
    public String continueAction() {
        RequestContext.getCurrentInstance().returnFromDialog(CONTINUE, null);
        return CONTINUE;
    }
}
