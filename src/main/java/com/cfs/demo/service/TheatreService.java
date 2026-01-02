package com.cfs.demo.service;

import com.cfs.demo.dto.TheatreDto;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Theatre;
import com.cfs.demo.repository.TheatreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheatreService {

    @Autowired
    private TheatreRepository theatreRepository;

    // create theatre
    public TheatreDto createTheatre(TheatreDto theatreDto) {
        Theatre theatre = mapToEntity(theatreDto);
        Theatre savedTheatre = theatreRepository.save(theatre);
        theatreDto.setId(savedTheatre.getId());
        return theatreDto;
    }

    // get theatre by id
    public TheatreDto getTheatreById(Long theatreId) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new RuntimeException("Theatre not found"));
        TheatreDto theatreDto = new TheatreDto();
        theatreDto = mapToDto(theatre);
        return theatreDto;
    }

    // get all theatres
    public List<TheatreDto> getAllTheatres() {
        List<Theatre> theatres = theatreRepository.findAll();
        return theatres.stream().map(this::mapToDto).toList();
    }

    // get theatres by city
    public List<TheatreDto> getTheatresByCity(String city) {
        List<Theatre> theatres = theatreRepository.findByCity(city);
        return theatres.stream().map(this::mapToDto).toList();
    }

    // update theatre
    public TheatreDto updateTheatre(Long theatreId, TheatreDto theatreDto) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
        theatre.setName(theatreDto.getName());
        theatre.setAddress(theatreDto.getAddress());
        theatre.setCity(theatreDto.getCity());
        theatre.setTotalScreens(theatreDto.getTotalScreens());
        Theatre updatedTheatre = theatreRepository.save(theatre);
        return mapToDto(updatedTheatre);
    }

    // delete theatre
    public void deleteTheatre(Long theatreId) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
        theatreRepository.delete(theatre);
    }

    // <---------------------------------UTILITIES----------------------------------------------------------------->

    // Map TheatreDto to Theatre entity
    private Theatre mapToEntity(TheatreDto theatreDto) {
        Theatre theatre = new Theatre();
        theatre.setName(theatreDto.getName());
        theatre.setAddress(theatreDto.getAddress());
        theatre.setCity(theatreDto.getCity());
        theatre.setTotalScreens(theatreDto.getTotalScreens());
        return theatre;
    }

    // Map Theatre entity to TheatreDto
    private TheatreDto mapToDto(Theatre theatre) {
        TheatreDto theatreDto = new TheatreDto();
        theatreDto.setId(theatre.getId());
        theatreDto.setName(theatre.getName());
        theatreDto.setAddress(theatre.getAddress());
        theatreDto.setCity(theatre.getCity());
        theatreDto.setTotalScreens(theatre.getTotalScreens());
        return theatreDto;
    }
}
