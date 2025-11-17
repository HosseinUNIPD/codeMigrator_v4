# Rule 17: Cache Management Modernization

## Detection Patterns

```bash
# Find entities with manual cache eviction callbacks
grep -r "@PostPersist\|@PostUpdate\|@PostRemove" --include="*.java" kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/

# Find JGroups communication logic for cache eviction
grep -r "KernelCommunicationInterface\|triggerEvict2ndCache" --include="*.java"

# Find persistence.xml configuration files
find . -name "persistence.xml" -type f

# Find entities with @Cache annotations
grep -r "@Cache" --include="*.java" kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/
```

## Transformations

### 1. Remove Manual Cache Eviction Callbacks

**Pattern**: Delete `@PostPersist`, `@PostUpdate`, `@PostRemove` methods that manually evict cluster caches
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/KernelUser.java:40-54`

**AFTER**:
```java
@Entity
@Table(name="kernel_user")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String QUERY_REGION_GET_KERNEL_USER_BY_LOGINID = "query.KernelUser.GetUserByLoginId";

	private List<KernelUserRoleMgt> userRoles;
	private List<KernelUserGroup> kernelUserGroups;

	// REMOVED: @PostUpdate, @PostRemove, @PostPersist callback methods
	// REMOVED: update2ndLayerCache() method
	// REMOVED: KernelCommunicationInterface and triggerEvict2ndCache calls

	public KernelUser() {
		super();
	}

	@OneToMany
	@JoinColumn(name = "ks_uid", referencedColumnName = "ks_uid")
	public List<KernelUserRoleMgt> getUserRoles() {
		return userRoles;
	}
	// ... rest of entity methods
}
```

**Files to Update**:
- KernelUser.java
- KernelConfig.java
- KernelRole.java
- KernelTenant.java
- KernelTextResource.java
- KernelUserProperty.java
- KernelGroupProperty.java
- KernelX509Certificate.java
- KernelX509CertificateExtension.java
- KernelAuditing.java

### 2. Remove Cache Eviction Imports

**Pattern**: Delete JGroups and manual cache eviction imports from entity classes
**Source**: `/Users/hossein/Desktop/codeMigrator_v3/input_repos/kernelWithDependentLibraries/kernel/kernel-logic/src/com/kobil/ssms/kernel/entity/KernelUser.java:9-21`

**AFTER**:
```java
package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

// REMOVED: import javax.persistence.PostPersist;
// REMOVED: import javax.persistence.PostRemove;
// REMOVED: import javax.persistence.PostUpdate;
// REMOVED: import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
// REMOVED: import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
// REMOVED: import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
// REMOVED: import com.kobil.ssms.kernel.logic.util.CDIUtils;

@Entity
@Table(name="kernel_user")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {
	// ... entity implementation
}
```

### 3. Update Cache Concurrency Strategy

**Pattern**: Change `CacheConcurrencyStrategy.NONSTRICT_READ_WRITE` → `CacheConcurrencyStrategy.READ_WRITE`
**Source**: `https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate`

**AFTER**:
```java
@Entity
@Table(name="kernel_user")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class KernelUser extends KernelUserBase implements Serializable {
	// READ_WRITE provides better consistency for distributed cache
	// Hazelcast will automatically synchronize cache across cluster nodes
}
```

### 4. Configure Hazelcast as 2nd-Level Cache Provider

**Pattern**: Add Hibernate cache properties to `persistence.xml`
**Source**: `https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate`

**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="http://java.sun.com/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="http://java.sun.com/xml/ns/persistence
             http://java.sun.com/xml/ns/persistence/persistence_2_0.xsd"
             version="2.0">
	<persistence-unit name="ssms_kernel" transaction-type="RESOURCE_LOCAL">
		<provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>
		<shared-cache-mode>ENABLE_SELECTIVE</shared-cache-mode>

		<!-- Entity classes -->
		<class>com.kobil.ssms.kernel.entity.KernelUser</class>
		<class>com.kobil.ssms.kernel.entity.KernelConfig</class>
		<!-- ... other entity classes ... -->

		<properties>
			<!-- Hibernate cache configuration -->
			<property name="hibernate.cache.use_second_level_cache" value="true" />
			<property name="hibernate.cache.use_query_cache" value="true" />
			<property name="hibernate.cache.region.factory_class"
			          value="com.hazelcast.hibernate.HazelcastLocalCacheRegionFactory" />
			<property name="hibernate.cache.hazelcast.instance_name" value="ssms-hazelcast-instance" />

			<!-- Optional: Hazelcast configuration file location -->
			<property name="hibernate.cache.hazelcast.configuration_file_path"
			          value="hazelcast.xml" />

			<property name="hibernate.show_sql" value="true" />
		</properties>
	</persistence-unit>
</persistence>
```

