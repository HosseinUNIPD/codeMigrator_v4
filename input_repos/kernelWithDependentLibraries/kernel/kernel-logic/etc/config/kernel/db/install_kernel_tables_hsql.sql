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
-- 2014-07-09 14 DM set ks_role to be unique. #33688
-- 2014-07-25 14 DM add new table kernel_auditing, #33447
-- 2014-07-25 14 DM add new permission KERNEL_AUDITING_VIEW to SUPER_ADMIN, ADMIN #33453
-- 2014-08-20 14 EG add kernel_monitoring table
-- 2014-08-20 14 SK added syncFlag to kernel_group_property and kernel_user_property
-- 2014-08-21 14 PS delete kernel_monitoring table first
-- 2014-08-27 14 DM rename kernel_auditing auditChanges into auditSubjectId
-- 2014-08-31 14 EG add ks_id to kernle_monitor
-- 2014-09-05 14 MA add new permission KERNEL_MONITORING_VIEW to SUPER_ADMIN
-- 2016-07-29 17 EK a new table kernelx508certificates_extension added to keep additional information
-- 2016-07-29 17 TD added 'ipAddress' column in kernel_auditing table
-- 2016-08-12 17 MH added 'failedLogins' column to kernelx508certificates_ext
-- 2017-07-06 22 TD added permission SSMS_SERVER_SSL_CERT_CREATE to SUPER_ADMIN
-- 2019-04-01 150 MK added ks_tid discriminator fields to related tables
-- 2019-04-01 150 OK added kernel_tenants table create script and ks_tid field char length increased
-- 2019-04-02 150 FŞ fixed cu tests by removing invalid comma from kernel_tenants and adding uuid value instead of calling uuid() method
-- 2019-04-09 150 MK added tenant page permission to SUPER_ADMIN and ADMIN
-- 2019-04-15 150 LE added oneAppForAll and defaultTenant columns to kernel_tenant
-- 2019-12-02 150 OK created mT_role_reference_data and mT_role_perm_reference_data tables
-- 2020-01-30 150 ES added suspended to kernel_tenants
-- 2020-03-31 150 DT add index on field ks_tid
-- 2020-04-20 150 FS changed kernel_tenants.status to int-based enum (MUL-786)
-- 2020-04-21 150 DT rename foreign key constraint to one rule for all DB
-- 2020-08-26 153 DT fixes indexes for MUL-1298
-- 2020-10-16 154 KS added kernel_event_request table and permissions 'SSMS_EVENT_REQUEST_VIEW', 'SSMS_EVENT_REQUEST_MANAGE'
-- 2020-12-02 154 OK change SSMS_USER_VIEW and SSMS_ADVANCED_SETTINGS_VIEW permissions as KERNEL_USER_VIEW and
--                   KERNEL_ADVANCED_SETTINGS_VIEW for MUL-1464
-- 2021-01-20 154 YL add function "is_portal_has_access" that used for getPropeties functionality  see MUL-1536
-- 2023-01-05 155 BT added permission SSMS_STORAGE_PERIOD_VIEW and SSMS_STORAGE_PERIOD_MANAGE to SUPER_ADMIN and ADMIN

DROP TABLE IF EXISTS kernel_node;
DROP TABLE IF EXISTS kernel_config;
DROP TABLE IF EXISTS kernel_activationdata;
DROP TABLE IF EXISTS kernel_cvcertificates;
DROP TABLE IF EXISTS kernel_event_request;
DROP TABLE IF EXISTS kernel_x509certificates;
DROP TABLE IF EXISTS kernel_group_property;
DROP TABLE IF EXISTS kernel_user_property;
DROP TABLE IF EXISTS kernel_usergroup;
DROP TABLE IF EXISTS kernel_user_role_mgt;
DROP TABLE IF EXISTS kernel_group;
DROP TABLE IF EXISTS kernel_user;
DROP TABLE IF EXISTS kernel_versions;
DROP TABLE IF EXISTS kernel_text_resources;
DROP TABLE IF EXISTS kernel_role_permission;
DROP TABLE IF EXISTS kernel_role;
DROP TABLE IF EXISTS kernel_monitoring;
DROP TABLE IF EXISTS kernel_x509certificates_ext;
DROP TABLE IF EXISTS kernel_tenants;
DROP TABLE IF EXISTS mT_role_perm_reference_data;
DROP TABLE IF EXISTS mT_role_reference_data;

