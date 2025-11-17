# Use central caching solution via impementation of JCache/JSR107 specification for Redis

JCache is the standard caching API (application programming interface) for the Java programming language. Developers can use JCache to temporarily cache Java objects using the CachingProvider interface. JCache is formally known as "JSR107," a Java Specification Request that describes a certain part of the Java platform. Need to support in-memory key value store (Redis) and Hibernate 2nd Level Cache too. Redisson as a library that provides a JSR-107 interface to a Redis server.

POC branch is located by the path [http://svn.flexsecure.local/svn/ssms/branches/MUL-1045/ssms\_jcache](http://svn.flexsecure.local/svn/ssms/branches/MUL-1045/ssms_jcache)

## Integration steps

#1 Add all needed dependencies into pom.xml file.

![](./attachments/image2020-5-25_13-21-3.png)

#2 Configure Hibernate for using Hibernate 2nd Level.

![](./attachments/image2020-5-25_13-25-12.png)

#3 Configure Redisson cache settings.

![](./attachments/image2020-5-25_13-29-57.png)

  

```
<!-- Redisson can fallback on database if Redis cache is unavailable -->
<property name="hibernate.cache.redisson.fallback" value="true" />

<!-- Redisson Region Cache factory -->
<property name="hibernate.cache.region.factory_class" value="org.redisson.hibernate.RedissonRegionFactory" />

<!-- Time to live per cache entry in Redis. Defined in milliseconds. 0 value means this setting doesn't affect expiration. -->	    
<property name="hibernate.cache.redisson.entity.expiration.time_to_live">10000</property>

<!-- Max idle time per cache entry in Redis. Defined in milliseconds. 0 value means this setting doesn't affect expiration. -->	    
<property name="hibernate.cache.redisson.entity.expiration.max_idle_time">9000</property>

<!-- Time to live per cache collection in Redis. Defined in milliseconds. 0 value means this setting doesn't affect expiration. -->	  
<property name="hibernate.cache.redisson.collection.expiration.time_to_live">10000</property>

<!-- Max idle time per cache collection in Redis. Defined in milliseconds. 0 value means this setting doesn't affect expiration. -->	
<property name="hibernate.cache.redisson.collection.expiration.max_idle_time">9000</property>

<!-- Time to live per cache query in Redis. Defined in milliseconds. 0 value means this setting doesn't affect expiration. -->	  
<property name="hibernate.cache.redisson.query.expiration.time_to_live">10000</property>

<!-- Max idle time per cache query in Redis. Defined in milliseconds. 0 value means this setting doesn't affect expiration. -->	
<property name="hibernate.cache.redisson.query.expiration.max_idle_time">9000</property>

<!-- Eviction policy applied to local cache entries when cache size limit reached. LFU, LRU, SOFT, WEAK and NONE policies are available. -->	
<property name="hibernate.cache.redisson.collection.localcache.eviction_policy">LRU</property>


```

## Related articles

This is the main ticket  [![]($iconUrl)

MUL-981](https://documentation.kobil.com/jira/browse/MUL-981?src=confmacro) - ( ![]($statusIcon)

 ) which contains all related information