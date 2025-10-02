# 6. Spring Hazelcast as Cache
https://github.com/yoganarasimhareddyprofessional-6361/springhazelcastcache

You may be thinking why i need to use hazelcast when i can use redis as cache already and what benifits i will get over redis here. below is brief on it

## Hazelcast vs Redis

| Feature | **Redis** (What you’re using now) | **Hazelcast** |
| --- | --- | --- |
| Type | External in-memory cache server | Embedded in-memory + distributed cache |
| Setup | Requires Redis server running | Runs **inside your Spring Boot app** (by default) |
| Deployment | Extra dependency (Redis) | No need to run a separate server (unless in cluster mode) |
| Clustering | External Redis clustering required | Built-in clustering with discovery |
| Persistence | Supports persistence | In-memory (unless configured) |
| Serialization | Manual (or using Redis serializer) | Built-in Java serialization |
| Performance | Slightly faster in high-scale apps | Fast for local and embedded use |

## Benefits of Switching to Hazelcast

In simple terms:

1. **No need to install or run Redis** — Hazelcast runs in the same JVM
2. **Cluster-ready out of the box** — if you scale your app to multiple instances, Hazelcast can auto-discover them
3. **Great for distributed apps** — especially microservices
4. **Zero config mode** is easy to start with (auto-configured caching)

## Example :

I will use same app as that of spring redis cache. but ill use hazelcast instead

- Step 1: remove Spring-data-redis dependency from pom.xml also the jedis dependency from pom.xml, remove properties of redis from application.properties.
- Step 2: ADD hazelcast dependency

```xml
				 <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context-support</artifactId>
        </dependency>
        <dependency>
            <groupId>com.hazelcast</groupId>
            <artifactId>hazelcast</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-cache</artifactId>
        </dependency>
        <dependency>
            <groupId>com.hazelcast</groupId>
            <artifactId>hazelcast-spring</artifactId>
        </dependency>
```

- Step 3: Update [application.properties](http://application.properties) with spring.cache.type=hazelcasr

```java
spring.application.name=springhazelcastcache

# Server Config
server.port=9988

# Database Config
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/springhazelcastcache
spring.datasource.username=root
spring.datasource.password=Meow@123456

#DDL-auto
spring.jpa.hibernate.ddl-auto=update
# you can have create(creates schema and tables fr you),update (updates if any changes on schema or table configured),none

# ORM Config --> which converts ur method into a Query based on ur DB Drivers.
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# to see queries on console
spring.jpa.show-sql=true
#format sql
spring.jpa.properties.hibernate.format_sql=true

#Below Param defines what possible cache we are trying to configure/use in this service, below are possible cache defined in spring:
#GENERIC,
#JCACHE,JCache (JSR-107) backed caching.
#HAZELCAST,Hazelcast backed caching.
#COUCHBASE,Couchbase backed caching.
#INFINISPAN, Infinispan backed caching.
#REDIS,Redis  backed caching.
#CACHE2K,Cache2k  backed caching.
#CAFFEINE,Caffeine  backed caching.
#SIMPLE,Simple  in-memory caching.
#NONE  No caching.
spring.cache.type=hazelcast

```

- Step 4: Create a Basic Hazelcast Config :

```java
package com.yog.test.springhazelcastcache.config;

import com.hazelcast.config.Config;
import com.hazelcast.config.MapConfig;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelcastConfiguration {

    @Bean
    public Config hazelCastConfig() {
        return new Config()
                .setInstanceName("hazelcast-instance")
                .addMapConfig(
                        new MapConfig()
                                .setName("customrs")
//                                .setTimeToLiveSeconds(3600)
                )
                .addMapConfig(
                        new MapConfig()
                                .setName("customrsList")
//                                .setTimeToLiveSeconds(300)
                );
    }

    @Bean
    public CacheManager cacheManager(HazelcastInstance hazelcastInstance) {
        return new HazelcastCacheManager(hazelcastInstance);
    }
}
```

- Step 5:  Create an enviction class to clear cache on every restart

```java
package com.yog.test.springhazelcastcache.config;

import com.hazelcast.core.HazelcastInstance;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class CacheEvictionOnRestart implements ApplicationListener<ApplicationReadyEvent> {

    private final HazelcastInstance hazelcastInstance;

    public CacheEvictionOnRestart(HazelcastInstance hazelcastInstance) {
        this.hazelcastInstance = hazelcastInstance;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        hazelcastInstance.getMap("users").clear();
        hazelcastInstance.getMap("userList").clear();
    }
}

```

- Step 6: Rest all remains as it is all annotations which worked on redis will work same here too, start server test end to end with logs on service layer to see the behaviour of cache.

## 🚀 Optional: Cluster Mode (Multiple Instances)

Hazelcast automatically discovers other instances running in the same network, so if you deploy your Spring Boot app to 2+ instances, they **share the same cache** (distributed in-memory).

You can customize discovery via:

```java

hazelast.network.joins.multicast.enabled=true

```

## 📌 Summary: What You Need to Change

| Step | Action |
| --- | --- |
| 1 | Remove Redis dependencies |
| 2 | Add Hazelcast dependencies |
| 3 | Change `spring.cache.type` to `hazelcast` |
| 4 | (Optional) Add Hazelcast `@Bean` config |
| 5 | Keep your cache annotations as-is |
| 6 | Run and enjoy embedded caching |