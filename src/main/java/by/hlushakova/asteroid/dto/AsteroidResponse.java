package by.hlushakova.asteroid.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class AsteroidResponse {
    @JsonProperty("links")
    private Links links;
    
    @JsonProperty("element_count")
    private Integer elementCount;
    
    @JsonProperty("near_earth_objects")
    private Map<String, NearEarthObject[]> nearEarthObjects;
    
    @Data
    public static class Links {
        private String next;
        private String prev;
        private String self;
    }
    
    @Data
    public static class NearEarthObject {
        private String id;
        private String name;
        
        @JsonProperty("nasa_jpl_url")
        private String nasaJplUrl;
        
        @JsonProperty("absolute_magnitude_h")
        private Double absoluteMagnitudeH;
        
        @JsonProperty("estimated_diameter")
        private EstimatedDiameter estimatedDiameter;
        
        @JsonProperty("is_potentially_hazardous_asteroid")
        private Boolean isPotentiallyHazardousAsteroid;
        
        @JsonProperty("close_approach_data")
        private CloseApproachData[] closeApproachData;
        
        @JsonProperty("is_sentry_object")
        private Boolean isSentryObject;
    }
    
    @Data
    public static class EstimatedDiameter {
        private DiameterRange kilometers;
        private DiameterRange meters;
        private DiameterRange miles;
        private DiameterRange feet;
    }
    
    @Data
    public static class DiameterRange {
        @JsonProperty("estimated_diameter_min")
        private Double estimatedDiameterMin;
        
        @JsonProperty("estimated_diameter_max")
        private Double estimatedDiameterMax;
    }
    
    @Data
    public static class CloseApproachData {
        @JsonProperty("close_approach_date")
        private String closeApproachDate;
        
        @JsonProperty("close_approach_date_full")
        private String closeApproachDateFull;
        
        @JsonProperty("epoch_date_close_approach")
        private Long epochDateCloseApproach;
        
        @JsonProperty("relative_velocity")
        private RelativeVelocity relativeVelocity;
        
        @JsonProperty("miss_distance")
        private MissDistance missDistance;
        
        @JsonProperty("orbiting_body")
        private String orbitingBody;
    }
    
    @Data
    public static class RelativeVelocity {
        @JsonProperty("kilometers_per_second")
        private String kilometersPerSecond;
        
        @JsonProperty("kilometers_per_hour")
        private String kilometersPerHour;
        
        @JsonProperty("miles_per_hour")
        private String milesPerHour;
    }
    
    @Data
    public static class MissDistance {
        private String astronomical;
        private String lunar;
        private String kilometers;
        private String miles;
    }
}

