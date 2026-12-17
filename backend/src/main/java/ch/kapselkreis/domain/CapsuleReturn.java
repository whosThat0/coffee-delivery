package ch.kapselkreis.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class CapsuleReturn {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) private Subscription subscription;

    private int quantity;
    private Instant returnedAt = Instant.now();

    protected CapsuleReturn() {}

    public CapsuleReturn(Subscription subscription, int quantity) {
        this.subscription = subscription;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public int getQuantity() { return quantity; }
    public Instant getReturnedAt() { return returnedAt; }
}
