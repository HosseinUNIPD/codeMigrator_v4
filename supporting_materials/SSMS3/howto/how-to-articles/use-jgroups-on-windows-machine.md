# use jgroups on Windows machine

With new versions of jgroups, it is not possible anymore to form a cluster using localhost network (127.0.0.1) out of the box. When running on Linux, you can set a special route so that multicast is also supported over localhost network. I did not test this up to now. 

When running on Windows, I did not find a way to put such a route. To work around this issue, you can install Windows test loopback adapter. It will provide you with a simulated network interface that you can assign to an IP address (which you can then map to a name in your etc/hosts file). Using this, you can easily use jgroups without having to adapt your hosts file, if you switch networks. 

## Step-by-step guide

1.  Install ***Microsoft KM-TEST Loopback***  
    1.  Go to Device Manager
    2.  Click ***Action*** → ***Add legacy hardware***
    3.  Click ***Next*** on welcome screen
    4.  Choose "***Install the hardware that I manually select from a*** **list**" and click on ***Next*** 
    5.  scroll down and select ***Network*** ** adapters** from the offered common hardware types and click on ***Next***
    6.  select ***Microsoft*** as the manufacturer, and then select ***Microsoft KB-TEST** **Loopback*** adpater card model, click on ***Next***
    7.  click on ******Next***  
        ***
    8.  click on **Finish**
2.  Now you see a new network device in your Networkconnections (for me it was Ethernet 4 Microsoft KM-TEST Loopback).   
    1.  Right click on it and choose***Properties***
    2.  Select ***Internet Protocol Version 4 (TCP/IPv4)*** and click on ***Properties***
    3.  Manually configure an ***IP-address and a network mask***; you can omit gateway and DNS-servers. Please chose an IP network range that is not used elsewhere. 
3.  Optionally open ***system32/drivers/etc/hosts*** in an editor and put a name binding to the newly created IP address (this way you can configure your SSMS for the host name and you can easily switch IP addresses, if required). 

## Related articles

*   Page:
    
    [How to release SSMS](/confluence/display/SSMS/How+to+release+SSMS)
    
*   Page:
    
    [Timeouts on AST Protocol](/confluence/display/SSMS/Timeouts+on+AST+Protocol)
    
*   Page:
    
    [Update SSMS Roadmap](/confluence/display/SSMS/Update+SSMS+Roadmap)
    
*   Page:
    
    [Running SSMS Project with Eclipse IDE](/confluence/display/SSMS/Running+SSMS+Project+with+Eclipse+IDE)
    
*   Page:
    
    [Load Testing – Next Generation](/confluence/pages/viewpage.action?pageId=41321013)