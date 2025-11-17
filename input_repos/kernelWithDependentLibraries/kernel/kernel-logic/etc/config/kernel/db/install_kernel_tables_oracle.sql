-- 2013-03-26 2 TD kernel_node: added hasGossipRouter and ks_priority columns
-- 2013-05-24 3 SK added ks_uniqueKey to kernel_config,
--                 adjusted nodeID in kernel_config and kernel_node to a size of 20
-- 2013-04-17 4 TD added kernel_group, kernel_usergroup tables
-- 2013-08-07 4 RT added kernel_text_resources table
-- 2013-11-21 5 RT added kernel_group_property and kernel_user_property tables
-- 2013-11-28 5 SK removed kernel_modulestate table
-- 2014-02-12 6 RT added kernel_role_permission
-- 2014-02-20 6 RT added new column ks_password to kernel_x509certificates
-- 2014-03-10 6 DM change kernel_role_permission to fullfil the new requirments
-- 2014-03-10 6 DM add new table kernel_role
-- 2014-03-10 6 DM add default roles statements to insert into kernel_role. It will replace $moduleID$Roles classes.
-- 2014-03-11 6 DM add default role-permissions ro replace AuthorizationRequirements class definitions
-- 2014-03-13 6 DM change kernelx508certificates property ks_role from string to int ks_roleid, rename index on ks_role
-- 2014-03-13 6 DM add foreign key to kernelx508certificates.ks_roleid referencing kernel_role.ks_id
-- 2014-03-27 6 DM add missing sequence to kernel_role_permission
-- 2014-03-31 6 DM add new SSMS_ROLE_VIEW/MANAGE permissions for SUPER_ADMIN only (currently)
-- 2014-04-15 6 DM add new SSMS_ACCESS_MANAGEMENT_VIEW permissions for SUPER_ADMIN only (currently) to display the menu Access Management (ex Operator and Roles)
-- 2014-05-20 14 DM Alignment of module version for Oracle only to match those of MY/MSSQL, #32533
-- 2014-04-26 14 RT added kernel.role.accessToAllUsers and new table kernel_user_role_mgt. Updated insert statements of kernel_role.
-- 2014-04-26 14 TD added insert script for 'SSMS_USER_VIEW' and 'SSMS_USER_MANAGE' for superadmin and admin role.
-- 2014-07-08 14 TD added userLoginId, jpaVersion in kernel_user table
-- 2014-07-09 14 DM set ks_role to be unique. #33688
-- 2014-07-25 14 DM add new table kernel_auditing, #33447
-- 2014-07-25 14 DM add new permission KERNEL_AUDITING_VIEW to SUPER_ADMIN, ADMIN #33453
-- 2014-08-20 14 EG add kernel_monitoring table
-- 2014-08-20 14 SK added syncFlag to kernel_group_property and kernel_user_property
-- 2014-08-27 14 DM rename kernel_auditing auditChanges into auditSubjectId
-- 2014-08-31 14 EG add ks_id to kernle_monitor
-- 2014-09-05 14 MA add new permission KERNEL_MONITORING_VIEW to SUPER_ADMIN
-- 2014-09-10 14 DM changed definition of syncFlag in kernel_uer/group_property
-- 2016-07-29 17 EK a new table kernel_x509certificates_ext added to keep additional information
-- 2016-07-29 17 TD added 'ipAddress' column in kernel_auditing table
-- 2016-08-12 17 MH added 'failedLogins' column to kernelx508certificates_ext
-- 2017-01-26 20 ML added indexs ix_kernel_user_role_mgt_rid, ix_kernel_usergroup_groupid, ix_kernel_auditing_oproleid
-- 2017-07-06 22 TD added permission SSMS_SERVER_SSL_CERT_CREATE to SUPER_ADMIN
-- 2019-01-02 150 OK added kernel_tenants table creation script, ks_tid discriminators to related tables. added mT_role_reference_data and mT_role_perm_reference_data tables.
-- 2019-03-28 150 OK added index role and ks_tid on kernel_role table and unique contstraints
-- 2019-04-15 150 LE added oneAppForAll and defaultTenant columns to kernel_tenants
-- 2019-04-30 150 MK added oneAppForAll field to kernel_tenants table
-- 2020-03-31 150 DT add index on field ks_tid
-- 2020-04-20 150 FS changed kernel_tenants.status to int-based enum (MUL-786)
-- 2020-04-21 150 DT rename foreign key constraint to one rule for all DB
-- 2020-05-06 151 NG add DEFAULT constraint names
-- 2020-06-12 152 NG MUL-1095 There were applied some changes from several tables and set correct name convention style.
-- 2020-08-26 153 DT fixes indexes for MUL-1298
-- 2020-10-16 154 KS added kernel_event_request table and permissions 'SSMS_EVENT_REQUEST_VIEW', 'SSMS_EVENT_REQUEST_MANAGE'
-- 2020-12-02 154 OK change SSMS_USER_VIEW and SSMS_ADVANCED_SETTINGS_VIEW permissions as KERNEL_USER_VIEW and
--                   KERNEL_ADVANCED_SETTINGS_VIEW for MUL-1464
-- 2021-01-20 154 YL add function "is_portal_has_access" that used for getPropeties functionality  see MUL-1536
-- 2021-10-13 155 MA increase CACHE of SEQUENCE inc_kernel_audit_id to 100
--                  set MAXVALUE of SEQUENCE inc_kernel_audit_id to 9223372036854775808
-- 2022-08-31 156 EE Some constraint names not rename them during run dbmigration. So added these scripts for checking and changing.
-- 2023-01-05 157 BT added permission SSMS_STORAGE_PERIOD_VIEW and SSMS_STORAGE_PERIOD_MANAGE to SUPER_ADMIN and ADMIN

