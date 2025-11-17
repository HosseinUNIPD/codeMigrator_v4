# How to answer audit questions

This How to contains information which may be helpful for answering security audit questions.

  

*   SSMS is using the protocols TLSv1, TLSv1.1 and TLSv1.2 by default. They are used as sslEnabledProtocols by management, services and external services connector. This can be permanently adjusted by changing <SSMS\_HOME>/configutil/server.xml.template (a redeploy is required). TLSv1 is still supported by default because there are still customer who require this old protocol.
*   SSMS rejects HTTP commands like POST, PUT and DELETE if the request is not for SSMS servlets.
*   The HTTP commands GET and HEAD are enabled because they are required by SSMS. The according KOBIL Servlets ensure the correct usage of these methods.
    *   By the way HEAD is GET (but server omits response content). There is neither a way nor a reason to disable HEAD when there is GET. Might even be implicitly used by clients. Two cases:  
        • SSMS application (i.e. webapp-mgt, webapp-svc): We do need POST and GET so it must be allowed to be called; HEAD=GET  
        • Tomcat itself (root-webapp): POST is disabled already. GET is required (error pages, for example). HEAD=GET
        
*   SSMS sets the HTTP header 'Server' to 'SSMS'. No version informations are delivered.
*   ASM USER Pin: sha256(userId|sha256(PIN)); The part sha256(PIN) is transfered by App. It is a requirement that cryptograms of equal pins of the same user are identically in database.
    
*   Portal Auth (Portal-Services)**:** We are not using hashes because we must show the Shared Secret in Gui (requirement). Data is encrypted with AES / CBC / PKCS5PADDING, the Initialization vector is compiled in at SSMS. DB Encryption Key is used as key.
*   Login with Operator credentials: We are not using hashes because the stored keystore must be converted during changing the password (requirement). Data is encrypted with AES / CBC / PKCS5PADDING, the Initialization vector is compiled in at SSMS. DB Encryption Key is used as key.
*   SSMS does not send default content and error pages. SSMS provides own content and error pages.