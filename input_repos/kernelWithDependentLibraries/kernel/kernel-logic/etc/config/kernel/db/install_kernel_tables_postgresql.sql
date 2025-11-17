-- 2023-02-15 151 AD added permission SSMS_STORAGE_PERIOD_VIEW and SSMS_STORAGE_PERIOD_MANAGE to SUPER_ADMIN and ADMIN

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
    ks_id          UUID NOT NULL,
    tenantId       VARCHAR(64) NOT NULL,
    fullName       VARCHAR(65) NOT NULL,
    contactEmail   VARCHAR(32)                  DEFAULT NULL,
    contactPhone   VARCHAR(32)                  DEFAULT NULL,
    createDate     TIMESTAMP                    DEFAULT NULL,
    deactivateDate TIMESTAMP                    DEFAULT NULL,
    shared         BOOLEAN NOT NULL             DEFAULT FALSE,
    status         SMALLINT NOT NULL            DEFAULT '0',
    defaultTenant  BOOLEAN NOT NULL             DEFAULT FALSE,
    master         BOOLEAN NOT NULL             DEFAULT FALSE,
    suspended      BOOLEAN NOT NULL             DEFAULT FALSE,
    CONSTRAINT PK_KERNEL_TENANTS PRIMARY KEY (ks_id)
);

CREATE INDEX IX_KERNL_TENANTS_TID ON kernel_tenants (lower(tenantId));
CREATE INDEX IX_KERNL_TENANTS_SHARED ON kernel_tenants (shared);
CREATE INDEX IX_KERNL_TENANTS_STATUS ON kernel_tenants (status);


INSERT INTO kernel_tenants ( ks_id, tenantId, fullName, createDate, shared, defaultTenant, master )
VALUES ( gen_random_uuid(), 'MASTER', 'KOBIL Systems GmbH', now(), TRUE, TRUE, TRUE );

DROP TABLE IF EXISTS kernel_versions;
CREATE TABLE kernel_versions (
    ks_key     VARCHAR(20) NOT NULL,
    ks_version VARCHAR(20) NOT NULL,
    CONSTRAINT PK_KERNEL_VERSIONS PRIMARY KEY (ks_key)
);

INSERT INTO kernel_versions( ks_key, ks_version ) VALUES ( 'ssms_db', '${db.version.postgresql}' );


DROP TABLE IF EXISTS kernel_user cascade;
CREATE TABLE kernel_user (
    ks_uid      VARCHAR(64) NOT NULL,
    userLoginId VARCHAR(64) NOT NULL,
    jpaVersion  BIGINT NOT NULL,
    ks_tid      UUID,
    CONSTRAINT PK_KERNEL_USER PRIMARY KEY (ks_uid),
    CONSTRAINT UK_KERNEL_USER_LOGIN_ID UNIQUE(ks_tid, userLoginId)
);


DROP TABLE IF EXISTS kernel_role cascade;
CREATE TABLE kernel_role (
    ks_id            NUMERIC(10,0) NOT NULL,
    ks_role          VARCHAR(128) NOT NULL,
    ks_active        BOOLEAN NOT NULL DEFAULT FALSE,
    systemRole       BOOLEAN NOT NULL DEFAULT FALSE,
    accessToAllUsers BOOLEAN NOT NULL DEFAULT FALSE,
    jpaVersion       BIGINT NOT NULL,
    ks_tid           UUID,
    CONSTRAINT PK_KERNEL_ROLE_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT UX_KERNEL_ROLE_ROLE_TID UNIQUE (ks_tid, ks_role)
);

DROP SEQUENCE IF EXISTS inc_kernel_role_id;
CREATE SEQUENCE inc_kernel_role_id INCREMENT BY 1 START WITH 1;

DROP TABLE IF EXISTS kernel_user_role_mgt;
CREATE TABLE kernel_user_role_mgt (
    ks_id      NUMERIC(10,0) NOT NULL,
    ks_uid     VARCHAR(64) NOT NULL,
    roleId     INTEGER NOT NULL,
    jpaVersion BIGINT NOT NULL,
    ks_tid     UUID,
    CONSTRAINT PK_KERNEL_USER_ROLE_MGT_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_UID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USER_ROLE_MGT_RLID FOREIGN KEY (roleId)
        REFERENCES kernel_role (ks_id)
        ON DELETE CASCADE,
   CONSTRAINT UK_KERNEL_USER_ROLE_MGT UNIQUE (ks_uid, roleId)
);

