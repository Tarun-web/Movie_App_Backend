package com.cfs.demo.repository;

import com.cfs.demo.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId); // Find bookings by user ID

    Optional<Booking> findByBookingNumber(String bookingNumber); // Find booking by booking number

    List<Booking> findByShowId(Long showId); // Find bookings by show ID
}
