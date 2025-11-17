# Rule 30: Platform Selection for Clustering

## Detection Patterns
```bash
# Detect JGroups clustering dependencies
grep -r "jgroups\|GossipRouter\|Communicator" --include="*.{java,xml}"

# Detect external clustering libraries
grep -r "hazelcast\|coherence" --include="pom.xml"

# Detect custom cluster management code
grep -r "ClusterMembership\|NodeManager\|cluster.*management" --include="*.java"

# Detect cache implementations without platform integration
grep -r "EvictLinkedHashMap\|custom.*cache" --include="*.java"
```

## Transformations

### 1. Maven Dependencies - Add Quarkus Infinispan
**Pattern**: Replace external clustering libraries with Quarkus native clustering
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:36` + `https://docs.quarkiverse.io/quarkus-infinispan-embedded/dev/`

**AFTER**:
```xml
<properties>
    <quarkus.platform.version>3.28.3</quarkus.platform.version>
    <quarkus-infinispan.version>1.2.1</quarkus-infinispan.version>
</properties>

<dependencies>
    <!-- Quarkus native distributed caching -->
    <dependency>
        <groupId>io.quarkiverse.infinispan</groupId>
        <artifactId>quarkus-infinispan-embedded</artifactId>
        <version>${quarkus-infinispan.version}</version>
    </dependency>

    <!-- High availability support -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-smallrye-health</artifactId>
    </dependency>
</dependencies>
```

### 2. Application Configuration - Enable Clustering
**Pattern**: Configure platform-native clustering and distributed caching
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/application.yml` + Web search results

**AFTER**:
```yaml
# application.yml
quarkus:
  # Native clustering configuration
  infinispan-embedded:
    clustered: true
    cluster-name: ssms-cluster

  # High availability features
  smallrye-health:
    root-path: /health
    liveness-path: /health/live
    readiness-path: /health/ready

  datasource:
    db-kind: h2
    username: sa
    password: ""
    jdbc:
      url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
      min-size: 2
      max-size: 10

  hibernate-orm:
    schema-management:
      strategy: drop-and-create
    packages: org.example.entities
```

### 3. Distributed Cache Implementation
**Pattern**: Replace custom cache with Quarkus Infinispan distributed cache
**Source**: `https://docs.quarkiverse.io/quarkus-infinispan-embedded/dev/` + Web search results

**AFTER**:
```java
import io.quarkus.infinispan.embedded.InfinispanEmbedded;
import org.infinispan.Cache;
import org.infinispan.configuration.cache.CacheMode;
import org.infinispan.configuration.cache.Configuration;
import org.infinispan.configuration.cache.ConfigurationBuilder;
import org.infinispan.manager.EmbeddedCacheManager;
import org.infinispan.commons.api.CacheContainerAdmin;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class DistributedCacheManager {

    @Inject
    EmbeddedCacheManager cacheManager;

    public <K, V> Cache<K, V> getOrCreateCache(String cacheName) {
        Configuration config = new ConfigurationBuilder()
            .clustering()
            .cacheMode(CacheMode.DIST_ASYNC)
            .build();

        return cacheManager.administration()
            .withFlags(CacheContainerAdmin.AdminFlag.VOLATILE)
            .getOrCreateCache(cacheName, config);
    }
}
```

### 4. Remove JGroups Dependencies
**Pattern**: Remove external clustering framework dependencies
**Source**: Current system analysis from `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jgroups/`

**AFTER**:
```xml
<!-- REMOVE these dependencies from pom.xml -->
<!--
<dependency>
    <groupId>org.jgroups</groupId>
    <artifactId>jgroups</artifactId>
</dependency>
-->

<!-- REMOVE gossip router and external cluster management -->
```

### 5. Health Check Implementation
**Pattern**: Implement platform-native high availability monitoring
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/pom.xml:114-117` + Quarkus health guide

**AFTER**:
```java
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;
import org.infinispan.health.Health;
import org.infinispan.manager.EmbeddedCacheManager;
import jakarta.inject.Inject;

@Liveness
@ApplicationScoped
public class ClusterHealthCheck implements HealthCheck {

    @Inject
    EmbeddedCacheManager cacheManager;

    @Override
    public HealthCheckResponse call() {
        Health health = cacheManager.getHealth();
        return HealthCheckResponse.named("cluster-health")
            .status(health.getClusterHealth().getHealthStatus().isHealthy())
            .withData("cluster-name", cacheManager.getClusterName())
            .withData("node-address", cacheManager.getAddress().toString())
            .build();
    }
}

@Readiness
@ApplicationScoped
public class CacheReadinessCheck implements HealthCheck {

    @Inject
    EmbeddedCacheManager cacheManager;

    @Override
    public HealthCheckResponse call() {
        boolean ready = cacheManager.getHealth()
            .getCacheHealth().values().stream()
            .allMatch(h -> h.getStatus().isHealthy());

        return HealthCheckResponse.named("cache-readiness")
            .status(ready)
            .build();
    }
}
```

## Documentation
- Quarkus Infinispan Embedded: https://docs.quarkiverse.io/quarkus-infinispan-embedded/dev/
- Quarkus Health Checks: https://quarkus.io/guides/smallrye-health
- Infinispan Cache Configuration: https://infinispan.org/docs/stable/titles/configuring/configuring.html
- Distributed Cache Guide: https://medium.com/geekculture/distributed-cache-layering-with-infinispan-and-quarkus-d8df4188efd4

## Actions
1. Add `quarkus-infinispan-embedded` dependency to pom.xml
2. Remove JGroups and external clustering dependencies from pom.xml
3. Delete custom cluster management code in `kernel/kernel-logic/src/com/kobil/ssms/kernel/logic/jgroups/`
4. Configure `quarkus.infinispan-embedded.clustered=true` in application.yml
5. Replace custom cache implementations (EvictLinkedHashMap) with Infinispan distributed caches
6. Implement health checks for cluster monitoring using SmallRye Health
7. Remove GossipRouter and Communicator infrastructure
8. Update cache access patterns to use CDI-injected EmbeddedCacheManager
9. Configure cluster name and cache modes in application configuration
10. Test cluster formation and failover scenarios
