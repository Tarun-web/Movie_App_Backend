package com.cfs.demo.controller;

import com.cfs.demo.dto.SeatDto;
import com.cfs.demo.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    @Autowired
    private SeatService seatService;

    // 
    @PostMapping
    public ResponseEntity<SeatDto> createSeat(@RequestBody SeatDto seatDto){
        return ResponseEntity.status(201).body(seatService.createSeat(seatDto));
    }

    @GetMapping("/{seatId}")
    public ResponseEntity<SeatDto> getSeat(@PathVariable Long seatId){
        return ResponseEntity.ok(seatService.getSeatById(seatId));
    }

    @GetMapping
    public ResponseEntity<List<SeatDto>> getSeats(@RequestParam(required = false) Long screenId){
        if(screenId == null) return ResponseEntity.ok(seatService.getAllSeats());
        return ResponseEntity.ok(seatService.getAllSeats().stream().filter(s -> s.getScreenDto()!=null && s.getScreenDto().getId().equals(screenId)).toList());
    }

    @PutMapping("/{seatId}")
    public ResponseEntity<SeatDto> updateSeat(@PathVariable Long seatId, @RequestBody SeatDto seatDto){
        return ResponseEntity.ok(seatService.updateSeat(seatDto, seatId));
    }

    @DeleteMapping("/{seatId}")
    public ResponseEntity<Void> deleteSeat(@PathVariable Long seatId){
        seatService.deleteSeat(seatId);
        return ResponseEntity.noContent().build();
    }
}

