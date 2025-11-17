DROP TABLE IF EXISTS kernel_versions;
DROP TABLE IF EXISTS kernel_event_request;
DROP TABLE IF EXISTS kernel_x509certificates_ext;
DROP TABLE IF EXISTS kernel_x509certificates;
DROP TABLE IF EXISTS kernel_cvcertificates;
DROP TABLE IF EXISTS kernel_activationdata;
DROP TABLE IF EXISTS kernel_config;
DROP TABLE IF EXISTS kernel_node;
DROP TABLE IF EXISTS kernel_group_property;
DROP TABLE IF EXISTS kernel_user_property;
DROP TABLE IF EXISTS kernel_usergroup;
DROP TABLE IF EXISTS kernel_user_role_mgt;
DROP TABLE IF EXISTS kernel_group;
DROP TABLE IF EXISTS kernel_user;
DROP TABLE IF EXISTS kernel_text_resources;
DROP TABLE IF EXISTS kernel_role_permission;
DROP TABLE IF EXISTS kernel_auditing;
DROP TABLE IF EXISTS kernel_role;
DROP TABLE IF EXISTS kernel_monitoring;
DROP TABLE IF EXISTS KERNEL_TENANTS;
DROP TABLE IF EXISTS MT_ROLE_PERM_REFERENCE_DATA;
DROP TABLE IF EXISTS MT_ROLE_REFERENCE_DATA;


DROP FUNCTION IF EXISTS "is_portal_has_access";

DROP SEQUENCE IF EXISTS inc_kernel_role_id;
DROP SEQUENCE IF EXISTS inc_kernel_user_role_mgt_id;
DROP SEQUENCE IF EXISTS inc_kernel_activationdata_id;
DROP SEQUENCE IF EXISTS inc_kernel_config_id;
DROP SEQUENCE IF EXISTS inc_kernel_group_id;
DROP SEQUENCE IF EXISTS inc_kernel_text_resources_id;
DROP SEQUENCE IF EXISTS inc_kernel_group_property_id;
DROP SEQUENCE IF EXISTS inc_kernel_user_property_id;
DROP SEQUENCE IF EXISTS inc_kernel_audit_id;
DROP SEQUENCE IF EXISTS inc_kernel_monitor_id;
DROP SEQUENCE IF EXISTS inc_mt_role_reference_data;
DROP SEQUENCE IF EXISTS inc_kernel_roleperm_id;










