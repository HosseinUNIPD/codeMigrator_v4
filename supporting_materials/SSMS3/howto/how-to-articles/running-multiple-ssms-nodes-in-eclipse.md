# Running multiple SSMS nodes in Eclipse

Many aspects of SSMS are influenced by the cluster communication. This guide shows, how to set up multiple SSMS nodes in your Eclipse IDE, so that you can 

## Step-by-step guide

Take the following steps:

1.  Create an empty project in eclipse project explorer  
    (I called mine "XX\_SSMS\_INSTALL", but you can freely chose youre name).
2.  Copy ssms\_install folder from your checked out ssms project to the newly created project and rename it to your needs.  
    (I am using "install\_second" as folder name, for example).
3.  Optionally, you can rename the contained "ssms\_home" folder in "home", as it leads to shorter paths. In the following I will refer to it as "home"-folder.
    
    > [!INFO]
    > In my workspace, I am not using ssms/ssms\_install for running SSMS in my workspace at all, but put everything to XX\_SSMS\_INSTALL with the following advantages:
    > → ssms/ssms\_install is not changed and does not appear when synchronizing ssms with repository.   
    > → I have the same structure for all SSMS nodes in one place.   
    > → I can put ssms installation folders under version control (I am using GIT and therefore I have created me a personal GIT project in GIT lab)
    > And the following disadvantages:
    > → I need to manually adopt changes in ssms/ssms\_install to my local copies (i.e. using WinMerge or eclipse built-in comparison).  
    > → It is sometime hard to get configuration done correctly: It is so easy to have one SSMS\_HOME or SSMS\_INSTALL point to the wrong folder.
    
4.  In each copied "home"-folder, open the file home/configutil/config.xml and remove the <node>...</node> tag.  
    We will re-created the using the Configuration Utility later on.
    
    > [!INFO]
    > If you are adding a node to an already installed SSMS node, make sure that you have copied the config.xml of the working configuration and that you do not mess up with the db settings (including db-encryption).
    
5.  For each new SSMS node create a "Run Target"  for tomcat starter as well as a tomcat server in your Eclipse as described in [Running SSMS Project with Eclipse IDE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3899781), but with the following changes:  
    SSMS\_INSTALL and SSMS\_HOME must point to the respective copies (both TomcatStarter and Server Configuration).  
    In my example this would be:
    
    > [!NOTE]
    > ```
    > -DSSMS_INSTALL=${workspace_loc}/XX_SSMS_INSTALL/install_second
    > -DSSMS_HOME=${workspace_loc}/XX_SSMS_INSTALL/install_second/home
    > ```
    
    > [!INFO]
    > You should give suitable names to the Run Configuration for tomcat starter, the server name (first dialog, when defining the server) and to the server's foldername under "Servers" in your Eclipse workspace (also in first dialog).
    > I called my CU Run Configuration "cu\_home\_second", chose the server name "SSMS\_SECOND" and used the folder name "Servers/SSMS\_SECOND-config"
    
6.  Configure your node using CU. Please make sure to give each node an individual set of ports like 
    1.  {80, 443, 8443, 8445} for the first node and 
    2.  {10080, 10443, 18443, 18445} for the second node. If you need to configure AJP13 port, it needs to be different for each node as well (8009, 18009, ...). 
7.  Configuring your server (sub folder of "Servers/")  
    1.  Configuration is the same as in a one-node-setups (see [Running SSMS Project with Eclipse IDE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3899781)). Please make sure to use the right folders  
        (e.g. XX\_SSMS\_INSTALL/install\_second to take server.xml from and Servers/SSMS\_SECOND-config folder to change server.xml in).
8.  Adjust server.xml as described in [Running SSMS Project with Eclipse IDE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3899781).  
    Additionally, make sure to change the tomcat "shutdown" port for each new node manually. In the server.xml change "<Server port="8005" shutdown...>".  
    E.g., you can use port="18005" for the next node and so on. 
9.  Try running each new node individually.

> [!INFO]
> You should now be able to start each node in parallel. However, you should not run more than one node in the debugger, as it would be hard to work with breakpoints, otherwise.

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