CREATE INDEX IX_KERNEL_USR_ROLE_MGT_TID ON kernel_user_role_mgt (ks_tid);
CREATE INDEX IX_KERNEL_USR_ROLE_MGT_RID ON kernel_user_role_mgt (roleId);

DROP SEQUENCE IF EXISTS inc_kernel_user_role_mgt_id;
CREATE SEQUENCE inc_kernel_user_role_mgt_id INCREMENT BY 1 START WITH 1;


DROP TABLE IF EXISTS kernel_x509certificates cascade;
CREATE TABLE kernel_x509certificates (
    issuerDN       VARCHAR(255) NOT NULL,
    certSN         CHAR(32) NOT NULL,
    subjectDN      VARCHAR(255) NOT NULL,
    notBefore      TIMESTAMP NOT NULL,
    notAfter       TIMESTAMP NOT NULL,
    ks_profile     VARCHAR(64) NOT NULL,
    state          VARCHAR(9) NOT NULL CHECK(state in ('PRODUCED', 'DELIVERED')),
    blocked        BOOLEAN NOT NULL DEFAULT FALSE,
    cert           BYTEA NOT NULL,
    privateKey     BYTEA,
    privateKeyType VARCHAR(64),
    ks_name        VARCHAR(64),
    email          VARCHAR(128),
    ks_roleid      INTEGER,
    ks_password    BYTEA,
    ks_tid         UUID,
    CONSTRAINT PK_KERNEL_X509CERTIFICATES PRIMARY KEY (issuerDN, certSN),
    CONSTRAINT FK_KERNEL_X509CERTS_ROLEID FOREIGN KEY (ks_roleid)
        REFERENCES kernel_role (ks_id)
        ON DELETE RESTRICT
);

CREATE INDEX IX_KERNL_X509CRT_CERTSN_TID ON kernel_x509certificates (ks_tid, certSN);
CREATE INDEX IX_KERNL_X509CRT_NOTBFR_TID ON kernel_x509certificates (ks_tid, notBefore);
CREATE INDEX IX_KERNL_X509CRT_NOTAFTER_TID ON kernel_x509certificates (ks_tid, notAfter);
CREATE INDEX IX_KERNL_X509CRT_PROFILE_TID ON kernel_x509certificates (ks_tid, ks_profile);
CREATE INDEX IX_KERNL_X509CRT_STATE_TID ON kernel_x509certificates (ks_tid, state);
CREATE INDEX IX_KERNL_X509CRT_BLOCKED_TID ON kernel_x509certificates (ks_tid, blocked);
CREATE INDEX IX_KERNL_X509CRT_NAME_TID ON kernel_x509certificates (ks_tid, ks_name);
CREATE INDEX IX_KERNL_X509CRT_ROLEID_TID ON kernel_x509certificates (ks_tid, ks_roleid);


DROP TABLE IF EXISTS kernel_cvcertificates;
CREATE TABLE kernel_cvcertificates (
    car            CHAR(24) NOT NULL,
    chr            CHAR(24) NOT NULL,
    ks_profile     SMALLINT NOT NULL,
    cert           BYTEA NOT NULL,
    privateKey     BYTEA,
    privateKeyType VARCHAR(64),
    ced            TIMESTAMP NOT NULL,
    blocked        SMALLINT NOT NULL DEFAULT 0 check(blocked BETWEEN 0 AND 1),
    ks_tid         UUID,
    CONSTRAINT PK_KERNEL_CVCERTIFICATES PRIMARY KEY (chr)
);

CREATE INDEX IX_KERNL_CVCRT_PROFILE_TID ON kernel_cvcertificates (ks_tid, ks_profile);
CREATE INDEX IX_KERNL_CVCRT_CED_TID ON kernel_cvcertificates (ks_tid, ced);
CREATE INDEX IX_KERNL_CVCRT_BLOCKED_TID ON kernel_cvcertificates (ks_tid, blocked);



