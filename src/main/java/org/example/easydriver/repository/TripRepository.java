package org.example.easydriver.repository;


import jakarta.persistence.LockModeType;
import org.example.easydriver.entity.Trip;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

//    @EntityGraph(attributePaths = {
//            "vehicle",
//            "vehicle.driver",
//            "stopPoints"
//    })
//    Optional<Trip> findWithDetailsById(Long id);

    List<Trip> findByVehicleDriverId(Long driverId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Trip t WHERE t.id = :id")
    Optional<Trip> findByIdForUpdate(@Param("id") Long id);
}

