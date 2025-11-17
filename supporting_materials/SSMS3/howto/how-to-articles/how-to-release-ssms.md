# How to release SSMS

In the following, the relevant paper work for releasing SSMS is described. 

## Step-by-step guide

SSMS-Releases are managed in Tickets in Project [https://documentation.kobil.com/jira/projects/MUL/summary](https://documentation.kobil.com/jira/projects/MUL/summary).  
For each release a ticket is maintained, the summary of which begins with "QC:":  

| Key | Summary | T   | Created | Updated | Due | Assignee | Reporter | P   | Status | Resolution |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+%3D+Story+and+Summary+%7E+%22QC%3A%22+and+resolution+is+empty+&src=confmacro)

Each QC-ticket has a QA\_Relelease.zip attached containing the test reports of the individual modules attached. 

Respective release notes are managed in confluence: [Release Notes](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=43889984)

## Preparation step

1.  Ensure that release notes are complete:
    1.  Cross-check Feature/Change section with the tickets that have been adjusted for respective target version in Jira (respective query in the release notes document is a bit tricky and tickets can easily be skipped.   
        Usually, this section should be empty for patch releases, unless some adjustments have been agreed upon in advance (minor adjustments to SOAP API, extensions to documentation, ...)
    2.  Cross-check Bug-fix section with the tickets that have been adjusted for respective target version in Jira. 
    3.  Cross-check Known issues section. 
2.  Ensure that release notes reference correct versions: 
    1.  The versions marked as changed must be the same as the versions that are referenced in the test reports.   
        Please note that Images are not explicitly covered by QA.

## Per each changed module

1.  Store test-report in respective folder   
    `\\fs.dev.kobil.com\shared_development\PreRelease\SSMS\<major.minor>\modules\<module-name>\<module-version>- part of SSMS <ssms-version>\INTERNAL_QA_REPORTS` 
2.  Open the test-report in Word and adjust the following formal things:
    1.  Change layout to A4
    2.  Store in new format ".docx"
    3.  Check word document for superfluous meta data and remove it, if required
    4.  Correct typo ("committee")
    5.  Mark release type (patch or product)
    6.  Remove explanations for "Project Manager comments" and "Known issues with this version". Put a "normal" newline after the two headlines and change style of the new line to "normal"
    7.  Adjust the table with test results to show header column on each page
3.  Blocked and failed tests
    1.  Put a comment to "Project manager comments" for each blocked and failed test.   
        Each failed tests must be backed by a bug ticket that is also visible in "Known Issues" section of Release Notes.   
        If the issue can be accepted as a "minor" issue, comment accordingly. If a show stopper is found, do not release. 
4.  Copy Known Issues
    1.  We are maintaining a list of known issues for whole SSMS (not for individual modules). For sake of simplicity, copy the whole table to the word document and adjust table width (to 100%), maybe adjust column widths, if required.   
        (Tip: For each subsequent document it is faster to copy from the word document)
5.  **TO-BE-DONE**

  

  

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
    
    [Oracle Collation Configuration](/confluence/display/SSMS/Oracle+Collation+Configuration)