-- ********************************************************
-- PLEASE REMEMBER FOLLOWING FOR CHANGES IN INSTALL SCRIPTS
-- when work is finished on this script
-- A) read SSMS Wiki - DB Versioning to make sure that you set db version correctly
-- B) copy this script to project ssms/ssms_install/modules/$this_module$/db
-- C) edit the copied install script by replacing the ${db.version.DBTYPE} by the correct module db version number
-- D) if the version number must be incremented then remember
--   D1) to change this in the project pom.xml of the module
--   D2) to change the version number in the project ssms/ssms_install/modules/$this_module$/manifest.xml
-- ********************************************************

CREATE TABLE kernel_tenants (
    ks_id          RAW(16) CONSTRAINT CHK_KERNEL_TENANTS_KS_ID NOT NULL,
    tenantId       VARCHAR(64) COLLATE BINARY_CI CONSTRAINT CHK_KERNEL_TENANTS_TENANTID NOT NULL,
    fullName       VARCHAR(65) CONSTRAINT CHK_KERNEL_TENANTS_FULLNAME NOT NULL,
    contactEmail   VARCHAR(32)  DEFAULT NULL,
    contactPhone   VARCHAR(32)  DEFAULT NULL,
    createDate     TIMESTAMP    DEFAULT NULL,
    deactivateDate TIMESTAMP    DEFAULT NULL,
    shared         NUMBER(1)    DEFAULT 0 CONSTRAINT CHK_KERNEL_TENANTS_SHARED NOT NULL,
    status         NUMBER(3, 0) DEFAULT 0 CONSTRAINT CHK_KERNEL_TENANTS_STATUS NOT NULL,
    defaultTenant  NUMBER(1)    DEFAULT 0 CONSTRAINT CHK_KERNEL_TENANTS_DT NOT NULL,
    master         NUMBER(1)    DEFAULT 0 CONSTRAINT CHK_KERNEL_TENANTS_MASTER NOT NULL,
    suspended      NUMBER(1)    DEFAULT 0 CONSTRAINT CHK_KERNEL_TENANTS_SUSPENDED NOT NULL,

    CONSTRAINT PK_KERNEL_TENANTS PRIMARY KEY (KS_ID) ENABLE
);

CREATE INDEX IX_KERNEL_TENANTS_TID ON kernel_tenants (tenantId);
CREATE INDEX IX_KERNEL_TENANTS_SHARED ON kernel_tenants (shared);
CREATE INDEX IX_KERNEL_TENANTS_STATUS ON kernel_tenants (status);

INSERT INTO kernel_tenants ( ks_id, tenantId, fullName, createDate, shared, status, defaultTenant, master )
VALUES ( sys_guid(), 'MASTER', 'KOBIL Systems GmbH', sysdate, 1, 0, 1, 1 );

CREATE TABLE kernel_versions (
    ks_key     VARCHAR2(20) CONSTRAINT CHK_KERNEL_VERSIONS_KS_KEY NOT NULL,
    ks_version VARCHAR2(20) CONSTRAINT CHK_KERNEL_VERSIONS_KSV NOT NULL,

    CONSTRAINT PK_KERNEL_VERSIONS PRIMARY KEY (ks_key)
);

INSERT INTO kernel_versions ( ks_key, ks_version ) VALUES ( 'ssms_db', '${db.version.oracle}' );

CREATE TABLE kernel_user (
    ks_uid      VARCHAR2(64) CONSTRAINT CHK_KERNEL_USER_KS_UID NOT NULL,
    userLoginId VARCHAR2(64) CONSTRAINT CHK_KERNEL_USER_USERLOGINID NOT NULL,
    jpaVersion  NUMBER(20, 0) CONSTRAINT CHK_KERNEL_USER_JPAVERSION NOT NULL,
    ks_tid      RAW(16),

    CONSTRAINT PK_KERNEL_USER PRIMARY KEY (ks_uid),
    CONSTRAINT UK_KERNEL_USER_LOGIN_ID UNIQUE (ks_tid, userLoginId)
);

CREATE TABLE kernel_role (
    ks_id            NUMBER(10, 0) CONSTRAINT CHK_KERNEL_ROLE_KS_ID NOT NULL,
    ks_role          VARCHAR2(128) CONSTRAINT CHK_KERNEL_ROLE_KS_ROLE NOT NULL,
    ks_active        NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_KERNEL_ROLE_KS_ACTIVE NOT NULL,
    systemRole       NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_KERNEL_ROLE_SYSTEMROLE NOT NULL,
    accessToAllUsers NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_KERNEL_ROLE_ATAU NOT NULL,
    jpaVersion       NUMBER(20, 0) CONSTRAINT CHK_KERNEL_ROLE_JPAVERSION NOT NULL,
    ks_tid           RAW(16),

    CONSTRAINT PK_KERNEL_ROLE_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT UX_KERNEL_ROLE_ROLE_TID UNIQUE (ks_tid, ks_role)
);

