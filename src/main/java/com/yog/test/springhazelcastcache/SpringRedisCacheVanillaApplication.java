package com.yog.test.springhazelcastcache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SpringRedisCacheVanillaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringRedisCacheVanillaApplication.class, args);
    }

}
