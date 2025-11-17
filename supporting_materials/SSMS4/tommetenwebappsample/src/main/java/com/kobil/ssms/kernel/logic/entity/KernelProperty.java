package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;

import jakarta.persistence.Transient;

public interface KernelProperty extends IProperty {

	public int getId();

	public void setFlags(int flags);

	public byte[] getBinaryValue();

	public void setBinaryValue(byte[] binaryValue);

	public String getStrValue();
	public String getGuiValue();

	public void setStrValue(String strValue);

	public void setType(short type);

	public Date getExpiresOn();

	public void setExpiresOn(Date expiresOn);

	@Transient
	public boolean isDecrypted();

	

	/**
	 * When the value to set is null, answer is true to denote the value has been set.
	 * False when the value is already set.
	 * 
	 * @param decryptedBinaryValue
	 * @return true if value could be set, false otherwise.
	 */
	@Transient
	public boolean setDecryptedValuesAndAnswer(final byte[] decryptedBinaryValue);

	public void setSyncFlag(boolean syncFlag);

	public boolean isSyncFlag();
}