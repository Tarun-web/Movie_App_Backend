package com.cfs.demo.service;

import com.cfs.demo.dto.SeatDto;
import com.cfs.demo.dto.ShowDto;
import com.cfs.demo.dto.ShowSeatDto;
import com.cfs.demo.dto.BookingDto;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Booking;
import com.cfs.demo.model.Seat;
import com.cfs.demo.model.Show;
import com.cfs.demo.model.ShowSeat;
import com.cfs.demo.repository.BookingRepository;
import com.cfs.demo.repository.SeatRepository;
import com.cfs.demo.repository.ShowRepository;
import com.cfs.demo.repository.ShowSeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowSeatService {

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    // Create a new show seat
    public ShowSeatDto createShowSeat(ShowSeatDto showSeatDto) {
        ShowSeat showSeat = mapToEntity(showSeatDto);

        // validate seat
        if (showSeatDto.getSeat() == null || showSeatDto.getSeat().getId() == null) {
            throw new ResourceNotFoundException("Seat information is required");
        }
        Seat seat = seatRepository.findById(showSeatDto.getSeat().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
        showSeat.setSeat(seat);

        // Validate show information
        if (showSeatDto.getShow() == null || showSeatDto.getShow().getId() == null) {
            throw new ResourceNotFoundException("Show information is required");
        }
        Show show = showRepository.findById(showSeatDto.getShow().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
        showSeat.setShow(show);

        // Optional booking association
        if (showSeatDto.getBookingDto() != null && showSeatDto.getBookingDto().getId() != null) {
            Booking booking = bookingRepository.findById(showSeatDto.getBookingDto().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            showSeat.setBooking(booking);
        }

        ShowSeat saved = showSeatRepository.save(showSeat);
        return mapToDto(saved);
    }

    // Get by id
    public ShowSeatDto getShowSeatById(Long id) {
        ShowSeat seat = showSeatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowSeat not found with id " + id));
        return mapToDto(seat);
    }

    // Get all
    public List<ShowSeatDto> getAllShowSeats() {
        return showSeatRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // Get by show id
    public List<ShowSeatDto> getShowSeatsByShowId(Long showId) {
        return showSeatRepository.findByShowId(showId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // Update
    public ShowSeatDto updateShowSeat(Long id, ShowSeatDto showSeatDto) {
        ShowSeat existing = showSeatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowSeat not found"));

        if (showSeatDto.getStatus() != null) existing.setStatus(showSeatDto.getStatus());
        if (showSeatDto.getPrice() != null) existing.setPrice(showSeatDto.getPrice());
        if (showSeatDto.getSeat() != null && showSeatDto.getSeat().getId() != null) {
            Seat seat = seatRepository.findById(showSeatDto.getSeat().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
            existing.setSeat(seat);
        }
        if (showSeatDto.getShow() != null && showSeatDto.getShow().getId() != null) {
            Show show = showRepository.findById(showSeatDto.getShow().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
            existing.setShow(show);
        }
        if (showSeatDto.getBookingDto() != null && showSeatDto.getBookingDto().getId() != null) {
            Booking booking = bookingRepository.findById(showSeatDto.getBookingDto().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            existing.setBooking(booking);
        }

        ShowSeat updated = showSeatRepository.save(existing);
        return mapToDto(updated);
    }

    // delete
    public void deleteShowSeat(Long id) {
        ShowSeat existing = showSeatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowSeat not found"));
        showSeatRepository.delete(existing);
    }

    // Utilities: map entity <-> dto
    private ShowSeatDto mapToDto(ShowSeat seat) {
        ShowSeatDto dto = new ShowSeatDto();
        dto.setId(seat.getId());
        dto.setStatus(seat.getStatus());
        dto.setPrice(seat.getPrice());

        SeatDto seatDto = new SeatDto();
        if (seat.getSeat() != null) {
            seatDto.setId(seat.getSeat().getId());
            seatDto.setSeatNumber(seat.getSeat().getSeatNumber());
            seatDto.setSeatType(seat.getSeat().getSeatType());
            seatDto.setBasePrice(seat.getSeat().getBasePrice());
        }
        dto.setSeat(seatDto);

        // Map show
        if (seat.getShow() != null) {
            ShowDto showDto = new ShowDto();
            showDto.setId(seat.getShow().getId());
            showDto.setStartTime(seat.getShow().getStartTime());
            showDto.setEndTime(seat.getShow().getEndTime());
            dto.setShow(showDto);
        }

        // Map booking if present
        if (seat.getBooking() != null) {
            BookingDto bookingDto = new BookingDto();
            bookingDto.setId(seat.getBooking().getId());
            bookingDto.setBookingNumber(seat.getBooking().getBookingNumber());
            bookingDto.setStatus(seat.getBooking().getStatus());
            bookingDto.setTotalAmount(seat.getBooking().getTotalAmount());
            dto.setBookingDto(bookingDto);
        }

        return dto;
    }

    private ShowSeat mapToEntity(ShowSeatDto dto) {
        ShowSeat seat = new ShowSeat();
        if (dto.getId() != null) seat.setId(dto.getId());
        seat.setStatus(dto.getStatus() == null ? "AVAILABLE" : dto.getStatus());
        seat.setPrice(dto.getPrice() == null ? 0.0 : dto.getPrice());

        if (dto.getSeat() != null && dto.getSeat().getId() != null) {
            Seat s = new Seat();
            s.setId(dto.getSeat().getId());
            seat.setSeat(s);
        }

        if (dto.getShow() != null && dto.getShow().getId() != null) {
            Show show = new Show();
            show.setId(dto.getShow().getId());
            seat.setShow(show);
        }

        if (dto.getBookingDto() != null && dto.getBookingDto().getId() != null) {
            Booking booking = new Booking();
            booking.setId(dto.getBookingDto().getId());
            seat.setBooking(booking);
        }

        return seat;
    }
}

