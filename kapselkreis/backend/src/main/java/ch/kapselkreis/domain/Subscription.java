package ch.kapselkreis.domain;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Zufälliger Code, mit dem Kunden ihr Abo verwalten (ersetzt im Prototyp das Login). */
    private String accessCode;
    private String customerName;
    private String email;
    private String address;

    @ManyToOne(optional = false) private Plan plan;
    @ManyToOne(optional = false) private Coffee coffee;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    private int deliveredCapsules;
    private int returnedCapsules;
    private Instant createdAt = Instant.now();

    /** Verhindert, dass parallele Rückgaben das Limit überschreiten. */
    @Version private long version;

    public Long getId() { return id; }
    public String getAccessCode() { return accessCode; }
    public void setAccessCode(String v) { this.accessCode = v; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String v) { this.customerName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { this.address = v; }
    public Plan getPlan() { return plan; }
    public void setPlan(Plan v) { this.plan = v; }
    public Coffee getCoffee() { return coffee; }
    public void setCoffee(Coffee v) { this.coffee = v; }
    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus v) { this.status = v; }
    public int getDeliveredCapsules() { return deliveredCapsules; }
    public int getReturnedCapsules() { return returnedCapsules; }
    public Instant getCreatedAt() { return createdAt; }

    public int openCapsules() { return deliveredCapsules - returnedCapsules; }
    public void deliver() { deliveredCapsules += plan.getCapsulesPerMonth(); }
    public void addReturn(int quantity) { returnedCapsules += quantity; }
}
