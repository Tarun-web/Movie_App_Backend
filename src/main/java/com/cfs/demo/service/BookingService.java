package com.cfs.demo.service;

import com.cfs.demo.dto.*;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.exception.SeatUnavailableException;
import com.cfs.demo.model.*;
import com.cfs.demo.repository.BookingRepository;
import com.cfs.demo.repository.ShowRepository;
import com.cfs.demo.repository.ShowSeatRepository;
import com.cfs.demo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ShowRepository showRepository;
    @Autowired
    private ShowSeatRepository showSeatRepository;
    @Autowired
    private BookingRepository bookingRepository;

    @Transactional // Ensure the atomicity of the booking process
    public BookingDto createBooking(BookingRequestDto bookingRequest) {
        // Implement booking creation logic here
        // Fetch user details
        User user = userRepository.findById(bookingRequest.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Fetch show details
        Show show = showRepository.findById(bookingRequest.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));

        // Atomically lock seats using a single update; returns number of rows updated
        int locked = showSeatRepository.lockSeatsByIdsAndShowId(bookingRequest.getSeatIds(), bookingRequest.getShowId(), "LOCKED", "AVAILABLE");
        if (locked != bookingRequest.getSeatIds().size()) {
            // Failed to lock all seats - someone else might have booked them
            throw new SeatUnavailableException("One or more seats are no longer available");
        }

        // Now fetch the locked seats
        List<ShowSeat> selectedSeats = showSeatRepository.findAllById(bookingRequest.getSeatIds());

        Double totalAmount = selectedSeats.stream().mapToDouble(ShowSeat::getPrice).sum();

        // Process payment (mock implementation)
        Payment payment = new Payment();
        payment.setAmount(totalAmount);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentMethod(bookingRequest.getPaymentMethod());
        payment.setStatus("SUCCESS");
        payment.setTransactionId(UUID.randomUUID().toString());

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(totalAmount);
        booking.setBookingNumber(UUID.randomUUID().toString());
        booking.setPayment(payment);
        booking.setShowSeats(selectedSeats);

        // Save booking
        Booking savedBooking = bookingRepository.save(booking);

        // Update seats with booking info (they are already locked to LOCKED; set them to BOOKED and set booking reference)
        for(ShowSeat seat : selectedSeats) {
            seat.setStatus("BOOKED");
            seat.setBooking(savedBooking);
        }
        showSeatRepository.saveAll(selectedSeats);

        return mapToBookingDto(savedBooking, selectedSeats);

    }

    // get bookings by id
    public BookingDto getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        List<ShowSeat> seats = showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getBooking() != null && seat.getBooking().getId().equals(bookingId))
                .collect(Collectors.toList());

        return mapToBookingDto(booking, seats);
    }

    // get bookings by booking number
    public BookingDto getBookingByNumber(String bookingNumber){
        Booking booking = bookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        List<ShowSeat> seats = showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getBooking() != null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());

        return mapToBookingDto(booking, seats);
    }

    // get bookings by user ID
    public List<BookingDto> getBookingByUserId(String userId){
        List<Booking> bookings = bookingRepository.findByUserId(Long.valueOf(userId));

        return bookings.stream()
                    .map(booking ->{
                        List<ShowSeat> seats = showSeatRepository.findAll()
                                .stream()
                                .filter(seat -> seat.getBooking() != null && seat.getBooking().getId().equals(booking.getId()))
                                .collect(Collectors.toList());

                        return mapToBookingDto(booking, seats);
                    })
                    .collect(Collectors.toList());
    }

    // Cancel booking
    public BookingDto cancelBooking(Long bookingId) {

        // Fetch booking details
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        booking.setStatus("CANCELLED");  // Update booking status to CANCELLED

        // Release booked seats
        List<ShowSeat> seats = showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getBooking() != null && seat.getBooking().getId().equals(bookingId))
                .collect(Collectors.toList());
        // Update seat status to AVAILABLE and remove booking reference
        for(ShowSeat seat : seats) {
            seat.setStatus("AVAILABLE");
            seat.setBooking(null);
        }
        // Process refund (mock implementation)
        if(booking.getPayment() != null){
            // Refund payment (mock implementation)
            booking.getPayment().setStatus("REFUNDED");
        }

        // Save updated seats and booking
        showSeatRepository.saveAll(seats);
        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingDto(updatedBooking, seats);
    }

    // <---------------------------------UTILITIES----------------------------------------------------------------->
    // Utility method to map Booking entity to BookingDto
    private BookingDto mapToBookingDto(Booking booking, List<ShowSeat> seats) {
        BookingDto bookingDto = new BookingDto();
        bookingDto.setId(booking.getId());
        bookingDto.setShowId(booking.getShow().getId());
        bookingDto.setBookingNumber(booking.getBookingNumber());
        bookingDto.setBookingTime(booking.getBookingTime());
        bookingDto.setStatus(booking.getStatus());
        bookingDto.setTotalAmount(booking.getTotalAmount());

        // Map User
        UserDto userDto = new UserDto();
        userDto.setId(booking.getUser().getId());
        userDto.setName(booking.getUser().getName());
        userDto.setEmail(booking.getUser().getEmail());
        userDto.setPhoneNumber(booking.getUser().getPhoneNumber());

        bookingDto.setUser(userDto);

        // Map Show
        ShowDto showDto = new ShowDto();
        showDto.setId(booking.getShow().getId());
        showDto.setStartTime(booking.getShow().getStartTime());
        showDto.setEndTime(booking.getShow().getEndTime());

        // Map Movie and set in Show
        MovieDto movieDto = new MovieDto();
        movieDto.setId(booking.getShow().getMovie().getId());
        movieDto.setTitle(booking.getShow().getMovie().getTitle());
        movieDto.setDuration(booking.getShow().getMovie().getDurationMins());
        movieDto.setDescription(booking.getShow().getMovie().getDescription());
        movieDto.setGenre(booking.getShow().getMovie().getGenre());
        movieDto.setLanguage(booking.getShow().getMovie().getLanguage());
        movieDto.setPosterUrl(booking.getShow().getMovie().getPosterUrl());
        movieDto.setReleaseDate(booking.getShow().getMovie().getReleaseDate());
        showDto.setMovie(movieDto);

        // Map Screen and set in Show
        ScreenDto screenDto = new ScreenDto();
        screenDto.setId(booking.getShow().getScreen().getId());
        screenDto.setName(booking.getShow().getScreen().getName());

        // Map Theatre and set in Screen
        TheatreDto theatreDto = new TheatreDto();
        theatreDto.setId(booking.getShow().getScreen().getTheatre().getId());
        theatreDto.setName(booking.getShow().getScreen().getTheatre().getName());
        theatreDto.setAddress(booking.getShow().getScreen().getTheatre().getAddress());
        theatreDto.setCity(booking.getShow().getScreen().getTheatre().getCity());
        screenDto.setTheatre(theatreDto);

        // Set Screen in Show
        showDto.setScreen(screenDto);
        // Set Show in Booking
        bookingDto.setShow(showDto);

        // Map ShowSeats to ShowSeatDtos
        List<ShowSeatDto> showSeatDtos = seats.stream()
                .map(seat -> {

                    // Map ShowSeat to ShowSeatDto
                    ShowSeatDto showSeatDto = new ShowSeatDto();
                    showSeatDto.setId(seat.getId());
                    showSeatDto.setPrice(seat.getPrice());
                    showSeatDto.setStatus(seat.getStatus());

                    // Map Seat to ShowSeatDto
                    SeatDto seatDto = new SeatDto();
                    seatDto.setId(seat.getSeat().getId());
                    seatDto.setSeatNumber(seat.getSeat().getSeatNumber());
                    seatDto.setSeatType(seat.getSeat().getSeatType());
                    seatDto.setBasePrice(seat.getSeat().getBasePrice());
                    showSeatDto.setSeat(seatDto);

                    return showSeatDto;
                })
                .collect(Collectors.toList());
        // Set ShowSeats in Booking
        bookingDto.setSeats(showSeatDtos);

        if(booking.getPayment() != null) {
            // Map Payment to PaymentDto
            PaymentDto paymentDto = new PaymentDto();
            paymentDto.setId(booking.getPayment().getId());
            paymentDto.setAmount(booking.getPayment().getAmount());
            paymentDto.setPaymentTime(booking.getPayment().getPaymentTime());
            paymentDto.setPaymentMethod(booking.getPayment().getPaymentMethod());
            paymentDto.setStatus(booking.getPayment().getStatus());
            paymentDto.setTransactionId(booking.getPayment().getTransactionId());
            // Set Payment in Booking
            bookingDto.setPayment(paymentDto);
        }

//      <---------------->
        return bookingDto;
    }
}
