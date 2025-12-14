package by.hlushakova.asteroid.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "asteroid")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AsteroidEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String nasaId;
    
    private String name;
    
    @Column(name = "nasa_jpl_url", length = 500)
    private String nasaJplUrl;
    
    @Column(name = "absolute_magnitude_h")
    private Double absoluteMagnitudeH;
    
    @Column(name = "estimated_diameter_min_km")
    private Double estimatedDiameterMinKm;
    
    @Column(name = "estimated_diameter_max_km")
    private Double estimatedDiameterMaxKm;
    
    @Column(name = "is_potentially_hazardous")
    private Boolean isPotentiallyHazardous;
    
    @Column(name = "close_approach_date")
    private LocalDate closeApproachDate;
    
    @Column(name = "miss_distance_astronomical")
    private String missDistanceAstronomical;
    
    @Column(name = "relative_velocity_km_per_sec")
    private String relativeVelocityKmPerSec;
    
    @Column(name = "orbiting_body")
    private String orbitingBody;
}

