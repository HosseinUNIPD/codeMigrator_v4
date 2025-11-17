# SSMS license requiremens for Oracle (non-RAC)

License information for Oracle 19c can be found [here](https://docs.oracle.com/en/database/oracle/oracle-database/19/dblic/Licensing-Information.html#GUID-68A4128C-4F52-4441-8BC0-A66F5B3EEC35).

|     | Name / Option |     | Requirements |     |
| --- | --- | --- | --- | --- |
| **REQUIRED** | Oracle Database Standard Edition 2 (SE2) |     |     | We at least need this package. However, due to requirement of Oracle Diagnostis Pack, it seems that we need to go for EE edition. |
| **REQUIRED** | Oracle Database Enterprise Edition (EE) |     |     | Seems required due to the requirement of Oracle Diagnostics Pack.   <br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} It may be advisable to check costs of the packages, where Oracle Diagnostics Pack is already included. |
| **OPTIONAL** |   Oracle Multitenant |     |     | Multi-tenancy (Pluggable Database) is nice to have. It could help with having separated independent databases without the need to buy new licenses.<br><br>License document claims that the SE2 can already have up to  |
| **REQUIRED** | Oracle Diagnostics Pack |     | Extra cost pack: EE, EE-ES<br><br>Included pack: DBCS EE, DBCS EE-HP, DBCS EE-EP, ExaCS | We make use of Automatic Workload Repository (AWR). |
|     |     |     |     |     |