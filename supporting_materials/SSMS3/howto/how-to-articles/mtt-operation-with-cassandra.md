# MTT: Operation with Cassandra

# Manually stop embedded Cassandra on Windows

If you kill MTT process from your IDE, it sometimes happens that the embedded Cassandra is not properly stopped. This zombie then prevents you from starting your program again.

This how-to shows, how to manually stop (kill) Cassandra process.

## Step-by-step guide

> [!WARNING]
> You need to do these steps using Windows Powershell.

1.  Locate the executable of the embedded Cassandra: 
    
    > [!NOTE]
    > ```
    > cd <mtt basepath>\.cassandra-mttdata\apache-cassandra-<Version>\bin
    > ```
    
2.  In this folder, you should find a PID file like \`46be77c2-02af-4b03-863d-292e885def51.pid\` (of course, the UUID is usually different). It contains the process Id of the Cassandra process:
    
    > [!NOTE]
    > ```
    > D:\> type .\46be77c2-02af-4b03-863d-292e885def51.pid
    > 19228
    > ```
    
3.  Kill the process using the PID
    
    > [!NOTE]
    > ```
    > D:\> stop-process -Id 19228
    > ```
    

  

* * *

# Run with stand-alone Cassandra

The default MTT comes with an embedded version of Cassandra. If you encounter getting the embedded version running (it simply does not start), you can also set up an ordinary stand-alone installation of cassandra and tell MTT how to connect to is.

This section describes how to accomplish that.

Following versions are successfully used by developers:

*   3.11.4 with MTT "Partitioning 2.2.0-SNAPSHOT:r60343" (probably future asm-mtt 3.0) on Windows 7 SP1 x64

## Step-by-step guide

1.  Download and install Apacha Cassandra from the [official download page](http://cassandra.apache.org/download/). Although, there is nothing written about windows installation, you can simply extract files from the downloaded zip file.  
    You find batch (Windows) and shell (Unit) scripts for managing cassandra inside *bin* folder within your installation folder.
2.  Start cassandra
3.  Configure cassandra connection for your MTT using configuration parameters *cassandraHost* and *cassandraPort*, e.g
    
    <cassandraHost>127.0.0.1</cassandraHost>
    
    <cassandraPort>9042</cassandraPort>
    
4.  Make sure, you have network access to the cassandra instance and start MTT, which now use your dedicated instance instead of the embedded version.

  

* * *

## Related articles

  

*   Page:
    
    [Running SSMS Project with Eclipse IDE](/confluence/display/SSMS/Running+SSMS+Project+with+Eclipse+IDE)
    
*   Page:
    
    [Fix PKCS#12 issue "Keystore contains too many certificates"](/confluence/pages/viewpage.action?pageId=56198852)
    
*   Page:
    
    [Caveats when using intellij with SVN](/confluence/display/SSMS/Caveats+when+using+intellij+with+SVN)
    
*   Page:
    
    [Development Guidelines](/confluence/display/SSMS/Development+Guidelines)
    
*   Page:
    
    [Adjust maven config after migration to Nexus 3](/confluence/display/SSMS/Adjust+maven+config+after+migration+to+Nexus+3)