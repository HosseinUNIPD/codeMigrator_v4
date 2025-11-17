# SSMS Diagnostics

SSMS provides the feature SSMS Diagnostics as a convenient way to gather relevant information of the system in the course of support cases. 

# Introduction

In the course of support cases and analysis, it is important to know current configuration of the SSMS cluster. SSMS Diagnostics provides easy access to that. The functionality is accessible from the SSMS UI in the View Administration → Information. When using the function, SSMS collects all relevant information from each node of the Cluster and assemble it to an archive file that is offered for download.  

  

> [!NOTE]
> *   [Introduction](#introduction)
> *   [Overview](#overview)
>     *   [Using SSMS Diagnostics](#using-ssms-diagnostics)
>     *   [Content of the Diagnostics](#content-of-the-diagnostics)

# Overview

The feature SSMS Diagnostics allow easy access to the current configuration of the SSMS cluster. When using the function, SSMS assembles an archive containing configuration files as well as log files. 

## Using SSMS Diagnostics

The function is available on the view Administration → Information via the button "Diagnostics". 

![](./attachments/image2020-5-13_12-23-3.png)

In the modal dialog you need to specify the date, the diagnostics data needs to be assembled for. The default is today.

When you click "Create Diagnostics", the relevant data is fetched from all SSMS nodes in the cluster and prepared as one archive file. 

You can download the archive file with "Download Diagnostics", when the assembly completed. 

> [!INFO]
> The specified date does only affect the log files that are put to the assembly. The assembled configuration files always provide the current status independently of the date that was picked.
> If you specify the current day, the currently active logs are assembled. If you pick a date in the past, the logs are picked based on the timestamps of the log files. If a log file is not present anymore for the given timestamp, it will be omitted.

> [!WARNING]
> Please note that cluster nodes will be skipped, if they are not accessible in the cluster, when assembly takes place.

> [!WARNING]
> Please note that kubernetes-based deployments of SSMS do not store the ssms-MGT and ssms-SVC logs to the disk but exposed to the stdout of the container. Hence, they will not be included in the assembled Diagnostics. Please use intended kubernetes functionality to access those logs.

## Content of the Diagnostics

The Diagnostics is exported as a ZIP archive with the name `diagnostics_<timestamp>.zip` with `timestamp` being of the format `yyyy-mm-dd_HHMMSS`. The archive contains one ZIP archive for each node that is included in the assembly. 

The ZIP archives of the nodes have the naming scheme `MGT_<nodeId>.zip` or `SVC_<nodeId>.zip`, respectively.

In the following table,

*   <nodeId> refers to the SSMS node the file was retrieved from.  
*   <moudle> distinguishes installed modules
*   <type> distinguishes node type

| File | Depends on Date | tenant scope | Description |
| --- | --- | --- | --- |
| <nodeId>\_<module>\_settings.xml | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MASTER  <br>sub-tenant | Contains advanced settings of installed modules. Settings that contain secrets are removed.<br><br>If accessed in the scope of a sub-tenant, only those settings will be shown that are accessible by the sub-tenant. |
| <nodeId>\_config.xml | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MASTER | Contains local config.xml file of respective node. Contains configuration that is required during startup and before database access is possible (e.g. database credentials, pool settings, DNS / IP settings, node-related settings). <br><br>While DB encryption key is masked and not exported, the following secrets are contained.<br><br>*   encryptedMgtPassword → encrypted password for accessing database in MGT-node context<br>*   encryptedSvcPassword → encrypted password for accessing database in MGT-node context<br>*   setup.password → encrypted password for configuration utility installed on that node.  <br><br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}Please note that above passwords may be found in clear text in new installations, when they are set from installer. They will be removed upon first start of the node and not be part of the export.   |
| <nodeId>\_ehache-SVC.xml | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MASTER | Contains 2nd-level databse cache settings. |
| <nodeId>\_maxConfigValues | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MASTER | Contains base values for scalability factor setting in Configuration Utility. Provided values map to scalability factor 10.  <br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note that connection pool related are currently not used, they can be explicitly configured and are reflected in <nodeId>\_config.xml. |
| <nodeId>\_<type>\_diagnostics.xml | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MASTER | Contains information about version and state of all modules installed on that node.<br><br>Contains metrics measured, when diagnostic file was created, that are relevant in the context of installed modules. |
| <nodeId>\_server.xml | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MASTER | Contains server.xml that is used to start tomcat. <br><br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Won't be present in docker-based installations |

Further Chapters  

  

* * *

  

  

  

![](./attachments/image2020-5-13_12-23-3.png)