DROP TABLE IF EXISTS kernel_activationdata;
CREATE TABLE kernel_activationdata (
    ks_id                 NUMERIC(10,0) NOT NULL,
    ks_uid                VARCHAR(64) NOT NULL,
    activationPWD         VARCHAR(64) NOT NULL,
    activationPWDNotAfter TIMESTAMP NOT NULL,
    ks_tid                UUID,
    CONSTRAINT PK_KERNEL_ACTIVATIONDATA PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_ACTIVATIONDATA_KSUID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_ACTDATA_UID_TID ON kernel_activationdata (ks_tid, ks_uid);
DROP SEQUENCE IF EXISTS inc_kernel_activationdata_id;
CREATE SEQUENCE inc_kernel_activationdata_id INCREMENT BY 1 START WITH 1;


DROP TABLE IF EXISTS kernel_config;
CREATE TABLE kernel_config (
    ks_id        NUMERIC(10,0) NOT NULL,
    nodeID       VARCHAR(20),
    moduleID     VARCHAR(16) NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    ks_value     TEXT NOT NULL,
    ks_uniqueKey VARCHAR(64) NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       UUID,
    CONSTRAINT PK_KERNEL_CONFIG PRIMARY KEY (ks_id),
    CONSTRAINT UK_KRNL_CONFIG_NID_MID_KK_KUK UNIQUE (nodeID, moduleID, ks_key, ks_uniqueKey)
);

CREATE INDEX IX_KERNEL_CONF_NID_MID_KK_TID ON kernel_config (ks_tid, nodeID, moduleID, ks_key);
CREATE INDEX IX_KERNEL_CONF_ID_TID ON kernel_config (ks_tid, ks_id);
DROP SEQUENCE IF EXISTS inc_kernel_config_id;
CREATE SEQUENCE inc_kernel_config_id INCREMENT BY 1 START WITH 1;


DROP TABLE IF EXISTS kernel_node;
CREATE TABLE kernel_node (
    nodeID           VARCHAR(20) NOT NULL,
    nodeType         VARCHAR(3) NOT NULL CHECK(nodeType in ('MGT', 'SVC')),
    externalHostName VARCHAR(100) NOT NULL,
    internalHostName VARCHAR(100) NOT NULL,
    nodeState        VARCHAR(8) NOT NULL CHECK(nodeState in ('ENABLED', 'DISABLED', 'SHUTDOWN')),
    hasGossipRouter  BOOLEAN NOT NULL DEFAULT FALSE,
    ks_priority      SMALLINT NOT NULL,
    jpaVersion       BIGINT NOT NULL,
    CONSTRAINT PK_KERNEL_NODE PRIMARY KEY (nodeID, nodeType),
    CONSTRAINT UK_KERNEL_NODE_NT_IHN UNIQUE (nodeType, internalHostName)
);


DROP TABLE IF EXISTS kernel_group cascade;
CREATE TABLE kernel_group (
    groupId    NUMERIC(10,0) NOT NULL,
    groupName  VARCHAR(64) NOT NULL,
    autoGroup  BOOLEAN NOT NULL DEFAULT FALSE,
    jpaVersion BIGINT NOT NULL,
    ks_tid     UUID,
    CONSTRAINT PK_KERNEL_GROUP PRIMARY KEY (groupId),
    CONSTRAINT UK_KERNEL_GROUP_TID_GN UNIQUE  (ks_tid, groupName)
);

DROP SEQUENCE IF EXISTS inc_kernel_group_id;
CREATE SEQUENCE inc_kernel_group_id INCREMENT BY 1 START WITH 1;

DROP TABLE IF EXISTS kernel_usergroup;
CREATE TABLE kernel_usergroup (
    ks_uid     VARCHAR(64) NOT NULL,
    groupId    INTEGER NOT NULL CHECK (groupId > 0),
    jpaVersion BIGINT NOT NULL,
    ks_tid     UUID,
    CONSTRAINT PK_KERNEL_USERGROUP PRIMARY KEY (ks_uid, groupId),
    CONSTRAINT FK_KERNEL_USERGROUP_KSUID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE,
    CONSTRAINT FK_KERNEL_USERGROUP_GRPID FOREIGN KEY (groupId)
        REFERENCES kernel_group (groupId)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_USRGRP_GRPID_TID ON kernel_usergroup (ks_tid, groupId);


DROP TABLE IF EXISTS kernel_text_resources;
CREATE TABLE kernel_text_resources (
    ks_id        NUMERIC(10,0) NOT NULL,
    moduleId     VARCHAR(16) NOT NULL,
    language     VARCHAR(3),
    country      VARCHAR(2),
    variant      VARCHAR(18),
    content      BYTEA NOT NULL,
    lastChange   TIMESTAMP NOT NULL,
    jpaVersion   BIGINT NOT NULL,
    ks_uniqueKey VARCHAR(64) NOT NULL,
    ks_tid       UUID,
    CONSTRAINT PK_KERNEL_TEXT_RESOURCES PRIMARY KEY (ks_id),
    CONSTRAINT UK_KERNEL_TEXT_RESOURCES UNIQUE (ks_tid, moduleId, ks_uniqueKey)
);

DROP SEQUENCE IF EXISTS inc_kernel_text_resources_id;
CREATE SEQUENCE inc_kernel_text_resources_id INCREMENT BY 1 START WITH 1;

DROP TABLE IF EXISTS kernel_group_property;
CREATE TABLE kernel_group_property (
    ks_id        NUMERIC(10,0) NOT NULL,
    groupId      INTEGER NOT NULL CHECK (groupId > 0),
    ks_key       VARCHAR(32) NOT NULL,
    strValue     TEXT,
    binaryValue  BYTEA NOT NULL,
    ks_type      SMALLINT NOT NULL,
    ks_expiresOn TIMESTAMP        DEFAULT NULL,
    ks_flags     INTEGER NOT NULL,
    syncFlag     BOOLEAN NOT NULL DEFAULT FALSE,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       UUID,
    CONSTRAINT PK_KERNEL_GROUP_PROPERTY_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT  UK_KERNEL_GROUP_PROPERTY UNIQUE  (groupId, ks_key),
    CONSTRAINT FK_KERNEL_GROUP_PROPERTY_GRPID FOREIGN KEY (groupId)
        REFERENCES kernel_group (groupId)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNEL_GROUP_PROP_TID ON kernel_group_property (ks_tid);

DROP SEQUENCE IF EXISTS inc_kernel_group_property_id;
CREATE SEQUENCE inc_kernel_group_property_id INCREMENT BY 1 START WITH 1;

DROP TABLE IF EXISTS kernel_user_property;
CREATE TABLE kernel_user_property (
    ks_id        NUMERIC(10,0) NOT NULL,
    ks_uid       VARCHAR(64) NOT NULL,
    ks_key       VARCHAR(32) NOT NULL,
    strValue     TEXT,
    binaryValue  BYTEA NOT NULL,
    ks_type      SMALLINT NOT NULL,
    ks_expiresOn TIMESTAMP        DEFAULT NULL,
    ks_flags     INTEGER NOT NULL,
    syncFlag     BOOLEAN NOT NULL DEFAULT FALSE,
    jpaVersion   BIGINT NOT NULL,
    ks_tid       UUID,
    CONSTRAINT PK_KERNEL_USER_PROPERTY_KS_ID PRIMARY KEY (ks_id),
    CONSTRAINT  UK_KERNEL_USER_PROPERTY_KUD_KK UNIQUE  (ks_uid, ks_key),
    CONSTRAINT FK_KERNEL_USER_PROPERTY_KS_UID FOREIGN KEY (ks_uid)
        REFERENCES kernel_user (ks_uid)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNEL_USER_PROP_TID ON kernel_user_property (ks_tid);

DROP SEQUENCE IF EXISTS inc_kernel_user_property_id;
CREATE SEQUENCE inc_kernel_user_property_id INCREMENT BY 1 START WITH 1;

DROP TABLE IF EXISTS kernel_role_permission;
CREATE TABLE kernel_role_permission (
    role_id    INTEGER NOT NULL,
    permission VARCHAR(128) NOT NULL,
    CONSTRAINT PK_KERNEL_ROLE_PERMISSION PRIMARY KEY (role_id, permission),
    CONSTRAINT FK_KERNEL_ROLE_PERMISSION FOREIGN KEY (role_id)
        REFERENCES kernel_role (ks_id)
        ON DELETE CASCADE
);
DROP SEQUENCE IF EXISTS inc_kernel_roleperm_id;
CREATE SEQUENCE inc_kernel_roleperm_id INCREMENT BY 1 START WITH 1;


DROP TABLE IF EXISTS kernel_auditing;
CREATE TABLE kernel_auditing (
    ks_id               NUMERIC(20,0) NOT NULL,
    auditAction         SMALLINT NOT NULL,
    auditModuleId       VARCHAR(16) NOT NULL,
    auditTimeStamp      TIMESTAMP NOT NULL,
    auditOperatorName   VARCHAR(255) NOT NULL,
    auditOperatorRoleId INTEGER,
    auditSubject        INTEGER NOT NULL,
    auditSubjectId      VARCHAR(255),
    auditDetails        TEXT,
    ipAddress           VARCHAR(45),
    ks_tid              UUID,
    CONSTRAINT PK_KERNEL_AUDITING PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNEL_AUDIT_OPROLEID FOREIGN KEY (auditOperatorRoleId)
        REFERENCES kernel_role (ks_id)
        ON DELETE SET NULL
);


DROP SEQUENCE IF EXISTS inc_kernel_audit_id;
CREATE SEQUENCE inc_kernel_audit_id INCREMENT BY 1 START WITH 1 MAXVALUE 9223372036854775807;


CREATE INDEX IX_KERNEL_AUDIT_MOD_TID ON kernel_auditing (ks_tid, auditModuleId);
CREATE INDEX IX_KERNEL_AUDIT_ACT_TID ON kernel_auditing (ks_tid, auditAction);
CREATE INDEX IX_KERNEL_AUDIT_SUB_TID ON kernel_auditing (ks_tid, auditSubject);
CREATE INDEX IX_KERNEL_AUDIT_OPN_TID ON kernel_auditing (ks_tid, auditOperatorName);
CREATE INDEX IX_KERNEL_AUDIT_TST_TID ON kernel_auditing (ks_tid, auditTimeStamp);
CREATE INDEX IX_KERNL_AUDIT_OPROLEID_TID ON kernel_auditing (ks_tid, auditOperatorRoleId);



DROP TABLE IF EXISTS kernel_monitoring;
CREATE TABLE kernel_monitoring (
    ks_id        NUMERIC(20,0) NOT NULL,
    ks_timestamp TIMESTAMP NOT NULL,
    ks_data      TEXT,
    ks_tid       UUID,
    CONSTRAINT PK_KERNEL_MONITORING PRIMARY KEY (ks_id)
);

CREATE INDEX IX_KERNEL_MONITORING_TS_TID ON kernel_monitoring (ks_tid, ks_timestamp);

DROP SEQUENCE IF EXISTS inc_kernel_monitor_id;
CREATE SEQUENCE inc_kernel_monitor_id INCREMENT BY 1 START WITH 1;

DROP TABLE IF EXISTS kernel_x509certificates_ext;
CREATE TABLE kernel_x509certificates_ext (
    issuerDN     VARCHAR(255) NOT NULL,
    certSN       CHAR(32) NOT NULL,
    last_used    TIMESTAMP          DEFAULT NULL,
    failedLogins SMALLINT NOT NULL DEFAULT 0,
    CONSTRAINT PK_KERNEL_X509CERT_EXT_IN_CN PRIMARY KEY (issuerDN, certSN),
    CONSTRAINT FK_KERNEL_X509CERT_ISSUER_CERT FOREIGN KEY (issuerDN, certSN)
        REFERENCES kernel_x509certificates (issuerDN, certSN)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_X509CERT_EXT_LASTUSED ON kernel_x509certificates_ext (last_used);

DROP TABLE IF EXISTS kernel_event_request;
CREATE TABLE kernel_event_request
(
    ks_id           UUID NOT NULL,
    type            SMALLINT check (type >=0) NOT NULL,
    status          SMALLINT check (status >=0) NOT NULL,
    ks_data         TEXT,
    ks_result       TEXT,
    createDate      TIMESTAMP NOT NULL,
    lastUpdate      TIMESTAMP NOT NULL,
    ownerIssuerDN   VARCHAR(255) NOT NULL,
    ownerCertSN     CHAR(32) NOT NULL,
    ownerId         UUID NOT NULL,
    recipientId     UUID NOT NULL,
    CONSTRAINT PK_KERNL_EV_REQ PRIMARY KEY (ks_id),
    CONSTRAINT FK_KERNL_EV_REQ_X509_ISS_CERT FOREIGN KEY (ownerIssuerDN, ownerCertSN)
        REFERENCES kernel_x509certificates (issuerDN, certSN)
        ON DELETE CASCADE
);

CREATE INDEX IX_KERNL_EV_REQ_CREATEDATE ON kernel_event_request (createDate);
CREATE INDEX IX_KERNL_EV_REQ_LASTUPDATE ON kernel_event_request (lastUpdate);
CREATE INDEX IX_KERNL_EV_REQ_OWNERID ON kernel_event_request (ownerId);
CREATE INDEX IX_KERNL_EV_REQ_RECIPIENTID ON kernel_event_request (recipientId);

DROP TABLE IF EXISTS mT_role_reference_data cascade;
CREATE TABLE mT_role_reference_data (
    ks_id            NUMERIC(20,0) NOT NULL,
    ks_role          VARCHAR(128) NOT NULL,
    ks_active        BOOLEAN NOT NULL DEFAULT FALSE,
    systemRole       BOOLEAN NOT NULL DEFAULT FALSE,
    accessToAllUsers BOOLEAN NOT NULL DEFAULT FALSE,
    jpaVersion       BIGINT NOT NULL,
    PRIMARY KEY (ks_id)
);

DROP SEQUENCE IF EXISTS inc_mt_role_reference_data;
CREATE SEQUENCE inc_mt_role_reference_data INCREMENT BY 1 START WITH 1;

-- insert kernel tenant default roles
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( nextval('inc_mt_role_reference_data'), 'SUPER_ADMIN', true, true, true, 0 );
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( nextval('inc_mt_role_reference_data'), 'ADMIN', true, true, true, 0 );
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( nextval('inc_mt_role_reference_data'), 'HELPDESK', true, true, true, 0 );
INSERT INTO mT_role_reference_data ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion ) VALUES ( nextval('inc_mt_role_reference_data'), 'REVIEWER', true, true, true, 0 );

DROP TABLE IF EXISTS mT_role_perm_reference_data cascade;
CREATE TABLE mT_role_perm_reference_data (
    role_id    INTEGER NOT NULL,
    permission VARCHAR(128) NOT NULL,
    CONSTRAINT PK_MT_ROLE_PERM_REFERENCE_DATA PRIMARY KEY (role_id, permission),
    CONSTRAINT FK_MT_ROLE_REFERENCE_DATA_RID FOREIGN KEY (role_id)
        REFERENCES mT_role_reference_data (ks_id)
        ON DELETE CASCADE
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
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( nextval('inc_kernel_role_id'), 'SUPER_ADMIN', true, true, true, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( nextval('inc_kernel_role_id'), 'ADMIN', true, true, true, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( nextval('inc_kernel_role_id'), 'HELPDESK', true, true, true, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );
INSERT INTO kernel_role ( ks_id, ks_role, ks_active, systemRole, accessToAllUsers, jpaVersion, ks_tid ) VALUES ( nextval('inc_kernel_role_id'), 'REVIEWER', true, true, true, 0, ( SELECT ks_id FROM kernel_tenants WHERE tenantId = 'MASTER' ) );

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
-- REVIEWER
INSERT INTO kernel_role_permission SELECT ks_id, 'SSMS_VIEW' FROM kernel_role WHERE ks_role = 'REVIEWER';


-- Move some logic to DB func. see MUL-1536 ---

DELIMITER !!
CREATE OR REPLACE FUNCTION is_portal_has_access (flags INTEGER)
 RETURNS BOOLEAN
 language plpgsql
 as $$
DECLARE
   ACCESS_ALL INTEGER DEFAULT 0;
   ACCESS_NO_APP INTEGER DEFAULT 128;
   APP_PORTAL_ACCESS INTEGER DEFAULT 192;
BEGIN
	IF ( ((flags & APP_PORTAL_ACCESS) = ACCESS_ALL) OR ((flags & APP_PORTAL_ACCESS) = ACCESS_NO_APP)) THEN
		RETURN true;
	END IF;

	RETURN false;
END;$$;
UNUSED END!!
DELIMITER ;




