package ch.kapselkreis.service;

import ch.kapselkreis.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class Dtos {
    private Dtos() {}

    public static final BigDecimal BONUS_PER_CAPSULE = new BigDecimal("0.05");

    public record OrderRequest(
            @NotBlank @Size(max = 80) String customerName,
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(max = 200) String address,
            @NotNull Long planId,
            @NotNull Long coffeeId) {}

    public record UpdateRequest(
            @NotBlank @Size(max = 200) String address,
            @NotNull Long planId,
            @NotNull Long coffeeId,
            @NotNull SubscriptionStatus status) {}

    public record ReturnRequest(@Min(1) @Max(1000) int quantity) {}

    public record ReturnView(Long id, int quantity, Instant returnedAt) {
        public static ReturnView of(CapsuleReturn r) {
            return new ReturnView(r.getId(), r.getQuantity(), r.getReturnedAt());
        }
    }

    public record SubscriptionView(
            String accessCode, String customerName, String email, String address,
            Plan plan, Coffee coffee, SubscriptionStatus status,
            int deliveredCapsules, int returnedCapsules, int openCapsules,
            BigDecimal bonusChf, Instant createdAt) {
        public static SubscriptionView of(Subscription s) {
            return new SubscriptionView(
                    s.getAccessCode(), s.getCustomerName(), s.getEmail(), s.getAddress(),
                    s.getPlan(), s.getCoffee(), s.getStatus(),
                    s.getDeliveredCapsules(), s.getReturnedCapsules(), s.openCapsules(),
                    BONUS_PER_CAPSULE.multiply(BigDecimal.valueOf(s.getReturnedCapsules())),
                    s.getCreatedAt());
        }
    }

    public record Stats(long activeSubscriptions, long deliveredCapsules, long returnedCapsules,
                        int returnRatePercent, int targetPercent) {}
}
