package com.yog.test.springhazelcastcache.repository;


import com.yog.test.springhazelcastcache.entity.Customrs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomrsRepository extends JpaRepository<Customrs, Integer> {

}
