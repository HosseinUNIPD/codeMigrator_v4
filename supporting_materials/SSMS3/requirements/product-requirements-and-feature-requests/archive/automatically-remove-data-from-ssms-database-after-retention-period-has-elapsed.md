# Automatically remove data from SSMS database after retention period has elapsed

|     |     |
| --- | --- |
| Target release | SSMS 2.12, SSMS 3.x |
| Epic |     |
| Document status | **DONE** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Developers | SSMS team |
| QA  | [Nicholas Bergmann](https://documentation.kobil.com/confluence/display/~nicholas.bergmann) |

  

  

> [!WARNING]
> As discussed with [Jan Wunderlich](https://documentation.kobil.com/confluence/display/~jan.wunderlich), we will only delete objects that cannot be deleted (e.g. reporting) at all or that can only be marked as deleted (e.g. SVM user certificates).
> Everything else (e.g. users) is about modelling lifecycle for them externally to SSMS. E.g. SSMS cannot determine, if a user is still used, so integration should take care to delete users that are not active anymore

  

## Goals

*   Provide automated tooling for removing user related data, when retention period has elapsed.

## Background and strategic fit

SSMS does not contain privacy related data as such. However, customer may chose to use privacy related data for parameters under their control. E.g. they can use bank account numbers for user-IDs or put whatever data to user or device properties. 

While customers usually have to keep data for a given retention period, they would also like to discard such data once retention period elapsed. 

## Assumptions

*   **CHANGE** Retention period is defined in ~days~  years.
*   Retention period is the same for all types of user data maintained in SSMS.
*   **CHANGE** Retention period is not less than ~400 days~  2 years. I.e. data can be safely deleted without affecting yearly Usage Report ~(with 35 additional days)~.
*   Technical log files of SSMS are not considered.
*   The scope is not to free up space in the database. (However, customers may chose to compact database from time to time.)
*   Anonymous users and devices are not affected by this feature request. They have their own lifecycle already and they are obviously not related to data privacy issues. 
*   ![](/confluence/plugins/servlet/confluence/placeholder/unknown-macro?name=new&locale=en_US&version=2)
    
    : As discussed with [Jan Wunderlich](https://documentation.kobil.com/confluence/display/~jan.wunderlich) : We only consider objects that either cannot be deleted or which are only marked as being deleted. I.e. we focus on deleting Kernel\_auditing, xxx\_reporting and svm\_usercertificate.

## Requirements

| #   | Title | User Story | Importance | Notes |
| --- | --- | --- | --- | --- |
| 1   | PRIVATE\_DATA\_RETENTION\_TIME | As an Administrator, I want to define the retention period for clean-up process. | *Must Have* | *   Advanced Setting? Alternatively, XML document in kernel\_config. |
| 2   | PRIVATE\_DATA\_CLEANUP | As an Administrator, I want to have a cleanup procedure that removes potentially privacy related data, that is either marked deleted or cannot be deleted in SSMS at all | *Must Have* | *   See Section [What to clean up](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=43904821) |
| 3   | PRIVATE\_DATA\_CLEANUP\_BATCHES | As an Adminstrator, I want to have cleanup being done in suitable batches, so that it is possible to stop clean-up in between batches. | *Must Have* | Object deletion shall be bundled transactions (to reduce commit rate). However, the batch should not be to high.<br><br>*   Process can be stopped between two batches. <br>*   Transaction lock on affected tables is not acquired for too long time |
| 4   | PRIVATE\_DATA\_CLEANUP\_IN\_MANUALLY | As an Administrator, I want to explicitly run the cleanup procedure from GUI / SOAP | *Must Have *  | *   We assume that the first run will take significantly longer than subsequent runs. Therefore, It should be possible to manually trigger cleanup first time - Ideally, when there is low load on the system. <br>*   ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Same situation can happen, when retention period is shortened.  |
| 5   | PRIVATE\_DATA\_CLEANUP\_IN\_BACKGROUND | As an Administrator, I want to schedule clean-up as a recurrent background process. | *Must Have* | *   Enabling scheduled tasks shall show a confirmation dialog. I.e. operator should make sure that there is not too much data to be cleaned up (first usage, shortend retention period). <br>*   This also means that all relevant configurations for manually running cleanup need to be independent of whether background tasks is scheduled or not. |
| 6   | PRIVATE\_DATA\_CLEANUP\_MONITORING | As an Administrator, I want to be able to monitor how many objects of which type have been cleaned up. | *Shall Have* | *   Clean-up process should log information in INFO level<br>    *   Objects that have been deleted in last run (per object type)  <br>        e.g. "Cleaned up 3 asm\_reporting entries", ...<br>*   Clean-up process shall provide metric (counter) about <br>    *   Objects that have been deleted in last run (per object type)<br>    *   Objects that have been deleted since last SSMS start (per object type) |
| 7   | PRIVATE\_DATA\_CLEANUP\_DRYRUN | As an Administrator, I want to run clean-up process as a dry run. | *Optional* | *   In dry run only the number of objects is determined that would be deleted. <br>*   How can this be batched so that required queries are not too expensive? |

## Non-technical requirements

*   Cleanup should not impact the normal operation too much. (Even, when started manually). 

## User interaction and design

## Technical considerations

### What to clean up 

![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Double-check that there is no other relevant objects that cannot be deleteted (but only marked deleted)

*   kernel\_auditing entries, where `auditTimeStamp < now - retentionPeriod` 
*   asm\_reporting entries, where `logDate < now - retentionPeriod` 
*   pam\_reporting entries, where `logDate < now - retentionPeriod` 
*   som\_reporting entries, where `reportingDate < now - retentionPeriod` 
*   secovid\_reporting entries, where `reportingDate < now - retentionPeriod` 
*   svm\_usercertificate entries, where usercertificates with discardedOn < now - retentionPeriod  
    This includes deletion of asm\_device and asm\_virtual\_device entries (and device properties, and ???).
    
    > [!WARNING]
    > We will delete ASM devices independently of ASM reporting entries. I.e. it could be that there are still ASM reporting entries in the database, which the referenced devices have been removed already. The same is true for KERNEL auditing entries. It must be made sure that there are no errors, when accessing references that are null. E.g. opening device details from ASM reporting view.
    

### Clean-up and module related code

*   Deletion needs to be implemented in module related code while process is implemented in Kernel. (Similar mechanism as deletion veto.)
*   Check: We might be able to run cleanup for different modules in parallel.   
    At least we need to solve the following problem: Cleanup can be manually started and then runs in batches, so that it can be stopped between batches. I would probably be reasonable, to cleanup batches balanced over the different object types. 
*   I would recommend a central view (in KERNEL module) to show current process statistic, controls for starting and stopping cleanup and show whether automated cleanup is scheduled and when. Probably also allowing for enabling disabling it.

  

Old considerations that were voided by new assumption that we only need to delete, what cannot be delted already.

## Technical considerations

The cleanup includes removal of users. However, users must not be removed, when they are linked to items that are not affected by clean-up. At the same time (and because you cannot determine from the user object itself, how old it is), users may become target for deletion, *because* the last attached object was removed. 

We cannot rely on ASM\_REPORTING or KERNEL\_AUDITING to determine, when a user was generated and how old it is, because respective audit trail entries might have been filtered out. 

The term `entity` refers to anything that is related to an entity of a given type. E.g. entities of type `AsmDevice` or `SvmUsercertificate` may be related to an entity of type User. 

Last usage of a user depends on last usage of related entities. Whenever deleting a related entity because of retention criteria, we collect the users affected. We will then check each collected user and delete it, if there are no more entities attached.   
![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note that we will not be able to delete users that never had related entities or where the related entities have been deleted outside the scope of this mechanism.

### Delete KernelAuditing entries

We delete `KernelAuditing` entries that do not need to be retained, even if affected users (and related `entities`) are still actively used. 

We collect userIDs of deleted `KernelAuditing` entries. 

**Criteria for collecting userIDs:**  select unique auditSubjectId from kernel\_auditing where auditTimeStamp < now - retentionPeriod and subjectId in (10, 1007, 2002, 4004, 5003);

**Criteria for deletion: ** where auditTimeStamp < now - retentionPeriod

Table of Auditing Subjects that mark a user

| Key | ID  |
| --- | --- |
| SSMSUSER | 10  |
| ASMUSER | 1007 |
| PAMUSER | 2002 |
| SECOVIDUSER | 4004 |
| SVMUSER | 5003 |
| SOMUSER | ??? |

![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Check: Looks like SOM does not do auditing?

### Delete AsmReporting entries 

We delete AsmReporting entries that do not need to be retained, even if affected users and devices are still active. 

We collect userIDs of deleted AsmReporting entries as candidates for being deleted later on. 

**Criteria for collecting userIDs:** select unique uid from asm\_reporting where logDate < now - retentionPeriod and uid is not null;

**Criteria for Deletion:** where logDate < now - retentionPeriod

### Delete PamReporting

We delete PamReporting entries that do not need to be retained, even if affected users and passwords are still active. 

We collect userIDs of deleted PamReporting entries as candidates for being deleted later on. 

**Criteria for collecting userIDs:** select unique uid from pam\_reporting where logDate < now - retentionPeriod and uid is not null;

**Criteria for Deletion:** where logDate < now - retentionPeriod

### Delete SomReporting

We delete SomReporting entries that do not need to be retained, even if affected users and tokens are still active. 

We collect userIDs of deleted SomReporting entries as candidates for being deleted later on. 

**Criteria for collecting userIDs:** select unique userLoginId from som\_reporting where reportingDate < now - retentionPeriod and uid is not null;

**Criteria for Deletion:** where reportingDate < now - retentionPeriod

### Delete SecovidReportingEntity

We delete SecovidReportingEntity entries that do not need to be retained, even if affected users and tokens are still active. 

We collect userIDs of deleted SecovidReportingEntity entries as candidates for being deleted later on. 

**Criteria for collecting userIDs:** select unique userLoginId from secovid\_reporting where reportingDate < now - retentionPeriod and uid is not null

**Criteria for Deletion:** where reportingDate < now - retentionPeriod

### Delete SOMToken

We delete SOM tokens that have not been used. Please note that customers should keep a copy of the token information, if the tokens shall be re-used later on (especially for hardware). 

**Criteria for collecting ksUids: ** select unique ks\_uid from som\_token where lastUsageDate < now - retentionPeriod and ks\_uid is not null

**Criteria for deleting SOM tokens:** where lastUsageDate < now - retentionPeriod

### Delete SecovidTokenEntity

We delete SecovidTokenEntity entries that have not been used. Please note that customers should keep a copy of the token information, if the tokens shall be re-used later on (especially for hardware). 

**Criteria for collecting ksUids: ** select unique uid from som\_token where lastUsageDate < now - retentionPeriod and ks\_uid is not null

**Criteria for deleting Sevoid tokens:** where lastUsageDate < now - retentionPeriod

### Delete SecovidUser

SecovidUser contains STP mechanism. There is no last usage date, but we can delete SecovidUser entities that have no tokens assigned and where stpExpires is old enough. 

**Criteria for collecting ksUids:**  select unique uid from secovid\_user where stpExpires < now - retentionPeriod and not in (select uid from secovid\_token where token.uid=user.uid)

**Criteira for deleting SecovidUser:** stpExpires < now - retentionPeriod and not in (select uid from secovid\_token where token.uid=user.uid)

### Proposed algorithm:

now → current time (determined before algorithm is executed.

1.  Delete audit trail information
    1.  Delete KernelAuditing entries and collect affected userIds.
    2.  Delete PamReporting entries and collect affected userIds.
    3.  Delete SomReporting entries and collect affected userIds.
    4.  Delete SecovidReportingEntity entries and collect affected userIds.
    5.  Delete AsmReporting entries and collect affected userIds. 
2.  Delete entities depending on users
    1.  Delete depending Kernel entities
        1.  KernelUserProperty → No criteria, simply delete with on delete cascade
        2.  KernelUserRoleManagement → No criteria, simply delete with on delete cascade
        3.  KernelActivationData → Delete with on delete cascade. ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Check for users! (activationPWDNotAfter < now)
        4.  KernelUserGroup → No criteria, delete with on delete cascade.
    2.  Delete depending PAM entities:
        1.  ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}PAMUser? Can we check criteria, when deleting users?
    3.  Delete depending SOM entities:
        1.  Delete SomToken and collect ksUid 
        2.  Delete SomChallenge (depends on SomToken) with no criteria on delete cascade.
    4.  Delete depending Secovid entities
        1.  Delete SecovidTokenEntity
        2.  ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}Delete SecovidUser → weak criteria!
    5.  Delete userCertificates
3.  Delete users

  

1.  **![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"}Simplification:** Delete usercertificates and devices that have been discarded long ago **PLUS** make sure that it is no issue, if there are later reporting and or auditing entries (i.e. handle the case that the referenced certificate / device does not exist anymore.)
2.  ```
    SvmUsercertificate ? Determine all usercertificates with discardedOn < now - retentionPeriod
    ```
    
    (**removed criteria:** **&&** ks\_id is not referenced by asm\_reporting **&&** KernelAuditing.subjectId is not referenced when KernelAuditing.subject in {ASMDEVICE(1004),ASMCERTIFICATE(1003), SVMUSERCERTIFICATE(5002))
    
      
    ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Take care about certificates issued for jwt-token integration or other technical users. How about users for explicitly creating SSL-Certificates?  
      
    
3.  ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} TODO: How to handle groups? (Just remove users)
4.  ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} TODO: How to handle restricted operators? (Just remove users)
5.  ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} TODO: SecOVID, SOM, PAM

1.  Remove users:
    1.  Check Auditing: 
        1.  SVMUSER(5003)
        2.  ASMUSER(1007)

## Questions

Below is a list of questions to be addressed as a result of this requirements document:

| Question | Outcome |
| --- | --- |
|     |     |

## Not Doing

*   The feature does not cover GDPR related issues like Right to Forget.
*   The feature does not deal with reducing storage consumption. Although records will be deleted with the mechanism, this does not necessarily lead to that database frees up disc space.