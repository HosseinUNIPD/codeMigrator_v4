# Reproducible and automated deployment of SSMS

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