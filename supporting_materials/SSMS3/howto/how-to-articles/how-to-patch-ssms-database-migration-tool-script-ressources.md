# How to patch SSMS database migration tool script ressources

These installation instructions describes how to patch SQL databse migration scripts in an installed SSMS

*   After executing the SSMS 2.10.0 installer and before the database migration is carried out using the db-migration.exe tool, the patch script
    *   must be copied to the following location and overwrite the existing script with it. (i.e. ORACLE\_ASM\_31\_32.sql)
        *   in the installation path of SSMS `$ssms_install$\tools\db-migration\lib\etc\config\configuration\db\$databasetype$\ ` where `$databasetype$` is one of \[Oracle , MYSQL, MSSQL\] and overwrite the existing file. Note that the file rights are identical to the existing file.  
            

That's it.