CREATE TABLE kernel_tenants (
    ks_id          UUID NOT NULL,
    tenantId       VARCHAR(64) NOT NULL,

    fullName       VARCHAR(65) NOT NULL,
    contactEmail   VARCHAR(32),
    contactPhone   VARCHAR(32),

    createDate     TIMESTAMP,
    deactivateDate TIMESTAMP,

    shared         BOOLEAN NOT NULL,
    status         TINYINT NOT NULL,
    defaultTenant  BOOLEAN DEFAULT FALSE,
    master         BOOLEAN DEFAULT FALSE,
    suspended      BOOLEAN DEFAULT FALSE,
    PRIMARY KEY ( ks_id )
);
CREATE INDEX IX_KERNL_TENANTS_TID ON kernel_tenants ( tenantId );
CREATE INDEX IX_KERNL_TENANTS_SHARED ON kernel_tenants ( shared );
CREATE INDEX IX_KERNL_TENANTS_STATUS ON kernel_tenants ( status );

-- CREATE INDEX kernel_tenants_i1 ON kernel_tenants (ks_tid, shared, status);
INSERT INTO kernel_tenants ( ks_id,
                             tenantId,
                             fullName,
                             contactEmail,
                             contactPhone,
                             createDate,
                             deactivateDate,
                             shared,
                             status,
                             defaultTenant,
                             master,
                             suspended )
VALUES ( UUID(), 'MASTER', 'KOBIL Systems GmbH', NULL, NULL, now(), NULL, TRUE, 0, TRUE, TRUE, 0 );

CREATE TABLE kernel_versions (
    ks_key     VARCHAR(20) NOT NULL,
    ks_version VARCHAR(20) NOT NULL,

    PRIMARY KEY ( ks_key )
);

CREATE TABLE kernel_user (
    ks_uid      VARCHAR(64) NOT NULL,
    userLoginId VARCHAR(64) NOT NULL,
    jpaVersion  BIGINT NOT NULL,
    ks_tid      UUID,
    PRIMARY KEY ( ks_uid ),
    CONSTRAINT UK_KERNEL_USER_LOGIN_ID UNIQUE ( ks_tid, userLoginId )
);

CREATE TABLE kernel_role (
    ks_id            INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    ks_role          VARCHAR(128) NOT NULL,
    ks_active        BIT(1) DEFAULT 0,
    systemRole       BIT(1) DEFAULT 0,
    accessToAllUsers BIT(1) DEFAULT 0,
    jpaVersion       BIGINT NOT NULL,
    ks_tid           UUID,

    CONSTRAINT UX_KERNEL_ROLE_ROLE_TID UNIQUE ( ks_tid, ks_role )
);



CREATE TABLE kernel_user_role_mgt (
    ks_id      INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    ks_uid     VARCHAR(64) NOT NULL,
    roleId     INTEGER NOT NULL,
    jpaVersion BIGINT NOT NULL,
    ks_tid     UUID,
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_UID FOREIGN KEY ( ks_uid ) REFERENCES kernel_user ( ks_uid ) ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_RLID FOREIGN KEY ( roleId ) REFERENCES kernel_role ( ks_id ) ON DELETE CASCADE,
    CONSTRAINT UK_KERNEL_USER_ROLE_MGT UNIQUE ( ks_uid, roleId )
);

