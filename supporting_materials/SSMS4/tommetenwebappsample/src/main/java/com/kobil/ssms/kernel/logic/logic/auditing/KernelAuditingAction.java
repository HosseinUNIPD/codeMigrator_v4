package com.kobil.ssms.kernel.logic.logic.auditing;

/**
 * Kernel auditing actions. Management actions to be audited.
 * Enumeration values has to be declared in the range of [1 .. 999]
 * Actions named with prefix ADMINISTRATION according to the menu item name
 *  
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
public enum KernelAuditingAction implements AuditingAction {

	SSMSADD(1),
	SSMSASSIGN(2),
	SSMSCHANGEPASSWORDSSMSCA(3),
	SSMSDOWNLOADSSMSCA(4),
	SSMSIMPORT(5),
	SSMSLOCK(6),
	SSMSMODIFY(7),
	SSMSREMOVE(8),
	SSMSRENEW(9),
	SSMSSTARTED(10),		// for future use with subject SSMSNODE, low prio
	SSMSSTOPPED(11),		// for future use with subject SSMSNODE, low prio
	SSMSUNASSIGN(12),
	SSMSUNLOCK(13),
	SSMSACTIVATE(14),
	SSMSDEACTIVATE(15),
	SSMSLOGIN(16),
	SSMSLOGOUT(17),
	SSMSLOGIN_FAILED(18),
	SSMSLOGIN_SOAP(19),
	SSMSLOGOUT_SOAP(20),
	SSMSLOGIN_SOAP_FAILED(21)
;

	int key; 
	
	@Override
	public int getKey() {
		return this.key;
	}
	
	KernelAuditingAction(int key) {
		this.key = key;
	}

}
