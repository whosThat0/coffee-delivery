package ch.kapselkreis.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Abo-Modell, z.B. "mit Maschine, 40 Kapseln pro Monat". */
@Entity
public class Plan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 60)
    private String name;

    @NotBlank @Size(max = 300)
    private String description;

    @Min(10) @Max(200)
    private int capsulesPerMonth;

    @NotNull @DecimalMin("1.00") @Digits(integer = 4, fraction = 2)
    private BigDecimal monthlyPrice;

    private boolean machineIncluded;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getCapsulesPerMonth() { return capsulesPerMonth; }
    public void setCapsulesPerMonth(int v) { this.capsulesPerMonth = v; }
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(BigDecimal v) { this.monthlyPrice = v; }
    public boolean isMachineIncluded() { return machineIncluded; }
    public void setMachineIncluded(boolean v) { this.machineIncluded = v; }
}
