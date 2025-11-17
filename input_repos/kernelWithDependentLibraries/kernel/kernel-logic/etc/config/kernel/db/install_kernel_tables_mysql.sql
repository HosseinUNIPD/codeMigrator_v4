-- 2011-08-10 6    ML removed foreign key constraint from x509certificates to roles
-- 2011-10-17 6    MH added version column to kernel_config
-- 2011-12-06 7    SK changed version column datatype in kernel_config from timestamp to BIGINT
-- 2012-11-02 8    MA added nodeSettings column to kernel_node
-- 2013-01-11 9    MA kernel_config: added nodeID column, added nodeID to PK
-- 2013-01-11 9    MA kernel_node: added nodeType to PK
-- 2013-03-26 10   TD kernel_node: added hasGossipRouter and ks_priority columns
-- 2013-05-24 11   SK added ks_uniqueKey to kernel_config and moved unqiue key constraint from (moduleID, ks_key, nodeID)
--                    to this field to prevent the use of a nullable field in a unique key constraint,
--                    adjusted nodeID in kernel_config, kernel_node to a size of 20
-- 2013-04-17 12 TD added kernel_group, kernel_usergroup tables
-- 2013-08-07 12 RT added kernel_text_resources table
-- 2013-11-21 13 RT added kernel_group_property and kernel_user_property tables
-- 2013-11-28 13 SK removed kernel_modulestate table
-- 2014-02-12 14 RT added kernel_role_permission
-- 2014-02-20 14 RT added new column ks_password to kernel_x509certificates
-- 2014-03-10 14 DM change kernel_role_permission to fulfill the new requirements
-- 2014-03-10 14 DM add new table kernel_role
-- 2014-03-10 14 DM add default roles statements to insert into kernel_role. It will replace $moduleID$Roles classes.
-- 2014-03-11 14 DM add default role-permissions ro replace AuthorizationRequirements class definitions
-- 2014-03-13 14 DM change kernelx508certificates property ks_role from string to int ks_roleid, rename index on ks_role
-- 2014-03-13 14 DM add foreign key to kernelx508certificates.ks_roleid referencing kernel_role.ks_id, on delete restrict (not for ORACLE!!)
-- 2014-03-31 14 DM add new SSMS_ROLE_VIEW/MANAGE permissions for SUPER_ADMIN only (currently)
-- 2014-04-15 14 DM add new SSMS_ACCESS_MANAGEMENT_VIEW permissions for SUPER_ADMIN only (currently) to display the menu Access Management (ex Operator and Roles)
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
-- 2016-07-29 17 EK a new table kernelx508certificates_extension added to keep additional information
-- 2016-07-29 17 TD added 'ipAddress' column in kernel_auditing table
-- 2016-08-12 17 MH added 'failedLogins' column to kernelx508certificates_ext
-- 2017-07-06 22 TD added permission SSMS_SERVER_SSL_CERT_CREATE to SUPER_ADMIN
-- 2019-04-15 150 LE added oneAppForAll and defaultTenant columns to kernel_tenant
-- 2020-03-31 150 DT add index on field ks_tid
-- 2020-04-20 150 FS changed kernel_tenants.status to int-based enum (MUL-786)
-- 2020-04-21 150 DT rename foreign key constraint to one rule for all DB
-- 2020-05-06 151 NG add DEFAULT constraint names
-- 2020-08-26 153 DT fixes indexes for MUL-1298
-- 2020-10-16 154 KS added kernel_event_request table and permissions 'SSMS_EVENT_REQUEST_VIEW', 'SSMS_EVENT_REQUEST_MANAGE'
-- 2020-12-02 154 OK change SSMS_USER_VIEW and SSMS_ADVANCED_SETTINGS_VIEW permissions as KERNEL_USER_VIEW and
--                   KERNEL_ADVANCED_SETTINGS_VIEW for MUL-1464
-- 2021-01-20 154 YL add function "is_portal_has_access" that used for getPropeties functionality  see MUL-1536
-- 2023-01-05 155 BT added permission SSMS_STORAGE_PERIOD_VIEW and SSMS_STORAGE_PERIOD_MANAGE to SUPER_ADMIN and ADMIN