### 5. Add Hazelcast Maven Dependencies

**Pattern**: Add Hazelcast Hibernate integration to `pom.xml`
**Source**: `https://github.com/hazelcast/hazelcast-hibernate`

**AFTER**:
```xml
<dependencies>
	<!-- Hazelcast Hibernate second-level cache integration -->
	<dependency>
		<groupId>com.hazelcast</groupId>
		<artifactId>hazelcast-hibernate53</artifactId>
		<version>2.2.1</version>
	</dependency>

	<!-- Hazelcast core (if not already included) -->
	<dependency>
		<groupId>com.hazelcast</groupId>
		<artifactId>hazelcast</artifactId>
		<version>5.3.0</version>
	</dependency>
</dependencies>
```

**Note**: Use `hazelcast-hibernate5` for Hibernate 5.0-5.2, or `hazelcast-hibernate53` for Hibernate 5.3+

### 6. Create Hazelcast Configuration File

**Pattern**: Create `hazelcast.xml` for distributed cache configuration
**Source**: `https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate`

**AFTER**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<hazelcast xmlns="http://www.hazelcast.com/schema/config"
           xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
           xsi:schemaLocation="http://www.hazelcast.com/schema/config
           http://www.hazelcast.com/schema/config/hazelcast-config-5.3.xsd">

	<instance-name>ssms-hazelcast-instance</instance-name>

	<network>
		<port auto-increment="true">5701</port>
		<join>
			<multicast enabled="true">
				<multicast-group>224.2.2.3</multicast-group>
				<multicast-port>54327</multicast-port>
			</multicast>
		</join>
	</network>

	<!-- Distributed map configuration for entity cache regions -->
	<map name="default">
		<backup-count>1</backup-count>
		<time-to-live-seconds>3600</time-to-live-seconds>
		<eviction eviction-policy="LRU" max-size-policy="PER_NODE" size="10000"/>
	</map>

	<!-- Query cache configuration -->
	<map name="query-cache-default">
		<backup-count>1</backup-count>
		<time-to-live-seconds>300</time-to-live-seconds>
	</map>
</hazelcast>
```

## Documentation

- Hazelcast Hibernate Integration: https://docs.hazelcast.com/hazelcast/5.5/spring/hibernate
- Hazelcast Hibernate GitHub: https://github.com/hazelcast/hazelcast-hibernate
- Hibernate Second-Level Cache: https://docs.jboss.org/hibernate/stable/core.old/reference/en/html/performance-sessioncache.html
- Spring Boot Tutorial: https://docs.hazelcast.com/tutorials/springboot-hibernate

## Actions

1. Remove all `@PostPersist`, `@PostUpdate`, `@PostRemove` callback methods from 10 entity classes
2. Remove JGroups communication imports and LogicLayerException handling from entity classes
3. Update `@Cache` annotations from `NONSTRICT_READ_WRITE` to `READ_WRITE` strategy
4. Add Hazelcast dependencies (`hazelcast-hibernate53`, `hazelcast`) to `pom.xml`
5. Update `persistence.xml` with Hazelcast region factory and cache properties
6. Create `hazelcast.xml` configuration file with cluster and distributed map settings
7. Remove or deprecate `KernelCommunicationInterface.triggerEvict2ndCache()` method (no longer needed)
8. Verify automatic cache synchronization across cluster nodes via Hazelcast distributed maps
