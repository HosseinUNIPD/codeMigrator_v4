package com.kobil.ssms.kernel.presentation.jsf.tenant;

import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.hibernate.type.IntegerType;
import org.hibernate.type.StringType;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.util.List;

@ApplicationScoped
public class KernelTenantStatisticHelper {
	
	@Inject
	EntityManager entityManager;
	
	private String CERT_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.cert_count' utilizationType,  COUNT(*) amount FROM {h-schema}kernel_x509certificates c, {h-schema}kernel_tenants k WHERE  k.ks_id=c.ks_tid  and ks_profile != 'X509_SSL_CLIENT' and (tenantId = :tenantId or :tenantId = '*') GROUP BY tenantId";
	
	private String ISSUER_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.issuer_count' utilizationType, COUNT(*) amount FROM  {h-schema}svm_issuercertificate c, {h-schema}kernel_tenants k where  k.ks_id=c.ks_tid  and (tenantId = :tenantId or :tenantId = '*') GROUP BY tenantId";
	
	private String USER_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.user_count' utilizationType, COUNT(*) amount FROM  {h-schema}kernel_x509certificates c, {h-schema}kernel_tenants k WHERE  k.ks_id=c.ks_tid  and ks_profile =  'X509_SSL_CLIENT' and (tenantId = :tenantId or :tenantId = '*') GROUP BY tenantId";
	
	private String DEVICE_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.device_count' utilizationType, COUNT(*) amount FROM {h-schema}asm_device c, {h-schema}kernel_tenants k where  k.ks_id=c.ks_tid  and (tenantId = :tenantId or :tenantId = '*')  GROUP BY  tenantId";
		
	private String GROUP_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.group_count' utilizationType, COUNT(*) amount FROM {h-schema}kernel_group c, {h-schema}kernel_tenants k where  k.ks_id=c.ks_tid  and (tenantId = :tenantId or :tenantId = '*')  GROUP BY  tenantId";

	private String KERNEL_GROUP_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.kernel_group_count' utilizationType, COUNT(*) amount FROM {h-schema}kernel_group_property c, {h-schema}kernel_tenants k where  k.ks_id=c.ks_tid  and (tenantId = :tenantId or :tenantId = '*')  GROUP BY  tenantId";
	
	private String KERNEL_USER_COUNT
		= "SELECT case when :tenantId = '*' then 'ALL' else tenantId end tenantId, 'view.tenant.info.kernel_user_count' utilizationType, COUNT(*) amount FROM {h-schema}kernel_user_property c, {h-schema}kernel_tenants k where  k.ks_id=c.ks_tid  and (tenantId = :tenantId or :tenantId = '*')  GROUP BY  tenantId";

	private String TENANT_STATISTIC_SQL
		= "SELECT tenantId, utilizationType, sum(amount) amount FROM (  " + 
				CERT_COUNT + 
				"           UNION ALL    " + 
				ISSUER_COUNT + 
				"           UNION  ALL   " + 
				USER_COUNT + 
				"           UNION ALL   " + 
				DEVICE_COUNT + 
				"           UNION ALL   " + 
				GROUP_COUNT + 
				"           UNION ALL   " + 
				KERNEL_GROUP_COUNT + 
				"           UNION ALL   " + 
				KERNEL_USER_COUNT + 
				"           ) report GROUP BY tenantId , utilizationType  " + 
				"		   ORDER BY tenantId , utilizationType";
	
	List<KernelTenantUtilization> getTenantUtilization(String tenantId) {
		
		Query q = entityManager.createNativeQuery(TENANT_STATISTIC_SQL)
			.setParameter("tenantId", tenantId);
	     q.unwrap(SQLQuery.class)
         .addScalar("tenantId", StringType.INSTANCE)
         .addScalar("utilizationType", StringType.INSTANCE)
         .addScalar("amount", IntegerType.INSTANCE)
         .setResultTransformer(Transformers.aliasToBean(KernelTenantUtilization.class));
		return q.getResultList();
	}
	
}