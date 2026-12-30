package com.gage.customer.service.persistence.repository;

import com.gage.customer.service.persistence.entity.CustomerEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity,Long> {

    @Query("""
        SELECT c
        FROM customer c
        JOIN FETCH c.region
        """)
    List<CustomerEntity> findAllWithRegion();

    @Query("""
        SELECT c
        FROM customer c
        JOIN FETCH c.region
        WHERE c.region.id = :regionId
        """)
    List<CustomerEntity> findByRegionIdWithRegion(@Param("regionId") Long regionId);

    @Query("""
        SELECT c
        FROM customer c
        JOIN FETCH c.region
        WHERE c.id = :id
        """)
    Optional<CustomerEntity> findByIdWithRegion(@Param("id") Long id);

    CustomerEntity findByNumberID(String numberID);
}
