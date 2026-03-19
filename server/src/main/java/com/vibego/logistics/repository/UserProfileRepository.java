package com.vibego.logistics.repository;

import com.vibego.logistics.enums.ProfileType;
import com.vibego.logistics.model.UserProfile;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserProfileRepository extends ReactiveMongoRepository<UserProfile, String> {

    Flux<UserProfile> findByUserId(String userId);

    Mono<UserProfile> findByUserIdAndProfileType(String userId, ProfileType profileType);

    Flux<UserProfile> findByProfileType(ProfileType profileType);
}
