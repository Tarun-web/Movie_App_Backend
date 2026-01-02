package com.cfs.demo.controller;

import com.cfs.demo.dto.ScreenDto;
import com.cfs.demo.service.ScreenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/screens")
public class ScreenController {

    @Autowired
    private ScreenService screenService;

    // create screen
    @PostMapping
    public ResponseEntity<ScreenDto> createScreen(@RequestBody ScreenDto screenDto) {
        return ResponseEntity.status(201).body(screenService.createScreen(screenDto));
    }

    // get screen by id
    @GetMapping("/{screenId}")
    public ResponseEntity<ScreenDto> getScreen(@PathVariable Long screenId) {
        return ResponseEntity.ok(screenService.getScreenById(screenId));
    }

    // get all screens
    @GetMapping
    public ResponseEntity<List<ScreenDto>> getAllScreens(@RequestParam(required = false) Long theatreId) {
        if (theatreId == null) return ResponseEntity.ok(screenService.getAllScreens());
        return ResponseEntity.ok(screenService.getScreensByTheatreId(theatreId));
    }

    //    update screen
    @PutMapping("/{screenId}")
    public ResponseEntity<ScreenDto> updateScreen(@PathVariable Long screenId, @RequestBody ScreenDto screenDto) {
        return ResponseEntity.ok(screenService.updateScreen(screenId, screenDto));
    }

    // delete screen
    @DeleteMapping("/{screenId}")
    public ResponseEntity<Void> deleteScreen(@PathVariable Long screenId) {
        screenService.deleteScreen(screenId);
        return ResponseEntity.noContent().build();
    }
}

