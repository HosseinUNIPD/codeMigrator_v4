package com.kobil.ssms.kernel.logic.entity;

import jakarta.persistence.Transient;

public interface IProperty {

	public short getType();
	public int getFlags();

	@Transient
	public byte[] getDecryptedBinaryValue();
}
