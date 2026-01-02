package com.cfs.demo.controller;


import com.cfs.demo.dto.MovieDto;
import com.cfs.demo.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MoviesController {

    @Autowired
    private MovieService movieService;

    // Create a new movie
    @PostMapping
    public ResponseEntity<MovieDto> createMovie(@Valid @RequestBody MovieDto movieDto) {
        // Implementation for creating a movie
        return new ResponseEntity<>(movieService.createMovie(movieDto), HttpStatus.CREATED);
    }

    // Get movie by ID
    @GetMapping("/{movieId}")
    public ResponseEntity<MovieDto> getMovieById(@PathVariable Long movieId) {
        // Implementation for getting a movie by ID
        return ResponseEntity.ok(movieService.getMovieById(movieId));
    }

    // Get all movies
    @GetMapping
    public ResponseEntity<List<MovieDto>> getAllMovies() {
        // Implementation for getting all movies
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    // Update movie
    @PutMapping("/{movieId}")
    public ResponseEntity<MovieDto> updateMovie(@PathVariable Long movieId, @Valid @RequestBody MovieDto movieDto) {
        // Implementation for updating a movie
        return ResponseEntity.ok(movieService.updateMovie(movieId, movieDto));
    }

    // Delete movie
    @DeleteMapping("/{movieId}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long movieId) {
        // Implementation for deleting a movie
        movieService.deleteMovie(movieId);
        return ResponseEntity.noContent().build();
    }
}
