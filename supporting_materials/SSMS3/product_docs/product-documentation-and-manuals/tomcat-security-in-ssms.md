# Tomcat security in SSMS

Please note that the following description applies to an SSMS standard installations. 

Please refer to [https://tomcat.apache.org/tomcat-7.0-doc/security-howto.html](https://tomcat.apache.org/tomcat-7.0-doc/security-howto.html) on further security considerations on Tomcat 7.

# Web Applications

All web-applications, that are usually shipped with tomcat are removed except for default / root and the web applications that make the SSMS application.

## Access to Root ("/")

Tomcat handles access to root path `"/"` web applications using the `default` servlet. It is configured in $SSMS\_INSTALL/tomcat/conf/web.xml. The `default` servlet is used to deal out static web content by mapping paths to the file system.

Relevant parameters are:

| Parameter | Value | Explanation |
| --- | --- | --- |
| listings | false | Disallows access to directory listings |
| readonly | true | Allows only read-only access to static content. I.e. the verbs PUT, POST and DELETE are prohibited.  |

In standard SSMS installations, the default  servlet deals out the following resources (`$SSMS_INSTALL/tomcat/webappsROOT/`):

| File | Purpose |
| --- | --- |
| error404.html | Custom error pages for German or English language (depending on browser settings; default is German).  <br>Custom error pages only show an error message. Especially tomcat version information is omitted. |
| error404\_de.html |
| error404\_en.html |
| favicon.ico | ![](./attachments/image2021-1-22_15-42-17.png)<br><br>  <br>Favicon to be displayed in browsers navigation bar. |

## Access to /ssms-gui and /ssms-services

SSMS is using Tomcat to provide two web applications: SSMS-MGT and SSMS-SVC. The web applications are mapped to the paths `ssms-gui` and `ssms-services` (default). They handle all traffic to those paths.

# Tomcat configuration

Tomcat configuration is determined by `$SSMS_INSTALL/tomcat/conf/server.xml.` Please note that SSMS Configuration Utility creates this with each deployment from `$SSMS_HOME/configutil/server.xml.template` . Expressions in the template file are expanded with values provided in Configuration Utility. 

Please note that secure configuration depends on what is configured to SSMS Configuration Utility and on what is changed to template file. 

## General settings

Tomcat shutdown port is disabled by default (value '-1').

JVMRoute mechanism is used to add the nodeID to the http session ID. This is required to support session persistence in load balanced environments. 

![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please only use node IDs for SSMS cluster deployment that do not reveal sensitive information to the outside.

## Table of expressions

|     |     |
| --- | --- |
| `${connector.mgt.start}`  <br>`${connector.mgt.end}` | Expanded to `'<!--'` and `'-->',` respectively, if the node is not configured as MGT-node.<br><br>I.e. connectors that are dedicated to MGT-nodes are commented out. |
| `${connector.svc.start}`  <br>`${connector.svc.end}` | Expanded to `'<!--'` and `'-->',` respectively, if the node is not configured as SVC-node.<br><br>I.e. connectors that are dedicated to SVC-nodes are commented out. |
| `${connector.ajp.start}`  <br>`${connector.ajp.end}` | Expanded to `'<!--'` and `'-->',` respectively, if the node shall not be mounted to apache httpd using AJP protocol. |
| `${<port-type>.port}` | Determines the port for respective connector.<br><br>`<port-type>` refers to the four different connectors for `mgt` (default 8443), `svc` (default 8445),  `extSecure` (default 443) or SSMS `SSMS-ext` (default 80).  |
| `${<port-type>.keystoreFile}`  <br>`${<port-type>.keystorePass}`  <br>`${<port-type>.keystoreType}` | Links key store (private key) that is used for TLS as determined in Configuration Utility.<br><br>`<port-type>` refers to the four different connectors for `mgt` (default 8443), `svc` (default 8445) and `extSecure` (default 443). |
| `${mgt.truststoreFile}`  <br>`${<port-type>.truststorePass}`  <br>`${<port-type>.truststoreType}` | Links trust store (trusted certificates) that is used for TLS-Client-Authentication as determined in Configuration Utility. This is only available for `MGT` port type. I.e. when accessing `SSMS-MGT` via GUI or management SOAP. |
| `${<port-type>.URIEncoding}` | URL encoding scheme as determined in SSMS Configuration Utility.<br><br>`<port-type>` refers to the four different connectors for `mgt` (default 8443), `svc` (default 8445), `extSecure` (default 443) and `ext` (default 80) |

# Security on File level

Installation and configuration of SSMS requires root privileges. Tomcat instance starts under root user to be able to bind privileged ports (like 80,443) and then falls back to special "ssmsuser" that was created during installation. Access permissions are made such that ssmsuser can only access directories and files that are required for operation. Additional files, as required during installation and configuration, are not accessible. 

File permissions are set during installation according to the following script:

```
# setting script variables
# set ssms user & group
SSMS_USER=ssmsuser
SSMS_GROUP=ssmsuser
# set root
ROOT_USER=root
ROOT_GROUP=root
# set home directory
SSMS_INSTALL=/opt/KOBIL/SSMS
SSMS_HOME=/opt/KOBIL/SSMS/home

# enable printing of executed commands
set -x

# everything is owned and can be executed by root
chown -R $ROOT_USER:$ROOT_GROUP $SSMS_INSTALL
chmod 775 $SSMS_INSTALL
chmod -R 770 $SSMS_INSTALL/*

# allow ssmsuser group to execute java
chgrp -R $SSMS_GROUP /opt/KOBIL/SSMS/jre
chmod -R 750 $SSMS_INSTALL/jre

# allow ssmsuser group to execute tomcat
chgrp $SSMS_GROUP $SSMS_INSTALL/tomcat
chmod 750 $SSMS_INSTALL/tomcat

# read and execute only for ssmsuser group
chgrp -R $SSMS_GROUP $SSMS_INSTALL/tomcat/bin
chmod -R 750 $SSMS_INSTALL/tomcat/bin

chgrp -R $SSMS_GROUP $SSMS_INSTALL/tomcat/lib
chmod -R 750 $SSMS_INSTALL/tomcat/lib

chgrp -R $SSMS_GROUP $SSMS_INSTALL/tomcat/endorsed
chmod -R 750 $SSMS_INSTALL/tomcat/endorsed

# tomcat conf should be read only,
# but the Catalina folder is created over here as well
chgrp $SSMS_GROUP $SSMS_INSTALL/tomcat/conf
chmod 750 $SSMS_INSTALL/tomcat/conf

chgrp $SSMS_GROUP $SSMS_INSTALL/tomcat/conf/*
chmod 640 $SSMS_INSTALL/tomcat/conf/*

chgrp -R $SSMS_GROUP $SSMS_INSTALL/tomcat/conf/Catalina
chmod -R 770 $SSMS_INSTALL/tomcat/conf/Catalina

# read only access to webapps
chgrp -R $SSMS_GROUP $SSMS_INSTALL/tomcat/webapps
chmod -R 750 $SSMS_INSTALL/tomcat/webapps

# tomcat specific folders are owned by the ssmsuser
chown -R $SSMS_USER:$SSMS_GROUP $SSMS_INSTALL/tomcat/logs
chmod -R 770 $SSMS_INSTALL/tomcat/logs

chown -R $SSMS_USER:$SSMS_GROUP $SSMS_INSTALL/tomcat/temp
chmod -R 770 $SSMS_INSTALL/tomcat/temp

chown -R $SSMS_USER:$SSMS_GROUP $SSMS_INSTALL/tomcat/work
chmod -R 770 $SSMS_INSTALL/tomcat/work

# give ssmsuser group access to the ssms manifest.xml files
chgrp $SSMS_GROUP $SSMS_INSTALL/manifest.xml
chmod 640 $SSMS_INSTALL/manifest.xml

# read access for everybody on modules
chgrp -R $SSMS_GROUP $SSMS_INSTALL/modules
chmod -R 755 $SSMS_INSTALL/modules

# read access for everybody on doc
chgrp -R $SSMS_GROUP $SSMS_INSTALL/doc
chmod -R 755 $SSMS_INSTALL/doc

# allow ssmsuser group to access SSMS_HOME and all folders below
chgrp -R $SSMS_GROUP $SSMS_HOME
chmod -R 750 $SSMS_HOME

# allow ssmsuser group full access to SSMS_HOME/logs
chmod -R 770 $SSMS_HOME/logs

# allow ssmsuser group full access to SSMS_HOME/diagnostics
chmod -R 770 $SSMS_HOME/diagnostics

# allow ssmsuser group full access to SSMS_HOME/reporting
chmod -R 770 $SSMS_HOME/reporting

# allow ssmsuser group full access to SSMS_HOME/ehcache
chmod -R 770 $SSMS_HOME/ehcache


```