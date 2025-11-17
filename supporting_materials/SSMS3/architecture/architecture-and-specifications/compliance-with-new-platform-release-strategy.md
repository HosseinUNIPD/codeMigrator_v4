# Compliance with new Platform Release Strategy

*   [Versioning](#versioning)
    *   [SSMS](#ssms)
    *   [Microservices](#microservices)
*   [Automatic Deployment of SSMS](#automatic-deployment-of-ssms)
    *   [Automated SSMS Builds](#automated-ssms-builds)
    *   [SSMS in Docker](#ssms-in-docker)
    *   [Configuration Utility](#configuration-utility)
    *   [Automated Configuration](#automated-configuration)
        *   [Scenarios:](#scenarios)
    *   [Configuration File Format](#configuration-file-format)
    *   [SSMS in Kubernetes](#ssms-in-kubernetes)
*   [System Tests (formally KTU)](#system-tests-formally-ktu)
    *   [Existing KTU Tests](#existing-ktu-tests)
    *   [Using the new System Testing Framework for SSMS System Tests](#using-the-new-system-testing-framework-for-ssms-system-tests)
    *   [Deployment Tool](#deployment-tool)
    *   [gRPC SDK Wrapper](#grpc-sdk-wrapper)
*   [Rewrite MassTestTool (optional)](#rewrite-masstesttool-optional)
    *   [Current Situation](#current-situation)
*   [Tasks](#tasks)
*   [Documentation](#documentation)

# Versioning

## SSMS

Moving SSMS to git and GitLab, including it's CI would be a nice-to-have. The [Partition Router](https://gitlab.kobil.com/SSMS/partition-router) is a Git project but uses the [maven-release-plugin](https://maven.apache.org/maven-release/maven-release-plugin/) for releases, and this could be a viable strategy for SSMS going forward.

## Microservices

Already on GitLab.

# Automatic Deployment of SSMS

| Key | Summary | Updated | Assignee | P   | Status | Resolution |
| --- | --- | --- | --- | --- | --- | --- |
| [SSMSST-98](https://documentation.kobil.com/jira/browse/SSMSST-98?src=confmacro) | [Etcd.get() does not return Optional<ByteSequence> when key is not found, but throws](https://documentation.kobil.com/jira/browse/SSMSST-98?src=confmacro) | Sep 17, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-81](https://documentation.kobil.com/jira/browse/SSMSST-81?src=confmacro) | [Onboarding Developers to the Project](https://documentation.kobil.com/jira/browse/SSMSST-81?src=confmacro) | Sep 13, 2019 | Unassigned | ![High](https://documentation.kobil.com/jira/images/icons/priorities/high.svg) | Closed | Done |
| [SSMSST-65](https://documentation.kobil.com/jira/browse/SSMSST-65?src=confmacro) | [Repo and CI setup](https://documentation.kobil.com/jira/browse/SSMSST-65?src=confmacro) | Oct 18, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-62](https://documentation.kobil.com/jira/browse/SSMSST-62?src=confmacro) | [Kubernetes JGroups Multicast setup](https://documentation.kobil.com/jira/browse/SSMSST-62?src=confmacro) | Oct 16, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-34](https://documentation.kobil.com/jira/browse/SSMSST-34?src=confmacro) | [Test Automated Cluster Deploy](https://documentation.kobil.com/jira/browse/SSMSST-34?src=confmacro) | Oct 16, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-33](https://documentation.kobil.com/jira/browse/SSMSST-33?src=confmacro) | [Test Automated Single Node Deploy](https://documentation.kobil.com/jira/browse/SSMSST-33?src=confmacro) | Oct 16, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-32](https://documentation.kobil.com/jira/browse/SSMSST-32?src=confmacro) | [CU and SSMS NodeID handling in Docker/Kubernetes](https://documentation.kobil.com/jira/browse/SSMSST-32?src=confmacro) | Oct 18, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-21](https://documentation.kobil.com/jira/browse/SSMSST-21?src=confmacro) | [SSMS in Kubernetes](https://documentation.kobil.com/jira/browse/SSMSST-21?src=confmacro) | Apr 03, 2020 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-20](https://documentation.kobil.com/jira/browse/SSMSST-20?src=confmacro) | [Dockerfile for SSMS](https://documentation.kobil.com/jira/browse/SSMSST-20?src=confmacro) | Oct 16, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-17](https://documentation.kobil.com/jira/browse/SSMSST-17?src=confmacro) | [CU deployment setup step with metaconfig and CU artifacts](https://documentation.kobil.com/jira/browse/SSMSST-17?src=confmacro) | Aug 07, 2020 | David Sere | ![High](https://documentation.kobil.com/jira/images/icons/priorities/high.svg) | Closed | Done |
| [SSMSST-16](https://documentation.kobil.com/jira/browse/SSMSST-16?src=confmacro) | [CU module setup step with metaconfig](https://documentation.kobil.com/jira/browse/SSMSST-16?src=confmacro) | Oct 18, 2019 | Osman Kaplan | ![High](https://documentation.kobil.com/jira/images/icons/priorities/high.svg) | Closed | Done |
| [SSMSST-15](https://documentation.kobil.com/jira/browse/SSMSST-15?src=confmacro) | [CU connection setup step with metaconfig](https://documentation.kobil.com/jira/browse/SSMSST-15?src=confmacro) | Sep 11, 2019 | David Sere | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-14](https://documentation.kobil.com/jira/browse/SSMSST-14?src=confmacro) | [CU certificate setup step with metaconfig](https://documentation.kobil.com/jira/browse/SSMSST-14?src=confmacro) | Sep 17, 2019 | Dmitro Yakovenko \[X\] | ![High](https://documentation.kobil.com/jira/images/icons/priorities/high.svg) | Closed | Done |
| [SSMSST-13](https://documentation.kobil.com/jira/browse/SSMSST-13?src=confmacro) | [CU database setup step with etcd metaconfig](https://documentation.kobil.com/jira/browse/SSMSST-13?src=confmacro) | Nov 04, 2019 | Johannes Leupold | ![High](https://documentation.kobil.com/jira/images/icons/priorities/high.svg) | Closed | Done |
| [SSMSST-12](https://documentation.kobil.com/jira/browse/SSMSST-12?src=confmacro) | [CU to start in configuration mode vs. standard start](https://documentation.kobil.com/jira/browse/SSMSST-12?src=confmacro) | Oct 18, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-10](https://documentation.kobil.com/jira/browse/SSMSST-10?src=confmacro) | [CU to fetch local and remote artifacts based on URI](https://documentation.kobil.com/jira/browse/SSMSST-10?src=confmacro) | Oct 18, 2019 | David Sere | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-9](https://documentation.kobil.com/jira/browse/SSMSST-9?src=confmacro) | [CU needs to setup and teardown Tomcat/CDI](https://documentation.kobil.com/jira/browse/SSMSST-9?src=confmacro) | Sep 09, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-8](https://documentation.kobil.com/jira/browse/SSMSST-8?src=confmacro) | [CU starts SSMS using ProcessBuilder when containerized](https://documentation.kobil.com/jira/browse/SSMSST-8?src=confmacro) | Oct 11, 2019 | Burak Tuncel | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-7](https://documentation.kobil.com/jira/browse/SSMSST-7?src=confmacro) | [Logically separate CU configuration from deployment](https://documentation.kobil.com/jira/browse/SSMSST-7?src=confmacro) | Oct 11, 2019 | Johannes Leupold | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-6](https://documentation.kobil.com/jira/browse/SSMSST-6?src=confmacro) | [Refactor CU Logic to work outside CDI](https://documentation.kobil.com/jira/browse/SSMSST-6?src=confmacro) | Oct 18, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |

Showing 20 out of [22 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project+%3D+SSMSST+AND+%22Epic+Link%22+%3DSSMSST-51++&src=confmacro)

  

> [!INFO]
> You can find the handover presentation attached to this document, here: [SSMS Automated Deployments.pptx](https://documentation.kobil.com/confluence/download/attachments/25756065/SSMS%20Automated%20Deployments.pptx?version=1&modificationDate=1566995564000&api=v2)

## Automated SSMS Builds

In very general terms, the envisioned system for automated tests will be able to execute versioned sets of tests against well-defined environments, whatever those might be single SSMS nodes, a partitioned SSMS cluster or a mesh of microservices, all with different operating systems and potentially other parameters. To this end, it is indispensable that all parts of such an environment be built in an automated fashion and that deployments can be automated. SSMS is no exemption to this requirement.

## SSMS in Docker

Running SSMS in Docker is already possible at the time of this writing, but setting up images is a manual process because the configuration of SSMS is a manual process. The InstallAnywhere installation can be automated using an answers file, and this can be included in a Dockerfile. Containerization support (via *UseCGroupMemoryLimitForHeap*) was limited and hidden behind the *UnlockExperimentalVMOptions* flag. Fortunately, both Oracle and OpenJDK backported containerization improvements from Java 10 in update 191. Therefore, the only limitation presently is the Configuration Utility.

## Configuration Utility

The CU is the main limiting factor for automated deployments of SSMS since, as it is currently designed, it is a 100% manual process. The configuration process goes through the following steps sequentially:

| Step | Activities | Notes |
| --- | --- | --- |
| (1) Set-up | *   Setup password and port of CU<br>*   Import reference `config.xml`  | Importing reference configurations probably needs to be supported by whatever process we propose since AFAIK it's the only way of joining a cluster. For convenience, this should be updated to either support remote files or to have the config.xml embedded into the overall configuration file that is consumed by CU. |
| (2) Database | *   Config<br>    *   Database Type<br>    *   Use direct JDBC URL<br>    *   Database Name<br>    *   Server name/ IP-address<br>    *   Port<br>    *   Additional URL Parameters<br>    *   JPA/Hibernate Properties<br>*   Users<br>    *   Management Credentials<br>    *   Services Credentials<br>*   Test Connections<br>*   Create Schema<br>*   Import Database driver | This step triggers DB schema creation. |
| (3) Certificates | *   Create Issuer Certificates<br>*   Create Superadmin Certificate | This step writes certificates to the database. |
| (4) Connections | *   Node Settings<br>    *   NodeID<br>    *   Enable node<br>    *   Management Services<br>    *   External SSMS DNS name/ IP<br>    *   Internal SSMS DNS name/ IP<br>    *   Cluster Network LAN-Adapter<br>    *   Save as Reference<br>    *   Resources Scalability Factor<br>    *   SSMS's Maximum Memory Allocation Pool Size (in MB)<br>*   Connection Options<br>    *   Tomcat<br>        *   AJP enabled<br>        *   AJP Port<br>        *   Cypher suites<br>        *   Session Cookie Path Enabled<br>        *   Session Cookie Path<br>        *   URL Encoding<br>    *   Management<br>        *   Context Name<br>        *   Port<br>    *   Services<br>        *   Context Name<br>        *   Port<br>    *   External Services (AST)<br>        *   Port<br>        *   Secure Port | This step will populate the server.xml.template and generate the actual server.xml file |
| (5) Modules | *   Deploy/Install Modules | This step triggers db schema updates for all installed and deployed modules (in case they are required) |
| (6) Deploy | *   Generate Key Stores<br>*   Upload Key Stores<br>*   Deploy SSMS<br>*   Show Cluster Members<br>*   Start/Stop | This step generates files on disk and runs a permissions script. |
| (6b) Advanced Settings | *   Log Level<br>*   Rows Per Page<br>*   Table Maximum Length<br>*   Additional Loggers<br>*   Server Time Zone<br>*   Cluster Registration Port<br>*   Cluster Communication Port<br>*   Active MQServer Port<br>*   Cluster Name<br>*   Cluster Response Timeout<br>*   Cluster Startup Retry Delay<br>*   Allow To Change User ID<br>*   Maximum Users In Auto Group<br>*   Http Proxy Host<br>*   Http Proxy Port<br>*   Http Non Proxy Hosts<br>*   Rest Session Default Timeout<br>*   Monitoring Statistic Interval<br>*   Monitoring History<br>*   Special Variables<br>*   Banner Text<br>*   Banner Color<br>*   Username For RESTServices<br>*   Password For RESTServices<br>*   Enable Operator Credential Authentication<br>*   Enable SSL Session Verification<br>*   Client Inactivity Timeout<br>*   Soap Session Inactivity Timeout<br>*   Urls Address Book Servers<br>*   Address Book Eco Identifier<br>*   Address Book User Name<br>*   Address Book Password<br>*   Address Book Timeout Connect<br>*   Address Book Timeout Read<br>*   Address Book Certificate Ignore<br>*   Address Book Task Handlers<br>*   Address Book Task Accept Count<br>*   Address Book Idle Connection Timeout In Pool<br>*   Riak Cluster Configuration<br>*   Riak Bucket Type<br>*   Riak Connection Timeout<br>*   Riak Idle Connection Timeout<br>*   Riak User Name<br>*   Riak Password<br>*   Partition Router Address | Those could be included on a per-setting basis since not all options would be useful in an automated test setting. Obvious first candidates would be log levels, monitoring intervals and ABS settings. |

## Automated Configuration

Due to the different possibilities of deploying SSMS and respective update/upgrade scenarios, automating CU requires care and external tooling. The following table lists expected functionality and the design that allows CU to fulfill all functionality in an automated fashion.

The following assumptions are made:

*   The administrator has access to etcd and can set and update keys
*   The administrator can make custom modules available to the SSMS container (via URI, HTTP, etc)
*   Services and Management are always co-located.

#### Scenarios:

| Scenario | Actions | Prerequisites | Notes |
| --- | --- | --- | --- |
| (A) Fresh Single Node SSMS Installation | 1.  Check etcd for do\_upgrade flag, it is false<br>2.  Check etcd for configuration\_done, it is false<br>3.  Acquire CU master config\_lock from etcd<br>4.  Load deployment configuration file from etcd<br>5.  Start Tomcat<br>6.  DB Setup<br>    1.  Credentials and settings from deployment configuration<br>7.  Certificate Setup<br>    1.  Test Installations:<br>        1.  Generate SSMSCA<br>        2.  Generate Super Admin Certificate<br>        3.  Store certificate in etcd ssms/cu/<stage\_identifier>/artifacts/superadmin\_cert<br>    2.  (alternatively to a) Production Installations<br>        1.  Fetch ssms\_ca from etcd and apply to database<br>        2.  Fetch license from etcd and apply to database<br>        3.  Generate Super Admin Certificate<br>        4.  Store certificate in etcd ssms/cu/<stage\_identifier>/artifacts/superadmin\_cert<br>8.  Connection Setup<br>    1.  Grab configuration parameters from deployment configuration<br>    2.  Magically decide which network interface to use for cluster communication <TODO><br>9.  Module Setup<br>    1.  Obtain list of modules that need installation is in deployment configuration<br>    2.  Obtain list of custom modules and their URIs is in deployment configuration<br>    3.  Pull custom modules if applicable<br>    4.  Install modules using existing CU functionality<br>10.  Deploy Setup<br>    1.  Obtain list of trust and keystores<br>    2.  Pull stores or generate new ones (needs credentials in config file)<br>    3.  Upload config.xml to etcd<br>    4.  Upload server.xml to etcd<br>11.  Assembly and real deployment<br>    1.  Build tomcat war files<br>    2.  Copy them into the tomcat folder<br>    3.  Run permission script<br>12.  Stop Tomcat<br>13.  Spawn SSMS using ProcessBuilder, wait using process.waitFor() | *   Kubernetes/Docker ENV variable: stage=<stage\_identifier><br>*   Deployment configuration available in etcd at ssms/cu/<stage\_identifier>/artifacts/deployment\_configuration<br>*   Upgrade flag in etcd is false at ssms/cu/<stage\_identifier>/do\_upgrade<br>*   Configuration done flag in etcd is false at ssms/cu/<stage\_identifier>/configuration\_done<br>*   (Optional) SSMS CA is available in etcd at ssms/cu/<stage\_identifier>/artifacts/ssms\_ca<br>*   (Optional) License File is available in etcd at ssms/cu/<stage\_identifier>/artifacts/license<br>*   (Optional) Custom module packages are accessible via the specific URI scheme (i.e. filesystem, http, etc.)<br>*   (Optional) Key and trust stores are in etcd or URI |     |
| (B) Fresh Clustered SSMS Installation | Master CU (master is the CU that manages to acquire the config\_lock from etcd)<br><br>1.  Do everything in (A)<br>2.  Release the lock before starting SSMS (doesn’t matter too much)<br><br>Slave CUs (time out when grabbing the config\_lock and are therefore “demoted”).<br><br>1.  Register Listener on keys “ssms\_db\_enc\_key” and <TODO what else?><br>2.  When notification arrives, continue through setup, registering as  |     |     |
| (C) Migration of existing SSMS Installation | Same procedure as (E). | This assumes the database will be in place, i.e. old database is dumped and imported on the new database |     |
| (D) CU Configuration Change | Same procedure as (B). | *   New deployment configuration was uploaded into ETCD<br>*   do\_update flag is set to true<br>*   do\_upgrade flag is set to false |     |
| (E) SSMS or Module Upgrade | 1.  Check <br>2.  Try to acquire upgrade lock<br>3.  Master<br>    1.  has aquired lock and goes through a full configuration round.<br>    2.  Sets do\_upgrade and do\_update to false (or deletes them entirely)<br>    3.  releases the lock when finished<br>4.  Slaves<br>    1.  cannot grab the lock and time out waiting for it<br>    2.  register listener on do\_upgrade, when it is deleted, continue<br>    3.  When released, go through (F) | *   etcd  do\_upgrade flag is true<br>*   new configuration is available in etcd |     |
| (F) Just Starting SSMS Clusters | 1.  Check etcd for do\_upgrade flag, it is false<br>2.  Check etcd for configuration\_done, it is true<br>3.  Load deployment configuration file from etcd, write to disk<br>4.  Load generated config.xml from etcd, write to disk<br>5.  Run Assembly<br>6.  Spawn SSMS using ProcessBuilder |     |     |

  

## Configuration File Format

  

## SSMS in Kubernetes

One core goal of this effort it to make SSMS deployments light and automated such that it can be (1) automatically provisioned for test environments, (2) can support different versions of microservice dependencies in the future and (3) can be integrated with other parts of the KOBIL stack like SCP. Automating the Configuration Utility already paves the way for dockerized SSMS and therefore Kubernetes. An issue here is the slow start of the application, especially with limited CPU resources, but we don't, for the moment, have much influence on this. Configuration Utility could be extended to pull configuration from a remote source or to use a Kubernetes ConfigMap.

[SSMS%20Automated%20Deployments.pptx](./attachments/SSMS%20Automated%20Deployments.pptx)

# System Tests (formally KTU)

| Key | Summary | Updated | Assignee | P   | Status | Resolution |
| --- | --- | --- | --- | --- | --- | --- |
| [SSMSST-25](https://documentation.kobil.com/jira/browse/SSMSST-25?src=confmacro) | [System Testing Framework MVP](https://documentation.kobil.com/jira/browse/SSMSST-25?src=confmacro) | Oct 17, 2019 | Unassigned | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |
| [SSMSST-3](https://documentation.kobil.com/jira/browse/SSMSST-3?src=confmacro) | [Create testing framework for automated system tests](https://documentation.kobil.com/jira/browse/SSMSST-3?src=confmacro) | Aug 13, 2024 | Johannes Leupold | ![Normal](https://documentation.kobil.com/jira/images/icons/priorities/medium.svg) | Closed | Done |

[2 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project+%3D+SSMSST+AND+issueType+%3D+Story+AND+%22Epic+Link%22+%3DSSMSST-52++&src=confmacro)

Rewriting of former KTU Tests.

In the scope of the new automated testing framework is a suite of projects that support writing expressive, high-level system tests to verify the functionality of the SSMS system. It was decided to use [Gherkin](http://docs.behat.org/en/v2.5/guides/1.gherkin.html) as a language to express system tests in plain English that can be translated into actual system tests (following BDD idioms, therefore, most importantly, describing how the system is intended to behave, not the details about how to verify it). The overall components for this currently are:

| Component | Description |
| --- | --- |
| [System Testing Framework](https://gitlab.kobil.com/SSMS/system-testing/framework) | Framework that offers the functionality writing, running and reporting on tests. |
| [Cucumber Boot](https://gitlab.kobil.com/SSMS/system-testing/cucumber-boot) | Integration of the Cucumber BDD Framework with Spring Boot |
| [Cucumber Boot Annotations](https://gitlab.kobil.com/SSMS/system-testing/cucumber-boot-annotations) | Common Annotations useful for writing tests using the Cucumber Boot Library/System Testing Framework |
| [SSMS API Facades](https://gitlab.kobil.com/SSMS/system-testing/ssms-facades) | Facades that the testing framework uses for communication with SSMS |
| [Test Suite Starters](https://gitlab.kobil.com/SSMS/system-testing/test-suite-starters) |  A comprehensive set of dependency aggregator POMs to make creating new Test Suites straightforward and rapid |
| [Test Suite Demo](https://gitlab.kobil.com/SSMS/system-testing/test-suite-demo) | Proof-of-Concept examples of system tests authored using the new testing framework |
| [System Testing Deployments](https://gitlab.kobil.com/SSMS/system-testing/lib-deployment) | Component that uses various APIs (like Kubernetes) to deploy and provide deployment details to the testing framework |
| [ngSDK gRPC Wrapper](https://gitlab.kobil.com/SSMS/system-testing/sdk-wrapper-grpc) | Proof-of-Concept Wrapper around SDK, avoids JNI bindings. |
| [lib-devicesimulator Integration](https://gitlab.kobil.com/SSMS/system-testing/device-lib-devicesimulator-impl) | Integration of lib-devicesimulator for AST abstraction |
| [lib-soapclient Integration](https://gitlab.kobil.com/SSMS/system-testing/soap-impl-lib-soapclient) | Integration of lib-soapclient for SOAP MGT/SVC abstraction |

## Existing KTU Tests

There currently exists a body of system tests that is obsolete. KTU tests shall be re-written in the new System Testing Framework.

## Using the new System Testing Framework for SSMS System Tests

The new system testing framework will enable expressive tests written in the BDD style feature files, like this:

```
Feature: Secure login using 2-factor authentication
  In order to realize 2-factor authentication using QR codes
  As a user with a client application
  I want to be able to log in securely using 2FA

  Scenario: User scans 2FA QR code before timeout
    Given A user has an activated device 
      And the portal issued a QR login code 
     When the user logs in with the device
      And scans the QR code
     Then the client sets the login nonce as a property in SSMS
      And a callback is sent to the portal
```

Using this description and BDD testing tools, i.e. [cucumber-jvm](https://github.com/cucumber/cucumber-jvm), the testing framework would parse all relevant tokens and realize all the needed actions for this:

1.  A user needs to be created (or reused)
2.  A device needs to be activated (or reused)
3.  A portal as a test harness needs to be instantiated (or reused)
4.  The portal harness requests a QR Code login nonce from SSMS
5.  The device needs to scan the QR code

it would then verify:

1.  SSMS received the property
2.  The portal harness received the appropriate callback

These are in addition to the obvious requirements to have functioning SSMS and related Microservices in the targeted deployment configuration (i.e. the sum of endpoints that the deployment tool provides to the testing framework).

## Deployment Tool

The not-short-term goal for the system testing framework is to also manage deployments of all configured services, i.e. deployments of SSMS, databases and microservices. This will be done using kubernetes eventually, but the development tool supports a "provided" mode where it will bypass deployments and just return the endpoints that are accessible on the provided infrastructure.

## gRPC SDK Wrapper

(POC Stage)

There have been efforts to build MasterController and MasterControllerWrapper for Linux, with the goal of enabling Java Applications on Linux to interact with the MC via JNI.

# Rewrite MassTestTool (optional)

| Key | Summary | Updated | Assignee | P   | Status | Resolution |
| --- | --- | --- | --- | --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project+%3D+SSMSST+AND+issueType+%3D+Story+AND+%22Epic+Link%22+%3DSSMSST-53++&src=confmacro)

## Current Situation

The current situation of the Mass Test Tool is that it works and can be successfully used up to, at the time of writing, 400% Vakif Reference Load, but there are several pain points that should be addressed whether in the course this effort or not.

  

| Problem | Manifestation | Risk |
| --- | --- | --- |
| SDK State Machine modeled as runnable tasks #1 | Internal MTT state transitions are modeled as Tasks that perform some functionality and then add new tasks at the end of their `run()` method. This leads to code that is somewhat difficult to follow and it's difficult to tell what the runtime state of a simulated device is. |     |
| SDK State Machine modeled as runnable tasks #2 | Having several threads perform the different life-cycle phases of a single device not only doesn't model devices very well, it also leads to a large number of active threads. This is an artifact of the thread handling semantics of MTT, not of the underlying model and should therefore be improved because it incurs a significant amount of context switching overhead. An asynchronous model maps nicely onto the underlying semantics of simulating devices and can improve performance and readability of MTT. |     |
| SOAP client not thread-safe | Currently, setting heads for SOAP actions is not thread-safe and leads to incorrect `X-KS-PartitionKey`  headers on SOAP calls. This is circumvented by synchronizing the access to SOAP handlers while maintaining a pool of handlers to aid with the parallel nature of MTT. |     |
| Configuration File format with unused and undocumented features | The configuration file has settings that are unused or poorly named. It's a flat file structure despite using a structured format (XML). |     |
| Code Quality | MTT was not intended to be a "production grade" project initially but it grew to be an important part of the SSMS testing infrastructure. Due to it's roots, and the way it was "organically" grown over time, the project sufffers from low code-quality and would benefit from a larger refactoring or a partial rewrite. There are no tests present, except for the Cassandra storage, which was added recently. SOAP is inherently difficult to test but that is no excuse for poor test practices. |     |

# Tasks

  

  

# Documentation