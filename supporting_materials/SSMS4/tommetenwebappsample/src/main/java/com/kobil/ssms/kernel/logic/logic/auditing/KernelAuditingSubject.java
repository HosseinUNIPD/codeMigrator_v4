package com.kobil.ssms.kernel.logic.logic.auditing;

/**
 * Kernel auditing subjects. Management items to be audited.
 * Enumeration values has to be declared in the range of [1 .. 999]
 * 
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
public enum KernelAuditingSubject implements AuditingSubject {

	SSMSADVANCEDSETTINGS(1),
	SSMSGROUP(2),
	SSMSLICENCE(3),
	SSMSOPERATOR(4),
	SSMSPORTALSERVICE(5),
	SSMSNODE(6),			// add for future auditing of startup and stopping (low prio)
	SSMSROLE(7),
	SSMSROLEPERMISSION(8),
	SSMSTEXTRESOURCE(9),
	SSMSUSER(10),
	SSMSUSERGROUP(11),
	SSMSUSERROLE(12),
	SSMSX509CERTIFICATE(13),
	SSMSTENANT(14),
	SSMSCVCERTIFICATE(15),
	SSMSEVENTREQUEST(16),
	SSMSSTORAGEPERIOD(17);

	int key; 
	
	public int getKey() {
		return this.key;
	}
	
	KernelAuditingSubject(int key) {
		this.key = key;
	}

}
