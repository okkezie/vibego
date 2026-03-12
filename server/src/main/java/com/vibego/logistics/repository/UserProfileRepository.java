package com.vibego.logistics.repository;

import com.vibego.logistics.enums.ProfileType;
import com.vibego.logistics.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    List<UserProfile> findByUserId(Long userId);
    
    Optional<UserProfile> findByUserIdAndProfileType(Long userId, ProfileType profileType);
    
    List<UserProfile> findByProfileType(ProfileType profileType);
}
