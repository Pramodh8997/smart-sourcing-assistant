package com.pramod.sourcing.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Supplier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    private String name;
    private String location;
    @Min(0) @Max(5)
    private double qualityRating; // 0 to 5

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public double getQualityRating() { return qualityRating; }
    public void setQualityRating(double qualityRating) { this.qualityRating = qualityRating; }
}
