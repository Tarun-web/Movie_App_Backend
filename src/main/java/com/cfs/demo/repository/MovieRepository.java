package com.cfs.demo.repository;

import com.cfs.demo.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByLanguage(String language); // Find movies by language

    List<Movie> findByGenre(String genre); // Find movies by genre

    List<Movie> findByTitleContaining(String title); // Find movies by title containing a keyword

}
