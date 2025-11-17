package com.kobil.ssms.kernel.logic.logic.codec.tlv;

import com.kobil.ssms.codec.asn1.profiles.SignedObjectTLV;

public class TagRegistry {
	public static void registerTags() {
		new SignedObjectTLV();
	}
}
