# How to configure Oracle redo log for SSMS

```
Regarding a customer problem 

                    [![]($iconUrl)

DS-1174](https://documentation.kobil.com/jira/browse/DS-1174?src=confmacro)
                            -
            
                                                (
                ![]($statusIcon)

 
                )
            
                
, our external database expert Talok Khatri gave us some information about the configuration of the redo log in an Oracle database.
```

## Background

*Redo log switch is expensive event in database* *so frequent log switch means the redo log group sizing is very small or default. O**ur (Kobil) application is very sensitive to such resource constraints .. due to its real time processing of events.*

## Recommendation

*I would recommend based on my analysis so far of your application that you should set the standard and redo log group size should be 1024MB and multiplex to minimum 2 members in each group with minimum 7 groups in total.*  

*Redo log files should not be kept in same place where datafiles are kept.*

*So 14 redo log files in 7 groups .. and spread across different path than datafiles location ..*

*2 members in group also be spread at different location .. called multiplexing.*

*Each redo log file size 1024m.*

## Verwandte Artikel

*   Page:
    
    [Oracle Collation Configuration](/confluence/display/SSMS/Oracle+Collation+Configuration)
    
*   Page:
    
    [Oracle - KnowHow](/confluence/display/SSMS/Oracle+-+KnowHow)
    
*   Page:
    
    [How to configure Oracle redo log for SSMS](/confluence/display/SSMS/How+to+configure+Oracle+redo+log+for+SSMS)