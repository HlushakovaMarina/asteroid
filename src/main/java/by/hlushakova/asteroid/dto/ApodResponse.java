package by.hlushakova.asteroid.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ApodResponse {
    private String copyright;
    private LocalDate date;
    private String explanation;
    
    @JsonProperty("hdurl")
    private String hdUrl;
    
    @JsonProperty("media_type")
    private String mediaType;
    
    @JsonProperty("service_version")
    private String serviceVersion;
    
    private String title;
    private String url;
}

