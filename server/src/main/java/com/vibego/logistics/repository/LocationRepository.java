package com.vibego.logistics.repository;

import com.vibego.logistics.model.LocationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<LocationRecord, Long> {
    Optional<LocationRecord> findTopByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<LocationRecord> findTopByDriverIdOrderByCreatedAtDesc(Long driverId);

    List<LocationRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<LocationRecord> findByDriverIdOrderByCreatedAtDesc(Long driverId);
}
