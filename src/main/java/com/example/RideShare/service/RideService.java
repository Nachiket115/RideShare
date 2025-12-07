package com.example.RideShare.service;

import com.example.RideShare.dto.CreateRideRequest;
import com.example.RideShare.dto.RideResponse;
import com.example.RideShare.exception.BadRequestException;
import com.example.RideShare.exception.NotFoundException;
import com.example.RideShare.model.Ride;
import com.example.RideShare.model.User;
import com.example.RideShare.repository.RideRepository;
import com.example.RideShare.repository.UserRepository;
import com.example.RideShare.util.SecurityUtil;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    public RideService(RideRepository rideRepository,
                       UserRepository userRepository) {
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String username = SecurityUtil.getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Current user not found"));
    }

    private RideResponse toDto(Ride r) {
        return RideResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .driverId(r.getDriverId())
                .pickupLocation(r.getPickupLocation())
                .dropLocation(r.getDropLocation())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .build();
    }

    public RideResponse createRide(CreateRideRequest request) {
        User user = getCurrentUser();

        Ride ride = Ride.builder()
                .userId(user.getId())
                .pickupLocation(request.getPickupLocation())
                .dropLocation(request.getDropLocation())
                .status("REQUESTED")
                .createdAt(new Date())
                .build();

        rideRepository.save(ride);
        return toDto(ride);
    }

    public List<RideResponse> getUserRides() {
        User user = getCurrentUser();
        return rideRepository.findByUserId(user.getId())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<RideResponse> getPendingRideRequests() {
        return rideRepository.findByStatus("REQUESTED")
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public RideResponse acceptRide(String rideId) {
        User driver = getCurrentUser();

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride not in REQUESTED state");
        }

        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");
        rideRepository.save(ride);

        return toDto(ride);
    }

    public RideResponse completeRide(String rideId) {
        User curr = getCurrentUser();

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride not in ACCEPTED state");
        }

        if (!curr.getId().equals(ride.getUserId()) &&
                (ride.getDriverId() == null || !curr.getId().equals(ride.getDriverId()))) {
            throw new BadRequestException("You are not allowed to complete this ride");
        }

        ride.setStatus("COMPLETED");
        rideRepository.save(ride);

        return toDto(ride);
    }
}
