# Notes on Shared-Schema Multi-Tenancy Architecture

# Motivation

As defined in [SSMS Multi-Tenancy (discriminator approach based on SSMS 2.8)](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=11371202), we want to implement a different approach to multi tenancy than was done with SSMS 2.7. 

The document at hand shall provide some ideas on the architecture and technical implementations. It mixes in a primer on the SSMS architecture. Starting from this, we could derive an architecture document later. 

# SSMS Build Toolchain

SSMS build management is based on maven for defining the dependencies, compiling and running automated unit and IT tests. Release process (actually the process to create a release candidate) is also based on maven.

Secondly, all maven artifacts are automatically build, tested and measured on the Continuous Integration Platform Jenkins: [http://192.168.1.5:8080/jenkins/](http://192.168.1.5:8080/jenkins/). 

*   MS7 and MS8 branches are still covered on the old jenkins installation, the one at hand is used for SSMS 2.8
*   SSMS-2\_8 view contains all modules and libraries of SSMS 2.8 release branch and runs UnitTests only. Build is triggered with each commit to the SVN
*   SSMS-2\_8-IT contains the same modules but also runs the IT tests. Builds are triggered based on a schedule (overnight, interleaving days) because of resource requirements and capacity. 
*   The same structure is provided for "-TRUNK" to run the SVN TRUNK versions. 

Finally, all artifacts that are build on Jenkins as well as during Release Candidate builds are published to Nexus: [http://fs.flexsecure.local:8080/nexus/index.html#view-repositories](http://fs.flexsecure.local:8080/nexus/index.html#view-repositories) 

*   The pre-release repository holds all release candidate artifacts that are build during "mvn release" process. The policy of this artifactory does not allow updating an already existing artifact with the same version. It ensures that a "thing" in a given version is always the same and cannot change. 
*   The snapshot repository holds all SNAPSHOT builds of Jenkins. I.e. each time Jenkins successfully builds an artifact, it is published here. This artifactory allows for overwriting existing versions, timestamp mechanism of SNAPSHOT builds ensure that there are no collisions. 
*   Most of the other repositories are proxies for external repositories (mavencentral, ...). Each time a dependency is fetched from an external repository, this is done via such proxies. This ensures that all external dependencies are stored as a copy on our own artifactory. (If the world around KOBIL Darmstadt / Worms and its internet connection explodes, we can still build each version that has ever been put...)

We use Redmine for tracking various aspects of development and projects. (We are currently migrating to Confluence / Jira). 

*   Please make sure to put revisions to your tickets, when you commit. 
*   Please make sure to book your times ![_smile_](./attachments/_smile_.svg){:height="16px" width="16px"}

# SSMS Layers

## Web Apps

SSMS is divided into two web apps (ssms-mgt.war and ssms-svc.war). The SSMS Configuration Utility (CU) composes the web apps during deployment by merging the configured modules (their jars, resources, etc.) as well as dependent libraries into the two templates [http://svn.flexsecure.local/svn/ssms/trunk/webapp-mgt/](http://svn.flexsecure.local/svn/ssms/trunk/webapp-mgt/) and [http://svn.flexsecure.local/svn/ssms/trunk/webapp-svc/](http://svn.flexsecure.local/svn/ssms/trunk/webapp-svc/) .

The composed web apps are then deployed into the tomcat that is installed in the SSMS installation folder. (Either one of the web apps or both get installed depending on the configuration made in CU). 

When running SSMS in the Eclipse IDE, the composition of the web apps is not done by the CU but by maven (or more specifically by the eclipse project configuration derived from maven). This is the reason, why you need to un-comment the module dependencies in webapp-mgt/pom.xml and webapp-svc/pom.xml, respectively. 

Please note that modules usually do not bring dependent libraries except for kernel (which in ideal case brings all). More details are described in the modules Section below. 

## Modules

Modules are laid out as maven multi-modules. 

Example:

kernel  
→ kernel-logic  
→ kernel-mgt  
→ kernel-svc  
→ kernel-module

(There might be other sub-modulesfor demo portals, tools, ..., however the four above are the main modules). 

*   A "-logic" module contains code that is required for both mgt- and svc-nodes. This includes common functionality ("logic") as well as the database layers. 
*   The "-mgt" and "-svc" modules contain the code that is required for mgt- and svc-nodes exclusively. They contain the b2b layer (like SOAP API, UI, ...) as well as logic that is only to be used in either node type. 
*   The "-module" module contains no code but the maven configuration that builds an SSMS module ".mif"-file from the other modules and possible dependencies. Main aspect here is the usage of the assembly plugin to control, what comes into the "mif". 

All Modules have the special "ssms" module as parent. The ssms module has the following purpose:

*   It defines the build life-cycle for each module including the dependency management for all mvn plugins. 
*   It manages the library and framework dependencies for all modules (with few exceptions maybe) ensuring that all modules use the same version of a dependency. 
*   It defines the module structure (like source code folders, testdata folders, ...)

  

[Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) Logic-Layer (Application Scoped Bean). 

  

UnitTests and ITTests. Configuration of it test databases / Wiki-Link.

  

[Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) Provide definition of filters in SOAP

  

[Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) Describe release / branch strategy

# CDI

SSMS heavily uses Context and Dependency Injection at various places. More specifically, we are using the [WELD](http://weld.cdi-spec.org/) implementation of CDI spec that is maintained by the JBoss team. SSMS currently uses a rather old version, namely 2.1.2.Final, of WELD, which is implementing [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) TODO

*   It is important that only one (managed) EntityManager is used per request, otherwise you could end up with a deadlock, because two database connections are used. 

# Certificates and Crypto

The crypto slides can be found here: [https://kred01.kobil.com/attachments/download/50549/Crypto.pptx](https://kred01.kobil.com/attachments/download/50549/Crypto.pptx)

SSMS is using crypto primitives in many places. Here is an outline: 

|     | Comment | sym. encryption | asym. encryption | message authentication code | cryptographic hash functions | asym. signature | X.509 Certificates |
| --- | --- | --- | --- | --- | --- | --- | --- |
| DB-Encryption | Some database fields are encrypted. The symmetric encryption key is generated, when installing the SSMS | AES/CBC/PKCSPADDING |     |     |     |     |     |
| SSMS-CA | The SSMS-CA is created by KOBIL project team. It is issued from KOBIL-ROOT-CA. Usually, customers create a certification signing request, when installing SSMS, provide the CSR to KOBIL, KOBIL creates the SSMS-CA accordingly and sends it back together with a license (which is bound to the SSMS-CA). In Test installations, one can chose to use the pre-bundled SSMS Test CA, instead. |     |     |     | SHA1 (old), SHA-256 (new) | RSA-2048 | Intermediate CA profile. SubjectCN is usually the customer's name. |
| Operator Certificates | Are used by administrators, when accessing SSMS in the course of SSL Client Authentication. Operator certificates are issued by SSMS-CA (SSMS Administration view or CU). |     |     |     | SHA1 (old), SHA-256 (new) | RSA-2048 |     |
| SSL / TLS (Server Authentication) | This is a mandatory feature of SSL. SSL Server Certificates are created from the SSMS-CA usually in the CU (one certificate for 8443, 8445 and 443). | AES (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | RSA-2048 (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | SHA1 (old), SHA-256 (new) (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | RSA-2048 (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | SSL-Server-Certificate template; SubjectCN must match the server's full qualified host name (FQHN). If ip addresses are used, they must be put in AlternativeSubjectDN. Extended key usage denotes SSL Server. |
| SSL / TLS Client Authentication | This is optionally used, when accessing SSMS-MGT UI or SOAP. Clients (Browser or SOAP-Client) present their Operator Certificate so that SSMS can authenticate them. | AES (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | RSA-2048 (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | SHA1 (old), SHA-256 (new) (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | RSA-2048 (depends on CIPHER\_SPEC that is negotiated between SSL client and server during handshakre) | SSL-Client-Certificate template. Common name is the operator name. Extended key usage denotes SSL Client. |
| ASM CA / ASM HW CA | These Certificate Authorities issue certificates for virtual or hardware mAST devices. The CAs (private keys + certificates) are created, when using ASM module for the first time. The certificates are issued by SSMS-CA |     |     |     | SHA1 (old), SHA-256 (new) | RSA-2048 | Intemerdiate CA certificate template. SubjectCN is ASM-CA or ASM-HW-CA. |
| mAST Client Certificate | Each mAST client has a certificate. Virtual clients (pure software) receive their certificate during AppBinding call. They are issued by ASM-CA. Hardware clients provide their certificate during Activation call. Optionally, SSMS replaces certificates of hardware clients with a new certificate issued by ASM-HW-CA. |     |     |     | SHA1 (old), SHA-256 (new) | RSA-2048 | ASM-CA and ASM-HW-CA create certificate with userLoginId as SubjectCN. |
| mAST protocol | Involves ASM-CA or ASM-HW-CA and mAST-Device Certificate to mutually authenticate and securely exchange a symmetric session key. | AES-256 / CTR mode / NoPadding<br><br>derivate of symmetric session key is used to encrypt payload | RSA-2048<br><br>exchange symmetric session key | CMAC-AES<br><br>derivate of symmetric session key is used to encrypt payload | SHA-256<br><br>Part of transaction signatures and authentication of mAST device | RSA-2048<br><br>Part of transaction signatures and authenticate of mAST device | ASM-CA, ASM-HW-CA, mAST client certificate |

  

## SSL / TLS Protocol

There is many, many resources about this. I quickly googled this one: [https://www.ibm.com/support/knowledgecenter/en/SSFKSJ\_7.1.0/com.ibm.mq.doc/sy10660\_.htm](https://www.ibm.com/support/knowledgecenter/en/SSFKSJ_7.1.0/com.ibm.mq.doc/sy10660_.htm)    

Please note that SSL-CLIENT-AUTHENTICATION is a variation of the standard scheme, in which the client also presents its own certificate and authenticates using its own private key. 

  

# Log in to SSMS in multi-tenancy of SSMS MS8 (old)

This wiki describes, how log in has been done in SSMS MS8: [https://kred01.kobil.com/projects/ssms/wiki/Login\_to\_SSMS#Setting-the-tenant](https://kred01.kobil.com/projects/ssms/wiki/Login_to_SSMS#Setting-the-tenant)

# Certificate Hierarchy

## Current approach (Single-Tenant, SSMS 2.6, 2.8)

![](./attachments/image2018-12-23_11-13-52.png)

## Original approach for SSMS 2.7 (not implemented / not feasible without changes on the SDK / App side)

Hierarchy

![](./attachments/image2018-12-23_11-16-17.png)

**Problems of this approach: ** 

*   Path to ASM-CA of (sub-) tenants too long. 
*   Required changing clients to allow for one more certificate in the trust chain of sdk\_config.xml

## Approach implemented with SSMS 2.7

![](./attachments/image2018-12-23_11-19-54.png)

Pros:

*   One SSMS-CA requiring one license-file issued by KOBIL Systems. (Extend of the license affects the whole system including all tenants)
*   Depth of certification path stays the same (→ no changes on client side).