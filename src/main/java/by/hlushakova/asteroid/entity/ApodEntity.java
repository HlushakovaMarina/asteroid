package by.hlushakova.asteroid.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "apod")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApodEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    
    @Column(length = 10000)
    private String explanation;
    
    private String url;
    
    @Column(name = "hd_url")
    private String hdUrl;
    
    @Column(name = "media_type")
    private String mediaType;
    
    private String copyright;
    
    private LocalDate date;
    
    @Column(name = "service_version")
    private String serviceVersion;
}

