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
