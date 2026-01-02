package com.cfs.demo.repository;

import com.cfs.demo.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByMovieId(Long movieId); // Find shows by movie ID

    List<Show> findByScreenId(Long screenId); // Find shows by screen ID

    List<Show> findByStartTimeBetween(LocalDateTime start, LocalDateTime end); // Find shows between start times

    List<Show> findByMovie_IdAndScreen_Theatre_City(Long movieId, String city); // Find shows by movie ID and theatre city
}
