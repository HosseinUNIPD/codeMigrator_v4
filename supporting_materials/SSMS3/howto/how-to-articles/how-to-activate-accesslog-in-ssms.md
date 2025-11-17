# How to activate AccessLog in SSMS

1) Stop SSMS.

2) Open file <installDir>\\tomcat\\conf\\server.xml and add the following to tag "Host":

`<Valve className="org.apache.catalina.valves.AccessLogValve" directory="<Directory with write privileges>" pattern="%h %l %u %t &quot;%r&quot; %s %b %a %T %S %I %X" prefix="localhost_access_log" suffix=".txt"/>`

3) Edit the field `directory` with a path, to which SSMS is allowed to write.

4) Save the changes and start SSMS. Note: No deployment is necessary. But the next deployment will remove your changes. If you want to permanently activate AccessLog, then add the changes to the file <installDir>\\home\\configutil\\server.xml.template (don't forget to deploy!).

5) If a request arrives to SSMS, an entry will be written into the file localhost\_access\_log.<YYYY-MM-dd>.txt

If you want to change the data, which are logged, you must edit "pattern". See for detailed description [https://tomcat.apache.org/tomcat-9.0-doc/config/valve.html#Access\_Log\_Valve](https://tomcat.apache.org/tomcat-9.0-doc/config/valve.html#Access_Log_Valve).

  

Note: The AccessLog will be only written on the node, where you did your changes. So you have to change all nodes in your cluster, when you want to observe all accesses on all nodes.