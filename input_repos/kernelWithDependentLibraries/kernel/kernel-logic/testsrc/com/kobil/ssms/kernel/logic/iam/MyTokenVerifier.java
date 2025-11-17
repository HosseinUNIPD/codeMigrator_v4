package com.kobil.ssms.kernel.logic.iam;

import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kobil.ssms.kernel.logic.permission.VerifyLoginResult.ErrorCode;
import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.oauth2.sdk.token.AccessToken;
import com.nimbusds.oauth2.sdk.util.JWTClaimsSetUtils;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;

public class MyTokenVerifier extends TokenVerifier {

	private boolean throwExceptionDuringParsingAccessToken;
	private boolean throwExceptionDuringParsingIdentityToken;

	public JWTClaimsSet validateAccessToken(String tenantId, AccessToken accessToken) throws IamException {
		if (throwExceptionDuringParsingAccessToken) {
			throw new IamException(ErrorCode.IAM_VERIFY_ACCESS_TOKEN);
		}

		// The returned JWTClaimsSet will not be handled by SSMS except be logged, therefore it can be empty here. 
		Map<String, List<String>> params = new HashMap();
		JWTClaimsSet jwtClaimsSet = JWTClaimsSetUtils.toJWTClaimsSet(params);
		return jwtClaimsSet; 
	}

	public IDTokenClaimsSet validateIdentityToken(String tenantId, JWT identityToken) throws IamException {
		if (throwExceptionDuringParsingIdentityToken) {
			throw new IamException(ErrorCode.IAM_VERIFY_IDENTITY_TOKEN);
		}

		JWTClaimsSet jwtClaimsSet;
		try {
			jwtClaimsSet = identityToken.getJWTClaimsSet();
			return new IDTokenClaimsSet(jwtClaimsSet);
		} catch (ParseException | com.nimbusds.oauth2.sdk.ParseException e) {
			throw new RuntimeException(e);
		}
	}

	public void setThrowExceptionDuringParsingAccessToken(boolean throwExceptionDuringParsingAccessToken) {
		this.throwExceptionDuringParsingAccessToken = throwExceptionDuringParsingAccessToken;
	}

	public void setThrowExceptionDuringParsingIdentityToken(boolean throwExceptionDuringParsingIdentityToken) {
		this.throwExceptionDuringParsingIdentityToken = throwExceptionDuringParsingIdentityToken;
	}
}
