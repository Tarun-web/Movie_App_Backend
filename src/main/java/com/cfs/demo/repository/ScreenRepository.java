package com.cfs.demo.repository;

import com.cfs.demo.model.Screen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScreenRepository extends JpaRepository<Screen, Long> {

    List<Screen> findByTheatreId(Long theatreId); // Find screens by theatre ID


}
