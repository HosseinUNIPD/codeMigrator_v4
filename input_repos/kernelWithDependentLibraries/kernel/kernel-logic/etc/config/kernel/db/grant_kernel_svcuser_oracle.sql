GRANT SELECT ON ${schema}.INC_KERNEL_CONFIG_ID TO ${svcuser};
GRANT SELECT ON ${schema}.INC_KERNEL_ACTIVATIONDATA_ID TO ${svcuser};
GRANT SELECT ON ${schema}.INC_KERNEL_GROUP_PROPERTY_ID TO ${svcuser};
GRANT SELECT ON ${schema}.INC_KERNEL_USER_PROPERTY_ID TO ${svcuser};
GRANT SELECT ON ${schema}.INC_KERNEL_AUDIT_ID TO ${svcuser};
GRANT EXECUTE ON ${schema}.is_portal_has_access TO ${svcuser};