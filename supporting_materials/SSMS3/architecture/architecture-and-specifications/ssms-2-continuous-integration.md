# SSMS 2 Continuous Integration

Outline of the current status of the build process: 

*   Build tool is [maven](https://maven.apache.org/)
    *   Some notes on maven structure: [SSMS maven structure](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=13303992)
    *   Build tool runs all lifecycle phases of a build including release process (i.e. technically creating a release candidate, as QA has not been done at that stage)  
        (buildnumber + SVN sync, compile, testcompile, surefire (=junit-tests), surefire (=integration tests), javadoc (sourcecode documentation) + apidoc (javadoc for SOAP-APIs and older REST-APIs + swagger for newer REST-APIs), assembly of packages (libraries + modules + web container + installer (partially))
    *   maven distinguishes between SNAPSHOT and release Artifacts (including putting them to separate artifact stores; see nexus)
    *   maven also manages dependencies (3rd party + KOBIL) 
*   Creation of an installer is based on InstallAnywhere (→ [https://kred01.kobil.com/projects/ssms/wiki/InstallAnywhere](https://kred01.kobil.com/projects/ssms/wiki/InstallAnywhere)) 
    *   Composition of the installation package (defining the rules and defining the installation dialog) is done in the InstallAnywhere tool suite (that is hosted on a dedicated windows machine). This is a manual step.
    *   Actually packaging the installer then happens in a special maven project 
*   IDE integration
    *   Eclipse creates Eclipse project configurations from the maven's configurations (pom.xml). 
    *   See also [Running SSMS Project with Eclipse IDE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3899781).
    *   This basically means that you can run more or less everything in Eclipse already (there is also some support for Intellij, but we'd need the ultimate license to have fully support of what we're doing.)
    *   You can also always run everything on command line using the maven tool
*   Build-chain is run on Jenkins server [http://jenkins.dev.kobil.com:8080/jenkins](http://jenkins.dev.kobil.com:8080/jenkins) (the old one in Darmstadt for SSMS 2.6 and 2.7 [http://ci.flexsecure.local:8080/jenkins/](http://ci.flexsecure.local:8080/jenkins/))
    *   There is build definitions for all libraries and modules for the following branches: TRUNK, SSMS 2.6 release branch, SSMS 2.7 release branch, SSMS 2.8 release branch, as well as for certain feature branches. 
    *   Build rules are:
        *   On commit build SNAPSHOTs, run unit tests, provision SNAPSHOTs to nexus (clean deploy site). Upstream-dependencies will automatically be triggered. 
        *   On schedule (over night; we need to distribute the branches over the week due to resource limitations) build SNAPSHOTs, run unit test, run IT tests, provision SNAPSHOTs to nexus
        *   We always run coverage and static code analysis with each build
    *   Release builds are done from the command line according to the process [https://kred01.kobil.com/projects/ssms/wiki/Processes](https://kred01.kobil.com/projects/ssms/wiki/Processes) and documented here: [https://kred01.kobil.com/projects/ssms/wiki/SSMS\_Releases](https://kred01.kobil.com/projects/ssms/wiki/SSMS_Releases)
    *   Technical release process is described here: [http://svn.flexsecure.local/svn/ssms/trunk/ssms-documents/development/howtos/howto-ssms-release.txt](http://svn.flexsecure.local/svn/ssms/trunk/ssms-documents/development/howtos/howto-ssms-release.txt)
    *   Release process requires that all Unit-Tests and all IT-Tests run without error (I.e. test documentation matches the recorded one from Jenkins on the dedicated lib / module including IT tests)
*   Artifacts are managed in our nexus server ([nexus.jenkins.dev.kobil.com:8080/nexus/](http://nexus.jenkins.dev.kobil.com:8080/nexus/))
    *   It contains a history of SNAPSHOT builds per branch (that is built on jenkins) in the so called SNAPSHOT repository
    *   it contains all libraries and modules in their (pre-) released version in the pre-release reporistory. 
    *   Originally, the idea was to publish releases to the release-repository after QA acceptance. This is not done at the moment. 
    *   Pre-Release and Release repository ensure that an artifact in a version can only be provided once. 

## Test Process

*   Unit-Tests do not require any external component. They should run fast and developers are encouraged to run them frequently (from IDE). However, they are also always run "on commit" on Jenkins
*   IT-Tests require require environment (MS SQL Server, MySQL and Oracle databases, ABS on a TSE) 
*   All IT-Tests that require nothing but a database are also run as Unit-Test using HSQL in-memory database. 
*   Tests do not cover: 
    *   Mass / load / performance tests (→ manual system)
    *   integration with a "real" app (we use simulations)
    *   SOAP calls are not going over the line (we mock the SOAP handling of JAX-WS and call the b2b methods directly in our IT tests. However, this is sufficient for testing principal functionality, error behavior and boundary value tests)
*   KTU (ET) run tests that can also include a "real" SDK. KTU tests can run against an SSMS running in an IDE as well as an installed SSMS. KTU tests are done by Dev in the course of RC preparation and repeated by QA (if systems, especially the AST-XML-RPC apps run).

## Build and Test Handling in Newer Modules (Outlook)

Newer modules, like the partition router, differ here:

*   They are hosted in GITlab
*   Their build-chain runs in GITlab (still maven-based)
*   Docker images are created and registered to the GITlab registry
*   We use SonarCube to introspect code quality and watch out for bugs.