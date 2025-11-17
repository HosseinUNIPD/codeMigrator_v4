package com.kobil.ssms.kernel.entity;

import javax.persistence.Transient;

public interface IProperty {

	public short getType();
	public int getFlags();

	@Transient
	public byte[] getDecryptedBinaryValue();
}
