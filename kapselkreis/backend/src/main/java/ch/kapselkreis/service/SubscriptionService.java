package ch.kapselkreis.service;

import ch.kapselkreis.domain.*;
import ch.kapselkreis.repo.*;
import ch.kapselkreis.service.Dtos.*;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SubscriptionService {
    /** Ziel vom Miro-Board: mindestens 70 % der Kapseln kommen zurück. */
    static final int TARGET_PERCENT = 70;

    private final SubscriptionRepository subscriptions;
    private final CapsuleReturnRepository returns;
    private final PlanRepository plans;
    private final CoffeeRepository coffees;

    public SubscriptionService(SubscriptionRepository subscriptions, CapsuleReturnRepository returns,
                               PlanRepository plans, CoffeeRepository coffees) {
        this.subscriptions = subscriptions;
        this.returns = returns;
        this.plans = plans;
        this.coffees = coffees;
    }

    public SubscriptionView order(OrderRequest request) {
        Subscription s = new Subscription();
        s.setAccessCode(UUID.randomUUID().toString());
        s.setCustomerName(request.customerName().trim());
        s.setEmail(request.email().trim());
        s.setAddress(request.address().trim());
        s.setPlan(plan(request.planId()));
        s.setCoffee(coffee(request.coffeeId()));
        s.deliver(); // erste Lieferung mit der Bestellung
        return SubscriptionView.of(subscriptions.save(s));
    }

    @Transactional(readOnly = true)
    public SubscriptionView get(String code) {
        return SubscriptionView.of(find(code));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionView> all() {
        return subscriptions.findAll().stream().map(SubscriptionView::of).toList();
    }

    public SubscriptionView update(String code, UpdateRequest request) {
        Subscription s = find(code);
        if (s.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "Ein gekündigtes Abo kann nicht mehr geändert werden.");
        }
        s.setAddress(request.address().trim());
        s.setPlan(plan(request.planId()));
        s.setCoffee(coffee(request.coffeeId()));
        s.setStatus(request.status());
        return SubscriptionView.of(s);
    }

    /** Löscht das Abo samt Personendaten und Rückgaben. */
    public void delete(String code) {
        Subscription s = find(code);
        returns.deleteBySubscriptionId(s.getId());
        subscriptions.delete(s);
    }

    public SubscriptionView returnCapsules(String code, int quantity) {
        Subscription s = find(code);
        if (quantity > s.openCapsules()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Es sind nur noch " + s.openCapsules() + " Kapseln offen.");
        }
        s.addReturn(quantity);
        returns.save(new CapsuleReturn(s, quantity));
        return SubscriptionView.of(s);
    }

    @Transactional(readOnly = true)
    public List<ReturnView> returnsOf(String code) {
        return returns.findBySubscriptionIdOrderByIdDesc(find(code).getId())
                .stream().map(ReturnView::of).toList();
    }

    public SubscriptionView deliver(String code) {
        Subscription s = find(code);
        if (s.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Nur aktive Abos werden beliefert.");
        }
        s.deliver();
        return SubscriptionView.of(s);
    }

    @Transactional(readOnly = true)
    public Stats stats() {
        long delivered = subscriptions.sumDelivered();
        long returned = subscriptions.sumReturned();
        int rate = delivered == 0 ? 0 : (int) (returned * 100 / delivered);
        return new Stats(subscriptions.countByStatus(SubscriptionStatus.ACTIVE),
                delivered, returned, rate, TARGET_PERCENT);
    }

    private Subscription find(String code) {
        return subscriptions.findByAccessCode(code)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Abo nicht gefunden."));
    }

    private Plan plan(Long id) {
        return plans.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unbekanntes Abo-Modell."));
    }

    private Coffee coffee(Long id) {
        return coffees.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unbekannter Kaffee."));
    }
}
