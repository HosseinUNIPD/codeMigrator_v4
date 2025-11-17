# Maven Setup with webapp-tomcat-starter (IDE agnostic ssms development)

*   [Prerequisites](#prerequisites)
*   [Configuration](#configuration)
    *   [JCE Unrestricted Policy](#jce-unrestricted-policy)
    *   [Development Environment](#development-environment)
        *   [IntelliJ IDEA](#intellij-idea)
        *   [IDE Agnostic or Command Line](#ide-agnostic-or-command-line)
*   [Running SSMS and workspace resolution](#running-ssms-and-workspace-resolution)
    *   [Steps to start SSMS with workspace modules](#steps-to-start-ssms-with-workspace-modules)
    *   [Trouble shooting](#trouble-shooting)
        *   [StackOverflowError on SSMS Start-up](#stackoverflowerror-on-ssms-start-up)
*   [Debugging](#debugging)
    *   [Starting SSMS in Debug Mode](#starting-ssms-in-debug-mode)
    *   [Attaching the Debugger](#attaching-the-debugger)

# Prerequisites

*   jdk8
*   mysql (user:root;password:root for default configuration)
*   jce unrestricted policy
*   maven3
*   projects `ssms, ssms-lib, ssms-app-configuration, lib-codec-iaik, webapp-mgt, webapp-svc, webapp-tomcat-starter` checked out in workspace  
    *   VCS → Checkout from Version Control → <choose project in SVN> → checkout into the same parent directory as SSMS (i.e. all top level projects should be siblings)
    *   File → Project Structure → Modules → Click the small `+` → Import Module → Navigate to project you want to import → Choose `pom.xml` → Next until asked to create new project → Click no
    *   Repeat for each of the projects above
*   modules you want to work on checked out in workspace
    *   Use same procedure as before

# Configuration

## JCE Unrestricted Policy

*   ***Only for Java prior to 1.8u161*** download and copy JCE for java 1.6/1.7/1.8 to every jre/lib/security-directory on your system. Refer this [link](http://suhothayan.blogspot.com.tr/2012/05/how-to-install-java-cryptography.html) for JCE installation instructions.
*   Adjust java.security file to put IAIK on 2nd place in the provider list, increment the rest (security.provider.2=iaik.security.provider.IAIK)

## Development Environment

### IntelliJ IDEA

*   Open ssms-app-configuration project with IntelliJ IDEA
*   Open pom.xml file and comment out the `<scope>provided</scope>` lines for the following dependencies:
    *   `lib-codec-iaik`
    *   `iaik-jce`
    *   `tomcat-embed-{core,logging-juli,logging-log4j,jasper`}
*   To set Maven settings in Windows: copy the file C:\\Users\\husam.albaroudi\\Documents\\ssms\\ssms\\etc\\maven\\setting.xml to the folder C:\\Users\\husam.albaroudi\\.m2 : if your machine could not connect to maven.flexsecure.local; so edit the file C:\\Windows\\System32\\drivers\\etc\\hosts to add a new line as:  192.168.152.66 maven.flexsecure.local
*   Create a new run configuration that runs the `com.kobil.ssms.configuration.embedded.TomcatStarter` class
    
    *   Open "Edit Configurations" window that can be found in "run/debug configurations"
    *   Click on the plus sign that is top of the left pane of the window
    *   Add an "Application" configuration from the opened pop-up
    *   Name the configuration and select the main class as `com.kobil.ssms.configuration.embedded.TomcatStarter` from the left pane
    
    *   Put the arguments → VM Options to run configuration as described for servlet container below:
        
        ```
        -ea -Dworkspace.dir=<YOUR WORKSPACE DIR> -DSSMS_HOME=<YOUR WORKSPACE DIR>/ssms/ssms_install/ssms_home -DSSMS_INSTALL=<YOUR WORKSPACE DIR>/ssms/ssms_install -XX:+CMSClassUnloadingEnabled
        ```
        
    *   As sample for Windows: <YOUR WORKSPACE DIR> should be like : C:\\Users\\husam.albaroudi\\Documents\\ssms\\ ; and surely replaced the "/" with "\\".
        
    *   Choose working directory as `<YOUR WORKSPACE DIR>/ssms-app-configuration`
        
    *   Select `ssms-app-configuration` for "Use classpath of module"
    *   Click OK
    *   Turn off maven tests (i.e. by toggling the `run tests` icon (![](./attachments/Screen%20Shot%202018-05-08%20at%2014.34.01.png)
        
        ) in the maven sidebar (or -dskipTests=true from the command line)
    *   Run the newly created configuration
*   Open running [https://localhost:9000](https://localhost:9000) and configure SSMS

### IDE Agnostic or Command Line

Follow the same steps as in the IntelliJ Idea setup. Instead of creating the run configurations, build the `ssms-app-configuration` project using `` `mvn clean package -DskipTests=true` ``  and run it using `java -jar target/ssms-app-configuration-<version>.jar` and include the VM arguments from the above code block.

# Running SSMS and workspace resolution

Running SSMS means deploying `webapp-mgt` and `webapp-svc` into a (specially prepared) Tomcat instance. These two web-apps depend on the other SSMS modules and package them in their `.war` files. Until now, Eclipse was used to deploy the workspace artifacts into a managed Tomcat. Since IntelliJ IDEA CE doesn't support application servers (and the solution would, again, not be portable) we came up with a different solution using the [Codehaus Cargo Maven Plugin](https://codehaus-cargo.github.io/cargo/Home.html). Cargo is used to download and configure a full Tomcat installation just the way SSMS expects it, deploys dependencies and the web-app jars and starts the server, all from Maven.

To offer this functionality, we created a new project named `[webapp-tomcat-starter](http://svn.flexsecure.local/svn/ssms/trunk/webapp-tomcat-starter/)`. It's a pure maven project, so it contains little more than `pom.xml`s.

## Steps to start SSMS with workspace modules

*   Modify `sun-jaxws.xml` files for both `webapp-mgt` and `webapp-svc` modules (uncomment endpoints of modules to be deployed)
*   Uncomment SSMS module dependencies that you require (e.g. `asm` or `secovid`) in `pom.xml` files of both webapp modules
*   Add SSMS modules that you want to use from the local workspace as submodules in the `webapp-tomcat-starter` POM
*   Insert your SSMS root path (e.g. `<YOUR ABSOLUTE WORKSPACE DIR>/ssms`) inside the `webapp-tomcat-starter/webapp-deployer` POM 
*   Turn off maven tests (i.e. by toggling the `run tests` icon (![](./attachments/Screen%20Shot%202018-05-08%20at%2014.34.01.png)
    
    ) in the maven sidebar (or -dskipTests=true from the command line)
*   Run the goal `mvn install` in the `webapp-tomcat-starter` project

  

**PLEASE NOTE** that only modules that are included in the `modules` section of the `webapp-tomcat-starter pom.xml` will be built and resolved to your current workspace. All other dependencies will be pulled from nexus, and your local changes will be ignored! It would be, of course, possible to include all SSMS modules into `webapp-tomcat-starter` but that would make build/start times very slow.

## Trouble shooting

##### StackOverflowError on SSMS Start-up

If you have such the error below (it was raised in Windows as well as MacOS and Linux) in the following error \[/manager\] application is an example:

```
[INFO] [talledLocalContainer] Caused by: 
java.lang.IllegalStateException: Unable to complete the scan for annotations for web application [/manager] due to a StackOverflowError. 
Possible root causes include a too low setting for -Xss and illegal cyclic inheritance dependencies. The class hierarchy being processed was 
[iaik.pkcs.pkcs1.a->iaik.pkcs.pkcs1.c?iaik.pkcs.pkcs1.a]
```

The solution: delete `iaik_jce.jar` from `jre/lib/ext` (if you added it before, which is not allowed for java8 and later).

# Debugging

Debugging is fully supported inside IDEA (or any other IDE/Debugger that can attach to a remote process). However, due to the fact that SSMS runs inside Tomcat, we need to (1) start tomcat in debug mode and then (2) attach a debugger.

## Starting SSMS in Debug Mode

*   Start `webapp-tomcat-starter` using either the debug profile (i.e. `mvn install -Pdebug`) or using JVM flag called debug (i.e. `mvn install -Ddebug` or `mvn install -Ddebug=true`)
*   After pulling/building dependencies, Tomcat will halt (i.e. stop and wait) until the debugger attaches on port `5005` (can be changed in the `pom.xml` of `webapp-tomat-starter/webapp-deployer`)

## Attaching the Debugger

*   IDEA: Create a new run configuration (Run → Edit Configurations... → Defaults → Remote → <Configure Host and Port> → Apply). Start this run configuration in Debug mode
*   Command Line (jdb): Use the command `jdb -attach 5005` to attach to Tomcat (or, more generally `jdb -attach host:port`)