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
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

import java.time.LocalDate;

@SpringBootApplication
@EnableAsync
@EnableJpaAuditing
@Slf4j
public class VibegoLogisticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(VibegoLogisticsApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(DriverRepository driverRepository, VehicleRepository vehicleRepository,
                               VehicleDriverRepository vehicleDriverRepository, UserRepository userRepository,
                               org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        return args -> {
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
            userRepository.save(user1);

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
            userRepository.save(user2);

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
            userRepository.save(driverUser1);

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
            userRepository.save(driverUser2);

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
            userRepository.save(adminUser);

            // Get driver profiles for vehicle associations
            DriverProfile driverProfile1 = driverUser1.getProfile(ProfileType.DRIVER);
            DriverProfile driverProfile2 = driverUser2.getProfile(ProfileType.DRIVER);

            // Seed vehicles
            Vehicle vehicle1 = new Vehicle();
            vehicle1.setName("Bike1");
            vehicle1.setCapacity(50.0);
            vehicle1.setMake("Honda");
            vehicle1.setModel("CBR");
            vehicle1.setYear(2022);
            vehicle1.setCondition("Excellent");
            vehicle1.setType("BIKE");
            vehicle1.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle1);

            Vehicle vehicle2 = new Vehicle();
            vehicle2.setName("Van1");
            vehicle2.setCapacity(500.0);
            vehicle2.setMake("Toyota");
            vehicle2.setModel("Hiace");
            vehicle2.setYear(2021);
            vehicle2.setCondition("Good");
            vehicle2.setType("VAN");
            vehicle2.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle2);

            Vehicle vehicle3 = new Vehicle();
            vehicle3.setName("Truck1");
            vehicle3.setCapacity(1500.0);
            vehicle3.setMake("Ford");
            vehicle3.setModel("F-150");
            vehicle3.setYear(2020);
            vehicle3.setCondition("Good");
            vehicle3.setType("TRUCK");
            vehicle3.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle3);

            Vehicle vehicle4 = new Vehicle();
            vehicle4.setName("Bike2");
            vehicle4.setCapacity(80.0);
            vehicle4.setMake("Yamaha");
            vehicle4.setModel("YZF");
            vehicle4.setYear(2023);
            vehicle4.setCondition("Excellent");
            vehicle4.setType("BIKE");
            vehicle4.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle4);

            // Assign two vehicles per driver (using driver profile IDs)
            assignVehiclesToDriver(vehicleDriverRepository, driverProfile1, vehicle1, vehicle2);
            assignVehiclesToDriver(vehicleDriverRepository, driverProfile2, vehicle3, vehicle4);

            log.info("Sample data seeded for users, profiles, vehicles and associations.");
        };
    }

    private void assignVehiclesToDriver(VehicleDriverRepository vehicleDriverRepository,
                                        DriverProfile driverProfile,
                                        Vehicle firstVehicle,
                                        Vehicle secondVehicle) {
        if (driverProfile == null) {
            return;
        }

        VehicleDriver firstAssignment = new VehicleDriver();
        firstAssignment.setVehicleId(firstVehicle.getId());
        firstAssignment.setDriverId(driverProfile.getId());
        firstAssignment.setStatus(DriverStatus.AVAILABLE);
        vehicleDriverRepository.save(firstAssignment);

        VehicleDriver secondAssignment = new VehicleDriver();
        secondAssignment.setVehicleId(secondVehicle.getId());
        secondAssignment.setDriverId(driverProfile.getId());
        secondAssignment.setStatus(DriverStatus.AVAILABLE);
        vehicleDriverRepository.save(secondAssignment);
    }
}

