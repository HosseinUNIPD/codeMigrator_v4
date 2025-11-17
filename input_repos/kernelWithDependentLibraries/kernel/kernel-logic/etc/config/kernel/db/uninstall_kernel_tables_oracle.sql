DECLARE inc_kernel_actdata_id_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_kernel_actdata_id_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_ACTIVATIONDATA_ID';

	IF inc_kernel_actdata_id_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_ACTIVATIONDATA_ID';
	END IF;

END;

DECLARE inc_kernel_config_id_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_kernel_config_id_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_CONFIG_ID';

	IF inc_kernel_config_id_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_CONFIG_ID';
	END IF;

END;

DECLARE inc_kernel_group_id_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_kernel_group_id_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_GROUP_ID';

	IF inc_kernel_group_id_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_GROUP_ID';
	END IF;

END;


DECLARE inc_text_resources_id_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_text_resources_id_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_TEXT_RESOURCES_ID';

	IF inc_text_resources_id_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_TEXT_RESOURCES_ID';
	END IF;

END;

DECLARE inc_group_property_id_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_group_property_id_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_GROUP_PROPERTY_ID';

	IF inc_group_property_id_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_GROUP_PROPERTY_ID';
	END IF;

END;

DECLARE inc_user_property_id_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_user_property_id_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_USER_PROPERTY_ID';

	IF inc_user_property_id_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_USER_PROPERTY_ID';
	END IF;

END;

DECLARE inc_role_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_role_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_ROLE_ID';

	IF inc_role_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_ROLE_ID';
	END IF;

END;

DECLARE inc_kernel_u_r_mgt_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_kernel_u_r_mgt_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_USER_ROLE_MGT_ID';

	IF inc_kernel_u_r_mgt_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_USER_ROLE_MGT_ID';
	END IF;

END;

DECLARE inc_roleperm_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_roleperm_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_ROLEPERM_ID';

	IF inc_roleperm_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_ROLEPERM_ID';
	END IF;

END;

DECLARE inc_auditing_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_auditing_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_AUDIT_ID';

	IF inc_auditing_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_AUDIT_ID';
	END IF;

END;

DECLARE inc_monitor_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_monitor_exists FROM user_sequences WHERE sequence_name = 'INC_KERNEL_MONITOR_ID';

	IF inc_monitor_exists = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_KERNEL_MONITOR_ID';
	END IF;

END;

DECLARE inc_mt_role_ref PLS_INTEGER;

BEGIN

	SELECT count(*) INTO inc_mt_role_ref FROM user_sequences WHERE sequence_name = 'INC_MT_ROLE_REFERENCE_DATA';

	IF inc_mt_role_ref = 1 THEN
  		EXECUTE immediate 'DROP SEQUENCE INC_MT_ROLE_REFERENCE_DATA';
	END IF;

END;

DECLARE kernel_tenants_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_tenants_exists FROM user_tables WHERE table_name = 'KERNEL_TENANTS';

	IF kernel_tenants_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_TENANTS';
	END IF;

END;


DECLARE kernel_versions_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_versions_exists FROM user_tables WHERE table_name = 'KERNEL_VERSIONS';

	IF kernel_versions_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_VERSIONS';
	END IF;

END;


DECLARE kernel_event_request_exists PLS_INTEGER;

BEGIN

    SELECT count(*) INTO kernel_event_request_exists FROM user_tables WHERE table_name = 'KERNEL_EVENT_REQUEST';

    IF kernel_event_request_exists = 1 THEN
            EXECUTE immediate 'DROP TABLE KERNEL_EVENT_REQUEST';
    END IF;

END;


DECLARE kernel_x509cert_ext_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_x509cert_ext_exists FROM user_tables WHERE table_name = 'KERNEL_X509CERTIFICATES_EXT';

	IF kernel_x509cert_ext_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_X509CERTIFICATES_EXT';
	END IF;

END;

DECLARE kernel_x509certificates_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_x509certificates_exists FROM user_tables WHERE table_name = 'KERNEL_X509CERTIFICATES';

	IF kernel_x509certificates_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_X509CERTIFICATES CASCADE CONSTRAINTS';
	END IF;

END;

DECLARE kernel_cvcertificates_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_cvcertificates_exists FROM user_tables WHERE table_name = 'KERNEL_CVCERTIFICATES';

	IF kernel_cvcertificates_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_CVCERTIFICATES';
	END IF;

END;

DECLARE kernel_activationdata_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_activationdata_exists FROM user_tables WHERE table_name = 'KERNEL_ACTIVATIONDATA';

	IF kernel_activationdata_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_ACTIVATIONDATA';
	END IF;

END;

DECLARE kernel_config_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_config_exists FROM user_tables WHERE table_name = 'KERNEL_CONFIG';

	IF kernel_config_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_CONFIG';
	END IF;

END;

DECLARE kernel_group_property_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_group_property_exists FROM user_tables WHERE table_name = 'KERNEL_GROUP_PROPERTY';

	IF kernel_group_property_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_GROUP_PROPERTY';
	END IF;

