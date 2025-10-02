package com.yog.test.springhazelcastcache.service;


import com.yog.test.springhazelcastcache.entity.Customrs;
import com.yog.test.springhazelcastcache.repository.CustomrsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@CacheConfig(cacheNames = "customrs")
public class CustomrsService {


    @Autowired
    private CustomrsRepository repo;

    @CachePut(key = "#customrs.id")
    @CacheEvict(value = "customrsList", allEntries = true)
    public Customrs addCustomrs(Customrs customrs) {
        log.info("Saving Customer: {}", customrs);
        return repo.save(customrs);
    }

    @Cacheable(key = "#id")
    public Customrs getCustomrs(Integer id) {
        log.info("Getting Customer with id: {}", id);
        return repo.findById(id).get();
    }

    @Cacheable(value = "customrsList")
    public List<Customrs> getAllCustomrs() {
        log.info("Getting all Customrs");
        return repo.findAll();
    }

    @CacheEvict(value = {"customrsList", "customrs"}, key = "#id", allEntries = true)
    public String deleteCustomrs(Integer id) {
        log.info("Deleting Customer with id: {}", id);
        repo.deleteById(id);
        return "Customer " + id + " has been removed from system Successfully!";
    }

    @CachePut(key = "#id")// update single user cache
    @CacheEvict(value = "customrsList", allEntries = true)  // evict full list
    public Customrs updateCustomrs(int id, Customrs customrs) {
        log.info("Updating Customer with id: {}", id);
        Customrs existingCustomer = repo.findById(id).get();
        existingCustomer.setFirstName(customrs.getFirstName());
        existingCustomer.setLastName(customrs.getLastName());
        existingCustomer.setEmail(customrs.getEmail());
        existingCustomer.setPhone(customrs.getPhone());
        existingCustomer.setDob(customrs.getDob());
        return repo.save(existingCustomer);
    }
}
