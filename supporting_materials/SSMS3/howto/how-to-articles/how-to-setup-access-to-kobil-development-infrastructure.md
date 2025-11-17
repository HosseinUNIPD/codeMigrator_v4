# How to setup access to KOBIL development infrastructure

Using KOBIL accounts  
Version 1.2  
Content  
[1 Document History](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[2 Install VPN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[3 Install PKCS#12/.pfx file in your browser](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[4 Getting started with KOBIL's e-mail address](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[4.1 Option 1: Outlook](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[4.2 Option 2: Other e-mail programs](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[4.3 Option 3: Browser](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[4.4 Usage of mail server together with activated VPN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[5 Getting started with Redmine (only with PKCS#12)](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[5.1 Issues](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[5.2 Roadmap](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[5.3 Issue Overview](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[5.4 Wiki](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[5.5 Notification](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)  
[6 Specifications in GIT (only via VPN)](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900284)

# Document History

|     |     |     |     |
| --- | --- | --- | --- |
| **Date** | **Version** | **Author** | **Remarks** |
| **12.5.2017** | 1.0 | ED  | Initial version |
| **24.5.2017** | 1.1 | JZ  | Version for Client C++ KSMC, Added Browser PKCS#12, E-Mail, VPN, GIT-Spec |
| **15.9.2017** | 1.2 | JZ  | Mail-VPN compatibility added |

  

# Install VPN

  
Here you can download the latest Fortinet VPN client:  [www.forticlient.com](http://www.forticlient.com)

1.  Import the email certificate (PKCS#12/.pfx file) with Internet Explorer or MMC, Mac: Keychain.
2.  Download, install and start the client.
3.  Use „Settings" „New Connection" to create a new connection.
4.  "Connection Name" and „Description" can be set as you want.
5.  Enter „Server Address" with IP address and HTTPS Port.
6.  Set option „Do not warn about server certificate validation failure", it's a self-signed certificate.
7.  Enter username, password and select your certificate
8.  Save the settings with „OK"  
    Start the session with  **„Connect"** and terminate the session always with **„****Disconnect****".**  
    The settings should look like this:  
          ![](./attachments/worddav3a18212607c4d2109b3b8ab7cdf11bc0.png)
    

  

# Install PKCS#12/.pfx file in your browser

  
Install your received .pfx file in your default browser.  
If you use Internet Explorer / Edge :  
Start: (Windows) Control panel \\ Internet options  
Switch to: Content \\ Certificates  
Press: Import …  
Choice: .pfx file  
Place all certificates in the following store: Personal

# Getting started with KOBIL's e-mail address

  
All communication via E-Mail should go with your e-mail address from KOBIL.  
Please use the following URLs:

## Option 1: Outlook

Server: mail.kobil.com

## Option 2: Other e-mail programs

**Receiving**  
Protocol: IMAP  
Server: mail.kobil.com : 143  
Account: E-Mail address without @kobil.com (e.g. jens.zoerkler instead of [jens.zoerkler@kobil.com](mailto:jens.zoerkler@kobil.com))  
Security: SSL/TLS  
Authentification: NTLM  
**Sending**  
Protocol: SMTP  
Server: mail.kobil.com : 587  
Account: E-Mail address without @kobil.com (e.g. jens.zoerkler instead of [jens.zoerkler@kobil.com](mailto:jens.zoerkler@kobil.com))  
Security: STARTTLS  
Authentification: normal Password

## Option 3: Browser

[https://mail.kobil.com/owa/](https://mail.kobil.com/owa/)

## Usage of mail server together with activated VPN

You must add the following rules to your local DNS rules (e.g. on Linux/Mac to /etc/hosts):  
194.25.29.118 autodiscover.kobil.com  
194.25.29.118 kex01.kobil.com  
194.25.29.118 kex02.kobil.com  
194.25.29.118 mail.kobil.com  
194.25.29.118 mail2.kobil.com

# Getting started with Redmine (only with PKCS#12)

The hierarchy in redmine is as follows

*   There are sub projects for each component
*   There are target versions for sprints.
*   There are issues. Issues can also have a hierarchy, i.e. sub issues and parent issues

  
Important rules

*   Never log time on a parent issue
*   Never add estimates to a parent issue
*   Maintain your tickets, % done, spent time

  
Summary

*   These are our current issues: [https://kred01.kobil.com/projects/eco-client-ksmc/issues?query\_id=757](https://kred01.kobil.com/projects/eco-client-ksmc/issues?query_id=757)

## Issues

Here is an example for an issue  
![](./attachments/worddav20345bf3193280934bc11a45482cc8de.png)

  
**Trackers**  
There are several trackers for issues. The ones we will use are

*   Story: These are parent issues for a feature, use case, etc. Task breakdown is done in child issues.
*   Task: These are the tasks (develop, test, document, …)
*   Bug: obvious

**States**  
There are several states of an issue. The ones we will use are

*   New: When a ticket is created
*   In Progress: When we work on a task
*   ToReview: When we think, we are done
*   Resolved: When we are actually done
*   Duplicate: If there already exists an issue for this
*   Rejected: If we are not going to do this.
*   Feedback: If we require additional clarification.

The usual flow of the issue states is:

*   New -> InProgress -> ToReview -> resolved

Bad case:

*   New -> InProgress -> Feedback -> InProgress -> ToReview -> InProgress -> ToReview -> Resolved

**Assignee**  
Tickets have an Assignee, i.e. the person who is working on the ticket. When changing the state, change also the Assignee. If you change the state to feedback also assign the ticket to the person that should give feedback. You can't expect people to guess that they are supposed to work on that issue.  
**Priority**  
Issues have priorities. Issues with higher priority should be dealt with first  
**Comments**  
You can put comments in issues to describe what you did, formulate questions and answers, …  
**Progress tracking**  
The fields *estimated time, spent time, % done* are used for tracking the progress and extrapolating the remaining time.  
The estimated time is added when the issue is created. Never add an estimate to a parent task.  
% Done and spent time is adjusted while working on the issue. Time can be logged by clicking on the "Log Time" Link. Never log time on a parent task. This shows the following screen where you can enter the time spent and a comment. You can also select an activity.  
![](./attachments/worddav164c3e3f041ddb2e1a0cad30743c1edc.png)

  
*Important: The purpose of this is not to monitor that you work long enough. The purpose is to realize when issues are likely to take longer than expected. But this required well maintained tickets*  
You should log about 6 hours per day, or 32 hours per week (80%). 20% are reserved for support, smaller meetings, … Anything related to development, testing, documentation, planning should go in an issue.  
In the example above, the estimate was 1h. After 0,5h only 40% completion was achieved. So it is likely that this issue will take longer than expected.

## Roadmap

Related issues are grouped in a target version. In the roadmap view, a global view on the progress of a target version is possible. We will have target versions for releases and a backlog.  
![](./attachments/worddav5f92bff7c638f54570b45bb51617510f.png)

## Issue Overview

Clicking on "issues" shown an overview of all issues. This view includes also issues from sub projects. A good overview is provided by the filter "\* Development (open) by Target Version" available on the right side.  
This filter

*   Shows only issues that are not resolved
*   groups issues by target version and sorts the target versions by delivery date.
*   Sorts the issues in a target version by parent task

You can further tune the filters, e.g. show only issues where assignee is <<me>>

## Wiki

There is a wiki. It's a good idea to click the "Watch" Link to get informed if the wiki gets updated

## Notification

Redmine sends emails if anything related to your account happens, e.g. a ticket is assigned to you. You can also watch tickets to get an email notification for any change.

# Specifications in GIT (only via VPN)

Call: [http://192.168.1.3/scaffolding/EcoScaffoldingClientPlan](http://192.168.1.3/scaffolding/EcoScaffoldingClientPlan)