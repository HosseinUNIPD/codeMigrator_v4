# Synchronize credit card aliases between migrosonline and SSMS MBPS module

|     |     |
| --- | --- |
| Target release | SSMS 2.12, SSMS 3.x |
| Epic |     |
| Document status | **IN PROGRESS** |
| Document owner | [Joachim Frank](https://documentation.kobil.com/confluence/display/~joachim.frank)  |
| Designer | [Joachim Frank](https://documentation.kobil.com/confluence/display/~joachim.frank)  |
| Developers | [Joachim Frank](https://documentation.kobil.com/confluence/display/~joachim.frank) |
| QA  | [Nicholas Bergmann](https://documentation.kobil.com/confluence/display/~nicholas.bergmann) |

Migrosonline is responsible for online shops in Migros Genossenschafts Bund (MGB). They already support that users can add credit cards to do their payment (upfront as well as during checkout). This leads to credit card aliases to the actual card. Adding the same credit card in migrosonline and instore app (managed by SSMS / MBPS) leads to the same alias. 

There is also an app for migrosonline. This app is currently merged with the instore app. 

MGB wants to unify alias creation. I.e. a user, who created an alias in the instore App, shall automatically be able to use it in migrosonline as well and vice versa. Synchronization from MBPS to migrosonline has already been done. The opposite direction requires API change in MBPS module. I.e. alias plus additional meta data shall be added to MBPS database in order to create a KOBIL-internal ID that is then put into the app's wallet. 

## Alias creation instore app (current flow)

This sequence diagram shows, how credit card alias and KOBIL-internal ID are *currently* handled inside the app. ![](./attachments/plantuml5561958616482060624.png)

## Suggested Flow

Basic idea is to offer an API that allows to store credit card alias in MBPS module. This will also create KOBIL-internal ID for the payment method. The method is added to the user's wallet like in the current flow. 

The credit card alias shall not be processed inside the app but exchanged back-end to back-end. We assume a back-end service "Migrosonline service" that will call SSMS API to store aliases. 

Aliases are stored in the context of an App that is bound to a specific user. This is expressed by (userId, deviceId).

Please note: In order to access REST API of MBPS KOBIL-Pay, SDK needs to be freshly logged in. This will yield a LoginOTP that the app presents to REST API in order to authenticate. LoginOTP can timeout. 

  
![](./attachments/plantuml9307732142382938346.png)

## Estimation

*   [Joachim Frank](https://documentation.kobil.com/confluence/display/~joachim.frank) for implementation and testing: 7 PT
*   [Dirk Michel](https://documentation.kobil.com/confluence/display/~dirk.michel) PM + Release + Coordination + intermediate SNAPSHOTs as required + Analysis

## Alternatives

KOBIL can offer the function to store a credit card alias to MBPS module alternatively on following APIs:

*   SSMS MBPS Services-SOAP. Authentication can be done using "portal auth" mechanism (basic auth). Authorization is not supported. 
*   SSMS MBPS Services-REST.  Authentication can be done using "portal auth" mechanism (basic auth). Authorization is not supported. 

Flow control can also be reverted: Instead of an external service calling SSMS MBPS module to add a credit card alias, the app could trigger SSMS MBPS, which in turn would fetch alias from remote back-end (migrosonline service). This would require an ID that is provided by the App to SSMS MBPS and then used to fetch the credit card alias from migrosonline service. User and App (userId, deviceId) context would then be implicitly given by means of the current AST session.

  

**Note: In the telco with the customer it was mentioned that there is (or will be) another version of the Datatrans-alias (called "Alias2"). Currently MBPS supports only the original alias-version, which has a maximum length of 32 characters!**