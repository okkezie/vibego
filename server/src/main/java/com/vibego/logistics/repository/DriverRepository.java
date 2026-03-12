package com.vibego.logistics.repository;

import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.enums.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<DriverProfile, Long> {
    List<DriverProfile> findByStatus(DriverStatus status);
    Optional<DriverProfile> findByUserId(Long userId);
}

