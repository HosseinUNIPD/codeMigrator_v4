# Rule 16: Entity Migration

## Detection Patterns
```bash
# Find entity classes with javax.persistence imports
grep -r "javax\.persistence" --include="*.java" | grep -E "@Entity|@Table|@Column|@Id|@Version"

# Find entity listener classes
grep -r "@PrePersist|@PostPersist|@PreUpdate|@PostUpdate|@PreRemove|@PostRemove" --include="*.java"

# Find Hibernate-specific annotations
grep -r "org\.hibernate\.annotations" --include="*.java" | grep -E "@Cache|@GenericGenerator|@Type"

# Find EntityManager usage with javax namespace
grep -r "javax\.persistence\.EntityManager" --include="*.java"
```

## Transformations

### 1. Jakarta Persistence Import Migration
**Pattern**: `javax.persistence.*` → `jakarta.persistence.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelTenantRoleReferenceData.java:3-7`
**AFTER**:
```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
```

### 2. Entity Class with Jakarta Annotations
**Pattern**: Update `@Entity`, `@Table`, `@Column`, `@Id`, `@Version` annotations to Jakarta namespace
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelTenantRoleReferenceData.java:12-14`
**AFTER**:
```java
@Entity
@Table(name="mT_role_reference_data")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelTenantRoleReferenceData {

    private int id;
    private String role;
    private long jpaVersion;

    @Id
    @Column(name="ks_id")
    public int getId() {
        return this.id;
    }

    @Version
    public long getJpaVersion() {
        return this.jpaVersion;
    }
}
```

### 3. Entity Listener Migration
**Pattern**: Update lifecycle callback annotations to Jakarta namespace
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/tenant/TenantEntityListener.java:5,19`
**AFTER**:
```java
import jakarta.persistence.PrePersist;

@UsedOutsideOfCDIContext
public class TenantEntityListener {

    @PrePersist
    public void addTenantIdBeforePersist(KernelTenantBaseInterface entity) {
        if (entity.getKsTid() == null) {
            TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
            UUID currentTenantID = tenantCtx.getKsTenantId();
            entity.setKsTid(currentTenantID);
        }
    }
}
```

### 4. Hibernate 6 ID Generator with IdGeneratorType
**Pattern**: Replace `@GenericGenerator` with `@IdGeneratorType` and `BeforeExecutionGenerator`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/entities/KernelUser.java:11-14,75-103`
**AFTER**:
```java
import org.hibernate.annotations.IdGeneratorType;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;

@Entity
@Table(name = "kernel_user")
public class KernelUser extends KernelTenantBase {

    @Id
    @GeneratedKsUidValue
    @Column(name = "ks_uid")
    public String getUid() {
        return this.ksUid;
    }

    @IdGeneratorType(KsUidGenerator.class)
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD})
    public @interface GeneratedKsUidValue {
    }

    public static class KsUidGenerator implements BeforeExecutionGenerator {
        Random random;

        public KsUidGenerator() {
            try {
                random = SecureRandom.getInstance("SHA1PRNG");
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public EnumSet<EventType> getEventTypes() {
            return EventTypeSets.INSERT_ONLY;
        }

        @Override
        public Object generate(SharedSessionContractImplementor session,
                             Object owner, Object currentValue, EventType eventType) {
            return generateRandomAlphaNumericString(64);
        }
    }
}
```

### 5. Hibernate Cache Annotations
**Pattern**: Update Hibernate cache annotations to work with Hibernate 6
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/entities/KernelUser.java:9-10,27`
**AFTER**:
```java
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "kernel_user")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE,
       region = "kernelUserEntity-cache")
public class KernelUser extends KernelTenantBase {
    // Entity fields and methods
}
```

### 6. EntityManager and Query API
**Pattern**: Update EntityManager usage with Jakarta imports and Hibernate 6 query hints
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/org/example/application/KernelUserLogic.java:6-14,36-37,59-62`
**AFTER**:
```java
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public static final String CACHEABLE = "org.hibernate.cacheable";
public static final String CACHE_REGION = "org.hibernate.cacheRegion";

public KernelUser getUser(@Nonnull String userLoginId) {
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<KernelUser> cQuery = cb.createQuery(KernelUser.class);
    Root<KernelUser> root = cQuery.from(KernelUser.class);
    cQuery.where(cb.equal(root.get(KernelUser_.userLoginId), userLoginId));

    return entityManager.createQuery(cQuery)
            .setHint(CACHEABLE, true)
            .setHint(CACHE_REGION, KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID)
            .getSingleResult();
}
```

## Documentation
- Hibernate 6.0 Migration Guide: https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html
- Jakarta Persistence Specification: https://jakarta.ee/specifications/persistence/3.0/
- Hibernate 6 Migration Tutorial: https://thorben-janssen.com/migrating-to-hibernate-6/
- IdGeneratorType JavaDoc: https://docs.jboss.org/hibernate/orm/6.0/javadocs/org/hibernate/annotations/IdGeneratorType.html

## Actions
1. Update all entity class imports from `javax.persistence.*` to `jakarta.persistence.*`
2. Update entity listener callback annotations to Jakarta namespace
3. Replace `@GenericGenerator` with `@IdGeneratorType` and implement `BeforeExecutionGenerator`
4. Update Hibernate cache annotations to use Hibernate 6 API
5. Update EntityManager and query API imports to Jakarta namespace
6. Verify query hints use correct Hibernate 6 constant names
7. Test entity persistence operations with new Hibernate 6 API
