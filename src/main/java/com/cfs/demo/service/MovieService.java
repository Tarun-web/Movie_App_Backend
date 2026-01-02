package com.cfs.demo.service;

import com.cfs.demo.dto.MovieDto;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Movie;
import com.cfs.demo.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // Create a new movie
    public MovieDto createMovie(MovieDto movieDto) {
        // Implementation for creating a movie
        Movie movie = new Movie();
        movie = mapToEntity(movieDto);
        Movie savedMovies = movieRepository.save(movie);
        movieDto = mapToDto(savedMovies);
        return movieDto;
    }

    // Get movie by ID
    public MovieDto getMovieById(Long movieId) {
        // Implementation for retrieving a movie by ID
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        return mapToDto(movie);
    }

    // get All movies
    public List<MovieDto> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        return movies.stream().map(this::mapToDto).toList();
    }

    // Get movies by title containing a keyword
    public List<MovieDto> getMoviesByTitle(String title) {
        List<Movie> movies = movieRepository.findByTitleContaining(title);
        return movies.stream().map(this::mapToDto).toList();
    }

    // Get movies by genre
    public List<MovieDto> getMoviesByGenre(String genre) {
        List<Movie> movies = movieRepository.findByGenre(genre);
        return movies.stream().map(this::mapToDto).toList();
    }

    // Get movies by language
    public List<MovieDto> getMoviesByLanguage(String language) {
        List<Movie> movies = movieRepository.findByLanguage(language);
        return movies.stream().map(this::mapToDto).toList();
    }

    // update movie
    public MovieDto updateMovie(Long movieId, MovieDto movieDto) {
        Movie existingMovie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        existingMovie.setTitle(movieDto.getTitle());
        existingMovie.setGenre(movieDto.getGenre());
        existingMovie.setDurationMins(movieDto.getDuration());
        existingMovie.setLanguage(movieDto.getLanguage());
        existingMovie.setReleaseDate(movieDto.getReleaseDate());
        existingMovie.setDescription(movieDto.getDescription());
        existingMovie.setPosterUrl(movieDto.getPosterUrl());
        Movie updatedMovie = movieRepository.save(existingMovie);
        return mapToDto(updatedMovie);
    }

    // delete movie
    public void deleteMovie(Long movieId) {
        Movie existingMovie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        movieRepository.delete(existingMovie);
    }

    // <---------------------------------UTILITIES----------------------------------------------------------------->

    // Map MovieDto to Movie entity
    public Movie mapToEntity(MovieDto movieDto) {
        Movie movie = new Movie();
        movie.setTitle(movieDto.getTitle());
        movie.setGenre(movieDto.getGenre());
        movie.setDurationMins(movieDto.getDuration());
        movie.setLanguage(movieDto.getLanguage());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDescription(movieDto.getDescription());
        movie.setPosterUrl(movieDto.getPosterUrl());

        return movie;
    }

    // Map Movie entity to MovieDto
    public MovieDto mapToDto(Movie movie) {
        MovieDto movieDto = new MovieDto();
        movieDto.setId(movie.getId());
        movieDto.setTitle(movie.getTitle());
        movieDto.setGenre(movie.getGenre());
        movieDto.setDuration(movie.getDurationMins());
        movieDto.setLanguage(movie.getLanguage());
        movieDto.setReleaseDate(movie.getReleaseDate());
        movieDto.setDescription(movie.getDescription());
        movieDto.setPosterUrl(movie.getPosterUrl());
        return movieDto;
    }
}
