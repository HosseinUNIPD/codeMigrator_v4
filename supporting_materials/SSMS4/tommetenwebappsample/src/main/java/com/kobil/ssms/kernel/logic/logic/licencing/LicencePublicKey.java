package com.kobil.ssms.kernel.logic.logic.licencing;

/**
 * 
 * @author Christian Valentin
 * 
 * this class holds the public key to verify 
 * the licence signature.
 * This class will be removed later when the key will be stored
 * distributed and obfuscated.
 *
 */
public final class LicencePublicKey {

	private LicencePublicKey() {
	}
	
	// test key for work space tests
	public static final String base64EncodedPubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEArIzvmYRDwheDZbXfFk0Vh0o3ZSC5nFpVdFLykErqt7x2Vyd6s1sISgsQEHEKedOZMVxiK4xT+G/dOMjh+euwbAx/lLuzGiPxBvyY0psLhgolf7biTx99zkUfri7I175weCAKseaHsvCy/Jo9zR1Zw3tP99KhY4Ib68RaNf0Xqf30NmxQpFY8UbuY7CSwKy+0Nb0/Q95QEheCQwy1iP0tI7PJyUvBicOKeeBl3dJc1bxT5DQnaofnRaW1ew5liEBm9lMDSgQjWm4DDcSqyzMH62089DWbNcYGHjp4ZzZeDTDV4+GKQ+UM3QGlGevlvisJrkIt3YbnqBw9q75GwRzsqQIDAQAB";
	
	// production key kobil
	public static final String base64EncodedProductionRootPublicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAyrQgJ1W6r/lree3MBEZ+MOta7cx7ZtFFl+S6QeJyO//QJBVeIrOPcfkHpS13xhDKN1cHNySp0HvTRu7nsE8YL/0ny7HesBc6+/RT6J4P0xj28tZogygOC3tv0Mn1IVBAXRAtuhlN/Oqr8auyPHKduYgUqYcO7j06qSpFGdIBQX65ctf8YvUkOThRV8eqo3cxxk4959E1KyozDthHg2Ortcg3zBVy9FLNYypvpQOaidfa6+n+6CLnVCIgdX3qXPGtVwESoI+6h6g7paQlWcC17iG6FXTqFClJl7fdNGTLryBk3U4qEYrXRIrExoHIwZvXR4RAes81wh7gIWn11j2v9QIDAQAB";
}