-- ********************************************************
-- PLEASE REMEMBER FOLLOWING FOR CHANGES IN INSTALL SCRIPTS
-- when work is finished on this script
-- A) read SSMS Wiki - DB Versioning to make sure that you set db version correctly
-- B) copy this script to project ssms/ssms_install/modules/$this_module$/db
-- C) edit the coppied install script by replacing the ${db.version.DBTYPE} by the correct module db verion number
-- D) if the version number must be incremented then remember
--   D1) to change this in the project pom.xml of the module
--   D2) to change the version number in the project ssms/ssms_install/modules/$this_module$/manifest.xml
-- ********************************************************

-- versions of modules (and its database). IMPORTANT:
--  Each time the definition of a database is changed, the version of the respective group must be increased.
--  Moreover, the versions must be kept unique and comparable across all branches
DROP TABLE IF EXISTS kernel_tenants;
CREATE TABLE kernel_tenants (
    ks_id          BINARY(16) NOT NULL,
    tenantId       VARCHAR(64) CHARACTER SET UTF8 COLLATE UTF8_GENERAL_CI NOT NULL,
    fullName       VARCHAR(65) NOT NULL,
    contactEmail   VARCHAR(32)                  DEFAULT NULL,
    contactPhone   VARCHAR(32)                  DEFAULT NULL,
    createDate     DATETIME                     DEFAULT NULL,
    deactivateDate DATETIME                     DEFAULT NULL,
    shared         BOOLEAN NOT NULL             DEFAULT FALSE,
    status         TINYINT(1) UNSIGNED NOT NULL DEFAULT '0',
    defaultTenant  BOOLEAN NOT NULL             DEFAULT FALSE,
    master         BOOLEAN NOT NULL             DEFAULT FALSE,
    suspended      BOOLEAN NOT NULL             DEFAULT FALSE,
    CONSTRAINT PK_KERNEL_TENANTS PRIMARY KEY (ks_id)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_TENANTS_TID ON kernel_tenants (tenantId);
CREATE INDEX IX_KERNL_TENANTS_SHARED ON kernel_tenants (shared);
CREATE INDEX IX_KERNL_TENANTS_STATUS ON kernel_tenants (status);


INSERT INTO `kernel_tenants` ( ks_id, tenantId, fullName, createDate, shared, defaultTenant, master )
VALUES ( UNHEX(REPLACE(uuid(), '-', '')), 'MASTER', 'KOBIL Systems GmbH', now(), TRUE, TRUE, TRUE );

DROP TABLE IF EXISTS kernel_versions;
CREATE TABLE kernel_versions (
    ks_key     VARCHAR(20) NOT NULL,
    ks_version VARCHAR(20) NOT NULL,
    CONSTRAINT PK_KERNEL_VERSIONS PRIMARY KEY (ks_key)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

INSERT INTO `kernel_versions` ( ks_key, ks_version ) VALUES ( 'ssms_db', '${db.version.mysql}' );


DROP TABLE IF EXISTS kernel_user;
CREATE TABLE kernel_user (
    ks_uid      VARCHAR(64) BINARY NOT NULL,
    userLoginId VARCHAR(64) BINARY NOT NULL,
    jpaVersion  BIGINT NOT NULL,
    ks_tid      BINARY(16),
    CONSTRAINT PK_KERNEL_USER PRIMARY KEY (ks_uid),
    CONSTRAINT UNIQUE UK_KERNEL_USER_LOGIN_ID (ks_tid, userLoginId)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


DROP TABLE IF EXISTS kernel_role;
CREATE TABLE kernel_role (
    ks_id            INTEGER NOT NULL AUTO_INCREMENT,
    ks_role          VARCHAR(128) NOT NULL,
    ks_active        BIT(1) NOT NULL DEFAULT 0,
    systemRole       BIT(1) NOT NULL DEFAULT 0,
    accessToAllUsers BIT(1) NOT NULL DEFAULT 0,
    jpaVersion       BIGINT NOT NULL,
    ks_tid           BINARY(16),
    CONSTRAINT PK_KERNEL_ROLE_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT UX_KERNEL_ROLE_ROLE_TID UNIQUE (ks_tid, ks_role)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


DROP TABLE IF EXISTS kernel_user_role_mgt;
CREATE TABLE kernel_user_role_mgt (
    ks_id      INTEGER NOT NULL AUTO_INCREMENT,
    ks_uid     VARCHAR(64) BINARY NOT NULL,
    roleId     INTEGER NOT NULL,
    jpaVersion BIGINT NOT NULL,
    ks_tid     BINARY(16),
    CONSTRAINT PK_KERNEL_USER_ROLE_MGT_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_UID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_RLID FOREIGN KEY (roleId)
        REFERENCES kernel_role (ks_id)
        ON DELETE CASCADE,
    UNIQUE KEY UK_KERNEL_USER_ROLE_MGT (ks_uid, roleId)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNEL_USR_ROLE_MGT_TID ON kernel_user_role_mgt (ks_tid);
CREATE INDEX IX_KERNEL_USR_ROLE_MGT_RID ON kernel_user_role_mgt (roleId);


DROP TABLE IF EXISTS kernel_x509certificates;
CREATE TABLE kernel_x509certificates (
    issuerDN       VARCHAR(255) NOT NULL,
    certSN         CHAR(32) NOT NULL,
    subjectDN      VARCHAR(255) BINARY NOT NULL,
    notBefore      DATETIME NOT NULL,
    notAfter       DATETIME NOT NULL,
    ks_profile     VARCHAR(64) NOT NULL,
    state          ENUM ('PRODUCED', 'DELIVERED') NOT NULL,
    blocked        BOOLEAN NOT NULL DEFAULT FALSE,
    cert           MEDIUMBLOB NOT NULL,
    privateKey     MEDIUMBLOB,
    privateKeyType VARCHAR(64),
    ks_name        VARCHAR(64),
    email          VARCHAR(128) BINARY,
    ks_roleid      INTEGER,
    ks_password    VARBINARY(256),
    ks_tid         BINARY(16),
    CONSTRAINT PK_KERNEL_X509CERTIFICATES PRIMARY KEY (issuerDN, certSN),
    CONSTRAINT FK_KERNEL_X509CERTS_ROLEID FOREIGN KEY (ks_roleid)
        REFERENCES kernel_role (ks_id)
        ON DELETE RESTRICT
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_X509CRT_CERTSN_TID ON kernel_x509certificates (ks_tid, certsn);
CREATE INDEX IX_KERNL_X509CRT_NOTBFR_TID ON kernel_x509certificates (ks_tid, notBefore);
CREATE INDEX IX_KERNL_X509CRT_NOTAFTER_TID ON kernel_x509certificates (ks_tid, notAfter);
CREATE INDEX IX_KERNL_X509CRT_PROFILE_TID ON kernel_x509certificates (ks_tid, ks_profile);
CREATE INDEX IX_KERNL_X509CRT_STATE_TID ON kernel_x509certificates (ks_tid, state);
CREATE INDEX IX_KERNL_X509CRT_BLOCKED_TID ON kernel_x509certificates (ks_tid, blocked);
CREATE INDEX IX_KERNL_X509CRT_NAME_TID ON kernel_x509certificates (ks_tid, ks_name(10));
CREATE INDEX IX_KERNL_X509CRT_ROLEID_TID ON kernel_x509certificates (ks_tid, ks_roleid);


DROP TABLE IF EXISTS kernel_cvcertificates;
CREATE TABLE kernel_cvcertificates (
    car            CHAR(24) NOT NULL,
    chr            CHAR(24) NOT NULL,
    ks_profile     SMALLINT NOT NULL,
    cert           MEDIUMBLOB NOT NULL,
    privateKey     MEDIUMBLOB,
    privateKeyType VARCHAR(64),
    ced            DATETIME NOT NULL,
    blocked        BOOLEAN NOT NULL DEFAULT FALSE,
    ks_tid         BINARY(16),
    CONSTRAINT PK_KERNEL_CVCERTIFICATES PRIMARY KEY (chr)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_CVCRT_PROFILE_TID ON kernel_cvcertificates (ks_tid, ks_profile);
CREATE INDEX IX_KERNL_CVCRT_CED_TID ON kernel_cvcertificates (ks_tid, ced);
CREATE INDEX IX_KERNL_CVCRT_BLOCKED_TID ON kernel_cvcertificates (ks_tid, blocked);



DROP TABLE IF EXISTS kernel_activationdata;
CREATE TABLE kernel_activationdata (
    ks_id                 INTEGER UNSIGNED NOT NULL AUTO_INCREMENT,
    ks_uid                VARCHAR(64) BINARY NOT NULL,
    activationPWD         VARCHAR(64) NOT NULL,
    activationPWDNotAfter DATETIME NOT NULL,
    ks_tid                BINARY(16),
    CONSTRAINT PK_KERNEL_ACTIVATIONDATA PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_ACTIVATIONDATA_KSUID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_ACTDATA_UID_TID ON kernel_activationdata (ks_tid, ks_uid);


DROP TABLE IF EXISTS kernel_config;
CREATE TABLE kernel_config (
    ks_id        INTEGER UNSIGNED NOT NULL AUTO_INCREMENT,
    nodeID       VARCHAR(20),
    moduleID     VARCHAR(16) NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    ks_value     TEXT NOT NULL,
    ks_uniqueKey VARCHAR(64) NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       BINARY(16),
    CONSTRAINT PK_KERNEL_CONFIG PRIMARY KEY (ks_id),
    UNIQUE KEY UK_KRNL_CONFIG_NID_MID_KK_KUK (nodeID, moduleID, ks_key, ks_uniqueKey)
) ENGINE = INNODB
  DEFAULT CHARSET = UTF8;

CREATE INDEX IX_KERNEL_CONF_NID_MID_KK_TID ON kernel_config (ks_tid, nodeID, moduleID, ks_key);
CREATE INDEX IX_KERNEL_CONF_ID_TID ON kernel_config (ks_tid, ks_id);


DROP TABLE IF EXISTS kernel_node;
CREATE TABLE kernel_node (
    nodeID           VARCHAR(20) NOT NULL,
    nodeType         ENUM ('MGT', 'SVC') NOT NULL,
    externalHostName VARCHAR(100) NOT NULL,
    internalHostName VARCHAR(100) NOT NULL,
    nodeState        ENUM ('ENABLED', 'DISABLED', 'SHUTDOWN') NOT NULL,
    hasGossipRouter  BIT(1) NOT NULL DEFAULT 0,
    ks_priority      TINYINT NOT NULL,
    jpaVersion       BIGINT NOT NULL,
    CONSTRAINT PK_KERNEL_NODE PRIMARY KEY (nodeID, nodeType),
    UNIQUE KEY UK_KERNEL_NODE_NT_IHN (nodeType, internalHostName)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


DROP TABLE IF EXISTS kernel_group;
CREATE TABLE kernel_group (
    groupId    INTEGER UNSIGNED NOT NULL AUTO_INCREMENT,
    groupName  VARCHAR(64) NOT NULL,
    autoGroup  BIT(1) NOT NULL DEFAULT 0,
    jpaVersion BIGINT NOT NULL,
    ks_tid     BINARY(16),
    CONSTRAINT PK_KERNEL_GROUP PRIMARY KEY (groupId),
    UNIQUE KEY UK_KERNEL_GROUP_TID_GN (ks_tid, groupName)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


DROP TABLE IF EXISTS kernel_usergroup;
CREATE TABLE kernel_usergroup (
    ks_uid     VARCHAR(64) BINARY NOT NULL,
    groupId    INTEGER UNSIGNED NOT NULL,
    jpaVersion BIGINT NOT NULL,
    ks_tid     BINARY(16),
    CONSTRAINT PK_KERNEL_USERGROUP PRIMARY KEY (ks_uid, groupId),
    CONSTRAINT FK_KERNEL_USERGROUP_KSUID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USERGROUP_GRPID FOREIGN KEY (groupId)
        REFERENCES kernel_group (groupId)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_USRGRP_GRPID_TID ON kernel_usergroup (ks_tid, groupId);


DROP TABLE IF EXISTS kernel_text_resources;
CREATE TABLE kernel_text_resources (
    ks_id        INT(10) UNSIGNED NOT NULL AUTO_INCREMENT,
    moduleId     VARCHAR(16) NOT NULL,
    language     VARCHAR(3),
    country      VARCHAR(2),
    variant      VARCHAR(18),
    content      LONGBLOB NOT NULL,
    lastChange   DATETIME NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_uniqueKey VARCHAR(64) NOT NULL,
    ks_tid       BINARY(16),
    CONSTRAINT PK_KERNEL_TEXT_RESOURCES PRIMARY KEY (ks_id),
    UNIQUE KEY UK_KERNEL_TEXT_RESOURCES (ks_tid ASC, moduleId ASC, ks_uniqueKey ASC)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


DROP TABLE IF EXISTS kernel_group_property;
CREATE TABLE kernel_group_property (
    ks_id        INTEGER NOT NULL AUTO_INCREMENT,
    groupId      INTEGER UNSIGNED NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    strValue     LONGTEXT,
    binaryValue  LONGBLOB NOT NULL,
    ks_type      SMALLINT NOT NULL,
    ks_expiresOn DATETIME        DEFAULT NULL,
    ks_flags     INTEGER NOT NULL,
    syncFlag     BIT(1) NOT NULL DEFAULT 0,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       BINARY(16),
    CONSTRAINT PK_KERNEL_GROUP_PROPERTY_KS_ID PRIMARY KEY (ks_id),
    UNIQUE KEY UK_KERNEL_GROUP_PROPERTY (groupId, ks_key),
    CONSTRAINT FK_KERNEL_GROUP_PROPERTY_GRPID FOREIGN KEY (groupId)
        REFERENCES kernel_group (groupId)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNEL_GROUP_PROP_TID ON kernel_group_property (ks_tid);

DROP TABLE IF EXISTS kernel_user_property;
CREATE TABLE kernel_user_property (
    ks_id        INTEGER NOT NULL AUTO_INCREMENT,
    ks_uid       VARCHAR(64) BINARY NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    strValue     LONGTEXT,
    binaryValue  LONGBLOB NOT NULL,
    ks_type      SMALLINT NOT NULL,
    ks_expiresOn DATETIME        DEFAULT NULL,
    ks_flags     INTEGER NOT NULL,
    syncFlag     BIT(1) NOT NULL DEFAULT 0,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       BINARY(16),
    CONSTRAINT PK_KERNEL_USER_PROPERTY_KS_ID PRIMARY KEY (ks_id),
    UNIQUE KEY UK_KERNEL_USER_PROPERTY_KUD_KK (ks_uid, ks_key),
    CONSTRAINT FK_KERNEL_USER_PROPERTY_KS_UID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNEL_USER_PROP_TID ON kernel_user_property (ks_tid);

DROP TABLE IF EXISTS kernel_role_permission;
CREATE TABLE kernel_role_permission (
    role_id    INTEGER NOT NULL,
    permission VARCHAR(128) NOT NULL,
    CONSTRAINT PK_KERNEL_ROLE_PERMISSION PRIMARY KEY (role_id, permission),
    CONSTRAINT FK_KERNEL_ROLE_PERMISSION FOREIGN KEY (role_id)
        REFERENCES kernel_role (ks_id)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


DROP TABLE IF EXISTS kernel_auditing;
CREATE TABLE kernel_auditing (
    ks_id               INTEGER NOT NULL AUTO_INCREMENT,
    auditAction         SMALLINT NOT NULL,
    auditModuleId       VARCHAR(16) NOT NULL,
    auditTimeStamp      DATETIME NOT NULL,
    auditOperatorName   VARCHAR(255) NOT NULL,
    auditOperatorRoleId INTEGER,
    auditSubject        INTEGER NOT NULL,
    auditSubjectId      VARCHAR(255),
    auditDetails        TEXT,
    ipAddress           VARCHAR(45),
    ks_tid              BINARY(16),
    CONSTRAINT PK_KERNEL_AUDITING PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_AUDIT_OPROLEID FOREIGN KEY (auditOperatorRoleId)
        REFERENCES kernel_role (ks_id)
        ON DELETE SET NULL
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;


ALTER TABLE kernel_auditing
    ADD INDEX IX_KERNEL_AUDIT_MOD_TID (ks_tid, auditModuleId);
ALTER TABLE kernel_auditing
    ADD INDEX IX_KERNEL_AUDIT_ACT_TID (ks_tid, auditAction);
ALTER TABLE kernel_auditing
    ADD INDEX IX_KERNEL_AUDIT_SUB_TID (ks_tid, auditSubject);
ALTER TABLE kernel_auditing
    ADD INDEX IX_KERNEL_AUDIT_OPN_TID (ks_tid, auditOperatorName);
CREATE INDEX IX_KERNEL_AUDIT_TST_TID ON kernel_auditing (ks_tid, auditTimeStamp);
CREATE INDEX IX_KERNL_AUDIT_OPROLEID_TID ON kernel_auditing (ks_tid, auditOperatorRoleId);



DROP TABLE IF EXISTS kernel_monitoring;
CREATE TABLE kernel_monitoring (
    ks_id        INTEGER NOT NULL AUTO_INCREMENT,
    ks_timestamp DATETIME NOT NULL,
    ks_data      TEXT,
    ks_tid       BINARY(16),
    CONSTRAINT PK_KERNEL_MONITORING PRIMARY KEY (ks_id)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNEL_MONITORING_TS_TID ON kernel_monitoring (ks_tid, ks_timestamp);

DROP TABLE IF EXISTS kernel_x509certificates_ext;
CREATE TABLE kernel_x509certificates_ext (
    issuerDN     VARCHAR(255) NOT NULL,
    certSN       CHAR(32) NOT NULL,
    last_used    DATETIME          DEFAULT NULL,
    failedLogins SMALLINT NOT NULL DEFAULT 0,
    CONSTRAINT PK_KERNEL_X509CERT_EXT_IN_CN PRIMARY KEY (issuerDN, certSN),
    CONSTRAINT FK_KERNEL_X509CERT_ISSUER_CERT FOREIGN KEY (issuerDN, certSN)
        REFERENCES kernel_x509certificates (issuerDN, certSN)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_X509CERT_EXT_LASTUSED ON kernel_x509certificates_ext (last_used);

DROP TABLE IF EXISTS kernel_event_request;
CREATE TABLE kernel_event_request
(
    ks_id           BINARY(16) NOT NULL,
    type            TINYINT UNSIGNED NOT NULL,
    status          TINYINT UNSIGNED NOT NULL,
    ks_data         TEXT,
    ks_result       TEXT,
    createDate      DATETIME NOT NULL,
    lastUpdate      DATETIME NOT NULL,
    ownerIssuerDN   VARCHAR(255) NOT NULL,
    ownerCertSN     CHAR(32) NOT NULL,
    ownerId         BINARY(16) NOT NULL,
    recipientId     BINARY(16) NOT NULL,
    CONSTRAINT PK_KERNL_EV_REQ PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNL_EV_REQ_X509_ISS_CERT FOREIGN KEY (ownerIssuerDN, ownerCertSN)
        REFERENCES kernel_x509certificates (issuerDN, certSN)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

CREATE INDEX IX_KERNL_EV_REQ_CREATEDATE ON kernel_event_request (createDate);
CREATE INDEX IX_KERNL_EV_REQ_LASTUPDATE ON kernel_event_request (lastUpdate);
CREATE INDEX IX_KERNL_EV_REQ_OWNERID ON kernel_event_request (ownerId);
CREATE INDEX IX_KERNL_EV_REQ_RECIPIENTID ON kernel_event_request (recipientId);

CREATE TABLE mT_role_reference_data (
    ks_id            INTEGER NOT NULL AUTO_INCREMENT,
    ks_role          VARCHAR(128) NOT NULL,
    ks_active        BIT(1) NOT NULL DEFAULT 0,
    systemRole       BIT(1) NOT NULL DEFAULT 0,
    accessToAllUsers BIT(1) NOT NULL DEFAULT 0,
    jpaVersion       BIGINT NOT NULL,
    PRIMARY KEY (ks_id)
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

-- insert kernel tenant default roles
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'SUPER_ADMIN', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'ADMIN', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'HELPDESK', 1, 1, 1, 0 );
INSERT INTO mT_role_reference_data ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( 'REVIEWER', 1, 1, 1, 0 );

CREATE TABLE mT_role_perm_reference_data (
    role_id    INTEGER NOT NULL,
    permission VARCHAR(128) NOT NULL,
    CONSTRAINT PK_MT_ROLE_PERM_REFERENCE_DATA PRIMARY KEY (role_id, permission),
    CONSTRAINT FK_MT_ROLE_REFERENCE_DATA_RID FOREIGN KEY (role_id)
        REFERENCES mT_role_reference_data (ks_id)
        ON DELETE CASCADE
) ENGINE = INNODB
  CHARACTER SET UTF8
  COLLATE UTF8_GENERAL_CI;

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
INSERT INTO `kernel_role` ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( 'SUPER_ADMIN', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO `kernel_role` ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( 'ADMIN', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO `kernel_role` ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( 'HELPDESK', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO `kernel_role` ( ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( 'REVIEWER', 1, 1, 1, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );

-- insert default role permission assignements
-- kernel authorizations
-- SUPER_ADMIN
-- ************************************************************************************* **
--                             REMEMBER          REMEMBER
-- WHEN A NEW PERMISSION FOR SUPER_ADMIN WILL BE ADD HERE THAN REMEBER TO ADD IT IN THE  **
-- KERNEL LOGIC class KernelAuthorization FOR CU RECOVERY FUNCTION OF SUPER_ADMIN ROLE   **
-- ************************************************************************************* **
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_OPERATOR_CERT_DOWNLOAD' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_OPERATOR_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_OPERATOR_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_SERVER_SSL_CERT_CREATE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_LICENCE_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_LICENCE_UPLOAD' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_SYSTEMINFO' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_PORTAL_SERVICES_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_PORTAL_SERVICES_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_ADVANCED_SETTINGS_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ADVANCED_SETTINGS_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_GROUP_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_GROUP_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_AUTO_GROUPING' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'DB_TEXT_RESOURCE_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'DB_TEXT_RESOURCE_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ROLEPERMISSION_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ROLEPERMISSION_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_CA_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ROLE_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ROLE_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ACCESS_MANAGEMENT_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_USER_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_USER_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_AUDITING_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_MONITORING_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_TENANT_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_TENANT_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_EVENT_REQUEST_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_EVENT_REQUEST_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_STORAGE_PERIOD_VIEW' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_STORAGE_PERIOD_MANAGE' FROM `kernel_role` WHERE ks_role = 'SUPER_ADMIN';
-- ADMIN
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_PORTAL_SERVICES_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_PORTAL_SERVICES_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_SYSTEMINFO' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_LICENCE_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_ADVANCED_SETTINGS_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_ADVANCED_SETTINGS_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_GROUP_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_GROUP_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_AUTO_GROUPING' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'DB_TEXT_RESOURCE_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'DB_TEXT_RESOURCE_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_USER_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_USER_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'KERNEL_AUDITING_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_TENANT_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_TENANT_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_EVENT_REQUEST_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_EVENT_REQUEST_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_STORAGE_PERIOD_VIEW' FROM `kernel_role` WHERE ks_role = 'ADMIN';
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_STORAGE_PERIOD_MANAGE' FROM `kernel_role` WHERE ks_role = 'ADMIN';

-- HELPDESK
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_VIEW' FROM `kernel_role` WHERE ks_role = 'HELPDESK';
-- REVIEWER
INSERT INTO `kernel_role_permission` SELECT ks_id, 'SSMS_VIEW' FROM `kernel_role` WHERE ks_role = 'REVIEWER';


-- Move some logic to DB func. see MUL-1536 ---
DELIMITER $$
CREATE FUNCTION `is_portal_has_access` (flags INTEGER) RETURNS BOOLEAN
    READS SQL DATA
    DETERMINISTIC
BEGIN
    DECLARE ACCESS_ALL INTEGER DEFAULT 0; -- 0x00;
    DECLARE ACCESS_NO_APP INTEGER DEFAULT 128; -- 0x80;
    DECLARE APP_PORTAL_ACCESS INTEGER DEFAULT 192; -- 0xC0; The mask

    IF ( ((flags & APP_PORTAL_ACCESS) = ACCESS_ALL) OR ((flags & APP_PORTAL_ACCESS) = ACCESS_NO_APP)) THEN
        RETURN true;
    END IF;

    RETURN false;
END$$
DELIMITER ;
