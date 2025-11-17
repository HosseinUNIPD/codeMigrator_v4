# Using JWT tokens with AST login process

  

|     |     |
| --- | --- |
| Target release | SSMS 2.8.8 |
| Epic | [![]($iconUrl)<br><br>SSMSMAINT-3](https://documentation.kobil.com/jira/browse/SSMSMAINT-3?src=confmacro) - ( ![]($statusIcon)<br><br> ) |
| Document status | **PARTIALLY DONE** (![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} marks unfinished parts) |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Developers | [Kostiantyn Shcheniatskyi](https://documentation.kobil.com/confluence/display/~k.shcheniatskyi) [Oleksandr Tabakov](https://documentation.kobil.com/confluence/display/~oleksandr.tabakov) |
| QA  |     |

  

# Introduction

The topic at hand was raised by customer requirements to replace usage of the AST pin with biometric functions of mobile devices (fingerprint, face recognition, ...) with a token. The security background is, that an attacker, who is able to retrieve the AST pin stored with the biometric functions, would be able to arbitrarily use / take over the AST device as well as use all other functions that require this PIN for authentication (like easy activation process). The basic idea is to create a token after a successful AST login that can be used to do subsequent AST logins without providing the PIN. 

Besides the concrete use case of the customer, there is also other places, where this kind of mechanism would be required as well. Therefore, it makes sense to extend the mechanism so that the other use cases can be addressed as well. 

The other use cases are:

*   Single Sign On  / delayed login in mPower (see [Protocol for mPower Trusted Web View](/confluence/pages/createpage.action?spaceKey=MPOW&title=Protocol+for+mPower+Trusted+Web+View)): If applications are called from mPower Start Screen, the Login-OTP could be expired already. If multiple applications are called from mPower Start Screen, the first application would already consume the OTP, whereas the (a) token could be presented to all applications (either directly or to the Identity Provider involved, like SAML IDP or Finnova Login page)
    
    *   There are two concrete sub-cases: Login using SAMLc and Login using FCM
    *   There is the general case   
          
        
    
    Details about this use case can be found here [Protocol for mPower Trusted Web View](/confluence/pages/createpage.action?spaceKey=MPOW&title=Protocol+for+mPower+Trusted+Web+View)  
      
    
*   "Extended resume after suspend": Currently, suspend / resume process requires that the http session does not expire, while the device is offline. Replacing resume with a (transparent) AST login using a token would effectively remove this constraint.  Old Redmine Ticket: [#66042](https://kred01.kobil.com/issues/66042)
*   "Stay logged in" use case. Having a token that allows for AST login without providing Pin, would allow for removing the need to enter the Pin in subsequent logins. Token verification could even be bound to additional factors (like geo location is the same, RISKs did not change, ...) later on. 
*   Authentication to SCP Services. 

  

  

> [!NOTE]
> *   [Introduction](#introduction)
> *   [Overview](#overview)
>     *   [Suggested Flow](#suggested-flow)
>         *   [Token request embedded in current login process](#token-request-embedded-in-current-login-process)
>         *   [On demand token request](#on-demand-token-request)
>         *   [Added TLV Tags](#added-tlv-tags)
>     *   [Migros Bank biometric login](#migros-bank-biometric-login)
>     *   [Server side definitions for BIOMETRIC\_LOGIN](#server-side-definitions-for-biometric_login)
> *   [SCP Authentication](#scp-authentication)
>     *   [Current status](#current-status)
>     *   [Considerations for switching to SSMS-issued JWT tokens](#considerations-for-switching-to-ssms-issued-jwt-tokens)

# Overview

The required changes affect the following items:

*   ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"}Token content: 
    *   We need to define a unique format of subject (i.e. userId, deviceId, ecoId or tenantId)   
        **→ Token's sub-field will be formatted with /<tenantName>/<userId>/<deviceId>** This requires that single-tenant SSMS versions already have a tenantId. 
*   ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"}AST-Protocol ([AST Protocol Version 2 Specification](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381)): Depending on the chosen options, 
    *   DEVICE\_SIGNATURE shall be extended so that the mAST-SDK can request tokens by specifying a list of target audiences. 
    *   The new command REQUEST\_TOKEN\_SERVER (Device→SSMS) shall be introduced to allow the mAST-SDK to request tokens on demand after login. Response would be given with JWT\_TOKEN\_SERVER.
    *   Additionally, we need new corresponding commands between Client and Device: REQUEST\_TOKEN\_DEVICE and JWT\_TOKEN\_DEVICE
    *   APP\_STARTUP request needs to be extended so that the mAST-SDK can provide a JWT token instead of the pin.
*   ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"}SSMS ASM needs to be extended so that it 
    *   can create JWT token (either using ASM-CA key or a different key, depending on the algorithms used for signing the token). 
    *   implements the AST-Protocol changes
    *   creates respective ASM reporting entries (token created, APP\_STARTUP verified using token, ...)
    *   to provide policy control regulating which audiences are accepted, which (additional) claims shall be put and what the validity period would be.
*   ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}SSMS needs to be extended to allow that either Deployment process or Gateway itself can obtain tokens. 
    *   Tokens should be issued for gateway identities. 
    *   Tokens are requested by technical components (either gateway instance or deployment server)
    *   Gateway instances shall not have individual technical users / credentials (like for SSMS portal-auth or operators).
    *   Option would be that Deployment server requests initial token and deploys it on Gateways; gateways can get new auth-tokens using refresh-tokens. 
*   ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"}mAST-SDK needs to be extended 
    *   to provide control to the App to request tokens.
    *   to allow the app to receive tokens
    *   It might be required to handle tokens for resume after suspend use case already inside the mAST-SDK, so that the mechanism is independent from how secure the app would handle the token. In this use case, it might be an option to keep the token in memory, as it should anyway become invalid, if the app was stopped.

## ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"}Suggested Flow

*   App instructs the mAST-SDK to request one or more tokens by providing a list of audiences. 
*   mAST-SDK requests JWT tokens from SSMS in the course of DEVICE\_SIGNATUR. This is done with a new and optional TLV TOKEN\_REQUEST containing a list of audiences (i.e. targeted services) separated with ';'. For this case, the audience would be AST\_LOGIN; other audiences could be FCM\_LOGIN; SAML-IDP (optionally one could use the URIs of the target service like [https://fcm.mid.migrosbank.ch/](https://fcm.mid.migrosbank.ch/)...).
*   Alternatively, mAST-SDK requests JWT tokens on demand from SSMS any point in time after login. This is done with a new command REQUEST\_TOKEN that basically contains the same TOKEN\_REQUEST TLV as previously described.
*   SSMS verifies the token requests (audiences) against policies and determines 
    *   that a token for the requested audience is allowed to be created
    *   the validity period of the token
    *   Optional additional claims to be set in the token (e.g. should name be added or not)
    *   (the algorithm to sign the token with; tokens that are always verified by SSMS can use symmetric keys, others should be signed using a private key, most presumably ASM CA private key)
*   SSMS would issue token after successful verification as an additional, optional TLV with TAG.IDENTITY\_TOKEN and value being a list of tokens (in encoded form). Token would be a JWT like (but encoded as <base64>.<base64>.<base64>:  
      
    
    **Sample JWT token**
    
    ```
    {
      "alg": "HS256",
      "typ": "JWT"
    }.{
      "iss": "<SSMS>”
      "sub": "/tenantId/userId/deviceId",
      "iat": 1516239022
      "exp": 1516671022
      "aud": "<Audience>"
    }
    ```
    

*   SSMS would always put a tenantId. The tenantId is considered equal to the ecoId. In single tenant installations, SSMS will by default use the SubjectCN-part of the SSMS-CA certificate. However, this can be overriden in Kernel-AdvancedSettings.
*   The algorithm part of this token is not yet finally defined. However, the general rule is like this: If a token is used to authenticate with external services, PS256 is used (at least async crypto, maybe we can later switch to EC based algorithms). If tokens are internally verified (like SSMS also verifies), we *may* think of using symmetric algorithms or even unstructured tokens. 
*   mAST-SDK provides an event-callback which delivers the tokens to the app (maybe the token for resume after suspend is filtered out here).

### Token request embedded in current login process

![](./attachments/plantuml10034539332122985842.png)

### On demand token request

![](./attachments/plantuml10713148825258702561.png)

### Added TLV Tags

| Name | Code | Type | Optional TLVs |
| --- | --- | --- | --- |
| REQUEST\_TOKENS |     | OCTETSTRING | List of audience strings separated with ';'. Audiences can be URLs |
| TOKENS |     | OCTETSTRING | List of issued JWT tokens (encoded / packed form) of the form <base64>.<base64>.<base64> separated by ';' |

## ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}Migros Bank biometric login

App requests Token from SDK **within login request** with audience "BIOMETRIC\_LOGIN".

If a valid token is available, App performs login with token. Usually, no additional token would be requested here, unless the existing one is about to get invalid. 

If not valid token available, App performs login with PIN and requests token. If successful, the generated token is stored with the biometric function.

  
![](./attachments/plantuml15097969412324804714.png)

## ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}Server side definitions for BIOMETRIC\_LOGIN

Token content is controlled by token policies which are configurable in SSMS (currently (i.e. 30/04/19) token policies are still hard-coded, but UI configuration is the next feature that is implemented with  [SSMSMAINT-53](https://documentation.kobil.com/jira/browse/SSMSMAINT-53) - Getting issue details... STATUS ). The token policy must react to the token matcher "BIOMETRIC\_LOGIN", as SDK would request for this audience. The signing algorithm may be chosen to be RS256 (asymmetric) or HS256 (symmetric). As tokens are provided back to SSMS upon login, the recommendation would be to use HS256, as it leads to smaller tokens and less computational effort. Token validity period can be configured as well. Recommendation would be to have validity in the range of few days up to few weeks.

The content of a recommended token (valid for 5 days, symmetrically signed) would look like (signature is omitted):

> [!NOTE]
> ```
> {
>   "alg": "HS256",
>   "typ": "JWT"
> }.{
>   "iss": "<SSMS>",
>   "sub": "/tenant/userId/deviceId",
>   "aud": "BIOMETRIC_LOGIN",
>   "iat": 1516239022, 
>   "exp": 1516671022
> }
> ```

and in encoded / signed form: 

> [!NOTE]
> ```
> eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.
> eyJpc3MiOiI8U1NNUz4iLCJzdWIiOiIvdGVuYW50L3VzZXJJZC9kZXZpY2VJZCIsImF1ZCI6IkJJT01FVFJJQ19MT0dJTiIsImlhdCI6MTUxNjIzOTAyMiwiZXhwIjoxNTE2NjcxMDIyfQ.
> JPFbf13pbEaap_39XuF6Ceptc6mLBhtpGW0BuEw2bHM
> ```

  

# ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}SCP Authentication

## Current status

Click here to expand...

Client access to the APIs of SCP services ABB, MR, and PS require an access token. In this context clients are mobile apps, as well as the SCP service MGW.

The flow for obtaining an access token is as follows.

*   Client prepares an authorization grant
*   Client signs the authorization grant
*   Client sends the authorization grant to TIS
*   TIS fetches the authentication certificate of client from SSMS
*   TIS verifies the signature of the authorization grant
*   TIS generates an access token and sends it to client

To have this flow also work for Message Gateway, the following workarounds were added.

*   The Message Gateway identities are created in SSMS as 'fake' ASM users
*   The authentication certificate of the Message Gateway identities are added as 'fake' ASM user properties
*   When requesting tokens, Message Gateway uses the 'fake' device id 0 to signal TIS to fetch the certificate form a user property instead of a device property. 

When switching access token generation from TIS to SSMS for mobile app users, a similar alternative for message gateway should be provided. This could be as simple as an basic auth protected http API

Access tokens issued by TIS have the following structure

**Sample JWT token**

```
{
  "alg": "PS256",
  "typ": "JWT"
}.{
  "iss": "arbitrary string configured in deployment server"
  "sub": "ecoId/userId",
  "aud": "arbitrary string configured in deployment server"
  "iat": 1516239022
  "exp": 1516671022
}
```

In the current implementation, SCP services require the following parameters for access token validation.

*   The issuer to be expected
*   The audience to be expected
*   The public key to verify access token signatures (TIS access tokens are signed with asymmetric algorithms to allow decentral verification.)

 Also, SCP services require the subject field to be in the format 

```
    ecoId/userId
```

to perform additional authorization checks, e.g. if this user is allowed to access a certain message, ...

## Considerations for switching to SSMS-issued JWT tokens

If we move from TIS tokens to SSMS tokens, the following items must be clarified

*   Which issuer will SSMS use and how to configure it in the SCP services? 
*   Which audience will SSMS use and how to configure it in the SCP services?
*   Which subject format will SSMS use?  
    → /tenantId/userId/deviceId; whereby the tenantId must be equal to the ecoId
*   Which key will be used by SSMS for signing the access tokens and how to configure the corresponding public key in the SCP services?  
    → This is / will be covered in current design.
*   How will Message Gateway get access tokens?

  

* * *

  

  

  

![](./attachments/KOBIL_LOGO.png)