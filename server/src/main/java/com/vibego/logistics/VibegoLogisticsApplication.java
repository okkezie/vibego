package com.vibego.logistics;

import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.enums.ProfileType;
import com.vibego.logistics.enums.UserStatus;
import com.vibego.logistics.enums.VehicleStatus;
import com.vibego.logistics.model.*;
import com.vibego.logistics.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@SpringBootApplication
@EnableReactiveMongoAuditing
@Slf4j
public class VibegoLogisticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(VibegoLogisticsApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(VehicleRepository vehicleRepository,
                               VehicleDriverRepository vehicleDriverRepository,
                               UserRepository userRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            // Check if data already exists
            userRepository.count()
                    .flatMap(count -> {
                        if (count > 0) {
                            log.info("Database already seeded, skipping initialization.");
                            return reactor.core.publisher.Mono.empty();
                        }

                        // Seed users with profiles (passwords encoded)
                        User user1 = User.builder()
                                .username("user1")
                                .password(passwordEncoder.encode("password"))
                                .email("user1@example.com")
                                .firstName("Regular")
                                .lastName("User")
                                .status(UserStatus.ACTIVE)
                                .build();
                        user1.addProfile(CustomerProfile.builder()
                                .address("123 Customer St")
                                .addressCity("New York")
                                .addressState("NY")
                                .build());

                        User user2 = User.builder()
                                .username("user2")
                                .password(passwordEncoder.encode("password"))
                                .email("user2@example.com")
                                .firstName("Another")
                                .lastName("Customer")
                                .status(UserStatus.ACTIVE)
                                .build();
                        user2.addProfile(CustomerProfile.builder()
                                .address("456 Customer Ave")
                                .addressCity("Boston")
                                .addressState("MA")
                                .build());

                        User driverUser1 = User.builder()
                                .username("driver1")
                                .password(passwordEncoder.encode("password"))
                                .email("driver1@example.com")
                                .firstName("John")
                                .lastName("Doe")
                                .phone("1234567890")
                                .status(UserStatus.ACTIVE)
                                .build();
                        driverUser1.addProfile(DriverProfile.builder()
                                .name("John Doe")
                                .gender("Male")
                                .dob(LocalDate.of(1990, 1, 1))
                                .address("123 Main St")
                                .addressCity("New York")
                                .addressState("NY")
                                .identityType("Passport")
                                .identityNumber("P123456")
                                .identityVerified(true)
                                .phone("1234567890")
                                .status(DriverStatus.AVAILABLE)
                                .build());

                        User driverUser2 = User.builder()
                                .username("driver2")
                                .password(passwordEncoder.encode("password"))
                                .email("driver2@example.com")
                                .firstName("Jane")
                                .lastName("Smith")
                                .phone("0987654321")
                                .status(UserStatus.ACTIVE)
                                .build();
                        driverUser2.addProfile(DriverProfile.builder()
                                .name("Jane Smith")
                                .gender("Female")
                                .dob(LocalDate.of(1985, 5, 15))
                                .address("456 Elm St")
                                .addressCity("New York")
                                .addressState("NY")
                                .identityType("Driver License")
                                .identityNumber("DL987654")
                                .identityVerified(true)
                                .phone("0987654321")
                                .status(DriverStatus.AVAILABLE)
                                .build());

                        // Create an admin user
                        User adminUser = User.builder()
                                .username("admin")
                                .password(passwordEncoder.encode("admin123"))
                                .email("admin@example.com")
                                .firstName("System")
                                .lastName("Administrator")
                                .status(UserStatus.ACTIVE)
                                .build();
                        adminUser.addProfile(AdminProfile.builder()
                                .adminLevel(2)
                                .department("Operations")
                                .canManageUsers(true)
                                .canManageDrivers(true)
                                .canManageVehicles(true)
                                .canViewReports(true)
                                .canManageSettings(true)
                                .build());

                        // Save all users and collect their IDs
                        return userRepository.save(user1)
                                .then(userRepository.save(user2))
                                .then(userRepository.save(driverUser1))
                                .then(userRepository.save(driverUser2))
                                .then(userRepository.save(adminUser))
                                .flatMap(savedAdmin -> {
                                    // Get driver profiles for vehicle associations
                                    DriverProfile driverProfile1 = driverUser1.getProfile(ProfileType.DRIVER);
                                    DriverProfile driverProfile2 = driverUser2.getProfile(ProfileType.DRIVER);

                                    // Seed vehicles
                                    Vehicle vehicle1 = Vehicle.builder()
                                            .name("Bike1")
                                            .capacity(50.0)
                                            .make("Honda")
                                            .model("CBR")
                                            .year(2022)
                                            .condition("Excellent")
                                            .type("BIKE")
                                            .status(VehicleStatus.AVAILABLE)
                                            .build();

                                    Vehicle vehicle2 = Vehicle.builder()
                                            .name("Van1")
                                            .capacity(500.0)
                                            .make("Toyota")
                                            .model("Hiace")
                                            .year(2021)
                                            .condition("Good")
                                            .type("VAN")
                                            .status(VehicleStatus.AVAILABLE)
                                            .build();

                                    Vehicle vehicle3 = Vehicle.builder()
                                            .name("Truck1")
                                            .capacity(1500.0)
                                            .make("Ford")
                                            .model("F-150")
                                            .year(2020)
                                            .condition("Good")
                                            .type("TRUCK")
                                            .status(VehicleStatus.AVAILABLE)
                                            .build();

                                    Vehicle vehicle4 = Vehicle.builder()
                                            .name("Bike2")
                                            .capacity(80.0)
                                            .make("Yamaha")
                                            .model("YZF")
                                            .year(2023)
                                            .condition("Excellent")
                                            .type("BIKE")
                                            .status(VehicleStatus.AVAILABLE)
                                            .build();

                                    // Save vehicles and create associations
                                    return vehicleRepository.save(vehicle1)
                                            .zipWith(vehicleRepository.save(vehicle2))
                                            .zipWith(vehicleRepository.save(vehicle3))
                                            .zipWith(vehicleRepository.save(vehicle4))
                                            .flatMap(tuple -> {
                                                Vehicle v1 = tuple.getT1().getT1().getT1();
                                                Vehicle v2 = tuple.getT1().getT1().getT2();
                                                Vehicle v3 = tuple.getT1().getT2();
                                                Vehicle v4 = tuple.getT2();

                                                // Assign two vehicles per driver
                                                String driver1Id = driverUser1.getProfile(ProfileType.DRIVER).getId();
                                                String driver2Id = driverUser2.getProfile(ProfileType.DRIVER).getId();

                                                VehicleDriver vd1 = VehicleDriver.builder()
                                                        .vehicleId(v1.getId())
                                                        .driverId(driver1Id)
                                                        .status(DriverStatus.AVAILABLE)
                                                        .build();

                                                VehicleDriver vd2 = VehicleDriver.builder()
                                                        .vehicleId(v2.getId())
                                                        .driverId(driver1Id)
                                                        .status(DriverStatus.AVAILABLE)
                                                        .build();

                                                VehicleDriver vd3 = VehicleDriver.builder()
                                                        .vehicleId(v3.getId())
                                                        .driverId(driver2Id)
                                                        .status(DriverStatus.AVAILABLE)
                                                        .build();

                                                VehicleDriver vd4 = VehicleDriver.builder()
                                                        .vehicleId(v4.getId())
                                                        .driverId(driver2Id)
                                                        .status(DriverStatus.AVAILABLE)
                                                        .build();

                                                return vehicleDriverRepository.save(vd1)
                                                        .then(vehicleDriverRepository.save(vd2))
                                                        .then(vehicleDriverRepository.save(vd3))
                                                        .then(vehicleDriverRepository.save(vd4));
                                            });
                                })
                                .doOnSuccess(v -> log.info("Sample data seeded for users, profiles, vehicles and associations."))
                                .then();
                    })
                    .subscribe();
        };
    }
}

