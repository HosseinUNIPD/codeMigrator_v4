# SSMS Monitoring Specification

|     |     |
| --- | --- |
| Target release |     |
| Epic | [![]($iconUrl)<br><br>SSMSMAINT-50](https://documentation.kobil.com/jira/browse/SSMSMAINT-50?src=confmacro) - ( ![]($statusIcon)<br><br> ) |
| Document status | **DONE**<br><br>Please note that this page only roughly outlines principles, but does not give detailed information on the concrete implementation. |
| Document owner |     |
| Designer | [Sadettin Yilmaz \[X\]](https://documentation.kobil.com/confluence/display/~sadettin.yilmaz) [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Developers |     |
| QA  |     |

## Goals

It shall be possible to monitor relevant statistic monitoring data to ...

*   tune the SSMS configuration (resource requirements & allocation, ...)
*   identify bugs and issues in the SSMS,
*   identify issues and problems in the runtime environment of the SSMS (network, database, available resources, ...)
*   be able to say, if issues are related to SSMS or not.

Conducting the feature request will provide two things:

*   Any not yet available, but required statistic metric is implemented in SSMS core and available over standard interfaces (JMX).
*   There is an end-to-end monitoring solution (prometheus-exporter, prometheus, grafana) that serves as reference implementation on how the metrics shall be captured, visualized and interpreted. KOBIL expects that most customer will integrate required metrics into their existing monitoring solution. 

> [!CAUTION]
> Second bullet point is important. If we shall deliver a production ready solution here, we will end up with a lot more testing and maintenance effort! This point should be clearly addressed and decided by sales / product management.

## Background and strategic fit

SSMS modules conduct complex operations. In high load situations, hard resource requirements for smooth operations is hard to determine. This is also, because it is hard to monitor the current state as well as the usage of the various functions in SSMS. Respective metrics encompass

*   Components from the underlying Java Runtime Environment 
    *   Memory utilization
    *   Garbage collector
    *   Threads
    *   CPU utilization
    *   IO-Waits
    *   ...
*   Components from the underlying Tomcat container
    *   Connector utilization
    *   Thread pools
    *   Threads Per Second
*   Components from the Java Persistency Framework (JPA / Hibernate) and it's 2nd level cache
    *   Database Queries and timings
    *   Cache utilization (overall and per entity)
    *   Cache sizes
    *   Connection pool statistics 
*   Components from the SSMS itself
    *   Count and duration per each ASM command
    *   Count and duration per each SOAP function
    *   Count and duration per each REST function

[Savas Tanriverdi \[X\]](https://documentation.kobil.com/confluence/display/~savas.tanriverdi) Can you please fill out here? I know of the following bullet points:

*   It is hard to find out whether issues are related to SSSM (→ KOBIL), SDKs (→ KOBIL), Apps (→ Customer), Environment (→Customer), "cosmic radiation" (i.e. anything else outside the control of the Customer or KOBIL)
*   It is hard to prove the customer wrong, when he claims that KOBIL has issues.

anything else?

## Outline of New SSMS (live) Monitoring

*   Monitoring of Metrics should take place live (and not via database & export)
*   There shall be suitable dashboards providing relevant information (graphs, ...)
*   There shall still be an easy way for exchanging monitoring data with KOBIL to conduct more detailed analysis (than you can do from a screen shot of the dashboard)
*   Monitoring should not have significant impact on SSMS performance (by default). It may be required to be able to turn on additional metrics with calculable performance impact to analyze more specific events. 
*   Provided metrics should help the customer to analyze system health and condition and be able to react to it. Therefore, it shall be possible to integrate the metrics with the customer's monitoring solution. 
*   KOBIL shall provide an own dashboard solution which serves as fall-back solution, as a help in test scenarios and as an example on which metrics are relevant, how they are to be analyzed and how they can be integrated with the customer's monitoring solution.
    
    > [!CAUTION]
    > I do not consider it KOBIL's core competence to deliver or maintain a monitoring solution for our customers. This point of view might change, when we deliver self-contained virtual appliances. However, we do see even here the discussion whether KOBIL should integrate their applications' metrics in the KOBIL provided monitoring or vice versa.
    
*   Metrics should help project and maintenance teams to analyze situations at the customer. This includes that the metrics can be read and are understood.

## Assumptions

*   Any metrics that are implemented in SSMS in the course of this feature request do not influence SSMS performance significantly. It is acceptable, when SSMS requires additional resources (IO, RAM, CPU, disk) to capture and provide the metrics, as long as throughput and responsiveness is not decreased (given the additional resources) and additional resource requirements are reasonable (i.e. it is possible to convince customers that this is a good thing to do.)
*   SSMS provides statistic metrics via standard JMX interface. If required, the interface allows for fine grained control over which metrics are enabled and which not. It is assumed monitoring solutions of the customers can either directly attach to JMX *or* a converter can be implemented (outside of SSMS core) that acts as a converter (as it is done with prometheus-exporter).
*   The prometheus-exporter is a working best practice implementation of a converter from SSMS-JMX interface to the requirements of the customer's monitoring solution. 
*   Prometheus-exporter can be used together with prometheus and grafana to monitor SSMS, but KOBIL gives no warranty for the involved third party components. 
*   KOBIL provides dashboards for grafana that allow for monitoring the required metrics of the SSMS and the environment. Those dashboards serve as best practice examples that can either be used directly or altered to the customer's needs. The visualized metrics are well described and it is explained, how issues show up in the metrics and how they can be tracked.
*   The metrics that are provided with the new statistics monitoring solution contain what is required to run the Scaling Calculator.
*   The provided statistic monitoring solution will replace the current SSMS Monitoring feature. 

Previous Work

## SSMS Monitoring

SSMS provides the so called SSMS Monitoring feature. In its core several metrics (mostly counters) are measured and, if the feature is turned on, the current state of each counter is regularly stored per node and node-type in a specific database table in defined intervals. Customers can export the contents of this database table in CSV format. Project Team (specifically Jan Wunderlich) has created an Excel Template to help analyzing the CSV. Here absolut counters would be transformed into relative changes and (interesting) metrics are rendered as graphs. The outcome of such an analysis is required input for tuning performance of the SSMS (→ Scaling Calculator), as it reveals number of parallel sessions in peak times, the CPU utilization, memory utilization and other relevant factors. 

## Scaling Calculator

The scaling calculator has been developed in the course of customer requests. Running such optimization is based on two major inputs: The evaluation of (peak) loads of the customer's system based on [SSMS Monitoring](/confluence/pages/createpage.action?spaceKey=SSMS&title=SSMS+Monitoring&linkCreation=true&fromPageId=21760929) and the knowledge of how the system is used by the customer (how many AST transactions are to be expected, are MGT-SOAP calls involved per client session, how many properties (get / store) are involved per client session, how often do apps get activated, ...). The calculations are then based on base line parameters that have been determined in mass testing on KMT system using Dynatrace. The basic idea is to determine for each relevant AST command and SOAP function, how much time it requires for IO (database) and CPU under relevant load situation. From this it can be computed, how much CPU power is required, how many connector threads are required, how many database connections are required and so forth. The basic idea is to setup the system so that 

*   SSMS already has acquired all the resources (memory, threads, connections) that are required for peak loads. This prevents that SSMS needs to acquire additional resources under high load with additional costs. 
*   SSMS can acquire additional resources, i.e. more than would be expected for peaks. The difference for min to max is usually kept around 30%. The idea is that peaks into the additional resource allocations make changes from the expected behavior visible, while the system is still able to react. So if customers see that more than expected resources are required, they can investigate the situation (although SSMS still operates well). Changes occur usually because of changes in the load profile (more parallel connections, ...), but can also point at problems in providing resources (OS related, DB related, ...) 
*   SSMS has a hard cap on resources. This shall guarantee that external requests get rejected, to prevent that SSMS (or the database) becomes unresponsive. Basically, SSMS needs to be operated in a way that each request gets answered within suitable time. This goes along with how many parallel request can be handled according to the configuration of the concrete system. 

The main idea (and also information on how to monitor) is summarized in the attached slide deck:  [Optimizing SSMS performance\_v1.5.pptx](https://documentation.kobil.com/confluence/download/attachments/21760929/Optimizing%20SSMS%20performance_v1.5.pptx?version=1&modificationDate=1554364101000&api=v2)

A current version of the scaling calculator can be acquired from Jan Wunderlich or Shashank Sridhar.

## JMX Monitoring

Java Management Extension is a technology provided by Oracle as part of the Java Runtime Environment. It is the de-facto standard to access and control any management related states and metrics as well as of an application as a *separate concern*, i.e. decoupled from the actual application code. As being de-facto standard, a lot of frameworks and libraries already come with respective integrations. I.e. you can monitor JRE, Tomcat, JPA/Hibernate and many more out of the box, when you attach to JMX endpoints (locally or remotely). 

A document on monitoring SSMS via JMX can be found here: [https://kred01.kobil.com/projects/ssms/wiki/Customer\_documentation\_for\_specific\_features](https://kred01.kobil.com/projects/ssms/wiki/Customer_documentation_for_specific_features)

Some of the metrics provided by SSMS Monitoring feature are already internally done via JMX, so the same values could already be observed live using any JMX client. 

## Prometheus / Grafana

mPower microservices already utilize Prometheus and Grafana (and some other addons) to monitor system state and health. A general overview over the technology can be found here: [https://prometheus.io/](https://prometheus.io/)

Prometheus mainly is a multi-time-series database. I.e. it is able to record parameterized data over time. Parameters could be cluster nodes (i.e. all record CPU load, you can either look at the total or the load per node). Prometheus will regularly poll current metrics from each reporter attached (there is also push implementations, but poll is here considered best practice). This basically means that you can attach any Prometheus compatible reporter to gather data. There is several free-of-charge and standard reporters for the different operating systems that can be used to monitor on system (OS) level. [https://gitlab.kobil.com/SSMS/ssms-prometheus](https://gitlab.kobil.com/SSMS/ssms-prometheus) hosts a PoC to provide such an exporter for the SSMS. This PoC is based on the open source component [https://github.com/nlighten/tomcat\_exporter](https://github.com/nlighten/tomcat_exporter), which basically integrates with some JMX metrics of the JRE and Tomcat and provides the end-point required for prometheus. This was extended to show, how existing (JMX based) metrics of SSMS itself can be exported as well. Deployment is relatively easy, because JMX is used. The exporter is simply a Web App that can be deployed in the same Tomcat as the SSMS Web Apps (MGT and SVC). It would automatically detect required JMX beans and provision them towards Prometheus. As long as required metrics are available via JMX, they can be handled without having to change SSMS itself. 

Grafana can be attached to Prometheus in order to provide dashboards with graphs. This is the tool to use, when it comes to visualizing the content of the Prometheus. Dashboards are usually provided as templates and there are many standard templates for existing reporters available, which can either be used directly or adjusted to the needs. 

There is also additional addons like for alerting, exporting data, ...

## Distributed Tracing (Open Census)

To be done.

  

## Proof of Concept

Savas and his team conducted a proof of concept based on the existing components.

> [!INFO]
> We have are working on to create SSMS monitoring dashboard, first version: [http://10.92.10.75:3000/d/pIUlz4gZk/ssms?orgId=1&from=1555878526816&to=1555964926816](http://10.92.10.75:3000/d/pIUlz4gZk/ssms?orgId=1&from=1555878526816&to=1555964926816). We will also add host metrics to dashboard but we have doubts to add JPA/Hibernate metrics to monitor database queries and timing because of possible overhead.

The dashboard can already provide the following metrics end-to-end:

|     |     |
| --- | --- |
| ***Tomcat /resource pools*** | *   *service response time : tomcat\_requestprocessor\_time / tomcat\_requestprocessor\_request\_count*<br>*   *tomcat\_connections\_active\_total*<br>*   *tomcat\_threads\_total*<br>*   *tomcat\_threads\_active\_total* |
| ***Database*** | *   *c3p0\_numConnectionsc3*<br>*   *c3p0\_numBusyConnection*<br>*   *c3p0\_numIdleConnections*<br>*   *c3p0\_threadPoolNumTasksPending* |
| JVM | *   *jvm\_memory\_bytes\_used*<br>*   *jvm\_memory\_bytes\_committed*<br>*   *jvm\_memory\_bytes\_max*<br>*   *jvm\_gc\_collection\_seconds\_sum* |
| System / CPU | *   *process\_cpu\_seconds\_total* |

## Requirements

> [!INFO]
> Requiements shall be described in a proper form and linked to respective user stories. Importance should be adjusted so that the feature can be implemented in several milestones. From perspective of the scope of this feature request, a separate project shall be tracked in jira. Milestones shall be expressed as versions in this project. Please note that whenever a milestone of the feature request shall be released with SSMS product, a respective merge-story needs to be defined in SSMS-Maintenance project and clarified with SSMS-Maintenance team as well as QA.
> If required, development releases (or SNAPSHOTS) can be provided from the feature branch already to selected customers in the course of beta testing.

### Additional metrics that we want to monitor from JMX 

*   Number of *INVALID\_JVM\_ROUTE*
*   *Number of *Duplicate Messages**
*   *RTT between SDK and SSMS those are independent from response behavior (command average RTT time over all device)  
    → There is ongoing discussion about feasibility:*
    
    > [!INFO]
    > Architecture is more like SDK sends (http-) requests to SSMS and SSMS answers with (http-) responses. It should be feasible to monitor RTT on the logical layer of AST commands (which are not necessarily aligned with http request / response behavior). What should such a metric look like? Do you want to have metrics for each adjacent AST command (like time from EXCHANGE\_CAPABILITIES to APP\_STARTUP, APP\_STARTUP to DISCONNECT, ...) or over all commands (over all commands might not be a good idea, as some of those “pairs” involve user interaction while others do not)? Would you require averages over all devices in a time window + max? Or a fully fledged histogram?
    
*   *Count and duration (average) per each SOAP/REST command *   
    *→  
    *
    *   *This could be done generically in a Servlet-filter. However, performance impact of the filter needs to be examined.*
    *   *This could also be done with a (tomcat-) proprietary valve implementation. This way, no SSMS code would require changes.*
*   *Amount of applogin, Activations  
    →  
    *
    *   *Number of AST commands per each command handled by SSMS (cf. [AST Protocol Version 2 Specification](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381)). If applicable, different forms of a command might be detailed out in separate counters (e.g. AppStartup that leads to mandatory or optional update or mass-reactivation, ...*
    *   *Historgram of the duration of AST commands per each command. Please note that CLIENT\_IDLE and CLIENT\_BID require special treatment (either when measuring or when evaluating). * 
    *   *Please note "applogin" consists of up to seven AST commands. It is better to provide separate metrics per command and have them summed up in the dashboard, if required.*
*   *Amount of TMS  
    → * 
    *   *This requires clarification about what TMS means. I suggest at least the following metrics:  
        *
    *   *Number of transactions directed to specific device*
    *   *Number of transactions directed to specific user (not device)*
    *   *Please note that we won't be able to track end-to-end duration of a transaction (i.e. startTransaction to getTransactionResult) because of the asynchronous implementation style. * 
*   ***Amount  of c**urrentSessions  
    →  
    *
    *   *This should already be available via tomcat JMX metrics.*
*   *Database Queries and timing*  
    *→ * 
    *   *Counts per query as well as histogram on execution times. * 
    *   *Execution times of the queries are a key component of SSMS Scaling Calculator (→ baseline). * 
    *   *If possible, the query-hash should be provided per query. This would help finding query statistics in the database product. * 
    *   *This would be very valuable. It might be that jpa/hibernate or the database connectors can already provide such metrics. However, it may be that this is turned off because of performance overhead. * 

  

| #   | Title | User Story | Importance | Notes |
| --- | --- | --- | --- | --- |
| 1   | Suitable Naming | As a system operator, I want that the metrics have suitable names and are well grouped | Must Have | *   Metrics should have intuitive names and good descriptions. This helps creating dashboard and capturing the meaning of what is observed.<br>*   Metrics belonging to the same group of sensors should be well grouped.<br>*   Metrics that describe the same concept at different places should have the same (or at least similar) names (but in different groups). E.g. thredpool\_max, threadpool\_min, threads\_active, ... |
| 2   | Documentation | As a system operator, I want to have all metrics well described. | Must Have | This encompasses that |

## User interaction and design

### Proposed Architecture

![](./attachments/image2019-4-4_10-41-31.png)

*   SSMS provides own metrics over JMX, optionally the means to turn on or of specific metrics can also be offered via JMX (this is common practice)
    *   Many metrics (also known from SSMS monitoring feature) are already available
    *   It is easy / straight forward to convert metrics SSMS monitoring to be available via JMX, if they are not already.
    *   It is easy to integrate additional metrics using this scheme
*   3rd-party components and the Java Runtime already provide a huge amount of metrics over JMX, which can just be used. There is also a lot of documentation available online on how to interpret them. 
*   There is out-of-the-box reporters available for commonly used operating systems. 
*   Customers can integrate their own monitoring solution over JMX already (Oracle Java Management Console, Dynatrace, ...). If the customer's integration do not have a JMX integration, a respective exporter (connector) can be implemented and deployed separately in tomcat. There is no need to change the SSMS for this purpose. 
*   Monitoring is then integrated with the designated monitoring software for KOBIL mPower platform. KOBIL has already build significant experience with Prometheus and Grafana. 
*   KOBIL can provide dashboard templates for Grafana.
*   There is significant pre-work for all aspects including an end-to-end PoC for SSMS.   
    Prometheus-exporter

## **Prometheus-exporter**

Prometheus will be run in the k8s cluster. (We can consider to provide an optional ingress config for local testing later. That's not required for now.)

"-javaagent:SSMS\_INSTALL/prometheus/jmx\_prometheus\_javaagent-<version>.jar=9099:SSMS\_INSTALL/prometheus/prometheus-exporter.yml"  
should be added to start tomcat VM arguments.

To configure the javaagent in an installer-based environment you must

1.  Configure the prometheus agent on tab 'Connections' in ConfigurationUtility: Add "-javaagent:<yourSsmsInstallationPath>/prometheus/jmx\_prometheus\_javaagent-<version>.jar=9099:<yourSsmsInstallationPath>/prometheus/prometheus-exporter.yml" to field 'Additinal System Properties" and save your changes.  
    Note: on windows systems you may replace '/' with '\\\\'
2.  Stop SSMS
3.  Deploy the SSMS.
4.  Start SSMS.
5.  To see the data provided by this javaagent in your webbrowser you must use http://hostnameOfSsms:9099/metrics

The jmx\_prometheus\_javaagent-0.13.0.jar and prometheus-exporter.yml are placed  to the SSMS image. ($SSMS\_INSTALL/prometheus)

Example for prometheus-exporter.yml with filter:

```
whitelistObjectNames: ["com.kobil.ssms.*:*", "java.lang:*", "jgroups:*"]
```

## **Prometheus**

Example of yml file for prometheus

> [!NOTE]
> ```
> # The job name is added as a label `job=<job_name>` to any timeseries scraped from this config.
> - job_name: 'ssms'
> scrape_interval: 30s
> scrape_timeout: 30s
> static_configs:
>  - targets: ['localhost:9099']
> # The job name is added as a label `job=<job_name>` to any timeseries scraped from this config.
> - job_name: 'ssms_svc'
>  scheme: 'https'
>  tls_config:
>  insecure_skip_verify: true
>  scrape_interval: 30s
>  scrape_timeout: 30s
>  static_configs:
>  - targets: ['10.10.0.201:8445']
>  metrics_path: '/ssms-services/metrics'
> # The job name is added as a label `job=<job_name>` to any timeseries scraped from this config.
> - job_name: 'ssms_mgt'
>  scheme: 'https'
>  tls_config:
>  insecure_skip_verify: true
>  scrape_interval: 30s
>  scrape_timeout: 30s
>  static_configs:
>  - targets: ['10.10.0.201:8443']
>  metrics_path: '/ssms-gui/metrics'
> ```