CREATE INDEX IX_KERNEL_USR_ROLE_MGT_TID ON kernel_user_role_mgt (ks_tid);
CREATE INDEX IX_KERNEL_USR_ROLE_MGT_RID ON kernel_user_role_mgt (roleId);

CREATE TABLE kernel_x509certificates (
    issuerDN       VARCHAR(255) NOT NULL,
    certSN         CHAR(32) NOT NULL,
    subjectDN      VARCHAR(255) NOT NULL,
    notBefore      DATETIME NOT NULL,
    notAfter       DATETIME NOT NULL,
    ks_profile     VARCHAR(64) NOT NULL,
    state          VARCHAR(10) NOT NULL,
    blocked        BIT(1) DEFAULT 0,
    cert           BLOB(1M) NOT NULL,
    privateKey     BLOB(1M),
    privateKeyType VARCHAR(64),
    ks_name        VARCHAR(64),
    email          VARCHAR(128),
    ks_roleid      INTEGER,
    ks_password    VARBINARY(256),
    ks_tid         UUID,
    CHECK (state = 'PRODUCED' OR state = 'DELIVERED'),
    PRIMARY KEY ( issuerDN, certSN ),
    CONSTRAINT FK_KERNEL_X509CERTS_ROLEID FOREIGN KEY ( ks_roleid ) REFERENCES kernel_role ( ks_id )
);
CREATE INDEX IX_KERNL_X509CRT_CERTSN_TID ON kernel_x509certificates ( ks_tid, certsn );
CREATE INDEX IX_KERNL_X509CRT_NOTBFR_TID ON kernel_x509certificates ( ks_tid, notBefore );
CREATE INDEX IX_KERNL_X509CRT_NOTAFTER_TID ON kernel_x509certificates ( ks_tid, notAfter );
CREATE INDEX IX_KERNL_X509CRT_PROFILE_TID ON kernel_x509certificates ( ks_tid, ks_profile );
CREATE INDEX IX_KERNL_X509CRT_STATE_TID ON kernel_x509certificates ( ks_tid, state );
CREATE INDEX IX_KERNL_X509CRT_BLOCKED_TID ON kernel_x509certificates ( ks_tid, blocked );
CREATE INDEX IX_KERNL_X509CRT_NAME_TID ON kernel_x509certificates ( ks_tid, ks_name );
CREATE INDEX IX_KERNL_X509CRT_ROLEID_TID ON kernel_x509certificates ( ks_tid, ks_roleid );


CREATE TABLE kernel_cvcertificates (
    car            CHAR(24) NOT NULL,
    chr            CHAR(24) NOT NULL,
    ks_profile     SMALLINT NOT NULL,
    cert           BLOB NOT NULL,
    privateKey     BLOB,
    privateKeyType VARCHAR(64),
    ced            DATETIME NOT NULL,
    blocked        BIT(1) DEFAULT 0,
    ks_tid         UUID,
    PRIMARY KEY ( chr )
);

CREATE INDEX IX_KERNL_CVCRT_PROFILE_TID ON kernel_cvcertificates ( ks_tid, ks_profile );
CREATE INDEX IX_KERNL_CVCRT_CED_TID ON kernel_cvcertificates ( ks_tid, ced );
CREATE INDEX IX_KERNL_CVCRT_BLOCKED_TID ON kernel_cvcertificates ( ks_tid, blocked );

CREATE TABLE kernel_activationdata (
    ks_id                 INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    ks_uid                VARCHAR(64) NOT NULL,
    activationPWD         VARCHAR(64) NOT NULL,
    activationPWDNotAfter TIMESTAMP NOT NULL,
    ks_tid                UUID,
    CONSTRAINT FK_KERNEL_ACTIVATIONDATA_KSUID FOREIGN KEY ( ks_uid ) REFERENCES kernel_user ( ks_uid ) ON DELETE CASCADE
);
CREATE INDEX IX_KERNL_ACTDATA_UID_TID ON kernel_activationdata ( ks_tid, ks_uid );


