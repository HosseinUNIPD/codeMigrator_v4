# Specification SSMS Audit Trail (DRAFT)

#   
Content

[1 Document History](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[2 Motivation](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[2.1 Original draft](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[2.2 Current and more detailed outline](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3 Requirements:](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.1 Security](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.2 Self-Containing](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.3 Scalability and performance](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.4 Changes to existing mechanism](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.4.1 Report to database / file (ASM-Reporting only)](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.4.2 Usage of module report table / audit table](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.5 Use Cases and Requirements](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.5.1 Help Center Agent: View recent actions of a dedicated user](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.5.2 Application Manager](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.5.3 Auditor](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.6 Data Transport Protection](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.7 Monitoring and operation](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.8 Reporting data](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[3.9 Usage Reports](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[4 System Architecture](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[4.1 Components](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[5 Technology stack](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[5.1 Log4j](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[5.2 Logstash](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[5.3 FileBeat](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[5.4 Elasticsearch](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[5.5 Shield](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[6 Other required Components:](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Instance Manager](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Ssms LogFile Tool](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[6.1.1 Cleaning](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[6.1.2 Compressing](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[6.1.3 Republishing](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Enricher](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Log Storage](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Report Generator](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Receive Confirmator](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[? Usage Report Generator](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)  
[7 Responsibilities / Processing Chain](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900235)

# Document History

|     |     |     |     |     |
| --- | --- | --- | --- | --- |
| **Date** | **Version** | **Status** | **Author** | **Remarks** |
| **15.07.2016** | 1.0 | Created | Simon Kulessa | Initial document. |
| **20.07.2016** | 1.1 | Draft | Marcus Lippert | Updated document template and document. |
| **25.05.2017** | 1.2 | Draft | Marcus Lippert | Uploaded document to confluence and did some smaller corrections. |

# Motivation

The story at hand is maintained in Redmine ticket [https://kred01.kobil.com/issues/46510](https://kred01.kobil.com/issues/46510).  
Motivation behind the change is to make handling of audit trail information scalable with the growth of user interactions with SSMS. Currently, audit trail is maintained in form of "Reporting entries" per module as well as "Audit entries" in kernel module.  
"Report entries" capture module specific interaction with the SSMS and is focused on the objects maintained in a module. If, for example, an AST-device interacts with SSMS ASM, it generates report entries.  
"Audit entries" capture all administrative operations on SSMS, i.e. those originated at SSMS Management GUI or SOAP. Those entries are usually connected with an operator role.  
Report entries and audit entries are currently stored to the database that is also employed for production data. As seen at Vakif bank (ASM Reporting), writing too many entries to ASM\_Reporting table leads to significant load on the database, both in terms of the sheer size of the data and contention effects.  
In the following, the term audit data refers to all relevant information for audit trail (including kernel Audit, module's reporting).  
Implementation shall at first cover ASM Reporting, but the mechanism shall be easily transferable to other kind of audit data.  
Mechanism shall, with suitable changes due to less restrictive security goals,

## Original draft

Reporting has been changed within Vakif1 release. The following subsequent tasks need to be done:

*   Current implementation employing database shall still be available (currently chosen by means of advanced settings)
*   We shall support syslog
*   Implement a third variant that uses a more performant / suitable variant of a data store for reporting

General requirements for accessing logs for thrid variant:

*   For help center access is required on reporting over a limited time range (configurable / days). Only this information shall be accessible (to reduce load) "live" in the system. Of course access can be eventual consistent (it can take up to few minutes until entries become visible)
*   For creating statistics, all report information shall be exported from productive system. It shall be possible to import / gather them outside of productive system and run statistics (e.g. Data Ware House). Therefore, data model needs to be described.
*   Exported data shall be deleted from productive system.

## Current and more detailed outline

The new mechanism shall be modelled along the following approach

*   Nodes store reporting entry as files
*   Nodes rotate files on a (configurable) high frequence (once every n minutes)
*   Nodes spool rotated files to a monitoring server (which needs to be implemented as well) over the wire
*   Monitoring server makes report entries (received by file) available via a separate / new database supporting high frequent inserts of non-changing data (i.e. each report entry is not altered after it has been generated).
*   Reporting data is removed from this new database after a configurable period of time (in the range of n hours up to several days).
*   There needs to be a GUI that queries information from new database to supporting help center. I.e. there must be role based access to this data so that it can be queried for the following criteria:
    *   Information for a given user
    *   Information for a given device
    *   Information for a given time range (within the available time range)
    *   Information for a given AST Session (not http session as this might change before DeviceHello)
    *   Information for a given action and error condition
    *   It must be possible to successively narrow the search: E.g. start with userId, pick one of the users devices, pick one of the sessions, etc.
*   Monitoring server provides an interface to export information. Exporters shall be pluggable.
    *   The first exporter will again be file based (i.e. store to a file, rotate to size and time criteria).
    *   Additional exporter shall be able to output data to database management systems. These DBMS shall be separated from productive SSMS instances.
    *   The output can server as complete audit trail (i.e. no information is deleted from here)
*   Generally:
    *   Data must be compressed before it goes over the wire
    *   Reliability and Integrity must be protected at all stages:
    *   If data is copied, it needs to be made sure that the copy is correct, complete and not altered
    *   If data is sent, it must be guaranteed that it has been received correctly at the recipient (in that case, files are to be copied).
    *   Data must be self-contained. I.e. it must not rely on other information being present in same database (like user / device / version IDs must resolve to the relevant data behind it.
*   IMPORTANT: The whole mechanism must be pluggable. I.e. it is vitally important that we do not change for customers that feel ok with current implementation (i.e. stroing to the same RDBMS).
*   The concept should also be usable for other data, e.g.:
    *   Kernel AUDIT
    *   Reporting of other modules
    *   SSMS logs (maybe with less strict security requirements)
*   Access to audit data must be controlled and restricted. Usual roles would be (amongst others):
    *   Help Center Agent can view detailed information on individual users, tokens / devices and their actions. 
    *   Auditor is allowed to view all information including meta data like when data was recorded and from which origin. Auditor must be able to detect changes (like archiving auf audit data)
    *   Application Manager can see aggregated information on actions of users, tokens and devices. 

# Requirements:

## Security

The mechanism shall server audit trail requirements

*   Audit data must be integrity protected, i.e. unchanged, complete and free of duplicates: Usually, this is guaranteed by not granting anybody write access to audit data.
*   Transport of audit data must protect confidentiality.
*   Audit data must be protected against un-authorized access

## Self-Containing

*   Each recorded audit event must be self-contained and resemble the situation the event occurred. No additional information should be necessary to understand the content of the entry. This specifically means that all error codes and/or internal user ID's must be mapped to something that the customer can understand. Additionally, required information from related objects (e.g. the version of an ast-app) must be stored with the event.

## Scalability and performance

*   The implementation shall scale horizontally and vertically. As a formal goal, it shall be possible to handle audit information of one million users including peak day scenarios, where 80% of the users interact with the system within eight hours.
*   Moreover, as soon as possible, processing the data should be offloaded from application nodes of SSMS. This shall reduce impact on their performance.
*   The implementation shall require limited bandwidth when transporting audit data via network. This is especially important for:
    *   The communication from SSMS admin nodes to backend: The bandwidth used for transporting audit data must not slow down application performance.
    *   Nodes that collect audit data from several application node must not be overloaded, as required bandwidth adds up with each application node attached.

It can be assumed that locally storing files and sending them as compressed files over the network performs best.

## Changes to existing mechanism

### Report to database / file (ASM-Reporting only)

As many SSMS installation cannot go with additional components being installed, the currently supported mechanisms shall remain in place. It shall be possible to configure the new mechanism. However, it would be ok to change format of current asm-report log file, if required.

### Usage of module report table / audit table

Other functionality must not be based on report or audit table. This includes:

*   Checking license information like currently activated devices
*   Background jobs that delete or manage objects based on timelines (e.g. locking of AST devices that have not been used for some time)

On one hand, it might become too much data to search for such purposes, on the other hand, the new mechanism will most likely not support this.

## Use Cases and Requirements

The following use cases are relevant.  
![](./attachments/worddava6124b6c05198557157047a7a4e6decc.png)

### Help Center Agent: View recent actions of a dedicated user

*   Help Center Agent shall be able to efficiently search audit information handle support calls with customer. In this context, userId can be considered to be known.
*   The GUI must be easily usable and fast. It shall be possible to narrow the search further with additional criteria.
*   It is not required that audit data is immediately available to Help Center Agent (eventual consistency), but data should be available within reasonable time (up to few minutes).
*   Help Center Agent does not require access to the full history of all data. It is usually ok, to have access to the data from the last few weeks. This also means that old information can be discarded to increase performance and safe memory / disk space.
*   The reporting and audit views must support multiple data source for the reporting data. Such a data source might be:
    *   A relational database (Oracle, Mysql, Mssql)
    *   A No-Sql database (Elasticsearch)
*   Depending on the storage engine

### Application Manager

*   Application manager needs to verify that the application runs well. In that respect, it is more important to see aggregated information (reports), like error counters, active user sessions.
*   It shall be possible to narrow down reports according to several criteria:
    *   Time range
    *   Certain user scopes (like groups)
    *   Certain token / app scopes (like versions, appName, …)
    *   Certain security information (like change of RISK bits)
*   Report are not required to be created on productive application nodes (i.e. those SSMS nodes that handle customer traffic).
*   Reports are not required to cover the whole history, but should be able to cover at least one year.

### Auditor

*   The auditor requires a full and complete history of all audit trail relevant events to be maintained.
*   Audit trail requirements formally only apply to the creation of audit data until it is safely exported from the system. In this respect, requirements are ordered differently for this process:
    *   Completeness and Integrity (Data must not be changed or incomplete – Read Only)
    *   Self-containment (Data must be understandable without any further information from the SSMS)
    *   Confidentiality (Data must only be readable to authorized users)
    *   Freshness (data can be stored separate from productive nodes and there is no specific requirement that is available within short time). But it should be available within short time, if no other problems occur.

The following example outlines how the requirements ordering shall be interpreted: Suppose that one of the application nodes (SSMS) fails (e.g. server crash). It is more important that no audit data is lost than that it is processed within seconds: Audit data stored on the application node can be processed after restart. If the hard disk fails, it is more important that data can be restored from the device than that nobody can read it.

## Data Transport Protection

*   Audit Data shall be integrity protected during transport
*   Confidentiality of audit data shall be protected during transport
*   Data shall be compressed.
*   If data is transported via files, the original file is kept until signal arrives, that is was successfully processed and stored elsewhere. The same mechanism can be applied to sending other data. If any possible, signaling shall not be done over central management facilities. A system scales better, when there are no single synchronization points.
*   Separate nodes shall be decoupled where required using Producer / Consumer pattern (based on Rabbit MQ, ZeroMQ or similar). Precautions shall be taken that no component can be overloaded such that either application performance is affected or audit data is lost. Using Queue between components would also help to measure system load: If queue fills up, more consumers should be spawned.

## Monitoring and operation

*   It shall be possible to scale IO bound and CPU bound components separately. E.g. indexing / enriching information requires more CPU than IO. If this becomes an issue, it should be possible to scale them accordingly (put more components).
*   All nodes shall provide status information so that they can be monitored
    *   identify whether an instance is up and running
    *   acquire information about the health of the instance (cpu, memory consumption, disk space available, network load, related queue sizes, etc …)
    *   acquire information how many information's are supposed to be running
*   It must be possible to spawn additional nodes during runtime (e.g. on peak day), if required.

## Reporting data

*   The reporting data must not be stored in a file.
*   The reporting data must be stored permanently (in the Log Storage), large amounts of data have to be handled
*   Reporting data (from the Elasticsearch) should only be available for a certain timeframe. After this time the data should be dropped.
*   There is no need for Reporting data stored in Elasticsearch to be complete at a given time Data must be eventually consistent (for the Log Storage), which means that of some point of time the data must be there.

## Usage Reports

*   This refers to usage reports that SSMS provides for calculating license fees in KOBIL backoffice. 
*   The generation of usage reports must still be possible. Required data has to be maintained inside the SSMS.

# System Architecture

In the following, the intended architecture is depicted (without having a concrete technology stack in mind). This is followed by the open issues that are currently not addressed.  
The next Chapter will map this architecture to a concrete technology stack (ELK stack).  
![](./attachments/worddav3fa24473c43602f03bf5ba204d92b225.png)

## Components

*   **Application Node (SSMS Node)**Contains all application nodes that handle all traffic of the application. Contains minimal nodes required for audit data processing (especially CPU or IO intensive components shall be moved to different areas)
    *   **Application (multiple, distributed):** Produce audit data (events) from application logic (SSMS mgt, SSMS svc nodes, maybe others as well). Storage / handling is done via Log4J.
    *   **Log4J: ** Exports events in the format of log lines. Creates Report log files as well as compresses and rotates them.
    *   **Shipper:** Reacts on rotated out Report log files. Sends log files over network to processing nodes.
    *   **Cleaner:** Waits for processing events to delete processed log files.
*   **Reporting Server:**

Collects all audit data and routes them to the different data sinks. It shall be possible to cluster the server. It shall be possible to shard the data.

*   *   **Broker:** Act as recipient for Shipper. Unchanged data goes direction to audit trail database as well as to processing chain (prepare data for visualization)
    *   **Enricher / Indexer:** Post process audit data. This includes indexing fields enriching additional information required for visualization / fast access purpose.
    *   **Search Engine:** Stores enriched / indexed audit data (of a configurable time frame) in fast access memory. Offers suitable interface for visualization in SSMS MGT GUI (or others).
    *   **Exporter:** Export unchanged audit data to database or file.

# Technology stack

*   [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) Still to be defined. Current status is depicted below. 

## Log4j

Used to generate the logging informations from the ssms server. With SSMS 2.8 logging was changed to log4j2.  
*If FileBeat does not offer file-based compression it might be necessary to let log4j (or some other tool) handle the compression. Log4j itself does not support compression, but log4j-extra or log4j2 provide the necessary functionality.*

## Logstash

A framework that allows processing of log files. Supports Plugin's for Input, Processing and Output Components.

## FileBeat

A Logstash Shipper (a lightway installation of logstash). Allows the processing of files (line wise). Offers support for compression and ssl integration when used with a Logstash as output target.  
To consume FileBeat's events in Logstash, the logstash-input-beats plugin is required.

**Aspects to consider:**

*   *It remains unclear what the compression is based on. When compression is done based on files there might be problems, if not all entries of a file end up on the same instance. * 
*   *Compression and SSL might not be supported, if a different output target is used.*
*   Redis output is deprecated for 1.x versions of FileBeat (might work again with a 5.0 version). *Reasons are silent message drops and it would violate our integrity requirement.*
*   *As the file is 'complete' FileBeat * *should be configured to enforce the closing of the file when the file has been completely processed.*
*   *At least version 1.2 seems to be required as older version might have problems with rotating log files.*

## Elasticsearch

A persistent no-sql database. Offers a rest interface for data access and supports clustering.  
*The size requirement seems to be by default two times the content that is saved. Apparently there are the fields that result from the parsing and additional there is some 'all' field which contains the original information. Apparently this can be removed if the information is not required.*

## Shield

A plugin for Elasticsearch that adds additional security features, like encrypting communications, role-based access control, IP filtering, and auditing.

## Redis

An In-Memory no-sql database that supports clustering. In the context for this feature it is considered to be used as intermediate storage for the queues.

## Kibana

To generate and visualize more sophisticated reports based on the data stored in Elasticsearch

# Other required Components

  

## Instance Manager

To be defined …  
Probably some 3rd party software.  
Job of the Instance Manager would be to spawn (shutdown) new instance if they are (no longer) required. It requires monitoring capabilities across a cluster to determine the state of all the instances.  
Additional it requires some kind of interface to transfer these kind of information to the SSMS.

## Ssms LogFile Tool

The functionality described below is required on every SSMS Instance.  
This tool might run as a separate webapp or as a standalone tool (tbd).

## Cleaning

As logstash does not support file deletion a different component is required to do this job.  
The cleaner should implement a consumer, which receives event's which indicate that a file can be deleted, if such an event is received the file must be removed.

## Compressing

In case FileBeat does not offer FileBased compression and/or log4j compression cannot be used it might be necessary to implement another tool for this.  
The job of the compressor would be to take the rotated logs files. Compress them and move them to a location where FileBeat can find them.

## Republishing

In case no event for an already processed file is received within a certain time frame a mechanism is required to process the same file again.  
*This might not be easily solvable, possibly requires a restart of FileBeat's or a renaming of the file to a different name.*  
*Basic indicator that the file was not transferred completely would be that the file does still exist after a certain time. Maybe this tool needs to scan the related directory to observe which files are there, remembers the timestamp and if it's still there after some time triggers the reprocessing.*

## Enricher

*This might be done as part of the SSMS instead.*  
The functionality described below is required on every Instance of a Logstash or the Logs from the SSMS must already be self-containing.  
The Job of the enricher is to satisfy the self-containing requirements.  
If done as a separate program, it probably should be designed as filter plugin for logstash. It requires communication to the productive database.  
*As stated in the UI requirements it's probably best to enforce the 'no direct communication' rule here as well. This means that this tool should implement the Producer / Consumer pattern as well. In this case a counterpart for this is needed that has direct access to the relational database. This could be part of the SsmsLogFile-Tool, but I might as well be a standalone tool on some other instance.*

## Log Storage

To be defined …  
Some kind of database / not a file system

## Report Generator

Kibana should be used for this …  
*We might want to define some view's which customer can use (if that is possible)*

## Receive Confirmator

Some tool (or plugin) that is able to determine that a log file has been completely transferred and no entries have been lost. Produces a confirmation event for the cleaner, so he can remove the related file.

## Usage Report Generator

As part of these changes the way the SSMS generates the UsageReports must be adjusted. Idea is here to accumulate the required numbers and to store them in the productive database. Accumulation should happen in an interval that does not lead to too much loss if the server crashes.  
An option might be to store in persistently on the node and only transferring this data once per day to the database.

# Responsibilities / Processing Chain

  
Simplified Setup

*   Without Enricher (assuming SSMS provides self-containing logs)
*   No intermediate buffers between the logstash and database instances.
*   Multiple Logstash Server Instances and Target1 Instances possible
*   Only one Target2 Instance (unless the Receive Confirmator would generally interact with all of them)

## ![](./attachments/worddavc5b80038c6e95d6d03d4bcbf4e264ff5.png)

  
SSMS

Log4j writes logs and does rotation  
(if necessary file-compression)  
FileBeat Reads rotated logfiles, generates FileBeat-Events  
Events are transferred to a Logstash Server  
Cleaner  
Consumer C1Receives event and removes related file  
RepublisherTriggers reprocessing of 'old' files by FileBeat that have not been deleted  
Reporting UISSMS View  
Producer D1 Produces Events (D1) to request reporting data  
*Filters needs to be defined. Depends on the FilterChains of the Logstash Server*  
Consumer D2 Consumes Events (D2) to request reporting data  
*Filters needs to be defined. Depends on the FilterChains of the Logstash Server*

## Logstash-Server

Beats-Input-Plugin Receives the FileBeat Events  
(I do not see any information about compression here … might be the wrong plugin or compression is not supported?)  
Filter-Chain 1 Add information to the log entry that is required by the Enricher  
Enricher Add missing information's to the log by resolving  
Producer E1Trigger load of Information by producing a related Event (E1) and pushing it to redis  
(is async or batch processing possible? A local or global cache would be beneficial as well)  
Consumer E1Consumer reads related events from Redis, acquires the necessary information from the database and …  
Producer E2… enques the answer to that Event (E2)  
Consumer E2Read the answer and continues enriching remaining information  
Filter-Chain 2 Add remaining information which could not be added before  
ExporterWrites data to output targets (Target1: Elasticsearch, Target2: LogStorage)

### Target 1 (Temporary Storage)

Elasticsearch Stores input  
Expires data automatically after \_ttl has been reached  
Reporting Data Requestor  
Consumer D1 Receives events and does related queries to the elasticsearch server  
Producer D2 Produces event once he has obtained the data  
Kibana For the Report Generation  
*Could be installed separately, but currently I would see no need for that.*

### Target 2 (Permanent Storage)

*Might require an intermediate FileBeat installation of side of the Export to enable encryption and compression*  
*If that is the case the Beats-Input-Plugin would be required before the transfer to the Log Storage is done*  
Log Storage Some kind of database - Stores data permanently  
Receive ConfirmatorEnsures the 'Integrity' Requirement  
Producer C1Produces event (C1) that confirms the transfer of a complete file  
Report Generator Generates reports based on the data