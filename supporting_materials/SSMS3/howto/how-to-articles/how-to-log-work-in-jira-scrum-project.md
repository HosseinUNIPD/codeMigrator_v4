# How to log work in Jira SCRUM project

When you are part in a KOBIL SCRUM project, you need to log your work on the issues (i.e. tasks, stories or their sub-tasks). This how-to is about what you need to take into account, when doing so. 

In the following it is (safely) assumed that, when a story or task gets scheduled for a sprint, there must be an "Original Estimate" being defined. This results in "Remaining estimate" being set to "Original Estimate" initially. 

## Step-by-step guide

1.  You worked on an issue for some time and now you want to log your work. 
2.  Invoke "Log work" from "More" dialog in ticket detail view or from "..." context menu in the scrum board. 
3.  In the dialog fill in your "Time Spent" with proper time units (default is minutes)
4.  Put a small note on what you did in "Work description". 
5.  Always consider "Remaining Estimate". There might be different cases:
    1.  You worked on the ticket and solved parts (regular working): Just leave it to "Adjust automatically". This would subtract your logged time from the remaining estimate. 
    2.  You tried out something to solve the issue, but you ended up in a dead end: Use "Reduce by 0h": This basically says that you worked some time, but you did not contribute to the solution of the issue (i.e. remaining estimate stays unchanged). Please put a respective note to the "Work Description", so that it becomes transparent, what happend here. 
    3.  You did a great job (and maybe found a short cut): Use "Use existing estimate of 0 minutes" saying that you actually already solved the issue and there is no remaining time to be spent. But please take into account that this must also cover "to test" and "to review" parts of the issue (otherwise you can use "Set to \[\]" to set remaining estimate so that "to test" / "to review" still fits in). Please put a respective note to the "Work Description", so that it becomes transparent, what happend here. 
    4.  You discovered that there is actually much more to do about the issue. I.e. it becomes evident for you that the original time estimate is not sufficient. User "Set to \[\]" with an appropriate value to signal that you actually needed to re-estimate the issue. This value can even be higher than the original estimate.  Please put a respective note to the "Work Description", so that it becomes transparent, what happend here.  
         ![](https://documentation.kobil.com/jira/secure/attachment/10302/10302_image-2018-10-15-09-42-09-659.png)
        

> [!INFO]
> **What is really important when addressing "Remaining Estimate": (viewed from story level) it must never happen that there is no remaining effort, but the ticket is not done.**  There is always time required to close a ticket, so if you run out of "Remaining estimate" too early, you actually already noticed that you do not come along with the original estimation.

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