END;

DECLARE kernel_user_property_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_user_property_exists FROM user_tables WHERE table_name = 'KERNEL_USER_PROPERTY';

	IF kernel_user_property_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_USER_PROPERTY';
	END IF;

END;

DECLARE kernel_usergroup_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_usergroup_exists FROM user_tables WHERE table_name = 'KERNEL_USERGROUP';

	IF kernel_usergroup_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_USERGROUP';
	END IF;

END;

DECLARE kernel_user_role_mgt_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_user_role_mgt_exists FROM user_tables WHERE table_name = 'KERNEL_USER_ROLE_MGT';

	IF kernel_user_role_mgt_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_USER_ROLE_MGT';
	END IF;

END;

DECLARE kernel_text_resources_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_text_resources_exists FROM user_tables WHERE table_name = 'KERNEL_TEXT_RESOURCES';

	IF kernel_text_resources_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_TEXT_RESOURCES';
	END IF;

END;

DECLARE kernel_role_permission_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_role_permission_exists FROM user_tables WHERE table_name = 'KERNEL_ROLE_PERMISSION';

	IF kernel_role_permission_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_ROLE_PERMISSION';
	END IF;

END;

DECLARE kernel_auditing_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_auditing_exists FROM user_tables WHERE table_name = 'KERNEL_AUDITING';

	IF kernel_auditing_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_AUDITING';
	END IF;

END;

DECLARE kernel_role_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_role_exists FROM user_tables WHERE table_name = 'KERNEL_ROLE';

	IF kernel_role_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_ROLE';
	END IF;

END;

DECLARE kernel_monitoring_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_monitoring_exists FROM user_tables WHERE table_name = 'KERNEL_MONITORING';

	IF kernel_monitoring_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_MONITORING';
	END IF;

END;


DECLARE kernel_group_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_group_exists FROM user_tables WHERE table_name = 'KERNEL_GROUP';

	IF kernel_group_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_GROUP CASCADE CONSTRAINTS';
	END IF;

END;


DECLARE kernel_node_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_node_exists FROM user_tables WHERE table_name = 'KERNEL_NODE';

	IF kernel_node_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_NODE CASCADE CONSTRAINTS';
	END IF;

END;

DECLARE kernel_user_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_user_exists FROM user_tables WHERE table_name = 'KERNEL_USER';

	IF kernel_user_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_USER CASCADE CONSTRAINTS';
	END IF;

END;

DECLARE kernel_tenants_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO kernel_tenants_exists FROM user_tables WHERE table_name = 'KERNEL_TENANTS';

	IF kernel_tenants_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE KERNEL_TENANTS CASCADE CONSTRAINTS';
	END IF;

END;

DECLARE mt_role_perm_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO mt_role_perm_exists FROM user_tables WHERE table_name = 'MT_ROLE_PERM_REFERENCE_DATA';

	IF mt_role_perm_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE MT_ROLE_PERM_REFERENCE_DATA CASCADE CONSTRAINTS';
	END IF;

END;

DECLARE mt_role_ref_exists PLS_INTEGER;

BEGIN

	SELECT count(*) INTO mt_role_ref_exists FROM user_tables WHERE table_name = 'MT_ROLE_REFERENCE_DATA';

	IF mt_role_ref_exists = 1 THEN
  		EXECUTE immediate 'DROP TABLE MT_ROLE_REFERENCE_DATA CASCADE CONSTRAINTS';
	END IF;

END;

DECLARE 
    is_portal_has_access_exists PLS_INTEGER;
    func_owner VARCHAR2(256);
BEGIN

    SELECT count(*), OWNER INTO is_portal_has_access_exists, func_owner  
    FROM all_objects 
    WHERE object_type = 'FUNCTION' and UPPER(object_name) = 'IS_PORTAL_HAS_ACCESS'
    GROUP BY OWNER;

    IF is_portal_has_access_exists = 1 THEN 
        EXECUTE immediate 'DROP FUNCTION '||func_owner||'.is_portal_has_access';
    END IF;
EXCEPTION
    WHEN no_data_found THEN
        is_portal_has_access_exists := 0;
    WHEN OTHERS THEN
        dbms_output.put_line('ERROR ' || sqlerrm);

END;



DECLARE 
    cast_to_varchar2_exists PLS_INTEGER;
    func_owner VARCHAR2(256);
BEGIN

    SELECT count(*), OWNER INTO cast_to_varchar2_exists, func_owner  
    FROM all_objects 
    WHERE object_type = 'FUNCTION' and UPPER(object_name) = 'CAST_TO_VARCHAR2'
    GROUP BY OWNER;

    IF cast_to_varchar2_exists = 1 THEN 
        EXECUTE immediate 'DROP FUNCTION '||func_owner||'.CAST_TO_VARCHAR2';
    END IF;
EXCEPTION
    WHEN no_data_found THEN
        cast_to_varchar2_exists := 0;
    WHEN OTHERS THEN
        dbms_output.put_line('ERROR ' || sqlerrm);

END;