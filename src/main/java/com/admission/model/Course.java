package com.admission.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    private String duration;

    @Column(name = "total_seats")
    private Integer totalSeats = 0;

    @Column(name = "available_seats")
    private Integer availableSeats = 0;

    private BigDecimal fee = BigDecimal.ZERO;

    @Column(length = 1000)
    private String description;

    private String eligibility;

    public Course() {}

    public Course(String name, String code, String duration, Integer totalSeats, BigDecimal fee, String description, String eligibility) {
        this.name = name;
        this.code = code;
        this.duration = duration;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.fee = fee;
        this.description = description;
        this.eligibility = eligibility;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }

    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }

    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEligibility() { return eligibility; }
    public void setEligibility(String eligibility) { this.eligibility = eligibility; }
}