CREATE SEQUENCE inc_kernel_role_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE TABLE kernel_user_role_mgt (
    ks_id      NUMBER(10, 0) CONSTRAINT CHK_KERNEL_USER_ROLE_MGT_KD NOT NULL,
    ks_uid     VARCHAR2(64) CONSTRAINT CHK_KERNEL_USER_ROLE_MGT_KUD NOT NULL,
    roleId     NUMBER(10, 0) CONSTRAINT CHK_KERNEL_USER_ROLE_MGT_RID NOT NULL,
    jpaVersion NUMBER(20, 0) CONSTRAINT CHK_KERNEL_USER_ROLE_MGT_JV NOT NULL,
    ks_tid     RAW(16),
    CONSTRAINT PK_KERNEL_USER_ROLE_MGT_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_UID FOREIGN KEY (ks_uid) REFERENCES kernel_user (ks_uid) ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_RLID FOREIGN KEY (roleId) REFERENCES kernel_role (ks_id) ON DELETE CASCADE,
    CONSTRAINT UK_KERNEL_USER_ROLE_MGT UNIQUE (ks_uid, roleId)
);

CREATE SEQUENCE inc_kernel_user_role_mgt_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE INDEX IX_KERNEL_USR_ROLE_MGT_TID ON kernel_user_role_mgt (ks_tid);
CREATE INDEX IX_KERNEL_USR_ROLE_MGT_RID ON kernel_user_role_mgt (roleId);

CREATE TABLE kernel_x509certificates (
    issuerdn       VARCHAR2(255 BYTE) CONSTRAINT CHK_KERNEL_X509C_IDN NOT NULL,
    certsn         VARCHAR2(32 BYTE) CONSTRAINT CHK_KERNEL_X509C_CTSN NOT NULL,
    subjectdn      VARCHAR2(255 BYTE) CONSTRAINT CHK_KERNEL_X509C_SUBJECTDN NOT NULL,
    notbefore      DATE CONSTRAINT CHK_KERNEL_X509C_NOTBEFORE NOT NULL,
    notafter       DATE CONSTRAINT CHK_KERNEL_X509C_NOTAFTER NOT NULL,
    ks_profile     VARCHAR2(64 BYTE) CONSTRAINT CHK_KERNEL_X509C_KS NOT NULL,
    state          VARCHAR2(10 BYTE) CONSTRAINT CHK_KERNEL_X509C_STATE_NN NOT NULL,
    blocked        NUMBER(1, 0) DEFAULT (0),
    cert           BLOB CONSTRAINT CHK_KERNEL_X509C_CT NOT NULL,
    privatekey     BLOB,
    privatekeytype VARCHAR2(64 BYTE),
    ks_name        VARCHAR2(64 BYTE),
    email          VARCHAR2(128 BYTE),
    ks_roleid      NUMBER(10, 0),
    ks_password    RAW(256),
    ks_tid         RAW(16),

    CONSTRAINT CHK_KERNEL_X509C_STATE CHECK (state IN ('PRODUCED', 'DELIVERED')),
    CONSTRAINT CHK_KERNEL_X509C_BLOCKED CHECK (blocked IN (0, 1)),
    CONSTRAINT PK_KERNEL_X509CERTIFICATES PRIMARY KEY (issuerdn, certsn),
    CONSTRAINT FK_KERNEL_X509CERTS_ROLEID FOREIGN KEY (ks_roleid) REFERENCES kernel_role (ks_id)
);

CREATE INDEX IX_KERNL_X509CRT_CERTSN_TID ON kernel_x509certificates (ks_tid, certsn);
CREATE INDEX IX_KERNL_X509CRT_NOTBFR_TID ON kernel_x509certificates (ks_tid, notBefore);
CREATE INDEX IX_KERNL_X509CRT_NOTAFTER_TID ON kernel_x509certificates (ks_tid, notAfter);
CREATE INDEX IX_KERNL_X509CRT_PROFILE_TID ON kernel_x509certificates (ks_tid, ks_profile);
CREATE INDEX IX_KERNL_X509CRT_STATE_TID ON kernel_x509certificates (ks_tid, state);
CREATE INDEX IX_KERNL_X509CRT_BLOCKED_TID ON kernel_x509certificates (ks_tid, blocked);
CREATE INDEX IX_KERNL_X509CRT_NAME_TID ON kernel_x509certificates (ks_tid, ks_name);
CREATE INDEX IX_KERNL_X509CRT_ROLEID_TID ON kernel_x509certificates (ks_tid, ks_roleid);

