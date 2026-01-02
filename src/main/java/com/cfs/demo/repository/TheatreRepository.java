package com.cfs.demo.repository;

import com.cfs.demo.model.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {

    List<Theatre> findByCity(String city); // Find theatres by city
}
