package com.kobil.ssms.kernel.logic.logic.permission;

import java.io.Serializable;

import jakarta.enterprise.context.SessionScoped;

/**
 * Contains a flag which indicates whether login date and auditing shall be updated or not.
 * When SessionTimeoutFilter was crossed this is disabled. When regular login is done, SessionTimeoutFilter
 * is not crossed and the login date in DB is updated and audited.
 * 
 *  This was needed because of a bug in IE 11 which creates sometimes request with new session ID when the
 *  trinidad calendar is used in SSMS GUI which results in log in again, updating the last login date and
 *  writing a login auditing. The update of last login date and auditing shall be done only when a real
 *  login was done. 
 * 
 * @author Roman Trenda
 *
 */
@SessionScoped
public class UpdateLoginDate implements Serializable {
	private static final long serialVersionUID = -2238851353642224394L;

	boolean updateLoginDate = true;

	public boolean isUpdateLoginDate() {
		return updateLoginDate;
	}

	public void setUpdateLoginDate(boolean updateLoginDate) {
		this.updateLoginDate = updateLoginDate;
	}
}
