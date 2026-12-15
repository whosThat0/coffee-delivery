package ch.kapselkreis.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Coffee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 60)
    private String name;

    @NotBlank @Size(max = 60)
    private String origin;

    @Min(1) @Max(10)
    private int intensity;

    @NotBlank @Size(max = 120)
    private String flavorNotes;

    @NotBlank @Size(max = 300)
    private String brewTip;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public int getIntensity() { return intensity; }
    public void setIntensity(int intensity) { this.intensity = intensity; }
    public String getFlavorNotes() { return flavorNotes; }
    public void setFlavorNotes(String v) { this.flavorNotes = v; }
    public String getBrewTip() { return brewTip; }
    public void setBrewTip(String v) { this.brewTip = v; }
}
