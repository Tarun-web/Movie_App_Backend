package com.cfs.demo.controller;

import com.cfs.demo.Config.CustomUserPrincipal;
import com.cfs.demo.dto.BookingDto;
import com.cfs.demo.dto.BookingRequestDto;
import com.cfs.demo.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    BookingService bookingService;

    // Create a new booking
    @PostMapping
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingRequestDto bookingRequest,
                                                    @AuthenticationPrincipal CustomUserPrincipal currentUser) {
        // override the userId in request with the authenticated user's id for security
        if (currentUser != null) {
            bookingRequest.setUserId(currentUser.getId());
        }

        return new ResponseEntity<>(bookingService.createBooking(bookingRequest), HttpStatus.CREATED);
    }

    // Get booking by ID
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable Long bookingId) {
        // Booking retrieval logic goes here
        return ResponseEntity.ok(bookingService.getBookingById(bookingId));
    }

    // List bookings for current authenticated user
    @GetMapping("/user")
    public ResponseEntity<List<BookingDto>> getBookingsForCurrentUser(@AuthenticationPrincipal CustomUserPrincipal currentUser) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        List<BookingDto> bookings = bookingService.getBookingByUserId(String.valueOf(currentUser.getId()));
        return ResponseEntity.ok(bookings);
    }

    // Cancel booking - only owner or admin
    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingDto> cancelBooking(@PathVariable Long bookingId,
                                                    @AuthenticationPrincipal CustomUserPrincipal currentUser) throws AccessDeniedException {
        // Fetch booking and ensure the currentUser is owner or has ROLE_ADMIN
        BookingDto booking = bookingService.getBookingById(bookingId);
        boolean isOwner = booking.getUser() != null && booking.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Not authorized to cancel this booking");
        }
        BookingDto cancelled = bookingService.cancelBooking(bookingId);
        return ResponseEntity.ok(cancelled);
    }
}
