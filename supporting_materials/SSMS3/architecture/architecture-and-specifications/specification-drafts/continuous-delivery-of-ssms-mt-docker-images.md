# Continuous Delivery of SSMS-MT docker images

|     |     |
| --- | --- |
| Target release | SSMS-MT-3.0.0 and subsequent |
| Epic |     |
| Document status | **DRAFT** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer | [David Sere](https://documentation.kobil.com/confluence/display/~david.sere) |
| Developers | SSMS Team |
| QA  |     |

# Rationale

As the main (if not only) types of artifacts in SSMS-MT delivery, we will provide docker image(s), helm charts and documentation. 

Creation of docker images currently requires manual intervention, when preparing an installer and applying it to the base image. Based on this image, the SSMS Configuraiton Utility apply configuration in a format that SSMS as well as tomcat requires and pack the webapp archives (war) for webapp-mgt and webapp-svc. However, the maven projects for webapp-mgt and webapp-svc are already capable of composing the webapp archives, as this is used for workspace deployments. 

The goal is to automate the process of creating a complete docker image. The build (pipeline) will be triggered in the CI platforms (Jenkins and GitLab). 

# Technical Parameters

*   We will use maven / jenkins for all java-based projects as well as for assembling those artifcats. 
*   We will use GitLab for creating and pushing the docker image, GitLab provides better tooling here. 
*   We will maintain helm charts in GitLab, as they are simply something to check out
*   We will take a base image with linux, JRE and Tomcat8 as well as suitable layout as given (and later on see, how to automatically prepare such images with different versions / updates of the components)
*   The image will consist of all SSMS core modules. These are Kernel, SVM, ASM, SecOVID, SOM and PAM. However, we will start with KERNEL, SVM and ASM in first place and add the latter one in a later version. 

# Scope

Target is to set up a build pipeline, implement the missing stage(s) and adjust the exiting stages (including code) to make it work. 

## Pipeline

The targeted pipeline looks like this: 

![](./attachments/image2020-4-9_15-50-28.png)

## Existing stages "as is"

We already have pipeline steps and jenkins jobs for the following artifacts that can be used "as is":

*   Libraries (implemented by KOBIL) like lib-codec-iaik, lib-kobil-utils, lib-XXX-soapclient
*   SSMS-Modules
*   DB-Migration

## Existing stages that require adjustments

The following stages exist, but require adjustments:

*   **webapp-mgt, webapp-svc:**
    *   Currently, all required modules but KERNEL are commented out. Task is to include SVM and ASM with proper version in first place, later on SecOVID, SOM and PAM are to follow. 
*   **Configuration Utility:**
    *   Here the "headless" part has to be adjusted so that the step to compile (download) modules and the step to prepare the webapps can be omitted. Instead, webapp-mgt and webapp-svc will be composted by respective jenkins jobs and simply added to the assembly.  
        I.e. all changes that would be applied to the content of the webapp war files or to modules that would be added to the webapp war files, need to be omitted. 
    *   Additionally, webapps and / or modules do not need to be backuped.
    *   ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note that above changes only need to be applied to the headless CU. The UI based CU will not be used in this context.
    *   ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note that the existing mode of operation of the headless CU must not be destroyed. Leaving out certain steps should be controlled by a parameter during startup. When all works fine, we can remove the old mode of operation.

## Base Image

A candidate for a base image is already available: tomcat:7.0.103-jdk8-openjdk-slim

## New stages

### SSMS assembly

The assembly stage has to be implemented from scratch. The goal is to create an assembly (tarball or zip) that contains all required files in the correct structure so that it can just be applied to the base image to complete it. 

![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note that the target image may have a different structure about where JRE binaries are installed as well as where the tomcat is installed. We favor using standard base images over the special structure of the SSMS at the moment. 

The new stage shall be implemented based on maven / using assembly plugin. Assembly will be carried out as a Jenkins job. Resulting assembly shall be put to nexus repository with a proper versioning scheme (same versioning scheme as for existing SSMS artifacts). 

### Preparation of SSMS docker image

The task of this stage is to pull in the configured base image as well as the (versioned) SSMS assembly and apply it to the image. Additionally, all required adjustments (like file permissions) need to be applied as well.

The result of the stage will be a docker image that is pushed to the pipeline. ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note that we need to distinguish SNAPSHOT images from release (candidate) images by means of the versioning scheme. 

Please note that the version of the image will change independently of whether the SSMS assembly has changed (i.e. has a new version), the base image has changed (i.e. has a new version) or both. It will most likely not be possible to keep the versions in sync with that of the SSMS itself. 

The stage shall run in gitlab, as it is easier to manage docker images in the gitlab environment. Additionally, we use gitlab as our main repository for docker images.

# TODOs / Open Issues

*   SSMS.lax is pretty much woven into CU processes. It might be good to keep the file for a while, although no Install Anywhere artifacts are technically used. 
*   How do we provide license files (KOBIL license agreement as well as 3rd-party licenses)
*   When we use webapp-{mgt,svc} to compile the webapps, we need to remove respective deployment step from (headless) CU.
*   How shall we handle the usage of the MySQL database driver: It must not be provided by KOBIL, as the customer has to by a license before adding it. Is it already downloaded from external during (initial) startup of CU?
*   Shall we add build numbers to the versioning scheme? 

# Previous work / status-quo

*   Overview over the current CI approach is described here: [03 - AT - Server - SSMS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19103794)
*   Details about current CI implementation are given here: [SSMS 2 Continuous Integration](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19104023) and here: [SSMS maven structure](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=13303992)