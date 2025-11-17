# IAM / Token features in SSMS

**IAM-based login to SSMS UI**

Access to SSMS UI can be secured using IAM technology. In this case, SSMS operators have to be maintained in the customers identity database. During login, IAM would issue an access token that grants access to SSMS.

  

Details can be found here:

[https://documentation.kobil.com/confluence/display/CDP/SSMS+Login+using+an+Identity+Access+Managementsystem](https://documentation.kobil.com/confluence/display/CDP/SSMS+Login+using+an+Identity+Access+Managementsystem)

  

**IAM-based activation and login via AST**

Activation of Apps and login to Apps via AST can be done by sending an access token instead of an activation code or PIN. The App logs in to IAM, IAM issues a token and sends IAM and sends it back to the App. The App then sends this token to SSMS instead of the activation code or PIN. SSMS verifies this token by using the verification keys, that it also retrieves from IAM by calling the JWKS interface. When the verfication is sucessful, the App is activated or logged in.

  

The login flow is described here:

[https://developer.midentity.one/docs/documentation/methods#kobil-login](https://developer.midentity.one/docs/documentation/methods#kobil-login)

  

The JWKS endpoint can be found here:

[https://developer.midentity.one/docs/documentation/architecture](https://developer.midentity.one/docs/documentation/architecture)

  

**Token issued by SSMS**

During App startup, SSMS can issue token, when requested by the App. The token is issued when the App login was successful.

  

Details can be found here:

[https://documentation.kobil.com/confluence/pages/viewpage.action?spaceKey=SSMS&title=Using+JWT+tokens+with+AST+login+process](https://documentation.kobil.com/confluence/pages/viewpage.action?spaceKey=SSMS&title=Using+JWT+tokens+with+AST+login+process)

[https://documentation.kobil.com/jira/browse/MUL-1000](https://documentation.kobil.com/jira/browse/MUL-1000)