CREATE TABLE kernel_cvcertificates (
    car            VARCHAR2(24) CONSTRAINT CHK_KERNEL_CVCERTIFICATES_CAR NOT NULL,
    chr            VARCHAR2(24) CONSTRAINT CHK_KERNEL_CVCERTIFICATES_CHR NOT NULL,
    ks_profile     NUMBER(5, 0) CONSTRAINT CHK_KERNEL_CVCERTIFICATES_KSP NOT NULL,
    cert           BLOB CONSTRAINT CHK_KERNEL_CVCERTIFICATES_C NOT NULL,
    privateKey     BLOB,
    privateKeyType VARCHAR2(64),
    ced            DATE CONSTRAINT CHK_KERNEL_CVCERTIFICATES_CED NOT NULL,
    blocked        NUMBER(1, 0) DEFAULT (0),
    ks_tid         RAW(16),

    CONSTRAINT PK_KERNEL_CVCERTIFICATES PRIMARY KEY (chr),
    CONSTRAINT CHK_KERNEL_CVCERTIFICATES_B CHECK (blocked IN (0, 1))
);

CREATE INDEX IX_KERNL_CVCRT_PROFILE_TID ON kernel_cvcertificates (ks_tid, ks_profile);
CREATE INDEX IX_KERNL_CVCRT_CED_TID ON kernel_cvcertificates (ks_tid, ced);
CREATE INDEX IX_KERNL_CVCRT_BLOCKED_TID ON kernel_cvcertificates (ks_tid, blocked);

