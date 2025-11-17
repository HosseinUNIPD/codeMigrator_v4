# How should db collation be for Multitenant ssms?

**How should db collation be for Multitenant ssms?**

*   ORACLE:

          NLS\_NCHAR\_CHARACTERSET   AL16UTF16

          NLS\_CHARACTERSET AL32UTF8

*   MYYSQL: SSMS applies the collation type 'utf8\_general\_ci' as default. That means per default all columns are   
    case insensitive. Case sensitive columns are additionally bear the BINARY attribute.
*   MSSQL:  SSMS applies the collation type 'Latin1\_General\_CI\_AS' as default. That means per default all columns   
    are case insensitive. SSMS configures case sensitive columns to have the collation type   
    'SQL\_Latin1\_General\_Cp1\_CS\_AS'. Please note that 'Latin1' aspect of the collation types does not interfere with   
    supported Unicode character sets.

  

See also [Oracle Collation Configuration](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=43879119)