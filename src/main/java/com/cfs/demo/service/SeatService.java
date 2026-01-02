package com.cfs.demo.service;

import com.cfs.demo.dto.ScreenDto;
import com.cfs.demo.dto.SeatDto;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Screen;
import com.cfs.demo.model.Seat;
import com.cfs.demo.repository.ScreenRepository;
import com.cfs.demo.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeatService {

    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private ScreenRepository screenRepository;
    @Autowired
    private ScreenService screenService;

    // create seat
    public SeatDto createSeat(SeatDto seatDto){
        Seat seat = mapToEntity(seatDto);

        if(seatDto.getScreenDto() == null || seatDto.getScreenDto().getId() == null){
            throw new ResourceNotFoundException("Screen information is required for creating a seat");
        }
        Screen screen = screenRepository.findById(seatDto.getScreenDto().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        seat.setScreen(screen);

        Seat saved = seatRepository.save(seat);
        return mapToDto(saved);
    }

    // get seat by id
    public SeatDto getSeatById(Long seatId){
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id " + seatId));

        return mapToDto(seat);
    }

    // get all seats
    public List<SeatDto> getAllSeats(){
        List<Seat> seats = seatRepository.findAll();
        return seats.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // update seat
    public SeatDto updateSeat(SeatDto seatDto, Long seatId){
        Seat existingSeat = seatRepository.findById(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found for id " + seatId));

        existingSeat.setSeatNumber(seatDto.getSeatNumber());
        existingSeat.setSeatType(seatDto.getSeatType());
        existingSeat.setBasePrice(seatDto.getBasePrice());

        if(seatDto.getScreenDto() != null && seatDto.getScreenDto().getId() != null){

            Screen screen = screenRepository.findById(seatDto.getScreenDto().getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));

            existingSeat.setScreen(screen);

        }
        Seat updated = seatRepository.save(existingSeat);

        return mapToDto(updated);
    }

    // delete screen
    public void deleteSeat(Long seatId){
        Seat deleted = seatRepository.findById(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        seatRepository.delete(deleted);
    }


    //    ---------------------------------------UTITLITIES------------------->
    // map seatDto to seat
    public Seat mapToEntity(SeatDto seatDto){
        Seat seat = new Seat();
        seat.setSeatType(seatDto.getSeatType());
        seat.setSeatNumber(seatDto.getSeatNumber());
        seat.setBasePrice(seatDto.getBasePrice());

        return seat;
    }

    // map seat to seatDto
    public SeatDto mapToDto(Seat seat){
        SeatDto seatDto = new SeatDto();
        seatDto.setId(seat.getId());
        seatDto.setSeatNumber(seat.getSeatNumber());
        seatDto.setSeatType(seat.getSeatType());
        seatDto.setBasePrice(seat.getBasePrice());

        if(seat.getScreen() != null){
            ScreenDto screenDto = screenService.getScreenById(seat.getScreen().getId());
            seatDto.setScreenDto(screenDto);
        }
        return seatDto;
    }
}