CREATE TABLE kernel_activationdata (
    ks_id                 NUMBER(10, 0) CONSTRAINT CHK_KERNEL_ACTIVATIONDATA_KID NOT NULL,
    ks_uid                VARCHAR2(64) CONSTRAINT CHK_KERNEL_ACTIVATIOND_KSUID NOT NULL,
    activationPWD         VARCHAR2(64) CONSTRAINT CHK_KERNEL_ACTIVATIONDATA_AWD NOT NULL,
    activationPWDNotAfter TIMESTAMP CONSTRAINT CHK_KERNEL_ACTIVATIONDATA_AA NOT NULL,
    ks_tid                RAW(16),

    CONSTRAINT PK_KERNEL_ACTIVATIONDATA PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_ACTIVATIONDATA_KSUID FOREIGN KEY (ks_uid) REFERENCES kernel_user (ks_uid) ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_ACTDATA_UID_TID ON kernel_activationdata (ks_tid, ks_uid);

CREATE SEQUENCE inc_kernel_activationdata_id INCREMENT BY 1 START WITH 1 CACHE 20;

CREATE TABLE kernel_config (
    ks_id        NUMBER(10, 0) CONSTRAINT CHK_KERNEL_CONFIG_KS_ID NOT NULL,
    nodeID       VARCHAR2(20),
    moduleID     VARCHAR2(16) CONSTRAINT CHK_KERNEL_CONFIG_MODULEID NOT NULL,
    ks_key       VARCHAR2(32) CONSTRAINT CHK_KERNEL_CONFIG_KS_KEY NOT NULL,
    ks_value     CLOB CONSTRAINT CHK_KERNEL_CONFIG_KS_VALUE NOT NULL,
    ks_uniqueKey VARCHAR2(64) CONSTRAINT CHK_KERNEL_CONFIG_KSUK NOT NULL,
    jpaVersion   NUMBER(19, 0) CONSTRAINT CHK_KERNEL_CONFIG_JPAVERSION NOT NULL,
    ks_tid       RAW(16),

    CONSTRAINT PK_KERNEL_CONFIG PRIMARY KEY (ks_id),
    CONSTRAINT UK_KRNL_CONFIG_NID_MID_KK_KUK UNIQUE (nodeID, moduleID, ks_key, ks_uniqueKey)
);

CREATE INDEX IX_KERNEL_CONF_NID_MID_KK_TID ON kernel_config (ks_tid, nodeID, moduleID, ks_key);
CREATE INDEX IX_KERNEL_CONF_ID_TID ON kernel_config (ks_tid, ks_id);
CREATE SEQUENCE inc_kernel_config_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE TABLE kernel_node (
    nodeID           VARCHAR2(20) CONSTRAINT CHK_KERNEL_NODE_NODEID NOT NULL,
    nodeType         VARCHAR2(3) CONSTRAINT CHK_KERNEL_NODE_NODETYPE_NN NOT NULL,
    externalHostName VARCHAR2(100) CONSTRAINT CHK_KERNEL_NODE_EHN NOT NULL,
    internalHostName VARCHAR2(100) CONSTRAINT CHK_KERNEL_NODE_IHN NOT NULL,
    nodeState        VARCHAR2(8) CONSTRAINT CHK_KERNEL_NODE_NODESTATE_NN NOT NULL,
    hasGossipRouter  NUMBER(1, 0) DEFAULT (0),
    ks_priority      NUMBER(3, 0) CONSTRAINT CHK_KERNEL_NODE_KS_PRIORITY NOT NULL,
    jpaVersion       NUMBER(19, 0) CONSTRAINT CHK_KERNEL_NODE_JPAVERSION NOT NULL,

    CONSTRAINT PK_KERNEL_NODE PRIMARY KEY (nodeID, nodeType),
    CONSTRAINT CHK_KERNEL_NODE_NODETYPE CHECK (nodeType IN ('MGT', 'SVC')) ENABLE,
    CONSTRAINT CHK_KERNEL_NODE_NODESTATE CHECK (nodeState IN ('ENABLED', 'SHUTDOWN', 'DISABLED')) ENABLE,
    CONSTRAINT UK_KERNEL_NODE_NT_IHN UNIQUE (nodeType, internalHostName)
);

CREATE TABLE kernel_group (
    groupId    NUMBER(10, 0) CONSTRAINT CHK_KERNEL_GROUP_GROUPID NOT NULL,
    groupName  VARCHAR(64) CONSTRAINT CHK_KERNEL_GROUP_GROUPNAME NOT NULL,
    autoGroup  NUMBER(1, 0) DEFAULT (0),
    jpaVersion NUMBER(20, 0) CONSTRAINT CHK_KERNEL_GROUP_JPAVERSION NOT NULL,
    ks_tid     RAW(16),

    CONSTRAINT PK_KERNEL_GROUP PRIMARY KEY (groupId),
    CONSTRAINT CHK_KERNEL_GROUP_AUTOGROUP CHECK (autoGroup IN (0, 1)) ENABLE,
    CONSTRAINT UK_KERNEL_GROUP_TID_GN UNIQUE (ks_tid, groupName)
);

CREATE SEQUENCE inc_kernel_group_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE TABLE kernel_usergroup (
    ks_uid     VARCHAR(64) CONSTRAINT CHK_KERNEL_USERGROUP_KS_UID NOT NULL,
    groupId    NUMBER(10, 0) CONSTRAINT CHK_KERNEL_USERGROUP_GROUPID NOT NULL,
    jpaVersion NUMBER(20, 0) CONSTRAINT CHK_KERNEL_USERGROUP_JV NOT NULL,
    ks_tid     RAW(16),

    CONSTRAINT PK_KERNEL_USERGROUP PRIMARY KEY (ks_uid, groupId),
    CONSTRAINT FK_KERNEL_USERGROUP_KSUID FOREIGN KEY (ks_uid) REFERENCES kernel_user (ks_uid) ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USERGROUP_GRPID FOREIGN KEY (groupId) REFERENCES kernel_group (groupId) ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_USRGRP_GRPID_TID ON kernel_usergroup (ks_tid, groupId);

CREATE TABLE kernel_text_resources (
    ks_id        NUMBER(10, 0) CONSTRAINT CHK_KERNEL_TEXT_RESOURCES_KID NOT NULL,
    moduleId     VARCHAR2(16) CONSTRAINT CHK_KERNEL_TEXT_RESOURCES_MID NOT NULL,
    language     VARCHAR2(3),
    country      VARCHAR2(2),
    variant      VARCHAR2(18),
    content      BLOB CONSTRAINT CHK_KERNEL_TEXT_RESOURCES_C NOT NULL,
    lastChange   TIMESTAMP(0) CONSTRAINT CHK_KERNEL_TEXT_RESOURCES_LC NOT NULL,
    jpaVersion   NUMBER(20, 0) CONSTRAINT CHK_KERNEL_TEXT_RESOURCES_JV NOT NULL,
    ks_uniqueKey VARCHAR2(64) CONSTRAINT CHK_KERNEL_TEXT_RESOURCES_KUK NOT NULL,
    ks_tid       RAW(16),

    CONSTRAINT PK_KERNEL_TEXT_RESOURCES PRIMARY KEY (ks_id),
    CONSTRAINT UK_KERNEL_TEXT_RESOURCES UNIQUE (ks_tid, moduleId, ks_uniqueKey)
);

CREATE SEQUENCE inc_kernel_text_resources_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE TABLE kernel_group_property (
    ks_id        NUMBER(10, 0) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_KID NOT NULL,
    groupId      NUMBER(10, 0) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_GID NOT NULL,
    ks_key       VARCHAR2(32) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_KK NOT NULL,
    strValue     CLOB,
    binaryValue  BLOB CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_BV NOT NULL,
    ks_type      NUMBER(5, 0) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_KT NOT NULL,
    ks_expiresOn DATE         DEFAULT NULL,
    ks_flags     NUMBER(10, 0) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_KSF NOT NULL,
    syncFlag     NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_SF NOT NULL,
    jpaVersion   NUMBER(20, 0) CONSTRAINT CHK_KERNEL_GROUP_PROPERTY_JV NOT NULL,
    ks_tid       RAW(16),

    CONSTRAINT PK_KERNEL_GROUP_PROPERTY_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT UK_KERNEL_GROUP_PROPERTY UNIQUE (groupId, ks_key),
    CONSTRAINT FK_KERNEL_GROUP_PROPERTY_GRPID FOREIGN KEY (groupId) REFERENCES kernel_group (groupId) ON DELETE CASCADE
);

CREATE SEQUENCE inc_kernel_group_property_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE INDEX IX_KERNEL_GROUP_PROP_TID ON kernel_group_property (ks_tid);

CREATE TABLE kernel_user_property (
    ks_id        NUMBER(10, 0) CONSTRAINT CHK_KERNEL_USER_PROPERTY_KD NOT NULL,
    ks_uid       VARCHAR2(64) CONSTRAINT CHK_KERNEL_USER_PROPERTY_KUD NOT NULL,
    ks_key       VARCHAR2(32) CONSTRAINT CHK_KERNEL_USER_PROPERTY_KK NOT NULL,
    strValue     CLOB,
    binaryValue  BLOB CONSTRAINT CHK_KERNEL_USER_PROPERTY_BV NOT NULL,
    ks_type      NUMBER(5, 0) CONSTRAINT CHK_KERNEL_USER_PROPERTY_KT NOT NULL,
    ks_expiresOn DATE         DEFAULT NULL,
    ks_flags     NUMBER(10, 0) CONSTRAINT CHK_KERNEL_USER_PROPERTY_KF NOT NULL,
    syncFlag     NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_KERNEL_USER_PROPERTY_SF NOT NULL,
    jpaVersion   NUMBER(20, 0) CONSTRAINT CHK_KERNEL_USER_PROPERTY_JV NOT NULL,
    ks_tid       RAW(16),

    CONSTRAINT PK_KERNEL_USER_PROPERTY_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT UK_KERNEL_USER_PROPERTY_KUD_KK UNIQUE (ks_uid, ks_key),
    CONSTRAINT FK_KERNEL_USER_PROPERTY_KS_UID FOREIGN KEY (ks_uid) REFERENCES kernel_user (ks_uid) ON DELETE CASCADE
);

CREATE SEQUENCE inc_kernel_user_property_id INCREMENT BY 1 START WITH 1 CACHE 5;
CREATE INDEX IX_KERNEL_USER_PROP_TID ON kernel_user_property (ks_tid);

CREATE TABLE kernel_role_permission (
    role_id    NUMBER(10, 0) CONSTRAINT CHK_KERNEL_ROLE_PERMISSION_RD NOT NULL,
    permission VARCHAR2(128) CONSTRAINT CHK_KERNEL_ROLE_PERMISSION_P NOT NULL,

    CONSTRAINT PK_KERNEL_ROLE_PERMISSION PRIMARY KEY (role_id, permission),
    CONSTRAINT FK_KERNEL_ROLE_PERMISSION FOREIGN KEY (role_id) REFERENCES kernel_role (ks_id) ON DELETE CASCADE
);

CREATE SEQUENCE inc_kernel_roleperm_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE TABLE kernel_auditing (
    ks_id               NUMBER(20, 0) CONSTRAINT CHK_KERNEL_AUDITING_KS_ID NOT NULL,
    auditAction         NUMBER(5, 0) CONSTRAINT CHK_KERNEL_AUDITING_AA NOT NULL,
    auditModuleId       VARCHAR2(16) CONSTRAINT CHK_KERNEL_AUDITING_AMI NOT NULL,
    auditTimeStamp      DATE CONSTRAINT CHK_KERNEL_AUDITING_ATM NOT NULL,
    auditOperatorName   VARCHAR2(255) CONSTRAINT CHK_KERNEL_AUDITING_ATPN NOT NULL,
    auditOperatorRoleId NUMBER(10, 0),
    auditSubject        NUMBER(10, 0) CONSTRAINT CHK_KERNEL_AUDITING_AS NOT NULL,
    auditSubjectId      VARCHAR2(255),
    auditDetails        CLOB,
    ipAddress           VARCHAR2(45),
    ks_tid              RAW(16),

    CONSTRAINT PK_KERNEL_AUDITING PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_AUDIT_OPROLEID FOREIGN KEY (auditOperatorRoleId) REFERENCES kernel_role (ks_id) ON DELETE SET NULL
);

CREATE INDEX IX_KERNEL_AUDIT_MOD_TID ON kernel_auditing (ks_tid, auditModuleId);
CREATE INDEX IX_KERNEL_AUDIT_ACT_TID ON kernel_auditing (ks_tid, auditAction);
CREATE INDEX IX_KERNEL_AUDIT_SUB_TID ON kernel_auditing (ks_tid, auditSubject);
CREATE INDEX IX_KERNEL_AUDIT_TST_TID ON kernel_auditing (ks_tid, auditTimeStamp);
CREATE INDEX IX_KERNEL_AUDIT_OPN_TID ON kernel_auditing (ks_tid, auditOperatorName);
CREATE INDEX IX_KERNL_AUDIT_OPROLEID_TID ON kernel_auditing (ks_tid, auditOperatorRoleId);

CREATE SEQUENCE inc_kernel_audit_id INCREMENT BY 1 START WITH 1 CACHE 100 MAXVALUE 9223372036854775808;

CREATE TABLE kernel_monitoring (
    ks_id        NUMBER(20, 0) CONSTRAINT CHK_KERNEL_MONITORING_KS_ID NOT NULL,
    ks_timestamp DATE CONSTRAINT CHK_KERNEL_MONITORING_KST NOT NULL,
    ks_data      CLOB,
    ks_tid       RAW(16),

    CONSTRAINT PK_KERNEL_MONITORING PRIMARY KEY (ks_id)
);

CREATE INDEX IX_KERNEL_MONITORING_TS_TID ON kernel_monitoring (ks_tid, ks_timestamp);

CREATE SEQUENCE inc_kernel_monitor_id INCREMENT BY 1 START WITH 1 CACHE 5;

CREATE TABLE kernel_x509certificates_ext (
    issuerdn     VARCHAR2(255 BYTE) CONSTRAINT CHK_KERNEL_X509CERTIFICATES_I NOT NULL ENABLE,
    certsn       VARCHAR2(32 BYTE) CONSTRAINT CHK_KERNEL_X509CERTIFICATES_C NOT NULL ENABLE,
    last_used    DATE,
    failedLogins NUMBER(5, 0) DEFAULT (0) CONSTRAINT CHK_KERNEL_X509CERTIFICATES_F NOT NULL,

    CONSTRAINT PK_KERNEL_X509CERT_EXT_IN_CN PRIMARY KEY (issuerDN, certSN),
    CONSTRAINT FK_KERNEL_X509CERT_ISSUER_CERT FOREIGN KEY (issuerDN, certSN) REFERENCES kernel_x509certificates (issuerDN, certSN) ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_X509CERT_EXT_LASTUSED ON kernel_x509certificates_ext (last_used);

CREATE TABLE kernel_event_request (
    ks_id           RAW(16) CONSTRAINT CHK_KERNL_EV_REQ_KS_ID NOT NULL,
    type            NUMBER(3, 0) CONSTRAINT CHK_KERNL_EV_REQ_TYPE NOT NULL,
    status          NUMBER(2, 0) CONSTRAINT CHK_KERNL_EV_REQ_STATUS NOT NULL,
    ks_data         CLOB,
    ks_result       CLOB,
    createDate      DATE CONSTRAINT CHK_KERNL_EV_REQ_CREATE_DATE NOT NULL,
    lastUpdate      DATE CONSTRAINT CHK_KERNL_EV_REQ_LAST_UPDATE NOT NULL,
    ownerIssuerDN   VARCHAR2(255 BYTE) CONSTRAINT CHK_KERNL_EV_REQ_IDN NOT NULL,
    ownerCertSN     VARCHAR2(32 BYTE) CONSTRAINT CHK_KERNL_EV_REQ_CTSN NOT NULL,
    ownerId         RAW(16) CONSTRAINT CHK_KERNL_EV_REQ_OWNERID NOT NULL,
    recipientId     RAW(16) CONSTRAINT CHK_KERNL_EV_REQ_RECIPIENTID NOT NULL,
    CONSTRAINT PK_KERNL_EV_REQ PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNL_EV_REQ_X509_ISS_CERT FOREIGN KEY (ownerIssuerDN, ownerCertSN)
        REFERENCES kernel_x509certificates (issuerDN, certSN)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_EV_REQ_CREATEDATE ON kernel_event_request (createDate);
CREATE INDEX IX_KERNL_EV_REQ_LASTUPDATE ON kernel_event_request (lastUpdate);
CREATE INDEX IX_KERNL_EV_REQ_OWNERID ON kernel_event_request (ownerId);
CREATE INDEX IX_KERNL_EV_REQ_RECIPIENTID ON kernel_event_request (recipientId);

CREATE TABLE mT_role_reference_data (
    ks_id            NUMBER(20, 0) CONSTRAINT CHK_MTROLE_KS_ID NOT NULL,
    ks_role          VARCHAR(128) CONSTRAINT CHK_MTROLE_KS_ROLE NOT NULL,
    ks_active        NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_MTROLE_KS_ACTIVE NOT NULL,
    systemRole       NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_MTROLE_SYSTEMROLE NOT NULL,
    accessToAllUsers NUMBER(1, 0) DEFAULT (0) CONSTRAINT CHK_MTROLE_DATA_AR NOT NULL,
    jpaVersion       NUMBER(20, 0) CONSTRAINT CHK_MTROLE_DATA_JV NOT NULL,

    CONSTRAINT PK_MT_ROLE_REFERENCE_DATA PRIMARY KEY (ks_id)
);

CREATE SEQUENCE inc_mT_role_reference_data INCREMENT BY 1 START WITH 1 CACHE 5;

-- insert kernel tenant default roles
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion )
VALUES ( inc_mT_role_reference_data.nextval, 'SUPER_ADMIN', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion )
VALUES ( inc_mT_role_reference_data.nextval, 'ADMIN', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion )
VALUES ( inc_mT_role_reference_data.nextval, 'HELPDESK', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion )
VALUES ( inc_mT_role_reference_data.nextval, 'REVIEWER', 1, 1, 1, 0 );

CREATE TABLE mT_role_perm_reference_data (
    role_id    NUMBER(10, 0) CONSTRAINT CHK_MTROLE_DATA_ROLE_ID NOT NULL,
    permission VARCHAR(128) CONSTRAINT CHK_MTROLE_DATA_PERMISSION NOT NULL,

    CONSTRAINT PK_MT_ROLE_PERM_REFERENCE_DATA PRIMARY KEY (role_id, permission),
    CONSTRAINT FK_MT_ROLE_REFERENCE_DATA_RID FOREIGN KEY (role_id) REFERENCES mT_role_reference_data (ks_id) ON DELETE CASCADE
);

-- insert kernel tenant default role permissions
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_OPERATOR_CERT_DOWNLOAD' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_OPERATOR_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_OPERATOR_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_SYSTEMINFO' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_PORTAL_SERVICES_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_PORTAL_SERVICES_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_ADVANCED_SETTINGS_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_ADVANCED_SETTINGS_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_GROUP_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_GROUP_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_AUTO_GROUPING' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'DB_TEXT_RESOURCE_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'DB_TEXT_RESOURCE_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_ROLEPERMISSION_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_ROLEPERMISSION_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_ROLE_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_ROLE_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_ACCESS_MANAGEMENT_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_USER_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_USER_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_AUDITING_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_MONITORING_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_TENANT_DELETE_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_TENANT_DELETE_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_TENANT_SUSPEND' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_TENANT_RESUME' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_EVENT_REQUEST_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_EVENT_REQUEST_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_STORAGE_PERIOD_VIEW' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_STORAGE_PERIOD_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'SUPER_ADMIN';
-- ADMIN
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_SYSTEMINFO' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_PORTAL_SERVICES_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_PORTAL_SERVICES_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_GROUP_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_GROUP_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_AUTO_GROUPING' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'DB_TEXT_RESOURCE_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'DB_TEXT_RESOURCE_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_ADVANCED_SETTINGS_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_USER_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_USER_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'KERNEL_AUDITING_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_EVENT_REQUEST_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_EVENT_REQUEST_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_STORAGE_PERIOD_VIEW' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_STORAGE_PERIOD_MANAGE' FROM mT_role_reference_data WHERE ks_role = 'ADMIN';
-- HELPDESK
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_VIEW' FROM mT_role_reference_data WHERE ks_role = 'HELPDESK';
-- REVIEWER
INSERT INTO mT_role_perm_reference_data SELECT ks_id, 'SSMS_VIEW' FROM mT_role_reference_data WHERE ks_role = 'REVIEWER';

-- insert kernel default roles
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( inc_kernel_role_id.nextval, 'SUPER_ADMIN', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( inc_kernel_role_id.nextval, 'ADMIN', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( inc_kernel_role_id.nextval, 'HELPDESK', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( inc_kernel_role_id.nextval, 'REVIEWER', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );

-- insert default role permission assignements
-- kernel authorizations
-- SUPER_ADMIN
-- ************************************************************************************* **
--                             REMEMBER          REMEMBER
-- WHEN A NEW PERMISSION FOR SUPER_ADMIN WILL BE ADD HERE THAN REMEBER TO ADD IT IN THE  **
-- KERNEL LOGIC class KernelAuthorization FOR CU RECOVERY FUNCTION OF SUPER_ADMIN ROLE   **
-- ************************************************************************************* **
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_OPERATOR_CERT_DOWNLOAD' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_OPERATOR_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_OPERATOR_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_SERVER_SSL_CERT_CREATE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_LICENCE_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_LICENCE_UPLOAD' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_SYSTEMINFO' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_PORTAL_SERVICES_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_PORTAL_SERVICES_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_ADVANCED_SETTINGS_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ADVANCED_SETTINGS_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_GROUP_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_GROUP_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_AUTO_GROUPING' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'DB_TEXT_RESOURCE_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'DB_TEXT_RESOURCE_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ROLEPERMISSION_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ROLEPERMISSION_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_CA_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ROLE_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ROLE_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ACCESS_MANAGEMENT_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_USER_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_USER_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_AUDITING_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_MONITORING_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_TENANT_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_TENANT_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_EVENT_REQUEST_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_EVENT_REQUEST_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_STORAGE_PERIOD_VIEW' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_STORAGE_PERIOD_MANAGE' FROM kernel_role WHERE ks_role = 'SUPER_ADMIN';
-- ADMIN
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_PORTAL_SERVICES_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_PORTAL_SERVICES_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_SYSTEMINFO' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_LICENCE_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_ADVANCED_SETTINGS_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_ADVANCED_SETTINGS_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_GROUP_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_GROUP_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_AUTO_GROUPING' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'DB_TEXT_RESOURCE_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'DB_TEXT_RESOURCE_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_USER_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_USER_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'KERNEL_AUDITING_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_TENANT_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_TENANT_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_EVENT_REQUEST_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_EVENT_REQUEST_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_STORAGE_PERIOD_VIEW' FROM kernel_role WHERE ks_role = 'ADMIN';
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_STORAGE_PERIOD_MANAGE' FROM kernel_role WHERE ks_role = 'ADMIN';
-- HELPDESK
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_VIEW' FROM kernel_role WHERE ks_role = 'HELPDESK';

INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_VIEW' FROM kernel_role WHERE ks_role = 'REVIEWER';

-- Move some logic to DB func. see MUL-1536 for more detail info --
CREATE OR REPLACE FUNCTION is_portal_has_access (flags NUMBER)
    RETURN NUMBER
AS
    ACCESS_ALL NUMBER ;
    ACCESS_NO_APP NUMBER;
    APP_PORTAL_ACCESS NUMBER;
BEGIN
    ACCESS_NO_APP     := 128; -- 0x80;
    ACCESS_ALL        := 0;   -- 0x00;
    APP_PORTAL_ACCESS := 192; -- 0xC0; The mask
    IF ( (BitAnd(flags, APP_PORTAL_ACCESS) = ACCESS_ALL) OR (BitAnd(flags, APP_PORTAL_ACCESS) = ACCESS_NO_APP))  THEN
        RETURN 1;
    END IF;

    RETURN 0;
END;

CREATE OR REPLACE FUNCTION CAST_TO_VARCHAR2 (val CLOB)
    RETURN VARCHAR2 AS
BEGIN
    RETURN CAST( val AS VARCHAR2) ;
END;
