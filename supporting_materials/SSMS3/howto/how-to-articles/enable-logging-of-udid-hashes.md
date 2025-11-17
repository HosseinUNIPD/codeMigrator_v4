# Enable logging of UDID-hashes

This page shows, how to enable logging of UDID-hashes, if required in the course of SSMS maintenance tasks. When enabled, SSMS will log non-private information about the different mAST-devices that connect to the SSMS. This data gets analyzed by KOBIL to constantly improve the quality of the products. 

Logging of UDID-hashes is disabled by default. 

There are two possibilities to enable the logging of UDID-hashes:

*   Add an 'Additional Logger'
*   Adjust the logging configuration of the SSMS SVC WEBAPP

The easiest way to enable the logging of UDID-hashes is to add an 'Additional Logger' in the 'Advanced-Settings' of KERNEL. Alternatively, you can directly configure the logging configuration of the SSMS SVC WEBAPP. 

In all cases, SSMS will produce a log file called 'deviceBinding-SVC.csv' in <SSMS\_HOME>/logs/ that you can ship to KOBIL maintenance as requested.

  

Step-by-Step-Manual

### Adding an 'Additional Logger' (recommended)

*   Go to SSMS-view - Administration/Advanced Settings
*   Find the setting 'Additional Loggers' (Containing a semicolon separated list)
*   Add the value 'DeviceBindingLogger'
*   Save the settings

### Adjust the logging configuration of the SSMS SVC WEBAPP:

#### Variant A:

*   Stop SSMS
    
*   Adjust the file /<SSMS\_INSTALL>/tomcat/webapps/ssms-services-war/WEB-INF/classes/log4j2.xml
    
    *   Change the log level of the 'DeviceBindingLogger' to INFO level.
*   Start SSMS

> [!INFO]
> The changes are getting lost, when deploying SSMS from the Configuration Utility again. So this way is best suited for enabling the logging for a short-term period.

#### Variant B:

*   Stop SSMS
    
*   Adjust the file /<SSMS\_INSTALL>/configutil/webapps/svc/WEB-INF/classes/log4j2.xml
    
    *   Change the log level of the 'DeviceBindingLogger' to INFO level.
*   Deploy SSMS
    
*   Start SSMS
    

### Log entry format

A sample log entry looks like this:

```
2022-05-19T08:21:12.717+0000|6968|13|b9892ac339445404065ea36d867c31f1a75fe43bc88c3aa664e3f9bba94fc14e|MAC_OS|10.15.7|Apple: iMac16,1|null  
  

```

The fields are separated by "|" pipe characters:

*   Timestamp
*   DeviceId
*   ??? (13)
*   hashed UDID
*   Device OS
*   Device OS Version
*   Device Brand
*   ??? (null)

## Verwandte Artikel

*   Page:
    
    [AST Protocol Version 2 Specification](/confluence/display/SSMS/AST+Protocol+Version+2+Specification)
    
*   Page:
    
    [Enable logging of UDID-hashes](/confluence/display/SSMS/Enable+logging+of+UDID-hashes)