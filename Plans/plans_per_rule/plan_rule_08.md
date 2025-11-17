# Rule 8: JPA/Hibernate Update

## Detection Patterns
```bash
grep -rE "javax\.persistence|hibernate\.jpa\.HibernatePersistenceProvider|persistence_2_0\.xsd|GenerationType\.AUTO|@Type\(type=" --include="*.{java,xml}"
```

## Transformations

### 1. Package Namespace Migration (javax → jakarta)
**Pattern**: `javax.persistence.*` → `jakarta.persistence.*`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelActivationdata.java:6-17`
**AFTER**:
```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
```

### 2. Persistence Unit XML Schema Update
**Pattern**: `persistence_2_0.xsd` → `persistence_3_0.xsd`, version `2.0` → `3.0`
**Source**: `https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html`
**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
             https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd"
             version="3.0">
    <persistence-unit name="ssms_kernel" transaction-type="RESOURCE_LOCAL">
        <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>
        <properties>
            <property name="jakarta.persistence.jdbc.driver" value="org.postgresql.Driver"/>
            <property name="hibernate.show_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

### 3. StaticMetamodel Annotations
**Pattern**: Ensure `@StaticMetamodel` uses `jakarta.persistence.metamodel`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelUser_.java:3-5`
**AFTER**:
```java
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-24T14:41:19.198+0200")
@StaticMetamodel(KernelUser.class)
public class KernelUser_ extends KernelUserBase_ {
    public static volatile ListAttribute<KernelUser, KernelUserRoleMgt> userRoles;
    public static volatile ListAttribute<KernelUser, KernelUserGroup> kernelUserGroups;
}
```

### 4. ID Generation Strategy with Sequences
**Pattern**: Update `@GeneratedValue` with explicit `@SequenceGenerator`
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelActivationdata.java:47-50`
**AFTER**:
```java
@Id
@Column(name="ks_id")
@GeneratedValue(strategy=GenerationType.AUTO, generator = "kernelActivationDataG1")
@SequenceGenerator(name = "kernelActivationDataG1", sequenceName = "inc_kernel_activationdata_id")
public int getId() {
    return this.id;
}
```

**Note**: Hibernate 6 uses allocation size of 50 by default for sequences. Add `allocationSize=1` if needed:
```java
@SequenceGenerator(name = "kernelActivationDataG1",
                   sequenceName = "inc_kernel_activationdata_id",
                   allocationSize = 1)
```

### 5. Deprecated @Type Annotation Replacement
**Pattern**: `@Type(type="...")` → `@Convert(converter=...)`
**Source**: `https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html`
**AFTER**:
```java
@Convert(converter=YesNoConverter.class)
boolean isActive;
```

**Converter Implementation**:
```java
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class YesNoConverter implements AttributeConverter<Boolean, String> {
    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        return Boolean.TRUE.equals(attribute) ? "Y" : "N";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return "Y".equals(dbData);
    }
}
```

### 6. Hibernate Filter Annotations
**Pattern**: `@Filter` remains in `org.hibernate.annotations` but verify compatibility
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelGroup.java:16,25-26`
**AFTER**:
```java
import org.hibernate.annotations.Filter;

@Entity
@Table(name="kernel_group")
@Filter(name = "tenantFilter", condition = "ks_tid = :ks_tid")
@Filter(name = "tenantFilterPostgreSQL", condition = "ks_tid = :ks_tid")
public class KernelGroup extends KernelTenantBase implements Serializable {
    // Entity implementation
}
```

### 7. Named Native Queries with Callable Functions
**Pattern**: `@NamedNativeQuery(callable=true)` → `@NamedStoredProcedureQuery`
**Source**: `https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html`
**AFTER**:
```java
@NamedStoredProcedureQuery(
    name = "personAndPhones",
    procedureName = "fn_person_and_phones",
    resultSetMappings = "personWithPhonesResultMapping",
    hints = @QueryHint(name = "org.hibernate.callableFunction", value = "true"),
    parameters = @StoredProcedureParameter(type = Long.class)
)
```

## Documentation
- Hibernate 6.0 Migration Guide: https://docs.hibernate.org/orm/6.0/migration-guide/migration-guide.html
- Quarkus Hibernate ORM Guide: https://quarkus.io/guides/hibernate-orm
- Quarkus Migration Guide 3.0: https://github.com/quarkusio/quarkus/wiki/Migration-Guide-3.0:-Hibernate-ORM-5-to-6-migration
- Jakarta Persistence 3.0 Spec: https://jakarta.ee/specifications/persistence/3.0/

## Actions
1. Replace all `javax.persistence.*` imports with `jakarta.persistence.*` in entity classes
2. Update `persistence.xml` schema namespace to Jakarta EE and version to 3.0
3. Update `javax.persistence.*` property names to `jakarta.persistence.*` in configuration files
4. Review and update `@SequenceGenerator` allocation sizes (default changed from 1 to 50 in Hibernate 6)
5. Replace deprecated `@Type` annotations with `@Convert` and implement AttributeConverter classes
6. Verify `@StaticMetamodel` classes use `jakarta.persistence.metamodel` imports
7. Update any `@NamedNativeQuery` with `callable=true` to `@NamedStoredProcedureQuery`
8. Test with Quarkus-bundled Hibernate version (6.2+) for compatibility
9. Consider setting `quarkus.hibernate-orm.database.orm-compatibility.version = 5.6` if migration issues arise