CREATE TABLE kernel_config (
    ks_id        INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    nodeID       VARCHAR(20),
    moduleID     VARCHAR(16) NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    ks_value     LONGVARCHAR(128000) NOT NULL,
    ks_uniqueKey VARCHAR(64) NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       UUID,
    CONSTRAINT UK_KRNL_CONFIG_NID_MID_KK_KUK UNIQUE ( nodeID, moduleID, ks_key, ks_uniqueKey )
);

CREATE INDEX IX_KERNEL_CONF_NID_MID_KK_TID ON kernel_config ( ks_tid, nodeID, moduleID, ks_key );
CREATE INDEX IX_KERNEL_CONF_ID_TID ON kernel_config ( ks_tid, ks_id );



CREATE TABLE kernel_node (
    nodeID           VARCHAR(20) NOT NULL,
    nodeType         VARCHAR(3) NOT NULL,
    externalHostName VARCHAR(100) NOT NULL,
    internalHostName VARCHAR(100) NOT NULL,
    nodeState        VARCHAR(8) NOT NULL,
    hasGossipRouter  BIT(1) DEFAULT 0,
    ks_priority      TINYINT NOT NULL,
    jpaVersion       BIGINT NOT NULL,

    PRIMARY KEY ( nodeID, nodeType ),
    CONSTRAINT UK_KERNEL_NODE_NT_IHN UNIQUE ( nodeType, internalHostName ),
    CHECK (nodeType = 'MGT' OR nodeType = 'SVC'),
    CHECK (nodeState = 'ENABLED' OR nodeState = 'DISABLED' OR nodeState = 'SHUTDOWN')
);

DROP TABLE IF EXISTS kernel_group;
CREATE TABLE kernel_group (
    groupId    INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    groupName  VARCHAR(64) NOT NULL UNIQUE,
    autoGroup  BIT(1) DEFAULT 0,
    jpaVersion BIGINT NOT NULL,
    ks_tid     UUID,

    CONSTRAINT UK_KERNEL_GROUP_TID_GN UNIQUE ( groupName, ks_tid )
);

