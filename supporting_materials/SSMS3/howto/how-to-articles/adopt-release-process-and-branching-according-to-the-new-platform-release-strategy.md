# Adopt Release Process and Branching according to the new platform release strategy

The major change of the new platform release strategy ([01 - PRS - General Definitions](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=13305699)) to SSMS release processes is that hotfixes must not contain features anymore. I.e. if the last part of the SSMS or a module version increases,  
then only bug- and security fixes are shipped. This may include platform updates (like tomcat), if required for a security fix,  
but the general intention is that hotfix releases can be installed by customers without incurring significant testing or integration effort on the customer's side.

Any feature will then be either shipped as minor or major version update.

Hotfixes are delivered for the most current as well as for the so called "Long Term Support" (LTS) minor versions of a major version.  
If a new LTS version for a major is declared, the previous one is discontinued with a grace period. Non-LTS minor versions are replaced immediately with a subsequent minor.

Release process complying to the new platform release strategy:

*   There will be a release branch for the LTS version. The release branch only accepts hotfixes (e.g. release branch for SSMS 2.8 / modules 2.1). We might consider putting "-LTS" to the branch name as well as to the CI job names.
    *   For the current LTS branch (2.8) we are only adjusting the names (ssms-2\_8-LTS; ssms-2\_8-LTS-IT) of the regarding Jenkins view
    *   For the next LTS branch we will put "-LTS" to the branch name as well as to the CI job names.
*   Features are always developed from TRUNK using feature branches. However, if features are very small and maintenance of a feature branch yields too much overhead, they can be directly implemented in TRUNK.
*   Features get released by creating a new release branch from TRUNK. If the previous minor is LTS, a new branch must be created as the release branch for the latest minor. If not, the existing release branch for the latest minor is reused, i.e. promoted to the new minor version.
    
*   TRUNK is much as possible in Sync with the latest minor release.
*   In case of a feature release, we will always provide a complete installer. All module versions will be updated to the according installer version. That means each module will be released no matter if there are changes or not.
    
    *   For the future we want to avoid releasing all libraries in case of a feature release. A library should only be released in case of changes. This is currently not possible because the libraries are depending on the SSMS project. There is already a ticket (SSMSMAINT-296) to fix this issue.
        

When a new major release is started, additional topics require to be defined and modeled:

*   The creation of a new major release does not discontinue support for any minor of the previous major (LTS support window is defined independently; It might even happen that there are new minors or new LTSs are defined)
    
*   TRUNK shall then be aligned with the latest minor of the latest major.
*   It might be necessary to replace the role of TRUNK for the previous major with a new development branch for this major.
*   It cannot be expected that bug fixes can be technically merged from one major to the other. "Ref"-Tickets in this situation may contain more then just merge and test efforts. They should maybe be marked differently.
    

How to handle ref. tickets:

*   Ref. tickets for features are not any longer required.
*   Ref. tickets for bugs are only required if we really want to fix a bug in the according version.
*   For other bugs we will create only a ticket for the regarding trunk version and set all "Affects Version/s" (e.g. for SSMS 2.8 and trunk version). "Fix Version/s" will be set only to the regarding trunk version in this case, because there will be no fix for other branches (e.g. SSMS 2.8).
    

## Verwandte Artikel

*   Page:
    
    [SSMS 2.13.x (Sparda)](/confluence/pages/viewpage.action?pageId=67380278)
    
*   Page:
    
    [SSMS 2.12.x](/confluence/display/SSMS/SSMS+2.12.x)
    
*   Page:
    
    [SSMS-3.4.\*](/confluence/pages/viewpage.action?pageId=50269026)
    
*   Page:
    
    [SSMS 2.8.x](/confluence/display/SSMS/SSMS+2.8.x)
    
*   Page:
    
    [SSMS 2.11.x](/confluence/display/SSMS/SSMS+2.11.x)