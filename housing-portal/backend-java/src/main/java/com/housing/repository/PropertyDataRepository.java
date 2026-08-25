package com.housing.repository;

import com.housing.model.PropertyData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyDataRepository extends JpaRepository<PropertyData, Long> {

    @Query("SELECT p FROM PropertyData p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<PropertyData> findByPriceRange(@Param("minPrice") double minPrice,
                                       @Param("maxPrice") double maxPrice);

    @Query("SELECT AVG(p.price) FROM PropertyData p WHERE p.location = :location")
    Double findAveragePriceByLocation(@Param("location") String location);

    @Query("SELECT p FROM PropertyData p ORDER BY p.price DESC")
    List<PropertyData> findTopProperties();
}