DROP TABLE IF EXISTS kernel_usergroup;
CREATE TABLE kernel_usergroup (
    ks_uid     VARCHAR(64) NOT NULL,
    groupId    INTEGER NOT NULL,
    jpaVersion BIGINT NOT NULL,
    ks_tid     UUID,

    PRIMARY KEY ( ks_uid, groupId ),
    CONSTRAINT FK_KERNEL_USERGROUP_KSUID FOREIGN KEY ( ks_uid ) REFERENCES kernel_user ( ks_uid ) ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USERGROUP_GRPID FOREIGN KEY ( groupId ) REFERENCES kernel_group ( groupId ) ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_USRGRP_GRPID_TID ON kernel_usergroup ( ks_tid, groupId );

CREATE TABLE kernel_text_resources (
    ks_id        INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    moduleId     VARCHAR(16) NOT NULL,
    language     VARCHAR(3),
    country      VARCHAR(2),
    variant      VARCHAR(18),
    ks_tid       UUID,
    content      BLOB NOT NULL,
    lastChange   DATETIME NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_uniqueKey VARCHAR(27) NOT NULL,
    CONSTRAINT UK_KERNEL_TEXT_RESOURCES UNIQUE ( moduleId, ks_uniqueKey, ks_tid )
);

CREATE TABLE kernel_group_property (
    ks_id        INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    groupId      INTEGER NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    strValue     CLOB,
    binaryValue  BLOB NOT NULL,
    ks_type      SMALLINT NOT NULL,
    ks_expiresOn TIMESTAMP DEFAULT NULL,
    ks_flags     INTEGER NOT NULL,
    syncFlag     BIT(1) NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       UUID,

    CONSTRAINT UK_KERNEL_GROUP_PROPERTY UNIQUE ( groupId, ks_key ),
    CONSTRAINT FK_KERNEL_GROUP_PROPERTY_GRPID FOREIGN KEY ( groupId ) REFERENCES kernel_group ( groupId ) ON DELETE CASCADE
);

CREATE INDEX IX_KERNEL_GROUP_PROP_TID ON kernel_group_property ( ks_tid );

CREATE TABLE kernel_user_property (
    ks_id        INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    ks_uid       VARCHAR(64) NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    strValue     CLOB,
    binaryValue  BLOB NOT NULL,
    ks_type      SMALLINT NOT NULL,
    ks_expiresOn TIMESTAMP DEFAULT NULL,
    ks_flags     INTEGER NOT NULL,
    syncFlag     BIT(1) NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       UUID,

    CONSTRAINT UK_KERNEL_USER_PROPERTY_KUD_KK UNIQUE ( ks_uid, ks_key ),
    CONSTRAINT FK_KERNEL_USER_PROPERTY_KS_UID FOREIGN KEY ( ks_uid ) REFERENCES kernel_user ( ks_uid ) ON DELETE CASCADE
);

CREATE INDEX IX_KERNEL_USER_PROP_TID ON kernel_user_property ( ks_tid );

CREATE TABLE kernel_role_permission (
    role_id    INTEGER NOT NULL,
    permission VARCHAR(128) NOT NULL,

    PRIMARY KEY ( role_id, permission ),
    CONSTRAINT FK_KERNEL_ROLE_PERMISSION FOREIGN KEY ( role_id ) REFERENCES kernel_role ( ks_id ) ON DELETE CASCADE
);

CREATE TABLE kernel_auditing (
    ks_id               INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    auditAction         SMALLINT NOT NULL,
    auditModuleId       VARCHAR(16) NOT NULL,
    auditTimeStamp      DATETIME NOT NULL,
    auditOperatorName   VARCHAR(255) NOT NULL,
    auditOperatorRoleId INTEGER,
    auditSubject        INTEGER NOT NULL,
    auditSubjectId      VARCHAR(255),
    auditDetails        LONGVARCHAR,
    ipAddress           VARCHAR(45),
    ks_tid              UUID,

    CONSTRAINT FK_KERNEL_AUDIT_OPROLEID FOREIGN KEY ( auditOperatorRoleId ) REFERENCES kernel_role ( ks_id ) ON DELETE SET NULL
);
CREATE INDEX IX_KERNEL_AUDIT_MOD_TID ON kernel_auditing ( ks_tid, auditModuleId );
CREATE INDEX IX_KERNEL_AUDIT_ACT_TID ON kernel_auditing ( ks_tid, auditAction );
CREATE INDEX IX_KERNEL_AUDIT_SUB_TID ON kernel_auditing ( ks_tid, auditSubject );
CREATE INDEX IX_KERNEL_AUDIT_TST_TID ON kernel_auditing ( ks_tid, auditTimeStamp );
CREATE INDEX IX_KERNEL_AUDIT_OPN_TID ON kernel_auditing ( ks_tid, auditOperatorName );
CREATE INDEX IX_KERNL_AUDIT_OPROLEID_TID ON kernel_auditing ( ks_tid, auditOperatorRoleId );



CREATE TABLE kernel_monitoring (
    ks_id        INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    ks_timestamp DATETIME NOT NULL,
    ks_data      LONGVARCHAR,
    ks_tid       UUID
);

CREATE INDEX IX_KERNEL_MONITORING_TS_TID ON kernel_monitoring ( ks_tid, ks_timestamp );


CREATE TABLE kernel_x509certificates_ext (
    issuerDN     VARCHAR(255) NOT NULL,
    certSN       CHARACTER(32) NOT NULL,
    last_used    TIMESTAMP,
    failedLogins SMALLINT DEFAULT 0 NOT NULL,

    PRIMARY KEY ( issuerDN, certSN ),
    CONSTRAINT FK_KERNEL_X509CERT_ISSUER_CERT FOREIGN KEY ( issuerDN, certSN ) REFERENCES kernel_x509certificates ( issuerDN, certSN ) ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_X509CERT_EXT_LASTUSED ON kernel_x509certificates_ext ( last_used );

CREATE TABLE kernel_event_request
(
    ks_id           UUID NOT NULL,
    type            TINYINT NOT NULL,
    status          TINYINT NOT NULL,
    ks_data         LONGVARCHAR(128000),
    ks_result       LONGVARCHAR(128000),
    createDate      TIMESTAMP NOT NULL,
    lastUpdate      TIMESTAMP NOT NULL,
    ownerIssuerDN   VARCHAR(255) NOT NULL,
    ownerCertSN     CHAR(32) NOT NULL,
    ownerId         UUID NOT NULL,
    recipientId     UUID NOT NULL,
    PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNL_EV_REQ_X509_ISS_CERT FOREIGN KEY(ownerIssuerDN, ownerCertSN) REFERENCES kernel_x509certificates (issuerDN, certSN) ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_EV_REQ_CREATEDATE ON kernel_event_request (createDate);
CREATE INDEX IX_KERNL_EV_REQ_LASTUPDATE ON kernel_event_request (lastUpdate);
CREATE INDEX IX_KERNL_EV_REQ_OWNERID ON kernel_event_request (ownerId);
CREATE INDEX IX_KERNL_EV_REQ_RECIPIENTID ON kernel_event_request (recipientId);

CREATE TABLE mT_role_reference_data (
    ks_id            INTEGER GENERATED ALWAYS AS IDENTITY (START WITH 1) PRIMARY KEY,
    ks_role          VARCHAR(128) NOT NULL,
    ks_active        BIT(1) DEFAULT 0 NOT NULL,
    systemRole       BIT(1) DEFAULT 0 NOT NULL,
    accessToAllUsers BIT(1) DEFAULT 0 NOT NULL,
    jpaVersion       BIGINT NOT NULL
);

-- insert kernel tenant default roles
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'SUPER_ADMIN', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'ADMIN', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'HELPDESK', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'REVIEWER', 1, 1, 1, 0 );

CREATE TABLE mT_role_perm_reference_data (
    role_id    INTEGER NOT NULL,
    permission VARCHAR(128) NOT NULL,

    PRIMARY KEY ( role_id, permission ),
    CONSTRAINT FK_MT_ROLE_REFERENCE_DATA_RID FOREIGN KEY ( role_id ) REFERENCES mT_role_reference_data ( ks_id ) ON DELETE CASCADE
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
INSERT INTO kernel_role ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid )
VALUES ( 'SUPER_ADMIN', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid )
VALUES ( 'ADMIN', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid )
VALUES ( 'HELPDESK', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid )
VALUES ( 'REVIEWER', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );

-- insert default role permission assignements
-- kernel authorizations
-- SUPER_ADMIN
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
-- REVIEWER
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_VIEW' FROM kernel_role WHERE ks_role = 'REVIEWER';


-- Move some logic to DB func. see MUL-1536 ---
CREATE FUNCTION is_portal_has_access (flags INTEGER) RETURNS BOOLEAN
   CONTAINS SQL
BEGIN ATOMIC
    DECLARE ACCESS_ALL INTEGER;
    DECLARE ACCESS_NO_APP INTEGER;
    DECLARE APP_PORTAL_ACCESS INTEGER;

    SET ACCESS_ALL         = 0;   -- 0x00;
    SET ACCESS_NO_APP      = 128; -- 0x80;
    SET APP_PORTAL_ACCESS  = 192; -- 0xC0; The mask
    IF ( (BITAND(flags, APP_PORTAL_ACCESS) = ACCESS_ALL) OR ( BITAND(flags , APP_PORTAL_ACCESS) = ACCESS_NO_APP) )THEN
        RETURN TRUE;
    END IF;

    RETURN FALSE;
END;