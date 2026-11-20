package org.example.easydriver.repository;

import org.example.easydriver.entity.StopPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StopPointRepository extends JpaRepository<StopPoint, Long> {

    Optional<StopPoint> findByIdAndTripId(Long id, Long tripId);
}
