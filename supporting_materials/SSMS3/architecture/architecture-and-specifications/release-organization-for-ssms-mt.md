# Release Organization for SSMS-MT

|     |     |
| --- | --- |
| Target release | SSMS-MT-3.0.0 and subsequent |
| Epic |     |
| Document status | **FINAL** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Developers | SSMS Team |
| QA  |     |

# Rationale

We deliver SSMS-MT to customers for productive usage. Customers at the moment of writing are: IBB, KOBIL (mIDentity.one). 

We need to adopt branching and versioning strategy in project MUL accordingly. The goals are:

*   Be able to deliver hotfixes as required in short time.  
    Hotfixes must not be affected by continued development. I.e. we need to have a branch on which we can immediately change the code base that is in production and ship an update. Any influences from continued development process (especially new features) are to be avoided, as they would raise the risk (and thus QA effort) for achieving a hotfix release and also raise the risk for the customer to apply the hotfix, as the scope would be bigger than necessary.  
    Please note that hotfix release may contain a workaround solution, while the a real fix is developed in development branches. This is up to the decision of SSMS-Maintenance team (balancing effort, impact and quality of changes).
*   Be able to continue (feature) development during preparation of release candidates without too long code freeze time. Ideally, code freeze is only applied to development branch for the time to create branches. 
*   Keep all branches close to each other. 

SSMS-MT will be delivered with "-MT" suffix in its name and as a major release. The name might be changed later on to plain "SSMS" again, if we achieve that all customers can (potentially) switch to the new version.

# Branching

We will maintain several branches to achieve the goals. 

The **Release Branch** is used to keep the exact code base that matches the versions in the field. Each released version is tagged.

> [!INFO]
> Please note that the release branch also takes all minor (and probably later also major) versions in the same branch (in contrast to current process in SSMS product development). If a hotfix needs to be provided for an older minor (or major) version, a branch can be created from respective tag to do so. This reflects the intention to apply new features / developments to the newest version, whenever possible.

The **Hotfix Branch** exists only temporarily. It is used to implement a hotfix. The branch is forked from the release branch and discarded after the merge back to the release branch. Hotfix Branches are optional and depend on the complexity of a hotfix. I.e. for small changes it is OK to change directly on the release branch. 

The **Development Branch**  plays the role of TRUNK. It is always based on the latest release (by continuously merging hotfixes towards it). It takes all smaller developments (fixes and features) directly. This is up to the decision of each developer, balancing effort to create feature branches and effort for the colleagues to handle massive changes to the code base and introduced instability. It is the responsibility of each developer to do clean commits and see to that Unit- and IT-tests run fine. Small irritations are ok, but take care of your colleagues. If a release (candidate) shall be prepared from the development branch, there will be a short code freeze to merge the currently stable ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} code base from Development Branch towards the Release Branch (optionally via a Release-Prep Branch). 

The **Release-Prep Branch** is an optional branch to take up the consolidation efforts while preparing a Release Candidate. The idea behind is to have a dedicated space to make sure everything is fine and of high quality before we hand something over to QA, while feature development can continue in parallel on the Development Branch. Please note: Quality is the responsibility of developers and not of QA (QA just checks for existence), so this brach can be used to make sure that all tests are fine. Additionally, maintaining a Release-Prep Branch makes sure that we can still do hotfixes in parallel, as the Release-Branch has not been touched yet. However, depending on the complexity of changes and testing efforts when moving from Development Branch towards release (candidate), this branch may be omitted. This is up to the decision of SSMS-Maintenance team. The branch is discarded, when the merge (or actually the re-integration) to the Release Branch has been accomplished. 

**Feature Branches** are always forked from the Development Branch. They shall be used to implement rather complex changes that would impact code base too much with respect to stability and also pure number of the changed classes. I.e. feature branches shall reduce impact of your changes to your colleagues. Additionally, feature branches are required, when development of a feature is started, but the feature is not a candidate for the next release process. I.e. the feature must be kept away from the development branch. It is the developer's responsibility whether to create a feature branch or not in most cases. If you're unsure, bring up the topic in daily stand-up. 

## Example flow

The following picture gives an example based on module ASM. 

![](./attachments/image2020-4-8_12-38-25.png)

# Ticket Management

Above process will especially have impact on versioning in tickets. Besides the current "milestone" versions, tickets must now also have concrete versions assigned that reflect component and version. 

Please do not use the full version (as in pom.xml) for tracking affectsVersion and fixVersion in the Development Branch (i.e. do not use something like "-SNAPSHOT" in those fields). Instead you can shortcut and put "ASM-MT-DEV" as version identifier in those cases.

## Bugs

Bugs that (potentially) relates to issues in the field, independently of whether they were found while supporting customers or while developing SSMS, need to be tracked in  "affectsVersion". It is sufficient to put the oldest version affected that is still maintained. I.e. if we have ASM-MT-3.0.0 to ASM-MT-3.0.10 in the field, it is unnecessary to put all those versions. Simply put the oldest. 

The fix version of the bug must contain all relevant versions, where this bug needs to be fixed in. The list in fixVersion may grow while the bug is understood in more depth.

When a bug affects a version that is in the field, the ticket's Release Note field must be filled out as soon as possible. When the bug is not yet resolved, Release Note must contain a description in the sense of a known issue. When the bug is solved, it must contain a description in the sense of a change log entry. Later one can usually be created from the "known issue" description by simply adding a sentence like "This bug has been fixed". **In all cases** the description must be in proper English language and understandable by customers. I.e. we will compile the release notes from this text without further changes. Please also make sure that the ticket's summary is in proper English language and understandable by customers. 

The list of versions in the fixVersion field must reflect, where the bugfix will be applied to. If it is not possible, to apply the fix to all relevant versions (and thus branches) in one go, you must create "Ref"-Tickets for the versions that still require the fix. For example:

*   A bug has been detected during feature development. It is affects ASM-MT-3.0.2 and ASM-MT-3.1.1 as well as current DEV branch (ASM-MT-DEV). 
*   The bug is fixed in ASM-MT-DEV, but the fix has not yet applied to ASM-MT-3.0.2 and ASM-MT-3.1.1 respectively. 
*   Latest, before you close the ticket, clone it and individually assign it to the two version (i.e. two clones here) plus prepend "Ref.:" to the ticket summary. The ticket is used as a place holder so that we can track the different points in time, when the bug is fixed in the different versions. Moreover, the "Ref"-Tickets allow for tracking the different SVN revisions that belong to the different branches. Please make sure that the ReleaseNote field is properly filled out *before*  you create the "Ref"-tickets. 

**If a bug does not** affect any version in the field, i.e. we use bug tickets for tracking bugs that appear during (feature) development and will be solved before preparing release, **leave the Release Note field blank.** (Customers do not need to track bugs they will never get confronted with.) In this case, there must not be "Ref"-Tickets as well.