package com.cfs.demo.controller;

import com.cfs.demo.dto.ShowSeatDto;
import com.cfs.demo.service.ShowSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/show-seats")
public class ShowSeatController {

    @Autowired
    private ShowSeatService showSeatService;

    @PostMapping
    public ResponseEntity<ShowSeatDto> createShowSeat(@RequestBody ShowSeatDto showSeatDto){
        return ResponseEntity.status(201).body(showSeatService.createShowSeat(showSeatDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowSeatDto> getShowSeat(@PathVariable Long id){
        return ResponseEntity.ok(showSeatService.getShowSeatById(id));
    }

    @GetMapping
    public ResponseEntity<List<ShowSeatDto>> getShowSeats(@RequestParam(required = false) Long showId){
        if(showId == null) return ResponseEntity.ok(showSeatService.getAllShowSeats());
        return ResponseEntity.ok(showSeatService.getShowSeatsByShowId(showId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShowSeatDto> updateShowSeat(@PathVariable Long id, @RequestBody ShowSeatDto showSeatDto){
        return ResponseEntity.ok(showSeatService.updateShowSeat(id, showSeatDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShowSeat(@PathVariable Long id){
        showSeatService.deleteShowSeat(id);
        return ResponseEntity.noContent().build();
    }
}

