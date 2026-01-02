package com.cfs.demo.service;

import com.cfs.demo.dto.ScreenDto;
import com.cfs.demo.dto.TheatreDto;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Screen;
import com.cfs.demo.model.Theatre;
import com.cfs.demo.repository.ScreenRepository;
import com.cfs.demo.repository.TheatreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScreenService {

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private TheatreRepository theatreRepository;

    // Create a new screen
    public ScreenDto createScreen(ScreenDto screenDto){
        Screen screen = mapToEntity(screenDto);

        // Validate and set theatre
        if (screenDto.getTheatre() == null || screenDto.getTheatre().getId() == null) {
            throw new ResourceNotFoundException("Theatre information is required for creating a screen");
        }
        Theatre theatre = theatreRepository.findById(screenDto.getTheatre().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
        screen.setTheatre(theatre);

        Screen saved = screenRepository.save(screen);
        return mapToDto(saved);
    }

    // Get screen by id
    public ScreenDto getScreenById(Long screenId) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        return mapToDto(screen);
    }

    // Get all screens
    public List<ScreenDto> getAllScreens() {
        List<Screen> screens = screenRepository.findAll();
        return screens.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    // Get screens by theatre id
    public List<ScreenDto> getScreensByTheatreId(Long theatreId) {
        List<Screen> screens = screenRepository.findByTheatreId(theatreId);
        return screens.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    // Update screen
    public ScreenDto updateScreen(Long screenId, ScreenDto screenDto) {
        Screen existing = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        existing.setName(screenDto.getName());
        existing.setTotalSeats(screenDto.getTotalSeats());
        if (screenDto.getTheatre() != null && screenDto.getTheatre().getId() != null) {
            Theatre theatre = theatreRepository.findById(screenDto.getTheatre().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
            existing.setTheatre(theatre);
        }
        Screen updated = screenRepository.save(existing);
        return mapToDto(updated);
    }

    // Delete screen
    public void deleteScreen(Long screenId) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        screenRepository.delete(screen);
    }

    // Utilities: mapping
    public ScreenDto mapToDto(Screen screen) {
        ScreenDto dto = new ScreenDto();
        dto.setId(screen.getId());
        dto.setName(screen.getName());
        dto.setTotalSeats(screen.getTotalSeats());
        if (screen.getTheatre() != null) {
            TheatreDto t = new TheatreDto();
            t.setId(screen.getTheatre().getId());
            t.setName(screen.getTheatre().getName());
            t.setAddress(screen.getTheatre().getAddress());
            t.setCity(screen.getTheatre().getCity());
            t.setTotalScreens(screen.getTheatre().getTotalScreens());
            dto.setTheatre(t);
        }
        return dto;
    }

    public Screen mapToEntity(ScreenDto dto) {
        Screen screen = new Screen();
        screen.setName(dto.getName());
        screen.setTotalSeats(dto.getTotalSeats());
        // theatre is set in create/update after validation
        return screen;
    }

}
