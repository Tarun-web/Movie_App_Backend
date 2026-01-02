package com.cfs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieDto {
    private Long id;
    private String title;
    private String description;
    private String language;
    private String genre;
    private int duration; // duration in minutes
    private String releaseDate; // consider using LocalDate for better date handling
    private String posterUrl;
}
