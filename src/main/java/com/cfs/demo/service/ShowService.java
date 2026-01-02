package com.cfs.demo.service;

import com.cfs.demo.dto.*;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Movie;
import com.cfs.demo.model.Screen;
import com.cfs.demo.model.Show;
import com.cfs.demo.model.ShowSeat;
import com.cfs.demo.repository.MovieRepository;
import com.cfs.demo.repository.ScreenRepository;
import com.cfs.demo.repository.ShowRepository;
import com.cfs.demo.repository.ShowSeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {

    @Autowired
    private ShowRepository showRepository;
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private ScreenRepository screenRepository;
    @Autowired
    private ShowSeatRepository showSeatRepository;

    // Create a new show
    public ShowDto createShow(ShowDto showDto) {
        // Implementation for creating a show

        Show show = new Show();

        // Validate movie existence
        Movie movie = movieRepository.findById(showDto.getMovie().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        show.setMovie(movie);

        // Validate screen existence
        Screen screen = screenRepository.findById(showDto.getScreen().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        show.setScreen(screen);

        show.setStartTime(showDto.getStartTime());
        show.setEndTime(showDto.getEndTime());

        // Save the show
        Show savedShow = showRepository.save(show);

        List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(savedShow.getId(), "AVAILABLE");

        return mapToDto(savedShow, availableSeats);
    }

    // Get show by ID with available seats
    public ShowDto getShowById(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
        List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(showId, "AVAILABLE");
        return mapToDto(show, availableSeats);
    }

    // Get all shows with available seats
    public List<ShowDto> getAllShows() {
        List<Show> shows = showRepository.findAll();
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
                    return mapToDto(show, availableSeats);
                })
                .collect(Collectors.toList());
    }

    // Get shows by movie ID with available seats
    public List<ShowDto> getShowsByMovieId(Long movieId) {
        List<Show> shows = showRepository.findByMovieId(movieId);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
                    return mapToDto(show, availableSeats);
                })
                .collect(Collectors.toList());
    }

    // Get shows by screen ID with available seats
    public List<ShowDto> getShowsByScreenId(Long screenId) {
        List<Show> shows = showRepository.findByScreenId(screenId);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
                    return mapToDto(show, availableSeats);
                })
                .collect(Collectors.toList());
    }

    // get shows by movie ID and theater city with available seats
    public List<ShowDto> getShowsByMovieIdAndTheatreCity(Long movieId, String city) {
        List<Show> shows = showRepository.findByMovie_IdAndScreen_Theatre_City(movieId, city);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
                    return mapToDto(show, availableSeats);
                })
                .collect(Collectors.toList());
    }

    // Get shows between start times with available seats
    public List<ShowDto> getShowsByStartTimeBetween(LocalDateTime start, LocalDateTime end) {
        List<Show> shows = showRepository.findByStartTimeBetween(start, end);
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> availableSeats = showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
                    return mapToDto(show, availableSeats);
                })
                .collect(Collectors.toList());
    }

    // <---------------------------------UTILITIES----------------------------------------------------------------->

    // Map Show entity to ShowDto  with available seats
    private ShowDto mapToDto(Show show, List<ShowSeat> availableSeats) {

        ShowDto showDto = new ShowDto();

        showDto.setId(show.getId());
        showDto.setStartTime(show.getStartTime());
        showDto.setEndTime(show.getEndTime());

        // Map movie details to DTO
        MovieDto movieDto = new MovieDto();
        movieDto.setId(show.getMovie().getId());
        movieDto.setTitle(show.getMovie().getTitle());
        movieDto.setGenre(show.getMovie().getGenre());
        movieDto.setLanguage(show.getMovie().getLanguage());
        movieDto.setDuration(show.getMovie().getDurationMins());
        movieDto.setReleaseDate(show.getMovie().getReleaseDate());
        movieDto.setDescription(show.getMovie().getDescription());
        movieDto.setPosterUrl(show.getMovie().getPosterUrl());
        showDto.setMovie(movieDto);

        // Map screen details to DTO
        ScreenDto screenDto = new ScreenDto();
        screenDto.setId(show.getScreen().getId());
        screenDto.setName(show.getScreen().getName());
        screenDto.setTotalSeats(show.getScreen().getTotalSeats());

        // Map theatre details to DTO
        TheatreDto theatreDto = new TheatreDto();
        theatreDto.setId(show.getScreen().getTheatre().getId());
        theatreDto.setName(show.getScreen().getTheatre().getName());
        theatreDto.setAddress(show.getScreen().getTheatre().getAddress());
        theatreDto.setCity(show.getScreen().getTheatre().getCity());
        theatreDto.setTotalScreens(show.getScreen().getTheatre().getTotalScreens());
        screenDto.setTheatre(theatreDto);

        // Set screen DTO in show DTO
        showDto.setScreen(screenDto);

        // Map available seats to DTOs
        List<ShowSeatDto> seatDtos = availableSeats.stream()
                .map(seat ->{
                    ShowSeatDto seatDto = new ShowSeatDto();
                    seatDto.setId(seat.getId());
                    seatDto.setStatus(seat.getStatus());
                    seatDto.setPrice(seat.getPrice());

                    // Map seat details to DTO
                    SeatDto seatInfoDto = new SeatDto();
                    seatInfoDto.setId(seat.getSeat().getId());
                    seatInfoDto.setSeatNumber(seat.getSeat().getSeatNumber());
                    seatInfoDto.setSeatType(seat.getSeat().getSeatType());
                    seatDto.setSeat(seatInfoDto);

                    return seatDto;
                })
                .collect(Collectors.toList());

        // Set available seats in show DTO
        showDto.setAvailableSeats(seatDtos);

        return showDto;
    }
}
